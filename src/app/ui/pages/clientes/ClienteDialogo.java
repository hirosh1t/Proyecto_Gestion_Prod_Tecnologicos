package app.ui.pages.clientes;

import app.models.Cliente;
import app.repositories.ClienteRepository;
import app.ui.components.CampoFormulario;
import app.ui.components.DialogoFormulario;
import app.ui.components.Paneles;
import app.ui.components.Validaciones;

import javax.swing.JPanel;
import java.awt.Component;
import java.awt.GridLayout;

final class ClienteDialogo {

    private ClienteDialogo() {
    }

    static void abrir(Component origen, ClienteRepository clientes, Cliente existente, Runnable alGuardar) {
        CampoFormulario tipo = CampoFormulario.lista("Tipo de documento", "DNI", "CE", "Pasaporte", "RUC");
        CampoFormulario documento = CampoFormulario.texto("Número de documento", "Ej. 12345678");
        CampoFormulario nombre = CampoFormulario.texto("Nombres y apellidos", "Nombre del cliente");
        CampoFormulario correo = CampoFormulario.texto("Correo (opcional)", "nombre@dominio.com");
        CampoFormulario telefono = CampoFormulario.texto("Teléfono", "Ej. 987 654 321");
        CampoFormulario direccion = CampoFormulario.texto("Dirección (opcional)", "Dirección de entrega");

        if (existente != null) {
            tipo.escribir(existente.getTipoDocumento());
            documento.escribir(existente.getDocumento());
            documento.soloLectura();
            nombre.escribir(existente.getNombre());
            correo.escribir(existente.getCorreo() == null ? "" : existente.getCorreo());
            telefono.escribir(existente.getTelefono());
            direccion.escribir(existente.getDireccion());
        }

        JPanel campos = Paneles.columna(0, par(tipo, documento), nombre, par(correo, telefono), direccion);
        DialogoFormulario.abrir(origen, existente == null ? "Nuevo cliente" : "Editar cliente",
                "Guardar cliente", campos, () -> {
                    boolean valido = Validaciones.obligatorio(documento)
                            & Validaciones.obligatorio(nombre)
                            & Validaciones.correoOpcional(correo)
                            & Validaciones.obligatorio(telefono);
                    if (!valido) {
                        return null;
                    }
                    Cliente cliente = new Cliente(documento.valor(), tipo.valor(), nombre.valor(),
                            telefono.valor(), correo.valor(), direccion.valor());
                    return existente == null
                            ? () -> clientes.crear(cliente)
                            : () -> clientes.actualizar(cliente);
                }, alGuardar);
    }

    private static JPanel par(CampoFormulario izquierdo, CampoFormulario derecho) {
        JPanel par = Paneles.transparente(new GridLayout(1, 2, 12, 0));
        par.add(izquierdo);
        par.add(derecho);
        return par;
    }
}
