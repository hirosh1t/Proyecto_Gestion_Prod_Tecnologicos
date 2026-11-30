package app.ui.components;

import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class Tarea {

    private Tarea() {
    }

    public static void realizar(Runnable trabajo, Runnable alTerminar, Consumer<RuntimeException> alFallar) {
        ejecutar(() -> {
            trabajo.run();
            return null;
        }, nada -> alTerminar.run(), alFallar);
    }

    public static <T> void ejecutar(Supplier<T> trabajo, Consumer<T> alTerminar,
            Consumer<RuntimeException> alFallar) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() {
                return trabajo.get();
            }

            @Override
            protected void done() {
                try {
                    alTerminar.accept(get());
                } catch (ExecutionException exception) {
                    alFallar.accept(exception.getCause() instanceof RuntimeException causa ? causa
                            : new IllegalStateException(exception.getCause().getMessage(), exception.getCause()));
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }
}
