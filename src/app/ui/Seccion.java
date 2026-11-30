package app.ui;

import app.ui.components.Icono;

import javax.swing.JComponent;
import java.util.function.Supplier;

record Seccion(String titulo, String descripcion, Icono icono, Supplier<JComponent> vista) {
}
