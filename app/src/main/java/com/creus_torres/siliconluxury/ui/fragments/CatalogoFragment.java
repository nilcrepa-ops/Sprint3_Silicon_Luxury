package com.creus_torres.siliconluxury.ui.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.creus_torres.siliconluxury.MainActivity;
import com.creus_torres.siliconluxury.R;
import com.creus_torres.siliconluxury.database.LocalDao;
import com.creus_torres.siliconluxury.model.Producto;
import com.creus_torres.siliconluxury.model.RespuestaProductos;
import com.creus_torres.siliconluxury.network.RetrofitClient;
import com.creus_torres.siliconluxury.ui.adapters.ProductoAdapter;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CatalogoFragment extends Fragment implements ProductoAdapter.OnProductoClickListener {

    private SearchView searchView;
    private ChipGroup chipGroupCategorias;
    private RecyclerView rvProductos;
    private ProgressBar pbLoading;
    private View layoutEmpty;

    private ProductoAdapter adapter;
    private LocalDao localDao;

    private String categoriaSeleccionada = null; // null = Todas
    private String textoBusqueda = "";

    public CatalogoFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_catalogo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        localDao = new LocalDao(requireContext());

        searchView = view.findViewById(R.id.search_view_productos);
        chipGroupCategorias = view.findViewById(R.id.chip_group_categorias);
        rvProductos = view.findViewById(R.id.rv_productos);
        pbLoading = view.findViewById(R.id.pb_loading_catalogo);
        layoutEmpty = view.findViewById(R.id.layout_empty_catalogo);

        setupRecyclerView();
        setupSearchView();
        setupChipGroup();

        cargarProductos();
    }

    @Override
    public void onResume() {
        super.onResume();
        actualizarFavoritos();
    }

    private void setupRecyclerView() {
        adapter = new ProductoAdapter(this);
        rvProductos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvProductos.setAdapter(adapter);
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                textoBusqueda = query != null ? query.trim() : "";
                cargarProductos();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                textoBusqueda = newText != null ? newText.trim() : "";
                cargarProductos();
                return true;
            }
        });
    }

    private void setupChipGroup() {
        chipGroupCategorias.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                categoriaSeleccionada = null;
            } else {
                int checkedId = checkedIds.get(0);
                Chip chip = group.findViewById(checkedId);
                if (chip != null) {
                    if (checkedId == R.id.chip_todas) {
                        categoriaSeleccionada = null;
                    } else {
                        categoriaSeleccionada = chip.getText().toString();
                    }
                }
            }
            cargarProductos();
        });
    }

    private void cargarProductos() {
        if (pbLoading != null) {
            pbLoading.setVisibility(View.VISIBLE);
        }
        if (layoutEmpty != null) {
            layoutEmpty.setVisibility(View.GONE);
        }

        String catParam = TextUtils.isEmpty(categoriaSeleccionada) ? null : categoriaSeleccionada;
        String qParam = TextUtils.isEmpty(textoBusqueda) ? null : textoBusqueda;

        RetrofitClient.getApiService().getProductos(catParam, qParam).enqueue(new Callback<RespuestaProductos>() {
            @Override
            public void onResponse(@NonNull Call<RespuestaProductos> call, @NonNull Response<RespuestaProductos> response) {
                if (pbLoading != null) {
                    pbLoading.setVisibility(View.GONE);
                }

                if (response.isSuccessful() && response.body() != null) {
                    RespuestaProductos resp = response.body();
                    List<Producto> lista = resp.getProductos();
                    if (lista == null) {
                        lista = new ArrayList<>();
                    }
                    adapter.setProductos(lista);
                    actualizarFavoritos();

                    if (lista.isEmpty()) {
                        if (layoutEmpty != null) layoutEmpty.setVisibility(View.VISIBLE);
                    } else {
                        if (layoutEmpty != null) layoutEmpty.setVisibility(View.GONE);
                    }
                } else {
                    mostrarError();
                }
            }

            @Override
            public void onFailure(@NonNull Call<RespuestaProductos> call, @NonNull Throwable t) {
                if (pbLoading != null) {
                    pbLoading.setVisibility(View.GONE);
                }
                mostrarError();
            }
        });
    }

    private void actualizarFavoritos() {
        if (localDao != null && adapter != null) {
            Set<Integer> favs = localDao.obtenerIdsFavoritos();
            adapter.setFavoritosIds(favs);
        }
    }

    private void mostrarError() {
        if (isAdded()) {
            Toast.makeText(requireContext(), R.string.toast_fetch_error, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onAddToCart(Producto producto, int cantidad) {
        if (producto == null || cantidad <= 0) return;

        localDao.agregarOActualizarCarrito(producto, cantidad);
        Toast.makeText(requireContext(),
                getString(R.string.toast_added_to_cart, producto.getNombre(), cantidad),
                Toast.LENGTH_SHORT).show();

        // Actualizar Badge en MainActivity
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).actualizarBadgeCarrito();
        }
    }

    @Override
    public void onFavoriteToggle(Producto producto) {
        if (producto == null) return;

        boolean ahoraEsFav = localDao.toggleFavorito(producto);
        actualizarFavoritos();

        String msg = ahoraEsFav ? getString(R.string.toast_added_to_fav) : getString(R.string.toast_removed_from_fav);
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
    }
}
