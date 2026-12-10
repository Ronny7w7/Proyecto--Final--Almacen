package vista.iconos;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

/** HERENCIA: icono de disquete (boton Guardar). */
public class IconoGuardar extends IconoBase {
    public IconoGuardar(int tamano, Color color) { super(tamano, color); }

    @Override
    protected void dibujar(Graphics2D g, int s) {
        Path2D p = new Path2D.Double();
        p.moveTo(s * 0.12, s * 0.12);
        p.lineTo(s * 0.72, s * 0.12);
        p.lineTo(s * 0.88, s * 0.28);
        p.lineTo(s * 0.88, s * 0.88);
        p.lineTo(s * 0.12, s * 0.88);
        p.closePath();
        g.draw(p);
        g.drawRect((int) (s * 0.30), (int) (s * 0.12), (int) (s * 0.36), (int) (s * 0.22));
        g.drawRect((int) (s * 0.26), (int) (s * 0.52), (int) (s * 0.48), (int) (s * 0.36));
    }
}
