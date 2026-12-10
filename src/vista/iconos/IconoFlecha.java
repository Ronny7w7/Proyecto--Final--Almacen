package vista.iconos;

import java.awt.Color;
import java.awt.Graphics2D;

/** HERENCIA: flecha hacia la izquierda (boton volver). */
public class IconoFlecha extends IconoBase {
    public IconoFlecha(int tamano, Color color) { super(tamano, color); }

    @Override
    protected void dibujar(Graphics2D g, int s) {
        int m = s / 2;
        g.drawLine(2, m, s - 2, m);
        g.drawLine(2, m, s / 3, m - s / 4);
        g.drawLine(2, m, s / 3, m + s / 4);
    }
}
