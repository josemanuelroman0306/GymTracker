package com.josemanuel.gymtracker.ui.screens.workout

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun DeleteSetDialog(
    setNumber: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text("Eliminar serie")
        },

        text = {
            Text(
                "¿Seguro que quieres eliminar la serie $setNumber? " +
                        "Esta acción no se puede deshacer."
            )
        },

        confirmButton = {
            Button(
                onClick = onConfirm
            ) {
                Text("Eliminar")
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
