package modelo;

public class Vendedor extends Empleado {

    public Vendedor(int id, String nombre, String dni, String telefono,
                    String usuario, String clave) {
        super(id, nombre, dni, telefono, usuario, clave);
    }

    @Override
    public String getRol() { return "VENDEDOR"; }

    @Override
    public boolean puedeGestionarProductos() { return false; }

    @Override
    public boolean puedeGestionarEmpleados() { return false; }

    @Override
    public boolean puedeVerReportes() { return false; }
}
