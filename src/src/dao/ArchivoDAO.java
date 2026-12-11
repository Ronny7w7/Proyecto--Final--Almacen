package dao;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import modelo.Entidad;

/**
 * ABSTRACCION + HERENCIA: clase base abstracta y generica para guardar
 * cualquier Entidad en un archivo (respaldo cuando no hay MySQL).
 * UsuarioDAOArchivo y ProductoDAOArchivo heredan de ella.
 *
 * PATRON DE DISENO: TEMPLATE METHOD (Metodo plantilla)
 * actualizar() define los pasos fijos (leer, reemplazar, guardar) y llama al
 * "gancho" antesDeActualizar(), que las subclases pueden sobrescribir.
 */
public abstract class ArchivoDAO<T extends Entidad> implements CrudDAO<T> {
    private final String archivo;

    protected ArchivoDAO(String archivo) {
        this.archivo = archivo;
    }

    @SuppressWarnings("unchecked")
    protected synchronized List<T> leer() throws SQLException {
        File f = new File(archivo);
        if (!f.exists()) {
            return new ArrayList<T>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            return (List<T>) in.readObject();
        } catch (Exception e) {
            throw new SQLException("No se pudo leer " + archivo + ": " + e.getMessage());
        }
    }

    protected synchronized void guardar(List<T> lista) throws SQLException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(archivo))) {
            out.writeObject(lista);
        } catch (IOException e) {
            throw new SQLException("No se pudo guardar " + archivo + ": " + e.getMessage());
        }
    }

    /** Gancho del Template Method: por defecto no hace nada. */
    protected void antesDeActualizar(T nuevo, T anterior) { }

    /** Gancho para preparar una entidad nueva (ej. encriptar contrasena). */
    protected void antesDeInsertar(T nuevo) { }

    @Override
    public synchronized List<T> listar() throws SQLException {
        return leer();
    }

    @Override
    public synchronized void insertar(T entidad) throws SQLException {
        List<T> lista = leer();
        int maxId = 0;
        for (T x : lista) {
            if (x.getId() > maxId) maxId = x.getId();
        }
        entidad.setId(maxId + 1);
        antesDeInsertar(entidad);
        lista.add(entidad);
        guardar(lista);
    }

    @Override
    public synchronized void actualizar(T entidad) throws SQLException {
        List<T> lista = leer();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == entidad.getId()) {
                antesDeActualizar(entidad, lista.get(i));
                lista.set(i, entidad);
            }
        }
        guardar(lista);
    }

    @Override
    public synchronized void eliminar(int id) throws SQLException {
        List<T> lista = leer();
        Iterator<T> it = lista.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) it.remove();
        }
        guardar(lista);
    }
}
