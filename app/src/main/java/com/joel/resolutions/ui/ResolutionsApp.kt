package com.joel.resolutions.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.border
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import androidx.appcompat.app.AppCompatDelegate
import com.joel.resolutions.data.CheckIn
import com.joel.resolutions.data.Resolution
import com.joel.resolutions.data.LifeAreaRating
import com.joel.resolutions.data.LifeAreas
import com.joel.resolutions.data.LifeReviewDao
import com.joel.resolutions.data.LifeReviewEngine
import com.joel.resolutions.data.ResolutionDao
import com.joel.resolutions.data.TodoDao
import com.joel.resolutions.data.TodoItem
import com.joel.resolutions.data.ReviewNote
import com.joel.resolutions.data.ReviewNoteKind
import com.joel.resolutions.data.ProgressEngine
import com.joel.resolutions.data.ReminderScheduler
import com.joel.resolutions.data.StreakReminderScheduler
import com.joel.resolutions.ui.theme.GlassCard
import com.joel.resolutions.ui.theme.IWillChoicePill
import com.joel.resolutions.ui.theme.IWillColors
import com.joel.resolutions.ui.theme.IWillDashedSuggestionPill
import com.joel.resolutions.ui.theme.IWillEyebrow
import com.joel.resolutions.ui.theme.IWillFlameLogoBadge
import com.joel.resolutions.ui.theme.IWillHabits
import com.joel.resolutions.ui.theme.IWillHeaderDisc
import com.joel.resolutions.ui.theme.IWillIconDisc
import com.joel.resolutions.ui.theme.IWillMetrics
import com.joel.resolutions.ui.theme.IWillMintCard
import com.joel.resolutions.ui.theme.IWillRowDivider
import com.joel.resolutions.ui.theme.IWillSelectOptionCard
import com.joel.resolutions.ui.theme.IWillSettingRow
import com.joel.resolutions.ui.theme.IWillStackedFoldersIllustration
import com.joel.resolutions.ui.theme.IWillSwitch
import com.joel.resolutions.ui.theme.LocalIsDarkTheme
import com.joel.resolutions.ui.theme.habitSwatchFor
import com.joel.resolutions.ui.theme.iWillHeroBackdrop
import com.joel.resolutions.ui.theme.iWillOnPrimaryInk
import com.joel.resolutions.ui.theme.iWillPrimaryInk
import androidx.compose.foundation.BorderStroke
import com.joel.resolutions.data.ResolutionBackup
import com.joel.resolutions.data.DeviceCalendarRepository
import com.joel.resolutions.data.UserPreferences
import com.joel.resolutions.data.UserProfile
import com.joel.resolutions.data.AppTimeZone
import com.joel.resolutions.data.AppLanguage
import com.joel.resolutions.data.LocalAppLanguage
import com.joel.resolutions.data.Localization
import com.joel.resolutions.data.QuoteLibrary
import com.joel.resolutions.data.RepeatType
import com.joel.resolutions.data.t
import com.joel.resolutions.R
import com.joel.resolutions.MainActivity
import com.joel.resolutions.ResolutionProgressWidget
import com.joel.resolutions.TodoListWidget
import androidx.compose.runtime.CompositionLocalProvider
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import java.util.Locale
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.time.format.TextStyle

private val Canvas: Color @Composable get() = MaterialTheme.colorScheme.background
private val Ink: Color @Composable get() = MaterialTheme.colorScheme.onSurface
private val Muted: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val CardSurface: Color @Composable get() = MaterialTheme.colorScheme.surface
private val Blue: Color @Composable get() = MaterialTheme.colorScheme.primary
private val BlueTint: Color @Composable get() = MaterialTheme.colorScheme.primaryContainer
private val TrackColor: Color @Composable get() = MaterialTheme.colorScheme.surfaceVariant

// iWill habit accents (from IWillHabits.Swatches)
private val MintAccent = IWillHabits.Swatches.first { it.name == "mint" }.accent
private val SkyAccent = IWillHabits.Swatches.first { it.name == "sky" }.accent
private val PeriwinkleAccent = IWillHabits.Swatches.first { it.name == "periwinkle" }.accent
private val CoralAccent = IWillHabits.Swatches.first { it.name == "coral" }.accent
private val LemonAccent = IWillHabits.Swatches.first { it.name == "lemon" }.accent

private fun priorityColor(priority: Int): Color = when (priority) {
    3 -> CoralAccent
    1 -> MintAccent
    else -> LemonAccent
}

@Composable
fun ResolutionsApp(
    dao: ResolutionDao,
    lifeDao: LifeReviewDao,
    todoDao: TodoDao,
    actionEvent: Pair<Int, String?> = 0 to null,
    onThemeChanged: (Boolean) -> Unit = {}
) {
    val launchAction = actionEvent.second
    val context = LocalContext.current
    var profile by remember { mutableStateOf(UserPreferences.load(context)) }
    if (!profile.onboardingComplete) {
        OnboardingScreen(onFinished = {
            UserPreferences.save(context, it)
            MainActivity.applyLanguage(it.languageCode)
            profile = it
        })
        return
    }
    val language = AppLanguage.fromCode(profile.languageCode)

    val goals by dao.observeResolutions().collectAsState(initial = emptyList())
    val checkIns by dao.observeCheckIns().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var tab by remember {
        mutableIntStateOf(
            when (launchAction) {
                MainActivity.ACTION_OPEN_GOALS -> 1
                MainActivity.ACTION_OPEN_INSIGHTS -> 4
                else -> 0
            }
        )
    }
    var create by remember { mutableStateOf(launchAction == MainActivity.ACTION_NEW_RESOLUTION) }
    var editing by remember { mutableStateOf<Resolution?>(null) }
    var deleteCandidate by remember { mutableStateOf<Resolution?>(null) }
    var menuExpanded by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showTour by remember { mutableStateOf(!profile.hasSeenTour) }
    var searchQuery by remember { mutableStateOf("") }
    LaunchedEffect(actionEvent) {
        when (launchAction) {
            MainActivity.ACTION_NEW_RESOLUTION -> { menuExpanded = false; create = true }
            MainActivity.ACTION_OPEN_GOALS -> { menuExpanded = false; tab = 1 }
            MainActivity.ACTION_OPEN_INSIGHTS -> { menuExpanded = false; showSettings = false; tab = 4 }
        }
    }
    var backupStatus by remember { mutableStateOf("") }
    var backupStatusCount by remember { mutableIntStateOf(0) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            runCatching { ResolutionBackup.export(context, uri, dao, lifeDao, todoDao) }
                .onSuccess { backupStatus = "backup_saved" }
                .onFailure { backupStatus = "backup_export_failed" }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                val previous = dao.getAllResolutions()
                val count = ResolutionBackup.restore(context, uri, dao, lifeDao, todoDao)
                previous.forEach { ReminderScheduler.cancel(context, it.id) }
                dao.getAllResolutions().forEach { ReminderScheduler.schedule(context, it) }
                count
            }.onSuccess { backupStatus = "backup_restored"; backupStatusCount = it }
             .onFailure { backupStatus = "backup_restore_failed" }
        }
    }
    // Register calendar permission launcher at the root so it stays active across tab changes
    // and survives the system permission dialog (avoids lost Activity Result registration).
    var calendarHasRead by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED)
    }
    var calendarHasWrite by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED)
    }
    var calendarPermissionTick by remember { mutableIntStateOf(0) }
    val calendarPermissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        calendarHasRead = result[Manifest.permission.READ_CALENDAR] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED
        calendarHasWrite = result[Manifest.permission.WRITE_CALENDAR] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED
        calendarPermissionTick++
    }
    val requestCalendarPermissions: (Array<String>) -> Unit = { perms ->
        calendarPermissionsLauncher.launch(perms)
    }
    val appZone = AppTimeZone.resolve(profile)
    val localToday = LocalDate.now(appZone)
    val today = ProgressEngine.dayKey(localToday)
    val doneToday = checkIns.filter { it.day == today && it.completed }.map { it.resolutionId }.toSet()
    val dailyProgress = ProgressEngine.dailyProgress(goals, checkIns, localToday, appZone)
    CompositionLocalProvider(LocalAppLanguage provides language) {
        Box(Modifier.fillMaxSize().iWillHeroBackdrop()) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
            DynamicBottomMenu(
                selectedTab = tab,
                expanded = menuExpanded,
                hapticIntensity = profile.hapticIntensity,
                onToggle = { menuExpanded = !menuExpanded },
                onSelect = { tab = it; menuExpanded = false },
                onAdd = { create = true }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            AnimatedContent(
                targetState = tab,
                transitionSpec = {
                    val direction = if (targetState >= initialState) 1 else -1
                    if (profile.lowEndTransitions) {
                        (
                            slideInHorizontally(tween(180)) { width -> direction * width / 6 } +
                                fadeIn(tween(150))
                            ) togetherWith (
                            slideOutHorizontally(tween(140)) { width -> -direction * width / 10 } +
                                fadeOut(tween(110))
                            ) using SizeTransform(clip = true)
                    } else {
                        (
                            slideInHorizontally(tween(280)) { width -> direction * width / 5 } +
                                fadeIn(tween(220)) +
                                scaleIn(initialScale = 0.97f, animationSpec = tween(280))
                            ) togetherWith (
                            slideOutHorizontally(tween(220)) { width -> -direction * width / 7 } +
                                fadeOut(tween(150)) +
                                scaleOut(targetScale = 0.985f, animationSpec = tween(220))
                            ) using SizeTransform(clip = false)
                    }
                },
                label = "directional-tab-transition"
            ) { visibleTab ->
            when (visibleTab) {
                0 -> HomeScreen(
                    goals = goals,
                    checks = checkIns,
                    done = doneToday,
                    dailyProgress = dailyProgress,
                    searchQuery = searchQuery,
                    userName = profile.name,
                    profile = profile,
                    onSearchQueryChange = { searchQuery = it },
                    onSeeAll = { tab = 1 },
                    onOpenInsights = { tab = 4 },
                    onOpenSettings = { showSettings = true },
                    onOpenBalance = { tab = 3 },
                    onAdd = { create = true },
                    onToggleTheme = { enabled ->
                        val updated = profile.copy(darkTheme = enabled)
                        UserPreferences.save(context, updated)
                        profile = updated
                        onThemeChanged(enabled)
                        AppCompatDelegate.setDefaultNightMode(if (enabled) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO)
                    },
                    onCheck = { id -> scope.launch { dao.saveCheckIn(CheckIn(id, today, id !in doneToday)); ResolutionProgressWidget.refresh(context) } },
                    todoDao = todoDao
                )
                1 -> GoalsScreen(
                    goals = goals,
                    checks = checkIns,
                    profile = profile,
                    onCheck = { id -> scope.launch { dao.saveCheckIn(CheckIn(id, today, id !in doneToday)); ResolutionProgressWidget.refresh(context) } },
                    onEdit = { editing = it },
                    onDelete = { deleteCandidate = it },
                    onAdd = { create = true },
                    onUpdate = { updated ->
                        scope.launch {
                            dao.updateResolution(updated)
                            if (updated.archived || updated.completedAt != null) {
                                ReminderScheduler.cancel(context, updated.id)
                            } else {
                                ReminderScheduler.schedule(context, updated)
                            }
                            ResolutionProgressWidget.refresh(context)
                        }
                    }
                )
                2 -> CalendarScreen(
                    goals = goals,
                    checks = checkIns,
                    dao = dao,
                    zone = appZone,
                    hasRead = calendarHasRead,
                    hasWrite = calendarHasWrite,
                    permissionTick = calendarPermissionTick,
                    onRequestPermissions = requestCalendarPermissions,
                    onAdd = { create = true },
                    onPermissionStateRefresh = {
                        calendarHasRead = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED
                        calendarHasWrite = ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED
                    }
                )
                3 -> BalanceScreen(
                    lifeDao = lifeDao,
                    zone = appZone
                )
                else -> StatsScreen(
                    goals = goals,
                    checks = checkIns,
                    zone = appZone,
                    todayReflection = checkIns.firstOrNull { it.day == today && it.note.isNotBlank() }?.note.orEmpty(),
                    onSaveReflection = { note -> scope.launch {
                        val first = goals.firstOrNull { it.id in doneToday } ?: goals.firstOrNull()
                        first?.let { dao.saveCheckIn(CheckIn(it.id, today, it.id in doneToday, note.trim())); ResolutionProgressWidget.refresh(context) }
                    } },
                    onOpenSettings = { showSettings = true },
                    onAdd = { create = true }
                )
            }
            }
            if (showSettings) {
                SettingsSheet(
                    profile = profile,
                    zone = appZone,
                    backupStatus = backupStatus,
                    backupStatusCount = backupStatusCount,
                    onClose = { showSettings = false },
                    onBackup = { exportLauncher.launch("resolutions-backup.json") },
                    onRestore = { importLauncher.launch(arrayOf("application/json", "text/json")) },
                    onReplayTour = {
                        showSettings = false
                        showTour = true
                    },
                    onLanguageChange = { code ->
                        val updated = profile.copy(languageCode = code)
                        UserPreferences.save(context, updated)
                        MainActivity.applyLanguage(code)
                        profile = updated
                    },
                    onThemeChange = { enabled ->
                        val updated = profile.copy(darkTheme = enabled)
                        UserPreferences.save(context, updated)
                        profile = updated
                        onThemeChanged(enabled)
                        AppCompatDelegate.setDefaultNightMode(if (enabled) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO)
                    },
                    onTransitionModeChange = { lowEnd ->
                        val updated = profile.copy(lowEndTransitions = lowEnd)
                        UserPreferences.save(context, updated)
                        profile = updated
                    },
                    onHapticIntensityChange = { intensity ->
                        val updated = profile.copy(hapticIntensity = intensity.coerceIn(0, 2))
                        UserPreferences.save(context, updated)
                        profile = updated
                    },
                    onStreakReminderChange = { enabled, hour, minute ->
                        val updated = profile.copy(
                            streakReminderEnabled = enabled,
                            streakReminderHour = hour.coerceIn(0, 23),
                            streakReminderMinute = minute.coerceIn(0, 59)
                        )
                        UserPreferences.save(context, updated)
                        profile = updated
                        StreakReminderScheduler.schedule(context, updated)
                    }
                )
            }
            if (showTour) {
                QuickTourDialog(
                    onFinish = {
                        val updated = profile.copy(hasSeenTour = true)
                        UserPreferences.save(context, updated)
                        profile = updated
                        showTour = false
                    }
                )
            }
            if (create) CreateDialog(
                onClose = { create = false },
                onRequestNotifications = requestNotificationPermission,
                onSave = { resolution ->
                    scope.launch {
                        val id = dao.addResolution(resolution)
                        ReminderScheduler.schedule(context, resolution.copy(id = id))
                        ResolutionProgressWidget.refresh(context)
                    }
                    create = false
                }
            )
            editing?.let { current ->
                CreateDialog(
                    initial = current,
                    onClose = { editing = null },
                    onRequestNotifications = requestNotificationPermission,
                    onSave = { updated ->
                        scope.launch {
                            if (updated.deviceCalendarEventId != null && ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED) {
                                val synced = runCatching { DeviceCalendarRepository.updateDeadline(context, updated) }.getOrDefault(updated)
                                dao.updateResolution(synced)
                            } else {
                                dao.updateResolution(updated)
                            }
                            ReminderScheduler.schedule(context, updated)
                            ResolutionProgressWidget.refresh(context)
                        }
                        editing = null
                    }
                )
            }
            deleteCandidate?.let { candidate ->
                AlertDialog(
                    onDismissRequest = { deleteCandidate = null },
                    title = { Text(t("delete_title")) },
                    text = { Text(t("delete_confirmation").format(candidate.title)) },
                    confirmButton = {
                        TextButton(onClick = {
                            scope.launch {
                                ReminderScheduler.cancel(context, candidate.id)
                                candidate.deviceCalendarEventId?.let { eventId -> runCatching { DeviceCalendarRepository.deleteEvent(context, eventId) } }
                                dao.deleteResolution(candidate.id)
                                ResolutionProgressWidget.refresh(context)
                            }
                            deleteCandidate = null
                        }) { Text(t("delete"), color = MaterialTheme.colorScheme.error) }
                    },
                    dismissButton = { TextButton(onClick = { deleteCandidate = null }) { Text(t("cancel")) } }
                )
            }
        }
    }
        }
    }
}


