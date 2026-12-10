package dao;

import java.sql.SQLException;
import modelo.Usuario;
import util.PasswordUtil;

/**
 * HERENCIA: hereda el CRUD de ArchivoDAO.
 * POLIMORFISMO: implementa UsuarioDAO igual que UsuarioDAOMySQL; las ventanas
 * no notan la diferencia.
 */
public class UsuarioDAOArchivo extends ArchivoDAO<Usuario> implements UsuarioDAO {

    public UsuarioDAOArchivo() {
        super("usuarios.dat");
    }

    @Override
    protected void antesDeInsertar(Usuario nuevo) {
        nuevo.setPassword(PasswordUtil.hash(nuevo.getPassword()));
    }

    /** Si la contrasena viene vacia se conserva la anterior; si no, se encripta. */
    @Override
    protected void antesDeActualizar(Usuario nuevo, Usuario anterior) {
        if (nuevo.getPassword() == null || nuevo.getPassword().isEmpty()) {
            nuevo.setPassword(anterior.getPassword());
        } else {
            nuevo.setPassword(PasswordUtil.hash(nuevo.getPassword()));
        }
    }

    @Override
    public Usuario autenticar(String nombreUsuario, String passwordPlano) throws SQLException {
        for (Usuario u : leer()) {
            if (u.getNombreUsuario().equals(nombreUsuario)
                    && PasswordUtil.coincide(passwordPlano, u.getPassword())) {
                return u;
            }
        }
        return null;
    }

    @Override
    public boolean existeUsuario(String nombreUsuario, int idExcluido) throws SQLException {
        for (Usuario u : leer()) {
            if (u.getId() != idExcluido && u.getNombreUsuario().equalsIgnoreCase(nombreUsuario)) {
                return true;
            }
        }
        return false;
    }
}
