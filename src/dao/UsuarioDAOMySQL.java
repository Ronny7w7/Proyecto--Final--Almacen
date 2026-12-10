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
 * Implementacion MySQL de UsuarioDAO, usando la tabla "usuarios" del PDF:
 * idUser, UserName, Nombre, Apellido, Telefono, Email, Password.
 * POLIMORFISMO: se usa a traves de la interfaz UsuarioDAO.
 */
public class UsuarioDAOMySQL implements UsuarioDAO {

    private Connection con() throws SQLException {
        return ConexionDB.getInstancia().getConexion(); // Singleton
    }

    private Usuario leerFila(ResultSet rs) throws SQLException {
        return new Usuario(rs.getInt("idUser"), rs.getString("UserName"),
                rs.getString("Nombre"), rs.getString("Apellido"),
                rs.getString("Telefono"), rs.getString("Email"),
                rs.getString("Password"));
    }

    @Override
    public List<Usuario> listar() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        try (Statement st = con().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM usuarios ORDER BY idUser")) {
            while (rs.next()) {
                lista.add(leerFila(rs));
            }
        }
        return lista;
    }

    @Override
    public void insertar(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuarios(UserName,Nombre,Apellido,Telefono,Email,Password) VALUES(?,?,?,?,?,?)";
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
                ? "UPDATE usuarios SET UserName=?,Nombre=?,Apellido=?,Telefono=?,Email=?,Password=? WHERE idUser=?"
                : "UPDATE usuarios SET UserName=?,Nombre=?,Apellido=?,Telefono=?,Email=? WHERE idUser=?";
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

    @Override
    public void eliminar(int id) throws SQLException {
        try (PreparedStatement ps = con().prepareStatement("DELETE FROM usuarios WHERE idUser=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Usuario autenticar(String nombreUsuario, String passwordPlano) throws SQLException {
        try (PreparedStatement ps = con().prepareStatement("SELECT * FROM usuarios WHERE UserName=?")) {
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

    @Override
    public boolean existeUsuario(String nombreUsuario, int idExcluido) throws SQLException {
        try (PreparedStatement ps = con().prepareStatement(
                "SELECT 1 FROM usuarios WHERE UserName=? AND idUser<>?")) {
            ps.setString(1, nombreUsuario);
            ps.setInt(2, idExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
