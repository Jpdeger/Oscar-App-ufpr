package br.ufpr.oscarapp.controller

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.api.Servicos
import br.ufpr.oscarapp.model.Filme
import br.ufpr.oscarapp.model.Sessao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FilmesActivity : AppCompatActivity() {

    private lateinit var rvFilmes: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var painelErro: View
    private lateinit var tvErro: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Sessao.estaLogado()) {
            voltarParaLogin(this)
            return
        }
        setContentView(R.layout.activity_filmes)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        rvFilmes = findViewById(R.id.lista)
        progressBar = findViewById(R.id.progress)
        painelErro = findViewById(R.id.painelErro)
        tvErro = findViewById(R.id.tvErro)

        rvFilmes.layoutManager = LinearLayoutManager(this)
        findViewById<Button>(R.id.btnTentar).setOnClickListener { buscarFilmes() }

        buscarFilmes()
    }

    // Atualiza a marca "Seu voto" ao voltar dos detalhes
    override fun onResume() {
        super.onResume()
        rvFilmes.adapter?.notifyDataSetChanged()
    }

    private fun buscarFilmes() {
        progressBar.visibility = View.VISIBLE
        painelErro.visibility = View.GONE
        rvFilmes.visibility = View.GONE

        lifecycleScope.launch(Dispatchers.Main) {
            try {
                // Request no Dispatcher IO
                val filmes = withContext(Dispatchers.IO) {
                    Servicos.catalogo.buscarFilmes()
                }
                mostrarFilmes(filmes)
            } catch (e: Exception) {
                mostrarErro(getString(R.string.erro_conexao))
            }
            progressBar.visibility = View.GONE
        }
    }

    private fun mostrarFilmes(filmes: List<Filme>) {
        if (filmes.isEmpty()) {
            mostrarErro("Nenhum filme indicado no momento.")
            return
        }
        rvFilmes.adapter = FilmesAdapter(filmes) { filme -> abrirDetalhes(filme) }
        rvFilmes.visibility = View.VISIBLE
    }

    // Abre a tela de detalhes passando o filme
    private fun abrirDetalhes(filme: Filme) {
        val intent = Intent(this, FilmeDetalheActivity::class.java)
        intent.putExtra("filme", filme)
        startActivity(intent)
    }

    private fun mostrarErro(mensagem: String) {
        tvErro.text = mensagem
        painelErro.visibility = View.VISIBLE
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
