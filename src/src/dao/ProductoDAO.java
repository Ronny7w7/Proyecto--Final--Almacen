package dao;

import modelo.Producto;

/** HERENCIA DE INTERFACES: el CRUD de productos es el CRUD generico aplicado a Producto. */
public interface ProductoDAO extends CrudDAO<Producto> {
}
