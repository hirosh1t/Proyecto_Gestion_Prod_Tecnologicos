package app.ui.components;

import javax.imageio.ImageIO;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Optional;

public final class Imagenes {

    private Imagenes() {
    }

    public static Optional<Icon> ajustar(byte[] datos, int anchoMaximo, int altoMaximo) {
        if (datos == null) {
            return Optional.empty();
        }
        try {
            BufferedImage original = ImageIO.read(new ByteArrayInputStream(datos));
            if (original == null) {
                return Optional.empty();
            }
            double escala = Math.min((double) anchoMaximo / original.getWidth(),
                    (double) altoMaximo / original.getHeight());
            int ancho = Math.max(1, (int) Math.round(original.getWidth() * escala));
            int alto = Math.max(1, (int) Math.round(original.getHeight() * escala));
            Image nitida = new ImageIcon(original.getScaledInstance(ancho * 2, alto * 2, Image.SCALE_SMOOTH))
                    .getImage();
            return Optional.of(new Miniatura(nitida, ancho, alto));
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private record Miniatura(Image imagen, int ancho, int alto) implements Icon {

        @Override
        public void paintIcon(Component componente, Graphics graphics, int x, int y) {
            Graphics2D lienzo = (Graphics2D) graphics.create();
            lienzo.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            lienzo.drawImage(imagen, x, y, ancho, alto, null);
            lienzo.dispose();
        }

        @Override
        public int getIconWidth() {
            return ancho;
        }

        @Override
        public int getIconHeight() {
            return alto;
        }
    }
}
