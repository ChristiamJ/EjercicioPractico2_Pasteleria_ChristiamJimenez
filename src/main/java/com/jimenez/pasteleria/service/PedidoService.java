package com.jimenez.pasteleria.service;

import com.jimenez.pasteleria.domain.ItemCarrito;
import com.jimenez.pasteleria.domain.Pedido;
import java.util.List;

public interface PedidoService {

    Integer crear(List<ItemCarrito> items, String nombreUsuario);

    List<Pedido> listarDelUsuario(String nombreUsuario);

    Pedido buscarDelUsuario(Integer idPedido, String nombreUsuario);
}
