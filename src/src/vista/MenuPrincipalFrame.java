package vista;

import db.ConexionDB;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import modelo.Usuario;
import util.Sesion;
import vista.iconos.IconoCaja;
import vista.iconos.IconoUsuario;

/**
 * PANTALLA PRINCIPAL: dos botones grandes con iconos (Usuarios y Productos)
 * y el boton CERRAR SESION.
 * HERENCIA: extiende VentanaBase. POLIMORFISMO: implementa construirInterfaz().
 */
public class MenuPrincipalFrame extends VentanaBase {

    public MenuPrincipalFrame() {
        super("Men\u00fa principal");
    }

    @Override
    protected void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout(0, 20));
        raiz.setBorder(BorderFactory.createEmptyBorder(25, 35, 30, 35));
        raiz.setPreferredSize(new Dimension(720, 440));

        // ----- Encabezado: saludo + cerrar sesion -----
        Usuario u = Sesion.getInstancia().getUsuarioActual();
        JPanel norte = new JPanel(new BorderLayout());
        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.add(Estilo.titulo("Bienvenido, " + (u != null ? u.getNombre() : "")));
        JLabel origen = new JLabel("Datos en: " + ConexionDB.getInstancia().getOrigen().getDescripcion());
        origen.setFont(Estilo.FUENTE_PEQUENA);
        origen.setForeground(Estilo.GRIS);
        textos.add(origen);
        JButton btnCerrar = Estilo.boton("CERRAR SESI\u00d3N");
        JPanel contCerrar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        contCerrar.add(btnCerrar);
        norte.add(textos, BorderLayout.WEST);
        norte.add(contCerrar, BorderLayout.EAST);

        // ----- Botones grandes con iconos -----
        JButton btnUsuarios = botonGrande("Usuarios", new IconoUsuario(90, Estilo.AZUL_OSCURO));
        JButton btnProductos = botonGrande("Productos", new IconoCaja(90, Estilo.AZUL_OSCURO));
        JPanel centro = new JPanel(new GridLayout(1, 2, 30, 0));
        centro.add(btnUsuarios);
        centro.add(btnProductos);

        raiz.add(norte, BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        setContentPane(raiz);

        btnUsuarios.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
                new GestionUsuariosFrame(MenuPrincipalFrame.this).mostrar();
            }
        });
        btnProductos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
                new GestionProductosFrame(MenuPrincipalFrame.this).mostrar();
            }
        });
        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Sesion.getInstancia().cerrar();
                dispose();
                new LoginFrame().mostrar(); // al cerrar sesion se muestra de nuevo el login
            }
        });
    }

    private JButton botonGrande(String texto, Icon icono) {
        JButton b = Estilo.boton(texto, icono, Estilo.AZUL_CLARO, new Color(0xA3, 0xBA, 0xE2));
        b.setForeground(Estilo.TEXTO);
        b.setFont(new Font("Segoe UI", Font.BOLD, 22));
        b.setVerticalTextPosition(SwingConstants.BOTTOM);
        b.setHorizontalTextPosition(SwingConstants.CENTER);
        b.setIconTextGap(18);
        b.setBorderPainted(true);
        b.setBorder(BorderFactory.createLineBorder(Estilo.AZUL_OSCURO, 2));
        return b;
    }
}
