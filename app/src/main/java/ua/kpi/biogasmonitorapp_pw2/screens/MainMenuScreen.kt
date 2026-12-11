package ua.kpi.biogasmonitorapp_pw2.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ua.kpi.biogasmonitorapp_pw2.model.BiogasReactor
import ua.kpi.biogasmonitorapp_pw2.viewmodel.BiogasUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuScreen(
    uiState: BiogasUiState,
    onSelectLevel: (String) -> Unit,
    onSelectFilter: (String) -> Unit,
    onDeleteReactor: (String) -> Unit,
    onNavigateToInput: () -> Unit,
    onNavigateToDetails: (String) -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val levels = listOf("Базовий", "Середній", "Просунутий")
    val filters = listOf("Усі", "Мезофільний", "Термофільний", "Психрофільний")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Біогазова установка • MVVM") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Режим демонстрації (Заняття 5–8):",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.height(6.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    levels.forEachIndexed { index, label ->
                        SegmentedButton(
                            selected = uiState.selectedLevel == label,
                            onClick = { onSelectLevel(label) },
                            shape = SegmentedButtonDefaults.itemShape(index, levels.size)
                        ) {
                            Text(label)
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Зведення біогазового комплексу",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Активних метантенків: ${uiState.reactors.size}")
                        if (uiState.selectedLevel != "Базовий") {
                            Text("Сумарний біогаз: ${"%.1f".format(uiState.totalDailyBiogas)} м³/добу")
                            Text("Чистий метан (CH₄): ${"%.1f".format(uiState.totalPureMethane)} м³/добу")
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onNavigateToInput,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("+ Новий замір")
                    }
                    if (uiState.selectedLevel != "Базовий") {
                        OutlinedButton(
                            onClick = onNavigateToHistory,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Журнал БД")
                        }
                    }
                }
            }

            if (uiState.selectedLevel == "Просунутий") {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filters.forEach { filter ->
                            FilterChip(
                                selected = uiState.selectedFilter == filter,
                                onClick = { onSelectFilter(filter) },
                                label = { Text(filter) }
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Реактори (${uiState.filteredReactors.size}):",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            items(uiState.filteredReactors, key = { it.id }) { reactor ->
                ReactorSummaryCard(
                    reactor = reactor,
                    showExtendedStats = uiState.selectedLevel == "Просунутий",
                    canDelete = uiState.selectedLevel != "Базовий",
                    onDelete = { onDeleteReactor(reactor.id) },
                    onClick = { onNavigateToDetails(reactor.id) }
                )
            }
        }
    }
}

@Composable
private fun ReactorSummaryCard(
    reactor: BiogasReactor,
    showExtendedStats: Boolean,
    canDelete: Boolean,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reactor.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Код: ${reactor.id} • ${reactor.temperature} °C",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Видалити",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Режим: ${reactor.fermentationMode}")
            if (showExtendedStats) {
                Text(
                    text = "Прогноз біогазу: ${"%.1f".format(reactor.dailyBiogasYield)} м³/добу (CH₄: ${reactor.methaneShare}%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}