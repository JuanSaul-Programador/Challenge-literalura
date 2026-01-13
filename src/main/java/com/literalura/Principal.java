package com.literalura;

import com.literalura.api.ConsumoAPI;
import com.literalura.model.Datos;
import com.literalura.model.DatosLibros;
import com.literalura.model.DatosAutor;
import com.literalura.services.ConvierteDatos;
import com.literalura.entity.Libro;
import com.literalura.entity.Autor;
import com.literalura.repository.LibroRepository;
import com.literalura.repository.AutorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class Principal {
    private Scanner teclado = new Scanner(System.in);
    private ConsumoAPI consumoApi = new ConsumoAPI();
    private ConvierteDatos conversor = new ConvierteDatos();

    @Autowired
    private LibroRepository libroRepository;
    @Autowired
    private AutorRepository autorRepository;

    public void muestraMenu() {
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                ---------------------------------------------------
                Elija la opción a través de su número:
                1 - Buscar libro por título
                2 - Listar libros registrados
                3 - Listar autores registrados
                4 - Listar autores vivos en un determinado año
                5 - Listar libros por idioma
                6 - Top 10 libros más descargados
                7 - Buscar autor por nombre
                8 - Generar estadísticas de descargas
                9 - Listar autores nacidos después de un año
                0 - Salir
                ---------------------------------------------------
                """;
            System.out.println(menu);
            try {
                opcion = teclado.nextInt();
                teclado.nextLine();

                switch (opcion) {
                    case 1:
                        buscarLibroPorTitulo();
                        break;
                    case 2:
                        listarLibrosRegistrados();
                        break;
                    case 3:
                        listarAutoresRegistrados();
                        break;
                    case 4:
                        listarAutoresVivosEnAnio();
                        break;
                    case 5:
                        listarLibrosPorIdioma();
                        break;
                    case 6:
                        top10LibrosMasDescargados();
                        break;
                    case 7:
                        buscarAutorPorNombre();
                        break;
                    case 8:
                        generarEstadisticasLibros();
                        break;
                    case 9:
                        listarAutoresNacidosDespuesDeAnio();
                        break;
                    case 0:
                        System.out.println("Cerrando la aplicación...");
                        break;
                    default:
                        System.out.println("Opción inválida.");
                }
            } catch (java.util.InputMismatchException e) {
                System.out.println("Opción inválida. Por favor, ingrese un número.");
                teclado.nextLine();
                opcion = -1;
            }
        }
    }

    private void buscarLibroPorTitulo() {
        System.out.println("Escribe el nombre del libro que deseas buscar:");
        var titulo = teclado.nextLine();
        var json = consumoApi.obtenerDatos("https://gutendex.com/books/?search=" + titulo.replace(" ", "%20"));
        var datos = conversor.obtenerDatos(json, Datos.class);

        if (datos.resultados().isEmpty()) {
            System.out.println("No se encontraron libros con ese título.");
        } else {
            DatosLibros primerLibroDTO = datos.resultados().get(0);
            if (libroRepository.findByTitulo(primerLibroDTO.titulo()).isPresent()) {
                System.out.println("El libro '" + primerLibroDTO.titulo() + "' ya está registrado.");
            } else {
                DatosAutor datosAutorDTO = primerLibroDTO.autores().isEmpty() ? null : primerLibroDTO.autores().get(0);
                Autor autor = null;
                if (datosAutorDTO != null) {
                    autor = autorRepository.findByNombre(datosAutorDTO.nombre())
                            .orElseGet(() -> autorRepository.save(new Autor(datosAutorDTO)));
                }

                Libro nuevoLibro = new Libro(primerLibroDTO, autor);
                libroRepository.save(nuevoLibro);
                System.out.println("Libro guardado con éxito: " + nuevoLibro.getTitulo());
            }
        }
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("Aún no hay libros registrados en la base de datos.");
        } else {
            libros.forEach(libro -> System.out.println(
                    "--- Libro ---\n" +
                            "Título: " + libro.getTitulo() + "\n" +
                            "Autor: " + (libro.getAutor() != null ? libro.getAutor().getNombre() : "Desconocido") + "\n" +
                            "Idioma: " + libro.getIdioma() + "\n" +
                            "Número de descargas: " + libro.getNumeroDeDescargas() + "\n" +
                            "---------------\n"
            ));
        }
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("Aún no hay autores registrados en la base de datos.");
        } else {
            autores.forEach(autor -> System.out.println(
                    "--- Autor ---\n" +
                            "Nombre: " + autor.getNombre() + "\n" +
                            "Año de nacimiento: " + autor.getFechaDeNacimiento() + "\n" +
                            "Año de fallecimiento: " + autor.getFechaDeFallecimiento() + "\n" +
                            "Libros: " + autor.getLibros().stream().map(Libro::getTitulo).toList() + "\n" +
                            "---------------\n"
            ));
        }
    }

    private void listarAutoresVivosEnAnio() {
        System.out.println("Ingrese el año para buscar autores vivos:");
        try {
            var anio = teclado.nextInt();
            teclado.nextLine();

            List<Autor> autores = autorRepository.findAutoresVivosEnAnio(anio);

            if (autores.isEmpty()) {
                System.out.println("No se encontraron autores vivos en el año " + anio);
            } else {
                System.out.println("\n--- Autores vivos en el año " + anio + " ---");
                autores.forEach(autor -> System.out.println(
                        "--- Autor ---\n" +
                                "Nombre: " + autor.getNombre() + "\n" +
                                "Año de nacimiento: " + autor.getFechaDeNacimiento() + "\n" +
                                "Año de fallecimiento: " + (autor.getFechaDeFallecimiento() != null ? autor.getFechaDeFallecimiento() : "N/A") + "\n" +
                                "Libros: " + autor.getLibros().stream().map(Libro::getTitulo).toList() + "\n" +
                                "---------------\n"
                ));
            }
        } catch (java.util.InputMismatchException e) {
            System.out.println("Entrada inválida. Por favor, ingrese un número entero.");
            teclado.nextLine();
        }
    }

    private void listarLibrosPorIdioma() {
        System.out.println("Ingrese el idioma para buscar (ej. 'es' para español, 'en' para inglés):");
        var idioma = teclado.nextLine();
        List<Libro> libros = libroRepository.findByIdioma(idioma);

        if (libros.isEmpty()) {
            System.out.println("No se encontraron libros en el idioma '" + idioma + "'.");
        } else {
            System.out.println("\n--- Estadísticas ---");
            System.out.println("Cantidad de libros en el idioma '" + idioma + "': " + libros.size());
            System.out.println("--------------------");

            libros.forEach(libro -> System.out.println(
                    "--- Libro ---\n" +
                            "Título: " + libro.getTitulo() + "\n" +
                            "Autor: " + (libro.getAutor() != null ? libro.getAutor().getNombre() : "Desconocido") + "\n" +
                            "Número de descargas: " + libro.getNumeroDeDescargas() + "\n" +
                            "---------------\n"
            ));
        }
    }

    private void top10LibrosMasDescargados() {
        System.out.println("\n--- Top 10 Libros Más Descargados ---");
        List<Libro> top10Libros = libroRepository.findTop10ByNumeroDeDescargasGreaterThanOrderByNumeroDeDescargasDesc(0);

        if (top10Libros.isEmpty()) {
            System.out.println("Aún no hay libros registrados con descargas.");
        } else {
            top10Libros.forEach(libro -> System.out.println(
                    "Título: " + libro.getTitulo() + " - Descargas: " + libro.getNumeroDeDescargas()
            ));
        }
        System.out.println("-------------------------------------\n");
    }

    private void buscarAutorPorNombre() {
        System.out.println("Ingrese el nombre del autor a buscar:");
        var nombre = teclado.nextLine();
        Optional<Autor> autorBuscado = autorRepository.findByNombre(nombre);

        if (autorBuscado.isPresent()) {
            Autor autor = autorBuscado.get();
            System.out.println("\n--- Autor Encontrado ---");
            System.out.println("Nombre: " + autor.getNombre());
            System.out.println("Año de nacimiento: " + autor.getFechaDeNacimiento());
            System.out.println("Año de fallecimiento: " + autor.getFechaDeFallecimiento());
            System.out.println("Libros: " + autor.getLibros().stream().map(Libro::getTitulo).toList());
            System.out.println("------------------------\n");
        } else {
            System.out.println("No se encontró ningún autor con ese nombre.");
        }
    }

    private void generarEstadisticasLibros() {
        DoubleSummaryStatistics stats = libroRepository.findAll().stream()
                .mapToDouble(Libro::getNumeroDeDescargas)
                .filter(d -> d > 0)
                .summaryStatistics();

        System.out.println("\n--- Estadísticas de Descargas ---");
        System.out.println("Promedio de descargas: " + stats.getAverage());
        System.out.println("Máximo de descargas: " + stats.getMax());
        System.out.println("Mínimo de descargas: " + stats.getMin());
        System.out.println("Total de libros con descargas: " + stats.getCount());
        System.out.println("--------------------------------\n");
    }

    private void listarAutoresNacidosDespuesDeAnio() {
        System.out.println("Ingrese el año para buscar autores nacidos después de:");
        try {
            var anio = teclado.nextInt();
            teclado.nextLine();
            List<Autor> autores = autorRepository.findByFechaDeNacimientoGreaterThan(anio);

            if (autores.isEmpty()) {
                System.out.println("No se encontraron autores nacidos después del año " + anio);
            } else {
                autores.forEach(autor -> System.out.println(
                        "--- Autor ---\n" +
                                "Nombre: " + autor.getNombre() + "\n" +
                                "Año de nacimiento: " + autor.getFechaDeNacimiento() + "\n" +
                                "---------------\n"
                ));
            }
        } catch (java.util.InputMismatchException e) {
            System.out.println("Entrada inválida. Por favor, ingrese un número entero.");
            teclado.nextLine();
        }
    }
}