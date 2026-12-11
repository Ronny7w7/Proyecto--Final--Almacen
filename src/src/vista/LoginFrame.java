package vista;

import dao.DAOFactory;
import dao.UsuarioDAO;
import db.ConexionDB;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import modelo.Usuario;
import util.Sesion;
import vista.iconos.IconoCaja;

/**
 * Pantalla de LOGIN.
 * HERENCIA: extiende VentanaBase. POLIMORFISMO: implementa construirInterfaz().
 */
public class LoginFrame extends VentanaBase {
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JLabel lblEstado;

    public LoginFrame() {
        super("Login");
    }

    @Override
    protected void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setPreferredSize(new Dimension(780, 480));

        // ----- Panel izquierdo (marca) -----
        JPanel marca = new JPanel(new GridBagLayout());
        marca.setBackground(Estilo.AZUL_OSCURO);
        marca.setPreferredSize(new Dimension(320, 480));
        JPanel textoMarca = new JPanel();
        textoMarca.setOpaque(false);
        textoMarca.setLayout(new BoxLayout(textoMarca, BoxLayout.Y_AXIS));
        JLabel icono = new JLabel(new IconoCaja(110, Color.WHITE));
        JLabel nombre = new JLabel("Almac\u00e9n ITLA");
        nombre.setFont(new Font("Segoe UI", Font.BOLD, 28));
        nombre.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Sistema de gesti\u00f3n de productos");
        sub.setFont(Estilo.FUENTE_NORMAL);
        sub.setForeground(Estilo.AZUL_CLARO);
        for (JComponent c : new JComponent[]{icono, nombre, sub}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
            textoMarca.add(c);
            textoMarca.add(Box.createVerticalStrut(10));
        }
        marca.add(textoMarca);

        // ----- Tarjeta de login (como el mockup) -----
        JPanel derecha = new JPanel(new GridBagLayout());
        derecha.setBackground(Estilo.FONDO);
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Estilo.AZUL_CLARO);
        card.setBorder(BorderFactory.createEmptyBorder(28, 32, 24, 32));

        txtUsuario = Estilo.campoTexto();
        txtPassword = Estilo.campoClave(); // la contrasena se oculta al escribir
        JButton btnEntrar = Estilo.boton("Entrar");
        JButton btnRegistro = new JButton("\u00bfNo tienes cuenta? Registrarse");
        btnRegistro.setFont(Estilo.FUENTE_NEGRITA);
        btnRegistro.setForeground(Estilo.AZUL_OSCURO);
        btnRegistro.setBorderPainted(false);
        btnRegistro.setContentAreaFilled(false);
        btnRegistro.setFocusPainted(false);
        btnRegistro.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        card.add(Estilo.titulo("LOGIN"));
        card.add(Box.createVerticalStrut(18));
        card.add(Estilo.etiqueta("Nombre de Usuario"));
        card.add(Box.createVerticalStrut(4));
        card.add(txtUsuario);
        card.add(Box.createVerticalStrut(12));
        card.add(Estilo.etiqueta("Contrase\u00f1a"));
        card.add(Box.createVerticalStrut(4));
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(20));
        card.add(btnEntrar);
        card.add(Box.createVerticalStrut(6));
        card.add(btnRegistro);
        for (Component c : card.getComponents()) {
            ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        txtUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnEntrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        card.setPreferredSize(new Dimension(330, 340));
        derecha.add(card);

        lblEstado = new JLabel("Conectando a la base de datos...", SwingConstants.CENTER);
        lblEstado.setFont(Estilo.FUENTE_PEQUENA);
        lblEstado.setForeground(Estilo.GRIS);
        lblEstado.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        JPanel ladoDerecho = new JPanel(new BorderLayout());
        ladoDerecho.add(derecha, BorderLayout.CENTER);
        ladoDerecho.add(lblEstado, BorderLayout.SOUTH);

        raiz.add(marca, BorderLayout.WEST);
        raiz.add(ladoDerecho, BorderLayout.CENTER);
        setContentPane(raiz);
        getRootPane().setDefaultButton(btnEntrar);

        btnEntrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                iniciarSesion();
            }
        });
        btnRegistro.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FormularioUsuarioDialog(LoginFrame.this, null, null).setVisible(true);
            }
        });

        verificarConexion();
    }

    /** Conecta en segundo plano para que la ventana no se congele. */
    private void verificarConexion() {
        new SwingWorker<ConexionDB.Origen, Void>() {
            @Override
            protected ConexionDB.Origen doInBackground() {
                return ConexionDB.getInstancia().getOrigen();
            }

            @Override
            protected void done() {
                try {
                    ConexionDB.Origen o = get();
                    boolean ok = o != ConexionDB.Origen.ARCHIVO;
                    lblEstado.setText((ok ? "\u25cf Conectado a: " : "\u25cf Sin MySQL, usando: ")
                            + o.getDescripcion());
                    lblEstado.setForeground(ok ? new Color(0x2E, 0x7D, 0x32) : new Color(0xB2, 0x6A, 0x00));
                    if (!ok) lblEstado.setToolTipText(ConexionDB.getInstancia().getUltimoError());
                } catch (Exception ex) {
                    lblEstado.setText("Error de conexi\u00f3n: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void iniciarSesion() {
        String usuario = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (usuario.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Debe ingresar su usuario y contrase\u00f1a, si no est\u00e1 registrado debe registrarse",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            UsuarioDAO dao = DAOFactory.crearUsuarioDAO(); // Factory: no sabemos si es MySQL o archivo
            Usuario u = dao.autenticar(usuario, pass);
            if (u != null) {
                Sesion.getInstancia().iniciar(u);
                dispose(); // se cierra la ventana de login
                new MenuPrincipalFrame().mostrar();
            } else {
                JOptionPane.showMessageDialog(this, "Usuario o contrase\u00f1a incorrectos",
                        "Error", JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de base de datos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
