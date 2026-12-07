package br.ufpr.oscarapp.api

import br.ufpr.oscarapp.model.LoginRequest
import br.ufpr.oscarapp.model.LoginResponse
import br.ufpr.oscarapp.model.VotoRequest
import br.ufpr.oscarapp.model.VotoResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// Endpoints do Sistema Central
interface OscarApi {

    // POST - autentica e recebe o token
    @POST("api/login")
    suspend fun fazerLogin(@Body dados: LoginRequest): Response<LoginResponse>

    // POST - envia os votos
    @POST("api/votos")
    suspend fun enviarVoto(@Body dados: VotoRequest): Response<VotoResponse>
}
