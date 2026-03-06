package com.alura.literalura.repository;

import com.alura.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AutorRepository extends JpaRepository<Autor, Long> {

    // Buscar autor por nombre exacto
    Optional<Autor> findByNombre(String nombre);

    // Listar autores vivos en un determinado año (derived query)
    // Un autor está vivo si nació antes o en ese año Y murió después de ese año O aún vive
    @Query("SELECT a FROM Autor a WHERE a.anioNacimiento <= :anio AND (a.anioFallecimiento IS NULL OR a.anioFallecimiento > :anio)")
    List<Autor> findAutoresVivosEnAnio(@Param("anio") Integer anio);

    // Buscar autores cuyo nombre contenga la cadena (ignorando mayúsculas)
    List<Autor> findByNombreContainingIgnoreCase(String nombre);

    // Listar autores nacidos después de un año
    List<Autor> findByAnioNacimientoGreaterThan(Integer anio);

    // Listar autores fallecidos antes de un año
    List<Autor> findByAnioFallecimientoLessThan(Integer anio);
}
