package com.creus_torres.siliconluxury.ui.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.creus_torres.siliconluxury.R;
import com.creus_torres.siliconluxury.model.Producto;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class DetalleProductoBottomSheetDialog extends BottomSheetDialogFragment {

    private static final String ARG_PRODUCTO = "arg_producto";
    private static final String ARG_ES_FAV = "arg_es_fav";

    public interface OnDetalleProductoListener {
        void onDetalleAddToCart(Producto producto, int cantidad);
        void onDetalleToggleFavorite(Producto producto);
    }

    private Producto producto;
    private boolean esFavorito;
    private int cantidadSeleccionada = 1;
    private OnDetalleProductoListener listener;

    public static DetalleProductoBottomSheetDialog newInstance(Producto producto, boolean esFavorito) {
        DetalleProductoBottomSheetDialog fragment = new DetalleProductoBottomSheetDialog();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PRODUCTO, producto);
        args.putBoolean(ARG_ES_FAV, esFavorito);
        fragment.setArguments(args);
        return fragment;
    }

    public void setListener(OnDetalleProductoListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_detalle_producto, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            producto = (Producto) getArguments().getSerializable(ARG_PRODUCTO);
            esFavorito = getArguments().getBoolean(ARG_ES_FAV, false);
        }

        if (producto == null) {
            dismiss();
            return;
        }

        ImageView ivProducto = view.findViewById(R.id.iv_detalle_producto);
        TextView tvCategoria = view.findViewById(R.id.tv_detalle_categoria);
        TextView tvStock = view.findViewById(R.id.tv_detalle_stock);
        ImageButton ibFavorito = view.findViewById(R.id.ib_detalle_favorito);
        TextView tvNombre = view.findViewById(R.id.tv_detalle_nombre);
        TextView tvPrecio = view.findViewById(R.id.tv_detalle_precio);
        TextView tvDescripcion = view.findViewById(R.id.tv_detalle_descripcion);
        ImageButton btnDecrementar = view.findViewById(R.id.btn_detalle_decrementar);
        ImageButton btnIncrementar = view.findViewById(R.id.btn_detalle_incrementar);
        TextView tvCantidad = view.findViewById(R.id.tv_detalle_cantidad);
        MaterialButton btnAddCarrito = view.findViewById(R.id.btn_detalle_add_carrito);

        if (!TextUtils.isEmpty(producto.getImagenUrl())) {
            Glide.with(requireContext())
                    .load(producto.getImagenUrl())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_placeholder)
                    .centerCrop()
                    .into(ivProducto);
        } else {
            ivProducto.setImageResource(R.drawable.ic_image_placeholder);
        }

        String categoria = producto.getCategoria() != null ? producto.getCategoria().toUpperCase(Locale.ROOT) : "";
        tvCategoria.setText(categoria);
        tvCategoria.setVisibility(TextUtils.isEmpty(categoria) ? View.GONE : View.VISIBLE);

        tvNombre.setText(producto.getNombre());
        tvPrecio.setText(String.format(Locale.GERMANY, "%,.2f €", producto.getPrecio()));

        String desc = !TextUtils.isEmpty(producto.getDescripcion())
                ? producto.getDescripcion().trim()
                : getString(R.string.detail_no_description);
        tvDescripcion.setText(desc);

        int stock = producto.getStock();
        if (stock <= 0) {
            tvStock.setText(R.string.stock_out);
            tvStock.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent_crimson));
            btnAddCarrito.setEnabled(false);
            btnAddCarrito.setAlpha(0.5f);
        } else if (stock <= 3) {
            tvStock.setText(getString(R.string.stock_low, stock));
            tvStock.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent_amber));
            btnAddCarrito.setEnabled(true);
        } else {
            tvStock.setText(getString(R.string.stock_available, stock));
            tvStock.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent_emerald_pcb));
            btnAddCarrito.setEnabled(true);
        }

        actualizarIconoFavorito(ibFavorito);

        ibFavorito.setOnClickListener(v -> {
            esFavorito = !esFavorito;
            actualizarIconoFavorito(ibFavorito);
            if (listener != null) {
                listener.onDetalleToggleFavorite(producto);
            } else if (getParentFragment() instanceof OnDetalleProductoListener) {
                ((OnDetalleProductoListener) getParentFragment()).onDetalleToggleFavorite(producto);
            }
        });

        tvCantidad.setText(String.valueOf(cantidadSeleccionada));

        btnDecrementar.setOnClickListener(v -> {
            if (cantidadSeleccionada > 1) {
                cantidadSeleccionada--;
                tvCantidad.setText(String.valueOf(cantidadSeleccionada));
            }
        });

        btnIncrementar.setOnClickListener(v -> {
            if (cantidadSeleccionada < stock) {
                cantidadSeleccionada++;
                tvCantidad.setText(String.valueOf(cantidadSeleccionada));
            }
        });

        btnAddCarrito.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDetalleAddToCart(producto, cantidadSeleccionada);
            } else if (getParentFragment() instanceof OnDetalleProductoListener) {
                ((OnDetalleProductoListener) getParentFragment()).onDetalleAddToCart(producto, cantidadSeleccionada);
            }
            dismiss();
        });
    }

    private void actualizarIconoFavorito(ImageButton ibFavorito) {
        ibFavorito.setImageResource(esFavorito ? R.drawable.ic_favorite_active : R.drawable.ic_favorite_inactive);
    }
}
