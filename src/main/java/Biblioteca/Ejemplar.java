package Biblioteca;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.query.Query;

@Entity
@Table(name = "EJEMPLAR")
@IdClass(Ejemplar.EjemplarId.class)
public class Ejemplar {

    public static class EjemplarId implements Serializable {

        private String isbn;
        private int nroEjemplar;

        public EjemplarId() {
        }

        public EjemplarId(String isbn, int nroEjemplar) {
            this.isbn = isbn;
            this.nroEjemplar = nroEjemplar;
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

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof EjemplarId)) {
                return false;
            }
            EjemplarId that = (EjemplarId) o;
            return nroEjemplar == that.nroEjemplar && Objects.equals(isbn, that.isbn);
        }

        @Override
        public int hashCode() {
            return Objects.hash(isbn, nroEjemplar);
        }
    }

    @Id
    @Column(name = "ISBN", nullable = false, length = 30)
    private String isbn;

    @Id
    @Column(name = "nro_ejemplar", nullable = false)
    private int nroEjemplar;

    @Column(name = "estado", nullable = false)
    private String estado;

    public Ejemplar() {
    }

    public Ejemplar(String isbn, int nroEjemplar, String estado) {
        this.isbn = isbn;
        this.nroEjemplar = nroEjemplar;
        this.estado = estado;
    }

    public void mostrarInfo() {
        System.out.printf("%-12d %s%n", this.nroEjemplar, this.estado);
    }

    public static boolean existeEjemplar(String isbn, int nroEjemplar) {
        boolean existe = false;

        if (isbn != null && !isbn.isBlank()) {
            try (Session session = HibernateUtil.getCurrentSession()) {
                session.beginTransaction();
                Ejemplar ej = session.get(Ejemplar.class, new EjemplarId(isbn, nroEjemplar));
                session.getTransaction().commit();
                existe = (ej != null);
            } catch (HibernateException he) {
                System.out.println("Error al verificar ejemplar: " + he.getMessage());
            }
        }

        return existe;
    }

    public static String obtenerEstado(String isbn, int nroEjemplar) {
        String estado = null;

        if (isbn != null && !isbn.isBlank()) {
            try (Session session = HibernateUtil.getCurrentSession()) {
                session.beginTransaction();
                Ejemplar ej = session.get(Ejemplar.class, new EjemplarId(isbn, nroEjemplar));
                session.getTransaction().commit();
                if (ej != null) {
                    estado = ej.getEstado();
                }
            } catch (HibernateException he) {
                System.out.println("Error al consultar estado del ejemplar: " + he.getMessage());
            }
        }

        return estado;
    }

    public static void listarPorLibro(String isbn) {
        boolean puedeListar = true;
        Libro libro = null;

        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
            puedeListar = false;
        } else {
            libro = Libro.obtenerPorIsbn(isbn);
            if (libro == null) {
                System.out.println("No se encontró un libro con ese ISBN.");
                puedeListar = false;
            }
        }

        if (puedeListar) {
            List<Ejemplar> ejemplares = new ArrayList<>();
            try (Session session = HibernateUtil.getCurrentSession()) {
                session.beginTransaction();
                Query<Ejemplar> query = session.createQuery(
                                "FROM Ejemplar e WHERE e.isbn = :isbn ORDER BY e.nroEjemplar ASC", Ejemplar.class)
                        .setParameter("isbn", isbn);
                ejemplares = query.getResultList();
                session.getTransaction().commit();
            } catch (HibernateException he) {
                System.out.println("Error al listar ejemplares: " + he.getMessage());
            }

            System.out.println("\nLibro: " + libro.getTitulo() + "\n");
            System.out.printf("%-12s %s%n", "Ejemplar", "Estado");
            System.out.println("-------------------------");

            if (ejemplares.isEmpty()) {
                System.out.println("No hay ejemplares registrados para ese libro.");
            } else {
                for (Ejemplar ej : ejemplares) {
                    ej.mostrarInfo();
                }
            }
        }
    }

    public static void agregarEjemplar(String isbn, int nroEjemplar) {
        boolean puedeAgregar = true;

        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
            puedeAgregar = false;
        } else if (!Libro.existeIsbn(isbn)) {
            System.out.println("No se encontró un libro con ese ISBN.");
            puedeAgregar = false;
        } else if (existeEjemplar(isbn, nroEjemplar)) {
            System.out.println("Ya existe el ejemplar #" + nroEjemplar + " para el ISBN " + isbn + ".");
            puedeAgregar = false;
        }

        if (puedeAgregar) {
            try (Session session = HibernateUtil.getCurrentSession()) {
                Transaction tx = session.beginTransaction();
                try {
                    Ejemplar nuevo = new Ejemplar(isbn, nroEjemplar, "Disponible");
                    session.persist(nuevo);
                    tx.commit();
                    System.out.println("Ejemplar agregado correctamente con estado Disponible.");
                } catch (ConstraintViolationException e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    System.out.println("Ya existe ese número de ejemplar para el libro indicado.");
                } catch (Exception e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    System.out.println("Error al agregar ejemplar: " + e.getMessage());
                }
            } catch (HibernateException he) {
                System.out.println("Error de sesión al agregar ejemplar: " + he.getMessage());
            }
        }
    }

    public static void actualizarEstado(String isbn, int nroEjemplar, String nuevoEstado) {
        String estadoNormalizado = null;
        boolean puedeActualizar = true;

        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
            puedeActualizar = false;
        } else if ("Disponible".equalsIgnoreCase(nuevoEstado)) {
            estadoNormalizado = "Disponible";
        } else if ("Prestado".equalsIgnoreCase(nuevoEstado)) {
            estadoNormalizado = "Prestado";
        } else {
            System.out.println("Estado inválido. Solo se permite 'Disponible' o 'Prestado'.");
            puedeActualizar = false;
        }

        if (puedeActualizar && !Libro.existeIsbn(isbn)) {
            System.out.println("No se encontró un libro con ese ISBN.");
            puedeActualizar = false;
        }

        if (puedeActualizar && !existeEjemplar(isbn, nroEjemplar)) {
            System.out.println("No existe el ejemplar #" + nroEjemplar + " para ese ISBN.");
            puedeActualizar = false;
        }

        if (puedeActualizar) {
            try (Session session = HibernateUtil.getCurrentSession()) {
                Transaction tx = session.beginTransaction();
                try {
                    Ejemplar ej = session.get(Ejemplar.class, new EjemplarId(isbn, nroEjemplar));
                    if (ej != null) {
                        ej.setEstado(estadoNormalizado);
                        tx.commit();
                        System.out.println("Estado del ejemplar actualizado a " + estadoNormalizado + ".");
                    } else {
                        tx.rollback();
                        System.out.println("No se encontró ese ejemplar.");
                    }
                } catch (Exception e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    System.out.println("Error al actualizar estado: " + e.getMessage());
                }
            } catch (HibernateException he) {
                System.out.println("Error de sesión al actualizar estado: " + he.getMessage());
            }
        }
    }

    public static void eliminarEjemplar(String isbn, int nroEjemplar) {
        boolean puedeEliminar = true;

        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
            puedeEliminar = false;
        } else if (!existeEjemplar(isbn, nroEjemplar)) {
            System.out.println("No existe el ejemplar #" + nroEjemplar + " para ese ISBN.");
            puedeEliminar = false;
        }

        if (puedeEliminar) {
            try (Session session = HibernateUtil.getCurrentSession()) {
                Transaction tx = session.beginTransaction();
                try {
                    Ejemplar ej = session.get(Ejemplar.class, new EjemplarId(isbn, nroEjemplar));
                    if (ej != null) {
                        session.remove(ej);
                        tx.commit();
                        System.out.println("Ejemplar eliminado correctamente.");
                    } else {
                        tx.rollback();
                        System.out.println("No se encontró ese ejemplar.");
                    }
                } catch (ConstraintViolationException e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    System.out.println("No se puede eliminar el ejemplar porque tiene préstamos asociados.");
                } catch (Exception e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    System.out.println("Error al eliminar ejemplar: " + e.getMessage());
                }
            } catch (HibernateException he) {
                System.out.println("Error de sesión al eliminar ejemplar: " + he.getMessage());
            }
        }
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

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Ejemplar{" + "isbn=" + isbn + ", nroEjemplar=" + nroEjemplar + ", estado=" + estado + '}';
    }
}