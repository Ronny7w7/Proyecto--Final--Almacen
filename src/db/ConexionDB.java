package db;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * ==========================================================================
 * PATRON DE DISENO: SINGLETON
 * --------------------------------------------------------------------------
 * Solo existe UNA instancia de ConexionDB en todo el programa (constructor
 * privado + metodo estatico getInstancia()). Asi todas las ventanas y DAOs
 * comparten la misma conexion a MySQL en lugar de abrir una nueva cada vez.
 * ==========================================================================
 *
 * Orden de conexion (modo=auto en config.properties):
 *   1) Base de datos REMOTA del profesor (Aiven, con SSL).
 *   2) MySQL LOCAL (XAMPP / MySQL Server).
 *   3) Si ninguna responde, el sistema trabaja con ARCHIVOS locales
 *      para que nunca deje de funcionar.
 */
public final class ConexionDB {

    /** Origen de los datos que se esta usando. */
    public enum Origen {
        REMOTA("Base de datos remota (Aiven)"),
        LOCAL("MySQL local"),
        ARCHIVO("Archivos locales (sin MySQL)");

        private final String descripcion;
        Origen(String descripcion) { this.descripcion = descripcion; }
        public String getDescripcion() { return descripcion; }
    }

    private static final String ARCHIVO_CONFIG = "config.properties";
    private static final String ARCHIVO_CLAVES = "config.local.properties";

    private static ConexionDB instancia;     // la unica instancia (Singleton)

    private final Properties config = new Properties();
    private Connection conexion;
    private Origen origen;                   // null = aun no se ha intentado conectar
    private String ultimoError = "";

    /** Constructor PRIVADO: nadie fuera de esta clase puede hacer "new ConexionDB()". */
    private ConexionDB() {
        cargarConfiguracion();
    }

    /** Punto de acceso global a la unica instancia (Singleton). */
    public static synchronized ConexionDB getInstancia() {
        if (instancia == null) {
            instancia = new ConexionDB();
        }
        return instancia;
    }

    private void cargarConfiguracion() {
        // Valores por defecto (servidor del profesor) por si no existe config.properties
        config.setProperty("modo", "auto");
        config.setProperty("remota.host", "mysql-2773bfae-mysql-p1.g.aivencloud.com");
        config.setProperty("remota.puerto", "12384");
        config.setProperty("remota.base", "almacenitlafinal");
        config.setProperty("remota.usuario", "avnadmin");
        config.setProperty("remota.clave", ""); // la clave va en config.local.properties (no se sube a GitHub)
        config.setProperty("local.host", "localhost");
        config.setProperty("local.puerto", "3306");
        config.setProperty("local.base", "almacenitlafinal");
        config.setProperty("local.usuario", "root");
        config.setProperty("local.clave", "");
        cargarArchivo(ARCHIVO_CONFIG);
        // Las claves se guardan aparte, en un archivo que NO se sube a GitHub
        cargarArchivo(ARCHIVO_CLAVES);
    }

    private void cargarArchivo(String nombre) {
        try (InputStream in = new FileInputStream(nombre)) {
            config.load(in);
        } catch (IOException e) {
            System.out.println("No se encontro " + nombre + ", se usan valores por defecto.");
        }
    }

    private String cfg(String clave) {
        return config.getProperty(clave, "").trim();
    }

    /** Devuelve de donde se estan leyendo los datos (conecta la primera vez). */
    public synchronized Origen getOrigen() {
        if (origen == null) {
            conectarPorPrimeraVez();
        }
        return origen;
    }

    public boolean hayBaseDeDatos() {
        return getOrigen() != Origen.ARCHIVO;
    }

    public String getUltimoError() {
        return ultimoError;
    }