@Composable
private fun localizedCategory(category: String): String = when (category) {
    "Health" -> t("category_health")
    "Study" -> t("category_study")
    "Personal" -> t("category_personal")
    "Career" -> t("category_career")
    "Finance" -> t("category_finance")
    "All" -> t("all")
    else -> category
}

/**
 * Entrance animation: fades and rises its content in, staggered by [index].
 * Wrap scroll/list items so a screen settles in with a soft cascade.
 */
@Composable
private fun EnterAnimated(index: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay((index * 55L).coerceAtMost(330L))
        progress.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
    }
    Box(modifier.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 34f
    }) { content() }
}

/** Circular progress ring with an animated sweep, in the accent colour. */
@Composable
private fun ProgressRing(
    percent: Int,
    size: Dp = 64.dp,
    stroke: Dp = 7.dp,
    modifier: Modifier = Modifier,
    accent: Color = Blue,
    track: Color = TrackColor,
    textColor: Color = Ink
) {
    val target = percent.coerceIn(0, 100)
    val animated = remember { Animatable(0f) }
    LaunchedEffect(target) { animated.animateTo(target.toFloat(), tween(750, easing = FastOutSlowInEasing)) }
    val ringScale by animateFloatAsState(
        targetValue = if (animated.value >= target.toFloat()) 1f else 0.94f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 420f),
        label = "progress-ring-settle"
    )
    Box(modifier.size(size).graphicsLayer { scaleX = ringScale; scaleY = ringScale }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val width = stroke.toPx()
            val inset = width / 2
            val arcSize = androidx.compose.ui.geometry.Size(this.size.width - width, this.size.height - width)
            drawArc(
                color = track,
                startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                size = arcSize,
                style = Stroke(width, cap = StrokeCap.Round)
            )
            drawArc(
                color = accent,
                startAngle = -90f, sweepAngle = 360f * animated.value / 100f, useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                size = arcSize,
                style = Stroke(width, cap = StrokeCap.Round)
            )
        }
        Text("${animated.value.roundToInt()}%", color = textColor, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
    }
}

/** Press feedback: springs down slightly while touched, then back. */
@Composable
private fun Modifier.bouncyClick(onClick: () -> Unit): Modifier {
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.965f else 1f, spring(stiffness = 600f), label = "press-scale")
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = interaction, indication = null, onClick = onClick)
}

@Composable
private fun DynamicBottomMenu(
    selectedTab: Int,
    expanded: Boolean,
    hapticIntensity: Int,
    onToggle: () -> Unit,
    onSelect: (Int) -> Unit,
    onAdd: () -> Unit
) {
    val view = LocalView.current
    val isDark = LocalIsDarkTheme.current
    fun cue(haptic: Int) {
        when (hapticIntensity.coerceIn(0, 2)) {
            1 -> view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            2 -> view.performHapticFeedback(haptic)
        }
        view.playSoundEffect(SoundEffectConstants.CLICK)
    }
    // Iconic iWill floating white pill bar with raised centered black '+' button
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = IWillMetrics.ScreenGutter, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(IWillMetrics.NavHeight)
                .shadow(if (isDark) 10.dp else 12.dp, RoundedCornerShape(IWillMetrics.TabRadius), clip = false),
            color = if (isDark) IWillColors.DarkGlassStrong else IWillColors.GlassStrong,
            shape = RoundedCornerShape(IWillMetrics.TabRadius),
            border = BorderStroke(1.dp, if (isDark) IWillColors.DarkGlassBorder else Color.White)
        ) {
            Row(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DynamicNavItem(t("nav_home"), if (selectedTab == 0) Icons.Default.Home else Icons.Outlined.Home, selectedTab == 0) {
                        cue(HapticFeedbackConstants.VIRTUAL_KEY); onSelect(0)
                    }
                    DynamicNavItem(t("nav_goals"), if (selectedTab == 1) Icons.Default.Star else Icons.Outlined.StarOutline, selectedTab == 1) {
                        cue(HapticFeedbackConstants.VIRTUAL_KEY); onSelect(1)
                    }
                }
                Spacer(Modifier.width(74.dp))
                Row(
                    Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DynamicNavItem(t("nav_calendar"), if (selectedTab == 2) Icons.Default.CalendarMonth else Icons.Outlined.CalendarMonth, selectedTab == 2) {
                        cue(HapticFeedbackConstants.VIRTUAL_KEY); onSelect(2)
                    }
                    DynamicNavItem(t("nav_stats"), if (selectedTab == 4) Icons.Default.Insights else Icons.Outlined.Insights, selectedTab == 4) {
                        cue(HapticFeedbackConstants.VIRTUAL_KEY); onSelect(4)
                    }
                }
            }
        }
        // Raised centered glossy black '+' action circle overlapping the top edge
        val fabBg = if (isDark) IWillColors.Mint else IWillColors.Ink
        val fabFg = if (isDark) IWillColors.Ink else Color.White
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-IWillMetrics.NavRaise))
                .size(64.dp)
                .shadow(12.dp, CircleShape, clip = false)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        if (isDark) listOf(Color(0xFFBFF5E8), IWillColors.Mint)
                        else listOf(Color(0xFF3A3E42), IWillColors.Ink)
                    )
                )
                .border(2.dp, if (isDark) Color(0xFF284742) else Color.White, CircleShape)
                .bouncyClick {
                    cue(HapticFeedbackConstants.KEYBOARD_TAP)
                    onAdd()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Add, t("add_resolution"), tint = fabFg, modifier = Modifier.size(30.dp))
        }
    }
}

@Composable
private fun SmallAddButton(onClick: () -> Unit, emphasized: Boolean = false) {
    val isDark = LocalIsDarkTheme.current
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(44.dp),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = iWillPrimaryInk(),
            contentColor = iWillOnPrimaryInk()
        )
    ) { Icon(Icons.Default.Add, t("add_resolution"), modifier = Modifier.size(22.dp)) }
}

