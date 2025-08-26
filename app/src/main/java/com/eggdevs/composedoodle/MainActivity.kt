package com.eggdevs.composedoodle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eggdevs.composedoodle.ui.theme.ComposeDoodleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val drawingViewModel = viewModel<DrawingViewModel>()
            val drawingState by drawingViewModel.state.collectAsStateWithLifecycle()
            
            val themeViewModel = viewModel<ThemeViewModel>()
            val themeState by themeViewModel.state.collectAsStateWithLifecycle()
            
            val snackbarHostState = remember { SnackbarHostState() }

            ComposeDoodleTheme(
                darkTheme = themeState.isDarkTheme,
                dynamicColor = themeState.isDynamicColorEnabled
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Theme toggle
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            ThemeToggle(
                                modifier = Modifier.padding(16.dp),
                                isDarkTheme = themeState.isDarkTheme,
                                isDynamicColorEnabled = themeState.isDynamicColorEnabled,
                                onToggleDarkMode = {
                                    themeViewModel.onAction(ThemeAction.ToggleDarkMode)
                                },
                                onToggleDynamicColor = {
                                    themeViewModel.onAction(ThemeAction.ToggleDynamicColor)
                                }
                            )
                        }

                        // Drawing canvas
                        DrawingCanvas(
                            paths = drawingState.paths,
                            currentPath = drawingState.currentPath,
                            onAction = drawingViewModel::onAction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )

                        // Canvas controls
                        CanvasControls(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            selectedColor = drawingState.selectedColor,
                            colors = allColors,
                            onSelectColor = {
                                drawingViewModel.onAction(DrawingAction.OnSelectColor(it))
                            },
                            onClearCanvas = {
                                drawingViewModel.onAction(DrawingAction.OnClearCanvasClick)
                            }
                        )
                    }
                }
            }
        }
    }
}