package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Utilidad para no guardar contrasenas en texto plano (hash SHA-256). */
public final class PasswordUtil {
    private PasswordUtil() { }

    public static String hash(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Compara la contrasena escrita con la guardada. Acepta el hash y, por
     * compatibilidad, contrasenas antiguas guardadas en texto plano en la BD compartida.
     */
    public static boolean coincide(String escrita, String guardada) {
        if (guardada == null) return false;
        return guardada.equals(hash(escrita)) || guardada.equals(escrita);
    }
}
