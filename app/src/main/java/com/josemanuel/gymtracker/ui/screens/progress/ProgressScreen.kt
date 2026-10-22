
package com.josemanuel.gymtracker.ui.screens.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.josemanuel.gymtracker.domain.model.Workout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressScreen(
    workouts: List<Workout>
) {
    var selectedExerciseName by remember {
        mutableStateOf<String?>(null)
    }

    var exerciseMenuExpanded by remember {
        mutableStateOf(false)
    }

    var selectedPeriod by remember {
        mutableStateOf("30 días")
    }

    val currentTime = System.currentTimeMillis()

    val periodStart = when (selectedPeriod) {
        "7 días" -> currentTime - 7L * 24 * 60 * 60 * 1000
        "30 días" -> currentTime - 30L * 24 * 60 * 60 * 1000
        else -> null
    }

    val periodWorkouts = if (periodStart == null) {
        workouts
    } else {
        workouts.filter { it.completedAt >= periodStart }
    }

    // Estadísticas globales: no cambian al seleccionar un período.
    val totalWorkouts = workouts.size

    val totalExercises = workouts.sumOf { workout ->
        workout.exercises.size
    }

    val totalSets = workouts.sumOf { workout ->
        workout.exercises.sumOf { exercise ->
            exercise.sets.size
        }
    }

    val totalVolume = workouts.sumOf { workout ->
        workout.exercises.sumOf { exercise ->
            exercise.sets.sumOf { set ->
                set.weight * set.repetitions
            }
        }
    }

    // Mejores marcas históricas por ejercicio.
    val exerciseProgress = workouts
        .flatMap { it.exercises }
        .groupBy { it.name }
        .map { (name, exercises) ->
            val bestSet = exercises
                .flatMap { it.sets }
                .filter {
                    it.repetitions > 0 && it.weight > 0.0
                }
                .maxByOrNull {
                    it.weight * (1.0 + it.repetitions / 30.0)
                }

            ExerciseProgress(
                name = name,
                bestWeight = bestSet?.weight,
                bestRepetitions = bestSet?.repetitions
            )
        }
        .sortedBy { it.name.lowercase(Locale.getDefault()) }

    val exerciseNames = workouts
        .flatMap { it.exercises }
        .map { it.name }
        .distinct()
        .sorted()

    val currentExerciseName = selectedExerciseName
        ?.takeIf { it in exerciseNames }
        ?: exerciseNames.firstOrNull()

    // Mejor peso registrado en cada sesión para el ejercicio seleccionado.
    val selectedExerciseProgress = periodWorkouts
        .mapNotNull { workout ->
            val sets = workout.exercises
                .filter { it.name == currentExerciseName }
                .flatMap { it.sets }

            val bestSet = sets.maxByOrNull { it.weight }

            bestSet?.let {
                WorkoutProgressEntry(
                    completedAt = workout.completedAt,
                    bestWeight = it.weight,
                    repetitions = it.repetitions
                )
            }
        }
        .sortedBy { it.completedAt }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Cabecera
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Insights,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Progreso",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Sigue tu evolución en el gimnasio",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Resumen general
        SectionHeading(
            title = "Resumen general",
            subtitle = "Tu actividad acumulada"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProgressStatisticCard(
                title = "Entrenamientos",
                value = totalWorkouts.toString(),
                icon = Icons.Default.History,
                modifier = Modifier.weight(1f)
            )

            ProgressStatisticCard(
                title = "Ejercicios",
                value = totalExercises.toString(),
                icon = Icons.Default.FitnessCenter,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProgressStatisticCard(
                title = "Series",
                value = totalSets.toString(),
                icon = Icons.Default.TrendingUp,
                modifier = Modifier.weight(1f)
            )

            ProgressStatisticCard(
                title = "Volumen total",
                value = String.format(
                    Locale.getDefault(),
                    "%.1f kg",
                    totalVolume
                ),
                icon = Icons.Default.ShowChart,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Mejores marcas
        SectionHeading(
            title = "Mejores marcas",
            subtitle = "Tus referencias históricas por ejercicio"
        )

        Spacer(modifier = Modifier.height(12.dp))

        when {
            workouts.isEmpty() -> {
                ProgressEmptyCard(
                    message = "Todavía no hay entrenamientos registrados. " +
                            "Completa una sesión para empezar a consultar tu progreso."
                )
            }

            exerciseProgress.none { it.bestWeight != null } -> {
                ProgressEmptyCard(
                    message = "Todavía no hay series con peso y repeticiones " +
                            "válidos para mostrar marcas."
                )
            }

            else -> {
                exerciseProgress.forEach { progress ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = progress.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )

                                if (progress.bestWeight != null) {
                                    val repetitions =
                                        progress.bestRepetitions ?: 0

                                    val estimatedOneRepMax =
                                        progress.bestWeight *
                                                (1.0 + repetitions / 30.0)

                                    Text(
                                        text = "Serie de referencia: " +
                                                "${progress.bestWeight} kg × " +
                                                "$repetitions rep.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Text(
                                        text = "1RM estimado: ${
                                            String.format(
                                                Locale.getDefault(),
                                                "%.1f",
                                                estimatedOneRepMax
                                            )
                                        } kg",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Text(
                                        text = "Sin series válidas registradas",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Evolución por ejercicio
        SectionHeading(
            title = "Evolución",
            subtitle = "Consulta cómo cambia tu peso de referencia"
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (currentExerciseName == null) {
            ProgressEmptyCard(
                message = "Completa un entrenamiento con series registradas " +
                        "para consultar la evolución de tus ejercicios."
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ejercicio",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Box {
                        OutlinedButton(
                            onClick = {
                                exerciseMenuExpanded = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.FitnessCenter,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )

                            Text(
                                text = currentExerciseName,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = exerciseMenuExpanded,
                            onDismissRequest = {
                                exerciseMenuExpanded = false
                            }
                        ) {
                            exerciseNames.forEach { exerciseName ->
                                DropdownMenuItem(
                                    text = {
                                        Text(text = exerciseName)
                                    },
                                    onClick = {
                                        selectedExerciseName = exerciseName
                                        exerciseMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Text(
                        text = "Período",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("7 días", "30 días", "Todo").forEach { period ->
                            FilterChip(
                                selected = selectedPeriod == period,
                                onClick = {
                                    selectedPeriod = period
                                },
                                label = {
                                    Text(text = period)
                                }
                            )
                        }
                    }

                    val chartWeights = selectedExerciseProgress.map {
                        it.bestWeight.toFloat()
                    }

                    val chartDates = selectedExerciseProgress.map {
                        SimpleDateFormat(
                            "dd/MM",
                            Locale.getDefault()
                        ).format(Date(it.completedAt))
                    }

                    ExerciseProgressChart(
                        weights = chartWeights,
                        dates = chartDates
                    )

                    if (selectedExerciseProgress.isEmpty()) {
                        Text(
                            text = "No hay datos de este ejercicio en el " +
                                    "período seleccionado.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "${selectedExerciseProgress.size} " +
                                    if (selectedExerciseProgress.size == 1) {
                                        "sesión registrada"
                                    } else {
                                        "sesiones registradas"
                                    },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedExerciseProgress.isNotEmpty()) {
                Text(
                    text = "Registro de sesiones",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                selectedExerciseProgress
                    .asReversed()
                    .forEach { entry ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.surfaceContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            MaterialTheme.colorScheme.primaryContainer
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = SimpleDateFormat(
                                            "dd/MM/yyyy",
                                            Locale.getDefault()
                                        ).format(Date(entry.completedAt)),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Text(
                                        text = "${String.format(
                                            Locale.getDefault(),
                                            "%.1f",
                                            entry.bestWeight
                                        )} kg × ${entry.repetitions} repeticiones",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

private data class ExerciseProgress(
    val name: String,
    val bestWeight: Double?,
    val bestRepetitions: Int?
)

private data class WorkoutProgressEntry(
    val completedAt: Long,
    val bestWeight: Double,
    val repetitions: Int
)

@Composable
private fun SectionHeading(
    title: String,
    subtitle: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProgressStatisticCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(23.dp)
            )

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProgressEmptyCard(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ShowChart,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
