package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import modelo.Entidad;
import vista.iconos.IconoFlecha;

/**
 * ABSTRACCION + HERENCIA + POLIMORFISMO:
 * Ventana generica con un listado en tabla. GestionUsuariosFrame y
 * GestionProductosFrame heredan de ella y solo indican sus columnas,
 * de donde cargar los datos y sus botones.
 *
 * Usa el POLIMORFISMO de Entidad.toFila(): la tabla se llena sin saber
 * si cada fila es un Usuario o un Producto.
 *
 * Implementa ObservadorDatos (patron OBSERVER): cuando un formulario guarda
 * o elimina, llama a datosActualizados() y la tabla se recarga sola.
 */
public abstract class VentanaTabla<T extends Entidad> extends VentanaBase implements ObservadorDatos {
    private final JFrame ventanaAnterior;
    private final String titulo;
    protected List<T> datos = new ArrayList<>();
    protected DefaultTableModel modelo;
    protected JTable tabla;
    private JLabel lblTotal;

    protected VentanaTabla(String titulo, JFrame ventanaAnterior) {
        super(titulo);
        this.titulo = titulo;
        this.ventanaAnterior = ventanaAnterior;
        // Cerrar con la X equivale a volver a la ventana anterior
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                volver();
            }
        });
    }

    // ---------- Pasos que cada subclase debe definir ----------
    protected abstract String[] columnas();
    protected abstract List<T> cargarDatos() throws SQLException;
    protected abstract void agregarBotones(JPanel panel);
    /** Que hacer al hacer clic sobre una fila. */
    protected abstract void alHacerClic(T elemento, int clics);

    @Override
    protected final void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout(0, 15));
        raiz.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        raiz.setPreferredSize(new Dimension(920, 560));

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(Estilo.titulo(titulo), BorderLayout.WEST);
        lblTotal = new JLabel();
        lblTotal.setForeground(Estilo.GRIS);
        norte.add(lblTotal, BorderLayout.EAST);

        modelo = new DefaultTableModel(columnas(), 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Estilo.estilizarTabla(tabla);
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tabla.rowAtPoint(e.getPoint());
                if (fila >= 0 && fila < datos.size()) {
                    alHacerClic(datos.get(fila), e.getClickCount());
                }
            }
        });
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.AZUL_OSCURO, 1));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        agregarBotones(sur);
        JButton btnVolver = Estilo.boton("Volver", new IconoFlecha(22, Color.WHITE));
        btnVolver.setToolTipText("Volver a la ventana anterior");
        btnVolver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                volver();
            }
        });
        sur.add(btnVolver);

        raiz.add(norte, BorderLayout.NORTH);
        raiz.add(scroll, BorderLayout.CENTER);
        raiz.add(sur, BorderLayout.SOUTH);
        setContentPane(raiz);

        datosActualizados();
    }

    /** OBSERVER: recarga la tabla con los datos actuales. */
    @Override
    public void datosActualizados() {
        try {
            datos = cargarDatos();
            modelo.setRowCount(0);
            for (T t : datos) {
                modelo.addRow(t.toFila()); // POLIMORFISMO
            }
            lblTotal.setText("Total: " + datos.size() + " registro(s)");
        } catch (SQLException ex) {
            mostrarError("Error de base de datos: " + ex.getMessage());
        }
    }

    /** Devuelve el elemento seleccionado o muestra un aviso si no hay ninguno. */
    protected T seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= datos.size()) {
            JOptionPane.showMessageDialog(this, "Seleccione un registro de la tabla",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return datos.get(fila);
    }

    /** Boton "volver": cierra esta ventana y muestra la anterior. */
    protected void volver() {
        dispose();
        if (ventanaAnterior != null) {
            ventanaAnterior.setVisible(true);
        }
    }

    /** Cierra esta ventana y la anterior y vuelve al login. */
    protected void cerrarSesion() {
        util.Sesion.getInstancia().cerrar();
        dispose();
        if (ventanaAnterior != null) {
            ventanaAnterior.dispose();
        }
        new LoginFrame().mostrar();
    }

    protected void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
