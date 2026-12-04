package com.jimenez.pasteleria.service.impl;

import com.jimenez.pasteleria.domain.DetallePedido;
import com.jimenez.pasteleria.domain.EstadoPedido;
import com.jimenez.pasteleria.domain.ItemCarrito;
import com.jimenez.pasteleria.domain.Pedido;
import com.jimenez.pasteleria.domain.Postre;
import com.jimenez.pasteleria.domain.Usuario;
import com.jimenez.pasteleria.repository.PedidoRepository;
import com.jimenez.pasteleria.repository.PostreRepository;
import com.jimenez.pasteleria.repository.UsuarioRepository;
import com.jimenez.pasteleria.service.CestaService;
import com.jimenez.pasteleria.service.PedidoService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final PostreRepository postreRepository;
    private final UsuarioRepository usuarioRepository;
    private final CestaService cestaService;

    public PedidoServiceImpl(PedidoRepository pedidoRepository, PostreRepository postreRepository,
            UsuarioRepository usuarioRepository, CestaService cestaService) {
        this.pedidoRepository = pedidoRepository;
        this.postreRepository = postreRepository;
        this.usuarioRepository = usuarioRepository;
        this.cestaService = cestaService;
    }

    @Override
    @Transactional
    public Integer crear(List<ItemCarrito> items, String nombreUsuario) {
        if (items == null || items.isEmpty()) {
            throw new IllegalStateException("El carrito está vacío.");
        }
        Usuario usuario = usuarioRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new IllegalArgumentException("El usuario no existe."));

        BigDecimal subtotal = cestaService.calcularSubtotal(items);
        BigDecimal impuesto = cestaService.calcularImpuesto(subtotal);
        BigDecimal envio = cestaService.calcularEnvio(items);

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setSubtotal(subtotal);
        pedido.setImpuesto(impuesto);
        pedido.setEnvio(envio);
        pedido.setTotal(subtotal.add(impuesto).add(envio));
        pedido.setEstado(EstadoPedido.Activo);

        for (ItemCarrito item : items) {
            Postre postre = postreRepository.findById(item.getIdPostre())
                    .orElseThrow(() -> new IllegalArgumentException("El postre no existe."));
            if (item.getCantidad() > postre.getExistencias()) {
                throw new IllegalStateException("No hay existencias suficientes de " + postre.getNombre()
                        + ". Disponibles: " + postre.getExistencias() + ".");
            }

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setPostre(postre);
            detalle.setPrecioHistorico(item.getPrecioUnitario());
            detalle.setCantidad(item.getCantidad());
            pedido.getDetalles().add(detalle);

            postre.setExistencias(postre.getExistencias() - item.getCantidad());
            postreRepository.save(postre);
        }

        return pedidoRepository.save(pedido).getIdPedido();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> listarDelUsuario(String nombreUsuario) {
        return pedidoRepository.findByUsuarioNombreUsuarioOrderByFechaDesc(nombreUsuario);
    }

    @Override
    @Transactional(readOnly = true)
    public Pedido buscarDelUsuario(Integer idPedido, String nombreUsuario) {
        return pedidoRepository.buscarDelUsuarioConDetalle(idPedido, nombreUsuario)
                .orElseThrow(() -> new IllegalArgumentException("El pedido no existe."));
    }
}
