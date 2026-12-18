package Biblioteca;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.query.Query;

@Entity
@Table(name = "PRESTAMO")
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_prestamo")
    private int idPrestamo;

    @Column(name = "id_socio", nullable = false)
    private int idSocio;

    @Column(name = "ISBN", nullable = false, length = 30)
    private String isbn;

    @Column(name = "nro_ejemplar", nullable = false)
    private int nroEjemplar;

    @Column(name = "fecha_prestamo", nullable = false)
    private String fechaPrestamo;

    @Column(name = "fecha_devolucion_prevista", nullable = false)
    private String fechaDevolucionPrevista;

    @Column(name = "fecha_devolucion_real")
    private String fechaDevolucionReal;

    public Prestamo() {
    }

    public Prestamo(int idPrestamo, int idSocio, String isbn, int nroEjemplar,
            String fechaPrestamo, String fechaDevolucionPrevista, String fechaDevolucionReal) {
        this.idPrestamo = idPrestamo;
        this.idSocio = idSocio;
        this.isbn = isbn;
        this.nroEjemplar = nroEjemplar;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucionPrevista = fechaDevolucionPrevista;
        this.fechaDevolucionReal = fechaDevolucionReal;
    }

    public int getIdPrestamo() {
        return idPrestamo;
    }

    public void setIdPrestamo(int idPrestamo) {
        this.idPrestamo = idPrestamo;
    }

    public int getIdSocio() {
        return idSocio;
    }

    public void setIdSocio(int idSocio) {
        this.idSocio = idSocio;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public int getNroEjemplar() {
        return nroEjemplar;
    }

    public void setNroEjemplar(int nroEjemplar) {
        this.nroEjemplar = nroEjemplar;
    }

    public String getFechaPrestamo() {
        return fechaPrestamo;
    }

    public void setFechaPrestamo(String fechaPrestamo) {
        this.fechaPrestamo = fechaPrestamo;
    }

    public String getFechaDevolucionPrevista() {
        return fechaDevolucionPrevista;
    }

    public void setFechaDevolucionPrevista(String fechaDevolucionPrevista) {
        this.fechaDevolucionPrevista = fechaDevolucionPrevista;
    }

    public String getFechaDevolucionReal() {
        return fechaDevolucionReal;
    }

    public void setFechaDevolucionReal(String fechaDevolucionReal) {
        this.fechaDevolucionReal = fechaDevolucionReal;
    }

    public static void listarPrestamos() {
        List<Object[]> filas = new ArrayList<>();
        try (Session session = HibernateUtil.getCurrentSession()) {
            session.beginTransaction();

            String hql = "SELECT p.idPrestamo, s.nombre, l.titulo, p.nroEjemplar, "
                    + "p.fechaPrestamo, p.fechaDevolucionPrevista, p.fechaDevolucionReal "
                    + "FROM Prestamo p, Socio s, Libro l "
                    + "WHERE p.idSocio = s.idSocio AND p.isbn = l.isbn "
                    + "ORDER BY p.idPrestamo";

            Query<Object[]> query = session.createQuery(hql, Object[].class);
            filas = query.getResultList();
            session.getTransaction().commit();
        } catch (HibernateException he) {
            System.out.println("Error al listar préstamos: " + he.getMessage());
        }

        System.out.println("\n--- LISTADO DE PRÉSTAMOS ---");
        System.out.println("id_prestamo | nombre | titulo | nro_ejemplar | fecha_prestamo | fecha_devolucion_prevista | fecha_devolucion_real");
        System.out.println("--------------------------------------------------------------------------------------------------------");

        if (filas.isEmpty()) {
            System.out.println("No hay préstamos registrados.");
        } else {
            for (Object[] fila : filas) {
                Object devReal = fila[6];//devolucion
                if (devReal == null || devReal.toString().isBlank()) {
                    devReal = "Pendiente";
                }
                System.out.println(fila[0] + " | "
                        + fila[1] + " | "
                        + fila[2] + " | "
                        + fila[3] + " | "
                        + fila[4] + " | "
                        + fila[5] + " | "
                        + devReal);
            }
        }
    }

    public static void registrarPrestamo(int idSocio, String isbn, int nroEjemplar, String fechaPrestamo, String fechaPrevista) {
        boolean puedeRegistrar = true;
        LocalDate ldPrestamo = null;
        LocalDate ldPrevista = null;

        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacio.");
            puedeRegistrar = false;
        } else if (!Socio.existeSocioPorId(idSocio)) {
            System.out.println("No existe un socio con el ID: " + idSocio);
            puedeRegistrar = false;
        } else if (!Libro.existeIsbn(isbn)) {
            System.out.println("No se encontro un libro con ese ISBN.");
            puedeRegistrar = false;
        } else {
            String estadoActual = Ejemplar.obtenerEstado(isbn, nroEjemplar);
            if (estadoActual == null) {
                System.out.println("No existe el ejemplar #" + nroEjemplar + " del ISBN " + isbn + ".");
                puedeRegistrar = false;
            } else if (!"Disponible".equalsIgnoreCase(estadoActual)) {
                System.out.println("El ejemplar #" + nroEjemplar + " no esta disponible (estado actual: " + estadoActual + ").");
                puedeRegistrar = false;
            }
        }

        if (puedeRegistrar) {
            try {
                DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                ldPrestamo = LocalDate.parse(fechaPrestamo, formato);
                ldPrevista = LocalDate.parse(fechaPrevista, formato);

                if (ldPrevista.isBefore(ldPrestamo)) {
                    System.out.println("La fecha prevista de devolucion no puede ser anterior a la fecha del prestamo.");
                    puedeRegistrar = false;
                }
            } catch (DateTimeParseException e) {
                System.out.println("Formato de fecha invalido. Debe usar DD/MM/AAAA (ejemplo: 17/12/2026).");
                puedeRegistrar = false;
            }
        }

        if (puedeRegistrar) {
            try (Session session = HibernateUtil.getCurrentSession()) {
                Transaction tx = session.beginTransaction();
                try {
                    Ejemplar ejemplar = session.get(Ejemplar.class, new Ejemplar.EjemplarId(isbn, nroEjemplar));
                    if (ejemplar == null) {
                        tx.rollback();
                        System.out.println("No existe el ejemplar #" + nroEjemplar + " del ISBN " + isbn + ".");
                    } else if (!"Disponible".equalsIgnoreCase(ejemplar.getEstado())) {
                        tx.rollback();
                        System.out.println("El ejemplar #" + nroEjemplar + " no esta disponible (estado actual: " + ejemplar.getEstado() + ").");
                    } else {
                        Prestamo nuevo = new Prestamo(
                                0,
                                idSocio,
                                isbn,
                                nroEjemplar,
                                ldPrestamo.toString(),
                                ldPrevista.toString(),
                                null
                        );
                        session.persist(nuevo);

                        ejemplar.setEstado("Prestado");
                        tx.commit();
                        System.out.println("Préstamo registrado correctamente con ID: " + nuevo.getIdPrestamo());
                    }
                } catch (ConstraintViolationException e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    System.out.println("No se pudo registrar el prestamo por una restriccion de integridad en la base.");
                } catch (Exception e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    System.out.println("Error al registrar prestamo: " + e.getMessage());
                }
            } catch (HibernateException he) {
                System.out.println("Error de sesion al registrar préstamo: " + he.getMessage());
            }
        }
    }

    public static void registrarDevolucion(int idPrestamo) {
        try (Session session = HibernateUtil.getCurrentSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Prestamo prestamo = session.get(Prestamo.class, idPrestamo);
                if (prestamo == null) {
                    tx.rollback();
                    System.out.println("No existe un prestamo con el ID: " + idPrestamo);
                } else if (prestamo.getFechaDevolucionReal() != null && !prestamo.getFechaDevolucionReal().isBlank()) {
                    tx.rollback();
                    System.out.println("El prestamo #" + idPrestamo + " ya fue devuelto el " + prestamo.getFechaDevolucionReal() + ".");
                } else {
                    String fechaActual = LocalDate.now().toString();
                    prestamo.setFechaDevolucionReal(fechaActual);

                    Ejemplar ejemplar = session.get(Ejemplar.class,
                            new Ejemplar.EjemplarId(prestamo.getIsbn(), prestamo.getNroEjemplar()));
                    if (ejemplar != null) {
                        ejemplar.setEstado("Disponible");
                    }

                    tx.commit();
                    System.out.println("Devolucion registrada correctamente (fecha: " + fechaActual + ").");
                }
            } catch (ConstraintViolationException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                System.out.println("No se pudo registrar la devolucion por una restriccion de integridad en la base.");
            } catch (Exception e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                System.out.println("Error al registrar devolucion: " + e.getMessage());
            }
        } catch (HibernateException he) {
            System.out.println("Error de sesión al registrar devolucion: " + he.getMessage());
        }
    }
}