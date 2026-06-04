package com.example.gpslugares.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gpslugares.R;
import com.example.gpslugares.models.Local;
import com.example.gpslugares.utils.FirebaseHelper;

public class DetalhesLocalActivity extends AppCompatActivity {

    private TextView tvNome, tvCategoria, tvCoordenadas, tvDistancia;
    private EditText etObservacao;
    private Spinner spinnerFinalidade;
    private Button btnSalvar;

    private FirebaseHelper firebaseHelper;
    private Local local;

    private final String[] FINALIDADES = {"Saúde", "Estudo", "Lazer", "Alimentação", "Compras", "Outros"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhes_local);

        firebaseHelper = new FirebaseHelper();

        tvNome         = findViewById(R.id.tvNomeDetalhe);
        tvCategoria    = findViewById(R.id.tvCategoriaDetalhe);
        tvCoordenadas  = findViewById(R.id.tvCoordenadasDetalhe);
        tvDistancia    = findViewById(R.id.tvDistanciaDetalhe);
        etObservacao   = findViewById(R.id.etObservacaoDetalhe);
        spinnerFinalidade = findViewById(R.id.spinnerFinalidadeDetalhe);
        btnSalvar      = findViewById(R.id.btnSalvarDetalhe);

        // Carrega dados recebidos
        local = new Local();
        local.setId(getIntent().getStringExtra("id"));
        local.setNome(getIntent().getStringExtra("nome"));
        local.setCategoria(getIntent().getStringExtra("categoria"));
        local.setFinalidade(getIntent().getStringExtra("finalidade"));
        local.setLatitude(getIntent().getDoubleExtra("latitude", 0));
        local.setLongitude(getIntent().getDoubleExtra("longitude", 0));
        local.setObservacao(getIntent().getStringExtra("observacao"));
        local.setDistancia(getIntent().getDoubleExtra("distancia", 0));

        // Exibe dados
        tvNome.setText(local.getNome());
        tvCategoria.setText("Categoria: " + local.getCategoria());
        tvCoordenadas.setText("📍 " + local.getCoordenadas());
        tvDistancia.setText("Distância: " + local.getDistanciaFormatada());
        etObservacao.setText(local.getObservacao());

        // Spinner de finalidade
        ArrayAdapter<String> finAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, FINALIDADES);
        finAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFinalidade.setAdapter(finAdapter);

        // Seleciona a finalidade atual
        for (int i = 0; i < FINALIDADES.length; i++) {
            if (FINALIDADES[i].equals(local.getFinalidade())) {
                spinnerFinalidade.setSelection(i);
                break;
            }
        }

        btnSalvar.setOnClickListener(v -> salvarAlteracoes());
    }

    private void salvarAlteracoes() {
        String obs = etObservacao.getText().toString().trim();
        String finalidade = spinnerFinalidade.getSelectedItem().toString();

        local.setObservacao(obs);
        local.setFinalidade(finalidade);

        firebaseHelper.atualizarLocal(local, new FirebaseHelper.Callback() {
            @Override
            public void onSucesso() {
                runOnUiThread(() -> {
                    Toast.makeText(DetalhesLocalActivity.this,
                            "Local atualizado!", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }

            @Override
            public void onErro(String mensagem) {
                runOnUiThread(() ->
                        Toast.makeText(DetalhesLocalActivity.this,
                                mensagem, Toast.LENGTH_SHORT).show());
            }
        });
    }
}
