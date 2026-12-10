package vista.iconos;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;

/** HERENCIA: icono de caja con flechas circulares (inventario) para el boton Productos. */
public class IconoCaja extends IconoBase {
    public IconoCaja(int tamano, Color color) { super(tamano, color); }

    @Override
    protected void dibujar(Graphics2D g, int s) {
        // Caja en perspectiva
        Path2D caja = new Path2D.Double();
        caja.moveTo(s * 0.50, s * 0.30);
        caja.lineTo(s * 0.70, s * 0.40);
        caja.lineTo(s * 0.70, s * 0.62);
        caja.lineTo(s * 0.50, s * 0.72);
        caja.lineTo(s * 0.30, s * 0.62);
        caja.lineTo(s * 0.30, s * 0.40);
        caja.closePath();
        g.draw(caja);
        g.drawLine((int) (s * 0.30), (int) (s * 0.40), (int) (s * 0.50), (int) (s * 0.50));
        g.drawLine((int) (s * 0.70), (int) (s * 0.40), (int) (s * 0.50), (int) (s * 0.50));
        g.drawLine((int) (s * 0.50), (int) (s * 0.50), (int) (s * 0.50), (int) (s * 0.72));
        // Flechas circulares alrededor
        g.draw(new Arc2D.Double(s * 0.08, s * 0.08, s * 0.84, s * 0.84, 100, 150, Arc2D.OPEN));
        g.draw(new Arc2D.Double(s * 0.08, s * 0.08, s * 0.84, s * 0.84, 280, 150, Arc2D.OPEN));
        flecha(g, s * 0.79, s * 0.16, s);
        flecha(g, s * 0.21, s * 0.84, -s);
    }

    private void flecha(Graphics2D g, double x, double y, double s) {
        double d = s * 0.08;
        g.drawLine((int) x, (int) y, (int) (x + d), (int) (y + d * 0.2));
        g.drawLine((int) x, (int) y, (int) (x + d * 0.1), (int) (y + d));
    }
}
