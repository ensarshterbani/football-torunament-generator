package com.example.footballmatchresultsgenerator.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import android.widget.Toast
import com.example.footballmatchresultsgenerator.data.model.CompetitionType
import com.example.footballmatchresultsgenerator.data.model.MatchFormat
import com.example.footballmatchresultsgenerator.ui.theme.footballGreen
import com.example.footballmatchresultsgenerator.ui.viewmodel.CreateCompetitionViewModel

// Helper composables first

@Composable
fun MatchFormatSection(
    title: String,
    selectedFormat: MatchFormat,
    onFormatSelected: (MatchFormat) -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MatchFormat.values().forEach { format ->
                val isSelected = format == selectedFormat
                if (isSelected) {
                    Button(
                        onClick = { onFormatSelected(format) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = footballGreen,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = when (format) {
                                MatchFormat.SINGLE_ROUND -> "Single Round"
                                MatchFormat.DOUBLE_ROUND -> "Home & Away"
                            },
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = { onFormatSelected(format) },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = when (format) {
                                MatchFormat.SINGLE_ROUND -> "Single Round"
                                MatchFormat.DOUBLE_ROUND -> "Home & Away"
                            },
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CreateButton(
    isCreating: Boolean,
    onCreate: () -> Unit
) {
    Button(
        onClick = onCreate,
        enabled = !isCreating,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = footballGreen)
    ) {
        if (isCreating) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                imageVector = Icons.Default.SportsSoccer,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create Competition")
        }
    }
}

@Composable
fun TeamNamesSection(
    teamNames: List<String>,
    onTeamNameChanged: (Int, String) -> Unit
) {
    Column {
        Text(
            text = "Team Names",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        
        teamNames.forEachIndexed { index, name ->
            OutlinedTextField(
                value = name,
                onValueChange = { onTeamNameChanged(index, it) },
                label = { Text("Team ${index + 1}") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                shape = RoundedCornerShape(12.dp)
            )
            if (index < teamNames.size - 1) {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun NumberOfTeamsSection(
    numberOfTeams: Int,
    onNumberOfTeamsChanged: (Int) -> Unit
) {
    Column {
        Text(
            text = "Number of Teams",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { if (numberOfTeams > 2) onNumberOfTeamsChanged(numberOfTeams - 1) },
                enabled = numberOfTeams > 2
            ) {
                Text(
                    text = "-",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Text(
                text = "$numberOfTeams",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            IconButton(
                onClick = { if (numberOfTeams < 32) onNumberOfTeamsChanged(numberOfTeams + 1) },
                enabled = numberOfTeams < 32
            ) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CompetitionNameSection(
    name: String,
    onNameChanged: (String) -> Unit
) {
    Column {
        Text(
            text = "Competition Name",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = name,
            onValueChange = onNameChanged,
            label = { Text("Enter competition name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun CompetitionTypeSection(
    selectedType: CompetitionType,
    onTypeSelected: (CompetitionType) -> Unit
) {
    Column {
        Text(
            text = "Competition Type",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CompetitionType.values().forEach { type ->
                val isSelected = type == selectedType
                if (isSelected) {
                    Button(
                        onClick = { onTypeSelected(type) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = footballGreen,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = when (type) {
                                CompetitionType.LEAGUE -> "League"
                                CompetitionType.GROUP_STAGE_KNOCKOUT -> "Group + Knockouts"
                            }
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = { onTypeSelected(type) },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = when (type) {
                                CompetitionType.LEAGUE -> "League"
                                CompetitionType.GROUP_STAGE_KNOCKOUT -> "Group + Knockouts"
                            }
                        )
                    }
                }
            }
        }
    }
}

// Main screen composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCompetitionScreen(
    onNavigateBack: () -> Unit,
    onCompetitionCreated: (Long) -> Unit,
    viewModel: CreateCompetitionViewModel = hiltViewModel()
) {
    val competitionName by viewModel.competitionName.collectAsState()
    val selectedType by viewModel.selectedType.collectAsState()
    val groupStageFormat by viewModel.groupStageFormat.collectAsState()
    val knockoutFormat by viewModel.knockoutFormat.collectAsState()
    val numberOfTeams by viewModel.numberOfTeams.collectAsState()
    val teamNames by viewModel.teamNames.collectAsState()
    val isCreating by viewModel.isCreating.collectAsState()
    val creationSuccess by viewModel.creationSuccess.collectAsState()
    val error by viewModel.error.collectAsState()
    
    val context = LocalContext.current
    
    LaunchedEffect(error) {
        error?.let { errorMessage ->
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }
    
    LaunchedEffect(creationSuccess) {
        creationSuccess?.let { competitionId ->
            onCompetitionCreated(competitionId)
            viewModel.resetCreationSuccess()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Create Competition",
                        fontWeight = FontWeight.Bold
                    )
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                CompetitionTypeSection(
                    selectedType = selectedType,
                    onTypeSelected = { viewModel.updateCompetitionType(it) }
                )
            }
            
            // Match format sections
            when (selectedType) {
                CompetitionType.LEAGUE -> {
                    item {
                        MatchFormatSection(
                            title = "League Format",
                            selectedFormat = groupStageFormat,
                            onFormatSelected = { viewModel.updateGroupStageFormat(it) }
                        )
                    }
                }
                CompetitionType.GROUP_STAGE_KNOCKOUT -> {
                    item {
                        MatchFormatSection(
                            title = "Group Stage Format",
                            selectedFormat = groupStageFormat,
                            onFormatSelected = { viewModel.updateGroupStageFormat(it) }
                        )
                    }
                    item {
                        MatchFormatSection(
                            title = "Knockout Format",
                            selectedFormat = knockoutFormat,
                            onFormatSelected = { viewModel.updateKnockoutFormat(it) }
                        )
                    }
                }
            }
            
            item {
                CompetitionNameSection(
                    name = competitionName,
                    onNameChanged = { viewModel.updateCompetitionName(it) }
                )
            }
            
            item {
                NumberOfTeamsSection(
                    numberOfTeams = numberOfTeams,
                    onNumberOfTeamsChanged = { viewModel.updateNumberOfTeams(it) }
                )
            }
            
            item {
                TeamNamesSection(
                    teamNames = teamNames,
                    onTeamNameChanged = { index, name ->
                        viewModel.updateTeamName(index, name)
                    }
                )
            }
            
            item {
                CreateButton(
                    isCreating = isCreating,
                    onCreate = { viewModel.createCompetition() }
                )
            }
        }
    }
}