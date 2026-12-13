package com.androiddevelopment.app.domain.model

sealed class AuthError(message: String, cause: Throwable? = null) : Exception(message, cause) {
    object InvalidEmail : AuthError("E-mail inválido")
    object WrongPassword : AuthError("E-mail ou senha incorretos")
    object UserNotFound : AuthError("Usuário não encontrado")
    object EmailAlreadyInUse : AuthError("Este e-mail já está cadastrado")
    object WeakPassword : AuthError("Senha muito fraca (mínimo 6 caracteres)")
    object NetworkError : AuthError("Sem conexão com a internet")
    object TooManyRequests : AuthError("Muitas tentativas. Aguarde um pouco")
    class Unknown(detail: String? = null) :
        AuthError("Erro inesperado${detail?.let { ": $it" } ?: ""}")
}