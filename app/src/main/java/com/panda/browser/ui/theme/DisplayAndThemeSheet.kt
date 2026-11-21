package com.panda.browser.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.StayCurrentPortrait
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panda.browser.data.AnimationSpeed
import com.panda.browser.data.BrowserSettings
import com.panda.browser.data.ToolbarPosition
import com.panda.browser.util.HapticsManager

/**
 * Dedicated full-page sheet combining Display, Themes, Appearance, Animations, and Haptics.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisplayAndThemeSheet(
    visible: Boolean,
    settings: BrowserSettings,
    onDismiss: () -> Unit,
    onOpenLanguageDialog: () -> Unit,
    onOpenCustomizeToolbar: () -> Unit = {}
) {
    if (!visible) return

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }
    var infoDialogMessage by remember { mutableStateOf<String?>(null) }

    fun triggerTapHaptic() {
        HapticsManager.performTap(context, settings.hapticIntensity)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Surface(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.outlineVariant
            ) {}
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .drawVerticalScrollbar(scrollState)
                .verticalScroll(scrollState)
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Display, Theme & Haptics",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Personalize colors, AMOLED black, display notch, animation refresh rate, and vibration.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 1. Theme & Appearance Section
            Text(
                text = "Theme & Appearance",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // System / Light / Dark Mode selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemeOptionChip(
                            label = "System",
                            isSelected = settings.themeMode == "SYSTEM",
                            onClick = {
                                triggerTapHaptic()
                                settings.themeMode = "SYSTEM"
                            },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeOptionChip(
                            label = "Light",
                            isSelected = settings.themeMode == "LIGHT",
                            onClick = {
                                triggerTapHaptic()
                                settings.themeMode = "LIGHT"
                            },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeOptionChip(
                            label = "Dark",
                            isSelected = settings.themeMode == "DARK",
                            onClick = {
                                triggerTapHaptic()
                                settings.themeMode = "DARK"
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Pure Black AMOLED toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClick(cornerRadius = 12.dp) {
                                triggerTapHaptic()
                                settings.isAmoledBlack = !settings.isAmoledBlack
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black)
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Pure Black (AMOLED)",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    BouncyIconButton(
                                        onClick = {
                                            triggerTapHaptic()
                                            infoDialogTitle = "Pure Black (AMOLED)"
                                            infoDialogMessage = "Turns all browser background surfaces into true #000000 black, shutting down pixels on OLED/AMOLED screens for superior contrast and battery conservation."
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = "Info",
                                            tint = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (settings.isAmoledBlack) "On — Shuts down pixels on OLED screens" else "Off — Material dark surfaces",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.isAmoledBlack,
                            onCheckedChange = {
                                triggerTapHaptic()
                                settings.isAmoledBlack = it
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Color Palette heading
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Colorize,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Color Palette",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        BouncyIconButton(
                            onClick = {
                                triggerTapHaptic()
                                infoDialogTitle = "Color Palette"
                                infoDialogMessage = "Choose between Material You (colors extracted from your Android wallpaper) or Custom Colors (custom RGB & pasteable Hex code)."
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "Info",
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemeOptionChip(
                            label = "Material You",
                            isSelected = settings.colorStyle == "MATERIAL_3",
                            onClick = {
                                triggerTapHaptic()
                                settings.colorStyle = "MATERIAL_3"
                            },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeOptionChip(
                            label = "Custom Colors",
                            isSelected = settings.colorStyle == "CUSTOM_ACCENT",
                            onClick = {
                                triggerTapHaptic()
                                settings.colorStyle = "CUSTOM_ACCENT"
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Custom RGB and Hex controls if Custom is chosen
                    AnimatedVisibility(visible = settings.colorStyle == "CUSTOM_ACCENT") {
                        Column(modifier = Modifier.padding(top = 16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(settings.getCustomAccentColor())
                                )
                                OutlinedTextField(
                                    value = settings.customHexInput,
                                    onValueChange = { input ->
                                        settings.applyHexColor(input)
                                    },
                                    label = { Text("Hex Color Code") },
                                    prefix = { Text("#") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text("Red: ${settings.customAccentColorR}", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = settings.customAccentColorR.toFloat(),
                                onValueChange = {
                                    settings.customAccentColorR = it.toInt()
                                    settings.customHexInput = String.format("%02X%02X%02X", settings.customAccentColorR, settings.customAccentColorG, settings.customAccentColorB)
                                },
                                valueRange = 0f..255f,
                                colors = SliderDefaults.colors(thumbColor = Color.Red, activeTrackColor = Color.Red.copy(alpha = 0.7f))
                            )

                            Text("Green: ${settings.customAccentColorG}", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = settings.customAccentColorG.toFloat(),
                                onValueChange = {
                                    settings.customAccentColorG = it.toInt()
                                    settings.customHexInput = String.format("%02X%02X%02X", settings.customAccentColorR, settings.customAccentColorG, settings.customAccentColorB)
                                },
                                valueRange = 0f..255f,
                                colors = SliderDefaults.colors(thumbColor = Color.Green, activeTrackColor = Color.Green.copy(alpha = 0.7f))
                            )

                            Text("Blue: ${settings.customAccentColorB}", style = MaterialTheme.typography.labelSmall)
                            Slider(
                                value = settings.customAccentColorB.toFloat(),
                                onValueChange = {
                                    settings.customAccentColorB = it.toInt()
                                    settings.customHexInput = String.format("%02X%02X%02X", settings.customAccentColorR, settings.customAccentColorG, settings.customAccentColorB)
                                },
                                valueRange = 0f..255f,
                                colors = SliderDefaults.colors(thumbColor = Color.Blue, activeTrackColor = Color.Blue.copy(alpha = 0.7f))
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Animation Profile Section (Item 8)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Animation,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Animation Speed",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                BouncyIconButton(
                    onClick = {
                        triggerTapHaptic()
                        infoDialogTitle = "Animation Speed & Refresh Rate"
                        infoDialogMessage = "• Off: Disables all transitions for instant screen updates. Recommended for ultra-low power or older devices.\n\n• Smooth (Default): Standard responsive spring physics balanced for 60Hz displays.\n\n• Hyper Smooth: Ultra-fluid, high-responsiveness spring curves designed to feel like butter on 90Hz, 120Hz, and 144Hz high refresh rate AMOLED displays."
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Info",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = settings.animationSpeed.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeOptionChip(
                        label = "Off",
                        isSelected = settings.animationSpeed == AnimationSpeed.OFF,
                        onClick = {
                            triggerTapHaptic()
                            settings.animationSpeed = AnimationSpeed.OFF
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeOptionChip(
                        label = "Smooth",
                        isSelected = settings.animationSpeed == AnimationSpeed.SMOOTH,
                        onClick = {
                            triggerTapHaptic()
                            settings.animationSpeed = AnimationSpeed.SMOOTH
                        },
                        modifier = Modifier.weight(1.2f)
                    )
                    ThemeOptionChip(
                        label = "Hyper Smooth",
                        isSelected = settings.animationSpeed == AnimationSpeed.HYPER_SMOOTH,
                        onClick = {
                            triggerTapHaptic()
                            settings.animationSpeed = AnimationSpeed.HYPER_SMOOTH
                        },
                        modifier = Modifier.weight(1.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Haptic Feedback Intensity
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Vibration,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Vibration Strength",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                BouncyIconButton(
                    onClick = {
                        triggerTapHaptic()
                        infoDialogTitle = "Haptic Feedback"
                        infoDialogMessage = "Controls physical vibration impulses when toggling settings, loading pages, or using back/forward navigation."
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Info",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Controls physical tactile impulses when interacting with toggles and menus.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemeOptionChip(
                        label = "Off",
                        isSelected = settings.hapticIntensity == HapticsManager.Intensity.OFF,
                        onClick = {
                            triggerTapHaptic()
                            settings.hapticIntensity = HapticsManager.Intensity.OFF
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeOptionChip(
                        label = "Soft",
                        isSelected = settings.hapticIntensity == HapticsManager.Intensity.SOFT,
                        onClick = {
                            settings.hapticIntensity = HapticsManager.Intensity.SOFT
                            triggerTapHaptic()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeOptionChip(
                        label = "Moderate",
                        isSelected = settings.hapticIntensity == HapticsManager.Intensity.MODERATE,
                        onClick = {
                            settings.hapticIntensity = HapticsManager.Intensity.MODERATE
                            triggerTapHaptic()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeOptionChip(
                        label = "Hard",
                        isSelected = settings.hapticIntensity == HapticsManager.Intensity.HARD,
                        onClick = {
                            settings.hapticIntensity = HapticsManager.Intensity.HARD
                            triggerTapHaptic()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Display & Layout Section
            Text(
                text = "Display & Layout",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Address Bar & Toolbar Layout Selector
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ViewStream,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Address Bar & Toolbar Layout",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        BouncyIconButton(
                            onClick = {
                                triggerTapHaptic()
                                infoDialogTitle = "Toolbar Layout"
                                infoDialogMessage = "• Floating Bottom (Default): Modern, thumb-friendly floating pill toolbar anchored to the bottom. Shrinks on scroll and supports flick-to-hide gestures.\n\n• Classic Top: Traditional edge-to-edge browser layout with top address bar and dedicated bottom navigation bar."
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "Info",
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (settings.toolbarPosition == ToolbarPosition.BOTTOM) "Floating Bottom (Thumb-friendly & gesture-docked)" else "Classic Top (Docked edge-to-edge with bottom tools)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeOptionChip(
                            label = "Floating Bottom",
                            isSelected = settings.toolbarPosition == ToolbarPosition.BOTTOM,
                            fontSize = 11.5.sp,
                            horizontalPadding = 4.dp,
                            onClick = {
                                triggerTapHaptic()
                                settings.toolbarPosition = ToolbarPosition.BOTTOM
                                settings.saveToPreferences(context)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeOptionChip(
                            label = "Classic Top",
                            isSelected = settings.toolbarPosition == ToolbarPosition.TOP,
                            fontSize = 11.5.sp,
                            horizontalPadding = 4.dp,
                            onClick = {
                                triggerTapHaptic()
                                settings.toolbarPosition = ToolbarPosition.TOP
                                settings.saveToPreferences(context)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Use Notch Area Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClick(cornerRadius = 12.dp) {
                                triggerTapHaptic()
                                settings.useNotchArea = !settings.useNotchArea
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.StayCurrentPortrait,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Use Notch Area",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    BouncyIconButton(
                                        onClick = {
                                            triggerTapHaptic()
                                            infoDialogTitle = "Use Notch Area"
                                            infoDialogMessage = "Extends the web view all the way to the top of your display, rendering behind the camera cutout for seamless edge-to-edge immersion."
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = "Info",
                                            tint = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (settings.useNotchArea) "Active — Web view renders behind camera cutout" else "Off — Top status bar margin reserved",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.useNotchArea,
                            onCheckedChange = {
                                triggerTapHaptic()
                                settings.useNotchArea = it
                            }
                        )
                    }

                    // Nested: Hide Status Bar in Webpage
                    AnimatedVisibility(visible = settings.useNotchArea) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .bouncyClick(cornerRadius = 12.dp) {
                                        triggerTapHaptic()
                                        settings.hideStatusBarInWebpage = !settings.hideStatusBarInWebpage
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Fullscreen,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Hide Status Bar in Webpage",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (settings.hideStatusBarInWebpage) "Status bar hidden while browsing" else "System time & battery visible",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = settings.hideStatusBarInWebpage,
                                    onCheckedChange = {
                                        triggerTapHaptic()
                                        settings.hideStatusBarInWebpage = it
                                    }
                                )
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Language Selection Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClick(cornerRadius = 12.dp) {
                                triggerTapHaptic()
                                onOpenLanguageDialog()
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Language",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    BouncyIconButton(
                                        onClick = {
                                            triggerTapHaptic()
                                            infoDialogTitle = "Language Settings"
                                            infoDialogMessage = "Websites and search results will be displayed in your chosen language. System default and English are preinstalled. Other languages can be downloaded on-demand."
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = "Info",
                                            tint = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = settings.getSelectedLanguage().displayName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    if (infoDialogTitle != null && infoDialogMessage != null) {
        AlertDialog(
            onDismissRequest = {
                triggerTapHaptic()
                infoDialogTitle = null
                infoDialogMessage = null
            },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline
                )
            },
            title = {
                Text(text = infoDialogTitle ?: "", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(text = infoDialogMessage ?: "", style = MaterialTheme.typography.bodyMedium)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        triggerTapHaptic()
                        infoDialogTitle = null
                        infoDialogMessage = null
                    }
                ) {
                    Text("Got it")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}
