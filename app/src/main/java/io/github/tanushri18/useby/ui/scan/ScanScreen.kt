package io.github.tanushri18.useby.ui.scan

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import io.github.tanushri18.useby.R
import io.github.tanushri18.useby.ui.common.SecondaryButton
import io.github.tanushri18.useby.ui.common.WallButton

@Composable
fun ScanScreen(onClose: () -> Unit, onBarcode: (String) -> Unit, onAddByHand: () -> Unit) {
    val context = LocalContext.current
    fun hasCamera() =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    var cameraAllowed by remember { mutableStateOf(hasCamera()) }
    var asked by rememberSaveable { mutableStateOf(false) }
    val askForCamera = rememberLauncherForActivityResult(RequestPermission()) {
        cameraAllowed = it
        asked = true
    }
    LaunchedEffect(Unit) { if (!cameraAllowed && !asked) askForCamera.launch(Manifest.permission.CAMERA) }
    // Catches permission changes made in the system settings.
    LifecycleResumeEffect(Unit) {
        cameraAllowed = hasCamera()
        onPauseOrDispose {}
    }

    val controller = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
        }
    }
    var torchOn by remember { mutableStateOf(false) }
    var typing by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF101713)),
    ) {
        Box(Modifier.weight(1f)) {
            if (cameraAllowed) {
                BarcodeCamera(controller, paused = typing, onBarcode)
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(width = 280.dp, height = 180.dp)
                        .border(4.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(16.dp)),
                )
            } else {
                CameraNeeded(
                    // After a firm "don't allow", Android ignores further requests, so settings is the only way.
                    blocked = asked && LocalActivity.current?.let {
                        !ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA)
                    } == true,
                    onAllow = { askForCamera.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WallButton(R.drawable.ic_close, stringResource(R.string.back), onClose)
                Text(
                    text = stringResource(R.string.scan_title),
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
                if (cameraAllowed) {
                    WallButton(
                        icon = R.drawable.ic_torch,
                        description = stringResource(if (torchOn) R.string.torch_off else R.string.torch_on),
                    ) {
                        torchOn = !torchOn
                        controller.enableTorch(torchOn)
                    }
                } else {
                    Box(Modifier.size(48.dp))
                }
            }
        }
        ScanPanel(onType = { typing = true }, onAddByHand)
    }
    if (typing) {
        TypeBarcodeDialog(
            onDismiss = { typing = false },
            onLookUp = {
                typing = false
                onBarcode(it)
            },
        )
    }
}

@Composable
private fun BarcodeCamera(controller: LifecycleCameraController, paused: Boolean, onBarcode: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentPaused by rememberUpdatedState(paused)
    val currentOnBarcode by rememberUpdatedState(onBarcode)
    DisposableEffect(controller, lifecycleOwner) {
        // Only the barcodes printed on groceries, so a QR code on the pack is ignored.
        val scanner = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_EAN_13,
                    Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E,
                )
                .build(),
        )
        val executor = ContextCompat.getMainExecutor(context)
        var previous: String? = null
        var done = false
        controller.setImageAnalysisAnalyzer(
            executor,
            MlKitAnalyzer(listOf(scanner), ImageAnalysis.COORDINATE_SYSTEM_ORIGINAL, executor) { result ->
                val code = result.getValue(scanner)?.firstOrNull()?.rawValue
                // Two matching reads in a row guard against a misread digit.
                if (!done && !currentPaused && code != null && code == previous) {
                    done = true
                    currentOnBarcode(code)
                }
                if (code != null) previous = code
            },
        )
        controller.bindToLifecycle(lifecycleOwner)
        onDispose {
            controller.unbind()
            controller.clearImageAnalysisAnalyzer()
            scanner.close()
        }
    }
    AndroidView(
        factory = { PreviewView(it).apply { this.controller = controller } },
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
private fun CameraNeeded(blocked: Boolean, onAllow: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.camera_needed),
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.camera_needed_message),
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = {
                if (blocked) {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                        ),
                    )
                } else {
                    onAllow()
                }
            },
        ) { Text(stringResource(if (blocked) R.string.open_app_settings else R.string.allow_camera)) }
    }
}

@Composable
private fun ScanPanel(onType: () -> Unit, onAddByHand: () -> Unit) {
    Surface(shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(stringResource(R.string.scan_heading), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = stringResource(R.string.scan_message),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val button = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                SecondaryButton(onClick = onType, modifier = button) {
                    Text(stringResource(R.string.type_barcode))
                }
                SecondaryButton(onClick = onAddByHand, modifier = button) {
                    Text(stringResource(R.string.add_by_hand))
                }
            }
        }
    }
}

@Composable
private fun TypeBarcodeDialog(onDismiss: () -> Unit, onLookUp: (String) -> Unit) {
    var code by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.type_barcode)) },
        text = {
            OutlinedTextField(
                value = code,
                onValueChange = { text -> code = text.filter { it in '0'..'9' }.take(14) },
                label = { Text(stringResource(R.string.barcode)) },
                supportingText = { Text(stringResource(R.string.barcode_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(enabled = code.length >= 8, onClick = { onLookUp(code) }) {
                Text(stringResource(R.string.look_up))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
