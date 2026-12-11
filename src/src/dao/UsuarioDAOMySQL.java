package dao;

import db.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import modelo.Usuario;
import util.PasswordUtil;

/**
 * Implementacion MySQL de UsuarioDAO, usando la tabla "usuarios" del servidor del profesor:
 * id, usuario, nombre, apellido, telefono, correo, password, created_at, updated_at, deleted_at.
 *
 * La base es compartida, por eso se usa BORRADO LOGICO: al eliminar se llena "deleted_at"
 * y los listados solo muestran los registros con deleted_at IS NULL.
 *
 * POLIMORFISMO: se usa a traves de la interfaz UsuarioDAO.
 */
public class UsuarioDAOMySQL implements UsuarioDAO {

    private Connection con() throws SQLException {
        return ConexionDB.getInstancia().getConexion(); // Singleton
    }

    private Usuario leerFila(ResultSet rs) throws SQLException {
        return new Usuario(rs.getInt("id"), rs.getString("usuario"),
                rs.getString("nombre"), rs.getString("apellido"),
                rs.getString("telefono"), rs.getString("correo"),
                rs.getString("password"));
    }

    @Override
    public List<Usuario> listar() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        try (Statement st = con().createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT * FROM usuarios WHERE deleted_at IS NULL ORDER BY id")) {
            while (rs.next()) {
                lista.add(leerFila(rs));
            }
        }
        return lista;
    }

    @Override
    public void insertar(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuarios(usuario,nombre,apellido,telefono,correo,password) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setString(1, u.getNombreUsuario());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getApellido());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getCorreo());
            ps.setString(6, PasswordUtil.hash(u.getPassword()));
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(Usuario u) throws SQLException {
        boolean cambiarPassword = u.getPassword() != null && !u.getPassword().isEmpty();
        String sql = cambiarPassword
                ? "UPDATE usuarios SET usuario=?,nombre=?,apellido=?,telefono=?,correo=?,password=? WHERE id=?"
                : "UPDATE usuarios SET usuario=?,nombre=?,apellido=?,telefono=?,correo=? WHERE id=?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setString(1, u.getNombreUsuario());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getApellido());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getCorreo());
            if (cambiarPassword) {
                ps.setString(6, PasswordUtil.hash(u.getPassword()));
                ps.setInt(7, u.getId());
            } else {
                ps.setInt(6, u.getId());
            }
            ps.executeUpdate();
        }
    }

    /** Borrado logico: el usuario deja de aparecer pero no se pierde el registro. */
    @Override
    public void eliminar(int id) throws SQLException {
        try (PreparedStatement ps = con().prepareStatement(
                "UPDATE usuarios SET deleted_at=CURRENT_TIMESTAMP WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Usuario autenticar(String nombreUsuario, String passwordPlano) throws SQLException {
        try (PreparedStatement ps = con().prepareStatement(
                "SELECT * FROM usuarios WHERE usuario=? AND deleted_at IS NULL")) {
            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Usuario u = leerFila(rs);
                    if (PasswordUtil.coincide(passwordPlano, u.getPassword())) {
                        return u;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Se revisan TODOS los registros (tambien los eliminados) porque la columna
     * "usuario" es UNIQUE en la base de datos.
     */
    @Override
    public boolean existeUsuario(String nombreUsuario, int idExcluido) throws SQLException {
        try (PreparedStatement ps = con().prepareStatement(
                "SELECT 1 FROM usuarios WHERE usuario=? AND id<>?")) {
            ps.setString(1, nombreUsuario);
            ps.setInt(2, idExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
