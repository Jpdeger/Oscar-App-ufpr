package br.ufpr.oscarapp.controller

import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.model.Filme
import br.ufpr.oscarapp.model.Sessao

class FilmeDetalheActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Sessao.estaLogado()) {
            voltarParaLogin(this)
            return
        }
        setContentView(R.layout.activity_filme_detalhe)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val filme = pegarFilme()
        if (filme == null) {
            finish()
            return
        }

        val ivPoster = findViewById<ImageView>(R.id.ivPoster)
        val tvNome = findViewById<TextView>(R.id.tvNome)
        val tvGenero = findViewById<TextView>(R.id.tvGenero)
        val tvAviso = findViewById<TextView>(R.id.tvAviso)
        val btnVotar = findViewById<Button>(R.id.btnVotar)

        carregarPoster(ivPoster, filme.foto)
        tvNome.text = filme.nome
        tvGenero.text = filme.genero

        // Votos confirmados não podem ser alterados
        if (Sessao.votoConfirmado) {
            btnVotar.isEnabled = false
            btnVotar.text = "Votação encerrada"
            tvAviso.text = "Seus votos já foram confirmados."
        } else if (Sessao.filmeVotado?.id == filme.id) {
            tvAviso.text = "★ Este é o seu voto atual."
        }

        btnVotar.setOnClickListener { votar(filme) }
    }

    // Registra o voto só no app (pode trocar até confirmar)
    private fun votar(filme: Filme) {
        Sessao.filmeVotado = filme
        Toast.makeText(this, "Voto em \"${filme.nome}\" registrado!", Toast.LENGTH_SHORT).show()
        finish()
    }

    // Recupera o filme da Intent (forma nova a partir da API 33)
    private fun pegarFilme(): Filme? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("filme", Filme::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("filme") as? Filme
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
