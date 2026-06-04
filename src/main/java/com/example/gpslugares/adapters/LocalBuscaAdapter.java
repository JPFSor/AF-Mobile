package com.example.gpslugares.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gpslugares.R;
import com.example.gpslugares.models.Local;

import java.util.List;

public class LocalBuscaAdapter extends RecyclerView.Adapter<LocalBuscaAdapter.ViewHolder> {

    public interface OnSalvarListener {
        void onSalvar(Local local);
    }

    private final List<Local> lista;
    private final OnSalvarListener listener;

    public LocalBuscaAdapter(List<Local> lista, OnSalvarListener listener) {
        this.lista    = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_local_busca, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Local local = lista.get(position);
        holder.tvNome.setText(local.getNome());
        holder.tvCategoria.setText("📂 " + local.getCategoria());
        holder.tvDistancia.setText("📏 " + local.getDistanciaFormatada());
        holder.tvCoordenadas.setText("🌐 " + local.getCoordenadas());
        holder.btnSalvar.setOnClickListener(v -> listener.onSalvar(local));
    }

    @Override
    public int getItemCount() { return lista.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNome, tvCategoria, tvDistancia, tvCoordenadas;
        Button btnSalvar;

        ViewHolder(View itemView) {
            super(itemView);
            tvNome        = itemView.findViewById(R.id.tvNomeBusca);
            tvCategoria   = itemView.findViewById(R.id.tvCategoriaBusca);
            tvDistancia   = itemView.findViewById(R.id.tvDistanciaBusca);
            tvCoordenadas = itemView.findViewById(R.id.tvCoordenadasBusca);
            btnSalvar     = itemView.findViewById(R.id.btnSalvarBusca);
        }
    }
}
