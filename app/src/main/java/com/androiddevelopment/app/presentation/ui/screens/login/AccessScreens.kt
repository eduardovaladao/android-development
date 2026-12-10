package com.androiddevelopment.app.presentation.ui.screens.login

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.androiddevelopment.app.presentation.ui.screens.ScreenContent

@Composable
internal fun EntryScreen(
    loading: Boolean,
    onVisitor: () -> Unit,
    onAccount: () -> Unit
) {
    ScreenContent(
        title = "Comparação de produtos",
        highlightTitle = true,
        supportingText = "Compare produtos a partir dos critérios que importam para você.",
    ) {
        if (loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text("Aguarde…")
        } else {
            Button(onClick = onVisitor, modifier = Modifier.fillMaxWidth()) { Text("Entrar como visitante") }
            OutlinedButton(onClick = onAccount, modifier = Modifier.fillMaxWidth()) { Text("Entrar com conta") }
        }
    }
}

@Composable
internal fun AccountScreen(
    register: Boolean,
    onBack: () -> Unit,
    onRegister: (() -> Unit)?,
    onSubmit: (email: String, password: String) -> Unit,
    loading: Boolean = false,
    error: String? = null,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    ScreenContent(if (register) "Criar conta" else "Entrar com conta", onBack, highlightTitle = true) {
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("E-mail") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            enabled = !loading,
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Senha") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            enabled = !loading,
        )
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = { onSubmit(email.trim(), password) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading && email.isNotBlank() && password.isNotBlank(),
        ) { Text(if (register) "Cadastrar conta" else "Entrar") }

        if (onRegister != null) {
            TextButton(onClick = onRegister, enabled = !loading) { Text("Criar conta") }
        }
    }
}