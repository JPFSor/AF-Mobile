package com.example.gpslugares.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gpslugares.R;
import com.example.gpslugares.adapters.LocalSalvoAdapter;
import com.example.gpslugares.models.Local;
import com.example.gpslugares.utils.FirebaseHelper;

import java.util.ArrayList;
import java.util.List;

public class LugaresSalvosActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvVazio;
    private LocalSalvoAdapter adapter;
    private List<Local> listaLocais = new ArrayList<>();
    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lugares_salvos);

        firebaseHelper = new FirebaseHelper();
        recyclerView   = findViewById(R.id.recyclerViewSalvos);
        progressBar    = findViewById(R.id.progressBarSalvos);
        tvVazio        = findViewById(R.id.tvVazio);

        adapter = new LocalSalvoAdapter(listaLocais,
                this::onClickLocal,
                this::onLongClickLocal);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        carregarLocais();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarLocais();
    }

    private void carregarLocais() {
        progressBar.setVisibility(View.VISIBLE);
        tvVazio.setVisibility(View.GONE);

        firebaseHelper.listarLocais(new FirebaseHelper.ListaCallback() {
            @Override
            public void onSucesso(List<Local> locais) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    listaLocais.clear();
                    listaLocais.addAll(locais);
                    adapter.notifyDataSetChanged();
                    tvVazio.setVisibility(listaLocais.isEmpty() ? View.VISIBLE : View.GONE);
                });
            }

            @Override
            public void onErro(String mensagem) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(LugaresSalvosActivity.this, mensagem, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    // Clique curto -> abrir detalhes/edição
    private void onClickLocal(Local local) {
        Intent intent = new Intent(this, DetalhesLocalActivity.class);
        intent.putExtra("id", local.getId());
        intent.putExtra("nome", local.getNome());
        intent.putExtra("categoria", local.getCategoria());
        intent.putExtra("finalidade", local.getFinalidade());
        intent.putExtra("latitude", local.getLatitude());
        intent.putExtra("longitude", local.getLongitude());
        intent.putExtra("observacao", local.getObservacao());
        intent.putExtra("distancia", local.getDistancia());
        startActivity(intent);
    }

    // Clique longo -> confirmar exclusão
    private void onLongClickLocal(Local local) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir local")
                .setMessage("Deseja excluir \"" + local.getNome() + "\"?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    firebaseHelper.excluirLocal(local.getId(), new FirebaseHelper.Callback() {
                        @Override
                        public void onSucesso() {
                            runOnUiThread(() -> {
                                Toast.makeText(LugaresSalvosActivity.this,
                                        "Local excluído.", Toast.LENGTH_SHORT).show();
                                carregarLocais();
                            });
                        }
                        @Override
                        public void onErro(String mensagem) {
                            runOnUiThread(() ->
                                    Toast.makeText(LugaresSalvosActivity.this,
                                            mensagem, Toast.LENGTH_SHORT).show());
                        }
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
