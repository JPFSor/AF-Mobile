package com.example.gpslugares.utils;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class NominatimHelper {

    private static final OkHttpClient client = new OkHttpClient();

    public interface GeocodingCallback {
        void onSuccess(String endereco);
        void onError(String mensagem);
    }

    public static void obterEndereco(double lat, double lon, GeocodingCallback callback) {
        new Thread(() -> {
            try {
                String url = "https://nominatim.openstreetmap.org/reverse?format=json&lat="
                        + lat + "&lon=" + lon + "&accept-language=pt-BR";

                Request request = new Request.Builder()
                        .url(url)
                        .header("User-Agent", "GpsLugaresApp/1.0")
                        .build();

                Response response = client.newCall(request).execute();
                if (!response.isSuccessful()) {
                    callback.onError("Erro ao obter endereço.");
                    return;
                }

                String body = response.body().string();
                JSONObject json = new JSONObject(body);

                String endereco = json.optString("display_name", "Endereço não encontrado");
                // Pega só parte relevante
                JSONObject addr = json.optJSONObject("address");
                if (addr != null) {
                    String rua = addr.optString("road", "");
                    String bairro = addr.optString("suburb", addr.optString("neighbourhood", ""));
                    String cidade = addr.optString("city", addr.optString("town", ""));
                    if (!rua.isEmpty()) {
                        endereco = rua;
                        if (!bairro.isEmpty()) endereco += ", " + bairro;
                        if (!cidade.isEmpty()) endereco += " - " + cidade;
                    }
                }

                callback.onSuccess(endereco);

            } catch (IOException e) {
                callback.onError("Sem conexão com a internet.");
            } catch (Exception e) {
                callback.onError("Erro ao processar endereço.");
            }
        }).start();
    }
}
