package com.example.gpslugares.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.gpslugares.R;
import com.example.gpslugares.utils.NominatimHelper;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

public class MainActivity extends AppCompatActivity {

    private static final int PERM_LOCATION = 1001;

    private FusedLocationProviderClient fusedLocationClient;
    private TextView tvLocalizacao, tvEndereco, tvStatus;
    private Button btnObterLocal, btnBuscar, btnSalvos;

    private double latitudeAtual = 0;
    private double longitudeAtual = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        tvLocalizacao = findViewById(R.id.tvLocalizacao);
        tvEndereco    = findViewById(R.id.tvEndereco);
        tvStatus      = findViewById(R.id.tvStatus);
        btnObterLocal = findViewById(R.id.btnObterLocalizacao);
        btnBuscar     = findViewById(R.id.btnBuscarLugares);
        btnSalvos     = findViewById(R.id.btnLugaresSalvos);

        btnBuscar.setEnabled(false);

        btnObterLocal.setOnClickListener(v -> verificarPermissaoEObterLocal());

        btnBuscar.setOnClickListener(v -> {
            Intent intent = new Intent(this, BuscarLugaresActivity.class);
            intent.putExtra("latitude", latitudeAtual);
            intent.putExtra("longitude", longitudeAtual);
            startActivity(intent);
        });

        btnSalvos.setOnClickListener(v ->
                startActivity(new Intent(this, LugaresSalvosActivity.class)));
    }

    private void verificarPermissaoEObterLocal() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            obterLocalizacao();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION},
                    PERM_LOCATION);
        }
    }

    private void obterLocalizacao() {
        tvStatus.setText("Obtendo localização...");
        btnObterLocal.setEnabled(false);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        CancellationTokenSource cts = new CancellationTokenSource();
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.getToken())
                .addOnSuccessListener(location -> {
                    btnObterLocal.setEnabled(true);
                    if (location != null) {
                        latitudeAtual  = location.getLatitude();
                        longitudeAtual = location.getLongitude();
                        tvLocalizacao.setText(String.format("📍 %.5f, %.5f", latitudeAtual, longitudeAtual));
                        tvStatus.setText("Localização obtida com sucesso!");
                        btnBuscar.setEnabled(true);
                        obterEnderecoReverso(latitudeAtual, longitudeAtual);
                    } else {
                        tvStatus.setText("Não foi possível obter a localização. Verifique o GPS.");
                        Toast.makeText(this, "GPS indisponível. Ative e tente novamente.", Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    btnObterLocal.setEnabled(true);
                    tvStatus.setText("Erro ao acessar localização.");
                    Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void obterEnderecoReverso(double lat, double lon) {
        tvEndereco.setText("Buscando endereço...");
        NominatimHelper.obterEndereco(lat, lon, new NominatimHelper.GeocodingCallback() {
            @Override
            public void onSuccess(String endereco) {
                runOnUiThread(() -> tvEndereco.setText("🏠 " + endereco));
            }
            @Override
            public void onError(String mensagem) {
                runOnUiThread(() -> tvEndereco.setText("Endereço não disponível"));
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERM_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                obterLocalizacao();
            } else {
                tvStatus.setText("Permissão de localização negada.");
                Toast.makeText(this,
                        "Permissão necessária para usar o app. Ative nas configurações.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }
}
