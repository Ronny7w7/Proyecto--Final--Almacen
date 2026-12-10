package vista;

import dao.DAOFactory;
import dao.UsuarioDAO;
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
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import modelo.Usuario;

/**
 * Formulario reutilizado para REGISTRAR un usuario (existente == null)
 * y para ACTUALIZAR uno existente.
 * Al terminar avisa al ObservadorDatos (patron OBSERVER) para refrescar la tabla.
 */
public class FormularioUsuarioDialog extends JDialog {
    private final UsuarioDAO dao = DAOFactory.crearUsuarioDAO(); // patron FACTORY
    private final Usuario existente;
    private final ObservadorDatos observador;

    private final JTextField txtUsuario = Estilo.campoTexto();
    private final JTextField txtNombre = Estilo.campoTexto();
    private final JTextField txtApellido = Estilo.campoTexto();
    private final JTextField txtTelefono = Estilo.campoTexto();
    private final JTextField txtCorreo = Estilo.campoTexto();
    private final JPasswordField txtPass = Estilo.campoClave();
    private final JPasswordField txtConfirmar = Estilo.campoClave();

    public FormularioUsuarioDialog(Window owner, Usuario existente, ObservadorDatos observador) {
        super(owner, existente == null ? "Registro" : "Actualizar usuario", ModalityType.APPLICATION_MODAL);
        this.existente = existente;
        this.observador = observador;
        construir();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private boolean esEdicion() {
        return existente != null;
    }

    private void construir() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Estilo.AZUL_CLARO);
        p.setBorder(BorderFactory.createEmptyBorder(22, 30, 22, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        p.add(Estilo.titulo(esEdicion() ? "ACTUALIZAR USUARIO" : "REGISTRO"), g);
        g.gridwidth = 1;

        String sufijo = esEdicion() ? " (vacía = no cambiar)" : "";
        Object[][] filas = {
            {"Nombre de Usuario", txtUsuario},
            {"Nombre", txtNombre},
            {"Apellido", txtApellido},
            {"Número de teléfono", txtTelefono},
            {"Correo electrónico", txtCorreo},
            {"Contraseña" + sufijo, txtPass},
            {"Confirmar contraseña", txtConfirmar}
        };
        int y = 1;
        for (Object[] f : filas) {
            g.gridx = 0;
            g.gridy = y;
            g.weightx = 0;
            JLabel l = Estilo.etiqueta((String) f[0]);
            p.add(l, g);
            g.gridx = 1;
            g.weightx = 1;
            p.add((JComponent) f[1], g);
            y++;
        }

        JButton btnGuardar = Estilo.boton(esEdicion() ? "Guardar cambios" : "Registrar");
        JButton btnCancelar = Estilo.boton("Cancelar", null, Estilo.GRIS, Estilo.AZUL_MEDIO);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        g.gridx = 0;
        g.gridy = y;
        g.gridwidth = 2;
        g.insets = new Insets(16, 5, 0, 5);
        p.add(botones, g);
        setContentPane(p);
        getRootPane().setDefaultButton(btnGuardar);

        if (esEdicion()) {
            txtUsuario.setText(existente.getNombreUsuario());
            txtNombre.setText(existente.getNombre());
            txtApellido.setText(existente.getApellido());
            txtTelefono.setText(existente.getTelefono());
            txtCorreo.setText(existente.getCorreo());
        }
        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardar();
            }
        });
        btnCancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private void guardar() {
        String usuario = txtUsuario.getText().trim();
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();
        String pass = new String(txtPass.getPassword());
        String conf = new String(txtConfirmar.getPassword());

        // Todos los campos son obligatorios: se indica cual(es) falta(n)
        List<String> faltan = new ArrayList<>();
        if (usuario.isEmpty()) faltan.add("Nombre de usuario");
        if (nombre.isEmpty()) faltan.add("Nombre");
        if (apellido.isEmpty()) faltan.add("Apellido");
        if (telefono.isEmpty()) faltan.add("Número de teléfono");
        if (correo.isEmpty()) faltan.add("Correo electrónico");
        if (!esEdicion() && pass.isEmpty()) faltan.add("Contraseña");
        if (!esEdicion() && conf.isEmpty()) faltan.add("Confirmar contraseña");
        if (!faltan.isEmpty()) {
            StringBuilder sb = new StringBuilder("Falta llenar el siguiente campo:");
            if (faltan.size() > 1) sb = new StringBuilder("Faltan llenar los siguientes campos:");
            for (String f : faltan) sb.append("\n  • ").append(f);
            error(sb.toString());
            return;
        }
        if (!telefono.matches("[0-9+\\-\\s()]{7,20}")) {
            error("El número de teléfono no es válido");
            return;
        }
        if (!correo.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            error("El correo electrónico no es válido");
            return;
        }
        if (!pass.equals(conf)) {
            error("La contraseña y la confirmación de la contraseña no coinciden");
            return;
        }

        try {
            int idExcluido = esEdicion() ? existente.getId() : -1;
            if (dao.existeUsuario(usuario, idExcluido)) {
                error("El nombre de usuario \"" + usuario + "\" ya está en uso");
                return;
            }
            Usuario u = new Usuario(idExcluido, usuario, nombre, apellido, telefono, correo, pass);
            if (esEdicion()) {
                dao.actualizar(u); // si pass esta vacio, no se cambia la contrasena
                JOptionPane.showMessageDialog(this, "Usuario actualizado correctamente");
            } else {
                dao.insertar(u);
                JOptionPane.showMessageDialog(this, "Usuario registrado correctamente.\nYa puede iniciar sesión.");
            }
            dispose();
            if (observador != null) observador.datosActualizados(); // OBSERVER: refresca la tabla
        } catch (SQLException ex) {
            error("Error de base de datos: " + ex.getMessage());
        }
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
