# 📚 LiterAlura — Catálogo de Libros

![Java](https://img.shields.io/badge/Java-17+-orange?logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.3-green?logo=springboot)
![MySQL](https://img.shields.io/badge/MySQL-8.0+-blue?logo=mysql)
![Maven](https://img.shields.io/badge/Maven-4+-red?logo=apachemaven)
![Status](https://img.shields.io/badge/Status-Completed-brightgreen)

> Challenge de programación del programa **ONE (Oracle Next Education)** en colaboración con **Alura Latam**.

---

## 📖 Descripción

**LiterAlura** es un catálogo de libros interactivo que opera completamente desde la consola. Permite buscar libros a través de la API pública [Gutendex](https://gutendex.com/), persistir los datos en una base de datos MySQL y consultar información variada sobre libros y autores.

---

## 🚀 Funcionalidades

| #  | Opción                                        | Descripción                                                          |
|----|-----------------------------------------------|----------------------------------------------------------------------|
| 1  | **Buscar libro por título**                   | Consulta la API Gutendex y guarda el primer resultado en la BD       |
| 2  | **Listar todos los libros**                   | Muestra todos los libros registrados en la base de datos             |
| 3  | **Listar autores registrados**                | Muestra todos los autores almacenados                                |
| 4  | **Listar autores vivos en un año**            | Filtra autores que estaban vivos en el año ingresado (derived query) |
| 5  | **Listar libros por idioma**                  | Filtra libros por código de idioma (es, en, fr, pt, de, it, la)     |
| 6  | **Estadísticas de libros por idioma**         | Muestra el conteo de libros agrupados por idioma                     |
| 7  | **Top 10 libros más descargados**             | Ranking de los 10 libros con mayor número de descargas               |
| 8  | **Buscar autor por nombre**                   | Busca autores en la BD por nombre parcial (ignorando mayúsculas)     |
| 9  | **Estadísticas generales**                    | Muestra estadísticas usando `DoubleSummaryStatistics` de Java Streams|
| 0  | **Salir**                                     | Termina la aplicación                                                |

---

## 🛠️ Tecnologías utilizadas

- **Java 17+** — Lenguaje principal
- **Spring Boot 3.2.3** — Framework de aplicación
- **Spring Data JPA** — Persistencia y repositorios
- **MySQL 8+** — Base de datos relacional
- **Jackson 2.16** — Deserialización JSON
- **HttpClient (Java 11+)** — Consumo de la API REST
- **Maven 4** — Gestión de dependencias

---

## 📁 Estructura del Proyecto

```
literalura/
├── src/
│   └── main/
│       ├── java/com/alura/literalura/
│       │   ├── LiteraluraApplication.java   ← Punto de entrada (CommandLineRunner)
│       │   ├── model/
│       │   │   ├── Autor.java               ← Entidad JPA Autor
│       │   │   ├── Libro.java               ← Entidad JPA Libro
│       │   │   ├── Idioma.java              ← Enum de idiomas
│       │   │   ├── DatosAutor.java          ← Record para deserialización JSON
│       │   │   ├── DatosLibro.java          ← Record para deserialización JSON
│       │   │   └── DatosRespuestaAPI.java   ← Record raíz de la API
│       │   ├── repository/
│       │   │   ├── AutorRepository.java     ← JpaRepository + derived queries
│       │   │   └── LibroRepository.java     ← JpaRepository + derived queries
│       │   ├── service/
│       │   │   ├── ConsumoAPI.java          ← HttpClient para llamar la API
│       │   │   ├── IConvierteDatos.java     ← Interfaz genérica de conversión
│       │   │   └── ConvierteDatos.java      ← Implementación con ObjectMapper
│       │   └── principal/
│       │       └── Principal.java           ← Lógica del menú interactivo
│       └── resources/
│           └── application.properties       ← Configuración MySQL y JPA
└── pom.xml                                  ← Dependencias Maven
```

---

## ⚙️ Configuración y ejecución

### Prerrequisitos

- Java JDK 17 o superior
- Maven 4+
- MySQL 8+ en ejecución

### Pasos

1. **Clona el repositorio:**
   ```bash
   git clone https://github.com/tu-usuario/literalura.git
   cd literalura
   ```

2. **Configura la base de datos** en `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/literalura_db?createDatabaseIfNotExist=true
   spring.datasource.username=root
   spring.datasource.password=tu_password
   ```

3. **Compila y ejecuta:**
   ```bash
   mvn spring-boot:run
   ```

---

## 🌐 API utilizada

**[Gutendex](https://gutendex.com/)** — Catálogo con más de 70.000 libros del Project Gutenberg.

- URL base: `https://gutendex.com/books/`
- Búsqueda por título: `https://gutendex.com/books/?search=frankenstein`
- No requiere API key

---

## 🗃️ Modelo de datos

```
┌─────────────────────┐         ┌────────────────────────┐
│       autores        │         │         libros          │
├─────────────────────┤         ├────────────────────────┤
│ id (PK)             │◄────────│ id (PK)                │
│ nombre (UNIQUE)     │  1:N    │ titulo (UNIQUE)         │
│ anio_nacimiento     │         │ autor_id (FK)           │
│ anio_fallecimiento  │         │ idioma (ENUM)           │
└─────────────────────┘         │ numero_descargas        │
                                 └────────────────────────┘
```

---

## 👨‍💻 Autor

Desarrollado como parte del **Challenge LiterAlura** — Programa ONE | Alura Latam.

---

## 📄 Licencia

Este proyecto es de uso educativo y está bajo la licencia [MIT](LICENSE).
