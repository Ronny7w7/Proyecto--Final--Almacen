package modelo;

import java.io.Serializable;

/**
 * ABSTRACCION: clase abstracta raiz de todo lo que se guarda en el sistema
 * (usuarios y productos). No se puede instanciar directamente; solo define
 * lo que toda entidad debe tener: un id, un tipo y la forma de mostrarse en una tabla.
 *
 * ENCAPSULAMIENTO: el id es privado y solo se accede mediante getId()/setId().
 */
public abstract class Entidad implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;

    protected Entidad(int id) {
        this.id = id;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    /** POLIMORFISMO: cada subclase devuelve su propio tipo ("Usuario", "Producto"). */
    public abstract String getTipo();

    /**
     * POLIMORFISMO: cada subclase decide que columnas mostrar en la tabla.
     * La ventana generica VentanaTabla llama a este metodo sin saber si es
     * un Usuario o un Producto.
     */
    public abstract Object[] toFila();
}
