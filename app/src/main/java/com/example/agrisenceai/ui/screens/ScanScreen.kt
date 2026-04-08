package com.example.agrisenceai.ui.screens

import android.Manifest
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.agrisenceai.ui.navigation.Screen
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.agrisenceai.ui.viewmodels.ScanViewModel
import com.example.agrisenceai.ui.theme.AgriIcons
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun ScanScreen(navController: NavController, flow: String = "diagnosis", viewModel: ScanViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    // State for permissions and image selection
    var hasCameraPermission by remember { mutableStateOf(false) }
    
    // CameraX Use Cases
    val imageCapture = remember { ImageCapture.Builder().build() }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    var cameraSelector by remember { mutableStateOf(CameraSelector.DEFAULT_BACK_CAMERA) }
    
    // Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (!isGranted) {
            Toast.makeText(context, "Camera permission is required to scan plants", Toast.LENGTH_LONG).show()
        }
    }

    // Gallery Picker Launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.scanAndSave(uri.toString())
            navController.navigate(Screen.ScanPreview.createRoute(uri.toString(), flow))
        }
    }

    // Check permission on launch
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            hasCameraPermission = true
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Cleanup executor
    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1F2C)) // Dark navy background
    ) {
        // 1. Camera Preview or Placeholder
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 60.dp, bottom = 140.dp), // Leaves room for top close and bottom controls
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f) // Large square frame
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1B2C3B)),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission) {
                    CameraPreview(
                        modifier = Modifier.fillMaxSize(),
                        imageCapture = imageCapture,
                        cameraSelector = cameraSelector
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF1B2C3B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Awaiting Camera Permission...",
                            color = Color.White.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Scanning Frame Corners (Visual Guide)
                ScanningFrame(modifier = Modifier.fillMaxSize())

                // Instruction Label Overlay - Pill shaped as in design
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 32.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (flow == "profile") "Take a picture" else "Align plant leaf within frame",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // 2. Top Controls (Close Button at top left)
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .padding(20.dp)
                .align(Alignment.TopStart)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }

        // 3. Bottom Controls Area (Pure Black Background)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(Color.Black)
                .align(Alignment.BottomCenter)
                .padding(horizontal = 48.dp)
        ) {
            // Gallery Button (Dark background circle)
            Surface(
                modifier = Modifier
                    .size(56.dp)
                    .align(Alignment.CenterStart),
                shape = CircleShape,
                color = Color(0xFF1B2C3B).copy(alpha = 0.8f) // Dark grey/blue background
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { 
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AgriIcons.Gallery,
                        contentDescription = "Gallery",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Capture Button (Large Outer Circle)
            Surface(
                modifier = Modifier
                    .size(80.dp) // Adjusted size
                    .align(Alignment.Center),
                shape = CircleShape,
                color = Color.Transparent,
                border = androidx.compose.foundation.BorderStroke(5.dp, Color.White)
            ) {
                // Inner Circle
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { 
                            if (hasCameraPermission) {
                                takePhoto(
                                    context = context,
                                    imageCapture = imageCapture,
                                    executor = cameraExecutor,
                                    onImageCaptured = { uri ->
                                        // We'll skip the toast for a cleaner profile experience
                                        if (flow != "profile") {
                                            Toast.makeText(context, "Saved to Collections", Toast.LENGTH_SHORT).show()
                                        }
                                        viewModel.scanAndSave(uri.toString())
                                        navController.navigate(Screen.ScanPreview.createRoute(uri.toString(), flow))
                                    },
                                    onError = { exc ->
                                        Log.e("ScanScreen", "Capture failed", exc)
                                        Toast.makeText(context, "Scan failed: ${exc.message}", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                )
            }

            // Selfie Button (Right side, smiley face)
            Surface(
                modifier = Modifier
                    .size(56.dp)
                    .align(Alignment.CenterEnd),
                shape = CircleShape,
                color = Color(0xFF1B2C3B).copy(alpha = 0.8f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { 
                            cameraSelector = if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
                                CameraSelector.DEFAULT_FRONT_CAMERA
                            } else {
                                CameraSelector.DEFAULT_BACK_CAMERA
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AgriIcons.Selfie,
                        contentDescription = "Switch Camera",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp) // Slightly larger smiley
                    )
                }
            }
        }
    }
}

private fun takePhoto(
    context: Context,
    imageCapture: ImageCapture,
    executor: ExecutorService,
    onImageCaptured: (Uri) -> Unit,
    onError: (ImageCaptureException) -> Unit
) {
    val outputDirectory = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir
    val photoFile = File(
        outputDirectory,
        SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US).format(System.currentTimeMillis()) + ".jpg"
    )

    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        executor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                val savedUri = Uri.fromFile(photoFile)
                // Notify Media Scanner so it shows up in phone's gallery
                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(photoFile.absolutePath),
                    arrayOf("image/jpeg"),
                    null
                )
                // Ensure navigation/UI updates happen on Main Thread
                ContextCompat.getMainExecutor(context).execute {
                    onImageCaptured(savedUri)
                }
            }

            override fun onError(exception: ImageCaptureException) {
                onError(exception)
            }
        }
    )
}

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    imageCapture: ImageCapture,
    cameraSelector: CameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
        },
        modifier = modifier,
        update = { previewView ->
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                // Removed static cameraSelector definition to use passed state

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageCapture
                    )
                } catch (exc: Exception) {
                    Log.e("CameraPreview", "Use case binding failed", exc)
                }
            }, ContextCompat.getMainExecutor(context))
        }
    )
}

@Composable
fun ScanningFrame(modifier: Modifier = Modifier) {
    Box(modifier = modifier.border(0.5.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(8.dp))) {
        val cornerSize = 24.dp
        val thickness = 4.dp // Slightly thicker
        val color = Color(0xFF00C853) // Green accent

        // Top Left
        Box(modifier = Modifier
            .size(cornerSize)
            .align(Alignment.TopStart)) {
            Box(modifier = Modifier.width(thickness).fillMaxHeight().background(color))
            Box(modifier = Modifier.height(thickness).fillMaxWidth().background(color))
        }

        // Top Right
        Box(modifier = Modifier
            .size(cornerSize)
            .align(Alignment.TopEnd)) {
            Box(modifier = Modifier.width(thickness).fillMaxHeight().align(Alignment.TopEnd).background(color))
            Box(modifier = Modifier.height(thickness).fillMaxWidth().align(Alignment.TopEnd).background(color))
        }

        // Bottom Left
        Box(modifier = Modifier
            .size(cornerSize)
            .align(Alignment.BottomStart)) {
            Box(modifier = Modifier.width(thickness).fillMaxHeight().align(Alignment.BottomStart).background(color))
            Box(modifier = Modifier.height(thickness).fillMaxWidth().align(Alignment.BottomStart).background(color))
        }

        // Bottom Right
        Box(modifier = Modifier
            .size(cornerSize)
            .align(Alignment.BottomEnd)) {
            Box(modifier = Modifier.width(thickness).fillMaxHeight().align(Alignment.BottomEnd).background(color))
            Box(modifier = Modifier.height(thickness).fillMaxWidth().align(Alignment.BottomEnd).background(color))
        }
    }
}
