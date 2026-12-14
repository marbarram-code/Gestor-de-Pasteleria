package cl.duoc.gestordepasteleria.model;

public class Cliente {
    private int id;
    private String nombre;
    private String telefono;

    public Cliente(String nombre, String telefono){
        setNombre(nombre);
        setTelefono(telefono);
    }

    public int getId() { return id; }

    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("El identificador no puede ser negativo");
        this.id = id;
    }

    public String getNombre() { return nombre; }

    public void setNombre(string nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacio.");
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(string telefono) {

        this.telefono = (telefono == null) ? "" : telefono.trim();

}

