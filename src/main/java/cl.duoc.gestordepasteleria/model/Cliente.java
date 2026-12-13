package cl.duoc.gestordepasteleria.model;

public class Cliente {
    private int id;
    private string nombre;
    private string telefono;

    public Cliente(string nombre, string telefono){
        setNombre(nombre);
        setTelefono(telefono);
    }

    public int getId() { return id; }

    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("El identificador no puede ser negativo");
        this.id = id;
    }

    public string getNombre() { return nombre; }

    public void setNombre(string nombre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacio.");
        this.nombre = nombre.trim();
    }

    public string getTelefono() {
        return telefono;
    }

    public void setTelefono(string telefono) {

        this.telefono = (telefono == null) ? "" : telefono.trim();

}

