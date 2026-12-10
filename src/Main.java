import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import vista.Estilo;
import vista.LoginFrame;

/**
 * PROYECTO FINAL: Sistema de Gestion de Productos de Almacen.
 * Punto de entrada: aplica el estilo y abre la ventana de Login.
 */
public class Main {
    public static void main(String[] args) {
        try {
            // Look & Feel multiplataforma: respeta los colores personalizados de los botones
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignorada) {
            // si falla se usa el look and feel por defecto
        }
        Estilo.configurarGlobal();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().mostrar();
            }
        });
    }
}
