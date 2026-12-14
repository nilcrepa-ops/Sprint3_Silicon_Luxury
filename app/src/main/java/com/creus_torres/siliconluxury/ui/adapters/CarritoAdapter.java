package com.creus_torres.siliconluxury.ui.adapters;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.creus_torres.siliconluxury.R;
import com.creus_torres.siliconluxury.model.ItemCarrito;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.CarritoViewHolder> {

    public interface OnCarritoClickListener {
        void onQuantityChange(ItemCarrito item, int nuevaCantidad);
        void onDeleteItem(ItemCarrito item);
    }

    private List<ItemCarrito> items = new ArrayList<>();
    private final OnCarritoClickListener listener;

    public CarritoAdapter(OnCarritoClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<ItemCarrito> nuevosItems) {
        this.items = nuevosItems != null ? nuevosItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CarritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_carrito, parent, false);
        return new CarritoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CarritoViewHolder holder, int position) {
        ItemCarrito item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class CarritoViewHolder extends RecyclerView.ViewHolder {

        private final ImageView ivItem;
        private final TextView tvNombre;
        private final TextView tvPrecioUnitario;
        private final TextView tvCantidad;
        private final TextView tvSubtotal;
        private final ImageButton btnDecrementar;
        private final ImageButton btnIncrementar;
        private final ImageButton btnEliminar;

        public CarritoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivItem = itemView.findViewById(R.id.iv_item_carrito);
            tvNombre = itemView.findViewById(R.id.tv_nombre_item_carrito);
            tvPrecioUnitario = itemView.findViewById(R.id.tv_precio_unitario_carrito);
            tvCantidad = itemView.findViewById(R.id.tv_cantidad_item_carrito);
            tvSubtotal = itemView.findViewById(R.id.tv_subtotal_item_carrito);
            btnDecrementar = itemView.findViewById(R.id.btn_decrementar_item_carrito);
            btnIncrementar = itemView.findViewById(R.id.btn_incrementar_item_carrito);
            btnEliminar = itemView.findViewById(R.id.btn_eliminar_item_carrito);
        }

        public void bind(ItemCarrito item) {
            Context context = itemView.getContext();

            tvNombre.setText(item.getNombre());
            tvCantidad.setText(String.valueOf(item.getCantidad()));

            String precioStr = String.format(Locale.GERMANY, "%,.2f €", item.getPrecio());
            tvPrecioUnitario.setText(context.getString(R.string.unit_price_format, precioStr));

            String subtotalStr = String.format(Locale.GERMANY, "%,.2f €", item.getSubtotal());
            tvSubtotal.setText(subtotalStr);

            if (!TextUtils.isEmpty(item.getImagenUrl())) {
                Glide.with(context)
                        .load(item.getImagenUrl())
                        .placeholder(R.drawable.ic_image_placeholder)
                        .error(R.drawable.ic_image_placeholder)
                        .centerCrop()
                        .into(ivItem);
            } else {
                ivItem.setImageResource(R.drawable.ic_image_placeholder);
            }

            btnDecrementar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onQuantityChange(item, item.getCantidad() - 1);
                }
            });

            btnIncrementar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onQuantityChange(item, item.getCantidad() + 1);
                }
            });

            btnEliminar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteItem(item);
                }
            });
        }
    }
}
