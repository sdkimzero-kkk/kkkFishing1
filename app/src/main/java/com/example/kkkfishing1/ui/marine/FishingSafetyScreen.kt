package com.example.kkkfishing1.ui.marine

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kkkfishing1.R
import com.example.kkkfishing1.platform.EmergencyActionResult
import com.example.kkkfishing1.platform.EmergencyActions
import com.example.kkkfishing1.ui.theme.InkPrimary
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavy
import com.example.kkkfishing1.ui.theme.SosRed
import com.example.kkkfishing1.ui.theme.SurfaceWhite
import com.example.kkkfishing1.ui.theme.WarmCream
import com.example.kkkfishing1.ui.theme.WarningAmberBg
import com.example.kkkfishing1.ui.theme.WarningAmberText

private data class SafetyRule(
    @param:StringRes val titleResId: Int,
    @param:StringRes val bodyResId: Int
)

private val SafetyRules = listOf(
    SafetyRule(R.string.safety_item_1_title, R.string.safety_item_1_body),
    SafetyRule(R.string.safety_item_2_title, R.string.safety_item_2_body),
    SafetyRule(R.string.safety_item_3_title, R.string.safety_item_3_body),
    SafetyRule(R.string.safety_item_4_title, R.string.safety_item_4_body),
    SafetyRule(R.string.safety_item_5_title, R.string.safety_item_5_body)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FishingSafetyScreen(
    onActionFeedback: (Int, String?) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.safety_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.nav_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceWhite,
                    titleContentColor = InkPrimary
                )
            )
        },
        containerColor = WarmCream,
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = WarningAmberBg),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(id = R.string.safety_warning_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = WarningAmberText,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(id = R.string.safety_warning_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = WarningAmberText
                        )
                    }
                }
            }

            item {
                Text(
                    text = stringResource(id = R.string.safety_section_checklist),
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            items(SafetyRules) { rule ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = stringResource(id = rule.titleResId),
                            style = MaterialTheme.typography.titleSmall,
                            color = SeaNavy,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(id = rule.bodyResId),
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = R.string.safety_section_emergency),
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val res = EmergencyActions.openHearodOrStore(context)
                        if (res is EmergencyActionResult.Failed) {
                            onActionFeedback(res.messageResId, res.formatArg)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SeaNavy),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(id = R.string.sos_action_open_hearod))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val res = EmergencyActions.dialEmergencyNumber(context, EmergencyActions.NUMBER_COAST_GUARD)
                        if (res is EmergencyActionResult.Failed) {
                            onActionFeedback(res.messageResId, res.formatArg)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SosRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(id = R.string.sos_action_call_122))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val res = EmergencyActions.dialEmergencyNumber(context, EmergencyActions.NUMBER_FIRE_RESCUE)
                        if (res is EmergencyActionResult.Failed) {
                            onActionFeedback(res.messageResId, res.formatArg)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SosRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(id = R.string.sos_action_call_119))
                }
            }
        }
    }
}
