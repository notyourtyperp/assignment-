package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.SplitTreatUrls
import com.example.model.AppNotification
import com.example.model.ThemeMode
import com.example.ui.theme.SplitTreatThemeTokens

object SplitTreatRoutes {
    const val HOME = "home"
    const val MY_FLAT = "my_flat"
    const val INSIGHTS = "insights"
    const val PARTY_ZONE = "party_zone"
    const val QUICK_ADD = "quick_add_expense"
    const val REJECT_PARTY_TAX = "reject_party_tax"
    const val SETTLE_UP = "settle_up"
}

@Composable
fun SplitTreatLogo(modifier: Modifier = Modifier, size: Dp = 32.dp) {
    SubcomposeAsyncImage(
        model = SplitTreatUrls.LOGO,
        contentDescription = stringResource(R.string.cd_logo),
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp)),
        contentScale = ContentScale.Fit,
        error = {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondary,
                            )
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "ST",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        },
        loading = {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
            )
        },
    )
}

@Composable
fun AvatarImage(
    url: String,
    fallbackInitial: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    fallbackContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
) {
    if (url.isBlank()) {
        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(fallbackContainerColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = fallbackInitial.trim().take(2).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.38f).sp,
            )
        }
        return
    }

    SubcomposeAsyncImage(
        model = url,
        contentDescription = contentDescription,
        modifier = modifier
            .size(size)
            .clip(CircleShape),
        contentScale = ContentScale.Crop,
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(fallbackContainerColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = fallbackInitial.take(2).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.38f).sp,
                )
            }
        },
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape),
            )
        },
    )
}

@Composable
fun SplitTreatTopBar(
    title: String,
    unreadCount: Int,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = SplitTreatThemeTokens.colors
    val headerBg = if (tokens.isDark) {
        Color(0xFF0C1322).copy(alpha = 0.94f)
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = headerBg,
        shadowElevation = if (tokens.isDark) 6.dp else 2.dp,
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SplitTreatLogo(size = 32.dp)
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("notifications_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = stringResource(R.string.cd_notifications),
                                tint = tokens.mutedText,
                            )
                        }
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 8.dp, end = 8.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.tertiaryContainer)
                                    .border(1.5.dp, headerBg, CircleShape),
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onProfileClick)
                            .testTag("profile_avatar_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        AvatarImage(
                            url = SplitTreatUrls.PROFILE_ROHAN,
                            fallbackInitial = "R",
                            contentDescription = stringResource(R.string.cd_profile),
                            size = 32.dp,
                            modifier = if (tokens.isDark) {
                                Modifier.border(
                                    1.5.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                    CircleShape,
                                )
                            } else {
                                Modifier
                            },
                        )
                    }
                }
            }
            if (tokens.isDark) {
                HorizontalDivider(color = tokens.cardBorder.copy(alpha = 0.7f), thickness = 1.dp)
            }
        }
    }
}

@Composable
fun SplitTreatStackTopBar(
    title: String,
    onBackClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = SplitTreatThemeTokens.colors
    val headerBg = if (tokens.isDark) {
        Color(0xFF0C1322).copy(alpha = 0.94f)
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = headerBg,
        shadowElevation = if (tokens.isDark) 6.dp else 2.dp,
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    SplitTreatLogo(size = 30.dp)
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onProfileClick),
                    contentAlignment = Alignment.Center,
                ) {
                    AvatarImage(
                        url = SplitTreatUrls.PROFILE_ROHAN,
                        fallbackInitial = "R",
                        contentDescription = stringResource(R.string.cd_profile),
                        size = 32.dp,
                    )
                }
            }
            if (tokens.isDark) {
                HorizontalDivider(color = tokens.cardBorder.copy(alpha = 0.7f), thickness = 1.dp)
            }
        }
    }
}

private data class BottomTabSpec(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val tag: String,
)

