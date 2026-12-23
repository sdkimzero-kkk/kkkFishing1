package com.example.kkkfishing1.ui.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.kkkfishing1.R
import com.example.kkkfishing1.platform.EmergencyActionResult
import com.example.kkkfishing1.platform.EmergencyActions
import com.example.kkkfishing1.ui.theme.DeepTeal
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavyDark
import com.example.kkkfishing1.ui.theme.SoftMint
import com.example.kkkfishing1.ui.theme.SosCrimson
import com.example.kkkfishing1.ui.theme.SurfaceWhite
import com.example.kkkfishing1.ui.theme.WarningAmberBg
import com.example.kkkfishing1.ui.theme.WarningAmberBorder
import com.example.kkkfishing1.ui.theme.WarningAmberText

@Composable
fun SosGuideDialog(
    state: SosGuideState,
    onRequestGps: () -> Unit,
    onPermissionDenied: () -> Unit,
    onActionFeedback: (Int, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            onRequestGps()
        } else {
            onPermissionDenied()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("sos_guide_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = SurfaceWhite,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.sos_dialog_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = SosCrimson,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = WarningAmberBg,
                    border = BorderStroke(1.dp, WarningAmberBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(id = R.string.sos_dialog_warning),
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarningAmberText,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                val gpsStatusText = when (val gps = state.gpsState) {
                    GpsLookupState.Idle -> stringResource(id = R.string.sos_gps_idle)
                    GpsLookupState.Loading -> stringResource(id = R.string.sos_gps_loading)
                    is GpsLookupState.Success -> stringResource(
                        id = R.string.sos_gps_coordinates,
                        gps.latitude,
                        gps.longitude
                    )
                    GpsLookupState.PermissionDenied -> stringResource(id = R.string.sos_gps_permission_denied)
                    is GpsLookupState.Error -> stringResource(id = gps.reasonResId)
                }

                Text(
                    text = gpsStatusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = when (state.gpsState) {
                        is GpsLookupState.Success -> DeepTeal
                        GpsLookupState.PermissionDenied, is GpsLookupState.Error -> SosCrimson
                        else -> InkSecondary
                    },
                    fontWeight = if (state.gpsState is GpsLookupState.Success) {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Normal
                    },
                    modifier = Modifier.testTag("sos_gps_status")
                )

                state.actionFeedback?.let { feedback ->
                    val feedbackText = if (feedback.formatArg != null) {
                        stringResource(id = feedback.messageResId, feedback.formatArg)
                    } else {
                        stringResource(id = feedback.messageResId)
                    }
                    Text(
                        text = feedbackText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SosCrimson
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                SosDialogButton(
                    text = stringResource(id = R.string.sos_action_check_gps),
                    containerColor = SoftMint,
                    contentColor = SeaNavyDark,
                    enabled = state.gpsState !is GpsLookupState.Loading,
                    onClick = {
                        val fineGranted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        val coarseGranted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED

                        if (fineGranted || coarseGranted) {
                            onRequestGps()
                        } else {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    }
                )

                SosDialogButton(
                    text = stringResource(id = R.string.sos_action_open_hearod),
                    containerColor = DeepTeal,
                    contentColor = SurfaceWhite,
                    onClick = {
                        val result = EmergencyActions.openHearodOrStore(context)
                        if (result is EmergencyActionResult.Failed) {
                            onActionFeedback(result.messageResId, result.formatArg)
                        }
                    }
                )

                SosDialogButton(
                    text = stringResource(id = R.string.sos_action_call_122),
                    containerColor = SosCrimson,
                    contentColor = SurfaceWhite,
                    onClick = {
                        val result = EmergencyActions.dialEmergencyNumber(
                            context = context,
                            number = EmergencyActions.NUMBER_COAST_GUARD
                        )
                        if (result is EmergencyActionResult.Failed) {
                            onActionFeedback(result.messageResId, result.formatArg)
                        }
                    }
                )

                SosDialogButton(
                    text = stringResource(id = R.string.sos_action_call_119),
                    containerColor = SosCrimson,
                    contentColor = SurfaceWhite,
                    onClick = {
                        val result = EmergencyActions.dialEmergencyNumber(
                            context = context,
                            number = EmergencyActions.NUMBER_FIRE_RESCUE
                        )
                        if (result is EmergencyActionResult.Failed) {
                            onActionFeedback(result.messageResId, result.formatArg)
                        }
                    }
                )

                SosDialogButton(
                    text = stringResource(id = R.string.sos_action_cancel),
                    containerColor = SoftMint,
                    contentColor = SeaNavyDark,
                    onClick = onDismiss,
                    modifier = Modifier.testTag("sos_cancel_button")
                )
            }
        }
    }
}

@Composable
private fun SosDialogButton(
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
