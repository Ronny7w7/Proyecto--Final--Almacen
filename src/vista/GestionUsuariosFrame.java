package vista;

import dao.DAOFactory;
import dao.UsuarioDAO;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import modelo.Usuario;
import util.Sesion;
import vista.iconos.IconoEliminar;
import vista.iconos.IconoMas;

/**
 * PANTALLA DE GESTION DE USUARIOS ("Clientes Registrados").
 * HERENCIA: extiende VentanaTabla<Usuario>.
 * Botones: NUEVO, ACTUALIZAR, ELIMINAR y volver.
 * Doble clic sobre un usuario tambien abre el formulario de actualizar.
 */
public class GestionUsuariosFrame extends VentanaTabla<Usuario> {
    private final UsuarioDAO dao = DAOFactory.crearUsuarioDAO(); // patron FACTORY

    public GestionUsuariosFrame(JFrame anterior) {
        super("Clientes Registrados", anterior);
    }

    @Override
    protected String[] columnas() {
        return new String[]{"Nombre", "Apellido", "Tel\u00e9fono", "Correo electr\u00f3nico", "Usuario"};
    }

    @Override
    protected List<Usuario> cargarDatos() throws SQLException {
        return dao.listar();
    }

    @Override
    protected void agregarBotones(JPanel panel) {
        JButton btnNuevo = Estilo.boton("NUEVO", new IconoMas(16, Color.WHITE));
        JButton btnActualizar = Estilo.boton("ACTUALIZAR");
        JButton btnEliminar = Estilo.botonPeligro("ELIMINAR", new IconoEliminar(14, Color.WHITE));
        panel.add(btnNuevo);
        panel.add(btnActualizar);
        panel.add(btnEliminar);

        btnNuevo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // "this" (la ventana) se pasa como observador: patron OBSERVER
                new FormularioUsuarioDialog(GestionUsuariosFrame.this, null, GestionUsuariosFrame.this)
                        .setVisible(true);
            }
        });
        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editar(seleccionado());
            }
        });
        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminar(seleccionado());
            }
        });
    }

    @Override
    protected void alHacerClic(Usuario u, int clics) {
        if (clics == 2) {
            editar(u);
        }
    }

    private void editar(Usuario u) {
        if (u != null) {
            new FormularioUsuarioDialog(this, u, this).setVisible(true);
        }
    }

    private void eliminar(Usuario u) {
        if (u == null) return;
        int r = JOptionPane.showConfirmDialog(this,
                "\u00bfSeguro que desea eliminar a " + u.getNombreCompleto() + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            dao.eliminar(u.getId());
            if (Sesion.getInstancia().esUsuarioActual(u)) { // se elimino a si mismo
                JOptionPane.showMessageDialog(this, "Elimin\u00f3 su propio usuario. Se cerrar\u00e1 la sesi\u00f3n.");
                cerrarSesion();
                return;
            }
            datosActualizados(); // la tabla se actualiza automaticamente
        } catch (SQLException ex) {
            mostrarError("Error de base de datos: " + ex.getMessage());
        }
    }
}
