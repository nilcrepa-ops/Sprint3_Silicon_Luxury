package com.creus_torres.siliconluxury.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.creus_torres.siliconluxury.R;
import com.creus_torres.siliconluxury.model.Pedido;
import com.creus_torres.siliconluxury.ui.adapters.LineaPedidoAdapter;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class DetallePedidoBottomSheetDialog extends BottomSheetDialogFragment {

    private static final String ARG_PEDIDO = "arg_pedido";

    private Pedido pedido;

    public static DetallePedidoBottomSheetDialog newInstance(Pedido pedido) {
        DetallePedidoBottomSheetDialog fragment = new DetallePedidoBottomSheetDialog();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PEDIDO, pedido);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_detalle_pedido, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            pedido = (Pedido) getArguments().getSerializable(ARG_PEDIDO);
        }

        if (pedido == null) {
            dismiss();
            return;
        }

        TextView tvIdFecha = view.findViewById(R.id.tv_detail_id_fecha);
        TextView tvDireccion = view.findViewById(R.id.tv_detail_direccion);
        TextView tvTotal = view.findViewById(R.id.tv_detail_total);
        RecyclerView rvLineas = view.findViewById(R.id.rv_lineas_detalle);
        MaterialButton btnCerrar = view.findViewById(R.id.btn_cerrar_detalle);

        String idFechaStr = getString(R.string.order_id_format, pedido.getId()) + " | " + (pedido.getFechaPedido() != null ? pedido.getFechaPedido() : "");
        tvIdFecha.setText(idFechaStr);

        String dirStr = getString(R.string.dialog_detail_shipping) + " " + (pedido.getDireccion() != null ? pedido.getDireccion() : "");
        tvDireccion.setText(dirStr);

        String totalStr = String.format(Locale.GERMANY, "%,.2f €", pedido.getTotal());
        tvTotal.setText(totalStr);

        LineaPedidoAdapter adapter = new LineaPedidoAdapter();
        rvLineas.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvLineas.setAdapter(adapter);
        adapter.setLineas(pedido.getLineas());

        btnCerrar.setOnClickListener(v -> dismiss());
    }
}