@Composable
fun SplitTreatBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onQuickAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = SplitTreatThemeTokens.colors
    val navBg = if (tokens.isDark) Color(0xFF0C1322).copy(alpha = 0.96f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
    val leftTabs = listOf(
        BottomTabSpec(
            SplitTreatRoutes.HOME,
            stringResource(R.string.nav_home),
            Icons.Filled.AccountBalanceWallet,
            Icons.Outlined.AccountBalanceWallet,
            "tab_home",
        ),
        BottomTabSpec(
            SplitTreatRoutes.MY_FLAT,
            stringResource(R.string.nav_my_flat),
            Icons.Filled.Apartment,
            Icons.Outlined.Apartment,
            "tab_my_flat",
        ),
    )
    val rightTabs = listOf(
        BottomTabSpec(
            SplitTreatRoutes.INSIGHTS,
            stringResource(R.string.nav_insights),
            Icons.Filled.PieChart,
            Icons.Outlined.PieChart,
            "tab_insights",
        ),
        BottomTabSpec(
            SplitTreatRoutes.PARTY_ZONE,
            stringResource(R.string.nav_party_zone),
            Icons.Filled.Celebration,
            Icons.Outlined.Celebration,
            "tab_party_zone",
        ),
    )

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = navBg,
            shadowElevation = 12.dp,
        ) {
            Column(modifier = Modifier.navigationBarsPadding()) {
                if (tokens.isDark) {
                    HorizontalDivider(color = tokens.cardBorder, thickness = 1.dp)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    leftTabs.forEach { tab ->
                        BottomBarTabItem(
                            tab = tab,
                            selected = currentRoute == tab.route,
                            onClick = { onNavigate(tab.route) },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Spacer slot for center elevated + FAB
                    Spacer(modifier = Modifier.weight(1f))

                    rightTabs.forEach { tab ->
                        BottomBarTabItem(
                            tab = tab,
                            selected = currentRoute == tab.route,
                            onClick = { onNavigate(tab.route) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Center Floating '+' FAB
        Box(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(bottom = 34.dp)
                .size(56.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = CircleShape,
                    ambientColor = MaterialTheme.colorScheme.primaryContainer,
                    spotColor = MaterialTheme.colorScheme.primaryContainer,
                )
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .then(
                    if (tokens.isDark) {
                        Modifier.border(2.dp, Color(0xFF0C1322), CircleShape)
                    } else {
                        Modifier
                    }
                )
                .clickable(onClick = onQuickAddClick)
                .testTag("fab_quick_add"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.cd_quick_add),
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@Composable
private fun BottomBarTabItem(
    tab: BottomTabSpec,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = SplitTreatThemeTokens.colors
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = tokens.mutedText
    val pillBg = if (selected) {
        if (tokens.isDark) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
        } else {
            tokens.primaryFixed
        }
    } else {
        Color.Transparent
    }
    val iconTint = if (selected) {
        if (tokens.isDark) activeColor else tokens.onPrimaryFixed
    } else {
        inactiveColor
    }

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag(tab.tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(28.dp)
                .clip(CircleShape)
                .background(pillBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                contentDescription = tab.label,
                tint = iconTint,
                modifier = Modifier.size(21.dp),
            )
        }
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) activeColor else inactiveColor,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SplitTreatCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    containerColor: Color = SplitTreatThemeTokens.colors.cardSurface,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    borderStroke: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    val effectiveBorder = borderStroke ?: if (tokens.isDark) {
        BorderStroke(1.dp, tokens.cardBorder)
    } else {
        null
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = effectiveBorder,
        shadowElevation = if (tokens.isDark) 6.dp else 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun SplitTreatFloatingToast(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = SplitTreatThemeTokens.colors
    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier,
    ) {
        if (message != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (tokens.isDark) Color(0xFF1F2937) else MaterialTheme.colorScheme.inverseSurface,
                border = if (tokens.isDark) BorderStroke(1.dp, Color(0xFF374151)) else null,
                shadowElevation = 10.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = tokens.secondaryFixed,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (tokens.isDark) Color.White else MaterialTheme.colorScheme.inverseOnSurface,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss",
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<AppNotification>,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = tokens.cardSurface,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Flat 402B Activity",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                TextButton(onClick = onMarkAllRead) {
                    Text("Mark all read", color = MaterialTheme.colorScheme.primary)
                }
            }

            notifications.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (item.isUnread) {
                        tokens.surfaceContainerHigh.copy(alpha = 0.65f)
                    } else {
                        tokens.surfaceContainerLow
                    },
                    border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = item.timeAgo,
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.mutedText,
                            )
                        }
                        Text(
                            text = item.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.mutedText,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileThemeSheet(
    currentThemeMode: ThemeMode,
    onSelectTheme: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = tokens.cardSurface,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AvatarImage(
                    url = SplitTreatUrls.PROFILE_ROHAN,
                    fallbackInitial = "R",
                    contentDescription = "Rohan Verma",
                    size = 52.dp,
                )
                Column {
                    Text(
                        text = "Rohan Verma",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Flat 402B • Indiranagar • Owner",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedText,
                    )
                }
            }

            HorizontalDivider(color = tokens.cardBorder)

            Text(
                text = "Appearance",
                style = MaterialTheme.typography.labelLarge,
                color = tokens.mutedText,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    val selected = currentThemeMode == mode
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectTheme(mode) }
                            .testTag("theme_mode_${mode.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else tokens.surfaceContainerLow,
                        border = if (!selected && tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val icon = when (mode) {
                                ThemeMode.LIGHT -> Icons.Filled.LightMode
                                ThemeMode.DARK -> Icons.Filled.DarkMode
                                ThemeMode.SYSTEM -> Icons.Filled.Notifications
                            }
                            if (mode != ThemeMode.SYSTEM) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFlatmateSheet(
    flatName: String,
    inviteCode: String,
    inviteLink: String,
    onAddFlatmate: (fullName: String, phoneNumber: String?, sourceLabel: String) -> Unit,
    onShowToast: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = SplitTreatThemeTokens.colors
    val context = LocalContext.current

    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current

    var manualName by remember { mutableStateOf("") }
    var manualPhone by remember { mutableStateOf("") }

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val contactUri = result.data?.data ?: return@rememberLauncherForActivityResult
        try {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
            )
            context.contentResolver.query(contactUri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                    val phoneIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    val pickedName = if (nameIdx >= 0) cursor.getString(nameIdx) else null
                    val pickedPhone = if (phoneIdx >= 0) cursor.getString(phoneIdx) else null
                    if (!pickedName.isNullOrBlank()) {
                        onAddFlatmate(pickedName, pickedPhone, "Contacts")
                        onDismiss()
                    } else {
                        onShowToast("Selected contact had no display name")
                    }
                }
            }
        } catch (_: Exception) {
            onShowToast("Couldn't read contact — enter name & phone below")
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = tokens.cardSurface,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (tokens.isDark) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                            else tokens.primaryFixed,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.PersonAdd,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column {
                    Text(
                        text = "Add Person to $flatName",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Share an invite link, pick a contact, or add directly",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.mutedText,
                    )
                }
            }

            // Option 1: Share Invite Link
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = tokens.surfaceContainerLow,
                border = if (tokens.isDark) BorderStroke(1.dp, tokens.cardBorder) else null,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Link,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Shareable Flat Invite Link",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = tokens.secondaryFixed,
                        ) {
                            Text(
                                text = inviteCode,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.onSecondaryFixed,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = tokens.cardSurface,
                        border = BorderStroke(1.dp, tokens.cardBorder),
                    ) {
                        Text(
                            text = inviteLink,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(inviteLink))
                                onShowToast("Invite link copied! Share it on WhatsApp or SMS.")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_invite_link_button"),
                            shape = CircleShape,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Copy Link")
                        }

                        Button(
                            onClick = {
                                val shareMessage =
                                    "Join $flatName on SplitTreat so we can split rent, groceries & weekend treats!\nInvite Link: $inviteLink\nCode: $inviteCode"
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Join $flatName on SplitTreat")
                                    putExtra(Intent.EXTRA_TEXT, shareMessage)
                                }
                                context.startActivity(
                                    Intent.createChooser(sendIntent, "Share Flat Invite Link"),
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_invite_link_button"),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = Color.White,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Share Link", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Option 2: Pick From Device Contacts (Zero-Permission System Picker)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        val pickIntent = Intent(
                            Intent.ACTION_PICK,
                            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        )
                        try {
                            contactPickerLauncher.launch(pickIntent)
                        } catch (_: Exception) {
                            onShowToast("No Contacts app found — add name & phone below")
                        }
                    }
                    .testTag("pick_from_contacts_button"),
                shape = RoundedCornerShape(16.dp),
                color = tokens.positiveGreenBg,
                border = BorderStroke(1.dp, tokens.positiveGreen.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(tokens.positiveGreen),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Contacts,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "Add from Phone Contacts",
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.positiveGreenText,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Pick a contact without sharing your whole address book",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.positiveGreenText.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = tokens.cardBorder)

            // Option 3: Quick Add By Name & Phone
            Text(
                text = "Or Add Manually",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )

            OutlinedTextField(
                value = manualName,
                onValueChange = { manualName = it },
                label = { Text("Flatmate Name (e.g. Kabir Nair)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manual_flatmate_name_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = tokens.surfaceContainerLow,
                    unfocusedContainerColor = tokens.surfaceContainerLow,
                ),
            )

            OutlinedTextField(
                value = manualPhone,
                onValueChange = { manualPhone = it },
                label = { Text("Phone or UPI ID (Optional)") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manual_flatmate_phone_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = tokens.surfaceContainerLow,
                    unfocusedContainerColor = tokens.surfaceContainerLow,
                ),
            )

            Button(
                onClick = {
                    if (manualName.isNotBlank()) {
                        onAddFlatmate(manualName, manualPhone, "Direct Add")
                        onDismiss()
                    }
                },
                enabled = manualName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("confirm_add_flatmate_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = Color.White,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.PersonAdd,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Add to $flatName Expenses", fontWeight = FontWeight.Bold)
            }
        }
    }
}
