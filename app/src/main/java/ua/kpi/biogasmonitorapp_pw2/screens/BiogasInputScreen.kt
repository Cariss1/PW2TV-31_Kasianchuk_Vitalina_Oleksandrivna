package ua.kpi.biogasmonitorapp_pw2.screens

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ua.kpi.biogasmonitorapp_pw2.model.BiogasReactor

data class BiogasFormState(
    val reactorName: String = "",
    val temperature: String = "",
    val substrateVolume: String = "",
    val methaneShare: String = "",
    val operatorEmail: String = "",
    val nameError: String? = null,
    val tempError: String? = null,
    val volumeError: String? = null,
    val methaneError: String? = null,
    val emailError: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiogasInputScreen(
    onBack: () -> Unit,
    onReactorValidated: (BiogasReactor) -> Unit = {}
) {
    var formState by remember { mutableStateOf(BiogasFormState()) }
    var isSubmitting by remember { mutableStateOf(false) }
    var savedReactor by remember { mutableStateOf<BiogasReactor?>(null) }
    val scope = rememberCoroutineScope()

    fun validateAll(state: BiogasFormState): BiogasFormState {
        val nameErr = when {
            state.reactorName.isBlank() -> "Введіть назву або номер метантенка"
            state.reactorName.trim().length < 3 -> "Назва має містити мінімум 3 символи"
            else -> null
        }

        val tempVal = state.temperature.replace(',', '.').toDoubleOrNull()
        val tempErr = when {
            state.temperature.isBlank() -> "Вкажіть температуру бродіння"
            tempVal == null -> "Введіть коректне число"
            tempVal !in 5.0..75.0 -> "Допустимий діапазон: 5.0 – 75.0 °C"
            else -> null
        }

        val volVal = state.substrateVolume.replace(',', '.').toDoubleOrNull()
        val volErr = when {
            state.substrateVolume.isBlank() -> "Вкажіть об'єм завантаженої сировини"
            volVal == null -> "Введіть коректне число"
            volVal !in 1.0..1000.0 -> "Допустимий об'єм: 1.0 – 1000.0 м³"
            else -> null
        }

        val ch4Val = state.methaneShare.replace(',', '.').toDoubleOrNull()
        val ch4Err = when {
            state.methaneShare.isBlank() -> "Вкажіть частку метану (CH₄)"
            ch4Val == null -> "Введіть коректне число"
            ch4Val !in 20.0..95.0 -> "Допустима концентрація: 20.0 – 95.0 %"
            else -> null
        }

        val emailErr = when {
            state.operatorEmail.isBlank() -> "Введіть email відповідального оператора"
            !Patterns.EMAIL_ADDRESS.matcher(state.operatorEmail.trim()).matches() ->
                "Некоректний формат електронної пошти"
            else -> null
        }

        return state.copy(
            nameError = nameErr,
            tempError = tempErr,
            volumeError = volErr,
            methaneError = ch4Err,
            emailError = emailErr
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Параметри біогазової установки") },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Реєстрація показників метантенка",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // 1. Назва реактора
            OutlinedTextField(
                value = formState.reactorName,
                onValueChange = {
                    formState = formState.copy(reactorName = it, nameError = null)
                    savedReactor = null
                },
                label = { Text("Назва / код реактора") },
                placeholder = { Text("Наприклад: Метантенк №4") },
                isError = formState.nameError != null,
                supportingText = {
                    Text(formState.nameError ?: "Унікальний ідентифікатор установки")
                },
                trailingIcon = {
                    if (formState.nameError != null) {
                        Icon(Icons.Default.Warning, contentDescription = "Помилка", tint = MaterialTheme.colorScheme.error)
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            // 2. Температура бродіння
            OutlinedTextField(
                value = formState.temperature,
                onValueChange = {
                    formState = formState.copy(temperature = it, tempError = null)
                    savedReactor = null
                },
                label = { Text("Температура бродіння (°C)") },
                placeholder = { Text("37.5") },
                isError = formState.tempError != null,
                supportingText = {
                    Text(formState.tempError ?: "Мезофільний режим: 35–40 °C, термофільний: 50–55 °C")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // 3. Об'єм субстрату
            OutlinedTextField(
                value = formState.substrateVolume,
                onValueChange = {
                    formState = formState.copy(substrateVolume = it, volumeError = null)
                    savedReactor = null
                },
                label = { Text("Об'єм сировини (м³)") },
                placeholder = { Text("110.0") },
                isError = formState.volumeError != null,
                supportingText = {
                    Text(formState.volumeError ?: "Робочий об'єм органічного субстрату (1–1000 м³)")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // 4. Частка метану
            OutlinedTextField(
                value = formState.methaneShare,
                onValueChange = {
                    formState = formState.copy(methaneShare = it, methaneError = null)
                    savedReactor = null
                },
                label = { Text("Концентрація метану CH₄ (%)") },
                placeholder = { Text("64.0") },
                isError = formState.methaneError != null,
                supportingText = {
                    Text(formState.methaneError ?: "Типовий вміст метану в біогазі: 55–70 %")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // 5. Email оператора
            OutlinedTextField(
                value = formState.operatorEmail,
                onValueChange = {
                    formState = formState.copy(operatorEmail = it, emailError = null)
                    savedReactor = null
                },
                label = { Text("Email оператора") },
                placeholder = { Text("engineer@kpi.ua") },
                isError = formState.emailError != null,
                supportingText = {
                    Text(formState.emailError ?: "Контактна адреса для сповіщень про перегрів")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Кнопки дій
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        formState = BiogasFormState()
                        savedReactor = null
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Очистити")
                }

                Button(
                    onClick = {
                        val validated = validateAll(formState)
                        formState = validated
                        val hasErrors = listOf(
                            validated.nameError,
                            validated.tempError,
                            validated.volumeError,
                            validated.methaneError,
                            validated.emailError
                        ).any { it != null }

                        if (!hasErrors) {
                            scope.launch {
                                isSubmitting = true
                                delay(600) // Імітація обробки даних
                                val reactor = BiogasReactor(
                                    id = "R-${(104..999).random()}",
                                    name = validated.reactorName.trim(),
                                    temperature = validated.temperature.replace(',', '.').toDouble(),
                                    substrateVolume = validated.substrateVolume.replace(',', '.').toDouble(),
                                    methaneShare = validated.methaneShare.replace(',', '.').toDouble(),
                                    operatorEmail = validated.operatorEmail.trim()
                                )
                                savedReactor = reactor
                                onReactorValidated(reactor)
                                isSubmitting = false
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier.weight(1.5f)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Перевірка...")
                    } else {
                        Text("Розрахувати та зберегти")
                    }
                }
            }

            // Картка результату після успішної валідації
            savedReactor?.let { reactor ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Дані валідовано (${reactor.id})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text("Режим: ${reactor.fermentationMode}")
                        Text("Прогноз виходу біогазу: ${"%.2f".format(reactor.dailyBiogasYield)} м³/добу")
                        Text("Чистий метан (CH₄): ${"%.2f".format(reactor.pureMethaneYield)} м³/добу")
                        Text(
                            text = "Звіт прив'язано до: ${reactor.operatorEmail}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}