package com.androiddevelopment.app.presentation.ui.screens.login

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.androiddevelopment.app.presentation.ui.screens.ScreenContent

@Composable
internal fun EntryScreen(loading: Boolean, onVisitor: () -> Unit, onAccount: () -> Unit) {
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
    onSubmit: ((email: String, password: String) -> Unit)? = null,
    loading: Boolean = false,
    error: String? = null,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    ScreenContent(if (register) "Criar conta" else "Entrar com conta", onBack, highlightTitle = true) {
        if (onSubmit == null) Text("A autenticação de conta ainda não está disponível. Use a entrada de visitante.")
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("E-mail") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Senha") }, visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = { onSubmit?.invoke(email.trim(), password) },
            modifier = Modifier.fillMaxWidth(),
            enabled = onSubmit != null && !loading && email.isNotBlank() && password.isNotBlank(),
        ) { Text(if (register) "Cadastrar conta" else "Entrar") }
        if (onRegister != null) TextButton(onClick = onRegister) { Text("Criar conta") }
    }
}
