package vista.iconos;

import java.awt.Color;
import java.awt.Graphics2D;

/** HERENCIA: icono X (boton Eliminar). */
public class IconoEliminar extends IconoBase {
    public IconoEliminar(int tamano, Color color) { super(tamano, color); }

    @Override
    protected void dibujar(Graphics2D g, int s) {
        int a = (int) (s * 0.2), b = (int) (s * 0.8);
        g.drawLine(a, a, b, b);
        g.drawLine(b, a, a, b);
    }
}
