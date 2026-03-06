package com.alura.literalura.model;

public enum Idioma {
    ES("es", "Español"),
    EN("en", "Inglés"),
    FR("fr", "Francés"),
    PT("pt", "Portugués"),
    DE("de", "Alemán"),
    IT("it", "Italiano"),
    ZH("zh", "Chino"),
    RU("ru", "Ruso"),
    LA("la", "Latín"),
    FI("fi", "Finlandés");

    private final String codigo;
    private final String descripcion;

    Idioma(String codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
    }

    public String getCodigo() { return codigo; }
    public String getDescripcion() { return descripcion; }

    public static Idioma fromCodigo(String codigo) {
        for (Idioma idioma : values()) {
            if (idioma.codigo.equalsIgnoreCase(codigo)) {
                return idioma;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return descripcion + " (" + codigo + ")";
    }
}
