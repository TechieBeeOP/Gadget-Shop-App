package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainTab
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDark
import com.example.ui.theme.BrandOrangeLight

/**
 * Floating Liquid Glass Navigation Bar.
 *
 * Implements a modern frosted translucent glassmorphic capsule that floats
 * above the scrolling content with:
 * - Liquid glass refraction and specular light border
 * - Glowing radial-amber center POS quick-action button
 * - Animated liquid pill indicator for the active navigation tab
 * - Full compliance with system navigation bar safe insets
 */
@Composable
fun FloatingLiquidGlassNavBar(
    selectedTab: MainTab,
    onTabSelect: (MainTab) -> Unit,
    onCenterPosClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.let {
        // Simple luminance check or theme detection
        it.red * 0.299f + it.green * 0.587f + it.blue * 0.114f < 0.5f
    }

    // Outer container applying navigation bar insets and bottom floating margin
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        // Liquid Glass Pill Surface
        val glassShape = RoundedCornerShape(36.dp)

        // Frosted Glass Gradient Fill
        val glassFillBrush = if (isDark) {
            Brush.verticalGradient(
                listOf(
                    Color(0xE61F1F28), // 90% opacity deep smoked glass
                    Color(0xD9171720),
                    Color(0xCC121218)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color(0xEEFFFFFF), // 93% opacity milky crystalline glass
                    Color(0xD9F9FAFC),
                    Color(0xCCF1F4F8)
                )
            )
        }

        // Specular Liquid Edge Highlight (Refraction border)
        val glassBorderBrush = if (isDark) {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.38f),
                    Color.White.copy(alpha = 0.08f),
                    BrandOrange.copy(alpha = 0.25f)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.95f),
                    Color.White.copy(alpha = 0.40f),
                    BrandOrange.copy(alpha = 0.22f)
                )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                // Outer soft diffused ambient shadow
                .shadow(
                    elevation = 16.dp,
                    shape = glassShape,
                    spotColor = if (isDark) Color(0x70000000) else Color(0x38000000),
                    ambientColor = if (isDark) Color(0x50000000) else Color(0x20000000)
                )
                // Glass Body
                .clip(glassShape)
                .background(glassFillBrush)
                .border(width = 1.2.dp, brush = glassBorderBrush, shape = glassShape)
                // Subtle top liquid reflection sheen
                .drawBehind {
                    val sheenHeight = size.height * 0.45f
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (isDark) 0.10f else 0.40f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = sheenHeight
                        ),
                        size = androidx.compose.ui.geometry.Size(size.width, sheenHeight)
                    )
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Home Tab
                LiquidNavItem(
                    tab = MainTab.HOME,
                    label = "Home",
                    icon = Icons.Default.Home,
                    isSelected = selectedTab == MainTab.HOME,
                    onClick = { onTabSelect(MainTab.HOME) },
                    testTag = "nav_tab_home",
                    modifier = Modifier.weight(1f)
                )

                // 2. Products Tab
                LiquidNavItem(
                    tab = MainTab.PRODUCTS,
                    label = "Products",
                    icon = Icons.Default.Inventory2,
                    isSelected = selectedTab == MainTab.PRODUCTS,
                    onClick = { onTabSelect(MainTab.PRODUCTS) },
                    testTag = "nav_tab_products",
                    modifier = Modifier.weight(1f)
                )

                // 3. Center Raised Liquid Amber POS Action Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    CenterLiquidPosButton(
                        onClick = onCenterPosClick,
                        isSelected = selectedTab == MainTab.POS
                    )
                }

                // 4. Reports Tab
                LiquidNavItem(
                    tab = MainTab.REPORTS,
                    label = "Reports",
                    icon = Icons.Default.Assessment,
                    isSelected = selectedTab == MainTab.REPORTS,
                    onClick = { onTabSelect(MainTab.REPORTS) },
                    testTag = "nav_tab_reports",
                    modifier = Modifier.weight(1f)
                )

                // 5. More Tab
                LiquidNavItem(
                    tab = MainTab.MORE,
                    label = "More",
                    icon = Icons.Default.GridView,
                    isSelected = selectedTab == MainTab.MORE,
                    onClick = { onTabSelect(MainTab.MORE) },
                    testTag = "nav_tab_more",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Individual Liquid Glass Navigation Item with fluid indicator pill and bounce.
 */
@Composable
private fun LiquidNavItem(
    tab: MainTab,
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Smooth spring animations for scale and offset
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.88f
            isSelected -> 1.05f
            else -> 1.0f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "nav_scale"
    )

    val activeColor = BrandOrange
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)

    val iconColor by animateColorAsState(
        targetValue = if (isSelected) activeColor else inactiveColor,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_color"
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .scale(scale)
            .padding(vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Fluid Pill Glow behind active icon
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(28.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (isSelected) {
                        BrandOrange.copy(alpha = 0.14f)
                    } else {
                        Color.Transparent
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                letterSpacing = 0.1.sp
            ),
            color = iconColor,
            maxLines = 1
        )
    }
}

/**
 * Center Glowing Liquid Amber/Orange POS Register Button.
 */
@Composable
private fun CenterLiquidPosButton(
    onClick: () -> Unit,
    isSelected: Boolean
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else if (isSelected) 1.06f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "pos_btn_scale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(52.dp)
            .scale(scale)
            // Liquid amber glowing ambient shadow
            .shadow(
                elevation = 10.dp,
                shape = CircleShape,
                spotColor = Color(0x99FF6A00),
                ambientColor = Color(0x40FF6A00)
            )
            .clip(CircleShape)
            // Glossy liquid radial gradient
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF9E59), // bright amber glow top-center
                        BrandOrange,       // signature Brand Orange
                        BrandOrangeDark    // deep burnt orange edge
                    )
                )
            )
            // Specular glass rim ring
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.75f),
                        Color.White.copy(alpha = 0.20f),
                        Color(0xFFFFB074).copy(alpha = 0.40f)
                    )
                ),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("center_pos_action_btn")
    ) {
        Icon(
            imageVector = Icons.Default.PointOfSale,
            contentDescription = "POS Cash Register",
            tint = Color.White,
            modifier = Modifier.size(26.dp)
        )
    }
}
