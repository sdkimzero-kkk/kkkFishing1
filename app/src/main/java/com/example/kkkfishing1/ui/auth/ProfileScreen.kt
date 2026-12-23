package com.example.kkkfishing1.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kkkfishing1.R
import com.example.kkkfishing1.data.model.AuthProvider
import com.example.kkkfishing1.data.model.UserProfile
import com.example.kkkfishing1.ui.theme.DeepTeal
import com.example.kkkfishing1.ui.theme.DividerSand
import com.example.kkkfishing1.ui.theme.InkSecondary
import com.example.kkkfishing1.ui.theme.SeaNavy
import com.example.kkkfishing1.ui.theme.SoftMint
import com.example.kkkfishing1.ui.theme.SosCrimson
import com.example.kkkfishing1.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: AuthUiState,
    onNavigateToLogin: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    onGoogleSignInClick: () -> Unit,
    onSignOutConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLogoutConfirm by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.profile_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceWhite,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (uiState.currentUser == null) {
                GuestProfileContent(
                    isLoading = uiState.isLoading,
                    errorMessageResId = uiState.errorMessageResId,
                    onLoginClick = onNavigateToLogin,
                    onSignUpClick = onNavigateToSignUp,
                    onGoogleSignInClick = onGoogleSignInClick
                )
            } else {
                SignedInProfileContent(
                    user = uiState.currentUser,
                    isLoading = uiState.isLoading,
                    errorMessageResId = uiState.errorMessageResId,
                    onLogoutClick = { showLogoutConfirm = true }
                )
            }
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text(text = stringResource(id = R.string.profile_logout_confirm_title)) },
            text = { Text(text = stringResource(id = R.string.profile_logout_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirm = false
                        onSignOutConfirm()
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.common_confirm),
                        color = SosCrimson
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text(text = stringResource(id = R.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun GuestProfileContent(
    isLoading: Boolean,
    errorMessageResId: Int?,
    onLoginClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onGoogleSignInClick: () -> Unit
) {
    Image(
        painter = painterResource(id = R.drawable.ci_logo_full),
        contentDescription = stringResource(id = R.string.app_name),
        contentScale = ContentScale.Fit,
        colorFilter = ColorFilter.tint(SeaNavy),
        modifier = Modifier
            .height(92.dp)
            .fillMaxWidth(0.65f)
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = stringResource(id = R.string.profile_guest_title),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = stringResource(id = R.string.profile_guest_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = InkSecondary,
        textAlign = TextAlign.Center
    )

    if (errorMessageResId != null) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(id = errorMessageResId),
            style = MaterialTheme.typography.bodyMedium,
            color = SosCrimson,
            textAlign = TextAlign.Center
        )
    }

    Spacer(modifier = Modifier.height(24.dp))

    Button(
        onClick = onLoginClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = stringResource(id = R.string.profile_login_button))
    }

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedButton(
        onClick = onSignUpClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = stringResource(id = R.string.profile_signup_button))
    }

    Spacer(modifier = Modifier.height(16.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = DividerSand)
        Text(
            text = stringResource(id = R.string.login_or_divider),
            style = MaterialTheme.typography.labelMedium,
            color = InkSecondary
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = DividerSand)
    }
    Spacer(modifier = Modifier.height(16.dp))

    OutlinedButton(
        onClick = onGoogleSignInClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        } else {
            Text(text = stringResource(id = R.string.profile_google_button))
        }
    }
}

@Composable
private fun SignedInProfileContent(
    user: UserProfile,
    isLoading: Boolean,
    errorMessageResId: Int?,
    onLogoutClick: () -> Unit
) {
    Icon(
        imageVector = Icons.Outlined.AccountCircle,
        contentDescription = null,
        tint = DeepTeal,
        modifier = Modifier.size(64.dp)
    )
    Spacer(modifier = Modifier.height(10.dp))
    Surface(
        color = SoftMint,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = stringResource(id = R.string.profile_signed_in_badge),
            style = MaterialTheme.typography.labelMedium,
            color = DeepTeal,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = stringResource(id = R.string.profile_signed_in_greeting, user.nickname),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(20.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileInfoRow(
                label = stringResource(id = R.string.profile_nickname_label),
                value = user.nickname
            )
            HorizontalDivider(color = DividerSand)
            ProfileInfoRow(
                label = stringResource(id = R.string.profile_email_label),
                value = user.email
            )
            HorizontalDivider(color = DividerSand)
            ProfileInfoRow(
                label = stringResource(id = R.string.profile_provider_label),
                value = stringResource(
                    id = when (user.authProvider) {
                        AuthProvider.EMAIL -> R.string.profile_provider_email
                        AuthProvider.GOOGLE -> R.string.profile_provider_google
                    }
                )
            )
        }
    }

    if (errorMessageResId != null) {
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(id = errorMessageResId),
            style = MaterialTheme.typography.bodyMedium,
            color = SosCrimson
        )
    }

    Spacer(modifier = Modifier.height(24.dp))

    Button(
        onClick = onLogoutClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SosCrimson,
            contentColor = SurfaceWhite
        ),
        contentPadding = PaddingValues(vertical = 14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = stringResource(id = R.string.profile_logout_button))
    }
}

@Composable
private fun ProfileInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}
