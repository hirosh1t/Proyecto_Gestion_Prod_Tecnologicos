package app.ui.pages.usuarios;

import app.services.ServicioAutenticacion;
import app.ui.components.CampoFormulario;
import app.ui.components.DialogoFormulario;
import app.ui.components.Paneles;
import app.ui.components.Validaciones;

import javax.swing.JPanel;
import java.awt.Component;
import java.util.Arrays;

final class VendedorDialogo {

    private static final int CLAVE_MINIMA = 10;

    private VendedorDialogo() {
    }

    static void abrir(Component origen, ServicioAutenticacion autenticacion, Runnable alCrear) {
        CampoFormulario nombre = CampoFormulario.texto("Nombre completo", "Nombres y apellidos");
        CampoFormulario usuario = CampoFormulario.texto("Nombre de usuario", "Ej. vendedor1");
        CampoFormulario correo = CampoFormulario.texto("Correo de recuperación", "nombre@dominio.com");
        CampoFormulario clave = CampoFormulario.contrasena("Contraseña (mínimo " + CLAVE_MINIMA + ")");
        JPanel campos = Paneles.columna(0, nombre, usuario, correo, clave);

        DialogoFormulario.abrir(origen, "Nuevo vendedor", "Crear vendedor", campos, () -> {
            char[] secreto = clave.clave();
            boolean valido = Validaciones.obligatorio(nombre)
                    & Validaciones.obligatorio(usuario)
                    & Validaciones.correo(correo)
                    & clave.exigir(secreto.length >= CLAVE_MINIMA,
                            "Debe tener al menos " + CLAVE_MINIMA + " caracteres.");
            if (!valido) {
                Arrays.fill(secreto, '\0');
                return null;
            }
            String cuenta = usuario.valor();
            String completo = nombre.valor();
            String destino = correo.valor();
            return () -> {
                try {
                    autenticacion.crearVendedor(cuenta, completo, destino, secreto);
                } finally {
                    Arrays.fill(secreto, '\0');
                }
            };
        }, alCrear);
    }
}
