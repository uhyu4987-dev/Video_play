package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.VideoDatabase
import com.example.data.VideoRepository
import com.example.ui.MainScreen
import com.example.ui.VideoViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = VideoDatabase.getDatabase(this)
        val repository = VideoRepository(database.videoDao())

        setContent {
            MyApplicationTheme {
                val viewModel: VideoViewModel = viewModel(
                    factory = VideoViewModel.Factory(repository)
                )
                MainScreen(viewModel = viewModel)
            }
        }
    }
}
