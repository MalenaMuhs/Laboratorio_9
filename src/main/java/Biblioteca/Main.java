package Biblioteca;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {

    private static final DateTimeFormatter FORMATO_FECHA_DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void main(String[] args) {
        System.out.println("Sistema de Gestion de Biblioteca");
        HibernateUtil.getSessionFactory();

        Scanner sc = new Scanner(System.in);
        int opcionPrincipal = -1;

        while (opcionPrincipal != 0) {
            System.out.println("\n====================================");
            System.out.println("       SISTEMA DE BIBLIOTECA");
            System.out.println("====================================");
            System.out.println("1. Gestionar libros");
            System.out.println("2. Gestionar socios");
            System.out.println("3. Gestionar ejemplares");
            System.out.println("4. Gestionar prestamos");
            System.out.println("0. Salir");
            System.out.print("\nSeleccione una opcion: ");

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
                    System.out.println("Opcion no valida.");
            }
        }

        if (HibernateUtil.getSessionFactory() != null && !HibernateUtil.getSessionFactory().isClosed()) {
            HibernateUtil.getSessionFactory().close();
        }
        sc.close();
    }

    private static int leerEntero(Scanner sc) {
        int numero = 0;
        boolean valido = false;
        while (!valido) {
            String texto = sc.nextLine().trim();
            try {
                numero = Integer.parseInt(texto);
                valido = true;
            } catch (NumberFormatException e) {
                System.out.print("Ingrese un numero válido: ");
            }
        }
        return numero;
    }

    private static int leerEnteroPositivo(Scanner sc, String prompt) {
        int valor = 0;
        boolean valido = false;
        System.out.print(prompt);
        while (!valido) {
            int candidato = leerEntero(sc);
            if (candidato > 0) {
                valor = candidato;
                valido = true;
            } else {
                System.out.print("Debe ingresar un numero mayor que 0: ");
            }
        }
        return valor;
    }

    private static String leerTextoNoVacio(Scanner sc, String prompt) {
        String texto = "";
        boolean valido = false;
        while (!valido) {
            System.out.print(prompt);
            String ingresado = sc.nextLine().trim();
            if (!ingresado.isEmpty()) {
                texto = ingresado;
                valido = true;
            } else {
                System.out.println("Este campo es obligatorio y no puede quedar vacio.");
            }
        }
        return texto;
    }

    private static String leerFechaValida(Scanner sc, String prompt) {
        String fechaTexto = "";
        boolean valida = false;
        while (!valida) {
            System.out.print(prompt);
            String ingresado = sc.nextLine().trim();
            try {
                LocalDate.parse(ingresado);
                fechaTexto = ingresado;
                valida = true;
            } catch (DateTimeParseException e) {
                System.out.println("Fecha invalida. Use el formato AAAA-MM-DD (ejemplo: 2026-05-01).");
            }
        }
        return fechaTexto;
    }

    private static String leerFechaDdMmAyyy(Scanner sc, String prompt) {
        String fechaTexto = "";
        boolean valida = false;
        while (!valida) {
            System.out.print(prompt);
            String ingresado = sc.nextLine().trim();
            try {
                LocalDate.parse(ingresado, FORMATO_FECHA_DMY);
                fechaTexto = ingresado;
                valida = true;
            } catch (DateTimeParseException e) {
                System.out.println("Fecha invalida. Use el formato DD/MM/AAAA (ejemplo: 17/12/2026).");
            }
        }
        return fechaTexto;
    }

    private static String leerEstadoEjemplar(Scanner sc) {
        String estado = "";
        boolean valido = false;
        while (!valido) {
            System.out.println("Seleccione el nuevo estado:");
            System.out.println("1. Disponible");
            System.out.println("2. Prestado");
            System.out.print("Opcion: ");
            int op = leerEntero(sc);
            if (op == 1) {
                estado = "Disponible";
                valido = true;
            } else if (op == 2) {
                estado = "Prestado";
                valido = true;
            } else {
                System.out.println("Opcion invalida. Elija 1 o 2.");
            }
        }
        return estado;
    }

    private static void menuLibros(Scanner sc) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- GESTION DE LIBROS ---");
            System.out.println("1. Agregar libro");
            System.out.println("2. Listar libros");
            System.out.println("3. Buscar libro por ISBN");
            System.out.println("4. Modificar libro");
            System.out.println("5. Eliminar libro");
            System.out.println("0. Volver");
            System.out.print("Seleccione una opcion: ");
            op = leerEntero(sc);

            switch (op) {
                case 1:
    
                    String isbn = leerTextoNoVacio(sc, "ISBN: ");
                    if (Libro.existeIsbn(isbn)) {
                        System.out.println("Ya existe un libro registrado con el ISBN: " + isbn);
                    } else {
                        String titulo = leerTextoNoVacio(sc, "Título: ");
                        String autor = leerTextoNoVacio(sc, "Autor: ");
                        String editorial = leerTextoNoVacio(sc, "Editorial: ");
                        int anio = leerEnteroPositivo(sc, "Anio de publicacion: ");
                        Libro.agregarLibro(new Libro(isbn, titulo, autor, editorial, anio));
                    }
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
                        System.out.println("No se encontro un libro con ese ISBN.");
                        break;
                    }
                    String tituloMod = leerTextoNoVacio(sc, "Nuevo titulo: ");
                    String autorMod = leerTextoNoVacio(sc, "Nuevo autor: ");
                    String editorialMod = leerTextoNoVacio(sc, "Nueva editorial: ");
                    int anioMod = leerEnteroPositivo(sc, "Nuevo anio de publicacion: ");
                    Libro.actualizarLibro(new Libro(isbnMod, tituloMod, autorMod, editorialMod, anioMod));
                    break;
                case 5:
                    String isbnElim = leerTextoNoVacio(sc, "ISBN del libro a eliminar: ");
                    Libro libroElim = Libro.obtenerPorIsbn(isbnElim);

                    if (libroElim == null) {
                        System.out.println("No se encontro un libro con ese ISBN.");
                    } else {
                        if (Libro.tieneEjemplares(isbnElim)) {
                            System.out.println("Atencion: el libro \"" + libroElim.getTitulo()
                                    + "\" tiene ejemplares asociados. Si elimina el libro, tambien se eliminaran estos ejemplares.");
                        }

                        System.out.print("Desea continuar? (S/N): ");
                        String confirmacion = sc.nextLine().trim();

                        if (confirmacion.equalsIgnoreCase("S")) {
                            Libro.eliminarLibro(isbnElim);
                        } else {
                            System.out.println("Se ha cancelado la accion.");
                        }
                    }
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }
        }
    }

    private static void menuSocios(Scanner sc) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- GESTION DE SOCIOS ---");
            System.out.println("1. Agregar socio");
            System.out.println("2. Listar socios");
            System.out.println("3. Buscar socio por DNI");
            System.out.println("4. Modificar socio");
            System.out.println("5. Eliminar socio");
            System.out.println("0. Volver");
            System.out.print("Seleccione una opcion: ");
            op = leerEntero(sc);

            switch (op) {
                case 1:
                    String nom = leerTextoNoVacio(sc, "Nombre: ");
                    String dni = leerTextoNoVacio(sc, "DNI: ");
                    String tel = leerTextoNoVacio(sc, "Telefono: ");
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
                        System.out.println("No se encontro un socio con el ID: " + idMod);
                        break;
                    }
                    String nomMod = leerTextoNoVacio(sc, "Nuevo nombre: ");
                    String telMod = leerTextoNoVacio(sc, "Nuevo telefono: ");
                    Socio.actualizarSocio(idMod, nomMod, telMod);
                    break;
                case 5:
                    int idElim = leerEnteroPositivo(sc, "ID del socio a eliminar: ");
                    Socio socioElim = Socio.obtenerPorId(idElim);
                    if (socioElim == null) {
                        System.out.println("No se encontro un socio con el ID: " + idElim);
                        break;
                    }
                    if (Socio.tienePrestamos(idElim)) {
                        System.out.println("No se puede eliminar al socio \"" + socioElim.getNombre()
                                + "\" porque posee prestamos asociados.");
                        break;
                    }
                    System.out.print("¿Esta seguro de eliminar al socio \"" + socioElim.getNombre() + "\"? (S/N): ");
                    if (sc.nextLine().trim().equalsIgnoreCase("S")) {
                        Socio.eliminarSocio(idElim);
                    } else {
                        System.out.println("Eliminacion cancelada.");
                    }
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }
        }
    }

    private static void menuEjemplares(Scanner sc) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- GESTION DE EJEMPLARES ---");
            System.out.println("1. Agregar ejemplar");
            System.out.println("2. Listar ejemplares de un libro");
            System.out.println("3. Modificar estado de ejemplar");
            System.out.println("0. Volver");
            System.out.print("Seleccione una opcion: ");
            op = leerEntero(sc);

            switch (op) {
                case 1:
                    String isbn = leerTextoNoVacio(sc, "ISBN del libro: ");
                    if (!Libro.existeIsbn(isbn)) {
                        System.out.println("No se encontro un libro con ese ISBN.");
                    } else {
                        int nro = leerEnteroPositivo(sc, "Numero de ejemplar: ");
                        Ejemplar.agregarEjemplar(isbn, nro);
                    }
                    break;
                case 2:
                    String isbnListado = leerTextoNoVacio(sc, "ISBN del libro: ");
                    Ejemplar.listarPorLibro(isbnListado);
                    break;
                case 3:
                    String isbnEst = leerTextoNoVacio(sc, "ISBN del libro: ");
                    if (!Libro.existeIsbn(isbnEst)) {
                        System.out.println("No se encontro un libro con ese ISBN.");
                    } else {
                        int nroEst = leerEnteroPositivo(sc, "Numero de ejemplar: ");
                        if (!Ejemplar.existeEjemplar(isbnEst, nroEst)) {
                            System.out.println("No existe el ejemplar #" + nroEst + " para ese ISBN.");
                        } else {
                            String nuevoEst = leerEstadoEjemplar(sc);
                            Ejemplar.actualizarEstado(isbnEst, nroEst, nuevoEst);
                        }
                    }
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opción no valida.");
            }
        }
    }

    private static void menuPrestamos(Scanner sc) {
        int op = -1;
        while (op != 0) {
            System.out.println("\n--- GESTIÓN DE PRÉSTAMOS ---");
            System.out.println("1. Registrar prestamo");
            System.out.println("2. Registrar devolucion");
            System.out.println("3. Listar prestamos");
            System.out.println("0. Volver");
            System.out.print("Seleccione una opcion: ");
            op = leerEntero(sc);

            switch (op) {
                case 1:
                   int idSocio = leerEnteroPositivo(sc, "ID del socio: ");
                    if (!Socio.existeSocioPorId(idSocio)) {
                        System.out.println("No existe un socio con el ID: " + idSocio);
                    } else {
                        String isbn = leerTextoNoVacio(sc, "ISBN del libro: ");
                        if (!Libro.existeIsbn(isbn)) {
                            System.out.println("No se encontro un libro con ese ISBN.");
                        } else {
                            int nroEj = leerEnteroPositivo(sc, "Numero de ejemplar: ");
                            String estadoEj = Ejemplar.obtenerEstado(isbn, nroEj);
                            if (estadoEj == null) {
                                System.out.println("No existe el ejemplar #" + nroEj + " del ISBN " + isbn + ".");
                            } else if (!"Disponible".equalsIgnoreCase(estadoEj)) {
                                System.out.println("El ejemplar #" + nroEj + " no esta disponible (estado actual: " + estadoEj + ").");
                            } else {
                                String fPrest = leerFechaDdMmAyyy(sc, "Fecha del prestamo (DD/MM/AAAA): ");
                                String fPrev = leerFechaDdMmAyyy(sc, "Fecha prevista de devolucion (DD/MM/AAAA): ");
                                Prestamo.registrarPrestamo(idSocio, isbn, nroEj, fPrest, fPrev);
                            }
                        }
                    }
                    break;
                case 2:
                    int idPrest = leerEnteroPositivo(sc, "ID del prestamo: ");
                    Prestamo.registrarDevolucion(idPrest);
                    break;
                case 3:
                    Prestamo.listarPrestamos();
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opcion no valida.");
            }
        }
    }
}