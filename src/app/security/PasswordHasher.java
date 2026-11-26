package app.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHasher {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final String SEPARADOR = ":";
    private static final int ITERACIONES = 600_000;
    private static final int BYTES_SAL = 16;
    private static final int BITS_HASH = 256;
    private static final int LONGITUD_MINIMA_CLAVE = 8;
    private static final int LONGITUD_MAXIMA_CLAVE = 128;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private PasswordHasher() {
    }

    public static void exigirClaveSegura(char[] clave) {
        if (clave == null || clave.length < LONGITUD_MINIMA_CLAVE)
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos " + LONGITUD_MINIMA_CLAVE + " caracteres");
        if (clave.length > LONGITUD_MAXIMA_CLAVE)
            throw new IllegalArgumentException(
                    "La contraseña admite máximo " + LONGITUD_MAXIMA_CLAVE + " caracteres");
    }

    public static String cifrar(char[] clave) {
        byte[] sal = new byte[BYTES_SAL];
        ALEATORIO.nextBytes(sal);
        Base64.Encoder base64 = Base64.getEncoder();
        return String.join(SEPARADOR,
                String.valueOf(ITERACIONES),
                base64.encodeToString(sal),
                base64.encodeToString(derivar(clave, sal, ITERACIONES)));
    }

    public static boolean verificar(char[] clave, String claveCifrada) {
        String[] partes = claveCifrada.split(SEPARADOR);
        int iteraciones = Integer.parseInt(partes[0]);
        byte[] sal = Base64.getDecoder().decode(partes[1]);
        byte[] esperado = Base64.getDecoder().decode(partes[2]);
        return MessageDigest.isEqual(esperado, derivar(clave, sal, iteraciones));
    }

    private static byte[] derivar(char[] clave, byte[] sal, int iteraciones) {
        PBEKeySpec especificacion = new PBEKeySpec(clave, sal, iteraciones, BITS_HASH);
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(especificacion).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo cifrar la contraseña", e);
        } finally {
            especificacion.clearPassword();
        }
    }
}
