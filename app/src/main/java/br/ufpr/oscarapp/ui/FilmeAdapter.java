package br.ufpr.oscarapp.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

import br.ufpr.oscarapp.R;
import br.ufpr.oscarapp.data.Filme;
import br.ufpr.oscarapp.data.Sessao;

public class FilmeAdapter extends RecyclerView.Adapter<FilmeAdapter.VH> {

    public interface OnClick { void filme(Filme f); }

    private final List<Filme> filmes;
    private final OnClick onClick;

    public FilmeAdapter(List<Filme> filmes, OnClick onClick) {
        this.filmes = filmes;
        this.onClick = onClick;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_filme, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Filme f = filmes.get(pos);
        h.nome.setText(f.nome);
        h.genero.setText(f.genero.isEmpty() ? "Gênero não informado" : f.genero);
        Poster.carregar(h.poster, f.foto);

        Filme voto = Sessao.get().filme;
        boolean votado = voto != null && voto.id.equals(f.id);
        h.votado.setVisibility(votado ? View.VISIBLE : View.GONE);
        h.card.setStrokeWidth(votado ? 4 : 0);
        h.card.setOnClickListener(v -> onClick.filme(f));
    }

    @Override
    public int getItemCount() {
        return filmes.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final ImageView poster;
        final TextView nome, genero, votado;

        VH(View v) {
            super(v);
            card = v.findViewById(R.id.card);
            poster = v.findViewById(R.id.ivPoster);
            nome = v.findViewById(R.id.tvNome);
            genero = v.findViewById(R.id.tvGenero);
            votado = v.findViewById(R.id.tvVotado);
        }
    }
}
