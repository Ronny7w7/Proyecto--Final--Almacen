package util;

import modelo.Usuario;

/**
 * PATRON DE DISENO: SINGLETON
 * Guarda el usuario que inicio sesion. Hay una sola sesion activa en la aplicacion.
 */
public final class Sesion {
    private static Sesion instancia;
    private Usuario usuarioActual;

    private Sesion() { }

    public static synchronized Sesion getInstancia() {
        if (instancia == null) {
            instancia = new Sesion();
        }
        return instancia;
    }

    public void iniciar(Usuario u) { usuarioActual = u; }
    public void cerrar() { usuarioActual = null; }
    public Usuario getUsuarioActual() { return usuarioActual; }

    public boolean esUsuarioActual(Usuario u) {
        return usuarioActual != null && u != null && usuarioActual.getId() == u.getId();
    }
}
