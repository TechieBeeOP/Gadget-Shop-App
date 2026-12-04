package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// EkHisab / Device & Gadget Emerald Green Theme Palette (Matching Reference Screenshot)
val EkGreenPrimary = Color(0xFF00A86B)
val EkGreenDark = Color(0xFF057A55)
val EkGreenLight = Color(0xFF10B981)
val EkGreenMint = Color(0xFF34D399)
val EkGreenContainer = Color(0xFFE8F8F2)
val EkGreenSurface = Color(0xFFF0FDF4)
val EkDarkNavyCenter = Color(0xFF1E293B)


// Brand Orange Palette
val BrandOrange = Color(0xFFFF6A00)
val BrandOrangeDark = Color(0xFFE65100)
val BrandOrangeLight = Color(0xFFFF8533)
val BrandOrangeGlow = Color(0xFFFF9E59)
val BrandOrangeSubtle = Color(0xFFFFF3EB)
val BrandOrangeContainerLight = Color(0xFFFFF0E6)
val BrandOrangeContainerDark = Color(0xFF2A170B)

// App Primary Theme (Brand Orange as shown in screenshot)
val PurplePrimary = BrandOrange
val PurpleDark = BrandOrangeDark
val PurpleLight = BrandOrangeLight
val PurpleSubtle = BrandOrangeSubtle
val PurpleContainer = BrandOrangeContainerLight

// Night Mode (Orange & Deep Black) Surface Colors
val DarkBackgroundOled = Color(0xFF0F0F12)
val DarkSurfaceCharcoal = Color(0xFF17171C)
val DarkSurfaceVariant = Color(0xFF22222A)
val DarkBorder = Color(0xFF2E2E38)

// Day Mode (Orange & Crisp White) Surface Colors
val BackgroundLight = Color(0xFFF9FAFB)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFF3F4F6)

val TextPrimaryLight = Color(0xFF111827)
val TextSecondaryLight = Color(0xFF4B5563)
val TextMutedLight = Color(0xFF9CA3AF)

val BorderLight = Color(0xFFE5E7EB)
val DividerLight = Color(0xFFF1F3F5)

// Neutral Text & Element Accent - dynamically resolves to onSurface for Dark/Light mode
val TechNavy: Color
    @Composable
    get() = MaterialTheme.colorScheme.onSurface

val SurfaceDark = DarkSurfaceCharcoal

// Functional Status Colors
val StatusSuccess = Color(0xFF16A34A)
val StatusSuccessBg = Color(0xFFDCFCE7)
val StatusWarning = Color(0xFFF59E0B)
val StatusWarningBg = Color(0xFFFEF3C7)
val StatusError = Color(0xFFDC2626)
val StatusErrorBg = Color(0xFFFEE2E2)
val StatusInfo = Color(0xFF0284C7)
val StatusInfoBg = Color(0xFFE0F2FE)

// Payment Brand Colors
val BkashPink = Color(0xFFE2136E)
val NagadOrange = Color(0xFFF7931E)
val CashGreen = Color(0xFF10B981)
val CardBlue = Color(0xFF2563EB)
