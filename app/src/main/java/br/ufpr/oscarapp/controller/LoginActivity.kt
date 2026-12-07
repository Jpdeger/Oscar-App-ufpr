package br.ufpr.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.api.Servicos
import br.ufpr.oscarapp.model.LoginRequest
import br.ufpr.oscarapp.model.LoginResponse
import br.ufpr.oscarapp.model.Sessao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var etLogin: EditText
    private lateinit var etSenha: EditText
    private lateinit var tvErro: TextView
    private lateinit var btnEntrar: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        supportActionBar?.hide()

        etLogin = findViewById(R.id.etLogin)
        etSenha = findViewById(R.id.etSenha)
        tvErro = findViewById(R.id.tvErro)
        btnEntrar = findViewById(R.id.btnEntrar)
        progressBar = findViewById(R.id.progress)

        btnEntrar.setOnClickListener { entrar() }
    }

    private fun entrar() {
        val login = etLogin.text.toString().trim()
        val senha = etSenha.text.toString()

        // Valida os campos antes de enviar
        if (login.isEmpty()) {
            etLogin.error = "Informe o usuário"
            return
        }
        if (senha.isBlank()) {
            etSenha.error = "Informe a senha"
            return
        }

        tvErro.visibility = View.GONE
        mostrarCarregando(true)

        lifecycleScope.launch(Dispatchers.Main) {
            try {
                // Request no Dispatcher IO
                val resposta = withContext(Dispatchers.IO) {
                    Servicos.oscar.fazerLogin(LoginRequest(login, senha))
                }

                val dados = resposta.body()
                if (resposta.isSuccessful && dados != null) {
                    salvarSessao(dados)
                    abrirBoasVindas()
                } else {
                    mostrarErro(Servicos.lerErro(resposta.errorBody(), "Login ou senha incorretos."))
                }
            } catch (e: Exception) {
                mostrarErro(getString(R.string.erro_conexao))
            }
            mostrarCarregando(false)
        }
    }

    // Guarda usuário, token e votos (se já votou)
    private fun salvarSessao(dados: LoginResponse) {
        Sessao.limpar()
        Sessao.login = dados.usuario.login
        Sessao.nome = dados.usuario.nome
        Sessao.token = dados.token

        if (dados.voto != null) {
            Sessao.filmeVotado = dados.voto.filme
            Sessao.diretorVotado = dados.voto.diretor
            Sessao.votoConfirmado = true
        }
    }

    private fun abrirBoasVindas() {
        startActivity(Intent(this, BoasVindasActivity::class.java))
        finish()
    }

    private fun mostrarErro(mensagem: String) {
        tvErro.text = mensagem
        tvErro.visibility = View.VISIBLE
    }

    private fun mostrarCarregando(carregando: Boolean) {
        progressBar.visibility = if (carregando) View.VISIBLE else View.GONE
        btnEntrar.isEnabled = !carregando
    }
}
