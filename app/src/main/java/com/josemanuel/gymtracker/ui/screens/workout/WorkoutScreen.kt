
package com.josemanuel.gymtracker.ui.screens.workout

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.josemanuel.gymtracker.domain.model.WorkoutExercise
import com.josemanuel.gymtracker.domain.model.WorkoutSet
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    onBack: () -> Unit,
    onDiscardWorkout: () -> Unit,
    onFinishWorkout: (Long) -> Unit,
    workoutStartTime: Long,
    workoutStartTimestamp: Long,
    onAddExercise: () -> Unit,
    selectedExercise: String?,
    selectedExerciseId: Int?,
    onExerciseConsumed: () -> Unit,
    exercises: List<WorkoutExercise>,
    onExercisesChange: (List<WorkoutExercise>) -> Unit
) {
    var currentTime by remember {
        mutableStateOf(System.currentTimeMillis())
    }

    LaunchedEffect(workoutStartTimestamp) {
        while (true) {
            currentTime = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val elapsedSeconds = (
            (currentTime - workoutStartTimestamp) / 1000L
            ).coerceAtLeast(0L)

    val hours = elapsedSeconds / 3600
    val minutes = (elapsedSeconds % 3600) / 60
    val seconds = elapsedSeconds % 60

    val formattedTime = String.format(
        java.util.Locale.getDefault(),
        "%02d:%02d:%02d",
        hours,
        minutes,
        seconds
    )

    LaunchedEffect(selectedExercise, selectedExerciseId) {
        if (selectedExercise != null && selectedExerciseId != null) {
            val newExercise = WorkoutExercise(
                id = (exercises.maxOfOrNull { it.id } ?: 0) + 1,
                name = selectedExercise,
                sets = emptyList(),
                exerciseId = selectedExerciseId
            )

            onExercisesChange(exercises + newExercise)
            onExerciseConsumed()
        }
    }

    var selectedExerciseIndex by remember {
        mutableStateOf<Int?>(null)
    }

    var showAddSetDialog by remember { mutableStateOf(false) }
    var selectedSetIndex by remember { mutableStateOf<Int?>(null) }
    var showEditSetDialog by remember { mutableStateOf(false) }
    var showDeleteSetDialog by remember { mutableStateOf(false) }
    var showFinishWorkoutDialog by remember { mutableStateOf(false) }
    var showDiscardWorkoutDialog by remember { mutableStateOf(false) }

    BackHandler(
        enabled = !showFinishWorkoutDialog &&
                !showDiscardWorkoutDialog &&
                !showAddSetDialog &&
                !showEditSetDialog &&
                !showDeleteSetDialog
    ) {
        showDiscardWorkoutDialog = true
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Entrenamiento",
                    fontWeight = FontWeight.SemiBold
                )
            },
            navigationIcon = {
                IconButton(
                    onClick = {
                        showDiscardWorkoutDialog = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Volver"
                    )
                }
            }
        )

        // Resumen del entrenamiento en curso
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(12.dp)
                            .size(28.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "ENTRENAMIENTO EN CURSO",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "${exercises.size} ejercicios",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Añadir ejercicio
        OutlinedButton(
            onClick = onAddExercise,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null
            )

            Spacer(modifier = Modifier.size(8.dp))

            Text(
                text = "Añadir ejercicio",
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (exercises.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(52.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Tu entrenamiento empieza aquí",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Añade un ejercicio para empezar a registrar tus series, pesos y repeticiones.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(
                    items = exercises,
                    key = { it.id }
                ) { exercise ->
                    val exerciseIndex = exercises.indexOf(exercise)

                    ExerciseWorkoutCard(
                        exercise = exercise,
                        onAddSet = {
                            selectedExerciseIndex = exerciseIndex
                            showAddSetDialog = true
                        },
                        onEditSet = { setIndex ->
                            selectedExerciseIndex = exerciseIndex
                            selectedSetIndex = setIndex
                            showEditSetDialog = true
                        },
                        onDeleteSet = { setIndex ->
                            selectedExerciseIndex = exerciseIndex
                            selectedSetIndex = setIndex
                            showDeleteSetDialog = true
                        }
                    )
                }
            }
        }

        // Zona inferior de finalización
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp
        ) {
            Button(
                onClick = {
                    showFinishWorkoutDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = "Finalizar entrenamiento",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    // Añadir serie
    if (showAddSetDialog) {
        AddSetDialog(
            onDismiss = {
                showAddSetDialog = false
                selectedExerciseIndex = null
            },
            onAdd = { weight, repetitions ->
                val index = selectedExerciseIndex

                if (index != null && index in exercises.indices) {
                    val exercise = exercises[index]

                    val newSet = WorkoutSet(
                        setNumber = exercise.sets.size + 1,
                        weight = weight,
                        repetitions = repetitions
                    )

                    val updatedExercise = exercise.copy(
                        sets = exercise.sets + newSet
                    )

                    onExercisesChange(
                        exercises.toMutableList().apply {
                            this[index] = updatedExercise
                        }
                    )
                }

                showAddSetDialog = false
                selectedExerciseIndex = null
            }
        )
    }

    // Editar serie
    if (showEditSetDialog) {
        val exerciseIndex = selectedExerciseIndex
        val setIndex = selectedSetIndex

        if (
            exerciseIndex != null &&
            exerciseIndex in exercises.indices &&
            setIndex != null &&
            setIndex in exercises[exerciseIndex].sets.indices
        ) {
            val selectedSet = exercises[exerciseIndex].sets[setIndex]

            EditSetDialog(
                initialWeight = selectedSet.weight,
                initialRepetitions = selectedSet.repetitions,
                onDismiss = {
                    showEditSetDialog = false
                    selectedExerciseIndex = null
                    selectedSetIndex = null
                },
                onSave = { weight, repetitions ->
                    val exercise = exercises[exerciseIndex]

                    val updatedSet = selectedSet.copy(
                        weight = weight,
                        repetitions = repetitions
                    )

                    val updatedSets = exercise.sets.toMutableList()
                    updatedSets[setIndex] = updatedSet

                    val updatedExercise = exercise.copy(
                        sets = updatedSets
                    )

                    onExercisesChange(
                        exercises.toMutableList().apply {
                            this[exerciseIndex] = updatedExercise
                        }
                    )

                    showEditSetDialog = false
                    selectedExerciseIndex = null
                    selectedSetIndex = null
                }
            )
        }
    }

    // Eliminar serie
    if (showDeleteSetDialog) {
        val exerciseIndex = selectedExerciseIndex
        val setIndex = selectedSetIndex

        if (
            exerciseIndex != null &&
            exerciseIndex in exercises.indices &&
            setIndex != null &&
            setIndex in exercises[exerciseIndex].sets.indices
        ) {
            val selectedSet = exercises[exerciseIndex].sets[setIndex]

            DeleteSetDialog(
                setNumber = selectedSet.setNumber,
                onDismiss = {
                    showDeleteSetDialog = false
                    selectedExerciseIndex = null
                    selectedSetIndex = null
                },
                onConfirm = {
                    val exercise = exercises[exerciseIndex]

                    val updatedSets = exercise.sets
                        .filterIndexed { index, _ -> index != setIndex }
                        .mapIndexed { index, set ->
                            set.copy(setNumber = index + 1)
                        }

                    val updatedExercise = exercise.copy(
                        sets = updatedSets
                    )

                    onExercisesChange(
                        exercises.toMutableList().apply {
                            this[exerciseIndex] = updatedExercise
                        }
                    )

                    showDeleteSetDialog = false
                    selectedExerciseIndex = null
                    selectedSetIndex = null
                }
            )
        }
    }

    // Confirmar descarte
    if (showDiscardWorkoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showDiscardWorkoutDialog = false
            },
            title = {
                Text("¿Descartar entrenamiento?")
            },
            text = {
                Text(
                    "Si sales ahora, se perderán los ejercicios " +
                            "y las series registrados en esta sesión."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardWorkoutDialog = false
                        onDiscardWorkout()
                    }
                ) {
                    Text("Descartar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDiscardWorkoutDialog = false
                    }
                ) {
                    Text("Seguir entrenando")
                }
            }
        )
    }

    // Confirmar finalización
    if (showFinishWorkoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showFinishWorkoutDialog = false
            },
            title = {
                Text("¿Finalizar entrenamiento?")
            },
            text = {
                Text(
                    "¿Estás seguro de que quieres finalizar " +
                            "el entrenamiento actual? No podrás " +
                            "seguir modificando esta sesión desde " +
                            "esta pantalla."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFinishWorkoutDialog = false
                        onFinishWorkout(elapsedSeconds)
                    }
                ) {
                    Text("Finalizar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showFinishWorkoutDialog = false
                    }
                ) {
                    Text("Seguir entrenando")
                }
            }
        )
    }
}

