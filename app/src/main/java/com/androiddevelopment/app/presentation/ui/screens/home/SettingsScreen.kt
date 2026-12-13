package com.androiddevelopment.app.presentation.ui.screens.home

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.androiddevelopment.app.presentation.ui.screens.ScreenContent
import com.androiddevelopment.app.presentation.ui.bonustheme.BonusDarkPurple
internal enum class Appearance(val label: String) { System("Do sistema"), Light("Claro"), Dark("Escuro") }

@Composable
internal fun SettingsScreen(nickname: String?, appearance: Appearance, onAppearance: (Appearance) -> Unit, onLogout: () -> Unit, onBack: () -> Unit) {
    ScreenContent("Configurações", onBack, highlightTitle = true) {
        Text("Perfil", style = MaterialTheme.typography.titleMedium)
        Text(nickname?.let { "Visitante · $it" } ?: "Apelido indisponível")
        Text("Aparência", style = MaterialTheme.typography.titleMedium)
        Appearance.entries.forEach { option ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(
                    selected = option == appearance, role = Role.RadioButton, onClick = { onAppearance(option) },
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = option == appearance, onClick = null)
                Text(option.label)
            }
        }
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = BonusDarkPurple),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sair da conta")
        }
    }
}
