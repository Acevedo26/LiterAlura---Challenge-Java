package com.alura.literalura.repository;

import com.alura.literalura.model.Idioma;
import com.alura.literalura.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {

    // Buscar libro por título exacto
    Optional<Libro> findByTitulo(String titulo);

    // Buscar libro por título que contenga la cadena (ignorando mayúsculas)
    Optional<Libro> findByTituloContainingIgnoreCase(String titulo);

    // Listar libros por idioma (derived query)
    List<Libro> findByIdioma(Idioma idioma);

    // Contar libros por idioma
    Long countByIdioma(Idioma idioma);

    // Top 10 libros más descargados
    @Query("SELECT l FROM Libro l ORDER BY l.numeroDescargas DESC LIMIT 10")
    List<Libro> findTop10ByOrderByNumeroDescargasDesc();

    // Listar libros ordenados por número de descargas descendente
    List<Libro> findAllByOrderByNumeroDescargasDesc();
}
