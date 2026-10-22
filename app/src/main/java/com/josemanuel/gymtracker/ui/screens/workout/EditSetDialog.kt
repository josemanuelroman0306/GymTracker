package com.josemanuel.gymtracker.ui.screens.workout

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EditSetDialog(
    initialWeight: Double,
    initialRepetitions: Int,
    onDismiss: () -> Unit,
    onSave: (weight: Double, repetitions: Int) -> Unit
) {

    var weight by remember {
        mutableStateOf(initialWeight.toString())
    }

    var repetitions by remember {
        mutableStateOf(initialRepetitions.toString())
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text("Editar serie")
        },

        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                OutlinedTextField(
                    value = weight,
                    onValueChange = {
                        weight = it
                    },
                    label = {
                        Text("Peso (kg)")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                OutlinedTextField(
                    value = repetitions,
                    onValueChange = {
                        repetitions = it
                    },
                    label = {
                        Text("Repeticiones")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },

        confirmButton = {
            Button(
                onClick = {
                    val weightValue = weight.toDoubleOrNull()
                    val repetitionsValue = repetitions.toIntOrNull()

                    if (
                        weightValue != null &&
                        weightValue >= 0 &&
                        repetitionsValue != null &&
                        repetitionsValue > 0
                    ) {
                        onSave(
                            weightValue,
                            repetitionsValue
                        )
                    }
                }
            ) {
                Text("Guardar")
            }
        },

        dismissButton = {
            Button(
                onClick = onDismiss
            ) {
                Text("Cancelar")
            }
        }
    )
}

