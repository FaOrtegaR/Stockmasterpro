// ui/screens/ScannerScreen.kt
package com.example.stockmasterpro.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.stockmasterpro.ui.theme.*
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    onQrScanned: (String) -> Unit,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current

    // ✅ ESTADO DE PERMISO
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDenied by remember { mutableStateOf(false) }

    // ✅ LANZADOR PARA SOLICITAR PERMISO
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        permissionDenied = !isGranted
    }

    // ✅ SOLICITAR PERMISO AL INICIAR
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        if (hasCameraPermission) {
            // ✅ TIENE PERMISO - Mostrar cámara
            CameraContent(
                onQrScanned = onQrScanned,
                onBackPressed = onBackPressed
            )
        } else {
            // ❌ NO TIENE PERMISO - Mostrar mensaje
            PermissionDeniedContent(
                permissionDenied = permissionDenied,
                onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                onBackPressed = onBackPressed
            )
        }
    }
}

@Composable
fun CameraContent(
    onQrScanned: (String) -> Unit,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    // Estados
    var isScanning by remember { mutableStateOf(true) }
    var scannedCode by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSuccess by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
        BarcodeScanning.getClient(options)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Vista previa de la cámara
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()

                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(surfaceProvider)
                        }

                        val imageAnalysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()

                        imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy: ImageProxy ->
                            if (isScanning) {
                                val mediaImage = imageProxy.image
                                if (mediaImage != null) {
                                    val inputImage = InputImage.fromMediaImage(
                                        mediaImage,
                                        imageProxy.imageInfo.rotationDegrees
                                    )

                                    barcodeScanner.process(inputImage)
                                        .addOnSuccessListener { barcodes ->
                                            for (barcode in barcodes) {
                                                barcode.rawValue?.let { qrValue ->
                                                    if (isScanning) {
                                                        isScanning = false
                                                        scannedCode = qrValue
                                                        showSuccess = true

                                                        coroutineScope.launch {
                                                            delay(1000)
                                                            onQrScanned(qrValue)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        .addOnFailureListener { e ->
                                            errorMessage = "Error al escanear: ${e.message}"
                                        }
                                        .addOnCompleteListener {
                                            imageProxy.close()
                                        }
                                } else {
                                    imageProxy.close()
                                }
                            } else {
                                imageProxy.close()
                            }
                        }

                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                imageAnalysis
                            )
                        } catch (e: Exception) {
                            errorMessage = "Error al iniciar cámara"
                        }

                    }, ContextCompat.getMainExecutor(ctx))
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay de escaneo - Marco y animación
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .border(
                        width = 3.dp,
                        color = if (showSuccess) OfimundoPurple else White,
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                // Esquinas decorativas
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(40.dp)
                        .border(
                            width = 3.dp,
                            color = if (showSuccess) OfimundoPurple else White,
                            shape = RoundedCornerShape(topStart = 16.dp)
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(40.dp)
                        .border(
                            width = 3.dp,
                            color = if (showSuccess) OfimundoPurple else White,
                            shape = RoundedCornerShape(topEnd = 16.dp)
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .size(40.dp)
                        .border(
                            width = 3.dp,
                            color = if (showSuccess) OfimundoPurple else White,
                            shape = RoundedCornerShape(bottomStart = 16.dp)
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(40.dp)
                        .border(
                            width = 3.dp,
                            color = if (showSuccess) OfimundoPurple else White,
                            shape = RoundedCornerShape(bottomEnd = 16.dp)
                        )
                )
            }
        }

        // ✅ INDICADOR DE ESCANEO EXITOSO
        if (showSuccess) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(40.dp))
                            .background(OfimundoPurple),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Éxito",
                            tint = White,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "¡QR Escaneado!",
                        color = White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Cargando información...",
                        color = White.copy(alpha = 0.8f),
                        fontSize = 16.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        // ⚠️ INDICADOR DE ERROR / ESCANEO FALLIDO
        if (errorMessage != null) {
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .padding(bottom = 80.dp),
                action = {
                    TextButton(onClick = {
                        errorMessage = null
                        isScanning = true
                    }) {
                        Text("Reintentar", color = OfimundoPurple)
                    }
                },
                containerColor = OfimundoRed,
                contentColor = White
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = "Error",
                        tint = White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = errorMessage ?: "Error al escanear",
                        color = White
                    )
                }
            }
        }

        // 📋 INSTRUCCIONES SUPERIORES
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Escanear Código QR",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = White,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(30.dp))
            )
        }

        // 📝 INSTRUCCIONES INFERIORES
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = "QR",
                tint = White.copy(alpha = 0.9f),
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Coloca el código QR dentro del marco",
                color = White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(30.dp))
            )

            Text(
                text = "El escáner se activará automáticamente",
                color = White.copy(alpha = 0.8f),
                fontSize = 13.sp,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .padding(top = 4.dp)
            )
        }

        // ⬅️ BOTÓN VOLVER
        IconButton(
            onClick = onBackPressed,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .size(48.dp)
                .background(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Volver",
                tint = White,
                modifier = Modifier.size(24.dp)
            )
        }

        // 🔄 BOTÓN REINTENTAR (cuando hay error)
        if (errorMessage != null) {
            Button(
                onClick = {
                    errorMessage = null
                    isScanning = true
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 160.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OfimundoPurple
                ),
                shape = RoundedCornerShape(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reintentar",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Escanear nuevamente")
            }
        }
    }
}

@Composable
fun PermissionDeniedContent(
    permissionDenied: Boolean,
    onRequestPermission: () -> Unit,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current  // ✅ CONTEXT DISPONIBLE AQUÍ

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.VideocamOff,
            contentDescription = "Cámara no disponible",
            tint = OfimundoRed,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Permiso de cámara requerido",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = OfimundoDarkBlue
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (permissionDenied) {
                "Has denegado el permiso de cámara. Para escanear códigos QR, debes otorgar el permiso en la configuración de la app."
            } else {
                "Necesitamos acceso a la cámara para escanear códigos QR."
            },
            fontSize = 14.sp,
            color = DarkGray,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (permissionDenied) {
            Button(
                onClick = {
                    val intent = android.content.Intent(
                        android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        android.net.Uri.parse("package:${context.packageName}")
                    )
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = OfimundoPurple
                )
            ) {
                Text("Abrir configuración")
            }
        } else {
            Button(
                onClick = onRequestPermission,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OfimundoPurple
                )
            ) {
                Text("Solicitar permiso")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onBackPressed) {
            Text("Volver", color = OfimundoPurple)
        }
    }
}