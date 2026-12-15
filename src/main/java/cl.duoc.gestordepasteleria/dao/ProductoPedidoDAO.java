package cl.duoc.gestordepasteleria.dao;

import cl.duoc.gestordepasteleria.model.ProductoPedido;

import java.util.List;

public interface ProductoPedidoDAO {

    void registrar(ProductoPedido producto) throws PersistenciaException;

    void actualizar(ProductoPedido producto) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

    List<ProductoPedido> listarTodos() throws PersistenciaException;
}