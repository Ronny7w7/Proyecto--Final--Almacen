package dao;

import db.ConexionDB;

/**
 * ==========================================================================
 * PATRON DE DISENO: FACTORY (Fabrica)
 * --------------------------------------------------------------------------
 * Las ventanas piden un DAO a esta fabrica y reciben una interfaz
 * (UsuarioDAO / ProductoDAO). La fabrica decide que clase concreta crear:
 *   - si hay MySQL (remota o local)  -> UsuarioDAOMySQL / ProductoDAOMySQL
 *   - si no hay base de datos        -> UsuarioDAOArchivo / ProductoDAOArchivo
 * Esto tambien es POLIMORFISMO: el mismo tipo de variable apunta a objetos distintos.
 * ==========================================================================
 */
public final class DAOFactory {

    private DAOFactory() { }

    public static UsuarioDAO crearUsuarioDAO() {
        if (ConexionDB.getInstancia().hayBaseDeDatos()) {
            return new UsuarioDAOMySQL();
        }
        return new UsuarioDAOArchivo();
    }

    public static ProductoDAO crearProductoDAO() {
        if (ConexionDB.getInstancia().hayBaseDeDatos()) {
            return new ProductoDAOMySQL();
        }
        return new ProductoDAOArchivo();
    }
}
