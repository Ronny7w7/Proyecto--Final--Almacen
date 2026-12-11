package vista;

/**
 * ==========================================================================
 * PATRON DE DISENO: OBSERVER (Observador)
 * --------------------------------------------------------------------------
 * Las ventanas con listados (GestionUsuariosFrame y GestionProductosFrame)
 * implementan esta interfaz y "se suscriben" a los formularios.
 * Cuando un formulario guarda, actualiza o elimina, avisa al observador
 * llamando a datosActualizados() y la tabla se recarga AUTOMATICAMENTE.
 * ==========================================================================
 */
public interface ObservadorDatos {
    void datosActualizados();
}
