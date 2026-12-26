package com.joel.resolutions.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.joel.resolutions.data.AppLanguage
import com.joel.resolutions.data.AppTimeZone
import com.joel.resolutions.data.Localization
import com.joel.resolutions.data.UserProfile
import com.joel.resolutions.ui.theme.GlassCard
import com.joel.resolutions.ui.theme.IWillColors
import com.joel.resolutions.ui.theme.IWillMetrics
import com.joel.resolutions.ui.theme.LocalIsDarkTheme
import com.joel.resolutions.ui.theme.iWillHeroBackdrop
import androidx.compose.foundation.BorderStroke
import kotlinx.coroutines.delay
import java.time.ZoneId
import java.util.Locale

private val Canvas: Color @Composable get() = MaterialTheme.colorScheme.background
private val Ink: Color @Composable get() = MaterialTheme.colorScheme.onSurface
private val Muted: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val Blue: Color @Composable get() = MaterialTheme.colorScheme.primary
private val CardSurface: Color @Composable get() = MaterialTheme.colorScheme.surface

private val allCountries: List<String> by lazy {
    Locale.getISOCountries()
        .map { code -> Locale("en", code).displayCountry }
        .filter { it.isNotBlank() }
        .distinct()
        .sortedBy { it.lowercase(Locale.ENGLISH) }
}

private val purposes = listOf(
    "Build better habits" to "purpose_habits",
    "Hit a personal goal" to "purpose_goal",
    "Stay consistent with work" to "purpose_work",
    "Health and fitness" to "purpose_health",
    "Study or learning" to "purpose_study",
    "Something else" to "purpose_other"
)

/** Staggered entrance for onboarding content: rises and fades in, delayed by [index]. */
@Composable
private fun StepEnter(index: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay((index * 70L).coerceAtMost(420L))
        progress.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
    }
    Box(modifier.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 30f
    }) { content() }
}

/** Breathing hero badge shown on the welcome step. */
@Composable
private fun HeroBadge() {
    val pulse = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            pulse.animateTo(1f, tween(1400, easing = FastOutSlowInEasing))
            pulse.animateTo(0f, tween(1400, easing = FastOutSlowInEasing))
        }
    }
    Box(contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(64.dp + 18.dp * pulse.value)
                .graphicsLayer { alpha = 0.25f - 0.15f * pulse.value }
                .background(Blue, CircleShape)
        )
        Box(Modifier.size(64.dp).background(Blue.copy(alpha = 0.16f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Star, null, tint = Blue, modifier = Modifier.size(30.dp))
        }
    }
}

