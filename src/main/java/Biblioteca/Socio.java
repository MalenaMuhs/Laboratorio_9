package Biblioteca;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.query.Query;

@Entity
@Table(name = "SOCIO")
public class Socio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_socio")
    private int idSocio;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "DNI", nullable = false, unique = true)
    private String dni;

    @Column(name = "telefono", nullable = false)
    private String telefono;

    @Column(name = "fecha_alta", nullable = false)
    private String fechaAlta;

    public Socio() {
    }

    public Socio(int idSocio, String nombre, String dni, String telefono, String fechaAlta) {
        this.idSocio = idSocio;
        this.nombre = nombre;
        this.dni = dni;
        this.telefono = telefono;
        this.fechaAlta = fechaAlta;
    }

    public Socio(String nombre, String dni, String telefono, String fechaAlta) {
        this.nombre = nombre;
        this.dni = dni;
        this.telefono = telefono;
        this.fechaAlta = fechaAlta;
    }

    public int getIdSocio() {
        return idSocio;
    }

    public void setIdSocio(int idSocio) {
        this.idSocio = idSocio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(String fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public void mostrarInfo() {
        System.out.printf("%-5d | %-22s | %-10s | %-15s | %s%n",
                this.idSocio,
                this.nombre,
                this.dni,
                this.telefono,
                this.fechaAlta);
    }

    public static void listarSocios() {
        List<Socio> socios = new ArrayList<>();
        try (Session session = HibernateUtil.getCurrentSession()) {
            session.beginTransaction();
            Query<Socio> query = session.createQuery("FROM Socio s ORDER BY s.idSocio ASC", Socio.class);
            socios = query.getResultList();
            session.getTransaction().commit();
        } catch (HibernateException he) {
            System.out.println("Error al listar socios: " + he.getMessage());
        }

        System.out.println("\n--- LISTADO DE SOCIOS ---");
        System.out.println("id_socio | nombre | DNI | telefono | fecha_alta");
        System.out.println("--------------------------------------------------------------------------");

        if (socios.isEmpty()) {
            System.out.println("No hay socios registrados.");
        } else {
            for (Socio s : socios) {
                System.out.println(s.getIdSocio() + " | "
                        + s.getNombre() + " | "
                        + s.getDni() + " | "
                        + s.getTelefono() + " | "
                        + s.getFechaAlta());
            }
        }
    }

    public static void buscarPorDni(String dniBuscado) {
        Socio socioEncontrado = null;

        if (dniBuscado == null || dniBuscado.isBlank()) {
            System.out.println("El DNI no puede estar vacío.");
        } else {
            try (Session session = HibernateUtil.getCurrentSession()) {
                session.beginTransaction();
                socioEncontrado = session.createQuery("FROM Socio s WHERE s.dni = :dni", Socio.class)
                        .setParameter("dni", dniBuscado)
                        .uniqueResultOptional()
                        .orElse(null);
                session.getTransaction().commit();
            } catch (HibernateException he) {
                System.out.println("Error al buscar socio: " + he.getMessage());
            }

            if (socioEncontrado != null) {
                System.out.println("\nSocio encontrado:");
                System.out.println("ID:         " + socioEncontrado.getIdSocio());
                System.out.println("Nombre:     " + socioEncontrado.getNombre());
                System.out.println("DNI:        " + socioEncontrado.getDni());
                System.out.println("Teléfono:   " + socioEncontrado.getTelefono());
                System.out.println("Fecha alta: " + socioEncontrado.getFechaAlta());
            } else {
                System.out.println("No se encontró un socio con ese DNI.");
            }
        }
    }

    public static Socio obtenerPorId(int idSocio) {
        Socio socio = null;

        try (Session session = HibernateUtil.getCurrentSession()) {
            session.beginTransaction();
            socio = session.get(Socio.class, idSocio);
            session.getTransaction().commit();
        } catch (HibernateException he) {
            System.out.println("Error al consultar socio: " + he.getMessage());
        }

        return socio;
    }

    public static boolean existeSocioPorId(int idSocio) {
        return obtenerPorId(idSocio) != null;
    }

    public static boolean existeDni(String dni) {
        boolean existe = false;

        if (dni != null && !dni.isBlank()) {
            try (Session session = HibernateUtil.getCurrentSession()) {
                session.beginTransaction();
                Long cantidad = session.createQuery(
                                "SELECT COUNT(s) FROM Socio s WHERE s.dni = :dni", Long.class)
                        .setParameter("dni", dni)
                        .uniqueResult();
                session.getTransaction().commit();
                existe = cantidad != null && cantidad > 0;
            } catch (HibernateException he) {
                System.out.println("Error al verificar DNI: " + he.getMessage());
            }
        }

        return existe;
    }

    public static boolean tienePrestamos(int idSocio) {
        boolean tiene = true;

        try (Session session = HibernateUtil.getCurrentSession()) {
            session.beginTransaction();
            Long cantidad = session.createQuery(
                            "SELECT COUNT(p) FROM Prestamo p WHERE p.idSocio = :idSocio", Long.class)
                    .setParameter("idSocio", idSocio)
                    .uniqueResult();
            session.getTransaction().commit();
            tiene = cantidad != null && cantidad > 0;
        } catch (HibernateException he) {
            System.out.println("Error al verificar préstamos del socio: " + he.getMessage());
            tiene = true;
        }

        return tiene;
    }

    public static void agregarSocio(Socio nuevo) {
        boolean datosValidos = true;

        if (nuevo == null) {
            System.out.println("El socio no puede ser nulo.");
            datosValidos = false;
        } else if (nuevo.getNombre() == null || nuevo.getNombre().isBlank()
                || nuevo.getDni() == null || nuevo.getDni().isBlank()
                || nuevo.getTelefono() == null || nuevo.getTelefono().isBlank()
                || nuevo.getFechaAlta() == null || nuevo.getFechaAlta().isBlank()) {
            System.out.println("Todos los campos del socio son obligatorios.");
            datosValidos = false;
        } else if (existeDni(nuevo.getDni())) {
            System.out.println("Ya existe un socio registrado con el DNI: " + nuevo.getDni());
            datosValidos = false;
        } else {
            try {
                Date.valueOf(nuevo.getFechaAlta());
            } catch (IllegalArgumentException e) {
                System.out.println("Formato de fecha inválido. Debe usar AAAA-MM-DD.");
                datosValidos = false;
            }
        }

        if (datosValidos) {
            try (Session session = HibernateUtil.getCurrentSession()) {
                Transaction tx = session.beginTransaction();
                try {
                    nuevo.setIdSocio(0);
                    session.persist(nuevo);
                    tx.commit();
                    System.out.println("Socio agregado correctamente con ID: " + nuevo.getIdSocio());
                } catch (ConstraintViolationException e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    System.out.println("Ya existe un socio registrado con ese DNI.");
                } catch (Exception e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    System.out.println("Error al agregar socio: " + e.getMessage());
                }
            } catch (HibernateException he) {
                System.out.println("Error de sesión al agregar socio: " + he.getMessage());
            }
        }
    }

    public static void actualizarSocio(int idSocio, String nuevoNombre, String nuevoTelefono) {
        boolean datosValidos = true;

        if (nuevoNombre == null || nuevoNombre.isBlank()
                || nuevoTelefono == null || nuevoTelefono.isBlank()) {
            System.out.println("Nombre y teléfono son obligatorios.");
            datosValidos = false;
        }

        if (datosValidos) {
            try (Session session = HibernateUtil.getCurrentSession()) {
                Transaction tx = session.beginTransaction();
                try {
                    Socio socio = session.get(Socio.class, idSocio);
                    if (socio != null) {
                        socio.setNombre(nuevoNombre);
                        socio.setTelefono(nuevoTelefono);
                        tx.commit();
                        System.out.println("Socio actualizado correctamente.");
                    } else {
                        tx.rollback();
                        System.out.println("No se encontró un socio con ese ID.");
                    }
                } catch (Exception e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    System.out.println("Error al actualizar socio: " + e.getMessage());
                }
            } catch (HibernateException he) {
                System.out.println("Error de sesión al actualizar socio: " + he.getMessage());
            }
        }
    }

    public static void eliminarSocio(int idSocio) {
        boolean puedeEliminar = true;

        if (!existeSocioPorId(idSocio)) {
            System.out.println("No se encontró un socio con el ID: " + idSocio);
            puedeEliminar = false;
        } else if (tienePrestamos(idSocio)) {
            System.out.println("No se puede eliminar el socio porque posee préstamos asociados.");
            puedeEliminar = false;
        }

        if (puedeEliminar) {
            try (Session session = HibernateUtil.getCurrentSession()) {
                Transaction tx = session.beginTransaction();
                try {
                    Socio socio = session.get(Socio.class, idSocio);
                    if (socio != null) {
                        session.remove(socio);
                        tx.commit();
                        System.out.println("Socio eliminado correctamente.");
                    } else {
                        tx.rollback();
                        System.out.println("No se encontró un socio con ese ID.");
                    }
                } catch (ConstraintViolationException e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    System.out.println("No se puede eliminar el socio porque posee préstamos asociados.");
                } catch (Exception e) {
                    if (tx.isActive()) {
                        tx.rollback();
                    }
                    System.out.println("Error al eliminar socio: " + e.getMessage());
                }
            } catch (HibernateException he) {
                System.out.println("Error de sesión al eliminar socio: " + he.getMessage());
            }
        }
    }
}