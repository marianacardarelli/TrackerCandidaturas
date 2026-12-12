package service;

import data.NotaRepository;
import data.OfertaRepository;
import models.Nota;
import models.Oferta;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Lógica de negocio de las notas de una oferta. Es la capa responsable de las
 * transacciones: abre la transacción, llama a los repositorios y hace commit o rollback.
 */
public class NotaService {

    private final SessionFactory sf;
    private final NotaRepository notaRepo;
    private final OfertaRepository ofertaRepo;

    /**
     * Crea el servicio.
     *
     * @param sf fábrica de sesiones de Hibernate
     * @param notaRepository repositorio de notas
     * @param ofertaRepository repositorio de ofertas
     */
    public NotaService(SessionFactory sf, NotaRepository notaRepository, OfertaRepository ofertaRepository) {
        this.sf = sf;
        this.notaRepo = notaRepository;
        this.ofertaRepo = ofertaRepository;
    }

    /**
     * Devuelve las notas de una oferta, de la más reciente a la más antigua.
     *
     * @param idOferta identificador de la oferta
     * @return lista (posiblemente vacía) con las notas de la oferta
     */
    public List<Nota> findByOferta(long idOferta) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Nota> notas = notaRepo.findByOferta(idOferta);
            tx.commit();
            return notas;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Añade una nota a una oferta con la fecha de hoy.
     *
     * @param idOferta identificador de la oferta
     * @param contenido texto de la nota; obligatorio
     * @return la nota guardada, con su id
     * @throws IllegalArgumentException si el texto está vacío o la oferta no existe
     */
    public Nota anadirNota(long idOferta, String contenido) {
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("La nota no puede estar vacía.");
        }

        contenido = contenido.trim();

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Optional<Oferta> oferta = ofertaRepo.findById(idOferta);
            if (oferta.isEmpty()) {
                throw new IllegalArgumentException("La oferta no existe.");
            }

            Nota nota = new Nota();
            nota.setContenido(contenido);
            nota.setFecha(LocalDate.now());
            oferta.get().addNota(nota);

            Nota guardada = notaRepo.save(nota);

            tx.commit();
            return guardada;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Elimina una nota.
     *
     * @param idNota identificador de la nota
     * @throws IllegalArgumentException si la nota no existe
     */
    public void eliminarNota(long idNota) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Optional<Nota> nota = notaRepo.findById(idNota);
            if (nota.isEmpty()) {
                throw new IllegalArgumentException("La nota no existe.");
            }

            nota.get().getOferta().removeNota(nota.get());
            notaRepo.delete(nota.get());

            tx.commit();
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }
}