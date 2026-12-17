package Biblioteca;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;

@Entity
@Table(name = "LIBRO")
public class Libro {

    @Id
    @Column(name = "ISBN", nullable = false, length = 30)
    private String isbn;

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Column(name = "autor", nullable = false)
    private String autor;

    @Column(name = "editorial", nullable = false)
    private String editorial;

    @Column(name = "anio_publicacion", nullable = false)
    private int anioPublicacion;

    public Libro() {
    }

    public Libro(String isbn, String titulo, String autor, String editorial, int anioPublicacion) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.anioPublicacion = anioPublicacion;
    }

    public void mostrarInfo() {
        System.out.printf("%-8s | %-8s | %-8s | %-8s | %d%n",
                this.isbn,
                this.titulo,
                this.autor,
                this.editorial,
                this.anioPublicacion);
    }

    public static void listarLibros() {
        Session session = null;
        try {
            session = HibernateUtil.getCurrentSession();
            session.beginTransaction();
            List<Libro> libros = session.createQuery("FROM Libro ORDER BY titulo", Libro.class).getResultList();
            session.getTransaction().commit();

            System.out.println("\n--- CATÁLOGO DE LIBROS ---");
            System.out.println("ISBN | titulo | autor | editorial | anio_publicacion");
            System.out.println("--------------------------------------------------------------------------------------------------------");

            if (libros.isEmpty()) {
                System.out.println("No hay libros registrados en la biblioteca.");
            } else {
                for (Libro l : libros) {
                    System.out.println(l.getIsbn() + " | "
                            + l.getTitulo() + " | "
                            + l.getAutor() + " | "
                            + l.getEditorial() + " | "
                            + l.getAnioPublicacion());
                }
            }
        } catch (Exception e) {
            System.out.println("Error al listar libros: " + e.getMessage());
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    public static void buscarPorIsbn(String isbnBuscado) {
        Libro libro = obtenerPorIsbn(isbnBuscado);
        if (libro != null) {
            System.out.println("\nLibro encontrado:");
            System.out.println("ISBN:      " + libro.getIsbn());
            System.out.println("Título:    " + libro.getTitulo());
            System.out.println("Autor:     " + libro.getAutor());
            System.out.println("Editorial: " + libro.getEditorial());
            System.out.println("Año:       " + libro.getAnioPublicacion());
        } else {
            System.out.println("No se encontró un libro con ese ISBN.");
        }
    }

    public static Libro obtenerPorIsbn(String isbnBuscado) {
        Libro libro = null;

        if (isbnBuscado == null || isbnBuscado.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
        } else {
            Session session = null;
            try {
                session = HibernateUtil.getCurrentSession();
                session.beginTransaction();
                libro = session.get(Libro.class, isbnBuscado);
                session.getTransaction().commit();
            } catch (Exception e) {
                System.out.println("Error al consultar libro: " + e.getMessage());
            } finally {
                if (session != null && session.isOpen()) {
                    session.close();
                }
            }
        }

        return libro;
    }

    public static boolean existeIsbn(String isbn) {
        boolean existe = false;

        if (isbn != null && !isbn.isBlank()) {
            Session session = null;
            try {
                session = HibernateUtil.getCurrentSession();
                session.beginTransaction();
                Long cantidad = session.createQuery(
                                "SELECT COUNT(l) FROM Libro l WHERE l.isbn = :isbn", Long.class)
                        .setParameter("isbn", isbn)
                        .uniqueResult();
                session.getTransaction().commit();
                existe = cantidad != null && cantidad > 0;
            } catch (Exception e) {
                System.out.println("Error al verificar ISBN: " + e.getMessage());
            } finally {
                if (session != null && session.isOpen()) {
                    session.close();
                }
            }
        }

        return existe;
    }

    public static boolean tieneEjemplares(String isbn) {
        boolean tiene = false;

        if (isbn != null && !isbn.isBlank()) {
            Session session = null;
            try {
                session = HibernateUtil.getCurrentSession();
                session.beginTransaction();
                Long cantidad = session.createQuery(
                                "SELECT COUNT(e) FROM Ejemplar e WHERE e.isbn = :isbn", Long.class)
                        .setParameter("isbn", isbn)
                        .uniqueResult();
                session.getTransaction().commit();
                tiene = cantidad != null && cantidad > 0;
            } catch (Exception e) {
                System.out.println("Error al verificar ejemplares del libro: " + e.getMessage());
            } finally {
                if (session != null && session.isOpen()) {
                    session.close();
                }
            }
        }

        return tiene;
    }

    public static void agregarLibro(Libro nuevoLibro) {
        boolean datosValidos = true;

        if (nuevoLibro == null) {
            System.out.println("El libro no puede ser nulo.");
            datosValidos = false;
        } else if (nuevoLibro.getIsbn() == null || nuevoLibro.getIsbn().isBlank()
                || nuevoLibro.getTitulo() == null || nuevoLibro.getTitulo().isBlank()
                || nuevoLibro.getAutor() == null || nuevoLibro.getAutor().isBlank()
                || nuevoLibro.getEditorial() == null || nuevoLibro.getEditorial().isBlank()) {
            System.out.println("Todos los campos del libro son obligatorios.");
            datosValidos = false;
        } else if (existeIsbn(nuevoLibro.getIsbn())) {
            System.out.println("Ya existe un libro registrado con el ISBN: " + nuevoLibro.getIsbn());
            datosValidos = false;
        }

        if (datosValidos) {
            Session session = null;
            Transaction tx = null;
            try {
                session = HibernateUtil.getCurrentSession();
                tx = session.beginTransaction();
                session.persist(nuevoLibro);
                tx.commit();
                System.out.println("Libro agregado correctamente.");
            } catch (ConstraintViolationException e) {
                if (tx != null && tx.isActive()) {
                    tx.rollback();
                }
                System.out.println("Ya existe un libro registrado con ese ISBN.");
            } catch (Exception e) {
                if (tx != null && tx.isActive()) {
                    tx.rollback();
                }
                System.out.println("Error al agregar libro: " + e.getMessage());
            } finally {
                if (session != null && session.isOpen()) {
                    session.close();
                }
            }
        }
    }

    public static void actualizarLibro(Libro libroActualizado) {
        boolean datosValidos = true;

        if (libroActualizado == null) {
            System.out.println("El libro no puede ser nulo.");
            datosValidos = false;
        } else if (libroActualizado.getIsbn() == null || libroActualizado.getIsbn().isBlank()) {
            System.out.println("El ISBN es obligatorio para actualizar el libro.");
            datosValidos = false;
        } else if (libroActualizado.getTitulo() == null || libroActualizado.getTitulo().isBlank()
                || libroActualizado.getAutor() == null || libroActualizado.getAutor().isBlank()
                || libroActualizado.getEditorial() == null || libroActualizado.getEditorial().isBlank()) {
            System.out.println("Título, autor y editorial son obligatorios.");
            datosValidos = false;
        }

        if (datosValidos) {
            Session session = null;
            Transaction tx = null;
            try {
                session = HibernateUtil.getCurrentSession();
                tx = session.beginTransaction();
                Libro existente = session.get(Libro.class, libroActualizado.getIsbn());
                if (existente != null) {
                    existente.setTitulo(libroActualizado.getTitulo());
                    existente.setAutor(libroActualizado.getAutor());
                    existente.setEditorial(libroActualizado.getEditorial());
                    existente.setAnioPublicacion(libroActualizado.getAnioPublicacion());
                    session.merge(existente);
                    tx.commit();
                    System.out.println("Libro actualizado correctamente.");
                } else {
                    tx.rollback();
                    System.out.println("No se encontró un libro con ese ISBN.");
                }
            } catch (Exception e) {
                if (tx != null && tx.isActive()) {
                    tx.rollback();
                }
                System.out.println("Error al actualizar libro: " + e.getMessage());
            } finally {
                if (session != null && session.isOpen()) {
                    session.close();
                }
            }
        }
    }

    public static void eliminarLibro(String isbn) {
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getCurrentSession();
            tx = session.beginTransaction();
            Libro libro = session.get(Libro.class, isbn);
            if (libro != null) {
                session.createQuery("DELETE FROM Ejemplar e WHERE e.isbn = :isbn")
                        .setParameter("isbn", isbn)
                        .executeUpdate();
                session.remove(libro);
                tx.commit();
                System.out.println("Libro eliminado correctamente.");
            } else {
                tx.rollback();
                System.out.println("No se encontró un libro con ese ISBN.");
            }
        } catch (ConstraintViolationException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.out.println("No se puede eliminar el libro porque tiene ejemplares con préstamos asociados.");
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.out.println("Error al eliminar libro: " + e.getMessage());
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    public int getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(int anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    @Override
    public String toString() {
        return "Libro{" + "isbn=" + isbn + ", titulo=" + titulo + ", autor=" + autor
                + ", editorial=" + editorial + ", anioPublicacion=" + anioPublicacion + '}';
    }
}