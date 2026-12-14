package cl.duoc.gestordepasteleria.repository;

import cl.duoc.gestordepasteleria.dao.PersistenciaException;
import cl.duoc.gestordepasteleria.dao.ProductoPedidoDAO;
import cl.duoc.gestordepasteleria.model.Pedido;

import java.util.List;

public class PedidoRepository {

    private final ProductoPedidoDAO dao;

    public PedidoRepository(ProductoPedidoDAO dao) {
        this.dao = dao;
    }

    public Pedido guardar(Pedido pedido) throws PersistenciaException {
        if (pedido == null) {
            throw new PersistenciaException("El pedido es obligatorio.");
        }
        pedido.recalcularTotal();
        return dao.crearPedido(pedido);
    }

    public List<Pedido> obtenerTodos() throws PersistenciaException {
        return dao.listarPedidosConDetalle();
    }

    public void cambiarEstado(int pedidoId, String estado) throws PersistenciaException {
        dao.actualizarEstadoPedido(pedidoId, estado);
    }

    public void eliminar(int pedidoId) throws PersistenciaException {
        dao.eliminarPedido(pedidoId);
    }
}