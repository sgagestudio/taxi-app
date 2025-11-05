package com.taxicaja.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import com.taxicaja.app.ui.TaxiCajaApp
import com.taxicaja.app.ui.viewmodel.TaxiViewModel
import com.taxicaja.app.ui.viewmodel.TaxiViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: TaxiViewModel by viewModels {
        val app = application as TaxiApplication
        TaxiViewModelFactory(app.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TaxiCajaTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    TaxiCajaApp(viewModel = viewModel)
                }
            }
        }
    }
}
