package br.ufpr.oscarapp.model

// Dados do usuário logado, guardados em memória
object Sessao {
    var login: String? = null
    var nome: String? = null
    var token: Int? = null
    var filmeVotado: Filme? = null
    var diretorVotado: Diretor? = null
    var votoConfirmado = false

    fun estaLogado(): Boolean {
        return login != null && token != null
    }

    fun limpar() {
        login = null
        nome = null
        token = null
        filmeVotado = null
        diretorVotado = null
        votoConfirmado = false
    }
}
