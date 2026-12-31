package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ui.theme.JadwalkuSecurityTheme

// ============================================================================
// NAMA FILE : MainActivity.kt
// FUNGSI    : Titik masuk utama aplikasi Android Jadwalku Security.
//             Langsung membuka papan jadwal lokal (Room SQLite offline) tanpa
//             Firebase dan tanpa layar login agar siap dipasang/di-deploy.
// ============================================================================

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    ShiftNotificationHelper.ensureChannel(this)
    setContent {
      JadwalkuSecurityTheme {
        val boardViewModel: JadwalkuViewModel = viewModel(
          factory = viewModelFactory {
            initializer {
              val app = checkNotNull(this[APPLICATION_KEY]) {
                "APPLICATION_KEY tidak ditemukan pada CreationExtras"
              }
              val database = JadwalkuDatabase.getInstance(app)
              val repository = JadwalkuRepository(database)
              JadwalkuViewModel(repository = repository)
            }
          },
        )
        JadwalkuMainShell(viewModel = boardViewModel)
      }
    }
  }
}
