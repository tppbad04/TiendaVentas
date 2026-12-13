package modelo;

/** Clase abstracta base de las personas del sistema (clientes y empleados). */
public abstract class Persona {
    private int id;
    private String nombre;
    private String dni;
    private String telefono;

    public Persona(int id, String nombre, String dni, String telefono) {
        this.id = id;
        this.nombre = nombre;
        this.dni = dni;
        this.telefono = telefono;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    @Override
    public String toString() {
        return id + " | " + nombre + " | DNI " + dni
                + " | Tel. " + (telefono == null ? "-" : telefono);
    }
}
