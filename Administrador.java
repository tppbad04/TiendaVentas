package modelo;

public class Administrador extends Empleado {

    public Administrador(int id, String nombre, String dni, String telefono,
                         String usuario, String clave) {
        super(id, nombre, dni, telefono, usuario, clave);
    }

    @Override
    public String getRol() { return "ADMIN"; }

    @Override
    public boolean puedeGestionarProductos() { return true; }

    @Override
    public boolean puedeGestionarEmpleados() { return true; }

    @Override
    public boolean puedeVerReportes() { return true; }
}
