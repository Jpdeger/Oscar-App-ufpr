package br.ufpr.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.model.Sessao

class BoasVindasActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Sessao.estaLogado()) {
            voltarParaLogin(this)
            return
        }
        setContentView(R.layout.activity_boas_vindas)

        val tvOla = findViewById<TextView>(R.id.tvOla)
        val etToken = findViewById<EditText>(R.id.etToken)
        tvStatus = findViewById(R.id.tvStatus)

        tvOla.text = "Bem-vindo(a), ${Sessao.nome}!"
        etToken.setText(Sessao.token.toString())

        findViewById<Button>(R.id.btnFilme).setOnClickListener {
            startActivity(Intent(this, FilmesActivity::class.java))
        }
        findViewById<Button>(R.id.btnDiretor).setOnClickListener {
            startActivity(Intent(this, DiretorActivity::class.java))
        }
        findViewById<Button>(R.id.btnConfirmar).setOnClickListener {
            startActivity(Intent(this, ConfirmarVotoActivity::class.java))
        }
        findViewById<Button>(R.id.btnSair).setOnClickListener {
            sair()
        }
    }

    // Atualiza o resumo dos votos ao voltar para a tela
    override fun onResume() {
        super.onResume()
        if (!Sessao.estaLogado()) return

        if (Sessao.votoConfirmado) {
            tvStatus.text = "✔ Seus votos já foram confirmados."
        } else {
            val filme = Sessao.filmeVotado?.nome ?: "—"
            val diretor = Sessao.diretorVotado?.nome ?: "—"
            tvStatus.text = "Filme: $filme\nDiretor: $diretor"
        }
    }

    private fun sair() {
        Sessao.limpar()
        voltarParaLogin(this)
    }
}
