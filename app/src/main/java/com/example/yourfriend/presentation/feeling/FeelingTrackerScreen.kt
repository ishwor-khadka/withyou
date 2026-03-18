package com.example.yourfriend.presentation.feeling

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.yourfriend.domain.model.FeelingEntry
import com.example.yourfriend.domain.model.FeelingOption
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private const val ROUTE_CHECK_IN = "check_in"
private const val ROUTE_CALENDAR = "calendar"

@Composable
fun FeelingTrackerRoute(
    viewModel: FeelingTrackerViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is FeelingTrackerEvent.Saved) {
                navController.navigate(ROUTE_CALENDAR)
            }
        }
    }

    FeelingTrackerNavHost(
        navController = navController,
        state = uiState,
        onFeelingSelected = viewModel::onFeelingSelected,
        onSaveClick = viewModel::saveSelectedFeeling,
        onDateSelected = viewModel::onDateSelected,
        onPreviousMonth = viewModel::onPreviousMonth,
        onNextMonth = viewModel::onNextMonth
    )
}

@Composable
private fun FeelingTrackerNavHost(
    navController: NavHostController,
    state: FeelingTrackerUiState,
    onFeelingSelected: (FeelingOption) -> Unit,
    onSaveClick: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = ROUTE_CHECK_IN
    ) {
        composable(ROUTE_CHECK_IN) {
            FeelingCheckInScreen(
                state = state,
                onFeelingSelected = onFeelingSelected,
                onSaveClick = onSaveClick,
                onOpenCalendar = { navController.navigate(ROUTE_CALENDAR) }
            )
        }
        composable(ROUTE_CALENDAR) {
            FeelingCalendarScreen(
                state = state,
                onDateSelected = { date ->
                    onDateSelected(date)
                    navController.navigate(ROUTE_CHECK_IN)
                },
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onAddToday = {
                    onDateSelected(state.today)
                    navController.navigate(ROUTE_CHECK_IN)
                }
            )
        }
    }
}

@Composable
private fun FeelingCheckInScreen(
    state: FeelingTrackerUiState,
    onFeelingSelected: (FeelingOption) -> Unit,
    onSaveClick: () -> Unit,
    onOpenCalendar: () -> Unit
) {
    val ambient = rememberInfiniteTransition(label = "ambient")
    val pulseAlpha by ambient.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFEDE9FE),
                        Color(0xFFFCE7F3),
                        Color(0xFFDBEAFE)
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(pulseAlpha)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0x80C4B5FD),
                            Color.Transparent,
                            Color(0x80F9A8D4)
                        )
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.systemBars
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(26.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.35f))
                        .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Today • ${state.today.format(DateTimeFormatter.ofPattern("EEE, MMM d"))}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF4B5563)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "How are you feeling?",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Medium,
                    fontStyle = FontStyle.Italic,
                    color = Color(0xFF7E22CE)
                )
                Spacer(modifier = Modifier.height(22.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    userScrollEnabled = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(state.feelingOptions) { option ->
                        val base = Color(option.colorHex)
                        val selected = state.selectedFeelingId == option.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { onFeelingSelected(option) }
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) base.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(24.dp)
                                ),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) base.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.24f)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = option.emoji, style = MaterialTheme.typography.headlineMedium)
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF374151)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onSaveClick,
                    enabled = state.selectedFeelingId != null,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Color(0xFFD1D5DB)
                    ),
                    contentPadding = PaddingValues(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFA855F7),
                                        Color(0xFFEC4899),
                                        Color(0xFF8B5CF6)
                                    )
                                ),
                                shape = RoundedCornerShape(999.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state.selectedFeelingId == null) "Select a mood" else "Save Feeling",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onOpenCalendar() }
                        .background(Color.White.copy(alpha = 0.28f))
                        .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "View Calendar",
                        color = Color(0xFF4B5563),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "→",
                        color = Color(0xFF4B5563),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun FeelingCalendarScreen(
    state: FeelingTrackerUiState,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddToday: () -> Unit
) {
    val dominant = mostFrequentMood(state.monthlyEntries, state.feelingOptions)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFE0E7FF),
                        Color(0xFFF3E8FF),
                        Color(0xFFFCE7F3)
                    )
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.systemBars,
            bottomBar = {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                        .navigationBarsPadding()
                ) {
                    Button(
                        onClick = onAddToday,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFFA855F7),
                                            Color(0xFFEC4899),
                                            Color(0xFF8B5CF6)
                                        )
                                    ),
                                    shape = RoundedCornerShape(999.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Add Today's Mood", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(innerPadding)
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }
                item {
                    MonthHeader(
                        displayedMonth = state.displayedMonth,
                        today = state.today,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth
                    )
                }
                item {
                    CalendarGrid(
                        displayedMonth = state.displayedMonth,
                        selectedDate = state.selectedDate,
                        today = state.today,
                        monthlyEntries = state.monthlyEntries,
                        feelingOptions = state.feelingOptions,
                        onDateSelected = onDateSelected
                    )
                }
                if (dominant != null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.32f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = dominant.first.emoji, style = MaterialTheme.typography.displaySmall)
                                Spacer(modifier = Modifier.size(12.dp))
                                Column {
                                    Text("Your mood this month", color = Color(0xFF6B7280), style = MaterialTheme.typography.bodySmall)
                                    Text(dominant.first.label, fontWeight = FontWeight.SemiBold)
                                    Text("${dominant.second} days", color = Color(0xFF6B7280), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthHeader(
    displayedMonth: YearMonth,
    today: LocalDate,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "‹",
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable { onPreviousMonth() }
                .background(Color.White.copy(alpha = 0.2f))
                .padding(top = 4.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xFF4F46E5), Color(0xFF9333EA))
                        ),
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium
                    )
                ) {
                    append(displayedMonth.format(DateTimeFormatter.ofPattern("MMMM")))
                }
            },
            style = MaterialTheme.typography.headlineLarge
        )
        Text(
            text = "›",
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable(enabled = displayedMonth < YearMonth.from(today)) { onNextMonth() }
                .background(Color.White.copy(alpha = 0.2f))
                .padding(top = 4.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineMedium,
            color = if (displayedMonth < YearMonth.from(today)) Color.Unspecified else Color(0x7F6B7280)
        )
    }
}

