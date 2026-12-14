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
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.creus_torres.siliconluxury.R;
import com.creus_torres.siliconluxury.model.Producto;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    public interface OnProductoClickListener {
        void onProductoClick(Producto producto);
        void onAddToCart(Producto producto, int cantidad);
        void onFavoriteToggle(Producto producto);
    }

    private List<Producto> productos = new ArrayList<>();
    private Set<Integer> favoritosIds = new HashSet<>();
    private final Map<Integer, Integer> cantidadesSeleccionadas = new HashMap<>();
    private final OnProductoClickListener listener;

    public ProductoAdapter(OnProductoClickListener listener) {
        this.listener = listener;
    }

    public void setProductos(List<Producto> nuevosProductos) {
        this.productos = nuevosProductos != null ? nuevosProductos : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setFavoritosIds(Set<Integer> favoritosIds) {
        this.favoritosIds = favoritosIds != null ? favoritosIds : new HashSet<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = productos.get(position);
        holder.bind(producto);
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    class ProductoViewHolder extends RecyclerView.ViewHolder {

        private final ImageView ivProducto;
        private final TextView tvCategoria;
        private final TextView tvNombre;
        private final TextView tvStock;
        private final TextView tvPrecio;
        private final TextView tvCantidadSelector;
        private final ImageButton ibFavorito;
        private final ImageButton btnDecrementar;
        private final ImageButton btnIncrementar;
        private final MaterialButton btnAddCarrito;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProducto = itemView.findViewById(R.id.iv_producto);
            tvCategoria = itemView.findViewById(R.id.tv_categoria_producto);
            tvNombre = itemView.findViewById(R.id.tv_nombre_producto);
            tvStock = itemView.findViewById(R.id.tv_stock_producto);
            tvPrecio = itemView.findViewById(R.id.tv_precio_producto);
            tvCantidadSelector = itemView.findViewById(R.id.tv_cantidad_selector);
            ibFavorito = itemView.findViewById(R.id.ib_favorito);
            btnDecrementar = itemView.findViewById(R.id.btn_decrementar_cantidad);
            btnIncrementar = itemView.findViewById(R.id.btn_incrementar_cantidad);
            btnAddCarrito = itemView.findViewById(R.id.btn_add_carrito);
        }

        public void bind(Producto producto) {
            Context context = itemView.getContext();

            String categoria = producto.getCategoria() != null ? producto.getCategoria().toUpperCase(Locale.ROOT) : "";
            tvCategoria.setText(categoria);
            tvCategoria.setVisibility(TextUtils.isEmpty(categoria) ? View.GONE : View.VISIBLE);
            tvNombre.setText(producto.getNombre());

            int stock = producto.getStock();
            if (stock <= 0) {
                tvStock.setText(R.string.stock_out);
                tvStock.setTextColor(ContextCompat.getColor(context, R.color.accent_crimson));
                btnAddCarrito.setEnabled(false);
                btnAddCarrito.setAlpha(0.5f);
            } else if (stock <= 3) {
                tvStock.setText(context.getString(R.string.stock_low, stock));
                tvStock.setTextColor(ContextCompat.getColor(context, R.color.accent_amber));
                btnAddCarrito.setEnabled(true);
                btnAddCarrito.setAlpha(1.0f);
            } else {
                tvStock.setText(context.getString(R.string.stock_available, stock));
                tvStock.setTextColor(ContextCompat.getColor(context, R.color.accent_emerald_pcb));
                btnAddCarrito.setEnabled(true);
                btnAddCarrito.setAlpha(1.0f);
            }

            String precioFormateado = String.format(Locale.GERMANY, "%,.2f €", producto.getPrecio());
            tvPrecio.setText(precioFormateado);

            boolean esFav = favoritosIds.contains(producto.getId());
            ibFavorito.setImageResource(esFav ? R.drawable.ic_favorite_active : R.drawable.ic_favorite_inactive);
            ibFavorito.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFavoriteToggle(producto);
                }
            });

            if (!TextUtils.isEmpty(producto.getImagenUrl())) {
                Glide.with(context)
                        .load(producto.getImagenUrl())
                        .placeholder(R.drawable.ic_image_placeholder)
                        .error(R.drawable.ic_image_placeholder)
                        .centerCrop()
                        .into(ivProducto);
            } else {
                ivProducto.setImageResource(R.drawable.ic_image_placeholder);
            }

            int cantidadActual = cantidadesSeleccionadas.getOrDefault(producto.getId(), 1);
            if (stock > 0 && cantidadActual > stock) {
                cantidadActual = stock;
                cantidadesSeleccionadas.put(producto.getId(), cantidadActual);
            }
            tvCantidadSelector.setText(String.valueOf(cantidadActual));

            btnDecrementar.setOnClickListener(v -> {
                int cant = cantidadesSeleccionadas.getOrDefault(producto.getId(), 1);
                if (cant > 1) {
                    cant--;
                    cantidadesSeleccionadas.put(producto.getId(), cant);
                    tvCantidadSelector.setText(String.valueOf(cant));
                }
            });

            btnIncrementar.setOnClickListener(v -> {
                int cant = cantidadesSeleccionadas.getOrDefault(producto.getId(), 1);
                if (cant < stock) {
                    cant++;
                    cantidadesSeleccionadas.put(producto.getId(), cant);
                    tvCantidadSelector.setText(String.valueOf(cant));
                }
            });

            btnAddCarrito.setOnClickListener(v -> {
                int cant = cantidadesSeleccionadas.getOrDefault(producto.getId(), 1);
                if (listener != null) {
                    listener.onAddToCart(producto, cant);
                }
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProductoClick(producto);
                }
            });
        }
    }
}
