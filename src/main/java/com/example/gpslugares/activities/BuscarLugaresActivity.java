package com.example.gpslugares.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gpslugares.R;
import com.example.gpslugares.adapters.LocalBuscaAdapter;
import com.example.gpslugares.models.Local;
import com.example.gpslugares.utils.FirebaseHelper;
import com.example.gpslugares.utils.OverpassHelper;

import java.util.ArrayList;
import java.util.List;

public class BuscarLugaresActivity extends AppCompatActivity {

    private Spinner spinnerCategoria;
    private Button btnBuscar;
    private ProgressBar progressBar;
    private RecyclerView recyclerView;
    private TextView tvResultado;

    private double latitude, longitude;
    private LocalBuscaAdapter adapter;
    private List<Local> listaLocais = new ArrayList<>();
    private FirebaseHelper firebaseHelper;

    private final String[] CATEGORIAS = {
            "Farmácia", "Hospital", "Escola", "Restaurante", "Praça", "Mercado"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buscar_lugares);

        latitude  = getIntent().getDoubleExtra("latitude", 0);
        longitude = getIntent().getDoubleExtra("longitude", 0);
        firebaseHelper = new FirebaseHelper();

        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        btnBuscar        = findViewById(R.id.btnBuscar);
        progressBar      = findViewById(R.id.progressBar);
        recyclerView     = findViewById(R.id.recyclerViewBusca);
        tvResultado      = findViewById(R.id.tvResultado);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, CATEGORIAS);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(spinnerAdapter);

        adapter = new LocalBuscaAdapter(listaLocais, this::onSalvarLocal);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnBuscar.setOnClickListener(v -> buscarLugares());

        TextView tvCoordenadas = findViewById(R.id.tvCoordenadas);
        tvCoordenadas.setText(String.format("📍 Sua posição: %.5f, %.5f", latitude, longitude));
    }

    private void buscarLugares() {
        String categoria = spinnerCategoria.getSelectedItem().toString();
        progressBar.setVisibility(View.VISIBLE);
        btnBuscar.setEnabled(false);
        listaLocais.clear();
        adapter.notifyDataSetChanged();
        tvResultado.setText("Buscando...");

        OverpassHelper.buscarLugares(latitude, longitude, categoria, 2000,
                new OverpassHelper.OverpassCallback() {
                    @Override
                    public void onSuccess(List<Local> locais) {
                        runOnUiThread(() -> {
                            progressBar.setVisibility(View.GONE);
                            btnBuscar.setEnabled(true);
                            if (locais.isEmpty()) {
                                tvResultado.setText("Nenhum lugar encontrado na área.");
                            } else {
                                tvResultado.setText(locais.size() + " lugar(es) encontrado(s)");
                                listaLocais.addAll(locais);
                                adapter.notifyDataSetChanged();
                            }
                        });
                    }

                    @Override
                    public void onError(String mensagem) {
                        runOnUiThread(() -> {
                            progressBar.setVisibility(View.GONE);
                            btnBuscar.setEnabled(true);
                            tvResultado.setText("Erro ao buscar.");
                            Toast.makeText(BuscarLugaresActivity.this, mensagem, Toast.LENGTH_LONG).show();
                        });
                    }
                });
    }

    private void onSalvarLocal(Local local) {
        // Diálogo para observação e finalidade
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_salvar_local, null);
        EditText etObservacao = dialogView.findViewById(R.id.etObservacao);
        Spinner spinnerFinalidade = dialogView.findViewById(R.id.spinnerFinalidade);

        String[] finalidades = {"Saúde", "Estudo", "Lazer", "Alimentação", "Compras", "Outros"};
        ArrayAdapter<String> finAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, finalidades);
        finAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFinalidade.setAdapter(finAdapter);

        new AlertDialog.Builder(this)
                .setTitle("Salvar: " + local.getNome())
                .setView(dialogView)
                .setPositiveButton("Salvar", (dialog, which) -> {
                    String obs = etObservacao.getText().toString().trim();
                    String finalidade = spinnerFinalidade.getSelectedItem().toString();
                    local.setObservacao(obs);
                    local.setFinalidade(finalidade);

                    firebaseHelper.salvarLocal(local, new FirebaseHelper.Callback() {
                        @Override
                        public void onSucesso() {
                            runOnUiThread(() ->
                                    Toast.makeText(BuscarLugaresActivity.this,
                                            "Local salvo com sucesso!", Toast.LENGTH_SHORT).show());
                        }
                        @Override
                        public void onErro(String mensagem) {
                            runOnUiThread(() ->
                                    Toast.makeText(BuscarLugaresActivity.this,
                                            mensagem, Toast.LENGTH_SHORT).show());
                        }
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
