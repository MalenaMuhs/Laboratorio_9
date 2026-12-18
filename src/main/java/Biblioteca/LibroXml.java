
package Biblioteca;

import java.util.ArrayList;
import java.util.List;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.query.Query;

public class LibroXml {

    private String isbn;
    private String titulo;
    private String autor;
    private String editorial;
    private int anioPublicacion;

    public LibroXml() {
    }

    public LibroXml(String isbn, String titulo, String autor, String editorial, int anioPublicacion) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.anioPublicacion = anioPublicacion;
    }

    public static void listarLibros() {
        List<LibroXml> libros = new ArrayList<>();
        try (Session session = Biblioteca.HibernateUtil.getCurrentSession()) {
            session.beginTransaction();
            Query<LibroXml> query = session.createQuery("FROM LibroXml l ORDER BY l.titulo ASC", LibroXml.class);
            libros = query.getResultList();
            session.getTransaction().commit();
        } catch (HibernateException he) {
            System.out.println("Error al listar libros: " + he.getMessage());
        }

        System.out.println("\n--- CATÁLOGO DE LIBROS (XML) ---");
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados en la biblioteca.");
        } else {
            for (LibroXml l : libros) {
                System.out.println(l.getIsbn() + " | "
                        + l.getTitulo() + " | "
                        + l.getAutor() + " | "
                        + l.getEditorial() + " | "
                        + l.getAnioPublicacion());
            }
        }
    }

    public static LibroXml obtenerPorIsbn(String isbnBuscado) {
        LibroXml libro = null;
        if (isbnBuscado == null || isbnBuscado.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
        } else {
            try (Session session = Biblioteca.HibernateUtil.getCurrentSession()) {
                session.beginTransaction();
                libro = session.get(LibroXml.class, isbnBuscado);
                session.getTransaction().commit();
            } catch (HibernateException he) {
                System.out.println("Error al consultar libro: " + he.getMessage());
            }
        }
        return libro;
    }

    public static void agregarLibro(LibroXml nuevoLibro) {
        if (nuevoLibro == null) {
            System.out.println("El libro no puede ser nulo.");
            return;
        }
        try (Session session = Biblioteca.HibernateUtil.getCurrentSession()) {
            Transaction tx = session.beginTransaction();
            try {
                session.persist(nuevoLibro);
                tx.commit();
                System.out.println("Libro agregado correctamente (XML).");
            } catch (ConstraintViolationException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                System.out.println("Ya existe un libro registrado con ese ISBN.");
            } catch (Exception e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                System.out.println("Error al agregar libro: " + e.getMessage());
            }
        } catch (HibernateException he) {
            System.out.println("Error de sesión al agregar libro: " + he.getMessage());
        }
    }

    public static void actualizarLibro(LibroXml libroActualizado) {
        if (libroActualizado == null || libroActualizado.getIsbn() == null || libroActualizado.getIsbn().isBlank()) {
            System.out.println("El ISBN es obligatorio para actualizar el libro.");
            return;
        }
        try (Session session = Biblioteca.HibernateUtil.getCurrentSession()) {
            Transaction tx = session.beginTransaction();
            try {
                LibroXml existente = session.get(LibroXml.class, libroActualizado.getIsbn());
                if (existente != null) {
                    existente.setTitulo(libroActualizado.getTitulo());
                    existente.setAutor(libroActualizado.getAutor());
                    existente.setEditorial(libroActualizado.getEditorial());
                    existente.setAnioPublicacion(libroActualizado.getAnioPublicacion());
                    session.merge(existente);
                    tx.commit();
                    System.out.println("Libro actualizado correctamente (XML).");
                } else {
                    tx.rollback();
                    System.out.println("No se encontró un libro con ese ISBN.");
                }
            } catch (Exception e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                System.out.println("Error al actualizar libro: " + e.getMessage());
            }
        } catch (HibernateException he) {
            System.out.println("Error de sesión al actualizar libro: " + he.getMessage());
        }
    }

    public static void eliminarLibro(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            System.out.println("El ISBN no puede estar vacío.");
            return;
        }
        try (Session session = Biblioteca.HibernateUtil.getCurrentSession()) {
            Transaction tx = session.beginTransaction();
            try {
                LibroXml libro = session.get(LibroXml.class, isbn);
                if (libro != null) {
                    session.remove(libro);
                    tx.commit();
                    System.out.println("Libro eliminado correctamente (XML).");
                } else {
                    tx.rollback();
                    System.out.println("No se encontró un libro con ese ISBN.");
                }
            } catch (ConstraintViolationException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                System.out.println("No se puede eliminar el libro porque tiene ejemplares asociados.");
            } catch (Exception e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                System.out.println("Error al eliminar libro: " + e.getMessage());
            }
        } catch (HibernateException he) {
            System.out.println("Error de sesión al eliminar libro: " + he.getMessage());
        }
    }

    public static boolean existeIsbn(String isbn) {
    return obtenerPorIsbn(isbn) != null;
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
}
