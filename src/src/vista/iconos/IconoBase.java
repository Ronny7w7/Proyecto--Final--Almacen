package vista.iconos;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/**
 * ABSTRACCION + HERENCIA + POLIMORFISMO:
 * Clase abstracta para todos los iconos del sistema (se dibujan con Java2D,
 * no hacen falta imagenes). Cada subclase solo implementa dibujar().
 *
 * PATRON DE DISENO: TEMPLATE METHOD
 * paintIcon() hace siempre lo mismo (activar suavizado, color, grosor, mover el origen)
 * y luego llama al paso variable dibujar(), que cada icono sobrescribe.
 */
public abstract class IconoBase implements Icon {
    private final int tamano;
    private final Color color;

    protected IconoBase(int tamano, Color color) {
        this.tamano = tamano;
        this.color = color;
    }

    @Override
    public final void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(Math.max(1.5f, tamano / 18f),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        dibujar(g2, tamano);
        g2.dispose();
    }

    /** Paso variable del Template Method: cada icono se dibuja a su manera. */
    protected abstract void dibujar(Graphics2D g, int s);

    @Override public int getIconWidth() { return tamano; }
    @Override public int getIconHeight() { return tamano; }
}
