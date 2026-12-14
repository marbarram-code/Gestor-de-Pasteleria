package cl.duoc.gestordepasteleria.dao;

import cl.duoc.gestordepasteleria.model.Pedido;
import java.util.List;

public interface ProductoPedidoDAO {

    Pedido crearPedido(Pedido pedido) throws PersistenciaException;

    List<Pedido> listarPedidosConDetalle() throws PersistenciaException;

    void actualizarEstadoPedido(int pedidoId, String nuevoEstado) throws PersistenciaException;

    void eliminarPedido(int pedidoId) throws PersistenciaException;
}