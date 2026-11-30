package com.androiddevelopment.app.ui.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
    viewModel: LoginViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var nickname by rememberSaveable() { mutableStateOf("") }
    var boxContent by rememberSaveable() { mutableStateOf("") }

    LoginContent(
        modifier = modifier,
        uiState = uiState,
        nickname = nickname,
        onNicknameChange = { nickname = it },
        onFetch = {
            try {
                // teste, mudar
                viewModel.loadVisitor(nickname)
                boxContent = uiState.toString()
            } catch (e: Exception) {
                boxContent = e.localizedMessage ?: "Erro! Tente novamente."
            }
        },
        onSignIn = {
            try {
                viewModel.signInVisitor(VisitorUser(id = 0, nickname = nickname))
                boxContent = uiState.toString()
            } catch (e: Exception) {
                boxContent = e.localizedMessage ?: "Erro! Tente novamente."
            }
        },
        boxContent = boxContent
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
    boxContent: String
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Login Teste", style = MaterialTheme.typography.titleLarge)

        TextField(
            modifier = Modifier.width(200.dp),
            value = nickname,
            onValueChange = onNicknameChange,
            label = { Text("goku vs. batman") },
        )

        Spacer(modifier = Modifier.height(50.dp))

        Box(
            modifier = Modifier.width(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(boxContent)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(30.dp)
        ) {
            Button(
                onClick = onFetch,
            ) {
                Text("Buscar")
            }

            Button(
                onClick = onSignIn,
            ) {
                Text("Cadastrar")
            }

            Spacer(modifier = Modifier.height(50.dp))

            when (uiState) {
                is VisitorUserUiState.Success -> {
                    val visitor = uiState.visitorUser
                    Text("Usuário encontrado! ID = ${visitor?.id}, NICKNAME = ${visitor?.nickname}")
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
}