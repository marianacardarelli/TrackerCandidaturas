package service;

import data.EntrevistaRepository;
import models.Entrevista;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class EntrevistaService {

    /** Fábrica de sesiones con la que se abren las transacciones. */
    private final SessionFactory sf;

    /** Repositorio con el que se leen y guardan las entrevistas. */
    private final EntrevistaRepository repo;

    /**
     * Crea el servicio.
     *
     * @param sf   fábrica de sesiones de Hibernate
     * @param repo repositorio de entrevistas
     */
    public EntrevistaService(SessionFactory sf, EntrevistaRepository repo) {
        this.sf = sf;
        this.repo = repo;
    }

    /**
     * Devuelve todas las entrevistas.
     *
     * @return lista con todas las entrevistas
     */
    public List<Entrevista> findAll() {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Entrevista> entrevistas = repo.findAll();
            tx.commit();
            return entrevistas;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Devuelve las entrevistas de una oferta.
     *
     * @param idOferta identificador de la oferta
     * @return entrevistas de esa oferta
     */
    public List<Entrevista> findByOferta(Long idOferta) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Entrevista> entrevistas = repo.findByOferta(idOferta);
            tx.commit();
            return entrevistas;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Busca una entrevista por su id.
     *
     * @param id identificador de la entrevista
     * @return la entrevista, si existe
     */
    public Optional<Entrevista> findById(Long id) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Optional<Entrevista> entrevista = repo.findById(id);
            tx.commit();
            return entrevista;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Guarda una entrevista nueva.
     *
     * @param entrevista entrevista a guardar
     * @return la entrevista guardada, con su id
     * @throws IllegalArgumentException si algún dato no es válido
     */
    public Entrevista save(Entrevista entrevista) {
        validar(entrevista);

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Entrevista guardada = repo.save(entrevista);
            tx.commit();
            return guardada;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Actualiza una entrevista existente. El id no se modifica.
     *
     * @param entrevista entrevista con los datos nuevos
     * @throws IllegalArgumentException si algún dato no es válido o la entrevista no existe
     */
    public void update(Entrevista entrevista) {
        validar(entrevista);

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Entrevista existente = repo.findById(entrevista.getId())
                    .orElseThrow(() -> new IllegalArgumentException("La entrevista no existe."));

            existente.setOferta(entrevista.getOferta());
            existente.setFecha(entrevista.getFecha());
            existente.setTipo(entrevista.getTipo());
            existente.setNotas(entrevista.getNotas());
            existente.setResultado(entrevista.getResultado());

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Borra una entrevista.
     *
     * @param id identificador de la entrevista
     * @throws IllegalArgumentException si la entrevista no existe
     */
    public void deleteById(Long id) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Entrevista entrevista = repo.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("La entrevista no existe."));

            entrevista.getOferta().removeEntrevista(entrevista);
            repo.delete(entrevista);

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Comprueba que la entrevista tiene oferta, fecha, tipo y resultado válidos.
     *
     * @param entrevista entrevista a validar
     * @throws IllegalArgumentException si algún dato falta o no es válido
     */
    private void validar(Entrevista entrevista) {
        if (entrevista.getOferta() == null) {
            throw new IllegalArgumentException("Debes elegir una oferta.");
        }
        if (entrevista.getFecha() == null) {
            throw new IllegalArgumentException("La fecha de la entrevista es obligatoria.");
        }
        if (entrevista.getTipo() == null || !Entrevista.TIPOS.contains(entrevista.getTipo())) {
            throw new IllegalArgumentException("El tipo debe ser uno de: " + Entrevista.TIPOS + ".");
        }
        if (entrevista.getResultado() == null || !Entrevista.RESULTADOS.contains(entrevista.getResultado())) {
            throw new IllegalArgumentException("El resultado debe ser uno de: " + Entrevista.RESULTADOS + ".");
        }
    }
}