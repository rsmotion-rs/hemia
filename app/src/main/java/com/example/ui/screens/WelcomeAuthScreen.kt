package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.onGoogleSignInClicked
import com.example.ui.components.FluidAuraBackground
import com.example.ui.components.GlassPillButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.MedicalDisclaimerBanner
import com.example.ui.theme.AccentHealthInfo
import com.example.ui.theme.AccentMedicine
import com.example.ui.theme.AccentWellness
import com.example.ui.theme.LocalHemiaGlass

@Composable
fun AuthWelcomeScreen(
    onAuthSuccess: () -> Unit,
    onContinueAsGuest: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val glass = LocalHemiaGlass.current

    var isSigningIn by remember { mutableStateOf(false) }
    var isCheckingSession by remember { mutableStateOf(true) }
    var authError by remember { mutableStateOf<String?>(null) }
    var visible by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = {
                isCheckingSession = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingSession = false
            },
        )
    }

    val previewHero = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hemia_welcome_hero_1798140436368)
    } else {
        null
    }

    FluidAuraBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Spacer(Modifier.height(4.dp))

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn() + slideInVertically { it / 6 },
                ) {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 28.dp,
                        accentGlow = AccentHealthInfo,
                        contentPadding = PaddingValues(10.dp),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_hemia_welcome_hero_1798140436368,
                            contentDescription = "HEMIA translucent glass wellness illustration",
                            placeholder = previewHero,
                            error = previewHero,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(22.dp)),
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "HEMIA",
                        style = MaterialTheme.typography.displaySmall,
                        color = glass.ink,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Your calm health & medicine companion, built for clarity after 40.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = glass.inkSecondary,
                        textAlign = TextAlign.Center,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FeatureHighlightChip(
                        icon = Icons.Rounded.Medication,
                        label = "Daily Meds",
                        tint = AccentMedicine,
                        modifier = Modifier.weight(1f),
                    )
                    FeatureHighlightChip(
                        icon = Icons.Rounded.HealthAndSafety,
                        label = "Clear Info",
                        tint = AccentHealthInfo,
                        modifier = Modifier.weight(1f),
                    )
                    FeatureHighlightChip(
                        icon = Icons.Rounded.AutoAwesome,
                        label = "4 AI Guides",
                        tint = AccentWellness,
                        modifier = Modifier.weight(1f),
                    )
                }

                MedicalDisclaimerBanner()

                if (authError != null) {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        accentGlow = MaterialTheme.colorScheme.error,
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "Sign-in notice",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = authError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.ink,
                            )
                        }
                    }
                }

                if (isCheckingSession || isSigningIn) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.5.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = if (isCheckingSession) "Checking your session…" else "Signing in with Google…",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.inkSecondary,
                        )
                    }
                } else {
                    GlassPillButton(
                        text = "Sign in with Google",
                        leadingIcon = Icons.Rounded.AccountCircle,
                        onClick = {
                            authError = null
                            isSigningIn = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = {
                                    isSigningIn = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isSigningIn = false
                                    authError = msg
                                },
                                onAuthCancelled = {
                                    isSigningIn = false
                                },
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("google_sign_in_button"),
                    )

                    GlassPillButton(
                        text = "Continue without Sign In",
                        leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        containerColor = glass.cardFillStrong,
                        contentColor = glass.ink,
                        onClick = onContinueAsGuest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("continue_guest_button"),
                    )
                }

                Text(
                    text = "Use privately on this device right away, or sign in with Google anytime for cloud sync.",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.inkMuted,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun FeatureHighlightChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val glass = LocalHemiaGlass.current
    LiquidGlassCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        accentGlow = tint,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = glass.ink,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun NameOnboardingScreen(
    suggestedName: String,
    onContinue: (String) -> Unit,
) {
    val glass = LocalHemiaGlass.current
    var nameInput by remember(suggestedName) {
        mutableStateOf(suggestedName.substringBefore(" ").take(40))
    }
    var isSaving by remember { mutableStateOf(false) }
    LaunchedEffect(isSaving) {
        if (isSaving) {
            kotlinx.coroutines.delay(5_000L)
            isSaving = false
        }
    }

    FluidAuraBackground(accentOverride = AccentMedicine) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Text(
                    text = "Welcome to HEMIA",
                    style = MaterialTheme.typography.displaySmall,
                    color = glass.ink,
                )
                Text(
                    text = "How should we greet you each day? You can change this anytime in Settings.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = glass.inkSecondary,
                )

                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    accentGlow = AccentMedicine,
                    strongFill = true,
                    contentPadding = PaddingValues(20.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Your preferred name",
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.ink,
                        )
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { if (it.length <= 60) nameInput = it },
                            placeholder = { Text("e.g., Margaret or David") },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (!isSaving) {
                                        isSaving = true
                                        onContinue(nameInput.ifBlank { "Friend" })
                                    }
                                }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = glass.borderHighlight.copy(alpha = 0.6f),
                                focusedTextColor = glass.ink,
                                unfocusedTextColor = glass.ink,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_name_input"),
                        )
                    }
                }

                MedicalDisclaimerBanner()

                GlassPillButton(
                    text = if (isSaving) "Saving…" else "Continue to HEMIA",
                    leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                    enabled = !isSaving,
                    onClick = {
                        isSaving = true
                        onContinue(nameInput.ifBlank { "Friend" })
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_continue_button"),
                )
            }
        }
    }
}
