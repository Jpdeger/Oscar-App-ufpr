package br.ufpr.oscarapp.ui;

import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import br.ufpr.oscarapp.R;
import br.ufpr.oscarapp.data.Api;
import br.ufpr.oscarapp.data.Diretor;
import br.ufpr.oscarapp.data.Sessao;

public class DiretorActivity extends AppCompatActivity {

    private RadioGroup grupo;
    private View conteudo, painelErro;
    private ProgressBar progress;
    private TextView tvErro, tvAviso;
    private Button btnConfirmar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Sessao.exigir(this)) return;
        setContentView(R.layout.activity_diretor);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        grupo = findViewById(R.id.grupo);
        conteudo = findViewById(R.id.conteudo);
        painelErro = findViewById(R.id.painelErro);
        progress = findViewById(R.id.progress);
        tvErro = findViewById(R.id.tvErro);
        tvAviso = findViewById(R.id.tvAviso);
        btnConfirmar = findViewById(R.id.btnConfirmar);

        btnConfirmar.setOnClickListener(v -> confirmar());
        findViewById(R.id.btnTentar).setOnClickListener(v -> carregar());
        carregar();
    }

    private void carregar() {
        progress.setVisibility(View.VISIBLE);
        conteudo.setVisibility(View.GONE);
        painelErro.setVisibility(View.GONE);

        Api.get(Api.DIRETORES, new Api.Callback() {
            @Override
            public void resposta(int status, String corpo) {
                progress.setVisibility(View.GONE);
                if (status != 200) { erro("O servidor respondeu com erro (" + status + ")."); return; }
                try {
                    montar(Diretor.lista(corpo));
                } catch (Exception e) {
                    erro("Não foi possível ler a lista de diretores.");
                }
            }

            @Override
            public void falha(Exception e) {
                progress.setVisibility(View.GONE);
                erro(getString(R.string.erro_conexao));
            }
        });
    }

    /** Cria um RadioButton por diretor retornado no JSON (qualquer quantidade). */
    private void montar(List<Diretor> diretores) {
        if (diretores.isEmpty()) { erro("Nenhum diretor indicado no momento."); return; }

        Sessao s = Sessao.get();
        grupo.removeAllViews();
        int pad = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics());

        for (Diretor d : diretores) {
            RadioButton rb = new RadioButton(this);
            rb.setId(View.generateViewId());
            rb.setText(d.nome);
            rb.setTag(d);
            rb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            rb.setPadding(pad, pad, pad, pad);
            rb.setEnabled(!s.confirmado);
            grupo.addView(rb, new RadioGroup.LayoutParams(
                    RadioGroup.LayoutParams.MATCH_PARENT, RadioGroup.LayoutParams.WRAP_CONTENT));
            if (s.diretor != null && s.diretor.id.equals(d.id)) rb.setChecked(true);
        }

        if (s.confirmado) {
            btnConfirmar.setEnabled(false);
            btnConfirmar.setText("Votação encerrada");
            tvAviso.setText("Seus votos já foram confirmados e não podem ser alterados.");
        } else if (s.diretor != null) {
            tvAviso.setText("Voto atual: " + s.diretor.nome);
        }
        conteudo.setVisibility(View.VISIBLE);
    }

    private void confirmar() {
        Sessao s = Sessao.get();
        if (s.confirmado) return;
        int id = grupo.getCheckedRadioButtonId();
        if (id == -1) {
            Toast.makeText(this, "Selecione um diretor.", Toast.LENGTH_SHORT).show();
            return;
        }
        Diretor d = (Diretor) findViewById(id).getTag();
        s.diretor = d; // registrado localmente; enviado só na tela Confirmar Voto
        Toast.makeText(this, "Voto em " + d.nome + " registrado!", Toast.LENGTH_SHORT).show();
        finish();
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
