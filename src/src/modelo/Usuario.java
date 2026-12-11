package modelo;

/**
 * HERENCIA: Usuario extiende de Persona (que a su vez extiende de Entidad).
 * ENCAPSULAMIENTO: nombreUsuario y password son privados.
 */
public class Usuario extends Persona {
    private static final long serialVersionUID = 1L;

    private String nombreUsuario;
    private String password; // se guarda como hash SHA-256, nunca en texto plano

    public Usuario(int id, String nombreUsuario, String nombre, String apellido,
                   String telefono, String correo, String password) {
        super(id, nombre, apellido, telefono, correo);
        this.nombreUsuario = nombreUsuario;
        this.password = password;
    }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    /** POLIMORFISMO: sobrescribe el metodo abstracto de Entidad. */
    @Override
    public String getTipo() { return "Usuario"; }

    /** POLIMORFISMO: columnas de la tabla "Clientes Registrados". */
    @Override
    public Object[] toFila() {
        return new Object[]{getNombre(), getApellido(), getTelefono(), getCorreo(), nombreUsuario};
    }

    @Override
    public String toString() {
        return getTipo() + ": " + nombreUsuario + " (" + getNombreCompleto() + ")";
    }
}
