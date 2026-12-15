package cl.duoc.gestordepasteleria.model;

public interface Descuento {
    double aplicarDescuento(double porcentaje);
    boolean esElegibleDescuento();
}
