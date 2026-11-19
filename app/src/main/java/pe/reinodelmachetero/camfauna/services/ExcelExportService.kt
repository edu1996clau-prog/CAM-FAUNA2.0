package pe.reinodelmachetero.camfauna.services

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pe.reinodelmachetero.camfauna.data.FormDefs
import pe.reinodelmachetero.camfauna.model.FieldKind
import pe.reinodelmachetero.camfauna.model.FieldRecord
import pe.reinodelmachetero.camfauna.model.ModuleType
import pe.reinodelmachetero.camfauna.model.SectionKey
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class ExcelCuadro(
    val moduleKey: ModuleType,
    val sectionTitle: String,
    val moduleTitle: String,
    val title: String,
    val headers: List<String>,
    val rows: List<List<String>>
)

object ExcelExportService {

    fun buildExcelCuadros(
        records: List<FieldRecord>,
        tipoFilter: ModuleType? = null,
        sectionFilter: SectionKey? = null
    ): List<ExcelCuadro> {
        val targetModules = when {
            tipoFilter != null -> listOf(tipoFilter)
            sectionFilter != null -> FormDefs.SECTIONS[sectionFilter]?.items.orEmpty()
            else -> FormDefs.MODULE_ORDER
        }

        val cuadros = mutableListOf<ExcelCuadro>()
        for (modKey in targetModules) {
            val def = FormDefs.MODULE_DEFS[modKey] ?: continue
            val modRecords = records
                .filter { it.tipo == modKey }
                .sortedBy { it.creado }

            if (modRecords.isEmpty()) continue

            fun cellVal(rec: FieldRecord, fieldId: String, kind: FieldKind): String {
                return if (kind == FieldKind.IMAGE || kind == FieldKind.MEDIA) {
                    rec.attachments.joinToString("; ") { it.name.ifBlank { "archivo" } }
                } else {
                    rec.fields[fieldId].orEmpty().trim()
                }
            }

            var activeFields = def.fields.filter { field ->
                modRecords.any { rec -> cellVal(rec, field.id, field.type).isNotEmpty() }
            }
            if (activeFields.isEmpty()) {
                activeFields = def.fields.filter { it.type != FieldKind.IMAGE && it.type != FieldKind.MEDIA }
            }

            val sectionTitle = FormDefs.SECTIONS[def.section]?.title.orEmpty()
            val headers = activeFields.map { it.label }
            val rows = modRecords.map { rec ->
                activeFields.map { f -> cellVal(rec, f.id, f.type) }
            }

            cuadros.add(
                ExcelCuadro(
                    moduleKey = modKey,
                    sectionTitle = sectionTitle,
                    moduleTitle = def.title,
                    title = "$sectionTitle — ${def.title}",
                    headers = headers,
                    rows = rows
                )
            )
        }
        return cuadros
    }

    suspend fun exportExcel(
        context: Context,
        records: List<FieldRecord>,
        tipoFilter: ModuleType? = null,
        sectionFilter: SectionKey? = null
    ): SavedDocumentResult = withContext(Dispatchers.IO) {
        val cuadros = buildExcelCuadros(records, tipoFilter, sectionFilter)
        val sheetName = if (cuadros.size == 1) {
            cuadros[0].moduleTitle.take(31)
        } else {
            "Cuadros de registro"
        }

        val xlsxBytes = buildXlsxBytes(cuadros, sheetName)
        val suffix = tipoFilter?.key ?: sectionFilter?.key ?: "completo"
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val filename = "CAM-FAUNA_${suffix}_$dateStr.xlsx"

        DocumentStorageHelper.saveExportBytes(
            context = context,
            filename = filename,
            mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            bytes = xlsxBytes
        )
    }