@Composable
private fun ExerciseWorkoutCard(
    exercise: WorkoutExercise,
    onAddSet: () -> Unit,
    onEditSet: (Int) -> Unit,
    onDeleteSet: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(22.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${exercise.sets.size} series",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Encabezado de las series
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SERIE",
                    modifier = Modifier.weight(0.8f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "PESO",
                    modifier = Modifier.weight(1.2f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "REPS",
                    modifier = Modifier.weight(0.8f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.size(32.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (exercise.sets.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "Todavía no hay series. Añade la primera.",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                exercise.sets.forEachIndexed { setIndex, set ->
                    var menuExpanded by remember {
                        mutableStateOf(false)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable {
                                menuExpanded = true
                            }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = set.setNumber.toString(),
                            modifier = Modifier.weight(0.8f),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "${set.weight} kg",
                            modifier = Modifier.weight(1.2f),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = set.repetitions.toString(),
                            modifier = Modifier.weight(0.8f),
                            style = MaterialTheme.typography.titleSmall
                        )

                        androidx.compose.foundation.layout.Box {
                            IconButton(
                                onClick = {
                                    menuExpanded = true
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Opciones de la serie",
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = {
                                    menuExpanded = false
                                }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text("Editar serie")
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onEditSet(setIndex)
                                    }
                                )

                                DropdownMenuItem(
                                    text = {
                                        Text("Eliminar serie")
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onDeleteSet(setIndex)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = onAddSet,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.size(6.dp))

                Text("Añadir serie")
            }
        }
    }
}
