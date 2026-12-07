package br.ufpr.oscarapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import br.ufpr.oscarapp.R;
import br.ufpr.oscarapp.data.Api;
import br.ufpr.oscarapp.data.Filme;
import br.ufpr.oscarapp.data.Sessao;

public class FilmesActivity extends AppCompatActivity {

    private final List<Filme> filmes = new ArrayList<>();
    private FilmeAdapter adapter;
    private ProgressBar progress;
    private View painelErro;
    private TextView tvErro;
    private RecyclerView lista;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Sessao.exigir(this)) return;
        setContentView(R.layout.activity_filmes);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        progress = findViewById(R.id.progress);
        painelErro = findViewById(R.id.painelErro);
        tvErro = findViewById(R.id.tvErro);
        lista = findViewById(R.id.lista);

        adapter = new FilmeAdapter(filmes, f -> {
            Intent i = new Intent(this, FilmeDetalheActivity.class);
            i.putExtra(FilmeDetalheActivity.EXTRA_FILME, f);
            startActivity(i);
        });
        lista.setLayoutManager(new LinearLayoutManager(this));
        lista.setAdapter(adapter);

        findViewById(R.id.btnTentar).setOnClickListener(v -> carregar());
        carregar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) adapter.notifyDataSetChanged(); // atualiza a marca do voto
    }

    private void carregar() {
        progress.setVisibility(View.VISIBLE);
        painelErro.setVisibility(View.GONE);
        lista.setVisibility(View.GONE);

        Api.get(Api.FILMES, new Api.Callback() {
            @Override
            public void resposta(int status, String corpo) {
                progress.setVisibility(View.GONE);
                if (status != 200) {
                    erro("O servidor respondeu com erro (" + status + ").");
                    return;
                }
                try {
                    List<Filme> novos = Filme.lista(corpo);
                    filmes.clear();
                    filmes.addAll(novos);
                    adapter.notifyDataSetChanged();
                    if (filmes.isEmpty()) erro("Nenhum filme indicado no momento.");
                    else lista.setVisibility(View.VISIBLE);
                } catch (Exception e) {
                    erro("Não foi possível ler a lista de filmes.");
                }
            }

            @Override
            public void falha(Exception e) {
                progress.setVisibility(View.GONE);
                erro(getString(R.string.erro_conexao));
            }
        });
    }

    private void erro(String msg) {
        tvErro.setText(msg);
        painelErro.setVisibility(View.VISIBLE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
