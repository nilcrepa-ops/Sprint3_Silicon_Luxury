package com.creus_torres.siliconluxury.ui.adapters;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.creus_torres.siliconluxury.R;
import com.creus_torres.siliconluxury.model.Producto;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FavoritoAdapter extends RecyclerView.Adapter<FavoritoAdapter.FavoritoViewHolder> {

    public interface OnFavoritoClickListener {
        void onRemoveFavorite(Producto producto);
        void onAddToCart(Producto producto);
    }

    private List<Producto> favoritos = new ArrayList<>();
    private final OnFavoritoClickListener listener;

    public FavoritoAdapter(OnFavoritoClickListener listener) {
        this.listener = listener;
    }

    public void setFavoritos(List<Producto> favoritos) {
        this.favoritos = favoritos != null ? favoritos : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FavoritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorito, parent, false);
        return new FavoritoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoritoViewHolder holder, int position) {
        Producto producto = favoritos.get(position);
        holder.bind(producto);
    }

    @Override
    public int getItemCount() {
        return favoritos.size();
    }

    class FavoritoViewHolder extends RecyclerView.ViewHolder {

        private final ImageView ivFavorito;
        private final TextView tvCategoria;
        private final TextView tvNombre;
        private final TextView tvPrecio;
        private final MaterialButton btnQuitar;
        private final MaterialButton btnAddCarrito;

        public FavoritoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivFavorito = itemView.findViewById(R.id.iv_favorito);
            tvCategoria = itemView.findViewById(R.id.tv_categoria_favorito);
            tvNombre = itemView.findViewById(R.id.tv_nombre_favorito);
            tvPrecio = itemView.findViewById(R.id.tv_precio_favorito);
            btnQuitar = itemView.findViewById(R.id.btn_quitar_favorito);
            btnAddCarrito = itemView.findViewById(R.id.btn_add_favorito_carrito);
        }

        public void bind(Producto producto) {
            Context context = itemView.getContext();

            String categoria = producto.getCategoria() != null ? producto.getCategoria().toUpperCase(Locale.ROOT) : "";
            tvCategoria.setText(categoria);
            tvCategoria.setVisibility(TextUtils.isEmpty(categoria) ? View.GONE : View.VISIBLE);
            tvNombre.setText(producto.getNombre());

            String precioFormateado = String.format(Locale.GERMANY, "%,.2f €", producto.getPrecio());
            tvPrecio.setText(precioFormateado);

            if (!TextUtils.isEmpty(producto.getImagenUrl())) {
                Glide.with(context)
                        .load(producto.getImagenUrl())
                        .placeholder(R.drawable.ic_image_placeholder)
                        .error(R.drawable.ic_image_placeholder)
                        .centerCrop()
                        .into(ivFavorito);
            } else {
                ivFavorito.setImageResource(R.drawable.ic_image_placeholder);
            }

            btnQuitar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRemoveFavorite(producto);
                }
            });

            btnAddCarrito.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddToCart(producto);
                }
            });
        }
    }
}
