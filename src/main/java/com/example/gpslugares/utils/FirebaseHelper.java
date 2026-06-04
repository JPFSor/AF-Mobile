package com.example.gpslugares.utils;

import com.example.gpslugares.models.Local;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseHelper {

    private static final String COLECAO = "locais_salvos";
    private final FirebaseFirestore db;

    public FirebaseHelper() {
        db = FirebaseFirestore.getInstance();
    }

    public interface Callback {
        void onSucesso();
        void onErro(String mensagem);
    }

    public interface ListaCallback {
        void onSucesso(List<Local> locais);
        void onErro(String mensagem);
    }

    public void salvarLocal(Local local, Callback callback) {
        Map<String, Object> dados = localParaMap(local);

        db.collection(COLECAO)
                .add(dados)
                .addOnSuccessListener(ref -> callback.onSucesso())
                .addOnFailureListener(e -> callback.onErro("Erro ao salvar: " + e.getMessage()));
    }

    public void listarLocais(ListaCallback callback) {
        db.collection(COLECAO)
                .orderBy("nome")
                .get()
                .addOnSuccessListener(query -> {
                    List<Local> lista = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        Local local = documentoParaLocal(doc);
                        lista.add(local);
                    }
                    callback.onSucesso(lista);
                })
                .addOnFailureListener(e -> callback.onErro("Erro ao buscar dados: " + e.getMessage()));
    }

    public void atualizarLocal(Local local, Callback callback) {
        if (local.getId() == null) {
            callback.onErro("ID não encontrado.");
            return;
        }
        Map<String, Object> dados = localParaMap(local);
        db.collection(COLECAO).document(local.getId())
                .set(dados)
                .addOnSuccessListener(v -> callback.onSucesso())
                .addOnFailureListener(e -> callback.onErro("Erro ao atualizar: " + e.getMessage()));
    }

    public void excluirLocal(String id, Callback callback) {
        db.collection(COLECAO).document(id)
                .delete()
                .addOnSuccessListener(v -> callback.onSucesso())
                .addOnFailureListener(e -> callback.onErro("Erro ao excluir: " + e.getMessage()));
    }

    // Converte Local para Map (Firestore)
    private Map<String, Object> localParaMap(Local local) {
        Map<String, Object> dados = new HashMap<>();
        dados.put("nome", local.getNome());
        dados.put("categoria", local.getCategoria());
        dados.put("finalidade", local.getFinalidade());
        dados.put("latitude", local.getLatitude());
        dados.put("longitude", local.getLongitude());
        dados.put("observacao", local.getObservacao());
        dados.put("distancia", local.getDistancia());
        return dados;
    }

    // Converte documento Firestore para Local
    private Local documentoParaLocal(DocumentSnapshot doc) {
        Local local = new Local();
        local.setId(doc.getId());
        local.setNome(doc.getString("nome") != null ? doc.getString("nome") : "");
        local.setCategoria(doc.getString("categoria") != null ? doc.getString("categoria") : "");
        local.setFinalidade(doc.getString("finalidade") != null ? doc.getString("finalidade") : "");
        local.setObservacao(doc.getString("observacao") != null ? doc.getString("observacao") : "");
        Double lat = doc.getDouble("latitude");
        Double lon = doc.getDouble("longitude");
        Double dist = doc.getDouble("distancia");
        local.setLatitude(lat != null ? lat : 0);
        local.setLongitude(lon != null ? lon : 0);
        local.setDistancia(dist != null ? dist : 0);
        return local;
    }
}
