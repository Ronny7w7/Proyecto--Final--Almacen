package dao;

import db.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import modelo.Producto;

/**
 * Implementacion MySQL de ProductoDAO, usando la tabla "productos" del servidor del profesor:
 * id, nombre, marca, categoria, precio, cantidad, created_at, updated_at, deleted_at.
 *
 * BORRADO LOGICO: al eliminar se llena "deleted_at" y el listado solo muestra
 * los productos con deleted_at IS NULL.
 *
 * POLIMORFISMO: se usa a traves de la interfaz ProductoDAO.
 */
public class ProductoDAOMySQL implements ProductoDAO {

    private Connection con() throws SQLException {
        return ConexionDB.getInstancia().getConexion(); // Singleton
    }

    @Override
    public List<Producto> listar() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        try (Statement st = con().createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT * FROM productos WHERE deleted_at IS NULL ORDER BY id")) {
            while (rs.next()) {
                lista.add(new Producto(rs.getInt("id"), rs.getString("nombre"),
                        rs.getString("marca"), rs.getString("categoria"),
                        Math.max(0, rs.getDouble("precio")),
                        Math.max(0, rs.getInt("cantidad"))));
            }
        }
        return lista;
    }

    /** Pone los 5 datos del producto en la sentencia (se reutiliza en INSERT y UPDATE). */
    private void llenar(PreparedStatement ps, Producto p) throws SQLException {
        ps.setString(1, p.getNombre());
        ps.setString(2, p.getMarca());
        ps.setString(3, p.getCategoria());
        ps.setDouble(4, p.getPrecio());
        ps.setInt(5, p.getCantidad());
    }

    @Override
    public void insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO productos(nombre,marca,categoria,precio,cantidad) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            llenar(ps, p);
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(Producto p) throws SQLException {
        String sql = "UPDATE productos SET nombre=?,marca=?,categoria=?,precio=?,cantidad=? WHERE id=?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            llenar(ps, p);
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    /** Borrado logico: el producto deja de aparecer en el listado. */
    @Override
    public void eliminar(int id) throws SQLException {
        try (PreparedStatement ps = con().prepareStatement(
                "UPDATE productos SET deleted_at=CURRENT_TIMESTAMP WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
