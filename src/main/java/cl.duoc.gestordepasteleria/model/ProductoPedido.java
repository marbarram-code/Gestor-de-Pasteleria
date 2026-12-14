package cl.duoc.gestordepasteleria.model;

public class ProductoPedido {
    private int id;
    private String nombre;
    private double precioBase;
    private int minutosBase;
    private LocalDate fechaPedido;
    private LocalDate fechaEntrega;

    protected ProductoPedido(String nombre, double precioBase,int minutosBase, LocalDate fechaPedido, LocalDate fechaEntrega){
        setNombre(nombre);
        setPrecioBase(precioBase);
        setMinutosBase(minutosBase);
        setFechaPedido(fechaPedido);
        setFechaEntrega(fechaEntrega);
    }

    public int getId() { return id;}

    public void setId(int id) {
        if(id < 0) throw new IllegalArgumentException("")
        this.id = id;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank())
            throw new IllegalArgumentException("El código no puede estar vacío.");
        this.codigo = codigo.trim();
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre no puede estar en blanco.");
        this.nombre = nombre.trim();
    }

    public double getPrecioBase() { return precioBase; }
    public void setPrecioBase(double precioBase) {
        if (precioBase <= 0)
            throw new IllegalArgumentException("El precio base debe ser mayor que cero.");
        this.precioBase = precioBase;
    }

    public int getMinutosBase() { return minutosBase; }
    public void setMinutosBase(int minutosBase) {
        if (minutosBase <= 0)
            throw new IllegalArgumentException("Los minutos base deben ser mayores que cero.");
        this.minutosBase = minutosBase;
    }

    public LocalDate getFechaPedido() { return fechaPedido; }
    public void setFechaPedido(LocalDate fechaPedido) {
        if (fechaPedido == null)
            throw new IllegalArgumentException("La fecha del pedido es obligatoria.");
        this.fechaPedido = fechaPedido;
    }

    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDate fechaEntrega) {
        if (fechaEntrega == null)
            throw new IllegalArgumentException("La fecha de entrega es obligatoria.");
        if (fechaEntrega.isBefore(fechaPedido))
            throw new IllegalArgumentException("La fecha de entrega no puede ser anterior a la fecha del pedido.");
        this.fechaEntrega = fechaEntrega;
    }

    // --- Lo que cada subtipo DEBE implementar (polimorfismo) ---
    public abstract String getTipo();
    public abstract double calcularPrecioFinal();
    public abstract int calcularTiempoPreparacion();

    // --- Sobrecarga: mismo nombre, distinto parámetro ---
    public double calcularPrecioFinal(double porcentajeCupon) {
        if (porcentajeCupon < 0 || porcentajeCupon > 50)
            throw new IllegalArgumentException("El cupón debe estar entre 0% y 50%.");
        return calcularPrecioFinal() * (1 - porcentajeCupon / 100.0);
    }
}
