package modelo;

/**
 * HERENCIA: Producto extiende de Entidad.
 * ENCAPSULAMIENTO: atributos privados; los setters validan los datos
 * (por ejemplo no se permite un precio o una cantidad negativa).
 */
public class Producto extends Entidad {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private String marca;
    private String categoria;
    private double precio;
    private int cantidad;

    public Producto(int id, String nombre, String marca, String categoria, double precio, int cantidad) {
        super(id);
        setNombre(nombre);
        setMarca(marca);
        setCategoria(categoria);
        setPrecio(precio);
        setCantidad(cantidad);
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public double getPrecio() { return precio; }
    public int getCantidad() { return cantidad; }

    public void setPrecio(double precio) {
        if (precio < 0) throw new IllegalArgumentException("El precio no puede ser negativo");
        this.precio = precio;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 0) throw new IllegalArgumentException("La cantidad no puede ser negativa");
        this.cantidad = cantidad;
    }

    /** POLIMORFISMO: sobrescribe el metodo abstracto de Entidad. */
    @Override
    public String getTipo() { return "Producto"; }

    /** POLIMORFISMO: columnas de la tabla "Productos de Almacen". */
    @Override
    public Object[] toFila() {
        return new Object[]{nombre, marca, categoria, String.format("RD$ %,.2f", precio), cantidad};
    }

    @Override
    public String toString() {
        return getTipo() + ": " + nombre + " (" + marca + ")";
    }
}
