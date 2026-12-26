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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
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
import com.joel.resolutions.ui.theme.IWillColors
import com.joel.resolutions.ui.theme.IWillHabits
import com.joel.resolutions.ui.theme.IWillMetrics
import com.joel.resolutions.ui.theme.LocalIsDarkTheme
import com.joel.resolutions.ui.theme.habitSwatchFor
import com.joel.resolutions.ui.theme.iWillHeroBackdrop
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
fun ResolutionsApp(dao: ResolutionDao, lifeDao: LifeReviewDao, todoDao: TodoDao, actionEvent: Pair<Int, String?> = 0 to null) {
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
                MainActivity.ACTION_OPEN_INSIGHTS -> 3
                else -> 0
            }
        )
    }
    var create by remember { mutableStateOf(launchAction == MainActivity.ACTION_NEW_RESOLUTION) }
    var editing by remember { mutableStateOf<Resolution?>(null) }
    var deleteCandidate by remember { mutableStateOf<Resolution?>(null) }
    var menuExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    LaunchedEffect(actionEvent) {
        when (launchAction) {
            MainActivity.ACTION_NEW_RESOLUTION -> { menuExpanded = false; create = true }
            MainActivity.ACTION_OPEN_GOALS -> { menuExpanded = false; tab = 1 }
            MainActivity.ACTION_OPEN_INSIGHTS -> { menuExpanded = false; tab = 4 }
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
                    onToggleTheme = { enabled ->
                        val updated = profile.copy(darkTheme = enabled)
                        UserPreferences.save(context, updated)
                        profile = updated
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
                    onUpdate = { updated ->
                        scope.launch {
                            dao.updateResolution(updated)
                            if (updated.archived || updated.completedAt != null) {
                                ReminderScheduler.cancel(context, updated.id)
                            } else {
                                ReminderScheduler.schedule(context, updated)
                            }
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
                    backupStatus = backupStatus,
                    backupStatusCount = backupStatusCount,
                    onBackup = { exportLauncher.launch("resolutions-backup.json") },
                    onRestore = { importLauncher.launch(arrayOf("application/json", "text/json")) },
                    currentLanguage = language,
                    darkTheme = profile.darkTheme,
                    lowEndTransitions = profile.lowEndTransitions,
                    hapticIntensity = profile.hapticIntensity,
                    streakReminderEnabled = profile.streakReminderEnabled,
                    streakReminderHour = profile.streakReminderHour,
                    streakReminderMinute = profile.streakReminderMinute,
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
    fun cue(haptic: Int) {
        when (hapticIntensity.coerceIn(0, 2)) {
            1 -> view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            2 -> view.performHapticFeedback(haptic)
        }
        view.playSoundEffect(SoundEffectConstants.CLICK)
    }
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = 520f),
        label = "menu-arrow-rotation"
    )
    val pillCorner by animateFloatAsState(
        targetValue = if (expanded) 28f else IWillMetrics.TabRadius.value,
        animationSpec = spring(stiffness = 520f),
        label = "menu-corner-radius"
    )
    val items = listOf(
        t("nav_home") to Icons.Default.Home,
        t("nav_goals") to Icons.Default.Star,
        t("nav_calendar") to Icons.Default.CalendarMonth,
        t("nav_balance") to Icons.Default.Balance,
        t("nav_stats") to Icons.Default.Insights
    )
    Box(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = IWillMetrics.ScreenGutter, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(spring(stiffness = 520f)),
            shape = RoundedCornerShape(pillCorner.dp),
            strong = true,
            shadowElevation = 12.dp
        ) {
            AnimatedContent(
                targetState = expanded,
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.92f)) togetherWith
                        (fadeOut(tween(100)) + scaleOut(targetScale = 0.98f))
                },
                label = "menu-content-transition"
            ) { isExpanded ->
            if (isExpanded) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    items.forEachIndexed { index, (label, icon) ->
                        DynamicNavItem(label, icon, selectedTab == index) {
                            cue(HapticFeedbackConstants.VIRTUAL_KEY)
                            onSelect(index)
                        }
                    }
                    SmallAddButton(
                        onClick = {
                            cue(HapticFeedbackConstants.KEYBOARD_TAP)
                            onAdd()
                        },
                        emphasized = true
                    )
                    IconButton(onClick = {
                        cue(HapticFeedbackConstants.CONTEXT_CLICK)
                        onToggle()
                    }) {
                        Icon(
                            Icons.Default.ExpandMore,
                            t("collapse_menu"),
                            tint = Muted,
                            modifier = Modifier.graphicsLayer { rotationZ = arrowRotation }
                        )
                    }
                }
            } else {
                val (label, icon) = items[selectedTab.coerceIn(0, items.lastIndex)]
                Row(
                    Modifier.fillMaxWidth().clickable {
                        cue(HapticFeedbackConstants.CONTEXT_CLICK)
                        onToggle()
                    }.padding(start = 8.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(42.dp).background(Blue.copy(alpha = 0.16f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Icon(icon, label, tint = Blue, modifier = Modifier.size(21.dp)) }
                    Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                        Text(label, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(t("open_menu"), color = Muted, fontSize = 10.sp)
                    }
                    SmallAddButton(onClick = {
                        cue(HapticFeedbackConstants.KEYBOARD_TAP)
                        onAdd()
                    })
                    Icon(Icons.Default.ExpandLess, t("open_menu"), tint = Muted, modifier = Modifier.padding(horizontal = 8.dp).graphicsLayer { rotationZ = arrowRotation })
                }
            }
            }
        }
    }
}

