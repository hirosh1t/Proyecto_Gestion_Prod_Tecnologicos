package app.ui.pages.productos;

import app.models.Producto;
import app.repositories.ProductoRepository;
import app.ui.components.CampoFormulario;
import app.ui.components.DialogoFormulario;
import app.ui.components.Paneles;
import app.ui.components.Validaciones;

import javax.swing.JPanel;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.List;

final class ProductoDialogo {

    private ProductoDialogo() {
    }

    static void abrir(Component origen, ProductoRepository productos, List<String> categorias,
            Producto existente, Runnable alGuardar) {
        CampoFormulario codigo = CampoFormulario.texto("Código", "Ej. SEN-001");
        CampoFormulario categoria = CampoFormulario.listaEditable("Categoría", categorias);
        CampoFormulario nombre = CampoFormulario.texto("Nombre", "Nombre del producto");
        CampoFormulario precio = CampoFormulario.texto("Precio", "0.00");
        CampoFormulario stock = CampoFormulario.texto("Stock", "0");
        CampoFormulario minimo = CampoFormulario.texto("Stock mínimo", "5");
        CampoFormulario especificacion = CampoFormulario.area("Especificación", 3);

        if (existente == null) {
            categoria.escribir("General");
            minimo.escribir("5");
        } else {
            codigo.escribir(existente.getCodigo());
            codigo.soloLectura();
            categoria.escribir(existente.getCategoria());
            nombre.escribir(existente.getNombre());
            precio.escribir(existente.getPrecio().toPlainString());
            stock.escribir(Integer.toString(existente.getStock()));
            minimo.escribir(Integer.toString(existente.getStockMinimo()));
            especificacion.escribir(existente.getEspecificacion());
        }

        JPanel identificacion = Paneles.transparente(new GridLayout(1, 2, 12, 0));
        identificacion.add(codigo);
        identificacion.add(categoria);
        JPanel cantidades = Paneles.transparente(new GridLayout(1, 3, 12, 0));
        cantidades.add(precio);
        cantidades.add(stock);
        cantidades.add(minimo);
        JPanel campos = Paneles.columna(0, identificacion, nombre, cantidades, especificacion);

        DialogoFormulario.abrir(origen, existente == null ? "Nuevo producto" : "Editar producto",
                "Guardar producto", campos, () -> {
                    boolean valido = Validaciones.obligatorio(codigo)
                            & Validaciones.obligatorio(categoria)
                            & Validaciones.obligatorio(nombre)
                            & Validaciones.precio(precio)
                            & Validaciones.entero(stock)
                            & Validaciones.entero(minimo)
                            & Validaciones.obligatorio(especificacion);
                    if (!valido) {
                        return null;
                    }
                    Producto producto = new Producto(codigo.valor(), nombre.valor(), especificacion.valor(),
                            categoria.valor(), Validaciones.decimal(precio.valor()),
                            Integer.parseInt(stock.valor()), Integer.parseInt(minimo.valor()));
                    return existente == null
                            ? () -> productos.crear(producto)
                            : () -> productos.actualizar(producto);
                }, alGuardar);
    }
}
