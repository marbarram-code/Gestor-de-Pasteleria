package cl.duoc.gestordepasteleria.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pedido {

    private int id;
    private LocalDateTime fechaPedido;
    private LocalDateTime fechaEntrega;
    private String estado;
    private List<ProductoPedido> productos;
    private double total;

    public Pedido() {
        this.productos = new ArrayList<>();
        this.fechaPedido = LocalDateTime.now();
        this.estado = "PENDIENTE";
    }

    public Pedido(int id, LocalDateTime fechaPedido, LocalDateTime fechaEntrega, String estado) {
        this.id = id;
        this.fechaPedido = fechaPedido;
        this.fechaEntrega = fechaEntrega;
        this.estado = estado;
        this.productos = new ArrayList<>();
    }

    public void agregarProducto(ProductoPedido producto) {
        if (producto != null) {
            this.productos.add(producto);
            recalcularTotal();
        }
    }

    public void recalcularTotal() {
        double suma = 0.0;
        for (ProductoPedido p : productos) {
            if (p instanceof PastelPersonalizado personalizado) {
                suma += personalizado.calcularSubtotal();
            } else {
                suma += p.getPrecioBase() * p.getCantidad();
            }
        }
        this.total = suma;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public LocalDateTime getFechaPedido() { return fechaPedido; }
    public void setFechaPedido(LocalDateTime fechaPedido) { this.fechaPedido = fechaPedido; }

    public LocalDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public List<ProductoPedido> getProductos() { return productos; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
}