@Composable
private fun SmallAddButton(onClick: () -> Unit, emphasized: Boolean = false) {
    val scale by animateFloatAsState(
        targetValue = if (emphasized) 1.08f else 1f,
        animationSpec = spring(stiffness = 420f),
        label = "add-button-scale"
    )
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(42.dp).graphicsLayer { scaleX = scale; scaleY = scale },
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Blue, contentColor = Color.White)
    ) { Icon(Icons.Default.Add, t("add_resolution"), modifier = Modifier.size(21.dp)) }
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
    val itemScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(stiffness = 420f),
        label = "menu-item-scale"
    )
    Column(
        Modifier.width(58.dp).clickable { click() }.padding(vertical = 3.dp).graphicsLayer { scaleX = itemScale; scaleY = itemScale },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(31.dp)
                .background(if (selected) Blue.copy(alpha = 0.18f) else Color.Transparent, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, label, tint = if (selected) Blue else Muted, modifier = Modifier.size(19.dp))
        }
        Text(label, color = if (selected) Blue else Muted, fontSize = 9.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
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
        contentPadding = PaddingValues(horizontal = IWillMetrics.ScreenGutter, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).background(Blue.copy(alpha = 0.14f), CircleShape), contentAlignment = Alignment.Center) { Text(userName.trim().firstOrNull()?.uppercase() ?: "R", color = Blue, fontWeight = FontWeight.Bold, fontSize = 21.sp) }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "$timeGreeting, $welcomeName",
                        color = Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        if (profile.timeZoneId == AppTimeZone.FOLLOW_DEVICE)
                            t("home_zone_device").format(zone.id)
                        else
                            t("home_zone_fixed").format(zone.id),
                        color = Muted,
                        fontSize = 12.sp
                    )
                }
                ThemeToggle(isDark = profile.darkTheme, onToggle = { onToggleTheme(!profile.darkTheme) })
                IconButton(onClick = onOpenInsights) {
                    Icon(Icons.Default.Insights, t("insights_backup_settings"), tint = Muted)
                }
            }
        }
        item {
            StreakHeroCard(streaks, checks, goals, dailyProgress, today, zone)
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
            Surface(
                color = BlueTint.copy(alpha = 0.85f),
                shape = RoundedCornerShape(IWillMetrics.CardRadius),
                border = BorderStroke(1.dp, if (LocalIsDarkTheme.current) IWillColors.DarkGlassBorder else IWillColors.GlassBorder)
            ) {
                Row(Modifier.fillMaxWidth().padding(start = 18.dp, top = 8.dp, bottom = 8.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("“", color = Blue, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(6.dp))
                    Text(QuoteLibrary.forDate(today, quoteSalt, LocalAppLanguage.current), color = Ink, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    IconButton(onClick = { quoteSalt++ }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.Shuffle, t("shuffle_quote"), tint = Blue, modifier = Modifier.size(17.dp))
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
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t("my_resolutions"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Text(t("see_all"), color = Muted, fontSize = 12.sp, modifier = Modifier.clickable(onClick = onSeeAll))
            }
        }
        if (goals.isEmpty()) item { EmptyCard() }
        else if (matchingGoals.isEmpty()) item { Text(t("no_match_search"), color = Muted, fontSize = 13.sp) }
        else item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                matchingGoals.take(2).forEachIndexed { index, goal -> EnterAnimated(index, Modifier.weight(1f)) { MiniCard(goal, index, Modifier, today, zone) } }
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

    Column(Modifier.fillMaxSize().padding(horizontal = IWillMetrics.ScreenGutter, vertical = 16.dp)) {
        Text(t("all_goals"), color = Ink, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text(t("filter_help"), color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Active" to "active", "Completed" to "completed", "Archived" to "archived").forEach { (value, key) ->
                FilterChip(selected = filter == value, onClick = { filter = value }, label = { Text(t(key)) })
            }
        }
        Spacer(Modifier.height(8.dp))
        // Wrap category chips across rows so labels stay horizontal on small screens.
        categories.chunked(3).forEach { rowCats ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                rowCats.forEach { cat ->
                    FilterChip(selected = categoryFilter == cat, onClick = { categoryFilter = cat }, label = { Text(localizedCategory(cat)) })
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(t("sort_by"), color = Muted, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Deadline" to "deadline", "Title" to "title", "Newest" to "newest").forEach { (value, key) ->
                FilterChip(selected = sortBy == value, onClick = { sortBy = value }, label = { Text(t(key)) })
            }
        }
        Spacer(Modifier.height(12.dp))
        if (goals.isEmpty()) EmptyCard()
        else if (filtered.isEmpty()) Text(t("no_goals_filter"), color = Muted, fontSize = 13.sp)
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
        Text(formatLocalDate(LocalDate.now(zone), "EEEE, d MMMM yyyy"), color = Muted, fontSize = 13.sp)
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
                    Text(t("balance_title"), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
                    Text(t("balance_help"), color = Muted, fontSize = 13.sp, lineHeight = 18.sp)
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
    GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t("todo_title"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                if (todos.isNotEmpty()) {
                    Text(t("todo_count").format(doneCount, todos.size), color = Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = onInputChange,
                    placeholder = { Text(t("todo_add_hint"), fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).height(52.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, color = Ink)
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(onClick = onAdd) { Icon(Icons.Default.Add, t("add"), modifier = Modifier.size(19.dp)) }
            }
            if (todos.isEmpty()) {
                Text(t("todo_empty"), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 12.dp))
            } else {
                val animatedProgress by animateFloatAsState(
                    targetValue = if (todos.isEmpty()) 0f else doneCount.toFloat() / todos.size,
                    animationSpec = tween(600, easing = FastOutSlowInEasing),
                    label = "todo-progress"
                )
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = MaterialTheme.colorScheme.tertiary,
                    trackColor = TrackColor
                )
                Spacer(Modifier.height(8.dp))
                todos.forEach { todo ->
                    TodoRow(todo, onToggle, onDelete)
                }
                if (doneCount > 0) {
                    TextButton(onClick = onClearDone, modifier = Modifier.padding(top = 2.dp)) {
                        Text(t("todo_clear_done"), color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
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
    backupStatus: String,
    backupStatusCount: Int,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    currentLanguage: AppLanguage,
    darkTheme: Boolean,
    lowEndTransitions: Boolean,
    hapticIntensity: Int,
    streakReminderEnabled: Boolean,
    streakReminderHour: Int,
    streakReminderMinute: Int,
    onLanguageChange: (String) -> Unit,
    onThemeChange: (Boolean) -> Unit,
    onTransitionModeChange: (Boolean) -> Unit,
    onHapticIntensityChange: (Int) -> Unit,
    onStreakReminderChange: (Boolean, Int, Int) -> Unit
) {
    val context = LocalContext.current
    var confirmRestore by remember { mutableStateOf(false) }
    val today = LocalDate.now(zone)
    val weekly = ProgressEngine.weeklyReview(goals, checks, today, zone)
    val streaks = ProgressEngine.streakSummary(goals, checks, today, zone)
    val completedCount = goals.count { it.completedAt != null }
    val archivedCount = goals.count { it.archived }
    val overallPercent = if (goals.isEmpty()) 0 else (completedCount * 100 / goals.size).coerceIn(0, 100)
    val achievements = ProgressEngine.achievements(goals, checks, today, zone)
    var reflection by remember(todayReflection) { mutableStateOf(todayReflection) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text(t("your_insights"), color = Ink, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text(t("every_checkin"), color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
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
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                Text(t("overall_progress"), color = Muted, fontSize = 11.sp)
                Text("$overallPercent%", color = Blue, fontWeight = FontWeight.ExtraBold, fontSize = 29.sp)
                LinearProgressIndicator(progress = { overallPercent / 100f }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Blue, trackColor = TrackColor)
            }
        }
        if (archivedCount > 0) {
            Text(t("archived_streak_summary").format(archivedCount, streaks.goalsWithStreak), color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                Text(t("reflection_title"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(t("reflection_privacy"), color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = reflection, onValueChange = { reflection = it.take(500) }, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 4, placeholder = { Text(t("reflection_placeholder")) })
                TextButton(onClick = { onSaveReflection(reflection) }) { Text(t("save_reflection")) }
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                Text(t("monthly_activity"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(t("activity_30_days"), color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                val monthDays = (29 downTo 0).map { today.minusDays(it.toLong()) }
                val maxDaily = monthDays.maxOfOrNull { day -> checks.count { it.day == ProgressEngine.dayKey(day) && it.completed } }?.coerceAtLeast(1) ?: 1
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    monthDays.forEach { day ->
                        val count = checks.count { it.day == ProgressEngine.dayKey(day) && it.completed }
                        val tint = when {
                            count == 0 -> MaterialTheme.colorScheme.surfaceVariant
                            count >= maxDaily -> MaterialTheme.colorScheme.primary
                            count * 2 >= maxDaily -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                            else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        }
                        Box(Modifier.weight(1f).aspectRatio(1f).background(tint, RoundedCornerShape(3.dp)))
                    }
                }
                Text(t("activity_axis"), color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text(t("weekly_activity"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(18.dp))
                val days = (6 downTo 0).map { offset -> today.minusDays(offset.toLong()) }
                val counts = days.map { date ->
                    checks.count { it.day == ProgressEngine.dayKey(date) && it.completed }
                }
                val max = (counts.maxOrNull() ?: 0).coerceAtLeast(1)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    counts.forEachIndexed { index, count ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.width(25.dp).height((32 + 55f * count / max).dp).background(if (index == 6) Blue else Blue.copy(alpha = 0.25f), RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)))
                            Text(
                                days[index].dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault()).take(2),
                                color = Muted,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                Text(t("weekly_review"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                Text(t("weekly_completion").format(weekly.completionPercent), color = Blue, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                LinearProgressIndicator(progress = { weekly.completionPercent / 100f }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Blue, trackColor = TrackColor)
                Spacer(Modifier.height(9.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(t("weekly_completed").format(weekly.completedCheckIns), color = MaterialTheme.colorScheme.tertiary, fontSize = 11.sp)
                    Text(t("weekly_missed").format(weekly.missedCheckIns), color = Muted, fontSize = 11.sp)
                }
                Text(t("weekly_pending").format(weekly.pendingCheckIns), color = Blue, fontSize = 11.sp)
                Text(t("active_resolutions_week").format(weekly.activeGoals), color = Muted, fontSize = 11.sp)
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
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                Text(t("language"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(t("language_help"), color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                AppLanguage.entries.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { lang ->
                            FilterChip(
                                selected = currentLanguage == lang,
                                onClick = { onLanguageChange(lang.code) },
                                label = { Text(lang.nativeName) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(t("appearance"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(t("dark_mode_help"), color = Muted, fontSize = 11.sp)
                }
                Switch(checked = darkTheme, onCheckedChange = onThemeChange)
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(40.dp).background(BlueTint, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = Blue, modifier = Modifier.size(21.dp))
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Daily streak reminder", color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            if (streakReminderEnabled) "Next check-in at %02d:%02d".format(streakReminderHour, streakReminderMinute)
                            else "A gentle nudge before the day ends",
                            color = Muted,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = streakReminderEnabled,
                        onCheckedChange = { onStreakReminderChange(it, streakReminderHour, streakReminderMinute) }
                    )
                }
                if (streakReminderEnabled) {
                    var reminderTime by remember(streakReminderHour, streakReminderMinute) {
                        mutableStateOf("%02d:%02d".format(streakReminderHour, streakReminderMinute))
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
                        label = { Text("Reminder time") },
                        leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = Blue) },
                        supportingText = { Text("24-hour format · follows your device time zone") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                Text(t("transition_mode"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(t("transition_mode_help"), color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = !lowEndTransitions,
                        onClick = { onTransitionModeChange(false) },
                        label = { Text(t("full_screen_transitions")) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = lowEndTransitions,
                        onClick = { onTransitionModeChange(true) },
                        label = { Text(t("low_end_transitions")) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                if (Build.VERSION.SDK_INT >= 31) {
                    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                    if (!alarmManager.canScheduleExactAlarms()) {
                        Text(t("exact_alarms"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(t("exact_alarms_help"), color = Muted, fontSize = 11.sp)
                        TextButton(onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                        .setData(Uri.parse("package:${context.packageName}"))
                                )
                            }
                        }) { Text(t("exact_alarms_enable"), color = Blue) }
                        Spacer(Modifier.height(9.dp))
                    }
                }
                Text(t("haptic_feedback"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(t("haptic_feedback_help"), color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(0 to "haptic_off", 1 to "haptic_light", 2 to "haptic_full").forEach { (level, label) ->
                        FilterChip(
                            selected = hapticIntensity == level,
                            onClick = { onHapticIntensityChange(level) },
                            label = { Text(t(label)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                Text(t("offline_privacy"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(t("offline_privacy_help"), color = Muted, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                Text(t("about_app"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(t("version_info"), color = Blue, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                Text(t("creators"), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius)) {
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                Text(t("backup_restore"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(t("backup_help"), color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onBackup, modifier = Modifier.fillMaxWidth()) { Text(t("export_backup")) }
                    OutlinedButton(onClick = { confirmRestore = true }, modifier = Modifier.fillMaxWidth()) { Text(t("restore_backup")) }
                }
                if (backupStatus.isNotBlank()) {
                    Text(if (backupStatus == "backup_restored") t(backupStatus).format(backupStatusCount) else t(backupStatus), color = Blue, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                }
                Text(t("restore_warning"), color = Muted, fontSize = 10.sp)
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
}

/** Prominent daily-streak card: animated count, motivation line, record chip and the last 7 days as dots. */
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
    val animatedBest by animateIntAsState(
        targetValue = streaks.bestEverStreak,
        animationSpec = tween(950, delayMillis = 80, easing = FastOutSlowInEasing),
        label = "best-streak-count"
    )
    val days = (6 downTo 0).map { today.minusDays(it.toLong()) }
    val weeklyPercent = ProgressEngine.weeklyReview(goals, checks, today, zone).completionPercent
    val animatedWeekly by animateIntAsState(
        targetValue = weeklyPercent,
        animationSpec = tween(1000, delayMillis = 140, easing = FastOutSlowInEasing),
        label = "weekly-percent-count"
    )
    val animatedDone by animateIntAsState(
        targetValue = dailyProgress.completed,
        animationSpec = tween(650, easing = FastOutSlowInEasing),
        label = "daily-completed-count"
    )
    val isDark = LocalIsDarkTheme.current
    val heroColors = if (isDark) {
        listOf(Color(0xFF0E3B30), Color(0xFF144B4F), Color(0xFF1C3A50))
    } else {
        listOf(Color(0xFF0E6B55), Color(0xFF1B8675), Color(0xFF2E6E9E))
    }
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(if (isDark) 10.dp else 8.dp, RoundedCornerShape(IWillMetrics.CardRadius))
            .clip(RoundedCornerShape(IWillMetrics.CardRadius))
            .background(Brush.linearGradient(heroColors))
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("TODAY'S PROGRESS", color = Color.White.copy(alpha = .78f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("$animatedDone", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp)
                        Text(" / ${dailyProgress.total}", color = Color.White.copy(alpha = .65f), fontWeight = FontWeight.Bold, fontSize = 19.sp, modifier = Modifier.padding(bottom = 3.dp))
                        Spacer(Modifier.width(7.dp))
                    }
                    Text(
                        when {
                            dailyProgress.total == 0 -> t("create_first_resolution")
                            dailyProgress.percent >= 100 -> t("all_done_body")
                            else -> "${dailyProgress.total - dailyProgress.completed} more to keep the streak alive."
                        },
                        color = Color.White.copy(alpha = .86f), fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp)
                    )
                }
                ProgressRing(
                    dailyProgress.percent,
                    size = 72.dp,
                    stroke = 7.dp,
                    accent = Color.White,
                    track = Color.White.copy(alpha = .25f),
                    textColor = Color.White
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "${animatedCount}d 🔥" to "current streak",
                    "${animatedBest}d" to "best streak",
                    "$animatedWeekly%" to "this week"
                ).forEach { (value, label) ->
                    Column(
                        Modifier.weight(1f).background(Color.White.copy(alpha = .16f), RoundedCornerShape(14.dp)).padding(horizontal = 11.dp, vertical = 9.dp)
                    ) {
                        Text(value, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        Text(label, color = Color.White.copy(alpha = .8f), fontSize = 10.sp)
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
                        .background(if (selected) Blue else TrackColor, RoundedCornerShape(14.dp))
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase(Locale.getDefault()).take(3),
                        color = if (selected) Color.White.copy(alpha = 0.85f) else Muted,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        date.dayOfMonth.toString(),
                        color = if (selected) Color.White else Ink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.padding(top = 4.dp)) {
                        if (hasCheckIn) Box(Modifier.size(5.dp).background(if (selected) Color.White else MintAccent, CircleShape))
                        if (hasDeadline) Box(Modifier.size(5.dp).background(if (selected) Color.White else CoralAccent, CircleShape))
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

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(if (initial == null) t("new_resolution") else t("edit_resolution"), fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text(t("what_achieve")) }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text(t("notes_optional")) }, minLines = 2, maxLines = 3)
                Text(t("templates"), color = Muted, fontSize = 12.sp)
                Text(t("template_help"), color = Muted, fontSize = 10.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    AssistChip(onClick = { title = "Read regularly"; note = "Read for 15 minutes"; category = "Study" }, label = { Text(t("template_reading"), fontSize = 10.sp) })
                    AssistChip(onClick = { title = "Exercise"; note = "Move for 20 minutes"; category = "Health" }, label = { Text(t("template_exercise"), fontSize = 10.sp) })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    AssistChip(onClick = { title = "Save money"; note = "Set aside a small amount"; category = "Finance" }, label = { Text(t("template_savings"), fontSize = 10.sp) })
                    AssistChip(onClick = { title = "Study"; note = "Study for 25 minutes"; category = "Study" }, label = { Text(t("template_study"), fontSize = 10.sp) })
                }
                Text(t("category"), color = Muted, fontSize = 12.sp)
                // Flow-style rows so chips never stack letters vertically when the dialog is narrow.
                listOf(
                    listOf("Health", "Study", "Personal"),
                    listOf("Career", "Finance")
                ).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { item ->
                            FilterChip(
                                selected = category == item,
                                onClick = { category = item },
                                label = { Text(localizedCategory(item)) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = if (category in listOf("Health", "Study", "Personal", "Career", "Finance")) "" else category,
                    onValueChange = { category = it },
                    label = { Text(t("custom_category")) },
                    placeholder = { Text(t("custom_category_hint")) },
                    singleLine = true
                )
                Text(t("priority"), color = Muted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(1 to "low", 2 to "normal", 3 to "high").forEach { (value, key) ->
                        FilterChip(selected = priority == value, onClick = { priority = value }, label = { Text(t(key)) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = pinned, onCheckedChange = { pinned = it })
                    Text(t("pin_to_top"), color = Ink, fontSize = 13.sp)
                }
                Text(t("what_before"), color = Muted, fontSize = 12.sp)
                Box {
                    OutlinedButton(onClick = { typeMenuExpanded = true }) {
                        Text(t(deadlineType.localizationKey))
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
                    OutlinedButton(onClick = { showDatePicker = true }) {
                        Text(
                            if (deadlineType == com.joel.resolutions.data.ResolutionDeadlineType.BEFORE_BIRTHDAY) {
                                if (birthdayMonth != null && birthdayDay != null) {
                                    val birthday = LocalDate.of(2000, birthdayMonth!!, birthdayDay!!)
                                    t("birthday_date").format(birthday.dayOfMonth, birthday.month.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault()))
                                } else t("choose_birthday")
                            } else {
                                t("choose_date").format(selectedDate.dayOfMonth, selectedDate.month.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault()), selectedDate.year)
                            }
                        )
                    }
                } else {
                    val resolved = com.joel.resolutions.data.ResolutionDeadlineRules.resolve(
                        type = deadlineType,
                        today = today
                    )
                    Text(t("target_date_label").format(resolved.dayOfMonth, resolved.month.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault()), resolved.year), color = Muted, fontSize = 12.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(t("daily_reminder"), color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(t("daily_notification_help"), color = Muted, fontSize = 10.sp)
                        Text(t("android_reminder_delay"), color = Muted, fontSize = 9.sp)
                    }
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }
                if (reminderEnabled) {
                    OutlinedTextField(
                        value = reminderTime,
                        onValueChange = { reminderTime = it.filter { ch -> ch.isDigit() || ch == ':' }.take(5) },
                        label = { Text(t("reminder_time_label")) },
                        supportingText = { Text(t("24_hour_time_help")) },
                        singleLine = true,
                        isError = parsedReminderTime == null
                    )
                }
                Text(t("repeat_schedule"), color = Muted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(RepeatType.NONE to "repeat_none", RepeatType.DAILY to "repeat_daily", RepeatType.WEEKLY to "repeat_weekly").forEach { (value, label) ->
                        FilterChip(selected = repeatType == value, onClick = { repeatType = value }, label = { Text(t(label), fontSize = 10.sp) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(RepeatType.MONTHLY to "repeat_monthly", RepeatType.INTERVAL to "repeat_interval").forEach { (value, label) ->
                        FilterChip(selected = repeatType == value, onClick = { repeatType = value }, label = { Text(t(label), fontSize = 10.sp) })
                    }
                }
                if (repeatType == RepeatType.WEEKLY) {
                    Text(t("repeat_on"), color = Muted, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
                        java.time.DayOfWeek.entries.forEach { day ->
                            val selected = day.name in repeatDays.split(',')
                            FilterChip(selected = selected, onClick = {
                                val days = repeatDays.split(',').filter { it.isNotBlank() }.toMutableSet()
                                if (!days.add(day.name)) days.remove(day.name)
                                repeatDays = java.time.DayOfWeek.entries.filter { it.name in days }.joinToString(",") { it.name }
                            }, label = { Text(day.name.take(2), fontSize = 9.sp) })
                        }
                    }
                }
                if (repeatType == RepeatType.INTERVAL) {
                    OutlinedTextField(
                        value = repeatInterval.toString(),
                        onValueChange = { repeatInterval = it.toIntOrNull()?.coerceIn(1, 365) ?: repeatInterval },
                        label = { Text(t("days_between_reminders")) },
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            TextButton(enabled = title.isNotBlank() && targetIsAcceptable && (!reminderEnabled || parsedReminderTime != null), onClick = {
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
            }) { Text(if (initial == null) t("create") else t("save_changes")) }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(t("cancel")) } }
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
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
                }) { Text(t("select")) }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text(t("cancel")) } }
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
