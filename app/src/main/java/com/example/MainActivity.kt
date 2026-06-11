package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GameState
import com.example.game.GameViewModel
import com.example.ui.screens.EndScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.InstructionsScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          // Draw our game structure
          GameMainController()
        }
      }
    }
  }
}

@Composable
fun GameMainController() {
  val viewModel: GameViewModel = viewModel()
  val gameState by viewModel.gameState.collectAsState()
  val userUsername by viewModel.userUsername.collectAsState()

  when (gameState) {
    GameState.LOGIN -> {
      LoginScreen(
        onLoginSuccess = { email, name ->
          viewModel.login(email, name)
        }
      )
    }
    GameState.INSTRUCTIONS -> {
      InstructionsScreen(
        username = userUsername,
        onStartGame = {
          viewModel.setInstructionsRead()
        }
      )
    }
    GameState.PLAYING, GameState.PAUSED -> {
      GameScreen(
        viewModel = viewModel,
        onNavigateBack = {
          // Simply go back to main lobby if paused and quit is pressed
          viewModel.logout()
        }
      )
    }
    GameState.GAME_OVER -> {
      EndScreen(
        viewModel = viewModel,
        onRestart = {
          viewModel.startGame()
        }
      )
    }
  }
}
