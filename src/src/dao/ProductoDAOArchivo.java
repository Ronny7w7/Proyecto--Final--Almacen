package dao;

import modelo.Producto;

/** HERENCIA: todo el CRUD lo hereda de ArchivoDAO; solo indica el nombre del archivo. */
public class ProductoDAOArchivo extends ArchivoDAO<Producto> implements ProductoDAO {
    public ProductoDAOArchivo() {
        super("productos.dat");
    }
}
