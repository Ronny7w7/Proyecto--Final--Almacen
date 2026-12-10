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
 * Implementacion MySQL de ProductoDAO, usando la tabla "productos" del PDF:
 * idProducto, NombreProducto, MarcaProducto, CategoriaProducto, PrecioProducto, StockProducto.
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
             ResultSet rs = st.executeQuery("SELECT * FROM productos ORDER BY idProducto")) {
            while (rs.next()) {
                lista.add(new Producto(rs.getInt("idProducto"), rs.getString("NombreProducto"),
                        rs.getString("MarcaProducto"), rs.getString("CategoriaProducto"),
                        Math.max(0, rs.getDouble("PrecioProducto")),
                        Math.max(0, rs.getInt("StockProducto"))));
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
        String sql = "INSERT INTO productos(NombreProducto,MarcaProducto,CategoriaProducto,PrecioProducto,StockProducto) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            llenar(ps, p);
            ps.executeUpdate();
        }
    }

    @Override
    public void actualizar(Producto p) throws SQLException {
        String sql = "UPDATE productos SET NombreProducto=?,MarcaProducto=?,CategoriaProducto=?,PrecioProducto=?,StockProducto=? WHERE idProducto=?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            llenar(ps, p);
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        try (PreparedStatement ps = con().prepareStatement("DELETE FROM productos WHERE idProducto=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
