package vista;

import dao.ProductoDAO;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import modelo.Producto;
import vista.iconos.IconoEliminar;
import vista.iconos.IconoGuardar;

/**
 * VENTANA EMERGENTE DEL PRODUCTO.
 * - Si producto == null: formulario para registrar un producto NUEVO (boton Guardar).
 * - Si no: muestra los datos del producto seleccionado con los botones Guardar y Eliminar.
 * Al guardar o eliminar se cierra la ventana y avisa al observador (patron OBSERVER)
 * para que el listado se actualice automaticamente.
 */
public class ProductoDialog extends JDialog {
    private final ProductoDAO dao;
    private final Producto producto;
    private final ObservadorDatos observador;

    private final JTextField txtNombre = Estilo.campoTexto();
    private final JTextField txtMarca = Estilo.campoTexto();
    private final JTextField txtCategoria = Estilo.campoTexto();
    private final JTextField txtPrecio = Estilo.campoTexto();
    private final JTextField txtCantidad = Estilo.campoTexto();

    public ProductoDialog(Window owner, ProductoDAO dao, Producto producto, ObservadorDatos observador) {
        super(owner, producto == null ? "Nuevo producto" : "Editar producto", ModalityType.APPLICATION_MODAL);
        this.dao = dao;
        this.producto = producto;
        this.observador = observador;
        construir();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private boolean esEdicion() {
        return producto != null;
    }

    private void construir() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Estilo.AZUL_CLARO);
        p.setBorder(BorderFactory.createEmptyBorder(22, 30, 22, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.gridy = 0;
        g.weightx = 1;
        p.add(Estilo.titulo(esEdicion() ? "Editar producto" : "Nuevo producto"), g);

        Object[][] campos = {
            {"Nombre", txtNombre},
            {"Marca", txtMarca},
            {"Categor\u00eda", txtCategoria},
            {"Precio (RD$)", txtPrecio},
            {"Cantidad Disponible", txtCantidad}
        };
        int y = 1;
        for (Object[] c : campos) {
            g.gridy = y++;
            g.insets = new Insets(8, 4, 2, 4);
            p.add(Estilo.etiqueta((String) c[0]), g);
            g.gridy = y++;
            g.insets = new Insets(0, 4, 2, 4);
            p.add((JTextField) c[1], g);
        }

        JButton btnGuardar = Estilo.boton("Guardar", new IconoGuardar(18, Color.WHITE));
        btnGuardar.setToolTipText("Guardar cambios");
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        botones.setOpaque(false);
        botones.add(btnGuardar);
        if (esEdicion()) {
            JButton btnEliminar = Estilo.botonPeligro("Eliminar", new IconoEliminar(16, Color.WHITE));
            btnEliminar.setToolTipText("Eliminar producto");
            botones.add(btnEliminar);
            btnEliminar.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    eliminar();
                }
            });
        }
        g.gridy = y;
        g.insets = new Insets(20, 4, 0, 4);
        p.add(botones, g);
        setContentPane(p);
        getRootPane().setDefaultButton(btnGuardar);

        if (esEdicion()) {
            txtNombre.setText(producto.getNombre());
            txtMarca.setText(producto.getMarca());
            txtCategoria.setText(producto.getCategoria());
            double precio = producto.getPrecio();
            txtPrecio.setText(precio == Math.floor(precio)
                    ? String.valueOf((long) precio) : String.format(java.util.Locale.US, "%.2f", precio));
            txtCantidad.setText(String.valueOf(producto.getCantidad()));
        }
        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardar();
            }
        });
    }

    private void guardar() {
        String nombre = txtNombre.getText().trim();
        String marca = txtMarca.getText().trim();
        String categoria = txtCategoria.getText().trim();
        String precioTxt = txtPrecio.getText().trim().replace(",", "");
        String cantidadTxt = txtCantidad.getText().trim();

        List<String> faltan = new ArrayList<>();
        if (nombre.isEmpty()) faltan.add("Nombre");
        if (marca.isEmpty()) faltan.add("Marca");
        if (categoria.isEmpty()) faltan.add("Categor\u00eda");
        if (precioTxt.isEmpty()) faltan.add("Precio");
        if (cantidadTxt.isEmpty()) faltan.add("Cantidad disponible");
        if (!faltan.isEmpty()) {
            StringBuilder sb = new StringBuilder("Debe llenar:");
            for (String f : faltan) sb.append("\n  \u2022 ").append(f);
            error(sb.toString());
            return;
        }

        double precio;
        int cantidad;
        try {
            precio = Double.parseDouble(precioTxt);
        } catch (NumberFormatException ex) {
            error("El precio debe ser un n\u00famero (ej. 150.50)");
            return;
        }
        try {
            cantidad = Integer.parseInt(cantidadTxt);
        } catch (NumberFormatException ex) {
            error("La cantidad debe ser un n\u00famero entero (ej. 25)");
            return;
        }

        try {
            // El constructor de Producto valida que no haya negativos (ENCAPSULAMIENTO)
            Producto nuevo = new Producto(esEdicion() ? producto.getId() : 0,
                    nombre, marca, categoria, precio, cantidad);
            if (esEdicion()) {
                dao.actualizar(nuevo);
            } else {
                dao.insertar(nuevo);
            }
            dispose(); // se cierra la ventana
            observador.datosActualizados(); // OBSERVER: el listado se actualiza solo
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        } catch (SQLException ex) {
            error("Error de base de datos: " + ex.getMessage());
        }
    }

    private void eliminar() {
        int r = JOptionPane.showConfirmDialog(this,
                "\u00bfEliminar el producto \"" + producto.getNombre() + "\"?",
                "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            dao.eliminar(producto.getId());
            dispose(); // se cierra la ventana
            observador.datosActualizados(); // OBSERVER: el listado se actualiza solo
        } catch (SQLException ex) {
            error("Error de base de datos: " + ex.getMessage());
        }
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
