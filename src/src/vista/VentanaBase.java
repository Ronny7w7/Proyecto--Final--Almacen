package vista;

import javax.swing.JFrame;

/**
 * ABSTRACCION + HERENCIA: clase abstracta de la que heredan TODAS las ventanas
 * (Login, Menu principal, Gestion de usuarios, Gestion de productos).
 *
 * PATRON DE DISENO: TEMPLATE METHOD (Metodo plantilla)
 * mostrar() define los pasos fijos: construir -> ajustar tamano -> centrar -> mostrar.
 * El paso construirInterfaz() es abstracto y cada ventana lo implementa
 * a su manera (POLIMORFISMO).
 */
public abstract class VentanaBase extends JFrame {

    protected VentanaBase(String titulo) {
        super(titulo + " - Almac\u00e9n ITLA");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Estilo.FONDO);
    }

    /** Paso variable: cada ventana construye su propia interfaz. */
    protected abstract void construirInterfaz();

    /** Metodo plantilla (final: las subclases no lo pueden cambiar). */
    public final void mostrar() {
        construirInterfaz();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
        setVisible(true);
    }
}
