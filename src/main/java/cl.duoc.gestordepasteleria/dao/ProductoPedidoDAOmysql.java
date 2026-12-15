package cl.duoc.gestordepasteleria.dao;

import cl.duoc.gestordepasteleria.conexion.ConexionBD;
import cl.duoc.gestordepasteleria.model.PastelPersonalizado;
import cl.duoc.gestordepasteleria.model.PastelVitrina;
import cl.duoc.gestordepasteleria.model.ProductoPedido;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProductoPedidoDAOmysql implements ProductoPedidoDAO {

    private static final String COLUMNAS =
            "tipo, nombre, telefono, precio_base, minutos_base, fecha_pedido, fecha_entrega, "
                    + "porciones, tematica, mensaje_escrito, recargo_diseno, "
                    + "stock_disponible, cantidad_solicitada, descuento_mayorista";

    @Override
    public void registrar(ProductoPedido producto) throws PersistenciaException {
        String sql = "INSERT INTO productos_pedido (" + COLUMNAS + ") "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            llenarParametros(ps, producto);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    producto.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(ProductoPedido producto) throws PersistenciaException {
        String sql = "UPDATE productos_pedido SET tipo = ?, nombre = ?, telefono = ?, precio_base = ?, "
                + "minutos_base = ?, fecha_pedido = ?, fecha_entrega = ?, porciones = ?, tematica = ?, "
                + "mensaje_escrito = ?, recargo_diseno = ?, stock_disponible = ?, "
                + "cantidad_solicitada = ?, descuento_mayorista = ? WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            llenarParametros(ps, producto);
            ps.setInt(15, producto.getId());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe el producto con id " + producto.getId());
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM productos_pedido WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe el producto con id " + id);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ProductoPedido> listarTodos() throws PersistenciaException {
        String sql = "SELECT id, " + COLUMNAS + " FROM productos_pedido ORDER BY id";
        List<ProductoPedido> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(crearDesdeFila(rs));
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los productos: " + e.getMessage(), e);
        }
    }

    /** Llena los parámetros 1 a 14 (mismo orden que COLUMNAS). */
    private void llenarParametros(PreparedStatement ps, ProductoPedido p) throws SQLException {
        ps.setString(1, p.getTipo());
        ps.setString(2, p.getNombre());
        ps.setString(3, p.getTelefono());
        ps.setDouble(4, p.getPrecioBase());
        ps.setInt(5, p.getMinutosBase());
        ps.setDate(6, Date.valueOf(p.getFechaPedido()));
        ps.setDate(7, Date.valueOf(p.getFechaEntrega()));

        if (p instanceof PastelPersonalizado pastel) {
            ps.setInt(8, pastel.getPorciones());
            ps.setString(9, pastel.getTematica());
            ps.setString(10, pastel.getMensajeEscrito());
            ps.setDouble(11, pastel.getRecargoDiseno());
            ps.setNull(12, Types.INTEGER);
            ps.setNull(13, Types.INTEGER);
            ps.setNull(14, Types.DECIMAL);
        } else if (p instanceof PastelVitrina vitrina) {
            ps.setNull(8, Types.INTEGER);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.DECIMAL);
            ps.setInt(12, vitrina.getStockDisponible());
            ps.setInt(13, vitrina.getCantidadSolicitada());
            ps.setDouble(14, vitrina.getPorcentajeDescuentoMayorista());
        } else {
            throw new SQLException("Tipo de producto no soportado: " + p.getTipo());
        }
    }

    private ProductoPedido crearDesdeFila(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        ProductoPedido producto;

        if (PastelPersonalizado.TIPO.equals(tipo)) {
            producto = new PastelPersonalizado(
                    rs.getString("nombre"),
                    rs.getString("telefono"),
                    rs.getDouble("precio_base"),
                    rs.getInt("minutos_base"),
                    rs.getDate("fecha_pedido").toLocalDate(),
                    rs.getDate("fecha_entrega").toLocalDate(),
                    rs.getInt("porciones"),
                    rs.getString("tematica"),
                    rs.getString("mensaje_escrito"),
                    rs.getDouble("recargo_diseno"));
        } else {
            producto = new PastelVitrina(
                    rs.getString("nombre"),
                    rs.getString("telefono"),
                    rs.getDouble("precio_base"),
                    rs.getInt("minutos_base"),
                    rs.getDate("fecha_pedido").toLocalDate(),
                    rs.getDate("fecha_entrega").toLocalDate(),
                    rs.getInt("stock_disponible"),
                    rs.getInt("cantidad_solicitada"),
                    rs.getDouble("descuento_mayorista"));
        }
        producto.setId(rs.getInt("id"));
        return producto;
    }
}