    private void conectarPorPrimeraVez() {
        String modo = cfg("modo").toLowerCase();
        if (modo.equals("auto") || modo.equals("remota")) {
            try {
                conexion = abrirRemota();
                origen = Origen.REMOTA;
            } catch (SQLException e) {
                ultimoError = "Remota: " + e.getMessage();
                System.out.println("No se pudo conectar a la BD remota: " + e.getMessage());
            }
        }
        if (origen == null && (modo.equals("auto") || modo.equals("local"))) {
            try {
                conexion = abrirLocal();
                origen = Origen.LOCAL;
            } catch (SQLException e) {
                ultimoError = ultimoError + " | Local: " + e.getMessage();
                System.out.println("No se pudo conectar a MySQL local: " + e.getMessage());
            }
        }
        if (origen == null) {
            origen = Origen.ARCHIVO;
            return;
        }
        try {
            crearTablas();
        } catch (SQLException e) {
            System.out.println("Aviso al crear tablas: " + e.getMessage());
        }
        System.out.println("Conectado a: " + origen.getDescripcion());
    }

    private Connection abrirRemota() throws SQLException {
        String url = "jdbc:mysql://" + cfg("remota.host") + ":" + cfg("remota.puerto") + "/"
                + cfg("remota.base")
                + "?sslMode=REQUIRED&connectTimeout=6000&serverTimezone=UTC";
        return DriverManager.getConnection(url, cfg("remota.usuario"), cfg("remota.clave"));
    }

    private Connection abrirLocal() throws SQLException {
        String servidor = "jdbc:mysql://" + cfg("local.host") + ":" + cfg("local.puerto") + "/";
        String opciones = "?useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=4000&serverTimezone=UTC";
        // Crea la base de datos si todavia no existe
        try (Connection tmp = DriverManager.getConnection(servidor + opciones,
                cfg("local.usuario"), cfg("local.clave"));
             Statement st = tmp.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + cfg("local.base"));
        }
        return DriverManager.getConnection(servidor + cfg("local.base") + opciones,
                cfg("local.usuario"), cfg("local.clave"));
    }

    /**
     * Crea las tablas (si no existen) con la misma estructura que tienen en el
     * servidor del profesor. En el servidor remoto ya existen y no se modifican;
     * esto sirve para el MySQL local.
     */
    private void crearTablas() throws SQLException {
        String usuarios = "CREATE TABLE IF NOT EXISTS usuarios ("
                + "id INT AUTO_INCREMENT PRIMARY KEY,"
                + "usuario VARCHAR(50) NOT NULL UNIQUE,"
                + "nombre VARCHAR(80) NOT NULL,"
                + "apellido VARCHAR(80) NOT NULL,"
                + "telefono VARCHAR(30) NOT NULL,"
                + "correo VARCHAR(120) NOT NULL,"
                + "password VARCHAR(255) NOT NULL,"
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                + "deleted_at TIMESTAMP NULL DEFAULT NULL)";
        String productos = "CREATE TABLE IF NOT EXISTS productos ("
                + "id INT AUTO_INCREMENT PRIMARY KEY,"
                + "nombre VARCHAR(100) NOT NULL,"
                + "marca VARCHAR(80) NOT NULL,"
                + "categoria VARCHAR(80) NOT NULL,"
                + "precio DECIMAL(10,2) NOT NULL,"
                + "cantidad INT NOT NULL,"
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,"
                + "deleted_at TIMESTAMP NULL DEFAULT NULL)";
        try (Statement st = conexion.createStatement()) {
            st.executeUpdate(usuarios);
            st.executeUpdate(productos);
        }
    }

    /** Devuelve la conexion activa; si se cayo, la vuelve a abrir. */
    public synchronized Connection getConexion() throws SQLException {
        if (getOrigen() == Origen.ARCHIVO) {
            throw new SQLException("No hay base de datos disponible");
        }
        if (conexion == null || !conexion.isValid(3)) {
            conexion = (origen == Origen.REMOTA) ? abrirRemota() : abrirLocal();
        }
        return conexion;
    }
}
