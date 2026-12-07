package br.ufpr.oscarapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

import br.ufpr.oscarapp.R;
import br.ufpr.oscarapp.data.Api;
import br.ufpr.oscarapp.data.Sessao;

public class ConfirmarVotoActivity extends AppCompatActivity {

    private ImageView ivFilme;
    private TextView tvFilme, tvDiretor, tvStatus;
    private TextInputLayout tilToken;
    private TextInputEditText etToken;
    private Button btnEnviar, btnTrocarFilme, btnTrocarDiretor;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Sessao.exigir(this)) return;
        setContentView(R.layout.activity_confirmar_voto);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        ivFilme = findViewById(R.id.ivFilme);
        tvFilme = findViewById(R.id.tvFilme);
        tvDiretor = findViewById(R.id.tvDiretor);
        tvStatus = findViewById(R.id.tvStatus);
        tilToken = findViewById(R.id.tilToken);
        etToken = findViewById(R.id.etToken);
        btnEnviar = findViewById(R.id.btnEnviar);
        btnTrocarFilme = findViewById(R.id.btnTrocarFilme);
        btnTrocarDiretor = findViewById(R.id.btnTrocarDiretor);
        progress = findViewById(R.id.progress);

        btnTrocarFilme.setOnClickListener(v -> startActivity(new Intent(this, FilmesActivity.class)));
        btnTrocarDiretor.setOnClickListener(v -> startActivity(new Intent(this, DiretorActivity.class)));
        btnEnviar.setOnClickListener(v -> enviar());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Sessao.get().ativa()) atualizar();
    }

    private void atualizar() {
        Sessao s = Sessao.get();
        tvFilme.setText(s.filme != null ? s.filme.nome : "Nenhum filme escolhido");
        tvDiretor.setText(s.diretor != null ? s.diretor.nome : "Nenhum diretor escolhido");
        Poster.carregar(ivFilme, s.filme != null ? s.filme.foto : null);

        if (s.confirmado) {
            // Votos bloqueados: apenas visualização.
            btnTrocarFilme.setVisibility(View.GONE);
            btnTrocarDiretor.setVisibility(View.GONE);
            tilToken.setVisibility(View.GONE);
            btnEnviar.setVisibility(View.GONE);
            tvStatus.setText("✔ Votos confirmados. Obrigado por participar!");
            tvStatus.setVisibility(View.VISIBLE);
        }
    }

    private void enviar() {
        Sessao s = Sessao.get();
        if (s.confirmado) return;
        tilToken.setError(null);

        if (s.filme == null || s.diretor == null) {
            dialogo("Votos incompletos", "Escolha um filme e um diretor antes de confirmar.", null);
            return;
        }
        String txt = etToken.getText() == null ? "" : etToken.getText().toString().trim();
        if (txt.isEmpty()) { tilToken.setError("Informe o token"); return; }
        int token;
        try {
            token = Integer.parseInt(txt);
        } catch (NumberFormatException e) {
            tilToken.setError("Token deve ser um número"); return;
        }
        if (token < 0 || token > 100) { tilToken.setError("Token deve estar entre 0 e 100"); return; }

        JSONObject corpo = new JSONObject();
        try {
            corpo.put("login", s.login);
            corpo.put("token", token);
            corpo.put("filmeId", s.filme.id);
            corpo.put("diretorId", s.diretor.id);
        } catch (Exception ignored) {}

        carregando(true);
        Api.post(Api.VOTOS, corpo, new Api.Callback() {
            @Override
            public void resposta(int status, String body) {
                carregando(false);
                if (status >= 200 && status < 300) {
                    s.confirmado = true;
                    atualizar();
                    dialogo("Voto confirmado!", "Seus votos foram registrados com sucesso.", null);
                } else if (status == 409) {
                    // Servidor diz que este usuário já votou: bloqueia também no app.
                    s.confirmado = true;
                    atualizar();
                    dialogo("Falha", Api.mensagemErro(body, "Este usuário já votou."), null);
                } else {
                    dialogo("Falha ao confirmar", Api.mensagemErro(body, "Não foi possível registrar o voto."), null);
                }
            }

            @Override
            public void falha(Exception e) {
                carregando(false);
                dialogo("Falha ao confirmar", getString(R.string.erro_conexao), null);
            }
        });
    }

    private void dialogo(String titulo, String msg, Runnable aoFechar) {
        if (isFinishing()) return;
        new AlertDialog.Builder(this)
                .setTitle(titulo)
                .setMessage(msg)
                .setPositiveButton("OK", (d, w) -> { if (aoFechar != null) aoFechar.run(); })
                .show();
    }

    private void carregando(boolean sim) {
        progress.setVisibility(sim ? View.VISIBLE : View.GONE);
        btnEnviar.setEnabled(!sim);
        etToken.setEnabled(!sim);
        btnTrocarFilme.setEnabled(!sim);
        btnTrocarDiretor.setEnabled(!sim);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
