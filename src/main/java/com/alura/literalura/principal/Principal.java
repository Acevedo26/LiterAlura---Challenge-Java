package com.alura.literalura.principal;

import com.alura.literalura.model.*;
import com.alura.literalura.repository.AutorRepository;
import com.alura.literalura.repository.LibroRepository;
import com.alura.literalura.service.ConsumoAPI;
import com.alura.literalura.service.ConvierteDatos;

import java.util.*;
import java.util.stream.Collectors;

public class Principal {

    private static final String URL_BASE = "https://gutendex.com/books/";

    private final Scanner teclado = new Scanner(System.in);
    private final ConsumoAPI consumoAPI = new ConsumoAPI();
    private final ConvierteDatos conversor = new ConvierteDatos();
    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;

    public Principal(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public void muestraElMenu() {
        int opcion = -1;

        while (opcion != 0) {
            String menu = """
                    
                    ╔════════════════════════════════════════╗
                    ║         📚  L I T E R A L U R A        ║
                    ║          Catálogo de Libros             ║
                    ╠════════════════════════════════════════╣
                    ║  1 - Buscar libro por título            ║
                    ║  2 - Listar todos los libros            ║
                    ║  3 - Listar autores registrados         ║
                    ║  4 - Listar autores vivos en un año     ║
                    ║  5 - Listar libros por idioma           ║
                    ║  6 - Estadísticas de libros por idioma  ║
                    ║  7 - Top 10 libros más descargados      ║
                    ║  8 - Buscar autor por nombre            ║
                    ║  9 - Estadísticas generales             ║
                    ║  0 - Salir                              ║
                    ╚════════════════════════════════════════╝
                    """;
            System.out.println(menu);
            System.out.print("Elige una opción: ");

            try {
                opcion = Integer.parseInt(teclado.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("⚠️  Por favor, ingresa un número válido.");
                continue;
            }

            switch (opcion) {
                case 1 -> buscarLibroPorTitulo();
                case 2 -> listarTodosLosLibros();
                case 3 -> listarAutores();
                case 4 -> listarAutoresVivosEnAnio();
                case 5 -> listarLibrosPorIdioma();
                case 6 -> estadisticasPorIdioma();
                case 7 -> top10LibrosMasDescargados();
                case 8 -> buscarAutorPorNombre();
                case 9 -> estadisticasGenerales();
                case 0 -> System.out.println("\n✅ ¡Hasta pronto! Gracias por usar LiterAlura.\n");
                default -> System.out.println("⚠️  Opción inválida. Por favor elige entre 0 y 9.");
            }
        }
    }

    // ─────────────────────────────────────────
    // 1. BUSCAR LIBRO POR TÍTULO
    // ─────────────────────────────────────────
    private void buscarLibroPorTitulo() {
        System.out.println("\n── BUSCAR LIBRO POR TÍTULO ──");
        System.out.print("Ingresa el título del libro: ");
        String tituloIngresado = teclado.nextLine().trim();

        if (tituloIngresado.isEmpty()) {
            System.out.println("⚠️  El título no puede estar vacío.");
            return;
        }

        // Verificar si ya existe en BD
        Optional<Libro> libroExistente = libroRepository.findByTituloContainingIgnoreCase(tituloIngresado);
        if (libroExistente.isPresent()) {
            System.out.println("\n📖 El libro ya se encuentra en la base de datos:");
            System.out.println(libroExistente.get());
            return;
        }

        // Consultar a la API
        String url = URL_BASE + "?search=" + tituloIngresado.replace(" ", "+");
        try {
            String json = consumoAPI.obtenerDatos(url);
            DatosRespuestaAPI respuesta = conversor.obtenerDatos(json, DatosRespuestaAPI.class);

            if (respuesta.resultados() == null || respuesta.resultados().isEmpty()) {
                System.out.println("❌ No se encontró ningún libro con ese título en la API.");
                return;
            }

            // Tomamos el primer resultado
            DatosLibro datosLibro = respuesta.resultados().get(0);
            Libro libro = new Libro(datosLibro);

            // Verificar si el autor ya existe en BD
            if (libro.getAutor() != null) {
                Optional<Autor> autorExistente = autorRepository.findByNombre(libro.getAutor().getNombre());
                autorExistente.ifPresent(libro::setAutor);
            }

            libroRepository.save(libro);
            System.out.println("\n✅ Libro guardado exitosamente:");
            System.out.println(libro);

        } catch (RuntimeException e) {
            System.out.println("❌ Error al buscar el libro: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────
    // 2. LISTAR TODOS LOS LIBROS
    // ─────────────────────────────────────────
    private void listarTodosLosLibros() {
        System.out.println("\n── LISTA DE TODOS LOS LIBROS ──");
        List<Libro> libros = libroRepository.findAll();

        if (libros.isEmpty()) {
            System.out.println("📭 No hay libros registrados. ¡Busca un libro primero!");
            return;
        }

        System.out.println("📚 Total de libros: " + libros.size());
        libros.forEach(System.out::println);
    }

    // ─────────────────────────────────────────
    // 3. LISTAR AUTORES
    // ─────────────────────────────────────────
    private void listarAutores() {
        System.out.println("\n── LISTA DE AUTORES ──");
        List<Autor> autores = autorRepository.findAll();

        if (autores.isEmpty()) {
            System.out.println("📭 No hay autores registrados todavía.");
            return;
        }

        System.out.println("✍️  Total de autores: " + autores.size());
        autores.forEach(System.out::println);
    }

    // ─────────────────────────────────────────
    // 4. LISTAR AUTORES VIVOS EN UN AÑO
    // ─────────────────────────────────────────
    private void listarAutoresVivosEnAnio() {
        System.out.println("\n── AUTORES VIVOS EN UN AÑO ──");
        System.out.print("Ingresa el año: ");

        String entrada = teclado.nextLine().trim();
        Integer anio;

        try {
            anio = Integer.parseInt(entrada);
        } catch (NumberFormatException e) {
            System.out.println("⚠️  Por favor, ingresa un año válido (ej: 1850).");
            return;
        }

        if (anio < 0 || anio > 2100) {
            System.out.println("⚠️  El año ingresado parece inválido.");
            return;
        }

        List<Autor> autoresVivos = autorRepository.findAutoresVivosEnAnio(anio);

        if (autoresVivos.isEmpty()) {
            System.out.println("❌ No se encontraron autores vivos en el año " + anio + ".");
        } else {
            System.out.println("✅ Autores vivos en el año " + anio + ":");
            autoresVivos.forEach(System.out::println);
        }
    }

    // ─────────────────────────────────────────
    // 5. LISTAR LIBROS POR IDIOMA
    // ─────────────────────────────────────────
    private void listarLibrosPorIdioma() {
        System.out.println("\n── LISTAR LIBROS POR IDIOMA ──");
        System.out.println("Idiomas disponibles:");
        System.out.println("  es - Español");
        System.out.println("  en - Inglés");
        System.out.println("  fr - Francés");
        System.out.println("  pt - Portugués");
        System.out.println("  de - Alemán");
        System.out.println("  it - Italiano");
        System.out.println("  la - Latín");
        System.out.print("\nIngresa el código del idioma: ");

        String codigoIdioma = teclado.nextLine().trim().toLowerCase();
        Idioma idioma = Idioma.fromCodigo(codigoIdioma);

        if (idioma == null) {
            System.out.println("⚠️  Código de idioma no reconocido: " + codigoIdioma);
            return;
        }

        List<Libro> libros = libroRepository.findByIdioma(idioma);

        if (libros.isEmpty()) {
            System.out.println("❌ No se encontraron libros en " + idioma.getDescripcion() + ".");
        } else {
            System.out.println("📚 Libros en " + idioma.getDescripcion() + " (" + libros.size() + " encontrados):");
            libros.forEach(System.out::println);
        }
    }

    // ─────────────────────────────────────────
    // 6. ESTADÍSTICAS POR IDIOMA
    // ─────────────────────────────────────────
    private void estadisticasPorIdioma() {
        System.out.println("\n── CANTIDAD DE LIBROS POR IDIOMA ──");
        List<Libro> todosLosLibros = libroRepository.findAll();

        if (todosLosLibros.isEmpty()) {
            System.out.println("📭 No hay libros en la base de datos.");
            return;
        }

        Map<Idioma, Long> conteoPorIdioma = todosLosLibros.stream()
                .filter(l -> l.getIdioma() != null)
                .collect(Collectors.groupingBy(Libro::getIdioma, Collectors.counting()));

        System.out.println("📊 Distribución de libros por idioma:");
        System.out.println("──────────────────────────────────");
        conteoPorIdioma.entrySet().stream()
                .sorted(Map.Entry.<Idioma, Long>comparingByValue().reversed())
                .forEach(e -> System.out.printf("  %-15s : %d libro(s)%n",
                        e.getKey().getDescripcion(), e.getValue()));
        System.out.println("──────────────────────────────────");
    }

    // ─────────────────────────────────────────
    // 7. TOP 10 LIBROS MÁS DESCARGADOS
    // ─────────────────────────────────────────
    private void top10LibrosMasDescargados() {
        System.out.println("\n── TOP 10 LIBROS MÁS DESCARGADOS ──");
        List<Libro> top10 = libroRepository.findTop10ByOrderByNumeroDescargasDesc();

        if (top10.isEmpty()) {
            System.out.println("📭 No hay libros en la base de datos.");
            return;
        }

        System.out.println("🏆 Top 10 libros por descargas:");
        for (int i = 0; i < top10.size(); i++) {
            Libro libro = top10.get(i);
            System.out.printf("  %2d. %-50s | %-20s | %,d descargas%n",
                    i + 1,
                    truncar(libro.getTitulo(), 50),
                    libro.getAutor() != null ? truncar(libro.getAutor().getNombre(), 20) : "Desconocido",
                    libro.getNumeroDescargas() != null ? libro.getNumeroDescargas() : 0);
        }
    }

    // ─────────────────────────────────────────
    // 8. BUSCAR AUTOR POR NOMBRE
    // ─────────────────────────────────────────
    private void buscarAutorPorNombre() {
        System.out.println("\n── BUSCAR AUTOR POR NOMBRE ──");
        System.out.print("Ingresa el nombre (o parte del nombre) del autor: ");
        String nombre = teclado.nextLine().trim();

        if (nombre.isEmpty()) {
            System.out.println("⚠️  El nombre no puede estar vacío.");
            return;
        }

        List<Autor> autores = autorRepository.findByNombreContainingIgnoreCase(nombre);

        if (autores.isEmpty()) {
            System.out.println("❌ No se encontró ningún autor con ese nombre en la base de datos.");
        } else {
            System.out.println("✅ Autores encontrados (" + autores.size() + "):");
            autores.forEach(System.out::println);
        }
    }

    // ─────────────────────────────────────────
    // 9. ESTADÍSTICAS GENERALES
    // ─────────────────────────────────────────
    private void estadisticasGenerales() {
        System.out.println("\n── ESTADÍSTICAS GENERALES ──");
        List<Libro> libros = libroRepository.findAll();

        if (libros.isEmpty()) {
            System.out.println("📭 No hay datos suficientes para generar estadísticas.");
            return;
        }

        DoubleSummaryStatistics stats = libros.stream()
                .filter(l -> l.getNumeroDescargas() != null)
                .mapToDouble(Libro::getNumeroDescargas)
                .summaryStatistics();

        long totalAutores = autorRepository.count();

        System.out.println("──────────────────────────────────────");
        System.out.printf("  📚 Total de libros registrados : %d%n", stats.getCount());
        System.out.printf("  ✍️  Total de autores registrados: %d%n", totalAutores);
        System.out.printf("  ⬇️  Descargas máximas          : %,.0f%n", stats.getMax());
        System.out.printf("  ⬇️  Descargas mínimas          : %,.0f%n", stats.getMin());
        System.out.printf("  📊 Promedio de descargas       : %,.2f%n", stats.getAverage());
        System.out.printf("  📈 Total de descargas          : %,.0f%n", stats.getSum());
        System.out.println("──────────────────────────────────────");
    }

    // ─────────────────────────────────────────
    // UTILIDADES
    // ─────────────────────────────────────────
    private String truncar(String texto, int maxLength) {
        if (texto == null) return "";
        return texto.length() > maxLength ? texto.substring(0, maxLength - 3) + "..." : texto;
    }
}
