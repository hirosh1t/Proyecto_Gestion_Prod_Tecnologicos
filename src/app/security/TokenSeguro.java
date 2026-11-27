package app.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

public final class TokenSeguro {

    private static final String ALGORITMO = "SHA-256";
    private static final int BYTES = 32;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private TokenSeguro() {
    }

    public static String generar() {
        byte[] valor = new byte[BYTES];
        ALEATORIO.nextBytes(valor);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(valor);
    }

    public static String resumir(String token) {
        try {
            byte[] resumen = MessageDigest.getInstance(ALGORITMO).digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumen);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("No se pudo proteger el enlace", e);
        }
    }
}
