package com.joel.resolutions.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

/** Primary pill/button ink: near-black in light mode, crisp white-silver in dark mode. */
@Composable
fun iWillPrimaryInk(): Color = if (LocalIsDarkTheme.current) Color(0xFFE8ECEF) else IWillColors.Ink

@Composable
fun iWillOnPrimaryInk(): Color = if (LocalIsDarkTheme.current) Color(0xFF101517) else Color.White

/** Uppercase tracked section header matching iWill ("YOUR HABITS", "NOTIFICATIONS", "HOW OFTEN?"). */
@Composable
fun IWillEyebrow(text: String, modifier: Modifier = Modifier) {
    val isDark = LocalIsDarkTheme.current
    Text(
        text = text.uppercase(Locale.getDefault()),
        modifier = modifier.padding(start = 6.dp),
        color = if (isDark) Color(0xFFB4C0C4) else IWillColors.InkSoft,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.9.sp
    )
}

/** Soft mint card (Quote, highlighted tip, selected option). */
@Composable
fun IWillMintCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(IWillMetrics.CardRadius),
    border: BorderStroke? = null,
    content: @Composable () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    Surface(
        modifier = modifier,
        color = if (isDark) Color(0xFF0F3830) else IWillColors.MintSoft.copy(alpha = 0.92f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = shape,
        border = border,
        shadowElevation = 0.dp,
        content = content
    )
}

/** Circular white action disc used in the top-right header bar. */
@Composable
fun IWillHeaderDisc(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color? = null,
    size: Dp = 44.dp
) {
    val isDark = LocalIsDarkTheme.current
    Surface(
        modifier = Modifier
            .size(size)
            .shadow(if (isDark) 4.dp else 5.dp, CircleShape, clip = false)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        color = if (isDark) IWillColors.DarkGlassStrong else IWillColors.GlassStrong,
        shape = CircleShape,
        border = BorderStroke(1.dp, if (isDark) IWillColors.DarkGlassBorder else Color.White)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                icon,
                contentDescription = contentDescription,
                tint = tint ?: if (isDark) Color(0xFFE8ECEF) else IWillColors.Ink,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

/** 44dp circular pastel mint icon disc shown on Settings / Progress / Option rows. */
@Composable
fun IWillIconDisc(
    icon: ImageVector,
    background: Color? = null,
    tint: Color? = null,
    size: Dp = 44.dp,
    iconSize: Dp = 21.dp
) {
    val isDark = LocalIsDarkTheme.current
    Box(
        Modifier
            .size(size)
            .background(
                background ?: if (isDark) Color(0xFF17443B) else IWillColors.MintDisc,
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = tint ?: if (isDark) Color(0xFFA0EEDD) else IWillColors.Ink,
            modifier = Modifier.size(iconSize)
        )
    }
}

/** Hairline divider used inside grouped white Settings/Progress cards. */
@Composable
fun IWillRowDivider() {
    val isDark = LocalIsDarkTheme.current
    HorizontalDivider(
        color = if (isDark) Color(0xFF233034) else IWillColors.Outline,
        thickness = 1.dp
    )
}

/** Solid black-pill / white-pill selector matching iWill's "Specific time(s)", "Every day", "AM/PM". */
@Composable
fun IWillChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val bg by animateColorAsState(
        targetValue = when {
            selected -> iWillPrimaryInk()
            isDark -> IWillColors.DarkGlassStrong
            else -> Color.White
        },
        animationSpec = tween(160),
        label = "choice-pill-bg"
    )
    val fg by animateColorAsState(
        targetValue = when {
            selected -> iWillOnPrimaryInk()
            isDark -> Color(0xFFE8ECEF)
            else -> IWillColors.Ink
        },
        animationSpec = tween(160),
        label = "choice-pill-fg"
    )
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(IWillMetrics.RadiusPill))
            .clickable(onClick = onClick),
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(IWillMetrics.RadiusPill),
        shadowElevation = if (selected) 2.dp else 1.dp
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label,
                color = fg,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

/** Dashed-border quick suggestion chip matching iWill's "+ Drink some water" pills. */
@Composable
fun IWillDashedSuggestionPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val strokeColor = if (isDark) Color(0xFF5D7A7A) else Color(0xFF7D9396)
    val ink = if (isDark) Color(0xFFE8ECEF) else IWillColors.Ink
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(IWillMetrics.RadiusPill))
            .drawBehind {
                drawRoundRect(
                    color = strokeColor,
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                    style = Stroke(
                        width = 1.6.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                )
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Add, contentDescription = null, tint = ink, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = ink, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

/** Sleek iWill pill toggle switch (dark track + crisp white circular thumb). */
@Composable
fun IWillSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val track by animateColorAsState(
        targetValue = when {
            checked && isDark -> IWillColors.Mint
            checked -> IWillColors.Ink
            isDark -> Color(0xFF2D393D)
            else -> Color(0xFFD5DCDE)
        },
        animationSpec = tween(180),
        label = "iwill-switch-track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 560f),
        label = "iwill-switch-thumb"
    )
    Box(
        Modifier
            .width(50.dp)
            .height(30.dp)
            .clip(CircleShape)
            .background(track)
            .clickable { onCheckedChange(!checked) }
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .shadow(2.dp, CircleShape)
                .background(if (checked && isDark) IWillColors.Ink else Color.White, CircleShape)
        )
    }
}

