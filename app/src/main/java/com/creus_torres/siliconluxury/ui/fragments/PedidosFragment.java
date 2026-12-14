package com.creus_torres.siliconluxury.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.creus_torres.siliconluxury.R;
import com.creus_torres.siliconluxury.model.Pedido;
import com.creus_torres.siliconluxury.model.RespuestaHistorial;
import com.creus_torres.siliconluxury.network.RetrofitClient;
import com.creus_torres.siliconluxury.ui.adapters.PedidoAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PedidosFragment extends Fragment implements PedidoAdapter.OnPedidoClickListener {

    private RecyclerView rvPedidos;
    private ProgressBar pbLoading;
    private View layoutEmpty;

    private PedidoAdapter adapter;

    public PedidosFragment() {
        // Required empty public constructor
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

        setupRecyclerView();
        cargarHistorialPedidos();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarHistorialPedidos();
    }

    private void setupRecyclerView() {
        adapter = new PedidoAdapter(this);
        rvPedidos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvPedidos.setAdapter(adapter);
    }

    private void cargarHistorialPedidos() {
        if (pbLoading != null) pbLoading.setVisibility(View.VISIBLE);
        if (layoutEmpty != null) layoutEmpty.setVisibility(View.GONE);

        RetrofitClient.getApiService().getHistorial().enqueue(new Callback<RespuestaHistorial>() {
            @Override
            public void onResponse(@NonNull Call<RespuestaHistorial> call, @NonNull Response<RespuestaHistorial> response) {
                if (pbLoading != null) pbLoading.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    RespuestaHistorial resp = response.body();
                    List<Pedido> lista = resp.getPedidos();
                    if (lista == null) lista = new ArrayList<>();

                    adapter.setPedidos(lista);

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
            public void onFailure(@NonNull Call<RespuestaHistorial> call, @NonNull Throwable t) {
                if (pbLoading != null) pbLoading.setVisibility(View.GONE);
                mostrarError();
            }
        });
    }

    private void mostrarError() {
        if (isAdded()) {
            Toast.makeText(requireContext(), R.string.toast_fetch_error, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPedidoClick(Pedido pedido) {
        if (pedido == null) return;
        DetallePedidoBottomSheetDialog dialog = DetallePedidoBottomSheetDialog.newInstance(pedido);
        dialog.show(getChildFragmentManager(), "DetallePedidoDialog");
    }
}
