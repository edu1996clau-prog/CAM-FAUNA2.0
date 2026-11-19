package pe.reinodelmachetero.camfauna

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import pe.reinodelmachetero.camfauna.ui.CamFaunaApp
import pe.reinodelmachetero.camfauna.ui.viewmodel.CamFaunaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CamFaunaViewModel = viewModel()
            CamFaunaApp(viewModel = viewModel)
        }
    }
}
