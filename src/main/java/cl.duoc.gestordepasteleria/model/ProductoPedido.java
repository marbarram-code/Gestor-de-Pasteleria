package cl.duoc.gestordepasteleria.model;


public class ProductoPedido {
    private int id;
    private String nombre;
    private String nombreCliente;
    private String telefono;
    private double precioBase;
    private int minutosBase;
    private LocalDate fechaPedido;
    private LocalDate fechaEntrega;

    protected ProductoPedido(String nombre, String nombreCliente,String telefono, double precioBase,int minutosBase, LocalDate fechaPedido, LocalDate fechaEntrega){
        setNombre(nombre);
        setNombreCliente(nombreCliente);
        setTelefono(telefono);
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

    public String getNombreCliente() { return nombreCliente ; }


    public void setNombreCliente(String nombreCliente) {
        if (nombreCliente == null || nombreCliente.isBlank())
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacio");
        this.nombreCliente = nombreCliente.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if(telefono == null){
            this.telefono = "";
        }else {
            this.telefono = telefono.trim();
        }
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


    public abstract String getTipo();
    public abstract double calcularPrecioFinal();
    public abstract int calcularTiempoPreparacion();


    public double calcularPrecioFinal(double porcentajeCupon) {
        if (porcentajeCupon < 0 || porcentajeCupon > 50)
            throw new IllegalArgumentException("El cupón debe estar entre 0% y 50%.");
        return calcularPrecioFinal() * (1 - porcentajeCupon / 100.0);
    }
}
