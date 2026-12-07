package br.ufpr.oscarapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import br.ufpr.oscarapp.R;
import br.ufpr.oscarapp.data.Sessao;

public class BoasVindasActivity extends AppCompatActivity {

    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Sessao.exigir(this)) return;
        setContentView(R.layout.activity_boas_vindas);
        setTitle(R.string.app_name);

        Sessao s = Sessao.get();
        ((TextView) findViewById(R.id.tvOla)).setText("Bem-vindo(a), " + s.nome + "!");
        ((EditText) findViewById(R.id.etToken)).setText(String.valueOf(s.token));
        tvStatus = findViewById(R.id.tvStatus);

        findViewById(R.id.btnFilme).setOnClickListener(v -> startActivity(new Intent(this, FilmesActivity.class)));
        findViewById(R.id.btnDiretor).setOnClickListener(v -> startActivity(new Intent(this, DiretorActivity.class)));
        findViewById(R.id.btnConfirmar).setOnClickListener(v -> startActivity(new Intent(this, ConfirmarVotoActivity.class)));
        findViewById(R.id.btnSair).setOnClickListener(v -> sair());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!Sessao.get().ativa()) return;
        Sessao s = Sessao.get();
        if (s.confirmado) {
            tvStatus.setText("✔ Seus votos já foram confirmados.");
        } else {
            tvStatus.setText("Filme: " + (s.filme != null ? s.filme.nome : "—")
                    + "\nDiretor: " + (s.diretor != null ? s.diretor.nome : "—"));
        }
    }

    private void sair() {
        Sessao.get().limpar();
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
