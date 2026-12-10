package dao;

import java.sql.SQLException;
import java.util.List;
import modelo.Entidad;

/**
 * ==========================================================================
 * PATRON DE DISENO: DAO (Data Access Object)
 * --------------------------------------------------------------------------
 * Separa la logica de acceso a datos de las ventanas. Las ventanas solo
 * conocen esta interfaz y no saben si los datos vienen de MySQL o de un archivo.
 * ==========================================================================
 *
 * ABSTRACCION: interfaz generica con las operaciones CRUD
 * (Crear, Leer, Actualizar, Eliminar) para cualquier Entidad.
 */
public interface CrudDAO<T extends Entidad> {
    List<T> listar() throws SQLException;
    void insertar(T entidad) throws SQLException;
    void actualizar(T entidad) throws SQLException;
    void eliminar(int id) throws SQLException;
}
