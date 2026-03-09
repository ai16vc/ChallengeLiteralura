package com.alura.literalura.principal;

import com.alura.literalura.model.Autor;
import com.alura.literalura.model.Datos;
import com.alura.literalura.model.DatosAutor;
import com.alura.literalura.model.Libro;
import com.alura.literalura.repository.LibroRepository;
import com.alura.literalura.service.ConsumoAPI;
import com.alura.literalura.service.ConvierteDatos;
import java.util.Scanner;
import java.util.List;
import java.util.InputMismatchException;
import java.util.Optional;
import com.alura.literalura.repository.AutorRepository;

public class Principal {
    private Scanner lectura = new Scanner(System.in);
    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private final String URL_BASE = "https://gutendex.com/books/";
    private ConvierteDatos conversor = new ConvierteDatos();

    private LibroRepository repositorio;
    private AutorRepository autorRepository;

    public Principal(LibroRepository repository, AutorRepository autorRepository) {
        this.repositorio = repository;
        this.autorRepository = autorRepository;
    }

    public void muestraElMenu() {
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    1 - Buscar libro por título
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                    6 - Estadísticas de libros por idioma
                                  
                    0 - Salir
                    """;
            System.out.println(menu);

            if (lectura.hasNextInt()) {
                opcion = lectura.nextInt();
                lectura.nextLine();

                switch (opcion) {
                    case 1:
                        buscarLibroWeb();
                        break;
                    case 2:
                        mostrarLibrosBuscados();
                        break;
                    case 3:
                        listarAutoresRegistrados();
                        break;
                    case 4:
                        listarAutoresVivos();
                        break;
                    case 5:
                        listarLibrosPorIdioma();
                        break;
                    case 6:
                        mostrarEstadisticasPorIdioma();
                        break;
                    case 0:
                        System.out.println("Cerrando la aplicación...");
                        break;
                    default:
                        System.out.println("Opción inválida");
                }
            } else {
                System.out.println("Por favor, ingresa un número válido.");
                lectura.nextLine();
            }
        }
    }

    private void buscarLibroWeb() {
        Datos datos = getDatosLibro();


        if (datos != null && !datos.resultados().isEmpty()) {
            var datosLibro = datos.resultados().get(0);


            if (datosLibro.titulo().length() < 3) {
                System.out.println("\n[!] El resultado obtenido es muy corto o inválido.\n");
                return;
            }

            Optional<Libro> libroExistente = repositorio.findByTituloContainsIgnoreCase(datosLibro.titulo());

            if (libroExistente.isPresent()) {
                System.out.println("\nEl libro '" + datosLibro.titulo() + "' ya se encuentra en la base de datos.\n");
            } else {
                Libro libro = new Libro(datosLibro);

                if (!datosLibro.autor().isEmpty()) {
                    DatosAutor datosAutor = datosLibro.autor().get(0);
                    Autor autor = new Autor(datosAutor);
                    libro.setAutor(autor);
                }

                repositorio.save(libro);

                System.out.println("\n--- LIBRO GUARDADO ---");
                System.out.println(libro);
            }
        } else {
            System.out.println("\n LIBRO NO ENCONTRADO.\n");
        }
    }

    private Datos getDatosLibro() {
        System.out.println("Ingrese el nombre del libro que desea buscar:");
        var nombreLibro = lectura.nextLine();
        var json = consumoAPI.obtenerDatos(URL_BASE + "?search=" + nombreLibro.replace(" ", "+"));
        Datos datos = conversor.obtenerDatos(json, Datos.class);
        return datos;
    }

    private void mostrarLibrosBuscados() {
        List<Libro> libros = repositorio.findAll();

        if (libros.isEmpty()) {
            System.out.println("\nNO HAY LIBROS REGISTRADOS AUN.\n");
        } else {
            System.out.println("\n--- LIBROS REGISTRADOS EN LA BASE DE DATOS ---");
            libros.forEach(System.out::println);
            System.out.println("-------------------------------------------\n");
        }
    }

    private void listarLibrosPorIdioma() {
        System.out.println("Escriba el idioma que desea buscar: ");
        System.out.println("es - español");
        System.out.println("en - inglés");
        System.out.println("fr - francés");
        System.out.println("pt - portugués");

        var idiomaId = lectura.nextLine().toLowerCase();

        List<Libro> librosPorIdioma = repositorio.findByIdioma(idiomaId);


        String nombreIdioma = switch (idiomaId) {
            case "es" -> "Español";
            case "en" -> "Inglés";
            case "fr" -> "Francés";
            case "pt" -> "Portugués";
            default -> idiomaId;
        };

        if (librosPorIdioma.isEmpty()) {

            System.out.println("\nNo se encontraron libros registrados en el idioma: " + nombreIdioma + "\n");
        } else {
            System.out.println("\n--- LIBROS EN " + nombreIdioma.toUpperCase() + " ---");
            librosPorIdioma.forEach(System.out::println);
            System.out.println("----------------------------------------\n");
        }
    }

    private void listarAutoresRegistrados() {
        List<Libro> libros = repositorio.findAll();

        if (libros.isEmpty()) {
            System.out.println("\nNo hay libros (ni autores) registrados todavía.\n");
        } else {
            System.out.println("\n--- LISTA DE AUTORES REGISTRADOS ---");

            libros.stream()
                    .map(l -> "Autor: " + (l.getAutor() != null ? l.getAutor().getNombre() : "Desconocido") + " (" +
                            (l.getAutor() != null && l.getAutor().getFechaDeNacimiento() != null ? l.getAutor().getFechaDeNacimiento() : "N/A") + " - " +
                            (l.getAutor() != null && l.getAutor().getFechaDeFallecimiento() != null ? l.getAutor().getFechaDeFallecimiento() : "N/A") + ")")
                    .distinct()
                    .sorted()
                    .forEach(System.out::println);

            System.out.println("------------------------------------\n");
        }
    }

    private void listarAutoresVivos() {
        System.out.println("Ingresa el año del autor(es) que desea buscar:");
        try {
            var anio = lectura.nextInt();
            lectura.nextLine();

            List<Autor> autores = autorRepository.findByFechaDeNacimientoLessThanEqualAndFechaDeFallecimientoGreaterThanEqual(anio, anio);

            if (autores.isEmpty()) {
                System.out.println("\nNo se encontraron autores vivos en el año " + anio + "\n");
            } else {
                System.out.println("\n--- AUTORES VIVOS EN EL AÑO " + anio + " ---");
                autores.forEach(a -> System.out.println("Autor: " + a.getNombre() + " (" + a.getFechaDeNacimiento() + " - " + a.getFechaDeFallecimiento() + ")"));
                System.out.println("-------------------------------------------\n");
            }
        } catch (InputMismatchException e) {
            System.out.println("\nError: Por favor ingresa un número de año válido.\n");
            lectura.nextLine();
        }
    }

    private void mostrarEstadisticasPorIdioma() {
        System.out.println("Ingrese el código del idioma para las estadísticas (es, en, fr, pt):");
        var idiomaId = lectura.nextLine().toLowerCase();

        Long cantidad = repositorio.countByIdiomaContains(idiomaId);

        System.out.println("\n------------------------------------------------");
        System.out.println("Cantidad de libros en el idioma '" + idiomaId + "': " + cantidad);
        System.out.println("------------------------------------------------\n");
    }

}