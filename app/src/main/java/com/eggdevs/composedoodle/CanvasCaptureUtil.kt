package com.eggdevs.composedoodle

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CanvasCaptureUtil {
    
    /**
     * Saves the provided bitmap image to the device's Pictures directory
     * @param context Application context
     * @param bitmap The bitmap to save
     * @return Uri of saved image or null if saving failed
     */
    fun saveBitmapToDevice(context: Context, bitmap: ImageBitmap): Uri? {
        val androidBitmap = bitmap.asAndroidBitmap()
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val filename = "ComposeDoodle_$timestamp.png"
        
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10 and above - use MediaStore
            saveImageWithMediaStore(context, androidBitmap, filename)
        } else {
            // Below Android 10 - use file system directly
            saveImageToExternalStorage(context, androidBitmap, filename)
        }
    }
    
    private fun saveImageWithMediaStore(context: Context, bitmap: Bitmap, filename: String): Uri? {
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
        }
        
        val uri = context.contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, 
            contentValues
        ) ?: return null
        
        try {
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)) {
                    return null
                }
            } ?: return null
            return uri
        } catch (e: IOException) {
            e.printStackTrace()
            // If there was an error, delete the new entry
            context.contentResolver.delete(uri, null, null)
            return null
        }
    }
    
    private fun saveImageToExternalStorage(context: Context, bitmap: Bitmap, filename: String): Uri? {
        // Get the Pictures directory
        val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
        val image = File(imagesDir, filename)
        
        try {
            val outputStream: OutputStream = FileOutputStream(image)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            outputStream.flush()
            outputStream.close()
            return Uri.fromFile(image)
        } catch (e: IOException) {
            e.printStackTrace()
            return null
        }
    }
}