@Composable
private fun CalendarGrid(
    displayedMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    monthlyEntries: Map<LocalDate, FeelingEntry>,
    feelingOptions: List<FeelingOption>,
    onDateSelected: (LocalDate) -> Unit
) {
    val feelingColorMap = feelingOptions.associateBy { it.id }
    val gridItems = calendarItemsForMonth(displayedMonth)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF6B7280)
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            userScrollEnabled = false,
            modifier = Modifier.height(310.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(gridItems) { dateOrNull ->
                if (dateOrNull == null) {
                    Spacer(modifier = Modifier.size(42.dp))
                } else {
                    val entry = monthlyEntries[dateOrNull]
                    val selected = dateOrNull == selectedDate
                    val isFuture = dateOrNull.isAfter(today)
                    val moodColor = feelingColorMap[entry?.feelingId]?.colorHex?.let { Color(it) } ?: Color.White.copy(alpha = 0.12f)

                    Column(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (entry != null) moodColor.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.14f))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) Color(0xFF8B5CF6) else Color.White.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable(enabled = !isFuture) { onDateSelected(dateOrNull) },
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dateOrNull.dayOfMonth.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isFuture) Color(0x996B7280) else Color(0xFF374151)
                        )
                        Text(text = entry?.emoji ?: "", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

private fun mostFrequentMood(
    entries: Map<LocalDate, FeelingEntry>,
    options: List<FeelingOption>
): Pair<FeelingOption, Int>? {
    if (entries.isEmpty()) return null
    val grouped = entries.values.groupingBy { it.feelingId }.eachCount().maxByOrNull { it.value } ?: return null
    val option = options.firstOrNull { it.id == grouped.key } ?: return null
    return option to grouped.value
}

private fun calendarItemsForMonth(month: YearMonth): List<LocalDate?> {
    val firstDay = month.atDay(1)
    val daysInMonth = month.lengthOfMonth()
    val offset = firstDay.dayOfWeek.value % 7
    val items = mutableListOf<LocalDate?>()

    repeat(offset) { items += null }
    for (day in 1..daysInMonth) {
        items += month.atDay(day)
    }
    return items
}
