package cl.duoc.gestordepasteleria.dao;

import cl.duoc.gestordepasteleria.conexion.ConexionBD;
import cl.duoc.gestordepasteleria.model.PastelPersonalizado;
import cl.duoc.gestordepasteleria.model.Pedido;
import cl.duoc.gestordepasteleria.model.ProductoPedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProductoPedidoDAOmysql implements ProductoPedidoDAO {

    @Override
    public Pedido crearPedido(Pedido pedido) throws PersistenciaException {
        String sqlPedido = "INSERT INTO pedidos (fecha_pedido, fecha_entrega, estado, total) VALUES (?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO productos_pedido (pedido_id, tipo_producto, nombre, precio_base, "
                + "cantidad, tiempo_preparacion_min, sabor, tamano, dedicatoria, recargo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);
            pedido.recalcularTotal();

            try (PreparedStatement psPedido = conn.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                psPedido.setTimestamp(1, Timestamp.valueOf(pedido.getFechaPedido()));
                psPedido.setTimestamp(2, Timestamp.valueOf(pedido.getFechaEntrega()));
                psPedido.setString(3, pedido.getEstado());
                psPedido.setDouble(4, pedido.getTotal());
                psPedido.executeUpdate();

                try (ResultSet rsKeys = psPedido.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        pedido.setId(rsKeys.getInt(1));
                    }
                }
            }

            try (PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle)) {
                for (ProductoPedido prod : pedido.getProductos()) {
                    psDetalle.setInt(1, pedido.getId());
                    psDetalle.setString(3, prod.getNombre());
                    psDetalle.setDouble(4, prod.getPrecioBase());
                    psDetalle.setInt(5, prod.getCantidad());
                    psDetalle.setInt(6, prod.getTiempoPreparacionMin());

                    if (prod instanceof PastelPersonalizado pastel) {
                        psDetalle.setString(2, "PASTEL_PERSONALIZADO");
                        psDetalle.setString(7, pastel.getSabor());
                        psDetalle.setString(8, pastel.getTamano());
                        psDetalle.setString(9, pastel.getDedicatoria());
                        psDetalle.setDouble(10, pastel.getRecargo());
                    } else {
                        psDetalle.setString(2, "PRODUCTO");
                        psDetalle.setNull(7, Types.VARCHAR);
                        psDetalle.setNull(8, Types.VARCHAR);
                        psDetalle.setNull(9, Types.VARCHAR);
                        psDetalle.setDouble(10, 0.0);
                    }
                    psDetalle.executeUpdate();
                }
            }

            conn.commit();
            return pedido;

        } catch (SQLException e) {
            hacerRollback(conn);
            throw new PersistenciaException("Error al crear el pedido: " + e.getMessage(), e);
        } finally {
            cerrar(conn);
        }
    }

    @Override
    public List<Pedido> listarPedidosConDetalle() throws PersistenciaException {
        String sql = "SELECT p.id AS pedido_id, p.fecha_pedido, p.fecha_entrega, p.estado, p.total, "
                + "d.id AS detalle_id, d.tipo_producto, d.nombre, d.precio_base, d.cantidad, "
                + "d.tiempo_preparacion_min, d.sabor, d.tamano, d.dedicatoria, d.recargo "
                + "FROM pedidos p "
                + "LEFT JOIN productos_pedido d ON d.pedido_id = p.id "
                + "ORDER BY p.id, d.id";

        Map<Integer, Pedido> pedidos = new LinkedHashMap<>();

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int pedidoId = rs.getInt("pedido_id");
                Pedido pedido = pedidos.get(pedidoId);

                if (pedido == null) {
                    pedido = new Pedido(
                            pedidoId,
                            rs.getTimestamp("fecha_pedido").toLocalDateTime(),
                            rs.getTimestamp("fecha_entrega").toLocalDateTime(),
                            rs.getString("estado"));
                    pedido.setTotal(rs.getDouble("total"));
                    pedidos.put(pedidoId, pedido);
                }

                int detalleId = rs.getInt("detalle_id");
                if (!rs.wasNull() && "PASTEL_PERSONALIZADO".equals(rs.getString("tipo_producto"))) {
                    PastelPersonalizado pastel = new PastelPersonalizado(
                            detalleId,
                            rs.getString("nombre"),
                            rs.getDouble("precio_base"),
                            rs.getInt("cantidad"),
                            rs.getInt("tiempo_preparacion_min"),
                            rs.getString("sabor"),
                            rs.getString("tamano"),
                            rs.getString("dedicatoria"),
                            rs.getDouble("recargo"));
                    pedido.agregarProducto(pastel);
                }
            }

            return new ArrayList<>(pedidos.values());

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los pedidos: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarEstadoPedido(int pedidoId, String nuevoEstado) throws PersistenciaException {
        String sql = "UPDATE pedidos SET estado = ? WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, pedidoId);

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe el pedido con id " + pedidoId);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el estado: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminarPedido(int pedidoId) throws PersistenciaException {
        String sqlDetalle = "DELETE FROM productos_pedido WHERE pedido_id = ?";
        String sqlPedido = "DELETE FROM pedidos WHERE id = ?";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle)) {
                psDetalle.setInt(1, pedidoId);
                psDetalle.executeUpdate();
            }

            int filas;
            try (PreparedStatement psPedido = conn.prepareStatement(sqlPedido)) {
                psPedido.setInt(1, pedidoId);
                filas = psPedido.executeUpdate();
            }

            if (filas == 0) {
                hacerRollback(conn);
                throw new PersistenciaException("No existe el pedido con id " + pedidoId);
            }

            conn.commit();

        } catch (SQLException e) {
            hacerRollback(conn);
            throw new PersistenciaException("Error al eliminar el pedido: " + e.getMessage(), e);
        } finally {
            cerrar(conn);
        }
    }

    private void hacerRollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignorada) {
            }
        }
    }

    private void cerrar(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignorada) {
            }
        }
    }
}