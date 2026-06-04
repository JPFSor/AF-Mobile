package com.example.gpslugares.models;

public class Local {
    private String id;
    private String nome;
    private String categoria;       // categoria da API (pharmacy, hospital, etc.)
    private String finalidade;      // categoria do usuário (saúde, lazer, etc.)
    private double latitude;
    private double longitude;
    private String observacao;
    private double distancia;       // em metros

    public Local() {}

    public Local(String nome, String categoria, double latitude, double longitude, double distancia) {
        this.nome = nome;
        this.categoria = categoria;
        this.latitude = latitude;
        this.longitude = longitude;
        this.distancia = distancia;
        this.observacao = "";
        this.finalidade = "";
    }

    // Getters e Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getFinalidade() { return finalidade; }
    public void setFinalidade(String finalidade) { this.finalidade = finalidade; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }

    public double getDistancia() { return distancia; }
    public void setDistancia(double distancia) { this.distancia = distancia; }

    public String getDistanciaFormatada() {
        if (distancia < 1000) {
            return String.format("%.0f m", distancia);
        } else {
            return String.format("%.1f km", distancia / 1000);
        }
    }

    public String getCoordenadas() {
        return String.format("%.5f, %.5f", latitude, longitude);
    }
}
