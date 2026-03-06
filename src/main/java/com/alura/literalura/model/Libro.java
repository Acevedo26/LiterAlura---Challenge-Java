package com.alura.literalura.model;

import jakarta.persistence.*;

@Entity
@Table(name = "libros")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 500)
    private String titulo;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "autor_id")
    private Autor autor;

    @Enumerated(EnumType.STRING)
    private Idioma idioma;

    private Integer numeroDescargas;

    // Constructor vacío requerido por JPA
    public Libro() {}

    // Constructor desde DatosLibro (record de deserialización)
    public Libro(DatosLibro datosLibro) {
        this.titulo = datosLibro.titulo();
        // Solo tomamos el primer autor
        if (datosLibro.autores() != null && !datosLibro.autores().isEmpty()) {
            this.autor = new Autor(datosLibro.autores().get(0));
        }
        // Solo tomamos el primer idioma
        if (datosLibro.idiomas() != null && !datosLibro.idiomas().isEmpty()) {
            this.idioma = Idioma.fromCodigo(datosLibro.idiomas().get(0));
        }
        this.numeroDescargas = datosLibro.numeroDescargas();
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public Autor getAutor() { return autor; }
    public void setAutor(Autor autor) { this.autor = autor; }

    public Idioma getIdioma() { return idioma; }
    public void setIdioma(Idioma idioma) { this.idioma = idioma; }

    public Integer getNumeroDescargas() { return numeroDescargas; }
    public void setNumeroDescargas(Integer numeroDescargas) { this.numeroDescargas = numeroDescargas; }

    @Override
    public String toString() {
        return """
                ┌──────────────────────────────────────┐
                  LIBRO
                  Título: %s
                  Autor: %s
                  Idioma: %s
                  Descargas: %s
                └──────────────────────────────────────┘
                """.formatted(
                titulo,
                autor != null ? autor.getNombre() : "Desconocido",
                idioma != null ? idioma.getDescripcion() : "Desconocido",
                numeroDescargas != null ? numeroDescargas : 0
        );
    }
}
