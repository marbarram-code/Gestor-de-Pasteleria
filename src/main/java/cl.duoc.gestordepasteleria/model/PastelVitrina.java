package cl.duoc.gestordepasteleria.model;

import java.time.LocalDate;

public class PastelVitrina extends ProductoPedido implements Descuento {

    public static final String TIPO = "Pastel Vitrina";
    private static final int UMBRAL_MAYORISTA = 6;
    private static final int MINUTOS_EXTRA_SIN_STOCK = 20;

    private int stockDisponible;
    private int cantidadSolicitada;
    private double porcentajeDescuentoMayorista;

    public PastelVitrina(String codigo, String nombre, double precioBase, int minutosBase, LocalDate fechaPedido, LocalDate fechaEntrega, int stockDisponible, int cantidadSolicitada, double porcentajeDescuentoMayorista){
        super(codigo, nombre, precioBase, minutosBase, fechaPedido, fechaEntrega);
        setStockDisponible(stockDisponible);
        setCantidadSolicitada(cantidadSolicitada);
        setPorcentajeDescuentoMayorista(porcentajeDescuentoMayorista);
    }

    public int getStockDisponible() { return stockDisponible; }

    public void setStockDisponible(int stockDisponible) {
        if(stockDisponible < 0) throw new IllegalArgumentException("El stock no puede ser negativo");
        this.stockDisponible = stockDisponible;
    }

    public int getCantidadSolicitada() { return cantidadSolicitada; }

    public void setCantidadSolicitada(int cantidadSolicitada) {
        if (cantidadSolicitada <= 0) throw new IllegalArgumentException("La cantidad solicitada debe ser mayor a 0");
        this.cantidadSolicitada = cantidadSolicitada;
    }

    public double getPorcentajeDescuentoMayorista() {return porcentajeDescuentoMayorista ; }
    public void setPorcentajeDescuentoMayorista(double p){
        if ( p < 0 || p > 100) throw new IllegalArgumentException("El descuento mayorista debe estar entre 0 y 100%");
        this.porcentajeDescuentoMayorista = p;
    }

    @Override public String getTipo() {return TIPO; }

    @Override
    public double calcularPrecioFinal() {
        double precio = getPrecioBase() * cantidadSolicitada;
        if (cantidadSolicitada >= UMBRAL_MAYORISTA) {
            precio -= precio * porcentajeDescuentoMayorista / 100.0;
        }
        return precio;
    }

    @Override
    public int calcularTiempoPreparacion() {
        int minutos = getMinutosBase();
        if (cantidadSolicitada > stockDisponible) {
            minutos += MINUTOS_EXTRA_SIN_STOCK;
        }
        return minutos;
    }

    @Override public double aplicarDescuento(double porcentaje ) {return calcularPrecioFinal(porcentaje); }

    @Override public boolean esElegibleDescuento() { return cantidadSolicitada >= UMBRAL_MAYORISTA; }


}

