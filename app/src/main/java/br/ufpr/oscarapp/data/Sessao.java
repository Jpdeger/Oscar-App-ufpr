package br.ufpr.oscarapp.data;

import android.app.Activity;
import android.content.Intent;

import br.ufpr.oscarapp.ui.LoginActivity;

/** Estado da sessão em memória: usuário, token e votos locais. */
public final class Sessao {
    private static final Sessao INSTANCIA = new Sessao();

    public static Sessao get() {
        return INSTANCIA;
    }

    public String login;
    public String nome;
    public Integer token;
    public Filme filme;        // voto local em filme
    public Diretor diretor;    // voto local em diretor
    public boolean confirmado; // votos enviados: não podem mais ser alterados

    private Sessao() {}

    public boolean ativa() {
        return login != null && token != null;
    }

    public void limpar() {
        login = null;
        nome = null;
        token = null;
        filme = null;
        diretor = null;
        confirmado = false;
    }

    /** Se a sessão não existir (ex.: app reiniciado pelo sistema), volta ao login. */
    public static boolean exigir(Activity a) {
        if (INSTANCIA.ativa()) return true;
        Intent i = new Intent(a, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        a.startActivity(i);
        a.finish();
        return false;
    }
}
