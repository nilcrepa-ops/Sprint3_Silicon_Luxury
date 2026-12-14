package com.creus_torres.siliconluxury.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.creus_torres.siliconluxury.R;
import com.creus_torres.siliconluxury.model.LineaPedido;
import com.creus_torres.siliconluxury.model.Pedido;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PedidoAdapter extends RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder> {

    public interface OnPedidoClickListener {
        void onPedidoClick(Pedido pedido);
    }

    private List<Pedido> pedidos = new ArrayList<>();
    private final OnPedidoClickListener listener;

    public PedidoAdapter(OnPedidoClickListener listener) {
        this.listener = listener;
    }

    public void setPedidos(List<Pedido> nuevosPedidos) {
        this.pedidos = nuevosPedidos != null ? nuevosPedidos : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pedido, parent, false);
        return new PedidoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder holder, int position) {
        Pedido pedido = pedidos.get(position);
        holder.bind(pedido);
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    class PedidoViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvIdPedido;
        private final TextView tvFechaPedido;
        private final TextView tvClientePedido;
        private final TextView tvArticulosCount;
        private final TextView tvTotalPedido;

        public PedidoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIdPedido = itemView.findViewById(R.id.tv_id_pedido);
            tvFechaPedido = itemView.findViewById(R.id.tv_fecha_pedido);
            tvClientePedido = itemView.findViewById(R.id.tv_cliente_pedido);
            tvArticulosCount = itemView.findViewById(R.id.tv_articulos_count);
            tvTotalPedido = itemView.findViewById(R.id.tv_total_pedido);
        }

        public void bind(Pedido pedido) {
            Context context = itemView.getContext();

            tvIdPedido.setText(context.getString(R.string.order_id_format, pedido.getId()));
            tvFechaPedido.setText(pedido.getFechaPedido() != null ? pedido.getFechaPedido() : "");
            tvClientePedido.setText(pedido.getClienteNombre() != null ? pedido.getClienteNombre() : "");

            int totalArticulos = 0;
            if (pedido.getLineas() != null) {
                for (LineaPedido l : pedido.getLineas()) {
                    totalArticulos += l.getCantidad();
                }
            }
            tvArticulosCount.setText(context.getString(R.string.order_items_count, totalArticulos));

            String totalFormateado = String.format(Locale.GERMANY, "%,.2f €", pedido.getTotal());
            tvTotalPedido.setText(totalFormateado);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPedidoClick(pedido);
                }
            });
        }
    }
}
