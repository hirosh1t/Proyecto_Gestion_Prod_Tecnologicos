package app.ui.components;

public record Etiqueta(String texto, Tono tono) implements Comparable<Etiqueta> {

    @Override
    public int compareTo(Etiqueta otra) {
        return texto.compareToIgnoreCase(otra.texto);
    }
}
