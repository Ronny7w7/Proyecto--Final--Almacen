package dao;

import java.sql.SQLException;
import modelo.Usuario;

/**
 * HERENCIA DE INTERFACES: UsuarioDAO hereda el CRUD de CrudDAO y
 * agrega operaciones propias de los usuarios (login y validar nombre repetido).
 *
 * Nota: en actualizar(), si el password del usuario viene vacio NO se cambia la contrasena.
 */
public interface UsuarioDAO extends CrudDAO<Usuario> {
    /** Devuelve el usuario si el nombre y la contrasena son correctos; si no, null. */
    Usuario autenticar(String nombreUsuario, String passwordPlano) throws SQLException;

    /** true si ya existe otro usuario (con id distinto a idExcluido) con ese nombre. */
    boolean existeUsuario(String nombreUsuario, int idExcluido) throws SQLException;
}
