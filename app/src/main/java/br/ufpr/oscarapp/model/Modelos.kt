package br.ufpr.oscarapp.model

import java.io.Serializable

data class Filme(
    val id: String = "",
    val nome: String = "",
    val genero: String? = "",
    val foto: String? = ""
) : Serializable

data class Diretor(
    val id: String = "",
    val nome: String = ""
) : Serializable

data class Usuario(
    val login: String = "",
    val nome: String = ""
)

data class Voto(
    val filme: Filme? = null,
    val diretor: Diretor? = null
)

// Corpo do request de login
data class LoginRequest(
    val login: String,
    val senha: String
)

// Resposta do login
data class LoginResponse(
    val usuario: Usuario,
    val token: Int,
    val voto: Voto?
)

// Corpo do request de voto
data class VotoRequest(
    val login: String,
    val token: Int,
    val filmeId: String,
    val diretorId: String
)

// Resposta do voto
data class VotoResponse(
    val mensagem: String? = null,
    val erro: String? = null
)
