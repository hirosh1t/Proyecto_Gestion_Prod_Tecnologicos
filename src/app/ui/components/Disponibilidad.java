package app.ui.components;

import app.models.Producto;

public final class Disponibilidad {

    private Disponibilidad() {
    }

    public static Etiqueta de(Producto producto) {
        if (producto.getStock() == 0) {
            return new Etiqueta("Agotado", Tono.PELIGRO);
        }
        return producto.getStock() <= producto.getStockMinimo()
                ? new Etiqueta("Stock bajo", Tono.ALERTA)
                : new Etiqueta("Disponible", Tono.EXITO);
    }
}
