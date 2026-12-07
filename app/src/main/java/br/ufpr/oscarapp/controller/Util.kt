package br.ufpr.oscarapp.controller

import android.app.Activity
import android.content.Intent
import android.widget.ImageView
import br.ufpr.oscarapp.R
import com.squareup.picasso.Picasso

// Carrega o pôster pela URL (ou imagem padrão se não houver)
fun carregarPoster(imagem: ImageView, url: String?) {
    if (url.isNullOrBlank()) {
        imagem.setImageResource(R.drawable.poster_vazio)
        return
    }
    Picasso.get()
        .load(url)
        .placeholder(R.drawable.poster_vazio)
        .error(R.drawable.poster_vazio)
        .into(imagem)
}

// Volta para o login limpando a pilha de activities
fun voltarParaLogin(activity: Activity) {
    val intent = Intent(activity, LoginActivity::class.java)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    activity.startActivity(intent)
    activity.finish()
}
