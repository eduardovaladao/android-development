package com.androiddevelopment.app.ui.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.androiddevelopment.app.domain.model.VisitorUser
import com.androiddevelopment.app.presentation.ui.screens.ScreenContent
import com.androiddevelopment.app.presentation.viewmodel.LoginViewModel
import com.androiddevelopment.app.presentation.viewmodel.VisitorUserUiState

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel,
    onContinue: (String) -> Unit,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var nickname by rememberSaveable { mutableStateOf("") }
    var hasSubmittedNickname by rememberSaveable { mutableStateOf(false) }
    val visibleUiState = if (hasSubmittedNickname || uiState == VisitorUserUiState.Loading) {
        uiState
    } else {
        VisitorUserUiState.Idle
    }

    LoginContent(
        modifier = modifier,
        uiState = visibleUiState,
        nickname = nickname,
        onNicknameChange = {
            nickname = it
            hasSubmittedNickname = false
        },
        onFetch = {
            hasSubmittedNickname = true
            viewModel.loadVisitor(nickname)
        },
        onSignIn = {
            hasSubmittedNickname = true
            viewModel.signInVisitor(VisitorUser(id = 0, nickname = nickname))
        },
        onBack = onBack,
        onContinue = {
            val visitor = (uiState as? VisitorUserUiState.Success)?.visitorUser
            if (hasSubmittedNickname && visitor != null) {
                onContinue(visitor.nickname)
            }
        },
    )
}

@Composable
fun LoginContent(
    modifier: Modifier,
    uiState: VisitorUserUiState,
    nickname: String,
    onNicknameChange: (String) -> Unit,
    onFetch: () -> Unit,
    onSignIn: () -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
) {
    ScreenContent(
        title = "Entrar como visitante",
        onBack = onBack,
        highlightTitle = true,
        supportingText = "Busque um apelido existente ou cadastre um novo.",
        modifier = modifier,
    ) {
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            value = nickname,
            onValueChange = onNicknameChange,
            label = { Text("Apelido") },
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onFetch,
                enabled = uiState != VisitorUserUiState.Loading,
                modifier = Modifier.weight(1f),
            ) { Text("Buscar") }
            OutlinedButton(
                onClick = onSignIn,
                enabled = uiState != VisitorUserUiState.Loading,
                modifier = Modifier.weight(1f),
            ) { Text("Cadastrar") }
        }

        when (uiState) {
            is VisitorUserUiState.Success -> {
                val visitor = uiState.visitorUser
                if (visitor == null) {
                    Text("Visitante não encontrado.")
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        ),
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Confira o apelido: ${visitor.nickname}", style = MaterialTheme.typography.titleMedium)
                            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
                                Text("Continuar")
                            }
                        }
                    }
                }
            }

            is VisitorUserUiState.Error -> {
                Text(
                    text = uiState.message,
                    color = MaterialTheme.colorScheme.error
                )
            }

            is VisitorUserUiState.Idle -> Unit

            is VisitorUserUiState.Loading -> {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text("Carregando…")
            }
        }
    }
}