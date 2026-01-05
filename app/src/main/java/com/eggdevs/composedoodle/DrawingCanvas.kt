package com.eggdevs.composedoodle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.util.fastForEach
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import kotlin.math.abs

/**
 * Creates a bitmap of the drawing paths
 * @param paths List of drawing paths
 * @param width Width of the output bitmap
 * @param height Height of the output bitmap 
 * @param backgroundColor Background color for the bitmap
 * @return ImageBitmap containing only the drawing content
 */
fun capturePaths(
    paths: List<PathData>,
    width: Int,
    height: Int,
    backgroundColor: Color
): ImageBitmap {
    // Create a new bitmap with the specified dimensions
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    
    // Fill with background color
    val paint = android.graphics.Paint().apply {
        color = backgroundColor.toArgb()
        style = android.graphics.Paint.Style.FILL
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    
    // For each path, draw it on the canvas
    paths.forEach { pathData ->
        val path = android.graphics.Path()
        if (pathData.path.isNotEmpty()) {
            // Start the path at the first point
            path.moveTo(pathData.path[0].x, pathData.path[0].y)
            
            // Add path segments with smoothing
            val smoothness = 5
            for (i in 1 until pathData.path.size) {
                val from = pathData.path[i - 1]
                val to = pathData.path[i]
                val distanceX = abs(from.x - to.x)
                val distanceY = abs(from.y - to.y)
                
                if (distanceX >= smoothness || distanceY >= smoothness) {
                    // Use quadratic bezier for smooth curves
                    path.quadTo(
                        from.x, from.y,
                        (from.x + to.x) / 2, (from.y + to.y) / 2
                    )
                }
            }
            
            // Draw the path
            val pathPaint = android.graphics.Paint().apply {
                color = pathData.color.toArgb()
                style = android.graphics.Paint.Style.STROKE
                strokeWidth = 10f
                strokeCap = android.graphics.Paint.Cap.ROUND
                strokeJoin = android.graphics.Paint.Join.ROUND
                isAntiAlias = true
            }
            canvas.drawPath(path, pathPaint)
        }
    }
    
    return bitmap.asImageBitmap()
}

@Composable
fun DrawingCanvas(
    paths: List<PathData>,
    currentPath: PathData?,
    onAction: (DrawingAction) -> Unit,
    modifier: Modifier = Modifier,
    onSizeChange: (width: Int, height: Int) -> Unit = { _, _ -> }
) {
    // Track canvas size for accurate capture
    var canvasWidth by remember { mutableStateOf(0) }
    var canvasHeight by remember { mutableStateOf(0) }
    
    Box(
        modifier = modifier
            .clipToBounds()
            .background(MaterialTheme.colorScheme.surface)
            .onGloballyPositioned { coordinates ->
                canvasWidth = coordinates.size.width
                canvasHeight = coordinates.size.height
                onSizeChange(canvasWidth, canvasHeight)
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(true) {
                    detectDragGestures(
                        onDragStart = {
                            onAction(DrawingAction.OnNewPathStart)
                        },
                        onDragEnd = {
                            onAction(DrawingAction.OnPathEnd)
                        },
                        onDrag = { change, _ ->
                            onAction(DrawingAction.OnDraw(change.position))
                        },
                        onDragCancel = {
                            onAction(DrawingAction.OnPathEnd)
                        }
                    )
                }
        ) {
            paths.fastForEach { pathData ->
                drawPath(
                    path = pathData.path,
                    color = pathData.color
                )
            }
            currentPath?.let {
                drawPath(
                    path = it.path,
                    color = it.color
                )
            }
        }
    }
}

private fun DrawScope.drawPath(
    path: List<Offset>,
    color: Color,
    thickness: Float = 10f
) {
    val smoothPath = Path().apply {
        if (path.isNotEmpty()) {
            moveTo(path.first().x, path.first().y)

            val smoothness = 5

            for (i in 1..path.lastIndex) {
                val from = path[i - 1]
                val to = path[i]
                val distanceX = abs(from.x - to.x)
                val distanceY = abs(from.y - to.y)

                if (distanceX >= smoothness || distanceY >= smoothness) {
                    quadraticTo(
                        x1 = (from.x + to.x) / 2f,
                        y1 = (from.y + to.y) / 2f,
                        x2 = to.x,
                        y2 = to.y
                    )
                }
            }
        }

    }
    drawPath(
        path = smoothPath,
        color = color,
        style = Stroke(
            width = thickness,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}