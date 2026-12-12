package service;

import data.OfertaRepository;
import models.Oferta;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Lógica de negocio de las ofertas. Es la capa responsable de las transacciones:
 * abre la transacción, llama al repositorio y hace commit o rollback.
 */
public class OfertaService {

    private final SessionFactory sf;
    private final OfertaRepository ofertaRepo;

    /**
     * Crea el servicio.
     *
     * @param sf fábrica de sesiones de Hibernate
     * @param ofertaRepository repositorio de ofertas
     */
    public OfertaService(SessionFactory sf, OfertaRepository ofertaRepository) {
        this.sf = sf;
        this.ofertaRepo = ofertaRepository;
    }

    /**
     * Devuelve todas las ofertas.
     *
     * @return lista de ofertas
     */
    public List<Oferta> findAll() {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Oferta> ofertas = ofertaRepo.findAll();
            tx.commit();
            return ofertas;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Busca una oferta por id.
     *
     * @param id identificador de la oferta
     * @return la oferta, o vacío si no existe
     */
    public Optional<Oferta> findById(long id) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Optional<Oferta> oferta = ofertaRepo.findById(id);
            tx.commit();
            return oferta;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Busca una oferta por id con sus notas ya cargadas, para leerlas fuera de la transacción.
     *
     * @param id identificador de la oferta
     * @return la oferta con sus notas, o vacío si no existe
     */
    public Optional<Oferta> findByIdConNotas(long id) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Optional<Oferta> oferta = ofertaRepo.findByIdConNotas(id);
            tx.commit();
            return oferta;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Valida y guarda una oferta nueva.
     *
     * @param oferta oferta a guardar
     * @return la oferta guardada, con su id
     * @throws IllegalArgumentException si los datos no son válidos
     */
    public Oferta save(Oferta oferta) {
        validar(oferta);

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Oferta guardada = ofertaRepo.save(oferta);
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
     * Valida y actualiza una oferta existente.
     *
     * @param oferta oferta con los datos nuevos
     * @throws IllegalArgumentException si los datos no son válidos
     */
    public void update(Oferta oferta) {
        validar(oferta);

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            ofertaRepo.save(oferta);
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Elimina una oferta junto con sus notas y entrevistas.
     *
     * @param id identificador de la oferta
     * @throws IllegalArgumentException si la oferta no existe
     */
    public void deleteById(long id) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Optional<Oferta> oferta = ofertaRepo.findById(id);
            if (oferta.isEmpty()) {
                throw new IllegalArgumentException("La oferta no existe.");
            }
            ofertaRepo.delete(oferta.get());
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Cambia el estado de una oferta.
     *
     * @param oferta oferta a modificar
     * @param estado nuevo estado, uno de {@link Oferta#ESTADOS}
     * @throws IllegalArgumentException si el estado no es válido
     */
    public void cambiarEstado(Oferta oferta, String estado) {
        if (!Oferta.ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("Estado no válido: " + estado);
        }

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            oferta.setEstado(estado);
            ofertaRepo.save(oferta);
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Filtra las ofertas combinando empresa, estado, salario mínimo y fecha.
     * Los filtros nulos o vacíos se ignoran.
     *
     * @param empresa texto contenido en el nombre de la empresa
     * @param estado estado exacto de la oferta
     * @param salarioMinimo salario mínimo
     * @param desde fecha de postulación mínima (incluida)
     * @return ofertas que cumplen todos los filtros indicados
     */
    public List<Oferta> filtrar(String empresa, String estado, Double salarioMinimo, LocalDate desde) {
        return findAll().stream()
                .filter(o -> empresa == null || empresa.isBlank()
                        || o.getNombreEmpresa().toLowerCase().contains(empresa.toLowerCase()))
                .filter(o -> estado == null || estado.isBlank() || o.getEstado().equals(estado))
                .filter(o -> salarioMinimo == null
                        || (o.getSalario() != null && o.getSalario() >= salarioMinimo))
                .filter(o -> desde == null
                        || (o.getFechaPostulacion() != null && !o.getFechaPostulacion().isBefore(desde)))
                .toList();
    }

    /**
     * Comprueba que la oferta tiene título, empresa, estado válido y fecha,
     * y que el salario, si se indica, no es negativo.
     *
     * @param oferta oferta a validar
     * @throws IllegalArgumentException si algún dato falta o no es válido
     */
    private void validar(Oferta oferta) {
        if (oferta.getTitulo() == null || oferta.getTitulo().isBlank()) {
            throw new IllegalArgumentException("El título es obligatorio.");
        }
        if (oferta.getEmpresa() == null) {
            throw new IllegalArgumentException("La empresa es obligatoria.");
        }
        if (oferta.getEstado() == null || !Oferta.ESTADOS.contains(oferta.getEstado())) {
            throw new IllegalArgumentException("El estado debe ser uno de: " + Oferta.ESTADOS + ".");
        }
        if (oferta.getFechaPostulacion() == null) {
            throw new IllegalArgumentException("La fecha de postulación es obligatoria.");
        }
        if (oferta.getSalario() != null && oferta.getSalario() < 0) {
            throw new IllegalArgumentException("El salario no puede ser negativo.");
        }
    }
}