package br.ufpr.oscarapp.ui;

import android.widget.ImageView;

import com.bumptech.glide.Glide;

import br.ufpr.oscarapp.R;

/** Carregamento assíncrono do pôster a partir da URL do JSON (com cache e placeholder). */
final class Poster {
    private Poster() {}

    static void carregar(ImageView iv, String url) {
        if (url == null || url.trim().isEmpty()) {
            Glide.with(iv).clear(iv);
            iv.setImageResource(R.drawable.poster_vazio);
            return;
        }
        Glide.with(iv)
                .load(url.trim())
                .placeholder(R.drawable.poster_vazio)
                .error(R.drawable.poster_vazio)
                .into(iv);
    }
}
