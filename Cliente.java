package modelo;

public class Cliente extends Persona {
    public static final String DNI_CLIENTE_GENERAL = "00000000";

    public Cliente(int id, String nombre, String dni, String telefono) {
        super(id, nombre, dni, telefono);
    }

    /** El cliente general se usa para ventas anónimas (boleta sin datos). */
    public boolean esClienteGeneral() {
        return DNI_CLIENTE_GENERAL.equals(getDni());
    }
}
