package app.model;

public enum TipoDocumento {
    DNI("\\d{8}", "El DNI tiene 8 dígitos"),
    RUC("\\d{11}", "El RUC tiene 11 dígitos"),
    CE("[A-Z0-9]{9,12}", "El carné de extranjería tiene un documento de 9 a 12 letras o números"),
    PASAPORTE("[A-Z0-9]{6,12}", "El pasaporte tiene un documento de 6 a 12 letras o números");

    private final String formato;
    private final String requisito;

    TipoDocumento(String formato, String requisito) {
        this.formato = formato;
        this.requisito = requisito;
    }

    public void validar(String documento) {
        if (!documento.matches(formato))
            throw new IllegalArgumentException(requisito);
    }
}
