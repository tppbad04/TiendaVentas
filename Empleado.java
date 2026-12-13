package modelo;

/**
 * Empleado del sistema. Cada rol define sus permisos (polimorfismo):
 * el menú de consola pregunta al objeto qué puede hacer, sin comparar textos.
 */
public abstract class Empleado extends Persona {
    private String usuario;
    private String clave; // siempre el hash SHA-256, nunca texto plano

    public Empleado(int id, String nombre, String dni, String telefono,
                    String usuario, String clave) {
        super(id, nombre, dni, telefono);
        this.usuario = usuario;
        this.clave = clave;
    }

    public abstract String getRol();
    public abstract boolean puedeGestionarProductos();
    public abstract boolean puedeGestionarEmpleados();
    public abstract boolean puedeVerReportes();

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }

    @Override
    public String toString() {
        return super.toString() + " | usuario: " + usuario + " | rol: " + getRol();
    }
}
