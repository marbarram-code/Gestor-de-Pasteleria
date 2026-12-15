package cl.duoc.gestordepasteleria.repository;

import cl.duoc.gestordepasteleria.dao.PersistenciaException;
import cl.duoc.gestordepasteleria.dao.ProductoPedidoDAO;
import cl.duoc.gestordepasteleria.model.ProductoPedido;

import java.util.List;

public class PedidoRepository {

    private final ProductoPedidoDAO dao;

    public PedidoRepository(ProductoPedidoDAO dao) {
        this.dao = dao;
    }

    public void registrar(ProductoPedido producto) throws PersistenciaException {
        if (producto == null) {
            throw new PersistenciaException("El producto es obligatorio.");
        }
        dao.registrar(producto);
    }

    public void actualizar(ProductoPedido producto) throws PersistenciaException {
        if (producto == null || producto.getId() <= 0) {
            throw new PersistenciaException("El producto a actualizar no es válido.");
        }
        dao.actualizar(producto);
    }

    public void eliminar(int id) throws PersistenciaException {
        dao.eliminar(id);
    }

    public List<ProductoPedido> obtenerTodos() throws PersistenciaException {
        return dao.listarTodos();
    }
}