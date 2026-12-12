package service;

import data.ContactoRepository;
import models.Contacto;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ContactoService {

    private static final int LONGITUD_MAXIMA_TEXTO = 100;
    private static final int LONGITUD_MAXIMA_EMAIL = 150;
    private static final int LONGITUD_MAXIMA_TELEFONO = 20;
    private static final int LONGITUD_MAXIMA_NOTAS = 1000;

    private final SessionFactory sf;
    private final ContactoRepository repo;


    public ContactoService(SessionFactory sf, ContactoRepository repo) {
        this.sf = sf;
        this.repo = repo;
    }

    /**
     * Devuelve todos los contactos.
     *
     * @return lista con todos los contactos
     */
    public List<Contacto> findAll() {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Contacto> contactos = repo.findAll();
            tx.commit();
            return contactos;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Devuelve los contactos de una empresa.
     *
     * @param idEmpresa identificador de la empresa
     * @return contactos de esa empresa
     */
    public List<Contacto> findByEmpresa(Long idEmpresa) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Contacto> contactos = repo.findByEmpresa(idEmpresa);
            tx.commit();
            return contactos;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Busca un contacto por su id.
     *
     * @param id identificador del contacto
     * @return el contacto, si existe
     */
    public Optional<Contacto> findById(Long id) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Optional<Contacto> contacto = repo.findById(id);
            tx.commit();
            return contacto;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Guarda un contacto nuevo. Si no trae fecha de contacto, se le pone la de hoy.
     *
     * @param contacto contacto a guardar
     * @return el contacto guardado, con su id
     * @throws IllegalArgumentException si algún dato no es válido
     */
    public Contacto save(Contacto contacto) {
        validar(contacto);
        if (contacto.getFechaContacto() == null) {
            contacto.setFechaContacto(LocalDate.now());
        }

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Contacto guardado = repo.save(contacto);
            tx.commit();
            return guardado;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Actualiza un contacto existente. El id no se modifica.
     *
     * @param contacto contacto con los datos nuevos
     * @throws IllegalArgumentException si algún dato no es válido o el contacto no existe
     */
    public void update(Contacto contacto) {
        validar(contacto);

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Contacto existente = repo.findById(contacto.getId())
                    .orElseThrow(() -> new IllegalArgumentException("El contacto no existe."));

            existente.setEmpresa(contacto.getEmpresa());
            existente.setNombre(contacto.getNombre());
            existente.setEmail(contacto.getEmail());
            existente.setTelefono(contacto.getTelefono());
            existente.setPuesto(contacto.getPuesto());
            if (contacto.getFechaContacto() != null) {
                existente.setFechaContacto(contacto.getFechaContacto());
            }
            existente.setNotas(contacto.getNotas());

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Borra un contacto.
     *
     * @param id identificador del contacto
     * @throws IllegalArgumentException si el contacto no existe
     */
    public void deleteById(Long id) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Contacto contacto = repo.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("El contacto no existe."));

            contacto.getEmpresa().removeContacto(contacto);
            repo.delete(contacto);

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Comprueba que el contacto tiene empresa, nombre, correo y puesto válidos.
     *
     * @param contacto contacto a validar
     * @throws IllegalArgumentException si algún dato falta o no es válido
     */
    private void validar(Contacto contacto) {
        if (contacto.getEmpresa() == null) {
            throw new IllegalArgumentException("Debes elegir una empresa.");
        }
        if (contacto.getNombre() == null || contacto.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del contacto es obligatorio.");
        }
        if (contacto.getNombre().length() > LONGITUD_MAXIMA_TEXTO) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los " + LONGITUD_MAXIMA_TEXTO + " caracteres.");
        }
        if (contacto.getEmail() == null || contacto.getEmail().isBlank()) {
            throw new IllegalArgumentException("El correo electrónico es obligatorio.");
        }
        if (!contacto.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("El correo electrónico no es válido.");
        }
        if (contacto.getEmail().length() > LONGITUD_MAXIMA_EMAIL) {
            throw new IllegalArgumentException(
                    "El correo no puede superar los " + LONGITUD_MAXIMA_EMAIL + " caracteres.");
        }
        if (contacto.getTelefono() != null && contacto.getTelefono().length() > LONGITUD_MAXIMA_TELEFONO) {
            throw new IllegalArgumentException(
                    "El teléfono no puede superar los " + LONGITUD_MAXIMA_TELEFONO + " caracteres.");
        }
        if (contacto.getPuesto() == null || contacto.getPuesto().isBlank()) {
            throw new IllegalArgumentException("El puesto es obligatorio.");
        }
        if (contacto.getPuesto().length() > LONGITUD_MAXIMA_TEXTO) {
            throw new IllegalArgumentException(
                    "El puesto no puede superar los " + LONGITUD_MAXIMA_TEXTO + " caracteres.");
        }
        if (contacto.getNotas() != null && contacto.getNotas().length() > LONGITUD_MAXIMA_NOTAS) {
            throw new IllegalArgumentException(
                    "Las notas no pueden superar los " + LONGITUD_MAXIMA_NOTAS + " caracteres.");
        }
    }
}