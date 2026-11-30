package app.ui.components;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class Consulta {

    private int vigente;

    public <T> void solicitar(Supplier<T> trabajo, Consumer<T> alTerminar, Consumer<RuntimeException> alFallar) {
        int turno = ++vigente;
        Tarea.ejecutar(trabajo, resultado -> {
            if (turno == vigente) {
                alTerminar.accept(resultado);
            }
        }, error -> {
            if (turno == vigente) {
                alFallar.accept(error);
            }
        });
    }
}
