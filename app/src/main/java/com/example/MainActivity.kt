package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.CryptalsDatabase
import com.example.data.CryptalsRepository
import com.example.ui.CryptalsApp
import com.example.ui.CryptalsViewModel
import com.example.ui.CryptalsViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    val database = CryptalsDatabase.getDatabase(this)
    val repository = CryptalsRepository(database.dao())
    
    val viewModel: CryptalsViewModel by viewModels {
      CryptalsViewModelFactory(repository)
    }

    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          CryptalsApp(viewModel = viewModel)
        }
      }
    }
  }
}
