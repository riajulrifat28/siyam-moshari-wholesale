package com.siyammoshari.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.siyammoshari.app.ui.SiyamMoshariApp
import com.siyammoshari.app.ui.theme.SiyamMoshariTheme
import com.siyammoshari.app.viewmodel.MoshariViewModel
import com.siyammoshari.app.viewmodel.MoshariViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: MoshariViewModel by viewModels {
        val app = application as MoshariApplication
        MoshariViewModelFactory(app.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SiyamMoshariTheme {
                SiyamMoshariApp(viewModel = viewModel)
            }
        }
    }
}
