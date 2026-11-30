package app.ui.components;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public final class Validaciones {

    private static final Pattern CORREO = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern ENTERO = Pattern.compile("^\\d{1,9}$");
    private static final Pattern IMPORTE = Pattern.compile("^\\d{1,9}([.,]\\d{1,2})?$");

    private Validaciones() {
    }

    public static boolean obligatorio(CampoFormulario campo) {
        return campo.exigir(!campo.valor().isEmpty(), "Completa este campo.");
    }

    public static boolean correo(CampoFormulario campo) {
        return campo.exigir(CORREO.matcher(campo.valor()).matches(), "Escribe un correo válido.");
    }

    public static boolean correoOpcional(CampoFormulario campo) {
        if (campo.valor().isEmpty()) {
            campo.limpiarError();
            return true;
        }
        return correo(campo);
    }

    public static boolean entero(CampoFormulario campo) {
        return campo.exigir(ENTERO.matcher(campo.valor()).matches(), "Escribe un entero desde 0.");
    }

    public static boolean precio(CampoFormulario campo) {
        return campo.exigir(IMPORTE.matcher(campo.valor()).matches() && decimal(campo.valor()).signum() > 0,
                "Escribe un monto mayor que 0.");
    }

    public static boolean costo(CampoFormulario campo) {
        return campo.exigir(IMPORTE.matcher(campo.valor()).matches(), "Escribe un monto desde 0.");
    }

    public static BigDecimal decimal(String texto) {
        return new BigDecimal(texto.trim().replace(',', '.'));
    }
}
