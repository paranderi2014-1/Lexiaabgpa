package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.theme.LexiaTheme
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.StatusResolved
import com.example.ui.viewmodel.AppTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LexiaTopBar(
    selectedTab: AppTab,
    userProfile: UserProfile,
    isAdmin: Boolean,
    isDarkTheme: Boolean,
    isVaultUnlocked: Boolean,
    onToggleProfile: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    val colors = LexiaTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (colors.isDark) colors.bg else colors.primaryBtnBg)
                            .border(1.dp, colors.gold, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "§",
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = colors.gold
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "LexIA",
                                fontFamily = PlayfairDisplayFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp,
                                color = colors.heading,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(5.dp),
                                color = colors.tagGoldBg
                            ) {
                                Text(
                                    text = "PARAGUAY",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp,
                                    color = colors.tagGoldInk,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = userProfile.label,
                            fontSize = 11.sp,
                            color = colors.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            actions = {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.avatarBg,
                    border = BorderStroke(1.dp, colors.line),
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onToggleProfile)
                        .testTag("toggle_profile_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Cambiar Perfil",
                            tint = colors.avatarInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = userProfile.shortLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.avatarInk
                        )
                    }
                }

                if (isAdmin) {
                    IconButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier.testTag("top_bar_admin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Panel de Administración",
                            tint = if (selectedTab == AppTab.ADMIN) colors.gold else colors.muted
                        )
                    }
                }

                IconButton(
                    onClick = onOpenSecurity,
                    modifier = Modifier.testTag("security_button")
                ) {
                    Icon(
                        imageVector = if (isVaultUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = "Bóveda de Seguridad",
                        tint = if (isVaultUnlocked) StatusResolved else colors.tagRedInk
                    )
                }

                IconButton(
                    onClick = onToggleDarkTheme,
                    modifier = Modifier.testTag("theme_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Cambiar Tema",
                        tint = colors.ink
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.topbar
            )
        )
        HorizontalDivider(thickness = 1.dp, color = colors.line)
    }
}

@Composable
fun LexiaBottomNavigationBar(
    selectedTab: AppTab,
    onNavigate: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LexiaTheme.colors
    val primaryTabs = listOf(
        AppTab.INICIO,
        AppTab.CHAT,
        AppTab.LEYES,
        AppTab.DESPACHO,
        AppTab.REPORTES
    )
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = colors.line)
        NavigationBar(
            containerColor = colors.card,
            tonalElevation = 0.dp
        ) {
            primaryTabs.forEach { tab ->
                val selected = selectedTab == tab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onNavigate(tab) },
                    icon = {
                        Icon(
                            imageVector = tabVector(tab),
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.tabActiveInk,
                        selectedTextColor = colors.heading,
                        indicatorColor = colors.tabActiveBg,
                        unselectedIconColor = colors.muted,
                        unselectedTextColor = colors.muted
                    ),
                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
fun LexiaNavigationRail(
    selectedTab: AppTab,
    isAdmin: Boolean,
    onNavigate: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LexiaTheme.colors
    val tabs = AppTab.entries.filter { it != AppTab.ADMIN || isAdmin }
    Row(modifier = modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = colors.card,
            modifier = Modifier.fillMaxHeight()
        ) {
            Spacer(modifier = Modifier.size(8.dp))
            tabs.forEach { tab ->
                val selected = selectedTab == tab
                NavigationRailItem(
                    selected = selected,
                    onClick = { onNavigate(tab) },
                    icon = {
                        Icon(
                            imageVector = tabVector(tab),
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = colors.tabActiveInk,
                        selectedTextColor = colors.heading,
                        indicatorColor = colors.tabActiveBg,
                        unselectedIconColor = colors.muted,
                        unselectedTextColor = colors.muted
                    ),
                    modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                )
            }
        }
        VerticalDivider(thickness = 1.dp, color = colors.line)
    }
}

private fun tabVector(tab: AppTab): ImageVector = when (tab) {
    AppTab.INICIO -> Icons.Default.Home
    AppTab.CHAT -> Icons.AutoMirrored.Filled.Chat
    AppTab.LEYES -> Icons.AutoMirrored.Filled.MenuBook
    AppTab.DESPACHO -> Icons.Default.Folder
    AppTab.REPORTES -> Icons.Default.Analytics
    AppTab.ADMIN -> Icons.Default.AdminPanelSettings
}