    private fun buildXlsxBytes(cuadros: List<ExcelCuadro>, sheetName: String): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
            fun putEntry(name: String, content: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            putEntry("[Content_Types].xml", contentTypesXml())
            putEntry("_rels/.rels", rootRelsXml())
            putEntry("xl/workbook.xml", workbookXml(sheetName))
            putEntry("xl/_rels/workbook.xml.rels", workbookRelsXml())
            putEntry("xl/styles.xml", stylesXml())
            putEntry("xl/worksheets/sheet1.xml", worksheetXml(cuadros))
        }
        return baos.toByteArray()
    }

    private fun escXml(s: String): String = buildString(s.length) {
        s.forEach { ch ->
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                else -> append(ch)
            }
        }
    }

    private fun colRef(colIndex1Based: Int): String {
        var n = colIndex1Based
        val sb = StringBuilder()
        while (n > 0) {
            val rem = (n - 1) % 26
            sb.append(('A'.code + rem).toChar())
            n = (n - 1) / 26
        }
        return sb.reverse().toString()
    }

    private fun worksheetXml(cuadros: List<ExcelCuadro>): String {
        if (cuadros.isEmpty()) {
            return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetData>
    <row r="1"><c r="A1" t="inlineStr"><is><t>No hay registros disponibles para exportar.</t></is></c></row>
  </sheetData>
</worksheet>"""
        }

        val maxCols = maxOf(1, cuadros.maxOf { it.headers.size })
        val colWidths = DoubleArray(maxCols) { 14.0 }
        val merges = mutableListOf<String>()
        val rowsXml = StringBuilder()
        var currentRow = 1

        for (cuadro in cuadros) {
            val colCount = cuadro.headers.size

            // 1. Title banner row (style 1)
            if (colCount > 1) {
                merges.add("A$currentRow:${colRef(colCount)}$currentRow")
            }
            rowsXml.append("""<row r="$currentRow" ht="24" customHeight="1">""")
            for (c in 1..colCount) {
                val cellRef = "${colRef(c)}$currentRow"
                if (c == 1) {
                    rowsXml.append("""<c r="$cellRef" s="1" t="inlineStr"><is><t>${escXml(cuadro.title)}</t></is></c>""")
                } else {
                    rowsXml.append("""<c r="$cellRef" s="1"/>""")
                }
            }
            rowsXml.append("</row>\n")
            currentRow += 1

            // 2. Column headers row (style 2)
            rowsXml.append("""<row r="$currentRow" ht="24" customHeight="1">""")
            cuadro.headers.forEachIndexed { idx, header ->
                val cellRef = "${colRef(idx + 1)}$currentRow"
                rowsXml.append("""<c r="$cellRef" s="2" t="inlineStr"><is><t>${escXml(header)}</t></is></c>""")
                colWidths[idx] = maxOf(colWidths[idx], minOf(36.0, header.length + 4.0))
            }
            rowsXml.append("</row>\n")
            currentRow += 1

            // 3. Data rows (style 3)
            cuadro.rows.forEach { rowValues ->
                var maxLines = 1
                val cellsBuf = StringBuilder()
                rowValues.forEachIndexed { idx, valStr ->
                    val cellRef = "${colRef(idx + 1)}$currentRow"
                    cellsBuf.append("""<c r="$cellRef" s="3" t="inlineStr"><is><t>${escXml(valStr)}</t></is></c>""")
                    colWidths[idx] = maxOf(colWidths[idx], minOf(42.0, valStr.length + 4.0))
                    val lines = maxOf(1, valStr.split('\n').size, (valStr.length + 33) / 34)
                    if (lines > maxLines) maxLines = lines
                }
                val ht = maxOf(20, maxLines * 15)
                rowsXml.append("""<row r="$currentRow" ht="$ht" customHeight="1">$cellsBuf</row>""" + "\n")
                currentRow += 1
            }

            currentRow += 2
        }

        val colsXml = StringBuilder("<cols>")
        colWidths.forEachIndexed { idx, w ->
            val col = idx + 1
            colsXml.append("""<col min="$col" max="$col" width="$w" customWidth="1"/>""")
        }
        colsXml.append("</cols>")

        val mergeXml = if (merges.isNotEmpty()) {
            buildString {
                append("""<mergeCells count="${merges.size}">""")
                merges.forEach { ref -> append("""<mergeCell ref="$ref"/>""") }
                append("</mergeCells>")
            }
        } else ""

        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  $colsXml
  <sheetData>
    $rowsXml
  </sheetData>
  $mergeXml
</worksheet>"""
    }

    private fun stylesXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="4">
    <font><sz val="10"/><color rgb="FF17251E"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
    <font><b/><sz val="10"/><color rgb="FF183D32"/><name val="Calibri"/></font>
    <font><sz val="10"/><color rgb="FF17251E"/><name val="Calibri"/></font>
  </fonts>
  <fills count="5">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF183D32"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFE3EFE7"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFFFFFFF"/></patternFill></fill>
  </fills>
  <borders count="4">
    <border/>
    <border>
      <left style="thin"><color rgb="FF183D32"/></left>
      <right style="thin"><color rgb="FF183D32"/></right>
      <top style="thin"><color rgb="FF183D32"/></top>
      <bottom style="thin"><color rgb="FF183D32"/></bottom>
    </border>
    <border>
      <left style="thin"><color rgb="FF7FA08B"/></left>
      <right style="thin"><color rgb="FF7FA08B"/></right>
      <top style="thin"><color rgb="FF7FA08B"/></top>
      <bottom style="medium"><color rgb="FF183D32"/></bottom>
    </border>
    <border>
      <left style="thin"><color rgb="FFB9CBC0"/></left>
      <right style="thin"><color rgb="FFB9CBC0"/></right>
      <top style="thin"><color rgb="FFB9CBC0"/></top>
      <bottom style="thin"><color rgb="FFB9CBC0"/></bottom>
    </border>
  </borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="4">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment vertical="center" horizontal="left" indent="1"/></xf>
    <xf numFmtId="0" fontId="2" fillId="3" borderId="2" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment vertical="center" horizontal="left" wrapText="1"/></xf>
    <xf numFmtId="0" fontId="3" fillId="4" borderId="3" xfId="0" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1"><alignment vertical="top" horizontal="left" wrapText="1"/></xf>
  </cellXfs>
</styleSheet>"""

    private fun workbookXml(sheetName: String): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="${escXml(sheetName)}" sheetId="1" r:id="rId1"/>
  </sheets>
</workbook>"""

    private fun workbookRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

    private fun rootRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private fun contentTypesXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>"""
}
