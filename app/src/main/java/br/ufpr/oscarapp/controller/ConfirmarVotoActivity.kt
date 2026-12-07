package br.ufpr.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.api.Servicos
import br.ufpr.oscarapp.model.Sessao
import br.ufpr.oscarapp.model.VotoRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ConfirmarVotoActivity : AppCompatActivity() {

    private lateinit var ivFilme: ImageView
    private lateinit var tvFilme: TextView
    private lateinit var tvDiretor: TextView
    private lateinit var tvStatus: TextView
    private lateinit var etToken: EditText
    private lateinit var campoToken: View
    private lateinit var btnEnviar: Button
    private lateinit var btnTrocarFilme: Button
    private lateinit var btnTrocarDiretor: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Sessao.estaLogado()) {
            voltarParaLogin(this)
            return
        }
        setContentView(R.layout.activity_confirmar_voto)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        ivFilme = findViewById(R.id.ivFilme)
        tvFilme = findViewById(R.id.tvFilme)
        tvDiretor = findViewById(R.id.tvDiretor)
        tvStatus = findViewById(R.id.tvStatus)
        etToken = findViewById(R.id.etToken)
        campoToken = findViewById(R.id.tilToken)
        btnEnviar = findViewById(R.id.btnEnviar)
        btnTrocarFilme = findViewById(R.id.btnTrocarFilme)
        btnTrocarDiretor = findViewById(R.id.btnTrocarDiretor)
        progressBar = findViewById(R.id.progress)

        btnTrocarFilme.setOnClickListener {
            startActivity(Intent(this, FilmesActivity::class.java))
        }
        btnTrocarDiretor.setOnClickListener {
            startActivity(Intent(this, DiretorActivity::class.java))
        }
        btnEnviar.setOnClickListener { enviarVoto() }
    }

    // Atualiza a tela ao voltar de "Trocar"
    override fun onResume() {
        super.onResume()
        if (Sessao.estaLogado()) mostrarVotos()
    }

    private fun mostrarVotos() {
        tvFilme.text = Sessao.filmeVotado?.nome ?: "Nenhum filme escolhido"
        tvDiretor.text = Sessao.diretorVotado?.nome ?: "Nenhum diretor escolhido"
        carregarPoster(ivFilme, Sessao.filmeVotado?.foto)

        // Votos confirmados: só visualização
        if (Sessao.votoConfirmado) {
            btnTrocarFilme.visibility = View.GONE
            btnTrocarDiretor.visibility = View.GONE
            campoToken.visibility = View.GONE
            btnEnviar.visibility = View.GONE
            tvStatus.text = "✔ Votos confirmados. Obrigado por participar!"
            tvStatus.visibility = View.VISIBLE
        }
    }

    private fun enviarVoto() {
        val filme = Sessao.filmeVotado
        val diretor = Sessao.diretorVotado
        val textoToken = etToken.text.toString().trim()

        // Valida antes de enviar
        if (filme == null || diretor == null) {
            mostrarDialogo("Votos incompletos", "Escolha um filme e um diretor antes de confirmar.")
            return
        }
        if (textoToken.isEmpty()) {
            etToken.error = "Informe o token"
            return
        }
        val token = textoToken.toIntOrNull()
        if (token == null || token < 0 || token > 100) {
            etToken.error = "Token deve ser um número de 0 a 100"
            return
        }

        val dados = VotoRequest(Sessao.login!!, token, filme.id, diretor.id)
        mostrarCarregando(true)

        lifecycleScope.launch(Dispatchers.Main) {
            try {
                // Request no Dispatcher IO
                val resposta = withContext(Dispatchers.IO) {
                    Servicos.oscar.enviarVoto(dados)
                }

                if (resposta.isSuccessful) {
                    Sessao.votoConfirmado = true
                    mostrarVotos()
                    mostrarDialogo("Voto confirmado!", "Seus votos foram registrados com sucesso.")
                } else {
                    // 409 = usuário já votou: bloqueia também no app
                    if (resposta.code() == 409) {
                        Sessao.votoConfirmado = true
                        mostrarVotos()
                    }
                    val erro = Servicos.lerErro(resposta.errorBody(), "Não foi possível registrar o voto.")
                    mostrarDialogo("Falha ao confirmar", erro)
                }
            } catch (e: Exception) {
                mostrarDialogo("Falha ao confirmar", getString(R.string.erro_conexao))
            }
            mostrarCarregando(false)
        }
    }

    private fun mostrarDialogo(titulo: String, mensagem: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensagem)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun mostrarCarregando(carregando: Boolean) {
        progressBar.visibility = if (carregando) View.VISIBLE else View.GONE
        btnEnviar.isEnabled = !carregando
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
