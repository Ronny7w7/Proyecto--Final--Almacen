package modelo;

/**
 * ABSTRACCION + HERENCIA: Persona hereda de Entidad y sigue siendo abstracta.
 * Agrupa los datos comunes de cualquier persona.
 * ENCAPSULAMIENTO: atributos privados con getters y setters.
 */
public abstract class Persona extends Entidad {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private String apellido;
    private String telefono;
    private String correo;

    protected Persona(int id, String nombre, String apellido, String telefono, String correo) {
        super(id); // HERENCIA: llama al constructor de Entidad
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.correo = correo;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }
}
