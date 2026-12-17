package Biblioteca;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {

    private static final DateTimeFormatter FORMATO_FECHA_DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void main(String[] args) {
        System.out.println("Sistema de Gestión de Biblioteca");
        HibernateUtil.getCurrentSession();

        Scanner sc = new Scanner(System.in);
        int opcionPrincipal = -1;

        while (opcionPrincipal != 0) {
            System.out.println("\n====================================");
            System.out.println("       SISTEMA DE BIBLIOTECA");
            System.out.println("====================================");
            System.out.println("1. Gestionar libros");
            System.out.println("2. Gestionar socios");
            System.out.println("3. Gestionar ejemplares");
            System.out.println("4. Gestionar préstamos");
            System.out.println("0. Salir");
            System.out.print("\nSeleccione una opción: ");

            opcionPrincipal = leerEntero(sc);

            switch (opcionPrincipal) {
                case 1:
                    menuLibros(sc);
                    break;
                case 2:
                    menuSocios(sc);
                    break;
                case 3:
                    menuEjemplares(sc);
                    break;
                case 4:
                    menuPrestamos(sc);
                    break;
                case 0:
                    System.out.println("Saliendo del sistema...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }

        HibernateUtil.closeSession();
        sc.close();
    }

    private static int leerEntero(Scanner sc) {
        while (true) {
            String texto = sc.nextLine().trim();
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.print("Ingrese un número válido: ");
            }
        }
    }

    private static int leerEnteroPositivo(Scanner sc, String prompt) {
        System.out.print(prompt);
        while (true) {
            int valor = leerEntero(sc);
            if (valor > 0) {
                return valor;
            }
            System.out.print("Debe ingresar un número mayor que 0: ");
        }
    }

    private static String leerTextoNoVacio(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String texto = sc.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("Este campo es obligatorio y no puede quedar vacío.");
        }
    }

    private static String leerFechaValida(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String texto = sc.nextLine().trim();
            try {
                LocalDate.parse(texto);
                return texto;
            } catch (DateTimeParseException e) {
                System.out.println("Fecha inválida. Use el formato AAAA-MM-DD (ejemplo: 2026-05-01).");
            }
        }
    }

    private static String leerFechaDdMmAyyy(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String texto = sc.nextLine().trim();
            try {
                LocalDate.parse(texto, FORMATO_FECHA_DMY);
                return texto;
            } catch (DateTimeParseException e) {
                System.out.println("Fecha inválida. Use el formato DD/MM/AAAA (ejemplo: 17/12/2026).");
            }
        }
    }

    private static String leerEstadoEjemplar(Scanner sc) {
        while (true) {
            System.out.println("Seleccione el nuevo estado:");
            System.out.println("1. Disponible");
            System.out.println("2. Prestado");
            System.out.print("Opción: ");
            int op = leerEntero(sc);
            if (op == 1) {
                return "Disponible";
            } else if (op == 2) {
                return "Prestado";
            } else {
                System.out.println("Opción inválida. Elija 1 o 2.");
            }
        }
    }

    private static void menuLibros(Scanner sc) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- GESTIÓN DE LIBROS ---");
            System.out.println("1. Agregar libro");
            System.out.println("2. Listar libros");
            System.out.println("3. Buscar libro por ISBN");
            System.out.println("4. Modificar libro");
            System.out.println("5. Eliminar libro");
            System.out.println("0. Volver");
            System.out.print("Seleccione una opción: ");
            op = leerEntero(sc);

            switch (op) {
                case 1:
                    String isbn = leerTextoNoVacio(sc, "ISBN: ");
                    String titulo = leerTextoNoVacio(sc, "Título: ");
                    String autor = leerTextoNoVacio(sc, "Autor: ");
                    String editorial = leerTextoNoVacio(sc, "Editorial: ");
                    int anio = leerEnteroPositivo(sc, "Año de publicación: ");
                    Libro.agregarLibro(new Libro(isbn, titulo, autor, editorial, anio));
                    break;
                case 2:
                    Libro.listarLibros();
                    break;
                case 3:
                    String isbnBuscado = leerTextoNoVacio(sc, "ISBN: ");
                    Libro.buscarPorIsbn(isbnBuscado);
                    break;
                case 4:
                    String isbnMod = leerTextoNoVacio(sc, "ISBN del libro a modificar: ");
                    if (!Libro.existeIsbn(isbnMod)) {
                        System.out.println("No se encontró un libro con ese ISBN.");
                        break;
                    }
                    String tituloMod = leerTextoNoVacio(sc, "Nuevo título: ");
                    String autorMod = leerTextoNoVacio(sc, "Nuevo autor: ");
                    String editorialMod = leerTextoNoVacio(sc, "Nueva editorial: ");
                    int anioMod = leerEnteroPositivo(sc, "Nuevo año de publicación: ");
                    Libro.actualizarLibro(new Libro(isbnMod, tituloMod, autorMod, editorialMod, anioMod));
                    break;
                case 5:
                    String isbnElim = leerTextoNoVacio(sc, "ISBN del libro a eliminar: ");
                    Libro libroElim = Libro.obtenerPorIsbn(isbnElim);

                    if (libroElim == null) {
                        System.out.println("No se encontró un libro con ese ISBN.");
                    } else {
                        if (Libro.tieneEjemplares(isbnElim)) {
                            System.out.println("Atención: el libro \"" + libroElim.getTitulo()
                                    + "\" tiene ejemplares asociados. Si elimina el libro, también se eliminarán estos ejemplares.");
                        }

                        System.out.print("¿Desea continuar? (S/N): ");
                        String confirmacion = sc.nextLine().trim();

                        if (confirmacion.equalsIgnoreCase("S")) {
                            Libro.eliminarLibro(isbnElim);
                        } else {
                            System.out.println("Se ha cancelado la acción.");
                        }
                    }
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    private static void menuSocios(Scanner sc) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- GESTIÓN DE SOCIOS ---");
            System.out.println("1. Agregar socio");
            System.out.println("2. Listar socios");
            System.out.println("3. Buscar socio por DNI");
            System.out.println("4. Modificar socio");
            System.out.println("5. Eliminar socio");
            System.out.println("0. Volver");
            System.out.print("Seleccione una opción: ");
            op = leerEntero(sc);

            switch (op) {
                case 1:
                    String nom = leerTextoNoVacio(sc, "Nombre: ");
                    String dni = leerTextoNoVacio(sc, "DNI: ");
                    String tel = leerTextoNoVacio(sc, "Teléfono: ");
                    String fecha = leerFechaValida(sc, "Fecha de alta (AAAA-MM-DD): ");
                    Socio.agregarSocio(new Socio(nom, dni, tel, fecha));
                    break;
                case 2:
                    Socio.listarSocios();
                    break;
                case 3:
                    String dniBuscado = leerTextoNoVacio(sc, "DNI: ");
                    Socio.buscarPorDni(dniBuscado);
                    break;
                case 4:
                    int idMod = leerEnteroPositivo(sc, "ID del socio a modificar: ");
                    if (!Socio.existeSocioPorId(idMod)) {
                        System.out.println("No se encontró un socio con el ID: " + idMod);
                        break;
                    }
                    String nomMod = leerTextoNoVacio(sc, "Nuevo nombre: ");
                    String telMod = leerTextoNoVacio(sc, "Nuevo teléfono: ");
                    Socio.actualizarSocio(idMod, nomMod, telMod);
                    break;
                case 5:
                    int idElim = leerEnteroPositivo(sc, "ID del socio a eliminar: ");
                    Socio socioElim = Socio.obtenerPorId(idElim);
                    if (socioElim == null) {
                        System.out.println("No se encontró un socio con el ID: " + idElim);
                        break;
                    }
                    if (Socio.tienePrestamos(idElim)) {
                        System.out.println("No se puede eliminar al socio \"" + socioElim.getNombre()
                                + "\" porque posee préstamos asociados.");
                        break;
                    }
                    System.out.print("¿Está seguro de eliminar al socio \"" + socioElim.getNombre() + "\"? (S/N): ");
                    if (sc.nextLine().trim().equalsIgnoreCase("S")) {
                        Socio.eliminarSocio(idElim);
                    } else {
                        System.out.println("Eliminación cancelada.");
                    }
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    private static void menuEjemplares(Scanner sc) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- GESTIÓN DE EJEMPLARES ---");
            System.out.println("1. Agregar ejemplar");
            System.out.println("2. Listar ejemplares de un libro");
            System.out.println("3. Modificar estado de ejemplar");
            System.out.println("0. Volver");
            System.out.print("Seleccione una opción: ");
            op = leerEntero(sc);

            switch (op) {
                case 1:
                    String isbn = leerTextoNoVacio(sc, "ISBN del libro: ");
                    int nro = leerEnteroPositivo(sc, "Número de ejemplar: ");
                    Ejemplar.agregarEjemplar(isbn, nro);
                    break;
                case 2:
                    String isbnListado = leerTextoNoVacio(sc, "ISBN del libro: ");
                    Ejemplar.listarPorLibro(isbnListado);
                    break;
                case 3:
                    String isbnEst = leerTextoNoVacio(sc, "ISBN del libro: ");
                    int nroEst = leerEnteroPositivo(sc, "Número de ejemplar: ");
                    String nuevoEst = leerEstadoEjemplar(sc);
                    Ejemplar.actualizarEstado(isbnEst, nroEst, nuevoEst);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    private static void menuPrestamos(Scanner sc) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- GESTIÓN DE PRÉSTAMOS ---");
            System.out.println("1. Registrar préstamo");
            System.out.println("2. Registrar devolución");
            System.out.println("3. Listar préstamos");
            System.out.println("0. Volver");
            System.out.print("Seleccione una opción: ");
            op = leerEntero(sc);

            switch (op) {
                case 1:
                    int idSocio = leerEnteroPositivo(sc, "ID del socio: ");
                    String isbn = leerTextoNoVacio(sc, "ISBN del libro: ");
                    int nroEj = leerEnteroPositivo(sc, "Número de ejemplar: ");
                    String fPrest = leerFechaDdMmAyyy(sc, "Fecha del préstamo (DD/MM/AAAA): ");
                    String fPrev = leerFechaDdMmAyyy(sc, "Fecha prevista de devolución (DD/MM/AAAA): ");
                    Prestamo.registrarPrestamo(idSocio, isbn, nroEj, fPrest, fPrev);
                    break;
                case 2:
                    int idPrest = leerEnteroPositivo(sc, "ID del préstamo: ");
                    Prestamo.registrarDevolucion(idPrest);
                    break;
                case 3:
                    Prestamo.listarPrestamos();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }
}