package app.ui.components;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.AbstractButton;
import javax.swing.Icon;
import java.awt.Color;
import java.awt.Component;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public enum Icono {

    MARCA("<rect x='6' y='6' width='12' height='12' rx='2'/>"
            + "<path d='M9 2v4M15 2v4M9 18v4M15 18v4M2 9h4M2 15h4M18 9h4M18 15h4'/>"),
    PRODUCTOS("<path d='M21 8l-9-5-9 5v8l9 5 9-5z'/><path d='M3 8l9 5 9-5M12 13v8'/>"),
    CLIENTES("<circle cx='9' cy='8' r='4'/><path d='M2 21a7 7 0 0 1 14 0M16 4.5a4 4 0 0 1 0 7M18 15a6 6 0 0 1 4 6'/>"),
    VENTAS("<path d='M5 3h14v18l-3-2-2 2-2-2-2 2-2-2-3 2z'/><path d='M9 8h6M9 12h6'/>"),
    REPORTES("<path d='M4 20V10M10 20V4M16 20v-7M22 20H2'/>"),
    USUARIOS("<path d='M12 3l8 3v6c0 5-3.500 8-8 9-4.500-1-8-4-8-9V6z'/><circle cx='12' cy='10' r='2.500'/>"
            + "<path d='M8 16a4.500 4.500 0 0 1 8 0'/>"),
    TIENDA("<circle cx='9' cy='20' r='1.500'/><circle cx='17' cy='20' r='1.500'/><path d='M2 3h3l2.500 12h11L21 7H6'/>"),
    PERFIL("<circle cx='12' cy='8' r='4'/><path d='M4 21a8 8 0 0 1 16 0'/>"),
    CATALOGO("<rect x='3' y='3' width='7' height='7' rx='1'/><rect x='14' y='3' width='7' height='7' rx='1'/>"
            + "<rect x='3' y='14' width='7' height='7' rx='1'/><rect x='14' y='14' width='7' height='7' rx='1'/>"),
    INGRESAR("<path d='M15 4h4v16h-4M10 8l4 4-4 4M14 12H4'/>"),
    SALIR("<path d='M9 4H5v16h4M15 8l4 4-4 4M19 12H9'/>"),
    REGISTRO("<circle cx='10' cy='8' r='4'/><path d='M3 21a7 7 0 0 1 14 0M19 8v6M16 11h6'/>"),
    CORREO("<rect x='3' y='5' width='18' height='14' rx='2'/><path d='M3 7l9 6 9-6'/>"),
    CANDADO("<rect x='5' y='11' width='14' height='10' rx='2'/><path d='M8 11V7a4 4 0 0 1 8 0v4'/>"),
    VOLVER("<path d='M19 12H5M11 6l-6 6 6 6'/>"),
    SOL("<circle cx='12' cy='12' r='4'/><path d='M12 2v2M12 20v2M2 12h2M20 12h2M5 5l1.500 1.500M17.500 17.500L19 19"
            + "M5 19l1.500-1.500M17.500 6.500L19 5'/>"),
    LUNA("<path d='M20 14A8 8 0 0 1 10 4a8 8 0 1 0 10 10z'/>"),
    EXITO("<circle cx='12' cy='12' r='9'/><path d='M8 12l3 3 5-6'/>"),
    ERROR("<path d='M12 3l10 18H2z'/><path d='M12 10v4M12 17.500v.100'/>"),
    INFORMACION("<circle cx='12' cy='12' r='9'/><path d='M12 11v6M12 7.500v.100'/>"),
    NUEVO("<path d='M12 5v14M5 12h14'/>"),
    BUSCAR("<circle cx='11' cy='11' r='7'/><path d='M20 20l-4-4'/>"),
    EDITAR("<path d='M4 20h4l11-11-4-4L4 16zM13 7l4 4'/>"),
    ELIMINAR("<path d='M4 7h16M10 11v6M14 11v6M6 7l1 13h10l1-13M9 7V4h6v3'/>"),
    IMAGEN("<rect x='3' y='4' width='18' height='16' rx='2'/><circle cx='9' cy='10' r='2'/><path d='M21 16l-5-5-9 9'/>"),
    FICHA("<path d='M2 12s4-7 10-7 10 7 10 7-4 7-10 7-10-7-10-7z'/><circle cx='12' cy='12' r='3'/>"),
    CATEGORIA("<path d='M3 12V4h8l10 10-8 8z'/><circle cx='7.500' cy='8.500' r='1.500'/>"),
    HISTORIAL("<circle cx='12' cy='12' r='9'/><path d='M12 7v5l4 2'/>"),
    EXPORTAR("<path d='M12 4v11M7 10l5 5 5-5M4 20h16'/>"),
    ACTUALIZAR("<path d='M20 11a8 8 0 0 0-14-5L4 8M4 3v5h5M4 13a8 8 0 0 0 14 5l2-2M20 21v-5h-5'/>"),
    ANTERIOR("<path d='M15 6l-6 6 6 6'/>"),
    SIGUIENTE("<path d='M9 6l6 6-6 6'/>"),
    CERRAR("<path d='M6 6l12 12M18 6L6 18'/>"),
    GUARDAR("<path d='M5 13l4 4L19 7'/>"),
    ESTADO("<path d='M12 3v9M6.500 6.500a8 8 0 1 0 11 0'/>");

    private static final String PLANTILLA = "<svg xmlns='http://www.w3.org/2000/svg' width='%d' height='%d' "
            + "viewBox='0 0 24 24' fill='none' stroke='#000000' stroke-width='1.800' stroke-linecap='round' "
            + "stroke-linejoin='round'>%s</svg>";

    private final String trazos;

    Icono(String trazos) {
        this.trazos = trazos;
    }

    public Icon crear(int tamano) {
        String svg = PLANTILLA.formatted(tamano, tamano, trazos);
        try {
            FlatSVGIcon icono = new FlatSVGIcon(new ByteArrayInputStream(svg.getBytes(StandardCharsets.UTF_8)));
            icono.setColorFilter(new FlatSVGIcon.ColorFilter(Icono::colorDe));
            return icono;
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static Color colorDe(Component componente, Color original) {
        if (componente == null) {
            return original;
        }
        return componente instanceof AbstractButton boton && boton.isSelected()
                ? Color.WHITE : componente.getForeground();
    }
}
