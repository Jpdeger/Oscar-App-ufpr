package br.ufpr.oscarapp.api

import br.ufpr.oscarapp.model.Diretor
import br.ufpr.oscarapp.model.Filme
import retrofit2.http.GET

// Endpoints do servidor da Academia
interface CatalogoApi {

    // GET - lista de filmes
    @GET("filme.json")
    suspend fun buscarFilmes(): List<Filme>

    // GET - lista de diretores
    @GET("diretor.json")
    suspend fun buscarDiretores(): List<Diretor>
}
