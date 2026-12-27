package com.northfield.crackgauge.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.northfield.crackgauge.R
import com.northfield.crackgauge.domain.CrackOrientation
import kotlinx.coroutines.guava.await
import java.io.File

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CameraMacroReticleDialog(
    widthMm: Double,
    shearAngleDeg: Int,
    orientation: CrackOrientation,
    preferMetric: Boolean,
    onWidthChanged: (Double) -> Unit,
    onPhotoCaptured: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var cameraUnavailableMessage by remember { mutableStateOf<String?>(null) }
    var torchEnabled by remember { mutableStateOf(true) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var isCapturing by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().semantics { testTagsAsResourceId = true },
            color = Color(0xFF0E1215),
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CameraDialogHeader(onDismiss = onDismiss)
                CameraViewportBox(
                    hasCameraPermission = hasCameraPermission,
                    cameraUnavailableMessage = cameraUnavailableMessage,
                    torchEnabled = torchEnabled,
                    widthMm = widthMm,
                    shearAngleDeg = shearAngleDeg,
                    orientation = orientation,
                    preferMetric = preferMetric,
                    onWidthChanged = onWidthChanged,
                    onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    onCameraBound = { camera, capture ->
                        boundCamera = camera
                        imageCapture = capture
                    },
                    onCameraError = { cameraUnavailableMessage = it },
                    modifier = Modifier.weight(1f),
                )
                CameraControlsRow(
                    torchEnabled = torchEnabled,
                    hasFlash = boundCamera?.cameraInfo?.hasFlashUnit() == true,
                    canCapture = imageCapture != null && !isCapturing,
                    isCapturing = isCapturing,
                    onToggleTorch = {
                        torchEnabled = !torchEnabled
                        boundCamera?.cameraControl?.enableTorch(torchEnabled)
                    },
                    onCapture = {
                        val capture = imageCapture ?: return@CameraControlsRow
                        isCapturing = true
                        capturePhotoToFile(context, capture, { path ->
                            isCapturing = false
                            onPhotoCaptured(path)
                            onDismiss()
                        }, { msg ->
                            isCapturing = false
                            cameraUnavailableMessage = msg
                        })
                    },
                    onDismiss = onDismiss,
                )
            }
        }
    }
}

@Composable
private fun CameraDialogHeader(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.camera_reticle_title),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
        )
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("camera_close_button"),
        ) {
            Icon(Icons.Default.Close, contentDescription = "Close macro camera", tint = Color.White)
        }
    }
}

@Composable
private fun CameraViewportBox(
    hasCameraPermission: Boolean,
    cameraUnavailableMessage: String?,
    torchEnabled: Boolean,
    widthMm: Double,
    shearAngleDeg: Int,
    orientation: CrackOrientation,
    preferMetric: Boolean,
    onWidthChanged: (Double) -> Unit,
    onRequestPermission: () -> Unit,
    onCameraBound: (Camera, ImageCapture) -> Unit,
    onCameraError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF161C22), MaterialTheme.shapes.large),
    ) {
        if (hasCameraPermission && cameraUnavailableMessage == null) {
            CameraPreviewSurface(
                torchEnabled = torchEnabled,
                onCameraBound = onCameraBound,
                onCameraError = onCameraError,
            )
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = cameraUnavailableMessage ?: stringResource(R.string.camera_permission_rationale),
                    color = Color(0xFFECEFE9),
                    style = MaterialTheme.typography.bodyLarge,
                )
                if (!hasCameraPermission) {
                    Button(
                        onClick = onRequestPermission,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.camera_grant_permission))
                    }
                }
            }
        }

        ReticleCrosshairOverlay(modifier = Modifier.fillMaxSize())

        CrackCardGaugeCanvas(
            widthMm = widthMm,
            shearAngleDeg = shearAngleDeg,
            orientation = orientation,
            preferMetric = preferMetric,
            onWidthChanged = onWidthChanged,
            transparentOverlay = true,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp),
        )
    }
}

@Composable
private fun CameraControlsRow(
    torchEnabled: Boolean,
    hasFlash: Boolean,
    canCapture: Boolean,
    isCapturing: Boolean,
    onToggleTorch: () -> Unit,
    onCapture: () -> Unit,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FilledTonalButton(
            onClick = onToggleTorch,
            enabled = hasFlash,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("camera_torch_toggle"),
        ) {
            Icon(
                if (torchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                contentDescription = null,
            )
            val torchLabel = if (torchEnabled) {
                stringResource(R.string.camera_torch_on)
            } else {
                stringResource(R.string.camera_torch_off)
            }
            Text(" $torchLabel")
        }

        Button(
            onClick = onCapture,
            enabled = canCapture,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("camera_capture_button"),
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
            val capLabel = if (isCapturing) {
                stringResource(R.string.camera_saving)
            } else {
                stringResource(R.string.camera_capture_plate)
            }
            Text(" $capLabel")
        }

        OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.action_done), color = Color.White)
        }
    }
}

@Composable
private fun CameraPreviewSurface(
    torchEnabled: Boolean,
    onCameraBound: (Camera, ImageCapture) -> Unit,
    onCameraError: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    LaunchedEffect(lifecycleOwner, torchEnabled) {
        runCatching {
            val provider = ProcessCameraProvider.getInstance(context).await()
            cameraProvider = provider
            val preview = Preview.Builder().build().apply {
                surfaceProvider = previewView.surfaceProvider
            }
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            provider.unbindAll()
            val camera = provider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                capture,
            )
            if (camera.cameraInfo.hasFlashUnit()) {
                camera.cameraControl.enableTorch(torchEnabled)
            }
            onCameraBound(camera, capture)
        }.onFailure { err ->
            onCameraError(
                "Camera preview unavailable on this device (${err.javaClass.simpleName}). " +
                    "Use the interactive comparator gauge directly.",
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraProvider?.unbindAll()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
private fun ReticleCrosshairOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.36f
        val arm = 26.dp.toPx()
        val gap = 8.dp.toPx()
        val reticleColor = Color(0xFFFF8A5B)
        drawLine(reticleColor, Offset(cx - arm, cy), Offset(cx - gap, cy), strokeWidth = 2.dp.toPx())
        drawLine(reticleColor, Offset(cx + gap, cy), Offset(cx + arm, cy), strokeWidth = 2.dp.toPx())
        drawLine(reticleColor, Offset(cx, cy - arm), Offset(cx, cy - gap), strokeWidth = 2.dp.toPx())
        drawLine(reticleColor, Offset(cx, cy + gap), Offset(cx, cy + arm), strokeWidth = 2.dp.toPx())
        drawCircle(
            color = reticleColor.copy(alpha = 0.55f),
            radius = 36.dp.toPx(),
            center = Offset(cx, cy),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx()),
        )
    }
}

private fun capturePhotoToFile(
    context: Context,
    imageCapture: ImageCapture,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit,
) {
    val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
    val outFile = File(photosDir, "crack_${System.currentTimeMillis()}.jpg")
    val outputOptions = ImageCapture.OutputFileOptions.Builder(outFile).build()
    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                onSuccess(outFile.absolutePath)
            }

            override fun onError(exception: ImageCaptureException) {
                onError("Could not save capture: ${exception.message ?: "unknown error"}")
            }
        },
    )
}