/** Selectable option card matching iWill's "Photo proof" / "No proof" rows. */
@Composable
fun IWillSelectOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val bg = when {
        selected && isDark -> Color(0xFF123F35)
        selected -> IWillColors.MintSoft.copy(alpha = 0.85f)
        isDark -> IWillColors.DarkGlassStrong
        else -> IWillColors.GlassStrong
    }
    val border = if (selected) {
        BorderStroke(1.6.dp, if (isDark) IWillColors.Mint else IWillColors.Ink)
    } else {
        BorderStroke(1.dp, if (isDark) IWillColors.DarkGlassBorder else Color.White)
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(IWillMetrics.CardRadius))
            .clickable(onClick = onClick),
        color = bg,
        shape = RoundedCornerShape(IWillMetrics.CardRadius),
        border = border,
        shadowElevation = 0.dp
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IWillIconDisc(
                icon = icon,
                background = if (selected) {
                    if (isDark) Color(0xFF0E2B24) else Color.White
                } else {
                    if (isDark) Color(0xFF203033) else IWillColors.DoneFill
                }
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    subtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
            Spacer(Modifier.width(10.dp))
            if (selected) {
                Box(
                    Modifier
                        .size(26.dp)
                        .background(if (isDark) IWillColors.Mint else IWillColors.Ink, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = if (isDark) IWillColors.Ink else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                Box(
                    Modifier
                        .size(26.dp)
                        .border(1.6.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
                )
            }
        }
    }
}

/** Stacked pastel rounded folder-tab cards matching iWill's empty Home hero illustration. */
@Composable
fun IWillStackedFoldersIllustration(modifier: Modifier = Modifier) {
    val isDark = LocalIsDarkTheme.current
    val blueFill = if (isDark) Color(0xFF234054) else Color(0xFFCDE5F7)
    val purpleFill = if (isDark) Color(0xFF3A2C52) else Color(0xFFD5B9F4)
    val yellowFill = if (isDark) Color(0xFF4C4319) else Color(0xFFFFF066)
    val lineColor = if (isDark) Color(0x55FFFFFF) else Color(0x2817191B)
    val iconColor = if (isDark) Color(0xFFE8ECEF) else IWillColors.Ink

    Box(modifier.size(width = 270.dp, height = 160.dp), contentAlignment = Alignment.Center) {
        // Back-left sky folder
        FolderMiniCard(
            fill = blueFill,
            icon = Icons.Outlined.Description,
            iconTint = iconColor,
            lineColor = lineColor,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 8.dp, y = (-6).dp)
                .rotate(-10f)
                .size(width = 148.dp, height = 98.dp)
        )
        // Back-right lavender folder
        FolderMiniCard(
            fill = purpleFill,
            icon = Icons.Outlined.WaterDrop,
            iconTint = iconColor,
            lineColor = lineColor,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-10).dp, y = 2.dp)
                .rotate(8f)
                .size(width = 166.dp, height = 104.dp)
        )
        // Front yellow folder
        FolderMiniCard(
            fill = yellowFill,
            icon = Icons.Outlined.Bed,
            iconTint = iconColor,
            lineColor = lineColor,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(x = (-6).dp, y = (-8).dp)
                .rotate(-4f)
                .size(width = 178.dp, height = 102.dp)
        )
        // Sparkle star
        Icon(
            Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-6).dp, y = (-10).dp)
                .size(22.dp)
        )
    }
}

@Composable
private fun FolderMiniCard(
    fill: Color,
    icon: ImageVector,
    iconTint: Color,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        // Folder tab
        Box(
            Modifier
                .padding(start = 10.dp)
                .size(width = 52.dp, height = 22.dp)
                .background(fill, RoundedCornerShape(topStart = 12.dp, topEnd = 14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(14.dp))
        }
        // Folder body
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(fill, RoundedCornerShape(topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp, topStart = 6.dp))
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(Modifier.fillMaxWidth(0.85f).height(8.dp).background(lineColor, CircleShape))
                Box(Modifier.fillMaxWidth(0.60f).height(8.dp).background(lineColor, CircleShape))
            }
        }
    }
}

/** Grouped row used inside white 30dp Settings / Stats cards. */
@Composable
fun IWillSettingRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconBg: Color? = null,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            IWillIconDisc(icon = icon, background = iconBg)
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(10.dp))
            trailing()
        } else if (onClick != null) {
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/** Cute glowing coral-orange flame badge with check matching iWill's top-left Home mark. */
@Composable
fun IWillFlameLogoBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .shadow(4.dp, CircleShape)
            .background(Color(0xFFFFEFEA), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(30.dp)) {
            drawCircle(
                color = Color(0xFFFF7A66),
                radius = size.minDimension * 0.44f
            )
            drawCircle(
                color = Color(0xFFFFB28E),
                radius = size.minDimension * 0.28f
            )
        }
        Icon(
            Icons.Default.Check,
            contentDescription = null,
            tint = IWillColors.Ink,
            modifier = Modifier.size(18.dp)
        )
    }
}
