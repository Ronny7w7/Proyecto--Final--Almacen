package vista.iconos;

import java.awt.Color;
import java.awt.Graphics2D;

/** HERENCIA: icono + (boton Nuevo). */
public class IconoMas extends IconoBase {
    public IconoMas(int tamano, Color color) { super(tamano, color); }

    @Override
    protected void dibujar(Graphics2D g, int s) {
        int a = (int) (s * 0.2), b = (int) (s * 0.8), m = s / 2;
        g.drawLine(m, a, m, b);
        g.drawLine(a, m, b, m);
    }
}
