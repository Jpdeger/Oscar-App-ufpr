package br.ufpr.oscarapp.data;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Diretor {
    public final String id;
    public final String nome;

    public Diretor(String id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public static Diretor deJson(JSONObject o) {
        if (o == null) return null;
        String id = o.optString("id", "").trim();
        String nome = o.optString("nome", "").trim();
        if (id.isEmpty() || nome.isEmpty()) return null;
        return new Diretor(id, nome);
    }

    public static List<Diretor> lista(String json) throws org.json.JSONException {
        JSONArray arr = new JSONArray(json);
        List<Diretor> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            Diretor d = deJson(arr.optJSONObject(i));
            if (d != null) out.add(d);
        }
        return out;
    }
}
