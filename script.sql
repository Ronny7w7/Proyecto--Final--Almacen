-- Opcional: la aplicacion crea la base de datos y las tablas automaticamente.
-- Estructura tomada del PDF del proyecto.
CREATE DATABASE IF NOT EXISTS almacenitlafinal;
USE almacenitlafinal;

CREATE TABLE IF NOT EXISTS usuarios (
  idUser   INT AUTO_INCREMENT PRIMARY KEY,
  UserName VARCHAR(140) NOT NULL,
  Nombre   VARCHAR(140),
  Apellido VARCHAR(140),
  Telefono VARCHAR(140),
  Email    VARCHAR(140),
  Password VARCHAR(140)
);

CREATE TABLE IF NOT EXISTS productos (
  idProducto        INT AUTO_INCREMENT PRIMARY KEY,
  NombreProducto    VARCHAR(140),
  MarcaProducto     VARCHAR(140),
  CategoriaProducto VARCHAR(140),
  PrecioProducto    DECIMAL(12,2),
  StockProducto     INT
);
