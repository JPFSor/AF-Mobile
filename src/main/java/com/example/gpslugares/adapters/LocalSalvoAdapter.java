package com.example.gpslugares.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gpslugares.R;
import com.example.gpslugares.models.Local;

import java.util.List;

public class LocalSalvoAdapter extends RecyclerView.Adapter<LocalSalvoAdapter.ViewHolder> {

    public interface OnClickListener { void onClick(Local local); }
    public interface OnLongClickListener { void onLongClick(Local local); }

    private final List<Local> lista;
    private final OnClickListener clickListener;
    private final OnLongClickListener longClickListener;

    public LocalSalvoAdapter(List<Local> lista,
                             OnClickListener clickListener,
                             OnLongClickListener longClickListener) {
        this.lista             = lista;
        this.clickListener     = clickListener;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_local_salvo, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Local local = lista.get(position);

        holder.tvNome.setText(local.getNome());
        holder.tvCategoria.setText("📂 " + local.getCategoria()
                + (local.getFinalidade().isEmpty() ? "" : "  |  🏷️ " + local.getFinalidade()));
        holder.tvCoordenadas.setText("🌐 " + local.getCoordenadas());
        holder.tvObservacao.setText(local.getObservacao().isEmpty()
                ? "Sem observação" : "💬 " + local.getObservacao());

        holder.itemView.setOnClickListener(v -> clickListener.onClick(local));
        holder.itemView.setOnLongClickListener(v -> {
            longClickListener.onLongClick(local);
            return true;
        });
    }

    @Override
    public int getItemCount() { return lista.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNome, tvCategoria, tvCoordenadas, tvObservacao;

        ViewHolder(View itemView) {
            super(itemView);
            tvNome        = itemView.findViewById(R.id.tvNomeSalvo);
            tvCategoria   = itemView.findViewById(R.id.tvCategoriaSalvo);
            tvCoordenadas = itemView.findViewById(R.id.tvCoordenadasSalvo);
            tvObservacao  = itemView.findViewById(R.id.tvObservacaoSalvo);
        }
    }
}
