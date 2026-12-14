package cl.duoc.gestordepasteleria.model;

import java.time.LocalDate;

public class PastelPersonalizado extends ProductoPedido implements Descontable {

    public static final String TIPO = "Pastel Personalizado";
    private static final double RECARGO_ESTRUCTURAL = 0.10;
    private static final int MINUTOS_POR_PORCION = 6;
    private static final int MINUTOS_FIJOS = 45;

    private int porciones;
    private String tematica;
    private String mensajeEscrito;
    private double recargoDiseno;

    public PastelPersonalizado(String codigo, String nombre, double precioBase, int minutosBase,
                               LocalDate fechaPedido, LocalDate fechaEntrega,
                               int porciones, String tematica, String mensajeEscrito, double recargoDiseno) {
        super(codigo, nombre, precioBase, minutosBase, fechaPedido, fechaEntrega);
        setPorciones(porciones);
        setTematica(tematica);
        setMensajeEscrito(mensajeEscrito);
        setRecargoDiseno(recargoDiseno);
    }

    public int getPorciones() { return porciones; }
    public void setPorciones(int porciones) {
        if (porciones <= 0) throw new IllegalArgumentException("Las porciones deben ser mayores que cero.");
        this.porciones = porciones;
    }

    public String getTematica() { return tematica; }
    public void setTematica(String tematica) {
        if (tematica == null || tematica.isBlank())
            throw new IllegalArgumentException("La temática no puede estar vacía.");
        this.tematica = tematica.trim();
    }

    public String getMensajeEscrito() { return mensajeEscrito; }
    public void setMensajeEscrito(String mensajeEscrito) {
        this.mensajeEscrito = (mensajeEscrito == null) ? "" : mensajeEscrito.trim();  // opcional
    }

    public double getRecargoDiseno() { return recargoDiseno; }
    public void setRecargoDiseno(double recargoDiseno) {
        if (recargoDiseno < 0) throw new IllegalArgumentException("El recargo de diseño no puede ser negativo.");
        this.recargoDiseno = recargoDiseno;
    }

    @Override public String getTipo() { return TIPO; }

    @Override
    public double calcularPrecioFinal() {
        double precio = getPrecioBase() + recargoDiseno;
        if (porciones > 20) {
            precio += getPrecioBase() * RECARGO_ESTRUCTURAL;
        }
        return precio;
    }

    @Override
    public int calcularTiempoPreparacion() {
        return getMinutosBase() + (porciones * MINUTOS_POR_PORCION) + MINUTOS_FIJOS;
    }

    @Override
    public double aplicarDescuento(double porcentaje) {
        return calcularPrecioFinal(porcentaje);
    }

    @Override
    public boolean esElegibleDescuento() {
        return porciones > 20;
    }
}
