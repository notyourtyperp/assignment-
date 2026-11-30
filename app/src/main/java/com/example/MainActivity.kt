package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AddFlatmateSheet
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.ProfileThemeSheet
import com.example.ui.components.SplitTreatBottomBar
import com.example.ui.components.SplitTreatFloatingToast
import com.example.ui.components.SplitTreatRoutes
import com.example.ui.components.SplitTreatStackTopBar
import com.example.ui.components.SplitTreatTopBar
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.MyFlatScreen
import com.example.ui.screens.PartyZoneScreen
import com.example.ui.screens.QuickAddExpenseScreen
import com.example.ui.screens.RejectPartyTaxScreen
import com.example.ui.screens.SettleUpScreen
import com.example.ui.theme.SplitTreatTheme
import com.example.viewmodel.SplitTreatViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val deepLinkPerson = extractJoinName(intent)
        setContent {
            SplitTreatAppRoot(initialDeepLinkJoinName = deepLinkPerson)
        }
    }

    private fun extractJoinName(intent: Intent?): String? {
        val data = intent?.data ?: return null
        if (data.scheme == "splittreat" && data.host == "join") {
            return data.getQueryParameter("name")?.takeIf { it.isNotBlank() } ?: "Invited Flatmate"
        }
        return null
    }
}

