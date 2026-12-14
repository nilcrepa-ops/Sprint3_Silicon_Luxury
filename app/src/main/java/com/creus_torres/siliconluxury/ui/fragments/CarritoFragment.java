package com.creus_torres.siliconluxury.ui.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.creus_torres.siliconluxury.MainActivity;
import com.creus_torres.siliconluxury.R;
import com.creus_torres.siliconluxury.database.LocalDao;
import com.creus_torres.siliconluxury.model.ItemCarrito;
import com.creus_torres.siliconluxury.model.LineaPedido;
import com.creus_torres.siliconluxury.model.PedidoRequest;
import com.creus_torres.siliconluxury.model.RespuestaPedido;
import com.creus_torres.siliconluxury.network.RetrofitClient;
import com.creus_torres.siliconluxury.ui.adapters.CarritoAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CarritoFragment extends Fragment implements CarritoAdapter.OnCarritoClickListener {

    private RecyclerView rvCarrito;
    private View layoutEmpty;
    private TextView tvBaseImponible;
    private TextView tvIvaMonto;
    private TextView tvTotalPagar;
    private MaterialButton btnTramitarPedido;

    private CarritoAdapter adapter;
    private LocalDao localDao;
    private List<ItemCarrito> itemsActuales = new ArrayList<>();

    private double totalGlobal = 0.0;

    public CarritoFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_carrito, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        localDao = new LocalDao(requireContext());

        rvCarrito = view.findViewById(R.id.rv_carrito);
        layoutEmpty = view.findViewById(R.id.layout_empty_carrito);
        tvBaseImponible = view.findViewById(R.id.tv_base_imponible);
        tvIvaMonto = view.findViewById(R.id.tv_iva_monto);
        tvTotalPagar = view.findViewById(R.id.tv_total_pagar);
        btnTramitarPedido = view.findViewById(R.id.btn_tramitar_pedido);

        setupRecyclerView();

        btnTramitarPedido.setOnClickListener(v -> mostrarDialogoConfirmacion());

        cargarCarrito();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarCarrito();
    }

    private void setupRecyclerView() {
        adapter = new CarritoAdapter(this);
        rvCarrito.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCarrito.setAdapter(adapter);
    }

    private void cargarCarrito() {
        if (localDao == null) return;

        itemsActuales = localDao.obtenerCarrito();
        adapter.setItems(itemsActuales);

        if (itemsActuales.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvCarrito.setVisibility(View.GONE);
            btnTramitarPedido.setEnabled(false);
            calcularYMostrarTotales(0.0);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            rvCarrito.setVisibility(View.VISIBLE);
            btnTramitarPedido.setEnabled(true);

            double subtotalBase = 0.0;
            for (ItemCarrito item : itemsActuales) {
                subtotalBase += item.getSubtotal();
            }
            calcularYMostrarTotales(subtotalBase);
        }

        notificarBadgeMainActivity();
    }

    private void calcularYMostrarTotales(double base) {
        double iva = base * 0.10; // IVA (10%)
        totalGlobal = base + iva;

        tvBaseImponible.setText(String.format(Locale.GERMANY, "%,.2f €", base));
        tvIvaMonto.setText(String.format(Locale.GERMANY, "%,.2f €", iva));
        tvTotalPagar.setText(String.format(Locale.GERMANY, "%,.2f €", totalGlobal));
    }

    private void notificarBadgeMainActivity() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).actualizarBadgeCarrito();
        }
    }

    @Override
    public void onQuantityChange(ItemCarrito item, int nuevaCantidad) {
        if (item == null) return;
        localDao.actualizarCantidad(item.getProductoId(), nuevaCantidad);
        cargarCarrito();
    }

    @Override
    public void onDeleteItem(ItemCarrito item) {
        if (item == null) return;
        localDao.eliminarDelCarrito(item.getProductoId());
        Toast.makeText(requireContext(), R.string.toast_removed_from_cart, Toast.LENGTH_SHORT).show();
        cargarCarrito();
    }

    private void mostrarDialogoConfirmacion() {
        if (itemsActuales.isEmpty()) {
            Toast.makeText(requireContext(), R.string.toast_cart_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_confirmar_pedido, null);
        TextInputLayout tilTitular = dialogView.findViewById(R.id.til_titular_pedido);
        TextInputEditText etTitular = dialogView.findViewById(R.id.et_titular_pedido);
        TextInputLayout tilDireccion = dialogView.findViewById(R.id.til_direccion_pedido);
        TextInputEditText etDireccion = dialogView.findViewById(R.id.et_direccion_pedido);
        MaterialButton btnCancelar = dialogView.findViewById(R.id.btn_cancelar_pedido);
        MaterialButton btnConfirmar = dialogView.findViewById(R.id.btn_confirmar_pedido);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnCancelar.setOnClickListener(v -> dialog.dismiss());

        btnConfirmar.setOnClickListener(v -> {
            String titular = etTitular.getText() != null ? etTitular.getText().toString().trim() : "";
            String direccion = etDireccion.getText() != null ? etDireccion.getText().toString().trim() : "";

            boolean valido = true;
            if (TextUtils.isEmpty(titular)) {
                tilTitular.setError(getString(R.string.error_titular_requerido));
                valido = false;
            } else {
                tilTitular.setError(null);
            }

            if (TextUtils.isEmpty(direccion)) {
                tilDireccion.setError(getString(R.string.error_direccion_requerida));
                valido = false;
            } else {
                tilDireccion.setError(null);
            }

            if (valido) {
                dialog.dismiss();
                procesarPedido(titular, direccion);
            }
        });

        dialog.show();
    }

    private void procesarPedido(String clienteNombre, String direccion) {
        List<LineaPedido> lineas = new ArrayList<>();
        for (ItemCarrito item : itemsActuales) {
            lineas.add(new LineaPedido(item.getProductoId(), item.getCantidad(), item.getPrecio()));
        }

        PedidoRequest request = new PedidoRequest(clienteNombre, direccion, totalGlobal, lineas);

        btnTramitarPedido.setEnabled(false);

        RetrofitClient.getApiService().crearPedido(request).enqueue(new Callback<RespuestaPedido>() {
            @Override
            public void onResponse(@NonNull Call<RespuestaPedido> call, @NonNull Response<RespuestaPedido> response) {
                btnTramitarPedido.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    RespuestaPedido resp = response.body();
                    if ("ok".equalsIgnoreCase(resp.getEstado()) || resp.getPedidoId() > 0) {
                        localDao.vaciarCarrito();
                        cargarCarrito();
                        Toast.makeText(requireContext(),
                                getString(R.string.toast_order_success, resp.getPedidoId()),
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(requireContext(),
                                resp.getMensaje() != null ? resp.getMensaje() : getString(R.string.toast_order_error),
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(requireContext(), R.string.toast_order_error, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<RespuestaPedido> call, @NonNull Throwable t) {
                btnTramitarPedido.setEnabled(true);
                Toast.makeText(requireContext(), R.string.toast_order_error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
