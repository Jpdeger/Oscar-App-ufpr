package br.ufpr.oscarapp.controller

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.model.Filme
import br.ufpr.oscarapp.model.Sessao

class FilmesAdapter(
    private val filmes: List<Filme>,
    private val clique: (Filme) -> Unit
) : RecyclerView.Adapter<FilmesAdapter.FilmeViewHolder>() {

    inner class FilmeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivPoster: ImageView = itemView.findViewById(R.id.ivPoster)
        private val tvNome: TextView = itemView.findViewById(R.id.tvNome)
        private val tvGenero: TextView = itemView.findViewById(R.id.tvGenero)
        private val tvVotado: TextView = itemView.findViewById(R.id.tvVotado)

        // Preenche a célula com os dados do filme
        fun bind(filme: Filme) {
            tvNome.text = filme.nome
            tvGenero.text = filme.genero
            carregarPoster(ivPoster, filme.foto)

            val ehMeuVoto = Sessao.filmeVotado?.id == filme.id
            tvVotado.visibility = if (ehMeuVoto) View.VISIBLE else View.GONE

            itemView.setOnClickListener { clique(filme) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_filme, parent, false)
        return FilmeViewHolder(view)
    }

    override fun onBindViewHolder(holder: FilmeViewHolder, position: Int) {
        holder.bind(filmes[position])
    }

    override fun getItemCount(): Int = filmes.size
}
