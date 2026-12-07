package br.ufpr.oscarapp.data;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import br.ufpr.oscarapp.BuildConfig;

/** Requisições HTTP assíncronas: rodam em background e devolvem o resultado na thread principal. */
public final class Api {

    public static final String LOGIN = BuildConfig.API_BASE + "/api/login";
    public static final String VOTOS = BuildConfig.API_BASE + "/api/votos";
    public static final String FILMES = BuildConfig.CATALOGO_BASE + "/filme.json";
    public static final String DIRETORES = BuildConfig.CATALOGO_BASE + "/diretor.json";

    public interface Callback {
        /** Resposta HTTP recebida (qualquer status). */
        void resposta(int status, String corpo);
        /** Falha de rede (sem resposta). */
        void falha(Exception e);
    }

    private static final ExecutorService EXEC = Executors.newFixedThreadPool(3);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private Api() {}

    public static void get(String url, Callback cb) {
        executar("GET", url, null, cb);
    }

    public static void post(String url, JSONObject corpo, Callback cb) {
        executar("POST", url, corpo.toString(), cb);
    }

    private static void executar(String metodo, String url, String corpo, Callback cb) {
        EXEC.execute(() -> {
            HttpURLConnection c = null;
            try {
                c = (HttpURLConnection) new URL(url).openConnection();
                c.setRequestMethod(metodo);
                c.setConnectTimeout(8000);
                c.setReadTimeout(10000);
                c.setUseCaches(false);
                c.setRequestProperty("Accept", "application/json");
                if (corpo != null) {
                    c.setDoOutput(true);
                    c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                    try (OutputStream out = c.getOutputStream()) {
                        out.write(corpo.getBytes(StandardCharsets.UTF_8));
                    }
                }
                int status = c.getResponseCode();
                InputStream in = status >= 400 ? c.getErrorStream() : c.getInputStream();
                String texto = in == null ? "" : ler(in);
                MAIN.post(() -> cb.resposta(status, texto));
            } catch (Exception e) {
                MAIN.post(() -> cb.falha(e));
            } finally {
                if (c != null) c.disconnect();
            }
        });
    }

    private static String ler(InputStream in) throws java.io.IOException {
        try (InputStream is = in; ByteArrayOutputStream buf = new ByteArrayOutputStream()) {
            byte[] b = new byte[4096];
            int n;
            while ((n = is.read(b)) != -1) buf.write(b, 0, n);
            return buf.toString(StandardCharsets.UTF_8.name());
        }
    }

    /** Extrai a mensagem de erro {"erro": "..."} da resposta, ou usa a padrão. */
    public static String mensagemErro(String corpo, String padrao) {
        try {
            String m = new JSONObject(corpo).optString("erro", "");
            return m.isEmpty() ? padrao : m;
        } catch (Exception e) {
            return padrao;
        }
    }
}
