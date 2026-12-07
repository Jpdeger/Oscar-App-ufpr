package br.ufpr.oscarapp.controller

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.api.Servicos
import br.ufpr.oscarapp.model.Diretor
import br.ufpr.oscarapp.model.Sessao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DiretorActivity : AppCompatActivity() {

    private lateinit var rgDiretores: RadioGroup
    private lateinit var conteudo: View
    private lateinit var progressBar: ProgressBar
    private lateinit var painelErro: View
    private lateinit var tvErro: TextView
    private lateinit var tvAviso: TextView
    private lateinit var btnConfirmar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Sessao.estaLogado()) {
            voltarParaLogin(this)
            return
        }
        setContentView(R.layout.activity_diretor)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        rgDiretores = findViewById(R.id.grupo)
        conteudo = findViewById(R.id.conteudo)
        progressBar = findViewById(R.id.progress)
        painelErro = findViewById(R.id.painelErro)
        tvErro = findViewById(R.id.tvErro)
        tvAviso = findViewById(R.id.tvAviso)
        btnConfirmar = findViewById(R.id.btnConfirmar)

        btnConfirmar.setOnClickListener { confirmarDiretor() }
        findViewById<Button>(R.id.btnTentar).setOnClickListener { buscarDiretores() }

        buscarDiretores()
    }

    private fun buscarDiretores() {
        progressBar.visibility = View.VISIBLE
        conteudo.visibility = View.GONE
        painelErro.visibility = View.GONE

        lifecycleScope.launch(Dispatchers.Main) {
            try {
                // Request no Dispatcher IO
                val diretores = withContext(Dispatchers.IO) {
                    Servicos.catalogo.buscarDiretores()
                }
                montarRadioGroup(diretores)
            } catch (e: Exception) {
                mostrarErro(getString(R.string.erro_conexao))
            }
            progressBar.visibility = View.GONE
        }
    }

    // Cria um RadioButton para cada diretor do JSON
    private fun montarRadioGroup(diretores: List<Diretor>) {
        if (diretores.isEmpty()) {
            mostrarErro("Nenhum diretor indicado no momento.")
            return
        }

        rgDiretores.removeAllViews()
        for (diretor in diretores) {
            val radio = RadioButton(this)
            radio.id = View.generateViewId()
            radio.text = diretor.nome
            radio.tag = diretor
            radio.textSize = 18f
            radio.setPadding(24, 24, 24, 24)
            radio.isEnabled = !Sessao.votoConfirmado
            rgDiretores.addView(radio)

            // Marca o voto atual
            if (Sessao.diretorVotado?.id == diretor.id) {
                radio.isChecked = true
            }
        }

        if (Sessao.votoConfirmado) {
            btnConfirmar.isEnabled = false
            btnConfirmar.text = "Votação encerrada"
            tvAviso.text = "Seus votos já foram confirmados."
        }
        conteudo.visibility = View.VISIBLE
    }

    // Registra o diretor só no app (pode trocar até confirmar)
    private fun confirmarDiretor() {
        val idSelecionado = rgDiretores.checkedRadioButtonId
        if (idSelecionado == -1) {
            Toast.makeText(this, "Selecione um diretor.", Toast.LENGTH_SHORT).show()
            return
        }

        val diretor = findViewById<RadioButton>(idSelecionado).tag as Diretor
        Sessao.diretorVotado = diretor
        Toast.makeText(this, "Voto em ${diretor.nome} registrado!", Toast.LENGTH_SHORT).show()
        finish()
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
