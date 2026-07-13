package com.practica.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.practica.todoapp.ui.screen.TodoListScreen
import com.practica.todoapp.ui.theme.TodoAppTheme
import com.practica.todoapp.util.ConnectivityObserver
import com.practica.todoapp.viewmodel.TodoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as TodoApplication
        val connectivityObserver = ConnectivityObserver(this)

        setContent {
            TodoAppTheme {
                TodoApp(
                    viewModel = viewModel(
                        factory = TodoViewModel.Factory(app.repository)
                    ),
                    connectivityObserver = connectivityObserver
                )
            }
        }
    }
}

@Composable
fun TodoApp(
    viewModel: TodoViewModel,
    connectivityObserver: ConnectivityObserver
) {
    val isOnline by connectivityObserver.isOnline.collectAsStateWithLifecycle(initialValue = true)

    TodoListScreen(
        viewModel = viewModel,
        isOnline = isOnline
    )
}
