package com.example.footballmatchresultsgenerator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.footballmatchresultsgenerator.data.model.*
import com.example.footballmatchresultsgenerator.ui.theme.footballGreen
import com.example.footballmatchresultsgenerator.ui.viewmodel.CompetitionViewModel

// Helper composables declared first

@Composable
fun GroupStandings(
    group: String,
    standings: List<Standings>
) {
    Text(
        text = "Group $group",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(8.dp))
    StandingsTable(standings = standings)
}

@Composable
fun StandingsTable(standings: List<Standings>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        LazyColumn {
            // Header
            item {
                Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Pos",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(40.dp)
                )
                Text(
                    text = "Team",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "P",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(30.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "W",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(30.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "D",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(30.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "L",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(30.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "GF",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(30.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "GA",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(30.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "GD",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(30.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Pts",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(40.dp),
                    textAlign = TextAlign.Center
                )
                }
            }
            
            item {
                Divider()
            }

            // Standings rows
            itemsIndexed(standings) { index, standing ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.width(40.dp)
                    )
                    Text(
                        text = standing.team.name,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${standing.matchesPlayed}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.width(30.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${standing.wins}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.width(30.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${standing.draws}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.width(30.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${standing.losses}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.width(30.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${standing.goalsFor}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.width(30.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${standing.goalsAgainst}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.width(30.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${standing.goalDifference}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.width(30.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${standing.points}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(40.dp),
                        textAlign = TextAlign.Center
                    )
                }

                if (index < standings.size - 1) {
                    Divider()
                }
            }
        }
    }
}

@Composable
fun StandingsTab(
    competition: Competition,
    standings: List<Standings>,
    teams: List<Team>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Standings",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (competition.type == CompetitionType.GROUP_STAGE_KNOCKOUT) {
            // Show standings by group
            val groups = teams.mapNotNull { it.group }.distinct().sorted()
            groups.forEach { group ->
                GroupStandings(
                    group = group,
                    standings = standings.filter { it.team.group == group }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        } else {
            // Show overall standings
            StandingsTable(standings = standings)
        }
    }
}

@Composable
fun MatchCard(
    matchWithTeams: MatchWithTeams,
    isEditMode: Boolean,
    onResultUpdated: (Long, Int, Int) -> Unit,
    onResultCleared: (Long) -> Unit
) {
    val match = matchWithTeams.match
    val homeTeam = matchWithTeams.homeTeam
    val awayTeam = matchWithTeams.awayTeam

    var homeScore by remember { mutableStateOf(match.homeTeamScore?.toString() ?: "") }
    var awayScore by remember { mutableStateOf(match.awayTeamScore?.toString() ?: "") }
    var isEditing by remember { mutableStateOf(!match.isPlayed) }

    // Update the score fields when match data changes
    LaunchedEffect(match.homeTeamScore, match.awayTeamScore, match.isPlayed) {
        homeScore = match.homeTeamScore?.toString() ?: ""
        awayScore = match.awayTeamScore?.toString() ?: ""
        isEditing = !match.isPlayed
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = homeTeam.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (match.isPlayed && (!isEditMode || !isEditing)) {
                        // Show final result (black color, not green)
                        Text(
                            text = "${match.homeTeamScore} - ${match.awayTeamScore}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    } else if (isEditMode) {
                        // Show input fields with X placeholders
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = homeScore,
                                onValueChange = { homeScore = it },
                                placeholder = {
                                    Text(
                                        text = "X",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                            alpha = 0.4f
                                        )
                                    )
                                },
                                modifier = Modifier.width(60.dp),
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                                    fontWeight = FontWeight.Bold
                                ),
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )

                            Text(
                                text = "—",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = awayScore,
                                onValueChange = { awayScore = it },
                                placeholder = {
                                    Text(
                                        text = "X",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                            alpha = 0.4f
                                        )
                                    )
                                },
                                modifier = Modifier.width(60.dp),
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                                    fontWeight = FontWeight.Bold
                                ),
                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    } else {
                        // Not in edit mode - show unplayed match indicator
                        Text(
                            text = "X - X",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }

                Text(
                    text = awayTeam.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }

            // Only show buttons when in edit mode
            if (isEditMode) {
                Spacer(modifier = Modifier.height(12.dp))

                if (match.isPlayed && !isEditing) {
                    // Show Edit and Clear buttons for played matches
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { isEditing = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Edit Result")
                        }

                        OutlinedButton(
                            onClick = {
                                homeScore = ""
                                awayScore = ""
                                onResultCleared(match.id)
                                isEditing = false
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Clear")
                        }
                    }
                } else {
                    // Show Generate, Save/Update buttons for unplayed or editing matches
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val randomHome = (0..5).random()
                                val randomAway = (0..5).random()
                                homeScore = randomHome.toString()
                                awayScore = randomAway.toString()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Generate")
                        }

                        if (homeScore.isNotEmpty() && awayScore.isNotEmpty()) {
                            Button(
                                onClick = {
                                    val home = homeScore.toIntOrNull() ?: 0
                                    val away = awayScore.toIntOrNull() ?: 0
                                    onResultUpdated(match.id, home, away)
                                    isEditing = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = footballGreen),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (match.isPlayed) "Update" else "Save")
                            }
                        }

                        if (isEditing && match.isPlayed) {
                            OutlinedButton(
                                onClick = {
                                    homeScore = match.homeTeamScore?.toString() ?: ""
                                    awayScore = match.awayTeamScore?.toString() ?: ""
                                    isEditing = false
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoundSelector(
    rounds: List<Int>,
    selectedRound: Int,
    isEditMode: Boolean,
    onRoundSelected: (Int) -> Unit,
    onEditModeToggled: () -> Unit
) {
    // Edit switch instead of "Round X" text
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Edit",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Switch(
            checked = isEditMode,
            onCheckedChange = { onEditModeToggled() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = footballGreen,
                checkedTrackColor = footballGreen.copy(alpha = 0.5f)
            )
        )
    }
    Spacer(modifier = Modifier.height(12.dp))

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(rounds) { round ->
            FilterChip(
                onClick = { onRoundSelected(round) },
                label = { Text("Round $round") },
                selected = round == selectedRound,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = footballGreen,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FixturesTab(
    competition: Competition,
    matches: List<MatchWithTeams>,
    selectedRound: Int,
    isEditMode: Boolean,
    onRoundSelected: (Int) -> Unit,
    onEditModeToggled: () -> Unit,
    onMatchResultUpdated: (Long, Int, Int) -> Unit,
    onMatchResultCleared: (Long) -> Unit,
    onRoundRandomized: (Int) -> Unit
) {
    val rounds = matches.map { it.match.round }.distinct().sorted()
    val groups = matches.mapNotNull { it.match.group }.distinct().sorted()
    val knockoutRounds = matches.filter { it.match.isKnockout }.map { it.match.round }.distinct().sorted()
    
    var selectedGroup by remember { mutableStateOf(groups.firstOrNull() ?: "") }
    var selectedStage by remember { mutableStateOf(if (groups.isNotEmpty()) "GROUP" else "KNOCKOUT") }
    var isGroupStageComplete by remember { mutableStateOf(false) }
    
    // Check if group stage is complete
    LaunchedEffect(matches) {
        if (competition.type == CompetitionType.GROUP_STAGE_KNOCKOUT) {
            isGroupStageComplete = matches.filter { !it.match.isKnockout }.all { it.match.isPlayed }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Stage selector for group stage + knockout competitions
        if (competition.type == CompetitionType.GROUP_STAGE_KNOCKOUT) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    onClick = { selectedStage = "GROUP" },
                    label = { Text("Group Stage") },
                    selected = selectedStage == "GROUP",
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = footballGreen,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    onClick = { 
                        if (isGroupStageComplete) {
                            selectedStage = "KNOCKOUT" 
                        }
                    },
                    label = { 
                        Text(
                            text = if (isGroupStageComplete) "Knockout" else "Knockout (Locked)",
                            color = if (isGroupStageComplete) 
                                MaterialTheme.colorScheme.onSurface 
                            else 
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        ) 
                    },
                    selected = selectedStage == "KNOCKOUT",
                    enabled = isGroupStageComplete,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = footballGreen,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.surface,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        if (selectedStage == "GROUP" && groups.isNotEmpty()) {
            // Group selector
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(groups) { group ->
                    FilterChip(
                        onClick = { selectedGroup = group },
                        label = { Text("Group $group") },
                        selected = group == selectedGroup,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = footballGreen,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Show group stage matches
            val groupMatches = matches.filter { it.match.group == selectedGroup && !it.match.isKnockout }
            val groupRounds = groupMatches.map { it.match.round }.distinct().sorted()
            
            if (groupRounds.isNotEmpty()) {
                RoundSelector(
                    rounds = groupRounds,
                    selectedRound = selectedRound,
                    isEditMode = isEditMode,
                    onRoundSelected = onRoundSelected,
                    onEditModeToggled = onEditModeToggled
                )

                Spacer(modifier = Modifier.height(12.dp))
                
                // Randomize Round button - only show when in edit mode
                if (isEditMode) {
                    OutlinedButton(
                        onClick = { onRoundRandomized(selectedRound) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = footballGreen
                        )
                    ) {
                        Text("Randomize All")
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                val roundMatches = groupMatches.filter { it.match.round == selectedRound }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(roundMatches) { matchWithTeams ->
                        MatchCard(
                            matchWithTeams = matchWithTeams,
                            isEditMode = isEditMode,
                            onResultUpdated = onMatchResultUpdated,
                            onResultCleared = onMatchResultCleared
                        )
                    }
                }
            }
        } else if (selectedStage == "KNOCKOUT" && knockoutRounds.isNotEmpty()) {
            // Show knockout stage matches
            val knockoutMatches = matches.filter { it.match.isKnockout }
            
            Text(
                text = "Knockout Stage",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(knockoutMatches) { matchWithTeams ->
                    MatchCard(
                        matchWithTeams = matchWithTeams,
                        isEditMode = isEditMode,
                        onResultUpdated = onMatchResultUpdated,
                        onResultCleared = onMatchResultCleared
                    )
                }
            }
        } else if (rounds.isNotEmpty()) {
            RoundSelector(
                rounds = rounds,
                selectedRound = selectedRound,
                isEditMode = isEditMode,
                onRoundSelected = onRoundSelected,
                onEditModeToggled = onEditModeToggled
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Randomize Round button - only show when in edit mode (for league competitions)
            if (isEditMode) {
                OutlinedButton(
                    onClick = { onRoundRandomized(selectedRound) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = footballGreen
                    )
                ) {
                    Text("Randomize All")
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            val roundMatches = matches.filter { it.match.round == selectedRound }
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(roundMatches) { matchWithTeams ->
                    MatchCard(
                        matchWithTeams = matchWithTeams,
                        isEditMode = isEditMode,
                        onResultUpdated = onMatchResultUpdated,
                        onResultCleared = onMatchResultCleared
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No fixtures available")
            }
        }
    }
}

// Main screen composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompetitionScreen(
    onNavigateBack: () -> Unit,
    viewModel: CompetitionViewModel = hiltViewModel()
) {
    val competition by viewModel.competition.collectAsState()
    val teams by viewModel.teams.collectAsState()
    val matches by viewModel.matches.collectAsState()
    val standings by viewModel.standings.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val selectedRound by viewModel.selectedRound.collectAsState()
    val isEditMode by viewModel.isEditMode.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = footballGreen)
        }
        return
    }

    val comp = competition
    if (comp == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Competition not found",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onNavigateBack,
                    colors = ButtonDefaults.buttonColors(containerColor = footballGreen)
                ) {
                    Text("Go Back")
                }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = comp.name,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (comp.type) {
                                CompetitionType.LEAGUE -> "League Competition"
                                CompetitionType.GROUP_STAGE_KNOCKOUT -> "Group Stage + Knockouts"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Fixtures") },
                    icon = { Icon(Icons.Default.SportsSoccer, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Standings") },
                    icon = { Icon(Icons.Default.TableChart, contentDescription = null) }
                )
            }

            when (selectedTab) {
                0 -> FixturesTab(
                    competition = comp,
                    matches = matches,
                    selectedRound = selectedRound,
                    isEditMode = isEditMode,
                    onRoundSelected = { viewModel.selectRound(it) },
                    onEditModeToggled = { viewModel.toggleEditMode() },
                    onMatchResultUpdated = { matchId, homeScore, awayScore ->
                        viewModel.updateMatchResult(matchId, homeScore, awayScore)
                    },
                    onMatchResultCleared = { matchId ->
                        viewModel.clearMatchResult(matchId)
                    },
                    onRoundRandomized = { round ->
                        viewModel.randomizeRound(round)
                    }
                )
                1 -> StandingsTab(
                    competition = comp,
                    standings = standings,
                    teams = teams
                )
            }
        }
    }
}