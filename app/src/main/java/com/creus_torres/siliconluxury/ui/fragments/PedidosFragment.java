package com.creus_torres.siliconluxury.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.creus_torres.siliconluxury.model.Pedido;
import com.creus_torres.siliconluxury.model.RespuestaHistorial;
import com.creus_torres.siliconluxury.network.RetrofitClient;
import com.creus_torres.siliconluxury.ui.adapters.PedidoAdapter;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PedidosFragment extends Fragment implements PedidoAdapter.OnPedidoClickListener {

    private RecyclerView rvPedidos;
    private ProgressBar pbLoading;
    private View layoutEmpty;
    private TextView tvEmptyTitle;
    private TextView tvEmptySubtitle;
    private MaterialButton btnEmptyAction;
    private ImageButton btnRefrescar;

    private PedidoAdapter adapter;
    private Call<RespuestaHistorial> currentCall;

    public PedidosFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pedidos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvPedidos = view.findViewById(R.id.rv_pedidos);
        pbLoading = view.findViewById(R.id.pb_loading_pedidos);
        layoutEmpty = view.findViewById(R.id.layout_empty_pedidos);
        tvEmptyTitle = view.findViewById(R.id.tv_empty_pedidos_title);
        tvEmptySubtitle = view.findViewById(R.id.tv_empty_pedidos_subtitle);
        btnEmptyAction = view.findViewById(R.id.btn_accion_empty_pedidos);
        btnRefrescar = view.findViewById(R.id.btn_refrescar_pedidos);

        setupRecyclerView();
        btnRefrescar.setOnClickListener(v -> recargarPedidos());
        recargarPedidos();
    }

    @Override
    public void onResume() {
        super.onResume();
        recargarPedidos();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (currentCall != null) {
            currentCall.cancel();
        }
    }

    private void setupRecyclerView() {
        adapter = new PedidoAdapter(this);
        rvPedidos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvPedidos.setAdapter(adapter);
    }

    public void recargarPedidos() {
        if (!isAdded()) return;

        if (currentCall != null) {
            currentCall.cancel();
        }

        pbLoading.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);

        currentCall = RetrofitClient.getApiService().getHistorial();
        currentCall.enqueue(new Callback<RespuestaHistorial>() {
            @Override
            public void onResponse(@NonNull Call<RespuestaHistorial> call, @NonNull Response<RespuestaHistorial> response) {
                if (!isAdded()) return;
                pbLoading.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    RespuestaHistorial resp = response.body();
                    List<Pedido> lista = resp.getPedidos();
                    if (lista == null) lista = new ArrayList<>();

                    adapter.setPedidos(lista);

                    if (lista.isEmpty()) {
                        mostrarEstadoVacio();
                    } else {
                        layoutEmpty.setVisibility(View.GONE);
                        rvPedidos.setVisibility(View.VISIBLE);
                    }
                } else {
                    mostrarError();
                }
            }

            @Override
            public void onFailure(@NonNull Call<RespuestaHistorial> call, @NonNull Throwable t) {
                if (call.isCanceled() || !isAdded()) return;
                pbLoading.setVisibility(View.GONE);
                mostrarError();
            }
        });
    }

    private void mostrarEstadoVacio() {
        rvPedidos.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.VISIBLE);
        tvEmptyTitle.setText(R.string.empty_pedidos_title);
        tvEmptySubtitle.setText(R.string.empty_pedidos_subtitle);
        btnEmptyAction.setText(R.string.btn_explorar_catalogo);
        btnEmptyAction.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navegarACatalogo();
            }
        });
    }

    private void mostrarError() {
        if (!isAdded()) return;
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).mostrarSnackbar(getString(R.string.toast_fetch_error));
        } else {
            Toast.makeText(requireContext(), R.string.toast_fetch_error, Toast.LENGTH_SHORT).show();
        }

        if (adapter.getItemCount() == 0) {
            rvPedidos.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
            tvEmptyTitle.setText(R.string.toast_fetch_error);
            tvEmptySubtitle.setText(R.string.error_catalogo_subtitle);
            btnEmptyAction.setText(R.string.btn_reintentar);
            btnEmptyAction.setOnClickListener(v -> recargarPedidos());
        }
    }

    @Override
    public void onPedidoClick(Pedido pedido) {
        if (pedido == null || !isAdded()) return;
        DetallePedidoBottomSheetDialog dialog = DetallePedidoBottomSheetDialog.newInstance(pedido);
        dialog.show(getChildFragmentManager(), "DetallePedidoDialog");
    }
}