@Composable
fun OnboardingScreen(onFinished: (UserProfile) -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var countryQuery by remember { mutableStateOf("") }
    var followDevice by remember { mutableStateOf(true) }
    var fixedZoneId by remember { mutableStateOf(AppTimeZone.deviceZone().id) }
    var zoneQuery by remember { mutableStateOf("") }
    var hour by remember { mutableIntStateOf(9) }
    var minute by remember { mutableIntStateOf(0) }
    var remindersEnabledByDefault by remember { mutableStateOf(false) }
    var purpose by remember { mutableStateOf("") }
    var language by remember { mutableStateOf(AppLanguage.ENGLISH) }

    val filteredCountries = remember(countryQuery) {
        val q = countryQuery.trim()
        if (q.isEmpty()) allCountries else allCountries.filter { it.contains(q, ignoreCase = true) }
    }

    val filteredZones = remember(zoneQuery) {
        val all = AppTimeZone.selectableZoneIds()
        val q = zoneQuery.trim()
        if (q.isEmpty()) all else all.filter { it.contains(q, ignoreCase = true) }
    }

    val totalSteps = 6
    fun tr(key: String) = Localization.string(key, language)

    val canContinue = when (step) {
        0 -> true
        1 -> name.trim().length >= 2
        2 -> country.isNotBlank()
        3 -> followDevice || fixedZoneId.isNotBlank()
        4 -> true
        5 -> purpose.isNotBlank()
        else -> false
    }

    Column(
        Modifier
            .fillMaxSize()
            .iWillHeroBackdrop()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = IWillMetrics.ScreenGutter, vertical = 20.dp)
    ) {
        Text(tr("welcome_title"), color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (slideInVertically(tween(220)) { height -> height / 3 } + fadeIn(tween(200))) togetherWith
                    (slideOutVertically(tween(160)) { height -> -height / 4 } + fadeOut(tween(140)))
            },
            label = "onboarding-step-counter"
        ) { current ->
            Text(tr("step_of").format(current + 1, totalSteps), color = Muted, fontSize = 13.sp)
        }
        Spacer(Modifier.height(8.dp))
        val animatedProgress by animateFloatAsState(
            targetValue = (step + 1) / totalSteps.toFloat(),
            animationSpec = tween(520, easing = FastOutSlowInEasing),
            label = "onboarding-progress"
        )
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = Blue,
            trackColor = Muted.copy(alpha = 0.25f)
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(totalSteps) { index ->
                val width by animateDpAsState(
                    targetValue = if (index == step) 26.dp else 8.dp,
                    animationSpec = spring(stiffness = 420f),
                    label = "onboarding-dot-$index"
                )
                Box(
                    Modifier
                        .width(width)
                        .height(8.dp)
                        .background(if (index <= step) Blue else Muted.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        Box(Modifier.weight(1f)) {
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                val forward = targetState >= initialState
                (slideInHorizontally(tween(260)) { width -> if (forward) width / 4 else -width / 4 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(180)) { width -> if (forward) -width / 5 else width / 5 } + fadeOut(tween(140)))
            },
            label = "onboarding-step-transition"
        ) { currentStep ->
        when (currentStep) {
            0 -> {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StepEnter(0) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            HeroBadge()
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                    StepEnter(1) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(IWillMetrics.CardRadius),
                            border = BorderStroke(1.dp, if (LocalIsDarkTheme.current) IWillColors.DarkGlassBorder else IWillColors.GlassBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(20.dp)) {
                                Text(tr("onboard_intro_title"), color = Blue, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                                Text(tr("onboard_intro_body"), color = Ink, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 6.dp))
                                Text(tr("onboard_intro_privacy"), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                            }
                        }
                    }
                    StepEnter(2) {
                        Text(tr("how_it_works"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    listOf(tr("step_1"), tr("step_2"), tr("step_3")).forEachIndexed { stepIndex, stepText ->
                        StepEnter(3 + stepIndex) {
                            GlassCard(shape = RoundedCornerShape(IWillMetrics.RadiusMd), modifier = Modifier.fillMaxWidth()) {
                                Text(stepText, color = Ink, fontSize = 14.sp, modifier = Modifier.padding(14.dp))
                            }
                        }
                    }
                    StepEnter(6) {
                        Column {
                            Spacer(Modifier.height(4.dp))
                            Text(tr("language"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(tr("language_help"), color = Muted, fontSize = 13.sp)
                        }
                    }
                    StepEnter(7) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = language == lang,
                                    onClick = { language = lang },
                                    label = { Text("${lang.nativeName} (${lang.displayName})") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
            1 -> {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(tr("what_call_you"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(tr("name_privacy"), color = Muted, fontSize = 13.sp)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text(tr("your_name")) },
                        placeholder = { Text(tr("name_example")) }
                    )
                }
            }
            2 -> {
                Column(Modifier.fillMaxSize()) {
                    Text(tr("where_based"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(tr("search_country_hint"), color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = countryQuery,
                        onValueChange = { countryQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Muted) },
                        label = { Text(tr("search_country")) },
                        placeholder = { Text(tr("type_country")) }
                    )
                    if (country.isNotBlank()) {
                        Text(tr("selected").format(country), color = Blue, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                    } else Spacer(Modifier.height(8.dp))
                    GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius), modifier = Modifier.fillMaxWidth().weight(1f)) {
                        if (filteredCountries.isEmpty()) {
                            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                                Text(tr("no_country_match").format(countryQuery), color = Muted, fontSize = 13.sp)
                            }
                        } else {
                            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 4.dp)) {
                                items(filteredCountries, key = { it }) { item ->
                                    val selected = country == item
                                    Row(
                                        Modifier.fillMaxWidth().clickable {
                                            country = item
                                            countryQuery = item
                                            fixedZoneId = AppTimeZone.zoneIdForCountry(item).id
                                        }.background(if (selected) Blue.copy(alpha = 0.12f) else Color.Transparent)
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(item, color = if (selected) Blue else Ink, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                        if (selected) Text(tr("selected_short"), color = Blue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    HorizontalDivider(color = Muted.copy(alpha = 0.15f))
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                Column(Modifier.fillMaxSize()) {
                    Text(tr("your_timezone"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(tr("timezone_help"), color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    FilterChip(
                        selected = followDevice,
                        onClick = { followDevice = true },
                        label = { Text(tr("follow_device")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        tr("follow_device_help"),
                        color = Muted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    FilterChip(
                        selected = !followDevice,
                        onClick = { followDevice = false },
                        label = { Text(tr("fix_zone")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!followDevice) {
                        val countryZone = if (country.isNotBlank()) AppTimeZone.zoneIdForCountry(country).id else null
                        if (countryZone != null) {
                            TextButton(onClick = { fixedZoneId = countryZone }) {
                                Text(tr("use_country_default").format(country, countryZone))
                            }
                        }
                        OutlinedTextField(
                            value = zoneQuery,
                            onValueChange = { zoneQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) },
                            label = { Text(tr("search_timezone")) },
                            placeholder = { Text(tr("timezone_example")) }
                        )
                        Text(tr("selected_timezone").format(fixedZoneId), color = Blue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 6.dp))
                        GlassCard(shape = RoundedCornerShape(IWillMetrics.CardRadius), modifier = Modifier.fillMaxWidth().weight(1f)) {
                            LazyColumn(Modifier.fillMaxSize()) {
                                items(filteredZones, key = { it }) { id ->
                                    val selected = fixedZoneId == id
                                    Row(
                                        Modifier.fillMaxWidth().clickable { fixedZoneId = id }
                                            .background(if (selected) Blue.copy(alpha = 0.12f) else Color.Transparent)
                                            .padding(horizontal = 14.dp, vertical = 11.dp)
                                    ) {
                                        Text(id, color = if (selected) Blue else Ink, fontSize = 13.sp)
                                    }
                                    HorizontalDivider(color = Muted.copy(alpha = 0.15f))
                                }
                            }
                        }
                    } else {
                        val device = AppTimeZone.deviceZone()
                        Text(tr("device_zone_now").format(AppTimeZone.formatZoneLabel(device)), color = Blue, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
            4 -> {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(tr("when_nudge"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(tr("nudge_help"), color = Muted, fontSize = 13.sp)
                    Text(tr("quick_picks"), color = Muted, fontSize = 12.sp)
                    listOf(listOf(7, 8, 9, 10), listOf(12, 18, 20, 21)).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            row.forEach { h ->
                                FilterChip(selected = hour == h && minute == 0, onClick = { hour = h; minute = 0 }, label = { Text("%02d:00".format(h)) })
                            }
                        }
                    }
                    Text(tr("or_exact_time"), color = Muted, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = hour.toString(), onValueChange = { v -> v.toIntOrNull()?.let { if (it in 0..23) hour = it } }, modifier = Modifier.width(90.dp), label = { Text(tr("hour")) }, singleLine = true)
                        Text(":", color = Ink, fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = minute.toString().padStart(2, '0'), onValueChange = { v -> v.toIntOrNull()?.let { if (it in 0..59) minute = it } }, modifier = Modifier.width(90.dp), label = { Text(tr("min")) }, singleLine = true)
                    }
                    Text(tr("selected_time").format("%02d:%02d".format(hour, minute)), color = Blue, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tr("reminders_for_new_resolutions"), color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(tr("reminders_default_help"), color = Muted, fontSize = 11.sp)
                        }
                        Switch(
                            checked = remindersEnabledByDefault,
                            onCheckedChange = { remindersEnabledByDefault = it }
                        )
                    }
                }
            }
            5 -> {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(tr("use_for"), color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(tr("use_for_help"), color = Muted, fontSize = 13.sp)
                    purposes.forEach { (value, key) ->
                        FilterChip(selected = purpose == value, onClick = { purpose = value }, label = { Text(tr(key)) }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
        }
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            if (step == 2 || step == 3 || step == 5) {
                TextButton(onClick = {
                    if (step == 3) followDevice = true
                    if (step == 5 && purpose.isBlank()) purpose = "Something else"
                    step++
                }) { Text(tr("skip")) }
            }
            if (step > 0) {
                OutlinedButton(
                    onClick = { step-- },
                    modifier = Modifier.weight(1f).height(IWillMetrics.ButtonSecondaryHeight),
                    shape = RoundedCornerShape(IWillMetrics.RadiusPill)
                ) { Text(tr("back")) }
            }
            Button(
                enabled = canContinue,
                onClick = {
                    if (step < totalSteps - 1) step++
                    else {
                        onFinished(
                            UserProfile(
                                name = name.trim(),
                                country = country.trim(),
                                preferredHour = hour,
                                preferredMinute = minute,
                                remindersEnabledByDefault = remindersEnabledByDefault,
                                purpose = purpose,
                                timeZoneId = if (followDevice) AppTimeZone.FOLLOW_DEVICE else fixedZoneId,
                                languageCode = language.code,
                                onboardingComplete = true
                            )
                        )
                    }
                },
                modifier = Modifier.weight(1f).height(IWillMetrics.ButtonPrimaryHeight),
                shape = RoundedCornerShape(IWillMetrics.RadiusPill),
                colors = ButtonDefaults.buttonColors(containerColor = Blue)
            ) {
                Text(if (step < totalSteps - 1) tr("continue") else tr("get_started"))
            }
        }
    }
}
