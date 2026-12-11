package vista.iconos;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;

/** HERENCIA: icono de persona (cabeza + hombros) para el boton Usuarios. */
public class IconoUsuario extends IconoBase {
    public IconoUsuario(int tamano, Color color) { super(tamano, color); }

    @Override
    protected void dibujar(Graphics2D g, int s) {
        g.draw(new Ellipse2D.Double(s * 0.32, s * 0.08, s * 0.36, s * 0.36));
        g.draw(new Arc2D.Double(s * 0.14, s * 0.52, s * 0.72, s * 0.70, 0, 180, Arc2D.OPEN));
        g.drawLine((int) (s * 0.14), (int) (s * 0.87), (int) (s * 0.86), (int) (s * 0.87));
    }
}
