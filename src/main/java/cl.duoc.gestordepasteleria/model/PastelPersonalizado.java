package cl.duoc.gestordepasteleria.model;

public class PastelPersonalizado extends ProductoPedido {

    private String sabor;
    private String tamano;
    private String dedicatoria;
    private double recargo;

    public PastelPersonalizado(int id, String nombre, double precioBase, int cantidad,
                               int tiempoPreparacionMin, String sabor, String tamano,
                               String dedicatoria, double recargo) {
        super(id, nombre, precioBase, cantidad, tiempoPreparacionMin);
        this.sabor = sabor;
        this.tamano = tamano;
        this.dedicatoria = dedicatoria;
        this.recargo = recargo;
    }

    public double calcularSubtotal() {
        double unitarioConRecargo = getPrecioBase() + recargo;
        return unitarioConRecargo * getCantidad();
    }

    public String getSabor() { return sabor; }
    public void setSabor(String sabor) { this.sabor = sabor; }

    public String getTamano() { return tamano; }
    public void setTamano(String tamano) { this.tamano = tamano; }

    public String getDedicatoria() { return dedicatoria; }
    public void setDedicatoria(String dedicatoria) { this.dedicatoria = dedicatoria; }

    public double getRecargo() { return recargo; }
    public void setRecargo(double recargo) { this.recargo = recargo; }
}