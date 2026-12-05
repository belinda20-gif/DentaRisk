package com.example.dentarisk.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dentarisk.data.model.UserRole
import com.example.dentarisk.data.model.UserSession

@Composable
fun SettingsDialog(
    userSession: UserSession,
    isDemoMode: Boolean,
    onToggleDemoMode: (Boolean) -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onLogout: () -> Unit,
    onResetDemoData: () -> Unit,
    onClearAllData: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Settings & Account",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // User Account Info
                Column {
                    Text("Account Profile", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("User: ${userSession.name} (${userSession.email})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Text("Active Role: ${userSession.role.displayName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                // Role Switching Button
                OutlinedButton(
                    onClick = {
                        val targetRole = if (userSession.role == UserRole.INDIVIDUAL) UserRole.CLINICIAN_ADMIN else UserRole.INDIVIDUAL
                        onSwitchRole(targetRole)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (userSession.role == UserRole.INDIVIDUAL) "Switch to Clinician Admin Mode" else "Switch to Individual Patient Mode")
                }

                Column {
                    Text("Application Information", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("DentaRisk v1.0.0 (Research Prototype)", style = MaterialTheme.typography.bodySmall)
                    Text("Tagline: Smarter Insights. Healthier Smiles.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Demonstration Mode", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text("Show simulated model predictions", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = isDemoMode, onCheckedChange = onToggleDemoMode)
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Database Management", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    OutlinedButton(
                        onClick = onResetDemoData,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reset Demonstration Dataset (P001-P005)")
                    }

                    Button(
                        onClick = onLogout,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Sign Out of Account")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
