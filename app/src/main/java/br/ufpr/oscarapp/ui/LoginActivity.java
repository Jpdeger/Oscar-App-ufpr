package br.ufpr.oscarapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

import br.ufpr.oscarapp.R;
import br.ufpr.oscarapp.data.Api;
import br.ufpr.oscarapp.data.Diretor;
import br.ufpr.oscarapp.data.Filme;
import br.ufpr.oscarapp.data.Sessao;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilLogin, tilSenha;
    private TextInputEditText etLogin, etSenha;
    private TextView tvErro;
    private Button btnEntrar;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        tilLogin = findViewById(R.id.tilLogin);
        tilSenha = findViewById(R.id.tilSenha);
        etLogin = findViewById(R.id.etLogin);
        etSenha = findViewById(R.id.etSenha);
        tvErro = findViewById(R.id.tvErro);
        btnEntrar = findViewById(R.id.btnEntrar);
        progress = findViewById(R.id.progress);

        btnEntrar.setOnClickListener(v -> entrar());
        etSenha.setOnEditorActionListener((v, actionId, e) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) { entrar(); return true; }
            return false;
        });
    }

    private void entrar() {
        tilLogin.setError(null);
        tilSenha.setError(null);
        tvErro.setVisibility(View.GONE);

        String login = texto(etLogin).trim();
        String senha = texto(etSenha);

        boolean ok = true;
        if (login.isEmpty()) {
            tilLogin.setError("Informe o usuário");
            ok = false;
        } else if (!login.matches("[A-Za-z0-9._-]{3,50}")) {
            tilLogin.setError("Usuário inválido (3 a 50 letras, números, . _ -)");
            ok = false;
        }
        if (senha.trim().isEmpty()) {
            tilSenha.setError("Informe a senha");
            ok = false;
        }
        if (!ok) return; // nunca envia requisição com campos vazios/inválidos

        carregando(true);
        JSONObject corpo = new JSONObject();
        try {
            corpo.put("login", login);
            corpo.put("senha", senha);
        } catch (Exception ignored) {}

        Api.post(Api.LOGIN, corpo, new Api.Callback() {
            @Override
            public void resposta(int status, String body) {
                carregando(false);
                if (status == 200) {
                    sucesso(body);
                } else {
                    mostrarErro(Api.mensagemErro(body, "Login ou senha incorretos."));
                }
            }

            @Override
            public void falha(Exception e) {
                carregando(false);
                mostrarErro(getString(R.string.erro_conexao));
            }
        });
    }

    private void sucesso(String body) {
        try {
            JSONObject r = new JSONObject(body);
            JSONObject u = r.getJSONObject("usuario");
            Sessao s = Sessao.get();
            s.limpar();
            s.login = u.getString("login");
            s.nome = u.optString("nome", s.login);
            s.token = r.getInt("token");

            // Usuário que já votou: carrega os votos e bloqueia edição.
            JSONObject voto = r.optJSONObject("voto");
            if (voto != null) {
                s.filme = Filme.deJson(voto.optJSONObject("filme"));
                s.diretor = Diretor.deJson(voto.optJSONObject("diretor"));
                s.confirmado = true;
            }

            etSenha.setText("");
            startActivity(new Intent(this, BoasVindasActivity.class));
            finish();
        } catch (Exception e) {
            mostrarErro("Resposta inválida do servidor.");
        }
    }

    private void mostrarErro(String msg) {
        tvErro.setText(msg);
        tvErro.setVisibility(View.VISIBLE);
    }

    private void carregando(boolean sim) {
        progress.setVisibility(sim ? View.VISIBLE : View.GONE);
        btnEntrar.setEnabled(!sim);
        etLogin.setEnabled(!sim);
        etSenha.setEnabled(!sim);
    }

    private static String texto(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString();
    }
}
