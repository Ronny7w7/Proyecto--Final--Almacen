package vista;

import dao.DAOFactory;
import dao.ProductoDAO;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import modelo.Producto;
import vista.iconos.IconoMas;

/**
 * PANTALLA DE GESTION DE PRODUCTOS ("Productos de Almacen").
 * HERENCIA: extiende VentanaTabla<Producto>.
 * - Boton NUEVO: abre el formulario vacio para registrar un producto.
 * - Clic en un producto: abre el formulario con sus datos y los botones Guardar y Eliminar.
 */
public class GestionProductosFrame extends VentanaTabla<Producto> {
    private final ProductoDAO dao = DAOFactory.crearProductoDAO(); // patron FACTORY

    public GestionProductosFrame(JFrame anterior) {
        super("Productos de Almac\u00e9n", anterior);
    }

    @Override
    protected String[] columnas() {
        return new String[]{"Nombre", "Marca", "Categor\u00eda", "Precio", "Cantidad Disponible"};
    }

    @Override
    protected List<Producto> cargarDatos() throws SQLException {
        return dao.listar();
    }

    @Override
    protected void agregarBotones(JPanel panel) {
        JButton btnNuevo = Estilo.boton("NUEVO", new IconoMas(16, Color.WHITE));
        panel.add(btnNuevo);
        btnNuevo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // OBSERVER: la ventana se pasa como observador del formulario
                new ProductoDialog(GestionProductosFrame.this, dao, null, GestionProductosFrame.this)
                        .setVisible(true);
            }
        });
    }

    /** Al hacer clic en un producto del listado se abre su formulario. */
    @Override
    protected void alHacerClic(Producto p, int clics) {
        new ProductoDialog(this, dao, p, this).setVisible(true);
    }
}
