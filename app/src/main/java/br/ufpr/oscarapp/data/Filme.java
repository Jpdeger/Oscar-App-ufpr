package br.ufpr.oscarapp.data;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Filme implements Serializable {
    public final String id;
    public final String nome;
    public final String genero;
    public final String foto;

    public Filme(String id, String nome, String genero, String foto) {
        this.id = id;
        this.nome = nome;
        this.genero = genero;
        this.foto = foto;
    }

    public static Filme deJson(JSONObject o) {
        if (o == null) return null;
        String id = o.optString("id", "").trim();
        String nome = o.optString("nome", "").trim();
        if (id.isEmpty() || nome.isEmpty()) return null;
        return new Filme(id, nome, o.optString("genero", "").trim(), o.optString("foto", "").trim());
    }

    /** Converte a lista do JSON, ignorando itens inválidos. Funciona para qualquer quantidade. */
    public static List<Filme> lista(String json) throws org.json.JSONException {
        JSONArray arr = new JSONArray(json);
        List<Filme> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            Filme f = deJson(arr.optJSONObject(i));
            if (f != null) out.add(f);
        }
        return out;
    }
}
