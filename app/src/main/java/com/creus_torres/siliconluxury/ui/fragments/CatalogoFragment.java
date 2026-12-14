package com.creus_torres.siliconluxury.ui.fragments;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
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
import com.creus_torres.siliconluxury.model.RespuestaProductos;
import com.creus_torres.siliconluxury.network.RetrofitClient;
import com.creus_torres.siliconluxury.ui.adapters.ProductoAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CatalogoFragment extends Fragment implements
        ProductoAdapter.OnProductoClickListener,
        DetalleProductoBottomSheetDialog.OnDetalleProductoListener {

    private static final long SEARCH_DEBOUNCE_MS = 350L;

    private EditText etBuscar;
    private ImageButton btnLimpiarBusqueda;
    private ImageButton btnRefrescar;
    private ChipGroup chipGroupCategorias;
    private RecyclerView rvProductos;
    private ProgressBar pbLoading;
    private View layoutEmpty;
    private TextView tvEmptyTitle;
    private TextView tvEmptySubtitle;
    private MaterialButton btnEmptyAction;

    private ProductoAdapter adapter;
    private LocalDao localDao;

    private String categoriaSeleccionada = null; // null = Todas
    private String textoBusqueda = "";
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingSearchRunnable;
    private Call<RespuestaProductos> currentCall;

    public CatalogoFragment() {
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

        etBuscar = view.findViewById(R.id.et_buscar_productos);
        btnLimpiarBusqueda = view.findViewById(R.id.btn_limpiar_busqueda);
        btnRefrescar = view.findViewById(R.id.btn_refrescar_catalogo);
        chipGroupCategorias = view.findViewById(R.id.chip_group_categorias);
        rvProductos = view.findViewById(R.id.rv_productos);
        pbLoading = view.findViewById(R.id.pb_loading_catalogo);
        layoutEmpty = view.findViewById(R.id.layout_empty_catalogo);
        tvEmptyTitle = view.findViewById(R.id.tv_empty_catalogo_title);
        tvEmptySubtitle = view.findViewById(R.id.tv_empty_catalogo_subtitle);
        btnEmptyAction = view.findViewById(R.id.btn_accion_empty_catalogo);

        setupRecyclerView();
        setupSearchBar();
        setupChipGroup();
        btnRefrescar.setOnClickListener(v -> cargarProductos());

        cargarProductos();
    }

    @Override
    public void onResume() {
        super.onResume();
        refrescarFavoritos();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (pendingSearchRunnable != null) {
            searchHandler.removeCallbacks(pendingSearchRunnable);
        }
        if (currentCall != null) {
            currentCall.cancel();
        }
    }

    public void refrescarFavoritos() {
        if (localDao != null && adapter != null) {
            Set<Integer> favs = localDao.obtenerIdsFavoritos();
            adapter.setFavoritosIds(favs);
        }
    }

    private void setupRecyclerView() {
        adapter = new ProductoAdapter(this);
        rvProductos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvProductos.setAdapter(adapter);
    }

    private void setupSearchBar() {
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String nuevoTexto = s != null ? s.toString().trim() : "";
                btnLimpiarBusqueda.setVisibility(TextUtils.isEmpty(nuevoTexto) ? View.GONE : View.VISIBLE);

                if (pendingSearchRunnable != null) {
                    searchHandler.removeCallbacks(pendingSearchRunnable);
                }

                if (!nuevoTexto.equals(textoBusqueda)) {
                    textoBusqueda = nuevoTexto;
                    pendingSearchRunnable = CatalogoFragment.this::cargarProductos;
                    searchHandler.postDelayed(pendingSearchRunnable, SEARCH_DEBOUNCE_MS);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        etBuscar.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                if (pendingSearchRunnable != null) {
                    searchHandler.removeCallbacks(pendingSearchRunnable);
                }
                textoBusqueda = etBuscar.getText() != null ? etBuscar.getText().toString().trim() : "";
                ocultarTeclado(v);
                cargarProductos();
                return true;
            }
            return false;
        });

        btnLimpiarBusqueda.setOnClickListener(v -> {
            etBuscar.setText("");
            ocultarTeclado(etBuscar);
        });
    }

    private void ocultarTeclado(View view) {
        if (!isAdded()) return;
        InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
        view.clearFocus();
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
        if (!isAdded()) return;

        if (currentCall != null) {
            currentCall.cancel();
        }

        pbLoading.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);

        String catParam = TextUtils.isEmpty(categoriaSeleccionada) ? null : categoriaSeleccionada;
        String qParam = TextUtils.isEmpty(textoBusqueda) ? null : textoBusqueda;

        currentCall = RetrofitClient.getApiService().getProductos(catParam, qParam);
        currentCall.enqueue(new Callback<RespuestaProductos>() {
            @Override
            public void onResponse(@NonNull Call<RespuestaProductos> call, @NonNull Response<RespuestaProductos> response) {
                if (!isAdded()) return;
                pbLoading.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    RespuestaProductos resp = response.body();
                    List<Producto> lista = resp.getProductos();
                    if (lista == null) {
                        lista = new ArrayList<>();
                    }
                    adapter.setProductos(lista);
                    refrescarFavoritos();

                    if (lista.isEmpty()) {
                        mostrarEstadoVacio();
                    } else {
                        layoutEmpty.setVisibility(View.GONE);
                        rvProductos.setVisibility(View.VISIBLE);
                    }
                } else {
                    mostrarEstadoError();
                }
            }

            @Override
            public void onFailure(@NonNull Call<RespuestaProductos> call, @NonNull Throwable t) {
                if (call.isCanceled() || !isAdded()) return;
                pbLoading.setVisibility(View.GONE);
                mostrarEstadoError();
            }
        });
    }

    private void mostrarEstadoVacio() {
        rvProductos.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.VISIBLE);
        tvEmptyTitle.setText(R.string.empty_catalogo_title);
        tvEmptySubtitle.setText(R.string.empty_catalogo_subtitle);

        if (!TextUtils.isEmpty(textoBusqueda) || !TextUtils.isEmpty(categoriaSeleccionada)) {
            btnEmptyAction.setText(R.string.btn_limpiar_busqueda);
            btnEmptyAction.setVisibility(View.VISIBLE);
            btnEmptyAction.setOnClickListener(v -> {
                etBuscar.setText("");
                chipGroupCategorias.check(R.id.chip_todas);
            });
        } else {
            btnEmptyAction.setText(R.string.btn_reintentar);
            btnEmptyAction.setVisibility(View.VISIBLE);
            btnEmptyAction.setOnClickListener(v -> cargarProductos());
        }
    }

    private void mostrarEstadoError() {
        if (!isAdded()) return;
        mostrarFeedback(getString(R.string.toast_fetch_error));
        if (adapter.getItemCount() == 0) {
            rvProductos.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
            tvEmptyTitle.setText(R.string.toast_fetch_error);
            tvEmptySubtitle.setText(R.string.error_catalogo_subtitle);
            btnEmptyAction.setText(R.string.btn_reintentar);
            btnEmptyAction.setVisibility(View.VISIBLE);
            btnEmptyAction.setOnClickListener(v -> cargarProductos());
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
    public void onProductoClick(Producto producto) {
        if (producto == null || !isAdded()) return;
        boolean esFav = localDao != null && localDao.esFavorito(producto.getId());
        DetalleProductoBottomSheetDialog dialog = DetalleProductoBottomSheetDialog.newInstance(producto, esFav);
        dialog.setListener(this);
        dialog.show(getChildFragmentManager(), "DetalleProductoDialog");
    }

    @Override
    public void onAddToCart(Producto producto, int cantidad) {
        if (producto == null || cantidad <= 0) return;

        localDao.agregarOActualizarCarrito(producto, cantidad);
        mostrarFeedback(getString(R.string.toast_added_to_cart, producto.getNombre(), cantidad));

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).actualizarBadgeCarrito();
        }
    }

    @Override
    public void onFavoriteToggle(Producto producto) {
        if (producto == null) return;

        boolean ahoraEsFav = localDao.toggleFavorito(producto);
        refrescarFavoritos();

        String msg = ahoraEsFav ? getString(R.string.toast_added_to_fav) : getString(R.string.toast_removed_from_fav);
        mostrarFeedback(msg);
    }

    @Override
    public void onDetalleAddToCart(Producto producto, int cantidad) {
        onAddToCart(producto, cantidad);
    }

    @Override
    public void onDetalleToggleFavorite(Producto producto) {
        onFavoriteToggle(producto);
    }
}
