package vista;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Colores, fuentes y "fabricas" de componentes para que todas las ventanas
 * tengan el mismo aspecto (basado en el mockup del PDF).
 */
public final class Estilo {
    public static final Color AZUL_OSCURO = new Color(0x2F, 0x55, 0x97);
    public static final Color AZUL_HOVER = new Color(0x3D, 0x6B, 0xBD);
    public static final Color AZUL_MEDIO = new Color(0x44, 0x72, 0xC4);
    public static final Color AZUL_CLARO = new Color(0xB4, 0xC7, 0xE7);
    public static final Color FILA_ALTERNA = new Color(0xE9, 0xEF, 0xF8);
    public static final Color FONDO = new Color(0xF4, 0xF7, 0xFC);
    public static final Color TEXTO = new Color(0x1F, 0x2A, 0x44);
    public static final Color GRIS = new Color(0x6B, 0x77, 0x8C);
    public static final Color ROJO = new Color(0xC0, 0x39, 0x2B);
    public static final Color ROJO_HOVER = new Color(0xD9, 0x4C, 0x3D);

    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FUENTE_NEGRITA = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FUENTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 12);

    private Estilo() { }

    /** Ajustes globales de Swing (fuentes de los mensajes, etc.). */
    public static void configurarGlobal() {
        UIManager.put("OptionPane.messageFont", FUENTE_NORMAL);
        UIManager.put("OptionPane.buttonFont", FUENTE_NEGRITA);
        UIManager.put("Label.font", FUENTE_NORMAL);
        UIManager.put("TextField.font", FUENTE_NORMAL);
        UIManager.put("PasswordField.font", FUENTE_NORMAL);
        UIManager.put("Button.select", AZUL_MEDIO);
        UIManager.put("Panel.background", FONDO);
        UIManager.put("OptionPane.background", FONDO);
    }

    public static JButton boton(String texto) {
        return boton(texto, null, AZUL_OSCURO, AZUL_HOVER);
    }

    public static JButton boton(String texto, Icon icono) {
        return boton(texto, icono, AZUL_OSCURO, AZUL_HOVER);
    }

    public static JButton botonPeligro(String texto, Icon icono) {
        return boton(texto, icono, ROJO, ROJO_HOVER);
    }

    /** Crea un boton plano con color de fondo y efecto al pasar el mouse. */
    public static JButton boton(String texto, Icon icono, final Color fondo, final Color hover) {
        final JButton b = new JButton(texto, icono);
        b.setFont(FUENTE_NEGRITA);
        b.setBackground(fondo);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setIconTextGap(8);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e) { b.setBackground(fondo); }
        });
        return b;
    }

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FUENTE_TITULO);
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FUENTE_NEGRITA);
        l.setForeground(TEXTO);
        return l;
    }

    private static Border bordeCampo() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AZUL_CLARO, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8));
    }

    public static JTextField campoTexto() {
        JTextField t = new JTextField(20);
        t.setFont(FUENTE_NORMAL);
        t.setBorder(bordeCampo());
        return t;
    }

    /** Campo de contrasena: el texto escrito se oculta con puntos. */
    public static JPasswordField campoClave() {
        JPasswordField t = new JPasswordField(20);
        t.setFont(FUENTE_NORMAL);
        t.setEchoChar('\u2022');
        t.setBorder(bordeCampo());
        return t;
    }

    /** Aplica el estilo del mockup a una tabla: encabezado azul y filas alternas. */
    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(FUENTE_NORMAL);
        tabla.setRowHeight(30);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(AZUL_CLARO);
        tabla.setSelectionBackground(AZUL_CLARO);
        tabla.setSelectionForeground(TEXTO);
        tabla.setFillsViewportHeight(true);
        tabla.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = tabla.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setBackground(AZUL_MEDIO);
                l.setForeground(Color.WHITE);
                l.setFont(FUENTE_NEGRITA);
                l.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return l;
            }
        });

        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, false, r, c);
                if (!sel) {
                    l.setBackground(r % 2 == 0 ? Color.WHITE : FILA_ALTERNA);
                    l.setForeground(TEXTO);
                }
                l.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return l;
            }
        });
    }
}
