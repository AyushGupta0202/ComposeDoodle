package com.eggdevs.composedoodle

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eggdevs.composedoodle.ui.theme.ComposeDoodleTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    
    // Constants for background colors
    private val DARK_BACKGROUND = Color(0xFF1C1B1F)
    private val LIGHT_BACKGROUND = Color(0xFFFFFBFE)
    
    /**
     * Captures only the drawing content and saves it to the device
     */
    private fun captureAndSaveDrawing(
        context: android.content.Context,
        paths: List<PathData>,
        width: Int,
        height: Int,
        isDark: Boolean,
        onComplete: (Boolean) -> Unit
    ) {
        Thread {
            try {
                // Create bitmap from paths only
                val bgColor = if (isDark) DARK_BACKGROUND else LIGHT_BACKGROUND
                val bitmap = capturePaths(
                    paths = paths,
                    width = width,
                    height = height,
                    backgroundColor = bgColor
                )
                
                // Save the bitmap
                val uri = CanvasCaptureUtil.saveBitmapToDevice(context, bitmap)
                
                // Report result on main thread
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onComplete(uri != null)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onComplete(false)
                }
            }
        }.start()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val drawingViewModel = viewModel<DrawingViewModel>()
            val drawingState by drawingViewModel.state.collectAsStateWithLifecycle()
            
            val themeViewModel = viewModel<ThemeViewModel>()
            val themeState by themeViewModel.state.collectAsStateWithLifecycle()
            
            val snackbarHostState = remember { SnackbarHostState() }
            val coroutineScope = rememberCoroutineScope()
            val context = LocalContext.current
            
            // Track canvas dimensions for precise saving
            var canvasWidth by remember { mutableStateOf(0) }
            var canvasHeight by remember { mutableStateOf(0) }
            
            // Permission launcher for saving images
            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) { permissions ->
                val allPermissionsGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissions[Manifest.permission.READ_MEDIA_IMAGES] == true
                } else {
                    permissions[Manifest.permission.WRITE_EXTERNAL_STORAGE] == true &&
                    permissions[Manifest.permission.READ_EXTERNAL_STORAGE] == true
                }
                
                if (allPermissionsGranted) {
                    // Capture and save the image - ONLY DRAWING DATA
                                            captureAndSaveDrawing(
                        context = context,
                        paths = drawingState.paths,
                        width = canvasWidth,
                        height = canvasHeight,
                        isDark = themeState.isDarkTheme
                    ) { success ->
                        coroutineScope.launch {
                            if (success) {
                                snackbarHostState.showSnackbar("Image saved successfully!")
                            } else {
                                snackbarHostState.showSnackbar("Failed to save image")
                            }
                        }
                    }
                } else {
                    Toast.makeText(context, "Storage permissions are required to save drawings", Toast.LENGTH_SHORT).show()
                }
            }
            
            // Capture drawing dimensions for saving
            
            // Function to handle save button click
            fun onSaveClicked() {
                // Request permissions if needed
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) 
                        == PackageManager.PERMISSION_GRANTED) {
                        // Permission already granted, save the image
                        // Use stored drawing canvas dimensions
                        
                                                captureAndSaveDrawing(
                        context = context,
                        paths = drawingState.paths,
                        width = canvasWidth,
                        height = canvasHeight,
                        isDark = themeState.isDarkTheme
                        ) { success ->
                            coroutineScope.launch {
                                if (success) {
                                    snackbarHostState.showSnackbar("Image saved successfully!")
                                } else {
                                    snackbarHostState.showSnackbar("Failed to save image")
                                }
                            }
                        }
                    } else {
                        // Request permission
                        permissionLauncher.launch(arrayOf(Manifest.permission.READ_MEDIA_IMAGES))
                    }
                } else {
                    // For Android < 13
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) 
                        == PackageManager.PERMISSION_GRANTED) {
                        // Permission already granted, save the image
                        // Use stored drawing canvas dimensions
                        
                                                captureAndSaveDrawing(
                        context = context,
                        paths = drawingState.paths,
                        width = canvasWidth,
                        height = canvasHeight,
                        isDark = themeState.isDarkTheme
                        ) { success ->
                            coroutineScope.launch {
                                if (success) {
                                    snackbarHostState.showSnackbar("Image saved successfully!")
                                } else {
                                    snackbarHostState.showSnackbar("Failed to save image")
                                }
                            }
                        }
                    } else {
                        // Request permissions
                        permissionLauncher.launch(arrayOf(
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                        ))
                    }
                }
            }

            ComposeDoodleTheme(
                darkTheme = themeState.isDarkTheme,
                dynamicColor = themeState.isDynamicColorEnabled
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = { onSaveClicked() },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Text("Save")
                        }
                    }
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
                                .weight(1f),
                            onSizeChange = { width, height ->
                                canvasWidth = width
                                canvasHeight = height
                            }
                        )

                        // Canvas controls
                        CanvasControls(
                            modifier = Modifier
                                .fillMaxWidth(),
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