@Composable
fun SplitTreatAppRoot(
    initialDeepLinkJoinName: String? = null,
    viewModel: SplitTreatViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: SplitTreatRoutes.HOME

    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showInviteSheet by remember { mutableStateOf(false) }

    LaunchedEffect(initialDeepLinkJoinName) {
        if (!initialDeepLinkJoinName.isNullOrBlank()) {
            viewModel.addFlatmate(initialDeepLinkJoinName, sourceLabel = "Invite Link")
            navController.navigate(SplitTreatRoutes.MY_FLAT) {
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(uiState.toastMessage) {
        if (uiState.toastMessage != null) {
            delay(2800L)
            viewModel.dismissToast()
        }
    }

    val isMainTab = currentRoute in setOf(
        SplitTreatRoutes.HOME,
        SplitTreatRoutes.MY_FLAT,
        SplitTreatRoutes.INSIGHTS,
        SplitTreatRoutes.PARTY_ZONE,
    )

    fun navigateToTab(route: String) {
        if (currentRoute == route) return
        navController.navigate(route) {
            popUpTo(SplitTreatRoutes.HOME) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    SplitTreatTheme(themeMode = uiState.themeMode) {
        val topBarTitle = when (currentRoute) {
            SplitTreatRoutes.HOME -> stringResource(R.string.app_name)
            SplitTreatRoutes.MY_FLAT -> stringResource(R.string.nav_my_flat)
            SplitTreatRoutes.INSIGHTS -> stringResource(R.string.nav_insights)
            SplitTreatRoutes.PARTY_ZONE -> stringResource(R.string.party_title)
            SplitTreatRoutes.QUICK_ADD -> stringResource(R.string.quick_add_title)
            SplitTreatRoutes.REJECT_PARTY_TAX -> stringResource(R.string.reject_title)
            SplitTreatRoutes.SETTLE_UP -> stringResource(R.string.settle_title)
            else -> stringResource(R.string.app_name)
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.surface,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    if (isMainTab) {
                        SplitTreatTopBar(
                            title = topBarTitle,
                            unreadCount = uiState.unreadNotificationCount,
                            onNotificationsClick = { showNotificationsSheet = true },
                            onProfileClick = { showProfileSheet = true },
                        )
                    } else {
                        SplitTreatStackTopBar(
                            title = topBarTitle,
                            onBackClick = { navController.popBackStack() },
                            onProfileClick = { showProfileSheet = true },
                        )
                    }
                },
                bottomBar = {
                    if (isMainTab) {
                        SplitTreatBottomBar(
                            currentRoute = currentRoute,
                            onNavigate = ::navigateToTab,
                            onQuickAddClick = {
                                navController.navigate(SplitTreatRoutes.QUICK_ADD)
                            },
                        )
                    }
                },
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = SplitTreatRoutes.HOME,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = innerPadding.calculateTopPadding()),
                ) {
                    composable(SplitTreatRoutes.HOME) {
                        HomeScreen(
                            uiState = uiState,
                            onCycleMonth = viewModel::cycleMonthHome,
                            onSelectDonutSlice = viewModel::selectDonutSlice,
                            onOpenAnalysis = { navigateToTab(SplitTreatRoutes.INSIGHTS) },
                            onToggleSeeAll = viewModel::toggleShowAllTransactions,
                            onClaimTreat = viewModel::claimWeekendTreat,
                            onShowInfoToast = viewModel::showToast,
                        )
                    }

                    composable(SplitTreatRoutes.MY_FLAT) {
                        MyFlatScreen(
                            uiState = uiState,
                            onSettleUpClick = { navController.navigate(SplitTreatRoutes.SETTLE_UP) },
                            onNudgeVikram = viewModel::nudgeVikram,
                            onApproveExpense = viewModel::approvePendingExpense,
                            onRejectExpenseClick = { navController.navigate(SplitTreatRoutes.REJECT_PARTY_TAX) },
                            onToggleViewAllBills = viewModel::toggleShowAllSharedBills,
                            onFlatSwitcherClick = {
                                viewModel.showToast("Active Flat: ${uiState.flatName} • Indiranagar, Bengaluru")
                            },
                            onOpenInviteSheet = { showInviteSheet = true },
                        )
                    }

                    composable(SplitTreatRoutes.INSIGHTS) {
                        InsightsScreen(
                            uiState = uiState,
                            onStepMonth = viewModel::stepInsightsMonth,
                            onSelectFilter = viewModel::setInsightsFilter,
                            onSelectTab = viewModel::setInsightsTab,
                            onUpdateBudgetCaps = viewModel::updateBudgetCaps,
                            onRecordDirectPayment = viewModel::recordDirectPayment,
                        )
                    }

                    composable(SplitTreatRoutes.PARTY_ZONE) {
                        PartyZoneScreen(
                            uiState = uiState,
                            onSelectTreat = viewModel::selectTreat,
                            onCheekyNoteChange = viewModel::updateCheekyNote,
                            onAttachPhoto = viewModel::setAttachedPhoto,
                            onSendPartyRequest = viewModel::sendPartyDeliveredRequest,
                            onConfirmVikramParty = viewModel::confirmVikramParty,
                        )
                    }

                    composable(SplitTreatRoutes.QUICK_ADD) {
                        QuickAddExpenseScreen(
                            uiState = uiState,
                            onCancel = { navController.popBackStack() },
                            onSubmitExpense = { title, amount, isShared, category, isRecurring, memberIds ->
                                viewModel.addExpense(
                                    title = title,
                                    amount = amount,
                                    isShared = isShared,
                                    category = category,
                                    isRecurring = isRecurring,
                                    selectedMemberIds = memberIds,
                                )
                                navController.popBackStack()
                            },
                            onAddFlatmate = viewModel::addFlatmate,
                            onShowToast = viewModel::showToast,
                        )
                    }

                    composable(SplitTreatRoutes.REJECT_PARTY_TAX) {
                        RejectPartyTaxScreen(
                            uiState = uiState,
                            onConfirmReject = { reason ->
                                viewModel.rejectPendingExpense(reason)
                            },
                            onCancel = { navController.popBackStack() },
                            onGoToPartyZone = {
                                navController.popBackStack()
                                navigateToTab(SplitTreatRoutes.PARTY_ZONE)
                            },
                        )
                    }

                    composable(SplitTreatRoutes.SETTLE_UP) {
                        SettleUpScreen(
                            uiState = uiState,
                            onSettleItem = viewModel::settleUpItem,
                            onAddRecurringBill = viewModel::addRecurringBill,
                            onShowToast = viewModel::showToast,
                        )
                    }
                }
            }

            SplitTreatFloatingToast(
                message = uiState.toastMessage,
                onDismiss = viewModel::dismissToast,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = if (isMainTab) 96.dp else 20.dp),
            )
        }

        if (showNotificationsSheet) {
            NotificationsSheet(
                notifications = uiState.notifications,
                onMarkAllRead = viewModel::markAllNotificationsRead,
                onDismiss = { showNotificationsSheet = false },
            )
        }

        if (showProfileSheet) {
            ProfileThemeSheet(
                currentThemeMode = uiState.themeMode,
                onSelectTheme = viewModel::setThemeMode,
                onDismiss = { showProfileSheet = false },
            )
        }

        if (showInviteSheet) {
            AddFlatmateSheet(
                flatName = uiState.flatName,
                inviteCode = uiState.flatInviteCode,
                inviteLink = uiState.flatInviteLink,
                onAddFlatmate = { fullName, phone, source ->
                    viewModel.addFlatmate(fullName, phone, source)
                },
                onShowToast = viewModel::showToast,
                onDismiss = { showInviteSheet = false },
            )
        }
    }
}
