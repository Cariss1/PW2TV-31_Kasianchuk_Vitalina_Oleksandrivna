package ua.kpi.biogasmonitorapp_pw2.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ua.kpi.biogasmonitorapp_pw2.model.BiogasReactor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcessDetailsScreen(
    reactor: BiogasReactor?,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Деталі: ${reactor?.id ?: "Не знайдено"}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (reactor == null) {
                Text("Дані про реактор відсутні або були видалені.")
            } else {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = reactor.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider()
                        Text("Температура бродіння: ${reactor.temperature} °C")
                        Text("Об'єм завантаженого субстрату: ${reactor.substrateVolume} м³")
                        Text("Концентрація метану (CH₄): ${reactor.methaneShare} %")
                        Text("Режим процесу: ${reactor.fermentationMode}")
                        Text("Відповідальний оператор: ${reactor.operatorEmail}")
                        Text(
                            text = "Добовий вихід біогазу: ${"%.2f".format(reactor.dailyBiogasYield)} м³/добу",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Вихід чистого метану: ${"%.2f".format(reactor.pureMethaneYield)} м³/добу",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Повернутися до головного меню")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryPlaceholderScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Журнал моніторингу (Заняття 8)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text("У наступному кроці (Заняття №8) тут буде підключено локальну базу даних Room.")
        }
    }
}