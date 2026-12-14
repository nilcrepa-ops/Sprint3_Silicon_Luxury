package com.creus_torres.siliconluxury.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.creus_torres.siliconluxury.R;
import com.creus_torres.siliconluxury.model.LineaPedido;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LineaPedidoAdapter extends RecyclerView.Adapter<LineaPedidoAdapter.LineaViewHolder> {

    private List<LineaPedido> lineas = new ArrayList<>();

    public void setLineas(List<LineaPedido> lineas) {
        this.lineas = lineas != null ? lineas : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LineaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_detalle_linea, parent, false);
        return new LineaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LineaViewHolder holder, int position) {
        LineaPedido linea = lineas.get(position);
        holder.bind(linea);
    }

    @Override
    public int getItemCount() {
        return lineas.size();
    }

    static class LineaViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvNombre;
        private final TextView tvUnitario;
        private final TextView tvSubtotal;

        public LineaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tv_linea_nombre);
            tvUnitario = itemView.findViewById(R.id.tv_linea_unitario);
            tvSubtotal = itemView.findViewById(R.id.tv_linea_subtotal);
        }

        public void bind(LineaPedido linea) {
            String nombre = linea.getNombreProducto() != null ? linea.getNombreProducto() : ("Producto #" + linea.getProductoId());
            tvNombre.setText(nombre);

            String unitarioStr = String.format(Locale.GERMANY, "%,.2f € x%d", linea.getPrecioUnitario(), linea.getCantidad());
            tvUnitario.setText(unitarioStr);

            double subtotal = linea.getPrecioUnitario() * linea.getCantidad();
            String subtotalStr = String.format(Locale.GERMANY, "%,.2f €", subtotal);
            tvSubtotal.setText(subtotalStr);
        }
    }
}
