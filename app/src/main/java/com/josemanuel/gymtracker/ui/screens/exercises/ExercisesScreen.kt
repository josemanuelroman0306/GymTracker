
package com.josemanuel.gymtracker.ui.screens.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.josemanuel.gymtracker.domain.model.Exercise
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.weight

@Composable
fun ExercisesScreen(
    exercises: List<Exercise>,
    onCreateExercise: () -> Unit,
    onExerciseClick: (Int) -> Unit,
    onDeleteExercise: (Int) -> Unit
) {
    val groupedExercises = exercises.groupBy { it.muscleGroup }
    var exerciseToDelete by remember {
        mutableStateOf<Exercise?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Ejercicios",
                style = MaterialTheme.typography.headlineMedium
            )

            Button(onClick = onCreateExercise) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                Text("Crear")
            }
        }

        Text(
            text = "Consulta y organiza tus ejercicios por grupo muscular.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        )

        if (exercises.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null
                    )

                    Text(
                        text = "Todavía no hay ejercicios",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 12.dp)
                    )

                    Text(
                        text = "Crea un ejercicio para añadirlo a tus rutinas y entrenamientos.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                groupedExercises.forEach { (muscleGroup, groupExercises) ->
                    item(key = "group_$muscleGroup") {
                        Text(
                            text = muscleGroup,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(
                                top = 8.dp,
                                bottom = 4.dp
                            )
                        )
                    }

                    items(
                        items = groupExercises,
                        key = { exercise -> exercise.id }
                    ) { exercise ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = exercise.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            onExerciseClick(exercise.id)
                                        }
                                        .padding(16.dp)
                                )

                                IconButton(
                                    onClick = {
                                        exerciseToDelete = exercise
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Eliminar ejercicio",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    exerciseToDelete?.let { exercise ->
        AlertDialog(
            onDismissRequest = {
                exerciseToDelete = null
            },
            title = {
                Text("Eliminar ejercicio")
            },
            text = {
                Text(
                    "¿Seguro que quieres eliminar " +
                            "\"${exercise.name}\" del catálogo?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteExercise(exercise.id)
                        exerciseToDelete = null
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        exerciseToDelete = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

