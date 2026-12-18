
package Biblioteca;

import Biblioteca.HibernateUtil;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.query.Query;

public class EjemplarXml implements Serializable {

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

    private EjemplarId id;
    private String estado;

    public EjemplarXml() {
    }

    public EjemplarXml(EjemplarId id, String estado) {
        this.id = id;
        this.estado = estado;
    }

    public EjemplarXml(String isbn, int nroEjemplar, String estado) {
        this.id = new EjemplarId(isbn, nroEjemplar);
        this.estado = estado;
    }

    public EjemplarId getId() {
        return id;
    }

    public void setId(EjemplarId id) {
        this.id = id;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void mostrarInfo() {
        int nro = (id != null) ? id.getNroEjemplar() : 0;
        System.out.printf("%-12d %s%n", nro, this.estado);
    }

    public static boolean existeEjemplar(String isbn, int nroEjemplar) {
        boolean existe = false;
        if (isbn != null && !isbn.isBlank()) {
            try (Session session = HibernateUtil.getCurrentSession()) {
                session.beginTransaction();
                EjemplarXml ej = session.get(EjemplarXml.class, new EjemplarId(isbn, nroEjemplar));
                session.getTransaction().commit();
                existe = (ej != null);
            } catch (HibernateException he) {
                System.out.println("Error al verificar ejemplar: " + he.getMessage());
            }
        }
        return existe;
    }

    public static String obtenerEstado(String isbn, int nroEjemplar) {
        String estadoActual = null;
        if (isbn != null && !isbn.isBlank()) {
            try (Session session = HibernateUtil.getCurrentSession()) {
                session.beginTransaction();
                EjemplarXml ej = session.get(EjemplarXml.class, new EjemplarId(isbn, nroEjemplar));
                session.getTransaction().commit();
                if (ej != null) {
                    estadoActual = ej.getEstado();
                }
            } catch (HibernateException he) {
                System.out.println("Error al consultar estado del ejemplar: " + he.getMessage());
            }
        }
        return estadoActual;
    }

    public static void listarPorLibro(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
            return;
        }

        List<EjemplarXml> ejemplares = new ArrayList<>();
        try (Session session = HibernateUtil.getCurrentSession()) {
            session.beginTransaction();
            Query<EjemplarXml> query = session.createQuery(
                            "FROM EjemplarXml e WHERE e.id.isbn = :isbn ORDER BY e.id.nroEjemplar ASC",
                            EjemplarXml.class)
                    .setParameter("isbn", isbn);
            ejemplares = query.getResultList();
            session.getTransaction().commit();
        } catch (HibernateException he) {
            System.out.println("Error al listar ejemplares: " + he.getMessage());
        }

        System.out.printf("%-12s %s%n", "Ejemplar", "Estado");
        System.out.println("-------------------------");
        if (ejemplares.isEmpty()) {
            System.out.println("No hay ejemplares registrados para ese libro.");
        } else {
            for (EjemplarXml ej : ejemplares) {
                ej.mostrarInfo();
            }
        }
    }

    public static void agregarEjemplar(String isbn, int nroEjemplar) {
        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
            return;
        }
        if (existeEjemplar(isbn, nroEjemplar)) {
            System.out.println("Ya existe el ejemplar #" + nroEjemplar + " para el ISBN " + isbn + ".");
            return;
        }

        try (Session session = HibernateUtil.getCurrentSession()) {
            Transaction tx = session.beginTransaction();
            try {
                EjemplarXml nuevo = new EjemplarXml(isbn, nroEjemplar, "Disponible");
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

    public static void actualizarEstado(String isbn, int nroEjemplar, String nuevoEstado) {
        String estadoNormalizado;
        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
            return;
        }
        if ("Disponible".equalsIgnoreCase(nuevoEstado)) {
            estadoNormalizado = "Disponible";
        } else if ("Prestado".equalsIgnoreCase(nuevoEstado)) {
            estadoNormalizado = "Prestado";
        } else {
            System.out.println("Estado inválido. Solo se permite 'Disponible' o 'Prestado'.");
            return;
        }

        try (Session session = HibernateUtil.getCurrentSession()) {
            Transaction tx = session.beginTransaction();
            try {
                EjemplarXml ej = session.get(EjemplarXml.class, new EjemplarId(isbn, nroEjemplar));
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

    public static void eliminarEjemplar(String isbn, int nroEjemplar) {
        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
            return;
        }

        try (Session session = HibernateUtil.getCurrentSession()) {
            Transaction tx = session.beginTransaction();
            try {
                EjemplarXml ej = session.get(EjemplarXml.class, new EjemplarId(isbn, nroEjemplar));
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

    @Override
    public String toString() {
        return "EjemplarXml{" + "id=" + id + ", estado=" + estado + '}';
    }
}