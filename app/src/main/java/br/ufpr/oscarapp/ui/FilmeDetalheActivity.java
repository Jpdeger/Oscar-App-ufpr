package br.ufpr.oscarapp.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import br.ufpr.oscarapp.R;
import br.ufpr.oscarapp.data.Filme;
import br.ufpr.oscarapp.data.Sessao;

public class FilmeDetalheActivity extends AppCompatActivity {

    public static final String EXTRA_FILME = "filme";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Sessao.exigir(this)) return;
        setContentView(R.layout.activity_filme_detalhe);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        Filme f = (Filme) getIntent().getSerializableExtra(EXTRA_FILME);
        if (f == null) { finish(); return; }

        Poster.carregar((ImageView) findViewById(R.id.ivPoster), f.foto);
        ((TextView) findViewById(R.id.tvNome)).setText(f.nome);
        ((TextView) findViewById(R.id.tvGenero)).setText(f.genero.isEmpty() ? "Gênero não informado" : f.genero);

        Sessao s = Sessao.get();
        TextView tvAviso = findViewById(R.id.tvAviso);
        Button btn = findViewById(R.id.btnVotar);

        if (s.confirmado) {
            btn.setEnabled(false);
            btn.setText("Votação encerrada");
            tvAviso.setText(s.filme != null && s.filme.id.equals(f.id)
                    ? "★ Este é o seu voto confirmado." : "Seus votos já foram confirmados.");
        } else if (s.filme != null && s.filme.id.equals(f.id)) {
            tvAviso.setText("★ Este é o seu voto atual.");
            btn.setEnabled(false);
        }

        btn.setOnClickListener(v -> {
            if (s.confirmado) return;
            s.filme = f; // voto registrado localmente; pode ser trocado até a confirmação
            Toast.makeText(this, "Voto em \"" + f.nome + "\" registrado!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
