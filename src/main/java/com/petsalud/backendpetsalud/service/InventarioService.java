package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.PedidoProveedorResponse;
import com.petsalud.backendpetsalud.entity.EstadoPedido;
import com.petsalud.backendpetsalud.entity.Producto;

import java.util.List;

public interface InventarioService {

    /**
     * Si el producto quedo en o bajo su stock minimo y no tiene un pedido pendiente,
     * genera automaticamente un pedido de reposicion y avisa a los administradores.
     */
    void verificarStock(Producto producto);

    List<PedidoProveedorResponse> listarPedidos(EstadoPedido estado);

    /** Marca un pedido como recibido y suma la cantidad al stock. */
    PedidoProveedorResponse recibirPedido(Long pedidoId);
}
