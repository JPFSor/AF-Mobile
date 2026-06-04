package com.example.gpslugares.utils;

import com.example.gpslugares.models.Local;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class OverpassHelper {

    private static final String OVERPASS_URL = "https://overpass-api.de/api/interpreter";
    private static final OkHttpClient client = new OkHttpClient();

    public interface OverpassCallback {
        void onSuccess(List<Local> locais);
        void onError(String mensagem);
    }

    public static String getTagOSM(String categoria) {
        switch (categoria) {
            case "Farmácia":    return "amenity=pharmacy";
            case "Hospital":    return "amenity=hospital";
            case "Escola":      return "amenity=school";
            case "Restaurante": return "amenity=restaurant";
            case "Praça":       return "leisure=park";
            case "Mercado":     return "shop=supermarket";
            default:            return "amenity=pharmacy";
        }
    }

    public static void buscarLugares(double lat, double lon, String categoria,
                                     int raioMetros, OverpassCallback callback) {
        new Thread(() -> {
            try {
                String tag = getTagOSM(categoria);
                String[] partes = tag.split("=");
                String chave = partes[0];
                String valor = partes[1];

                String query = "[out:json][timeout:25];\n" +
                        "(\n" +
                        "  node[\"" + chave + "\"=\"" + valor + "\"]" +
                        "(around:" + raioMetros + "," + lat + "," + lon + ");\n" +
                        "  way[\"" + chave + "\"=\"" + valor + "\"]" +
                        "(around:" + raioMetros + "," + lat + "," + lon + ");\n" +
                        ");\n" +
                        "out center 30;";

                // Usa POST com User-Agent para evitar erro 406
                RequestBody body = RequestBody.create(
                        "data=" + java.net.URLEncoder.encode(query, "UTF-8"),
                        MediaType.parse("application/x-www-form-urlencoded")
                );

                Request request = new Request.Builder()
                        .url(OVERPASS_URL)
                        .header("User-Agent", "GpsLugaresApp/1.0 (Android; educational project)")
                        .header("Accept", "application/json")
                        .post(body)
                        .build();

                Response response = client.newCall(request).execute();

                if (!response.isSuccessful()) {
                    callback.onError("Erro na API: " + response.code());
                    return;
                }

                String responseBody = response.body().string();
                List<Local> locais = parseResultado(responseBody, lat, lon, categoria);
                callback.onSuccess(locais);

            } catch (IOException e) {
                callback.onError("Sem conexão com a internet.");
            } catch (Exception e) {
                callback.onError("Erro ao processar dados: " + e.getMessage());
            }
        }).start();
    }

    private static List<Local> parseResultado(String json, double latUser, double lonUser,
                                               String categoria) throws Exception {
        List<Local> lista = new ArrayList<>();
        JSONObject root = new JSONObject(json);
        JSONArray elements = root.getJSONArray("elements");

        for (int i = 0; i < elements.length(); i++) {
            JSONObject el = elements.getJSONObject(i);

            double lat, lon;
            if (el.has("center")) {
                JSONObject center = el.getJSONObject("center");
                lat = center.getDouble("lat");
                lon = center.getDouble("lon");
            } else {
                lat = el.optDouble("lat", 0);
                lon = el.optDouble("lon", 0);
            }

            JSONObject tags = el.optJSONObject("tags");
            String nome = "Sem nome";
            if (tags != null && tags.has("name")) {
                nome = tags.getString("name");
            } else if (tags != null && tags.has("name:pt")) {
                nome = tags.getString("name:pt");
            }

            double distancia = calcularDistancia(latUser, lonUser, lat, lon);
            Local local = new Local(nome, categoria, lat, lon, distancia);
            lista.add(local);
        }

        lista.sort((a, b) -> Double.compare(a.getDistancia(), b.getDistancia()));
        return lista;
    }

    private static double calcularDistancia(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
