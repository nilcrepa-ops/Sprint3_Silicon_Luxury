package com.creus_torres.siliconluxury.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.creus_torres.siliconluxury.MainActivity;
import com.creus_torres.siliconluxury.R;
import com.creus_torres.siliconluxury.database.LocalDao;
import com.creus_torres.siliconluxury.model.Producto;
import com.creus_torres.siliconluxury.ui.adapters.FavoritoAdapter;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class FavoritosFragment extends Fragment implements FavoritoAdapter.OnFavoritoClickListener {

    private RecyclerView rvFavoritos;
    private View layoutEmpty;
    private TextView tvSubtitulo;
    private MaterialButton btnExplorarCatalogo;

    private FavoritoAdapter adapter;
    private LocalDao localDao;

    public FavoritosFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favoritos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        localDao = new LocalDao(requireContext());

        rvFavoritos = view.findViewById(R.id.rv_favoritos);
        layoutEmpty = view.findViewById(R.id.layout_empty_favoritos);
        tvSubtitulo = view.findViewById(R.id.tv_favoritos_subtitulo);
        btnExplorarCatalogo = view.findViewById(R.id.btn_explorar_desde_favoritos);

        btnExplorarCatalogo.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navegarACatalogo();
            }
        });

        setupRecyclerView();
        recargarFavoritos();
    }

    @Override
    public void onResume() {
        super.onResume();
        recargarFavoritos();
    }

    private void setupRecyclerView() {
        adapter = new FavoritoAdapter(this);
        rvFavoritos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvFavoritos.setAdapter(adapter);
    }

    public void recargarFavoritos() {
        if (localDao == null || !isAdded()) return;

        List<Producto> favs = localDao.obtenerFavoritos();
        adapter.setFavoritos(favs);

        if (favs.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvFavoritos.setVisibility(View.GONE);
            tvSubtitulo.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            rvFavoritos.setVisibility(View.VISIBLE);
            tvSubtitulo.setText(getString(R.string.subtitle_favoritos_count, favs.size()));
            tvSubtitulo.setVisibility(View.VISIBLE);
        }
    }

    private void mostrarFeedback(String mensaje) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).mostrarSnackbar(mensaje);
        } else if (isAdded()) {
            Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRemoveFavorite(Producto producto) {
        if (producto == null) return;

        localDao.toggleFavorito(producto);
        mostrarFeedback(getString(R.string.toast_removed_from_fav));
        recargarFavoritos();
    }

    @Override
    public void onAddToCart(Producto producto) {
        if (producto == null) return;

        localDao.agregarOActualizarCarrito(producto, 1);
        mostrarFeedback(getString(R.string.toast_added_to_cart, producto.getNombre(), 1));

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).actualizarBadgeCarrito();
        }
    }
}