/** Compact light/dark control styled like the reference app's rounded switches. */
@Composable
private fun ThemeToggle(isDark: Boolean, onToggle: () -> Unit) {
    val track by animateColorAsState(
        targetValue = if (isDark) MaterialTheme.colorScheme.primaryContainer else TrackColor,
        animationSpec = tween(220),
        label = "theme-toggle-track"
    )
    val knob by animateColorAsState(
        targetValue = if (isDark) MaterialTheme.colorScheme.primary else CardSurface,
        animationSpec = tween(220),
        label = "theme-toggle-knob"
    )
    val offset by animateDpAsState(
        targetValue = if (isDark) 21.dp else 2.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 520f),
        label = "theme-toggle-offset"
    )
    Box(
        Modifier
            .width(50.dp)
            .height(30.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(track)
            .clickable(onClick = onToggle)
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .offset(x = offset)
                .size(24.dp)
                .shadow(2.dp, CircleShape)
                .background(knob, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                contentDescription = t("dark_mode"),
                tint = if (isDark) Color.White else CoralAccent,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun DynamicNavItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, click: () -> Unit) {
    val isDark = LocalIsDarkTheme.current
    val itemScale by animateFloatAsState(
        targetValue = if (selected) 1.04f else 1f,
        animationSpec = spring(stiffness = 420f),
        label = "menu-item-scale"
    )
    val pillBg by animateColorAsState(
        targetValue = when {
            selected && isDark -> Color(0xFF194B40)
            selected -> IWillColors.MintPill
            else -> Color.Transparent
        },
        animationSpec = tween(180),
        label = "nav-pill-bg"
    )
    val contentTint = when {
        selected && isDark -> IWillColors.Mint
        selected -> IWillColors.Ink
        isDark -> Color(0xFF9BA3A8)
        else -> IWillColors.InkMuted
    }
    Column(
        Modifier
            .width(64.dp)
            .clickable(onClick = click)
            .padding(vertical = 4.dp)
            .graphicsLayer { scaleX = itemScale; scaleY = itemScale },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .width(52.dp)
                .height(32.dp)
                .background(pillBg, RoundedCornerShape(IWillMetrics.RadiusPill)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, label, tint = contentTint, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.height(2.dp))
        Text(
            label,
            color = contentTint,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HomeScreen(
    goals: List<Resolution>,
    checks: List<CheckIn>,
    done: Set<Long>,
    dailyProgress: com.joel.resolutions.data.DailyProgress,
    searchQuery: String,
    userName: String,
    profile: UserProfile,
    onSearchQueryChange: (String) -> Unit,
    onSeeAll: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenBalance: () -> Unit = {},
    onAdd: () -> Unit = {},
    onToggleTheme: (Boolean) -> Unit,
    onCheck: (Long) -> Unit,
    todoDao: TodoDao
) {
    val matchingGoals = goals.filter {
        !it.archived && (
            searchQuery.isBlank() || it.title.contains(searchQuery.trim(), ignoreCase = true) ||
                it.category.contains(searchQuery.trim(), ignoreCase = true) ||
                it.note.contains(searchQuery.trim(), ignoreCase = true)
            )
    }
    val welcomeName = userName.trim().ifBlank { t("friend") }
    val zone = AppTimeZone.resolve(profile)
    val hour = AppTimeZone.hourOfDay(profile)
    val timeGreeting = when {
        hour < 12 -> t("good_morning")
        hour < 17 -> t("good_afternoon")
        else -> t("good_evening")
    }
    val today = LocalDate.now(zone)
    val activeGoals = matchingGoals.filter { ProgressEngine.isActiveOn(it, today, zone) }
        .sortedWith(compareByDescending<Resolution> { it.pinned }.thenByDescending { it.priority }.thenBy { it.targetDate })
    val streaks = ProgressEngine.streakSummary(goals, checks, today, zone)
    val dueSoon = ProgressEngine.dueSoon(goals, 7, today, zone)
    var weekOffset by remember { mutableIntStateOf(0) }
    var quoteSalt by remember { mutableLongStateOf(0L) }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = IWillMetrics.ScreenGutter,
            end = IWillMetrics.ScreenGutter,
            top = 12.dp,
            bottom = 44.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IWillFlameLogoBadge()
                    Spacer(Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IWillHeaderDisc(
                            icon = Icons.Default.Balance,
                            contentDescription = t("nav_balance"),
                            onClick = onOpenBalance
                        )
                        IWillHeaderDisc(
                            icon = if (profile.darkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = t("dark_mode"),
                            tint = if (profile.darkTheme) IWillColors.Mint else IWillColors.Ink,
                            onClick = { onToggleTheme(!profile.darkTheme) }
                        )
                        IWillHeaderDisc(
                            icon = Icons.Default.Settings,
                            contentDescription = "Settings",
                            onClick = onOpenSettings
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = formatLocalDate(today, "EEEE, MMMM d").uppercase(Locale.getDefault()),
                    color = Muted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.0.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = timeGreeting,
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    lineHeight = 40.sp,
                    letterSpacing = (-0.8).sp
                )
                Text(
                    text = if (goals.isEmpty()) "Start with one small thing." else "Welcome back, $welcomeName.",
                    color = if (LocalIsDarkTheme.current) Color(0xFFB4C0C4) else IWillColors.InkSoft,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        if (goals.isEmpty()) {
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IWillStackedFoldersIllustration()
                    Spacer(Modifier.height(8.dp))
                    Text(
                        t("start_one"),
                        color = Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        t("small_steps"),
                        color = Muted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onAdd,
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(IWillMetrics.RadiusPill),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = iWillPrimaryInk(),
                            contentColor = iWillOnPrimaryInk()
                        ),
                        contentPadding = PaddingValues(horizontal = 32.dp)
                    ) {
                        Text(t("get_started"), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Tip: tap the gear icon anytime for reminders, dark mode, and backups.",
                        color = Muted,
                        fontSize = 11.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        } else {
            item {
                StreakHeroCard(streaks, checks, goals, dailyProgress, today, zone)
            }
        }
        val completedCheckIns = checks.count { it.completed }
        val milestone = listOf(1, 7, 30, 100).firstOrNull { it == completedCheckIns }
        if (milestone != null) {
            item { MilestoneCelebrationCard(milestone, streaks.bestCurrentStreak) }
        }
        if (dueSoon.isNotEmpty()) {
            item {
                GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        Text(t("due_this_week"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        dueSoon.take(4).forEach { goal ->
                            Text(
                                "• ${goal.title} · ${formatTargetDate(goal.targetDate, zone, "d MMM")}",
                                color = Muted,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
        item {
            IWillMintCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                Row(Modifier.fillMaxWidth().padding(start = 18.dp, top = 12.dp, bottom = 12.dp, end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("“", color = if (LocalIsDarkTheme.current) IWillColors.Mint else IWillColors.Ink, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(8.dp))
                    Text(QuoteLibrary.forDate(today, quoteSalt, LocalAppLanguage.current), color = Ink, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    IconButton(onClick = { quoteSalt++ }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Shuffle, t("shuffle_quote"), tint = if (LocalIsDarkTheme.current) IWillColors.Mint else IWillColors.Ink, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        item {
            GlassCard(shape = RoundedCornerShape(IWillMetrics.RadiusPill)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, t("search_resolutions"), tint = Muted)
                    Spacer(Modifier.width(6.dp))
                    TextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(t("search_resolutions"), fontSize = 14.sp, color = Muted) },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
        if (goals.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IWillEyebrow(t("my_resolutions"), modifier = Modifier.weight(1f))
                    Text(t("see_all"), color = Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(onClick = onSeeAll))
                }
            }
            if (matchingGoals.isEmpty()) item { Text(t("no_match_search"), color = Muted, fontSize = 13.sp) }
            else item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    matchingGoals.take(2).forEachIndexed { index, goal -> EnterAnimated(index, Modifier.weight(1f)) { MiniCard(goal, index, Modifier, today, zone) } }
                }
            }
        }
        item {
            EnterAnimated(2) {
            GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(t("your_progress"), color = Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
                            Text(t("create_check_daily"), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, lineHeight = 26.sp)
                        }
                        ProgressRing(dailyProgress.percent, size = 64.dp)
                    }
                    Text(t("small_steps"), color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(16.dp))
                    WeekStrip(zone, goals, checks, weekOffset) { weekOffset = it }
                    Spacer(Modifier.height(14.dp))
                    Text(t("active_done_today").format(dailyProgress.completed, dailyProgress.total, dailyProgress.percent), color = Blue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            }
        }
        if (dailyProgress.total > 0 && dailyProgress.percent >= 100) {
            item { CelebrationCard() }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t("todays_checkin"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Text(t("done_count").format(dailyProgress.completed, dailyProgress.total), color = Muted, fontSize = 12.sp)
            }
        }
        itemsIndexed(activeGoals) { index, goal -> EnterAnimated(index) { CheckCard(goal, goal.id in done) { onCheck(goal.id) } } }

        // ── To-do list ────────────────────────────────────────────────────
        item {
            var todos by remember { mutableStateOf<List<TodoItem>>(emptyList()) }
            var todoInput by remember { mutableStateOf("") }
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            LaunchedEffect(Unit) { todos = todoDao.getAllTodos() }
            EnterAnimated(1) {
                TodoCard(
                    todos = todos,
                    input = todoInput,
                    onInputChange = { todoInput = it },
                    onAdd = {
                        val text = todoInput.trim()
                        if (text.isNotEmpty()) scope.launch {
                            todoDao.addTodo(TodoItem(text = text, createdAt = ProgressEngine.dayKey(LocalDate.now(zone))))
                            todos = todoDao.getAllTodos()
                            todoInput = ""
                            TodoListWidget.refresh(context)
                        }
                    },
                    onToggle = { todo -> scope.launch {
                        todoDao.setDone(todo.id, !todo.done, if (!todo.done) ProgressEngine.dayKey(LocalDate.now(zone)) else null)
                        todos = todoDao.getAllTodos()
                        TodoListWidget.refresh(context)
                    } },
                    onDelete = { todo -> scope.launch {
                        todoDao.deleteTodo(todo.id)
                        todos = todoDao.getAllTodos()
                        TodoListWidget.refresh(context)
                    } },
                    onClearDone = { scope.launch {
                        todoDao.clearCompleted()
                        todos = todoDao.getAllTodos()
                        TodoListWidget.refresh(context)
                    } }
                )
            }
        }
    }
}

@Composable
private fun GoalsScreen(
    goals: List<Resolution>,
    checks: List<CheckIn>,
    profile: UserProfile,
    onCheck: (Long) -> Unit,
    onEdit: (Resolution) -> Unit,
    onDelete: (Resolution) -> Unit,
    onAdd: () -> Unit = {},
    onUpdate: (Resolution) -> Unit
) {
    val context = LocalContext.current
    val zone = AppTimeZone.resolve(profile)
    val today = LocalDate.now(zone)
    var filter by remember { mutableStateOf("Active") }
    var categoryFilter by remember { mutableStateOf("All") }
    var sortBy by remember { mutableStateOf("Deadline") }
    val categories = remember(goals) { listOf("All") + goals.map { it.category }.distinct().sorted() }

    val filtered = goals
        .filter { goal ->
            when (filter) {
                "Active" -> !goal.archived && goal.completedAt == null
                "Completed" -> goal.completedAt != null && !goal.archived
                "Archived" -> goal.archived
                else -> true
            }
        }
        .filter { categoryFilter == "All" || it.category == categoryFilter }
        .sortedWith(
            compareByDescending<Resolution> { it.pinned }
                .thenByDescending { it.priority }
                .thenBy {
                    when (sortBy) {
                        "Title" -> it.title.lowercase()
                        "Newest" -> Long.MAX_VALUE - it.createdAt
                        else -> it.targetDate
                    }
                }
        )

    Column(Modifier.fillMaxSize().padding(start = IWillMetrics.ScreenGutter, end = IWillMetrics.ScreenGutter, top = 16.dp)) {
        Text(
            t("all_goals"),
            color = Ink,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            letterSpacing = (-0.6).sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "All your goals and daily habits in one place.",
            color = Muted,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 2.dp)
        )
        Spacer(Modifier.height(14.dp))
        if (goals.isEmpty()) {
            GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                Column(
                    Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IWillStackedFoldersIllustration()
                    Spacer(Modifier.height(10.dp))
                    Text("No goals yet", color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Create your first resolution or daily habit to track your progress here.",
                        color = Muted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onAdd,
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(IWillMetrics.RadiusPill),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = iWillPrimaryInk(),
                            contentColor = iWillOnPrimaryInk()
                        ),
                        contentPadding = PaddingValues(horizontal = 28.dp)
                    ) {
                        Text("Create your first goal", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Active" to "active", "Completed" to "completed", "Archived" to "archived").forEach { (value, key) ->
                    IWillChoicePill(label = t(key), selected = filter == value, onClick = { filter = value })
                }
            }
            Spacer(Modifier.height(10.dp))
            categories.chunked(3).forEach { rowCats ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                    rowCats.forEach { cat ->
                        IWillChoicePill(label = localizedCategory(cat), selected = categoryFilter == cat, onClick = { categoryFilter = cat })
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            IWillEyebrow(t("sort_by"))
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Deadline" to "deadline", "Title" to "title", "Newest" to "newest").forEach { (value, key) ->
                    IWillChoicePill(label = t(key), selected = sortBy == value, onClick = { sortBy = value })
                }
            }
            Spacer(Modifier.height(14.dp))
            if (filtered.isEmpty()) {
                GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                    Text(
                        t("no_goals_filter"),
                        color = Muted,
                        fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth().padding(20.dp)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 44.dp)
                ) {
                    items(filtered, key = { it.id }) { goal ->
                        val created = java.time.Instant.ofEpochMilli(goal.createdAt).atZone(zone).toLocalDate()
                        val deadline = java.time.Instant.ofEpochMilli(goal.targetDate).atZone(zone).toLocalDate()
                        val canCheck = !goal.archived && goal.completedAt == null &&
                            !today.isBefore(created) && !today.isAfter(deadline)
                        GoalCard(
                            goal = goal,
                            progress = ProgressEngine.progress(goal, checks, today, zone),
                            canCheckIn = canCheck,
                            today = today,
                            zone = zone,
                            onCheck = onCheck,
                            onEdit = onEdit,
                            onDelete = onDelete,
                            onUpdate = onUpdate
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarScreen(
    goals: List<Resolution>,
    checks: List<CheckIn>,
    dao: ResolutionDao,
    zone: ZoneId,
    hasRead: Boolean,
    hasWrite: Boolean,
    permissionTick: Int,
    onRequestPermissions: (Array<String>) -> Unit,
    onAdd: () -> Unit = {},
    onPermissionStateRefresh: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var events by remember { mutableStateOf<List<DeviceCalendarRepository.CalendarEvent>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var actionMessage by remember { mutableStateOf<String?>(null) }
    var weekOffset by remember { mutableIntStateOf(0) }

    // Reload when permission is granted or after the system permission dialog returns.
    // loadEvents never throws to the UI layer; failures become empty lists.
    LaunchedEffect(hasRead, permissionTick) {
        if (hasRead) {
            loading = true
            loadError = null
            runCatching { DeviceCalendarRepository.loadEvents(context, zone) }
                .onSuccess { events = it }
                .onFailure { loadError = "calendar_refresh_failed" }
            loading = false
        } else {
            events = emptyList()
            loading = false
            if (permissionTick > 0) {
                loadError = "your_calendar_access_denied"
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(t("your_calendar"), color = Ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            TextButton(onClick = {
                if (!hasRead) {
                    onRequestPermissions(arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR))
                } else {
                    scope.launch {
                        loading = true
                        runCatching { DeviceCalendarRepository.loadEvents(context, zone) }
                            .onSuccess {
                                events = it
                                loadError = null
                            }
                            .onFailure { e ->
                                loadError = "calendar_refresh_failed"
                            }
                        loading = false
                    }
                }
            }) { Text(if (hasRead) t("refresh") else t("connect_calendar")) }
        }
        Text(
            "See upcoming due dates and optionally link them to your phone calendar.",
            color = Muted,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
        )
        Text(formatLocalDate(LocalDate.now(zone), "EEEE, d MMMM yyyy"), color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                WeekStrip(zone, goals, checks, weekOffset) { weekOffset = it }
                Text(t("calendar_marker_help"), color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 14.dp, start = 4.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        if (!hasRead) {
            GlassCard(shape = RoundedCornerShape(IWillMetrics.RadiusMd)) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Text(t("connect_phone_calendar"), color = Ink, fontWeight = FontWeight.Bold)
                    Text(t("calendar_access_help"), color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        onRequestPermissions(arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR))
                    }) { Text(t("allow_calendar")) }
                }
            }
        }
        loadError?.let { Text(t(it), color = MaterialTheme.colorScheme.error, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp)) }
        actionMessage?.let { Text(t(it), color = Blue, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp)) }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(t("phone_calendar_events"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
            Text(if (loading) t("loading") else t("events_count").format(events.size), color = Muted, fontSize = 11.sp)
        }
        if (hasRead && events.isEmpty() && !loading) {
            Text(t("no_events"), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 10.dp))
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 8.dp)) {
            // Key must be unique: recurring events share EVENT_ID; include begin + index as safety.
            items(
                count = events.size,
                key = { index ->
                    val e = events[index]
                    "event-${e.id}-${e.begin}-$index"
                }
            ) { index ->
                val event = events[index]
                val linked = goals.any { it.deviceCalendarEventId == event.id }
                GlassCard(shape = RoundedCornerShape(IWillMetrics.RadiusMd)) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(4.dp).height(42.dp).background(if (linked) Blue else PeriwinkleAccent, RoundedCornerShape(4.dp)))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(event.title.ifBlank { t("no_title") }, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(DeviceCalendarRepository.formatEventTime(event, t("all_day"), zone), color = Muted, fontSize = 10.sp)
                            Text(if (linked) t("resolutions_deadline_named").format(event.calendarName) else t("personal_event_named").format(event.calendarName), color = if (linked) Blue else Muted, fontSize = 10.sp)
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(4.dp))
                Text(t("resolution_deadlines"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
            if (goals.isEmpty()) {
                item {
                    GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No goal deadlines yet", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                "Goals with a target date will appear right here so you can stay ahead.",
                                color = Muted,
                                fontSize = 13.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                            )
                            IWillChoicePill(label = "Add a goal", selected = true, onClick = onAdd)
                        }
                    }
                }
            }
            items(goals, key = { "goal-${it.id}" }) { goal ->
                val last = checks.filter { it.resolutionId == goal.id && it.completed }.maxByOrNull { it.day }
                GlassCard(shape = RoundedCornerShape(IWillMetrics.RadiusMd)) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(4.dp).height(48.dp).background(Blue, RoundedCornerShape(4.dp)))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(goal.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(t("deadline_due").format(formatTargetDate(goal.targetDate, zone, "d MMM yyyy")), color = Muted, fontSize = 10.sp)
                            Text(if (last != null) t("last_checkin").format(last.day) else t("no_checkins_yet"), color = Muted, fontSize = 10.sp)
                            if (goal.deviceCalendarEventId != null) Text(t("linked_calendar"), color = Blue, fontSize = 10.sp)
                        }
                        if (hasWrite) {
                            TextButton(onClick = {
                                scope.launch {
                                    runCatching {
                                        val updated = DeviceCalendarRepository.upsertDeadline(context, goal, zone)
                                        dao.updateResolution(updated)
                                        events = DeviceCalendarRepository.loadEvents(context, zone)
                                    }.onSuccess { actionMessage = "calendar_action_success" }
                                        .onFailure { actionMessage = "calendar_action_failed" }
                                }
                            }) { Text(if (goal.deviceCalendarEventId == null) t("add") else t("update")) }
                        }
                    }
                }
            }
        }
        if (hasRead && !hasWrite) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t("calendar_read_only"), color = Muted, fontSize = 10.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    onRequestPermissions(arrayOf(Manifest.permission.WRITE_CALENDAR))
                }) {
                    Text(t("enable_deadline_add"))
                }
            }
        }
    }
}

/** Life-balance review: rate the seven areas 1-10, yearly recap, stop-doing list, open loops and rules. */
@Composable
private fun BalanceScreen(lifeDao: LifeReviewDao, zone: ZoneId) {
    val scope = rememberCoroutineScope()
    val today = LocalDate.now(zone)
    val todayKey = ProgressEngine.dayKey(today)
    var ratings by remember { mutableStateOf<List<LifeAreaRating>>(emptyList()) }
    var notes by remember { mutableStateOf<List<ReviewNote>>(emptyList()) }
    var draftScores by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var draftReady by remember { mutableStateOf(false) }
    var savedTick by remember { mutableIntStateOf(0) }
    var recapYear by remember { mutableStateOf(today.year) }
    var stopDoingInput by remember { mutableStateOf("") }
    var openLoopInput by remember { mutableStateOf("") }
    var ruleInput by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val loadedRatings = lifeDao.getAllRatings()
        val loadedNotes = lifeDao.getAllNotes()
        ratings = loadedRatings
        notes = loadedNotes
        if (!draftReady) {
            val latest = LifeReviewEngine.latestScores(loadedRatings)
            draftScores = LifeAreas.ALL.associateWith { latest[it] ?: 5 }
            draftReady = true
        }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EnterAnimated(0) {
                Column(Modifier.padding(top = 10.dp)) {
                    Text(t("balance_title"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 32.sp, letterSpacing = (-0.6).sp)
                    Text(
                        "Rate each area of life from 1 to 10 once a week to spot what needs attention.",
                        color = Muted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        // ── Rate your life ────────────────────────────────────────────────
        item {
            EnterAnimated(1) {
                GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(t("rate_life_title"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(t("rate_life_help"), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                        Spacer(Modifier.height(12.dp))
                        if (draftReady) {
                            LifeAreas.ALL.forEach { area ->
                                val score = draftScores[area] ?: 5
                                Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(t(LifeAreas.localizationKey(area)), color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                        Text("$score/10", color = Blue, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                    }
                                    Spacer(Modifier.height(5.dp))
                                    Row(Modifier.fillMaxWidth().height(20.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        repeat(10) { index ->
                                            val value = index + 1
                                            val selected = value <= score
                                            Box(
                                                Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .background(
                                                        when {
                                                            value == score -> Blue
                                                            selected -> Blue.copy(alpha = 0.35f)
                                                            else -> TrackColor
                                                        },
                                                        RoundedCornerShape(6.dp)
                                                    )
                                                    .bouncyClick { draftScores = draftScores + (area to value) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (value == score) {
                                                    Text("$value", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    scope.launch {
                                        lifeDao.deleteRatingsForDay(todayKey)
                                        lifeDao.addRatings(LifeAreas.ALL.map { area ->
                                            LifeAreaRating(areaKey = area, score = draftScores[area] ?: 5, ratedAt = todayKey)
                                        })
                                        ratings = lifeDao.getAllRatings()
                                        savedTick++
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) { Text(t("save_ratings"), fontWeight = FontWeight.Bold) }
                            AnimatedVisibility(visible = savedTick > 0) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                                    Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(t("ratings_saved"), color = MaterialTheme.colorScheme.tertiary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── Yearly recap ──────────────────────────────────────────────────
        item {
            EnterAnimated(2) {
                GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(t("recap_title"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(t("recap_help"), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { recapYear-- }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Default.ChevronLeft, t("previous_year"), tint = Muted, modifier = Modifier.size(19.dp))
                            }
                            Text("$recapYear", color = Blue, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            IconButton(onClick = { recapYear++ }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Default.ChevronRight, t("next_year"), tint = Muted, modifier = Modifier.size(19.dp))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(Modifier.fillMaxWidth()) {
                            Text(t(LifeAreas.localizationKey(LifeAreas.HEALTH)), color = Muted, fontSize = 9.sp, modifier = Modifier.weight(1.6f))
                            Text(t("recap_h1"), color = Muted, fontSize = 9.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.weight(1f))
                            Text("", fontSize = 9.sp, modifier = Modifier.weight(0.6f))
                            Text(t("recap_h2"), color = Muted, fontSize = 9.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.weight(1f))
                        }
                        val recap = LifeReviewEngine.yearlyRecap(ratings, recapYear.toString())
                        recap.forEach { row ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(t(LifeAreas.localizationKey(row.areaKey)), color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.weight(1.6f))
                                RecapScore(row.firstHalf, Modifier.weight(1f))
                                val arrow = when {
                                    row.firstHalf == null || row.secondHalf == null -> ""
                                    row.secondHalf > row.firstHalf + 0.05 -> "↑"
                                    row.secondHalf < row.firstHalf - 0.05 -> "↓"
                                    else -> "="
                                }
                                Text(
                                    arrow,
                                    color = when {
                                        arrow == "↑" -> MaterialTheme.colorScheme.tertiary
                                        arrow == "↓" -> MaterialTheme.colorScheme.error
                                        else -> Muted
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.weight(0.6f)
                                )
                                RecapScore(row.secondHalf, Modifier.weight(1f))
                            }
                        }
                        if (ratings.none { it.ratedAt.startsWith(recapYear.toString()) }) {
                            Text(t("no_data_yet"), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
        }

        // ── Stop doing list ───────────────────────────────────────────────
        item {
            EnterAnimated(3) {
                ReviewListCard(
                    title = t("stop_doing_title"),
                    help = t("stop_doing_help"),
                    items = notes.filter { it.kind == ReviewNoteKind.STOP_DOING },
                    input = stopDoingInput,
                    onInputChange = { stopDoingInput = it },
                    inputHint = t("add_item_hint"),
                    onAdd = {
                        val text = stopDoingInput.trim()
                        if (text.isNotEmpty()) scope.launch {
                            lifeDao.addNote(ReviewNote(kind = ReviewNoteKind.STOP_DOING, text = text, createdAt = todayKey))
                            notes = lifeDao.getAllNotes()
                            stopDoingInput = ""
                        }
                    },
                    onToggle = { note -> scope.launch { lifeDao.updateNote(note.copy(done = !note.done)); notes = lifeDao.getAllNotes() } },
                    onDelete = { note -> scope.launch { lifeDao.deleteNote(note.id); notes = lifeDao.getAllNotes() } }
                )
            }
        }

        // ── Open loops ────────────────────────────────────────────────────
        item {
            EnterAnimated(4) {
                ReviewListCard(
                    title = t("open_loops_title"),
                    help = t("open_loops_help"),
                    items = notes.filter { it.kind == ReviewNoteKind.OPEN_LOOP },
                    input = openLoopInput,
                    onInputChange = { openLoopInput = it },
                    inputHint = t("add_item_hint"),
                    onAdd = {
                        val text = openLoopInput.trim()
                        if (text.isNotEmpty()) scope.launch {
                            lifeDao.addNote(ReviewNote(kind = ReviewNoteKind.OPEN_LOOP, text = text, createdAt = todayKey))
                            notes = lifeDao.getAllNotes()
                            openLoopInput = ""
                        }
                    },
                    onToggle = { note -> scope.launch { lifeDao.updateNote(note.copy(done = !note.done)); notes = lifeDao.getAllNotes() } },
                    onDelete = { note -> scope.launch { lifeDao.deleteNote(note.id); notes = lifeDao.getAllNotes() } }
                )
            }
        }

        // ── Rules for a better life ───────────────────────────────────────
        item {
            EnterAnimated(5) {
                GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(t("rules_title"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Spacer(Modifier.height(10.dp))
                        listOf(
                            Triple(Icons.Default.Schedule, "rule_1_title", "rule_1_body"),
                            Triple(Icons.Default.TrendingUp, "rule_2_title", "rule_2_body"),
                            Triple(Icons.Default.PanTool, "rule_3_title", "rule_3_body"),
                            Triple(Icons.Default.Groups, "rule_4_title", "rule_4_body")
                        ).forEachIndexed { index, (icon, titleKey, bodyKey) ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(38.dp).background(BlueTint, CircleShape), contentAlignment = Alignment.Center) {
                                    Icon(icon, null, tint = Blue, modifier = Modifier.size(19.dp))
                                }
                                Spacer(Modifier.width(11.dp))
                                Column {
                                    Text(t(titleKey), color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(t(bodyKey), color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
                                }
                            }
                            if (index < 3) HorizontalDivider(color = TrackColor, thickness = 1.dp)
                        }
                        Spacer(Modifier.height(8.dp))
                        notes.filter { it.kind == ReviewNoteKind.RULE }.forEach { rule ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("•", color = Blue, fontSize = 15.sp)
                                Spacer(Modifier.width(7.dp))
                                Text(rule.text, color = Ink, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                IconButton(onClick = { scope.launch { lifeDao.deleteNote(rule.id); notes = lifeDao.getAllNotes() } }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Delete, t("delete"), tint = Muted, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = ruleInput,
                                onValueChange = { ruleInput = it },
                                placeholder = { Text(t("add_rule_hint"), fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f).height(52.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, color = Ink)
                            )
                            Spacer(Modifier.width(8.dp))
                            FilledIconButton(onClick = {
                                val text = ruleInput.trim()
                                if (text.isNotEmpty()) scope.launch {
                                    lifeDao.addNote(ReviewNote(kind = ReviewNoteKind.RULE, text = text, createdAt = todayKey))
                                    notes = lifeDao.getAllNotes()
                                    ruleInput = ""
                                }
                            }) { Icon(Icons.Default.Add, t("add"), modifier = Modifier.size(19.dp)) }
                        }
                    }
                }
            }
        }
    }
}

/** One average score in the yearly recap, or a dash when that half has no ratings. */
@Composable
private fun RecapScore(value: Double?, modifier: Modifier = Modifier) {
    Text(
        if (value == null) "—" else String.format(java.util.Locale.getDefault(), "%.1f", value),
        color = if (value == null) Muted else Ink,
        fontWeight = if (value == null) FontWeight.Normal else FontWeight.Bold,
        fontSize = 13.sp,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        modifier = modifier
    )
}

/** Editable checklist card used by the stop-doing list and the open-loops list. */
@Composable
private fun ReviewListCard(
    title: String,
    help: String,
    items: List<ReviewNote>,
    input: String,
    onInputChange: (String) -> Unit,
    inputHint: String,
    onAdd: () -> Unit,
    onToggle: (ReviewNote) -> Unit,
    onDelete: (ReviewNote) -> Unit
) {
    GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(help, color = Muted, fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp))
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = onInputChange,
                    placeholder = { Text(inputHint, fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).height(52.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, color = Ink)
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(onClick = onAdd) { Icon(Icons.Default.Add, t("add"), modifier = Modifier.size(19.dp)) }
            }
            if (items.isEmpty()) {
                Text(t("no_data_yet"), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp))
            } else {
                Column(Modifier.padding(top = 8.dp)) {
                    items.forEach { note ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(22.dp)
                                    .background(if (note.done) MaterialTheme.colorScheme.tertiary else TrackColor, CircleShape)
                                    .bouncyClick { onToggle(note) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (note.done) Icon(Icons.Default.Check, t("completed"), tint = Color.White, modifier = Modifier.size(13.dp))
                            }
                            Spacer(Modifier.width(9.dp))
                            Text(
                                note.text,
                                color = if (note.done) Muted else Ink,
                                fontSize = 12.sp,
                                textDecoration = if (note.done) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onDelete(note) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Delete, t("delete"), tint = Muted, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

/** To-do list card: add tasks, tick them with a pop animation, clear completed. */
@Composable
private fun TodoCard(
    todos: List<TodoItem>,
    input: String,
    onInputChange: (String) -> Unit,
    onAdd: () -> Unit,
    onToggle: (TodoItem) -> Unit,
    onDelete: (TodoItem) -> Unit,
    onClearDone: () -> Unit
) {
    val doneCount = todos.count { it.done }
    val isDark = LocalIsDarkTheme.current
    GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t("todo_title"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                if (todos.isNotEmpty()) {
                    Text(t("todo_count").format(doneCount, todos.size), color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = if (isDark) Color(0xFF202C30) else IWillColors.DoneFill,
                    shape = RoundedCornerShape(IWillMetrics.RadiusPill),
                    modifier = Modifier.weight(1f)
                ) {
                    TextField(
                        value = input,
                        onValueChange = onInputChange,
                        placeholder = { Text(t("todo_add_hint"), fontSize = 14.sp, color = Muted) },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = Ink),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                            cursorColor = iWillPrimaryInk()
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.width(10.dp))
                FilledIconButton(
                    onClick = onAdd,
                    modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = iWillPrimaryInk(),
                        contentColor = iWillOnPrimaryInk()
                    )
                ) { Icon(Icons.Default.Add, t("add"), modifier = Modifier.size(22.dp)) }
            }
            if (todos.isEmpty()) {
                Text(t("todo_empty"), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
            } else {
                val animatedProgress by animateFloatAsState(
                    targetValue = if (todos.isEmpty()) 0f else doneCount.toFloat() / todos.size,
                    animationSpec = tween(600, easing = FastOutSlowInEasing),
                    label = "todo-progress"
                )
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(IWillMetrics.RadiusPill)),
                    color = iWillPrimaryInk(),
                    trackColor = TrackColor
                )
                Spacer(Modifier.height(8.dp))
                todos.forEach { todo ->
                    TodoRow(todo, onToggle, onDelete)
                }
                if (doneCount > 0) {
                    TextButton(onClick = onClearDone, modifier = Modifier.padding(top = 2.dp)) {
                        Text(t("todo_clear_done"), color = MaterialTheme.colorScheme.error, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

/** One to-do row: the check circle pops with a springy scale whenever the task is ticked. */
@Composable
private fun TodoRow(todo: TodoItem, onToggle: (TodoItem) -> Unit, onDelete: (TodoItem) -> Unit) {
    val pop = remember { Animatable(1f) }
    LaunchedEffect(todo.done) {
        if (todo.done) {
            pop.snapTo(0.5f)
            pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(24.dp)
                .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
                .background(
                    if (todo.done) MaterialTheme.colorScheme.tertiary else TrackColor,
                    CircleShape
                )
                .bouncyClick { onToggle(todo) },
            contentAlignment = Alignment.Center
        ) {
            if (todo.done) Icon(Icons.Default.Check, t("completed"), tint = Color.White, modifier = Modifier.size(14.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(
            todo.text,
            color = if (todo.done) Muted else Ink,
            fontSize = 12.sp,
            textDecoration = if (todo.done) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = { onDelete(todo) }, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Default.Delete, t("delete"), tint = Muted, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun StatsScreen(
    goals: List<Resolution>,
    checks: List<CheckIn>,
    zone: ZoneId,
    todayReflection: String,
    onSaveReflection: (String) -> Unit,
    onOpenSettings: () -> Unit = {},
    onAdd: () -> Unit = {}
) {
    val today = LocalDate.now(zone)
    val weekly = ProgressEngine.weeklyReview(goals, checks, today, zone)
    val streaks = ProgressEngine.streakSummary(goals, checks, today, zone)
    val completedCount = goals.count { it.completedAt != null }
    val archivedCount = goals.count { it.archived }
    val overallPercent = if (goals.isEmpty()) 0 else (completedCount * 100 / goals.size).coerceIn(0, 100)
    val achievements = ProgressEngine.achievements(goals, checks, today, zone)
    var reflection by remember(todayReflection) { mutableStateOf(todayReflection) }
    val dailyProgress = ProgressEngine.dailyProgress(goals, checks, today, zone)
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = IWillMetrics.ScreenGutter, end = IWillMetrics.ScreenGutter, top = 16.dp, bottom = 44.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    t("your_insights"),
                    color = Ink,
                    fontSize = 34.sp,
                    lineHeight = 40.sp,
                    letterSpacing = (-0.8).sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "See your streaks, charts, and daily notes.",
                    color = if (LocalIsDarkTheme.current) Color(0xFFB4C0C4) else IWillColors.InkSoft,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            IWillHeaderDisc(
                icon = Icons.Default.Settings,
                contentDescription = "Settings",
                onClick = onOpenSettings
            )
        }
        Spacer(Modifier.height(16.dp))
        StreakHeroCard(streaks, checks, goals, dailyProgress, today, zone)
        if (goals.isEmpty()) {
            Spacer(Modifier.height(14.dp))
            IWillMintCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Your charts start with one check-in", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            "Add a goal with + and check it off on Home to see your progress grow here.",
                            color = Muted,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    IWillChoicePill(label = "Add", selected = true, onClick = onAdd)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        IWillEyebrow("Overview")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(t("active_goals"), ProgressEngine.dailyProgress(goals, checks, today, zone).total.toString(), MintAccent, Modifier.weight(1f))
            StatCard(t("check_ins"), checks.count { it.completed }.toString(), PeriwinkleAccent, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(t("streak_hero_title"), streaks.bestCurrentStreak.toString(), CoralAccent, Modifier.weight(1f))
            StatCard(t("active_goals"), streaks.goalsWithStreak.toString(), SkyAccent, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(t("best_streak"), streaks.bestEverStreak.toString(), CoralAccent, Modifier.weight(1f))
            StatCard(t("completed"), completedCount.toString(), LemonAccent, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(t("goals_created"), goals.size.toString(), SkyAccent, Modifier.weight(1f))
            StatCard(t("goals_archived"), archivedCount.toString(), Muted, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text(t("overall_progress"), color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Text("$overallPercent%", color = Ink, fontWeight = FontWeight.Bold, fontSize = 30.sp)
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { overallPercent / 100f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(IWillMetrics.RadiusPill)),
                    color = iWillPrimaryInk(),
                    trackColor = TrackColor
                )
            }
        }
        if (archivedCount > 0) {
            Text(t("archived_streak_summary").format(archivedCount, streaks.goalsWithStreak), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            var reflectionNotice by remember { mutableStateOf("") }
            val isDark = LocalIsDarkTheme.current
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text(t("reflection_title"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(t("reflection_privacy"), color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = if (isDark) Color(0xFF202C30) else IWillColors.DoneFill,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextField(
                        value = reflection,
                        onValueChange = { reflection = it.take(500); reflectionNotice = "" },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4,
                        placeholder = { Text(t("reflection_placeholder"), color = Muted) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                            cursorColor = iWillPrimaryInk()
                        )
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IWillChoicePill(
                        label = t("save_reflection"),
                        selected = true,
                        onClick = {
                            if (goals.isEmpty()) {
                                reflectionNotice = "Create a resolution first to attach today's note."
                            } else {
                                onSaveReflection(reflection)
                                reflectionNotice = "Saved locally."
                            }
                        }
                    )
                    if (reflectionNotice.isNotBlank()) {
                        Text(reflectionNotice, color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text(t("monthly_activity"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(t("activity_30_days"), color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                val monthDays = (29 downTo 0).map { today.minusDays(it.toLong()) }
                val maxDaily = monthDays.maxOfOrNull { day -> checks.count { it.day == ProgressEngine.dayKey(day) && it.completed } }?.coerceAtLeast(1) ?: 1
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    monthDays.forEach { day ->
                        val count = checks.count { it.day == ProgressEngine.dayKey(day) && it.completed }
                        val active = iWillPrimaryInk()
                        val tint = when {
                            count == 0 -> TrackColor
                            count >= maxDaily -> active
                            count * 2 >= maxDaily -> MintAccent
                            else -> MintAccent.copy(alpha = 0.45f)
                        }
                        Box(Modifier.weight(1f).aspectRatio(1f).background(tint, RoundedCornerShape(4.dp)))
                    }
                }
                Text(t("activity_axis"), color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text(t("weekly_activity"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(Modifier.height(18.dp))
                val days = (6 downTo 0).map { offset -> today.minusDays(offset.toLong()) }
                val counts = days.map { date ->
                    checks.count { it.day == ProgressEngine.dayKey(date) && it.completed }
                }
                val max = (counts.maxOrNull() ?: 0).coerceAtLeast(1)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    counts.forEachIndexed { index, count ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier
                                    .width(26.dp)
                                    .height((20 + 60f * count / max).dp)
                                    .background(
                                        if (index == 6) iWillPrimaryInk()
                                        else if (count > 0) MintAccent
                                        else TrackColor,
                                        RoundedCornerShape(IWillMetrics.RadiusPill)
                                    )
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                days[index].dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault()).take(2),
                                color = Muted,
                                fontSize = 11.sp,
                                fontWeight = if (index == 6) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text(t("weekly_review"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(Modifier.height(8.dp))
                Text(t("weekly_completion").format(weekly.completionPercent), color = Ink, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { weekly.completionPercent / 100f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(IWillMetrics.RadiusPill)),
                    color = iWillPrimaryInk(),
                    trackColor = TrackColor
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(t("weekly_completed").format(weekly.completedCheckIns), color = IWillColors.Success, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(t("weekly_missed").format(weekly.missedCheckIns), color = Muted, fontSize = 12.sp)
                }
                Text(t("weekly_pending").format(weekly.pendingCheckIns), color = Ink, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                Text(t("active_resolutions_week").format(weekly.activeGoals), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                Text(t("achievements"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(t("achievements_help"), color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                achievements.forEach { achievement ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        AchievementBadge(achievement.title, achievement.unlocked)
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) {
                            Text(achievement.title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(achievement.description, color = Muted, fontSize = 10.sp)
                        }
                        Text(t(if (achievement.unlocked) "unlocked" else "locked"), color = if (achievement.unlocked) MaterialTheme.colorScheme.tertiary else Muted, fontSize = 10.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(42.dp))
    }
}

/** Dedicated full-screen Settings sheet separated from Stats, with collapsible Advanced section. */
@Composable
private fun SettingsSheet(
    profile: UserProfile,
    zone: ZoneId,
    backupStatus: String,
    backupStatusCount: Int,
    onClose: () -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onReplayTour: () -> Unit,
    onLanguageChange: (String) -> Unit,
    onThemeChange: (Boolean) -> Unit,
    onTransitionModeChange: (Boolean) -> Unit,
    onHapticIntensityChange: (Int) -> Unit,
    onStreakReminderChange: (Boolean, Int, Int) -> Unit
) {
    val context = LocalContext.current
    val currentLanguage = AppLanguage.fromCode(profile.languageCode)
    val isDark = LocalIsDarkTheme.current
    var confirmRestore by remember { mutableStateOf(false) }
    var advancedExpanded by remember { mutableStateOf(false) }
    var languageExpanded by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(Modifier.fillMaxSize().iWillHeroBackdrop()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = IWillMetrics.ScreenGutter, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IWillHeaderDisc(
                        icon = Icons.Default.ChevronLeft,
                        contentDescription = t("back"),
                        onClick = onClose,
                        size = 42.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Settings",
                        color = Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        letterSpacing = (-0.5).sp
                    )
                }

                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = IWillMetrics.ScreenGutter),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IWillEyebrow("Appearance & Reminders")
                    GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                        Column(Modifier.fillMaxWidth()) {
                            IWillSettingRow(
                                title = t("appearance"),
                                subtitle = "Switch between bright day mode and dark mode.",
                                icon = Icons.Default.Palette,
                                trailing = {
                                    IWillSwitch(checked = profile.darkTheme, onCheckedChange = onThemeChange)
                                }
                            )
                            IWillRowDivider()
                            IWillSettingRow(
                                title = "Daily check-in reminder",
                                subtitle = if (profile.streakReminderEnabled)
                                    "Reminds you every day at %02d:%02d".format(profile.streakReminderHour, profile.streakReminderMinute)
                                else "Get a gentle nudge before the day ends.",
                                icon = Icons.Default.Schedule,
                                trailing = {
                                    IWillSwitch(
                                        checked = profile.streakReminderEnabled,
                                        onCheckedChange = { onStreakReminderChange(it, profile.streakReminderHour, profile.streakReminderMinute) }
                                    )
                                }
                            )
                            if (profile.streakReminderEnabled) {
                                var reminderTime by remember(profile.streakReminderHour, profile.streakReminderMinute) {
                                    mutableStateOf("%02d:%02d".format(profile.streakReminderHour, profile.streakReminderMinute))
                                }
                                OutlinedTextField(
                                    value = reminderTime,
                                    onValueChange = { value ->
                                        reminderTime = value.filter { it.isDigit() || it == ':' }.take(5)
                                        val parts = reminderTime.split(":")
                                        val hour = parts.getOrNull(0)?.toIntOrNull()
                                        val minute = parts.getOrNull(1)?.toIntOrNull()
                                        if (hour != null && minute != null && hour in 0..23 && minute in 0..59) {
                                            onStreakReminderChange(true, hour, minute)
                                        }
                                    },
                                    label = { Text("Reminder time (24-hour)") },
                                    leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = Ink) },
                                    supportingText = { Text("Example: 20:00 for 8:00 PM") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, bottom = 14.dp)
                                )
                            }
                            if (Build.VERSION.SDK_INT >= 31) {
                                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                                val canExact = alarmManager.canScheduleExactAlarms()
                                IWillRowDivider()
                                IWillSettingRow(
                                    title = "On-time alarms",
                                    subtitle = if (canExact) "Reminders will ring right on the minute."
                                    else "Allow exact alarms so reminders aren't delayed.",
                                    icon = Icons.Default.NotificationsActive,
                                    iconBg = if (!canExact && !isDark) IWillColors.YellowCard else null,
                                    trailing = {
                                        if (canExact) {
                                            Text(
                                                "Allowed",
                                                color = IWillColors.Success,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                        } else {
                                            IWillChoicePill(
                                                label = "Allow",
                                                selected = true,
                                                onClick = {
                                                    runCatching {
                                                        context.startActivity(
                                                            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                                                .setData(Uri.parse("package:${context.packageName}"))
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    IWillEyebrow("Language & Help")
                    GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                        Column(Modifier.fillMaxWidth()) {
                            IWillSettingRow(
                                title = t("language"),
                                subtitle = currentLanguage.nativeName,
                                icon = Icons.Default.Translate,
                                trailing = {
                                    Icon(
                                        if (languageExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = Muted
                                    )
                                },
                                onClick = { languageExpanded = !languageExpanded }
                            )
                            AnimatedVisibility(visible = languageExpanded) {
                                Column(
                                    Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, bottom = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppLanguage.entries.chunked(2).forEach { row ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            row.forEach { lang ->
                                                IWillChoicePill(
                                                    label = lang.nativeName,
                                                    selected = currentLanguage == lang,
                                                    onClick = { onLanguageChange(lang.code) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            if (row.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                            IWillRowDivider()
                            IWillSettingRow(
                                title = "Replay quick guide",
                                subtitle = "See the 3-step overview of how the app works.",
                                icon = Icons.Default.Star,
                                onClick = onReplayTour
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    IWillEyebrow("Advanced")
                    GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                        Column(Modifier.fillMaxWidth()) {
                            IWillSettingRow(
                                title = "Advanced options",
                                subtitle = "Vibration, animations, and time zone",
                                icon = Icons.Default.Settings,
                                trailing = {
                                    Icon(
                                        if (advancedExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = Muted
                                    )
                                },
                                onClick = { advancedExpanded = !advancedExpanded }
                            )
                            AnimatedVisibility(visible = advancedExpanded) {
                                Column(Modifier.fillMaxWidth()) {
                                    IWillRowDivider()
                                    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IWillIconDisc(icon = Icons.Default.Vibration)
                                            Spacer(Modifier.width(14.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text(t("haptic_feedback"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                                Text("Gentle tap vibration on buttons and check-ins.", color = Muted, fontSize = 12.sp)
                                            }
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            listOf(0 to "haptic_off", 1 to "haptic_light", 2 to "haptic_full").forEach { (level, label) ->
                                                IWillChoicePill(
                                                    label = t(label),
                                                    selected = profile.hapticIntensity == level,
                                                    onClick = { onHapticIntensityChange(level) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                    IWillRowDivider()
                                    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp)) {
                                        Text(t("transition_mode"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Choose lighter animations if the app feels slow.", color = Muted, fontSize = 12.sp)
                                        Spacer(Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            IWillChoicePill(
                                                label = t("full_screen_transitions"),
                                                selected = !profile.lowEndTransitions,
                                                onClick = { onTransitionModeChange(false) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            IWillChoicePill(
                                                label = t("low_end_transitions"),
                                                selected = profile.lowEndTransitions,
                                                onClick = { onTransitionModeChange(true) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    IWillRowDivider()
                                    IWillSettingRow(
                                        title = "Time zone",
                                        subtitle = if (profile.timeZoneId == AppTimeZone.FOLLOW_DEVICE)
                                            "Following phone (${zone.id})"
                                        else
                                            "Fixed (${zone.id})",
                                        icon = Icons.Default.Schedule
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    IWillEyebrow("Privacy & Data")
                    GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                        Column(Modifier.fillMaxWidth()) {
                            IWillSettingRow(
                                title = t("offline_privacy"),
                                subtitle = "Everything stays on this phone — no account or internet needed.",
                                icon = Icons.Default.PrivacyTip
                            )
                            IWillRowDivider()
                            IWillSettingRow(
                                title = t("export_backup"),
                                subtitle = "Save your goals, check-ins, and tasks to a file.",
                                icon = Icons.Default.Save,
                                onClick = onBackup
                            )
                            IWillRowDivider()
                            IWillSettingRow(
                                title = t("restore_backup"),
                                subtitle = "Load goals and tasks from a saved backup file.",
                                icon = Icons.Default.TrendingUp,
                                onClick = { confirmRestore = true }
                            )
                            if (backupStatus.isNotBlank()) {
                                Text(
                                    if (backupStatus == "backup_restored") t(backupStatus).format(backupStatusCount) else t(backupStatus),
                                    color = IWillColors.Success,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 14.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    IWillEyebrow("About")
                    GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                        Column(Modifier.fillMaxWidth()) {
                            IWillSettingRow(
                                title = t("about_app"),
                                subtitle = "${t("version_info")}\n${t("creators")}",
                                trailing = {
                                    Text(
                                        "v1.4.0",
                                        color = Muted,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (confirmRestore) {
        AlertDialog(
            onDismissRequest = { confirmRestore = false },
            title = { Text(t("restore_confirmation_title")) },
            text = { Text(t("restore_confirmation")) },
            confirmButton = {
                TextButton(onClick = {
                    confirmRestore = false
                    onRestore()
                }) { Text(t("choose_backup")) }
            },
            dismissButton = { TextButton(onClick = { confirmRestore = false }) { Text(t("cancel")) } }
        )
    }
}

/** Friendly 3-step skippable walkthrough shown once after onboarding or replayed from Settings. */
@Composable
private fun QuickTourDialog(onFinish: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    val steps = listOf(
        Triple(
            Icons.Default.Add,
            "Add a goal anytime",
            "Tap the black + button at the bottom to create a daily habit or a goal with a target date."
        ),
        Triple(
            Icons.Default.Check,
            "Check in each day",
            "Tap a goal on Home to mark today done and watch your yellow streak card fill up."
        ),
        Triple(
            Icons.Default.Insights,
            "Progress & Settings",
            "Open Stats for your charts and daily notes. Tap the gear icon anytime for reminders, dark mode, and backups."
        )
    )
    val (icon, title, body) = steps[step]
    val isLast = step == steps.lastIndex
    val isDark = LocalIsDarkTheme.current

    Dialog(onDismissRequest = onFinish) {
        Surface(
            color = if (isDark) IWillColors.DarkGlassStrong else Color.White,
            shape = RoundedCornerShape(IWillMetrics.CardRadius),
            border = BorderStroke(1.dp, if (isDark) IWillColors.DarkGlassBorder else IWillColors.Outline),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IWillIconDisc(
                    icon = icon,
                    size = 64.dp,
                    iconSize = 30.dp
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "STEP ${step + 1} OF ${steps.size}",
                    color = Muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    title,
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    body,
                    color = Muted,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    steps.indices.forEach { i ->
                        Box(
                            Modifier
                                .height(7.dp)
                                .width(if (i == step) 22.dp else 7.dp)
                                .background(
                                    if (i == step) iWillPrimaryInk() else TrackColor,
                                    CircleShape
                                )
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onFinish, modifier = Modifier.weight(1f)) {
                        Text("Skip", color = Muted, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { if (isLast) onFinish() else step++ },
                        modifier = Modifier.weight(1.4f).height(48.dp),
                        shape = RoundedCornerShape(IWillMetrics.RadiusPill),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = iWillPrimaryInk(),
                            contentColor = iWillOnPrimaryInk()
                        )
                    ) {
                        Text(if (isLast) "Got it" else "Next", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/** Signature sunny yellow iWill streak card with flame icon disc and 7 large circular day bubbles. */
@Composable
private fun StreakHeroCard(
    streaks: com.joel.resolutions.data.StreakSummary,
    checks: List<CheckIn>,
    goals: List<Resolution>,
    dailyProgress: com.joel.resolutions.data.DailyProgress,
    today: LocalDate,
    zone: ZoneId
) {
    val animatedCount by animateIntAsState(
        targetValue = streaks.bestCurrentStreak,
        animationSpec = tween(850, easing = FastOutSlowInEasing),
        label = "streak-count"
    )
    val weeklyPercent = ProgressEngine.weeklyReview(goals, checks, today, zone).completionPercent
    val isDark = LocalIsDarkTheme.current
    val cardBg = if (isDark) IWillColors.DarkYellowCard else IWillColors.YellowCard
    val circleSoft = if (isDark) IWillColors.DarkYellowSoft else IWillColors.YellowSoft
    val ink = if (isDark) Color(0xFFFFF3B0) else IWillColors.Ink
    val mutedInk = if (isDark) Color(0xFFD6C97D) else Color(0xFF3D4448)
    val firstDay = WeekFields.of(Locale.getDefault()).firstDayOfWeek
    val weekStart = today.with(TemporalAdjusters.previousOrSame(firstDay))
    val weekDays = (0L..6L).map { weekStart.plusDays(it) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = cardBg,
        shape = RoundedCornerShape(IWillMetrics.CardRadius),
        shadowElevation = if (isDark) 4.dp else 2.dp
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(56.dp)
                        .background(circleSoft, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.LocalFireDepartment,
                        contentDescription = null,
                        tint = ink,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (animatedCount > 0) "$animatedCount-day streak" else "Start a streak",
                        color = ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        lineHeight = 28.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = when {
                            dailyProgress.total == 0 -> "Finish everything on a day to begin one."
                            dailyProgress.percent >= 100 -> "All ${dailyProgress.total} done today · $weeklyPercent% this week."
                            else -> "${dailyProgress.completed}/${dailyProgress.total} done today · $weeklyPercent% this week."
                        },
                        color = mutedInk,
                        fontSize = 14.sp,
                        lineHeight = 19.sp
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                weekDays.forEach { day ->
                    val key = ProgressEngine.dayKey(day)
                    val isToday = day == today
                    val completed = checks.any { it.day == key && it.completed }
                    val dayLetter = day.dayOfWeek
                        .getDisplayName(TextStyle.NARROW, Locale.getDefault())
                        .uppercase(Locale.getDefault())
                        .take(1)
                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            dayLetter,
                            color = ink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            Modifier
                                .size(38.dp)
                                .background(
                                    color = if (completed) ink else circleSoft,
                                    shape = CircleShape
                                )
                                .border(
                                    width = if (isToday) 2.dp else 1.dp,
                                    color = if (isToday) ink else ink.copy(alpha = 0.16f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (completed) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (isDark) IWillColors.Ink else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Shown when every active goal is checked in for today: a springy star burst. */
@Composable
private fun CelebrationCard() {
    val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 320f))
    }
    val scale = pop.value
    val burst = MaterialTheme.colorScheme.tertiary
    Surface(color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f), shape = RoundedCornerShape(22.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                androidx.compose.foundation.Canvas(Modifier.fillMaxSize().graphicsLayer {
                    scaleX = 0.6f + 0.4f * scale
                    scaleY = 0.6f + 0.4f * scale
                    rotationZ = 18f * scale
                }) {
                    repeat(8) { i ->
                        val angle = Math.toRadians((i * 45).toDouble())
                        val radius = size.minDimension / 2.4f
                        drawCircle(
                            color = burst.copy(alpha = 0.55f),
                            radius = 3.2.dp.toPx(),
                            center = androidx.compose.ui.geometry.Offset(
                                size.width / 2 + (radius * kotlin.math.cos(angle)).toFloat(),
                                size.height / 2 + (radius * kotlin.math.sin(angle)).toFloat()
                            )
                        )
                    }
                }
                Text("★", color = MaterialTheme.colorScheme.tertiary, fontSize = 22.sp, modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale })
            }
            Spacer(Modifier.width(13.dp))
            Column {
                Text(t("all_done_today"), color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text(t("all_done_body"), color = Ink, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

@Composable
private fun MilestoneCelebrationCard(milestone: Int, streak: Int) {
    val pop = remember(milestone) { Animatable(0.7f) }
    LaunchedEffect(milestone) {
        pop.animateTo(1f, spring(dampingRatio = 0.38f, stiffness = 280f))
    }
    val (title, message) = when (milestone) {
        1 -> "First step unlocked" to "You showed up once. That is how every lasting habit begins."
        7 -> "Seven-day rhythm" to "A full week of progress. Your consistency is becoming a habit."
        30 -> "Consistency champion" to "Thirty check-ins completed. Keep building your momentum."
        else -> "Century milestone" to "One hundred check-ins. You have built something remarkable."
    }
    Surface(
        color = BlueTint,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value }
    ) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).background(Blue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("★", color = Color.White, fontSize = 25.sp, modifier = Modifier.graphicsLayer { rotationZ = (pop.value - 1f) * 18f })
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Blue, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Text(message, color = Ink, fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp))
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${milestone}x", color = Blue, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text("check-ins", color = Muted, fontSize = 9.sp)
                if (streak > 0) Text("$streak-day streak", color = MaterialTheme.colorScheme.tertiary, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun AchievementBadge(title: String, unlocked: Boolean) {
    val scale by animateFloatAsState(
        targetValue = if (unlocked) 1f else 0.92f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 420f),
        label = "achievement-badge"
    )
    val icon = when {
        title.contains("Seven", ignoreCase = true) -> "🔥"
        title.contains("Consistency", ignoreCase = true) -> "⚡"
        title.contains("Focused", ignoreCase = true) -> "◎"
        title.contains("Goal", ignoreCase = true) -> "✓"
        title.contains("Month", ignoreCase = true) -> "✦"
        else -> "★"
    }
    Box(
        Modifier
            .size(40.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .background(if (unlocked) BlueTint else TrackColor, RoundedCornerShape(13.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(icon, color = if (unlocked) Blue else Muted, fontSize = if (unlocked) 20.sp else 18.sp)
    }
}

@Composable
private fun WeekStrip(zone: ZoneId, goals: List<Resolution>, checks: List<CheckIn>, weekOffset: Int = 0, onWeekChange: ((Int) -> Unit)? = null) {
    val today = LocalDate.now(zone)
    val firstDay = WeekFields.of(Locale.getDefault()).firstDayOfWeek
    val start = today.with(TemporalAdjusters.previousOrSame(firstDay)).plusWeeks(weekOffset.toLong())
    Column {
        if (onWeekChange != null) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onWeekChange(weekOffset - 1) }, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.ChevronLeft, t("previous_week"), tint = Muted, modifier = Modifier.size(20.dp))
                }
                Text(
                    if (weekOffset == 0) t("this_week").lowercase(Locale.getDefault())
                    else t("week_range").format(
                        formatLocalDate(start, "d MMM"),
                        formatLocalDate(start.plusDays(6), "d MMM")
                    ),
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                IconButton(onClick = { onWeekChange(weekOffset + 1) }, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.ChevronRight, t("next_week"), tint = Muted, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(4.dp))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(7) { index ->
                val date = start.plusDays(index.toLong())
                val selected = weekOffset == 0 && date == today
                val key = ProgressEngine.dayKey(date)
                val hasCheckIn = checks.any { it.day == key && it.completed }
                val hasDeadline = goals.any { formatTargetDate(it.targetDate, zone, "yyyy-MM-dd") == key && !it.archived }
                Column(
                    Modifier
                        .weight(1f)
                        .shadow(if (selected) 3.dp else 0.dp, RoundedCornerShape(14.dp))
                        .background(if (selected) iWillPrimaryInk() else TrackColor, RoundedCornerShape(14.dp))
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase(Locale.getDefault()).take(3),
                        color = if (selected) iWillOnPrimaryInk().copy(alpha = 0.85f) else Muted,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        date.dayOfMonth.toString(),
                        color = if (selected) iWillOnPrimaryInk() else Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.padding(top = 4.dp)) {
                        if (hasCheckIn) Box(Modifier.size(5.dp).background(if (selected) iWillOnPrimaryInk() else MintAccent, CircleShape))
                        if (hasDeadline) Box(Modifier.size(5.dp).background(if (selected) iWillOnPrimaryInk() else CoralAccent, CircleShape))
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniCard(goal: Resolution, index: Int, modifier: Modifier, today: LocalDate, zone: ZoneId) {
    val swatch = habitSwatchFor(goal.id)
    val isDark = LocalIsDarkTheme.current
    GlassCard(modifier, shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
        Column(Modifier.padding(16.dp)) {
            Box(
                Modifier
                    .size(28.dp)
                    .background(if (isDark) swatch.accent.copy(alpha = 0.28f) else swatch.accentSoft, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(10.dp).background(swatch.accent, CircleShape))
            }
            Spacer(Modifier.height(10.dp))
            Text(goal.title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(6.dp))
            Text("${localizedCategory(goal.category)} · ${t("days_left").format(daysLeft(goal.targetDate, today, zone))}", color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun CheckCard(goal: Resolution, checked: Boolean, onCheck: () -> Unit) {
    val swatch = habitSwatchFor(goal.id)
    val isDark = LocalIsDarkTheme.current
    val buttonContainer by animateColorAsState(
        if (checked) BlueTint else if (isDark) swatch.accent.copy(alpha = 0.22f) else swatch.accentSoft,
        label = "check-in-background"
    )
    val buttonContent by animateColorAsState(
        if (checked) Blue else if (isDark) swatch.accent else IWillColors.Ink,
        label = "check-in-content"
    )
    val pop = remember { Animatable(1f) }
    LaunchedEffect(checked) {
        if (checked) {
            pop.snapTo(0.55f)
            pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
    }
    GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
        Row(Modifier.fillMaxWidth().bouncyClick { onCheck() }.animateContentSize(spring()).padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(IWillMetrics.IconDisc)
                    .background(if (isDark) swatch.accent.copy(alpha = 0.26f) else swatch.accentSoft, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(12.dp).background(swatch.accent, CircleShape))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(goal.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(localizedCategory(goal.category), color = Muted, fontSize = 11.sp)
            }
            FilledIconButton(
                onClick = onCheck,
                modifier = Modifier.size(IWillMetrics.Touch).graphicsLayer { scaleX = pop.value; scaleY = pop.value },
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = buttonContainer, contentColor = buttonContent)
            ) {
                Icon(if (checked) Icons.Default.Check else Icons.Default.Add, if (checked) t("completed") else t("check_in"))
            }
        }
    }
}

@Composable
private fun GoalCard(
    goal: Resolution,
    progress: com.joel.resolutions.data.GoalProgress,
    canCheckIn: Boolean,
    today: LocalDate,
    zone: ZoneId,
    onCheck: (Long) -> Unit,
    onEdit: (Resolution) -> Unit,
    onDelete: (Resolution) -> Unit,
    onUpdate: (Resolution) -> Unit
) {
    val swatch = habitSwatchFor(goal.id)
    val isDark = LocalIsDarkTheme.current
    val animatedProgress by animateFloatAsState(progress.completionPercent / 100f, label = "goal-progress")
    val priorityLabel = when (goal.priority) {
        3 -> t("high_priority")
        1 -> t("low_priority")
        else -> t("normal_priority")
    }
    val statusLabel = when {
        goal.archived -> t("archived")
        goal.completedAt != null -> t("completed")
        goal.pinned -> t("pinned_priority").format(priorityLabel)
        else -> priorityLabel
    }
    GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(28.dp)
                        .background(if (isDark) swatch.accent.copy(alpha = 0.28f) else swatch.accentSoft, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(10.dp).background(swatch.accent, CircleShape))
                }
                Spacer(Modifier.width(10.dp))
                Text(goal.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                if (goal.pinned) Text("📌", fontSize = 14.sp)
            }
            Text("${localizedCategory(goal.category)} · ${t("target")}: ${formatTargetDate(goal.targetDate, zone, "d MMM yyyy")}", color = Muted, fontSize = 11.sp)
            Text(
                when (RepeatType.fromStorageKey(goal.repeatType)) {
                    RepeatType.DAILY -> t("repeats_daily")
                    RepeatType.WEEKLY -> t("repeats_weekly")
                    RepeatType.MONTHLY -> t("repeats_monthly")
                    RepeatType.INTERVAL -> t("repeats_interval").format(goal.repeatInterval)
                    RepeatType.NONE -> t("repeats_none")
                },
                color = Blue,
                fontSize = 10.sp
            )
            Text(statusLabel, color = if (goal.completedAt != null) MaterialTheme.colorScheme.tertiary else PeriwinkleAccent, fontSize = 11.sp)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t("progress_days").format(progress.completionPercent, progress.completedDays, progress.expectedDays), color = Blue, fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text(t("days_left").format(daysLeft(goal.targetDate, today, zone)), color = Muted, fontSize = 10.sp)
            }
            Text(t("streak_summary").format(progress.currentStreak, progress.bestStreak), color = Muted, fontSize = 11.sp)
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(8.dp).clip(RoundedCornerShape(IWillMetrics.RadiusPill)),
                color = swatch.accent,
                trackColor = if (isDark) swatch.accent.copy(alpha = 0.2f) else swatch.accentSoft
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onEdit(goal) }) { Icon(Icons.Default.Edit, t("edit_resolution"), tint = Blue) }
                IconButton(onClick = { onDelete(goal) }) { Icon(Icons.Default.Delete, t("delete"), tint = Muted) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = { onUpdate(goal.copy(pinned = !goal.pinned)) }) { Text(if (goal.pinned) t("unpin") else t("pin")) }
                if (goal.completedAt == null && !goal.archived) {
                    TextButton(onClick = { onUpdate(goal.copy(completedAt = System.currentTimeMillis(), reminderEnabled = false)) }) { Text(t("complete")) }
                } else if (goal.completedAt != null) {
                    TextButton(onClick = { onUpdate(goal.copy(completedAt = null)) }) { Text(t("reopen")) }
                }
                TextButton(onClick = { onUpdate(goal.copy(archived = !goal.archived)) }) { Text(if (goal.archived) t("restore") else t("archive")) }
            }
            if (canCheckIn) {
                Text(
                    t("tap_check_in").format(progress.currentStreak),
                    color = PeriwinkleAccent,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp).clickable { onCheck(goal.id) }
                )
            } else if (goal.completedAt != null) {
                Text(t("finished_nice"), color = MaterialTheme.colorScheme.tertiary, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            } else {
                Text(t("checkins_closed"), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, tint: Color, modifier: Modifier) {
    GlassCard(modifier, shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
        Column(Modifier.padding(18.dp)) {
            Text(label, color = Muted, fontSize = 11.sp)
            Text(value, color = tint, fontWeight = FontWeight.ExtraBold, fontSize = 29.sp)
        }
    }
}

@Composable
private fun EmptyCard() {
    GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Star, t("my_resolutions"), tint = Blue, modifier = Modifier.size(32.dp))
            Text(t("start_one"), color = Ink, fontWeight = FontWeight.Bold)
            Text(t("tap_plus"), color = Muted, fontSize = 12.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateDialog(
    initial: Resolution? = null,
    onClose: () -> Unit,
    onRequestNotifications: () -> Unit,
    onSave: (Resolution) -> Unit
) {
    var title by remember(initial?.id) { mutableStateOf(initial?.title.orEmpty()) }
    var note by remember(initial?.id) { mutableStateOf(initial?.note.orEmpty()) }
    var category by remember(initial?.id) { mutableStateOf(initial?.category ?: "Personal") }
    var deadlineType by remember(initial?.id) { mutableStateOf(com.joel.resolutions.data.ResolutionDeadlineType.fromStorageKey(initial?.deadlineType)) }
    var typeMenuExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val prefs = remember { UserPreferences.load(context) }
    val zone = remember(prefs.timeZoneId) { AppTimeZone.resolve(prefs) }
    val today = LocalDate.now(zone)
    var selectedDate by remember(initial?.id) {
        mutableStateOf(initial?.let { java.time.Instant.ofEpochMilli(it.targetDate).atZone(zone).toLocalDate() } ?: today.plusDays(30))
    }
    var birthdayMonth by remember(initial?.id) { mutableStateOf(initial?.birthdayMonth) }
    var birthdayDay by remember(initial?.id) { mutableStateOf(initial?.birthdayDay) }
    var reminderEnabled by remember(initial?.id) { mutableStateOf(initial?.reminderEnabled ?: prefs.remindersEnabledByDefault) }
    var reminderTime by remember(initial?.id) {
        mutableStateOf(
            "%02d:%02d".format(
                initial?.reminderHour ?: prefs.preferredHour,
                initial?.reminderMinute ?: prefs.preferredMinute
            )
        )
    }
    var priority by remember(initial?.id) { mutableIntStateOf(initial?.priority ?: 2) }
    var pinned by remember(initial?.id) { mutableStateOf(initial?.pinned ?: false) }
    var repeatType by remember(initial?.id) { mutableStateOf(RepeatType.fromStorageKey(initial?.repeatType)) }
    var repeatInterval by remember(initial?.id) { mutableIntStateOf(initial?.repeatInterval ?: 1) }
    var repeatDays by remember(initial?.id) { mutableStateOf(initial?.repeatDays ?: "") }
    val parsedReminderTime = reminderTime.split(":").takeIf { it.size == 2 }?.let { parts ->
        val hour = parts[0].toIntOrNull()
        val minute = parts[1].toIntOrNull()
        if (hour != null && minute != null && hour in 0..23 && minute in 0..59) hour to minute else null
    }
    val datePickerState = androidx.compose.material3.rememberDatePickerState(
        initialSelectedDateMillis = selectedDate.atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
    )

    val needsChosenDate = deadlineType == com.joel.resolutions.data.ResolutionDeadlineType.BEFORE_BIRTHDAY ||
        deadlineType == com.joel.resolutions.data.ResolutionDeadlineType.BEFORE_SPECIFIC_DAY ||
        deadlineType == com.joel.resolutions.data.ResolutionDeadlineType.BEFORE_DEADLINE
    val resolvedTarget = runCatching {
        com.joel.resolutions.data.ResolutionDeadlineRules.resolve(
            type = deadlineType,
            today = today,
            selectedDate = if (needsChosenDate) selectedDate else null,
            birthdayMonth = birthdayMonth,
            birthdayDay = birthdayDay
        )
    }.getOrNull()
    val originalTarget = initial?.let { java.time.Instant.ofEpochMilli(it.targetDate).atZone(zone).toLocalDate() }
    val targetIsAcceptable = resolvedTarget != null &&
        (!resolvedTarget.isBefore(today) || resolvedTarget == originalTarget)

    var moreExpanded by remember { mutableStateOf(initial != null) }
    val canSave = title.isNotBlank() && targetIsAcceptable && (!reminderEnabled || parsedReminderTime != null)
    val isDark = LocalIsDarkTheme.current

    val summaryText = buildString {
        if (reminderEnabled && parsedReminderTime != null) {
            val h = parsedReminderTime.first
            val m = parsedReminderTime.second
            val ampm = if (h < 12) "AM" else "PM"
            val h12 = when { h == 0 -> 12; h > 12 -> h - 12; else -> h }
            append("Reminds at %d:%02d %s".format(h12, m, ampm))
        } else {
            append("No reminder")
        }
        append(" · ")
        append(
            when (repeatType) {
                RepeatType.DAILY -> "every day"
                RepeatType.WEEKLY -> "weekly"
                RepeatType.MONTHLY -> "monthly"
                RepeatType.INTERVAL -> "every ${repeatInterval}d"
                RepeatType.NONE -> "one-time"
            }
        )
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .iWillHeroBackdrop()
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Top header: X + bold title
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = IWillMetrics.ScreenGutter, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.Close, t("cancel"), tint = Ink, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (initial == null) t("new_resolution") else t("edit_resolution"),
                        color = Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        letterSpacing = (-0.5).sp
                    )
                }

                // Scrollable body
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = IWillMetrics.ScreenGutter),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IWillEyebrow("I will...")
                    Surface(
                        color = if (isDark) IWillColors.DarkGlassStrong else Color.White,
                        shape = RoundedCornerShape(IWillMetrics.RadiusPill),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextField(
                            value = title,
                            onValueChange = { title = it },
                            placeholder = {
                                Text(
                                    t("what_achieve"),
                                    color = Muted,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                color = Ink,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                                cursorColor = iWillPrimaryInk()
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    // Dashed quick-suggestion pills
                    if (initial == null) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(
                                Triple("Drink some water", "Hydrate with a full glass", "Health"),
                                Triple("Make my bed", "Start the day with a small win", "Personal"),
                                Triple("Exercise 20 min", "Move for 20 minutes", "Health"),
                                Triple("Read 10 pages", "Read for 15 minutes", "Study")
                            ).forEach { (sTitle, sNote, sCat) ->
                                IWillDashedSuggestionPill(
                                    label = sTitle,
                                    onClick = { title = sTitle; note = sNote; category = sCat }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    IWillEyebrow(t("repeat_schedule"))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            RepeatType.DAILY to "repeat_daily",
                            RepeatType.WEEKLY to "repeat_weekly",
                            RepeatType.NONE to "repeat_none"
                        ).forEach { (value, label) ->
                            IWillChoicePill(
                                label = t(label),
                                selected = repeatType == value,
                                onClick = { repeatType = value }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            RepeatType.MONTHLY to "repeat_monthly",
                            RepeatType.INTERVAL to "repeat_interval"
                        ).forEach { (value, label) ->
                            IWillChoicePill(
                                label = t(label),
                                selected = repeatType == value,
                                onClick = { repeatType = value }
                            )
                        }
                    }

                    if (repeatType == RepeatType.WEEKLY) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            java.time.DayOfWeek.entries.forEach { day ->
                                val selected = day.name in repeatDays.split(',')
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                selected -> iWillPrimaryInk()
                                                isDark -> IWillColors.DarkGlassStrong
                                                else -> Color.White
                                            }
                                        )
                                        .clickable {
                                            val days = repeatDays.split(',').filter { it.isNotBlank() }.toMutableSet()
                                            if (!days.add(day.name)) days.remove(day.name)
                                            repeatDays = java.time.DayOfWeek.entries.filter { it.name in days }.joinToString(",") { it.name }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        day.name.take(2),
                                        color = if (selected) iWillOnPrimaryInk() else Ink,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (repeatType == RepeatType.INTERVAL) {
                        Surface(
                            color = if (isDark) IWillColors.DarkGlassStrong else Color.White,
                            shape = RoundedCornerShape(IWillMetrics.CardRadius),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = repeatInterval.toString(),
                                onValueChange = { repeatInterval = it.toIntOrNull()?.coerceIn(1, 365) ?: repeatInterval },
                                label = { Text(t("days_between_reminders")) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().padding(14.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    IWillEyebrow("Reminder")
                    IWillSelectOptionCard(
                        title = t("daily_reminder"),
                        subtitle = t("daily_notification_help"),
                        icon = Icons.Default.NotificationsActive,
                        selected = reminderEnabled,
                        onClick = { reminderEnabled = true }
                    )
                    IWillSelectOptionCard(
                        title = "No reminder",
                        subtitle = "Just tap to mark it done whenever you finish",
                        icon = Icons.Default.NotificationsOff,
                        selected = !reminderEnabled,
                        onClick = { reminderEnabled = false }
                    )

                    if (reminderEnabled) {
                        Surface(
                            color = if (isDark) IWillColors.DarkGlassStrong else Color.White,
                            shape = RoundedCornerShape(IWillMetrics.CardRadius),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                OutlinedTextField(
                                    value = reminderTime,
                                    onValueChange = { reminderTime = it.filter { ch -> ch.isDigit() || ch == ':' }.take(5) },
                                    label = { Text(t("reminder_time_label")) },
                                    supportingText = { Text(t("24_hour_time_help")) },
                                    singleLine = true,
                                    isError = parsedReminderTime == null,
                                    leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = Ink) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Expandable More options
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { moreExpanded = !moreExpanded }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("More details (optional)", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(
                                "Category: ${localizedCategory(category)} · Target: ${t(deadlineType.localizationKey)}",
                                color = Muted,
                                fontSize = 13.sp
                            )
                        }
                        Icon(
                            if (moreExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = Ink
                        )
                    }

                    AnimatedVisibility(visible = moreExpanded) {
                        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
                            Column(
                                Modifier.fillMaxWidth().padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = note,
                                    onValueChange = { note = it },
                                    label = { Text(t("notes_optional")) },
                                    minLines = 2,
                                    maxLines = 3,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                IWillEyebrow(t("category"))
                                listOf(
                                    listOf("Health", "Study", "Personal"),
                                    listOf("Career", "Finance")
                                ).forEach { rowItems ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        rowItems.forEach { item ->
                                            IWillChoicePill(
                                                label = localizedCategory(item),
                                                selected = category == item,
                                                onClick = { category = item }
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = if (category in listOf("Health", "Study", "Personal", "Career", "Finance")) "" else category,
                                    onValueChange = { category = it },
                                    label = { Text(t("custom_category")) },
                                    placeholder = { Text(t("custom_category_hint")) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                IWillEyebrow(t("priority"))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(1 to "low", 2 to "normal", 3 to "high").forEach { (value, key) ->
                                        IWillChoicePill(
                                            label = t(key),
                                            selected = priority == value,
                                            onClick = { priority = value }
                                        )
                                    }
                                }
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(t("pin_to_top"), color = Ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    IWillSwitch(checked = pinned, onCheckedChange = { pinned = it })
                                }
                                IWillEyebrow(t("what_before"))
                                Box {
                                    OutlinedButton(
                                        onClick = { typeMenuExpanded = true },
                                        shape = RoundedCornerShape(IWillMetrics.RadiusPill)
                                    ) {
                                        Text(t(deadlineType.localizationKey), color = Ink)
                                    }
                                    DropdownMenu(
                                        expanded = typeMenuExpanded,
                                        onDismissRequest = { typeMenuExpanded = false }
                                    ) {
                                        com.joel.resolutions.data.ResolutionDeadlineType.entries.forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(t(option.localizationKey)) },
                                                onClick = {
                                                    deadlineType = option
                                                    typeMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                if (needsChosenDate) {
                                    OutlinedButton(
                                        onClick = { showDatePicker = true },
                                        shape = RoundedCornerShape(IWillMetrics.RadiusPill)
                                    ) {
                                        Text(
                                            if (deadlineType == com.joel.resolutions.data.ResolutionDeadlineType.BEFORE_BIRTHDAY) {
                                                if (birthdayMonth != null && birthdayDay != null) {
                                                    val birthday = LocalDate.of(2000, birthdayMonth!!, birthdayDay!!)
                                                    t("birthday_date").format(birthday.dayOfMonth, birthday.month.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault()))
                                                } else t("choose_birthday")
                                            } else {
                                                t("choose_date").format(selectedDate.dayOfMonth, selectedDate.month.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault()), selectedDate.year)
                                            },
                                            color = Ink
                                        )
                                    }
                                } else {
                                    val resolved = com.joel.resolutions.data.ResolutionDeadlineRules.resolve(
                                        type = deadlineType,
                                        today = today
                                    )
                                    Text(
                                        t("target_date_label").format(resolved.dayOfMonth, resolved.month.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault()), resolved.year),
                                        color = Muted,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                }

                // Floating bright white bottom summary + CTA bar
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = IWillMetrics.ScreenGutter, vertical = 12.dp)
                ) {
                    Surface(
                        color = if (isDark) IWillColors.DarkGlassStrong else IWillColors.GlassStrong,
                        shape = RoundedCornerShape(IWillMetrics.CardRadius),
                        shadowElevation = 10.dp,
                        border = BorderStroke(1.dp, if (isDark) IWillColors.DarkGlassBorder else Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                summaryText,
                                color = Ink,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onClose,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(IWillMetrics.ButtonSecondaryHeight),
                                    shape = RoundedCornerShape(IWillMetrics.RadiusPill),
                                    border = BorderStroke(1.dp, if (isDark) IWillColors.DarkGlassBorder else IWillColors.Outline)
                                ) {
                                    Text(t("cancel"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                                Button(
                                    enabled = canSave,
                                    onClick = {
                                        val target = requireNotNull(resolvedTarget)
                                        val resolution = Resolution(
                                            id = initial?.id ?: 0L,
                                            title = title.trim(),
                                            note = note.trim(),
                                            category = category,
                                            targetDate = com.joel.resolutions.data.ResolutionDeadlineRules.toEndOfDayEpochMillis(target, zone),
                                            deadlineType = deadlineType.storageKey,
                                            birthdayMonth = birthdayMonth,
                                            birthdayDay = birthdayDay,
                                            deviceCalendarEventId = initial?.deviceCalendarEventId,
                                            deviceCalendarId = initial?.deviceCalendarId,
                                            reminderEnabled = reminderEnabled,
                                            reminderHour = parsedReminderTime?.first ?: 9,
                                            reminderMinute = parsedReminderTime?.second ?: 0,
                                            createdAt = initial?.createdAt ?: System.currentTimeMillis(),
                                            archived = initial?.archived ?: false,
                                            completedAt = initial?.completedAt,
                                            pinned = pinned,
                                            priority = priority,
                                            repeatType = repeatType.storageKey,
                                            repeatInterval = repeatInterval.coerceIn(1, 365),
                                            repeatDays = repeatDays
                                        )
                                        onSave(resolution)
                                        if (reminderEnabled) onRequestNotifications()
                                    },
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(IWillMetrics.ButtonSecondaryHeight),
                                    shape = RoundedCornerShape(IWillMetrics.RadiusPill),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = iWillPrimaryInk(),
                                        contentColor = iWillOnPrimaryInk(),
                                        disabledContainerColor = if (isDark) Color(0xFF2D383B) else Color(0xFF919496),
                                        disabledContentColor = Color.White.copy(alpha = 0.7f)
                                    )
                                ) {
                                    Text(
                                        if (initial == null) t("create") else t("save_changes"),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.padding(horizontal = 16.dp),
            confirmButton = {
                TextButton(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val pickedDate = java.time.Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                            if (deadlineType == com.joel.resolutions.data.ResolutionDeadlineType.BEFORE_BIRTHDAY) {
                                birthdayMonth = pickedDate.monthValue
                                birthdayDay = pickedDate.dayOfMonth
                            } else {
                                selectedDate = pickedDate
                            }
                        }
                        showDatePicker = false
                    }
                ) { Text(t("select"), maxLines = 1, fontSize = 14.sp, color = iWillPrimaryInk(), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    onClick = { showDatePicker = false }
                ) { Text(t("cancel"), maxLines = 1, fontSize = 14.sp, color = Muted) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun formatLocalDate(date: LocalDate, pattern: String): String =
    date.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))

private fun formatTargetDate(target: Long, zone: ZoneId, pattern: String): String =
    formatLocalDate(java.time.Instant.ofEpochMilli(target).atZone(zone).toLocalDate(), pattern)

private fun daysLeft(target: Long, today: LocalDate, zone: ZoneId): Long =
    ChronoUnit.DAYS.between(today, java.time.Instant.ofEpochMilli(target).atZone(zone).toLocalDate()).coerceAtLeast(0)
