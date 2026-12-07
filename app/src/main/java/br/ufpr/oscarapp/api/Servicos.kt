package br.ufpr.oscarapp.api

import com.google.gson.Gson
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object Servicos {

    // Sistema Central (10.0.2.2 = PC visto pelo emulador; no celular use o IP do PC)
    private const val URL_SERVIDOR = "http://10.0.2.2:3000/"

    // Servidor da Academia
    private const val URL_CATALOGO = "http://200.236.3.97/"

    // Configura o retrofit do Sistema Central
    val oscar: OscarApi = Retrofit.Builder()
        .baseUrl(URL_SERVIDOR)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(OscarApi::class.java)

    // Configura o retrofit da Academia
    val catalogo: CatalogoApi = Retrofit.Builder()
        .baseUrl(URL_CATALOGO)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(CatalogoApi::class.java)

    // Lê a mensagem {"erro": "..."} enviada pelo servidor
    fun lerErro(corpo: ResponseBody?, padrao: String): String {
        return try {
            val resposta = Gson().fromJson(corpo?.string(), ErroResponse::class.java)
            resposta?.erro ?: padrao
        } catch (e: Exception) {
            padrao
        }
    }

    private data class ErroResponse(val erro: String?)
}
