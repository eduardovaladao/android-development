package com.androiddevelopment.app.ui.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.androiddevelopment.app.domain.model.VisitorUser
import com.androiddevelopment.app.presentation.viewmodel.LoginViewModel
import com.androiddevelopment.app.presentation.viewmodel.VisitorUserUiState

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel,
    onContinue: () -> Unit,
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
        onContinue = {
            if (hasSubmittedNickname) {
                onContinue()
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
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Entrar como visitante", style = MaterialTheme.typography.titleLarge)

        TextField(
            modifier = Modifier.width(200.dp),
            value = nickname,
            onValueChange = onNicknameChange,
            label = { Text("Apelido") },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(30.dp)
        ) {
            Button(
                onClick = onFetch,
                enabled = uiState != VisitorUserUiState.Loading,
            ) {
                Text("Buscar")
            }

            Button(
                onClick = onSignIn,
                enabled = uiState != VisitorUserUiState.Loading,
            ) {
                Text("Cadastrar")
            }

        }

        when (uiState) {
            is VisitorUserUiState.Success -> {
                val visitor = uiState.visitorUser
                if (visitor == null) {
                    Text("Visitante não encontrado.")
                } else {
                    Text("Confira o apelido: ${visitor.nickname}")
                    Button(onClick = onContinue) {
                        Text("Continuar")
                    }
                }
            }

            is VisitorUserUiState.Error -> {
                Text(
                    text = uiState.message,
                    color = MaterialTheme.colorScheme.error
                )
            }

            is VisitorUserUiState.Idle -> {
                Text("Digite o apelido para buscar ou cadastrar")
            }

            is VisitorUserUiState.Loading -> {
                Text("Carregando...")
            }
        }
    }
}