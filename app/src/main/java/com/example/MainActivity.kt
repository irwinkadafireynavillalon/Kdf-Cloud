package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.HyperLuxCrestBadge
import com.example.ui.components.MetallicBadge
import com.example.ui.components.SvgIcon
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.SecurityViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SecurityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            var isAppUnlocked by remember { mutableStateOf(false) }

            HyperLuxTheme(darkTheme = state.isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (state.appLockState.lockSelfApp && !isAppUnlocked) {
                        AppLockChallengeScreen(
                            state = state,
                            viewModel = viewModel,
                            onUnlocked = { isAppUnlocked = true }
                        )
                    } else {
                        HyperLuxApp(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun HyperLuxApp(viewModel: SecurityViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (!state.isOnboardingCompleted) {
        AppOnboardingScreen(state = state, viewModel = viewModel)
    } else {
        BackHandler(enabled = state.currentTab != 0) {
            viewModel.setTab(0)
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                HyperLuxTopBar(
                    isDark = state.isDarkMode,
                    isSentinelActive = state.isSentinelActive,
                    onToggleTheme = { viewModel.toggleTheme() },
                    onOpenOnboarding = { viewModel.reopenOnboarding() },
                    onOpenSettings = { viewModel.setTab(6) },
                    currentTab = state.currentTab,
                    onSelectTab = { viewModel.setTab(it) }
                )
            },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                // Regal Crest Background Texture (Same image used as launcher icon, app item and UI crest)
                Image(
                    painter = painterResource(id = R.drawable.ic_hyperlux_crest),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(state.suiteSettings.backgroundOpacity),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (state.currentTab) {
                        0 -> DashboardScreen(state = state, viewModel = viewModel)
                        1 -> ThreatsScreen(state = state, viewModel = viewModel)
                        2 -> PermissionsScreen(state = state, viewModel = viewModel)
                        3 -> NetworkPrivacyScreen(state = state, viewModel = viewModel)
                        4 -> RoomAuditScreen(state = state, viewModel = viewModel)
                        5 -> OptimizerAiScreen(state = state, viewModel = viewModel)
                        6 -> SuiteEditorScreen(state = state, viewModel = viewModel)
                        else -> DashboardScreen(state = state, viewModel = viewModel)
                    }
                }

                // Floating AI Assistant chat panel sits over the tab content
                AiFloatingChatPanel(state = state, viewModel = viewModel)
            }
        }
    }
}

@Composable
fun HyperLuxTopBar(
    isDark: Boolean,
    isSentinelActive: Boolean,
    onToggleTheme: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onOpenSettings: () -> Unit,
    currentTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val context = LocalContext.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = if (isDark) DarkTitaniumSurface else LightPlatinumSurface,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onOpenSettings)
            ) {
                // The exact royal crest image used as launcher and interface icon
                HyperLuxCrestBadge(
                    size = 36.dp,
                    borderWidth = 1.dp,
                    isGold = true
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "HYPER-LUX",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            color = GoldPure
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        MetallicBadge(text = "A & Ω", isGold = false)
                    }
                    Text(
                        text = if (isSentinelActive) "ESCUDO ACTIVO EN SEGUNDO PLANO" else "ESCUDO PAUSADO",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSentinelActive) CyberGreen else CyberWarning,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Asistente de Inicio & Configuración de Permisos Button
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isDark) DarkTitaniumCard else LightPlatinumCard)
                        .border(1.dp, SilverBorder, CircleShape)
                        .clickable(onClick = onOpenOnboarding)
                        .padding(7.dp)
                ) {
                    SvgIcon(
                        resourceId = R.drawable.ic_permission_gear,
                        contentDescription = "Asistente de Permisos e Inicio",
                        modifier = Modifier.size(17.dp),
                        tint = GoldMetallic
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Compartir Aplicación en formato APK Button
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isDark) DarkTitaniumCard else LightPlatinumCard)
                        .border(1.dp, GoldMetallic, CircleShape)
                        .clickable {
                            com.example.util.ApkShareHelper.shareSelfApk(context)
                        }
                        .padding(7.dp)
                ) {
                    SvgIcon(
                        resourceId = R.drawable.ic_share_app,
                        contentDescription = "Compartir APK de Hyper-LuX",
                        modifier = Modifier.size(17.dp),
                        tint = GoldGlow
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Theme Switch Button (Oro / Plata)
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isDark) TranslucentGoldLight else TranslucentSilverMedium)
                        .border(1.dp, if (isDark) GoldMetallic else SilverMedium, CircleShape)
                        .clickable(onClick = onToggleTheme)
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                        .testTag("theme_toggle_button")
                ) {
                    Text(
                        text = if (isDark) "ORO" else "PLATA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) GoldGlow else SilverSlate
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                var expandedMenu by remember { mutableStateOf(false) }

                Box {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isDark) TranslucentGoldLight else TranslucentSilverMedium)
                            .border(1.dp, if (isDark) GoldMetallic else SilverMedium, CircleShape)
                            .clickable { expandedMenu = true }
                            .padding(horizontal = 9.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menú Secciones",
                                tint = if (isDark) GoldPure else SilverDark,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when (currentTab) {
                                    0 -> "Escudo"
                                    1 -> "Amenazas"
                                    2 -> "Permisos"
                                    3 -> "Red"
                                    4 -> "Room"
                                    5 -> "Rendimiento"
                                    6 -> "Ajustes"
                                    else -> "Escudo"
                                }.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) GoldGlow else SilverDark
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = expandedMenu,
                        onDismissRequest = { expandedMenu = false },
                        modifier = Modifier
                            .background(if (isDark) DarkTitaniumSurface else LightPlatinumSurface)
                            .border(1.dp, if (isDark) GoldMetallic else SilverBorder, RoundedCornerShape(8.dp))
                    ) {
                        val items = listOf(
                            Triple(0, "Escudo Centinela", R.drawable.ic_shield_check),
                            Triple(1, "Control Amenazas", R.drawable.ic_bug_hunt),
                            Triple(2, "Centro Permisos", R.drawable.ic_permission_gear),
                            Triple(3, "Privacidad de Red", R.drawable.ic_network_cell),
                            Triple(4, "Forense Room DB", R.drawable.ic_terminal_root),
                            Triple(5, "Acelerador & IA", R.drawable.ic_performance_speed),
                            Triple(6, "Ajustes de Suite", R.drawable.ic_suite_editor)
                        )

                        items.forEach { (index, label, iconRes) ->
                            val isSelected = currentTab == index
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        SvgIcon(
                                            resourceId = iconRes,
                                            contentDescription = label,
                                            modifier = Modifier.size(16.dp),
                                            tint = if (isSelected) GoldPure else SilverMedium
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) GoldPure else (if (isDark) PlatinumLight else Color.Black)
                                        )
                                    }
                                },
                                onClick = {
                                    onSelectTab(index)
                                    expandedMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}


