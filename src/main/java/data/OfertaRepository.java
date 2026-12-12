package data;

import models.Oferta;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class OfertaRepository implements Repository<Oferta, Long> {

    private final SessionFactory sessionFactory;

    /**
     * Crea el repositorio.
     *
     * @param sf fábrica de sesiones de Hibernate
     */
    public OfertaRepository(SessionFactory sf) {
        this.sessionFactory = sf;
    }

    @Override
    public Optional<Oferta> findById(Long id) {
        return Optional.ofNullable(
                this.sessionFactory
                        .getCurrentSession()
                        .find(Oferta.class, id)
        );
    }

    /**
     * {@inheritDoc}
     * <p>Devuelve las ofertas de la más reciente a la más antigua.</p>
     */
    @Override
    public List<Oferta> findAll() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("""
                        FROM Oferta o
                        ORDER BY o.fechaPostulacion DESC
                        """, Oferta.class)
                .getResultList();
    }

    /**
     * {@inheritDoc}
     * <p>Si la oferta ya existe en la base de datos la actualiza (merge); si no, la crea (persist).</p>
     */
    @Override
    public Oferta save(Oferta entity) {
        Session session = this.sessionFactory.getCurrentSession();

        boolean existe = entity.getId() != 0
                && session.find(Oferta.class, entity.getId()) != null;

        if (existe) {
            return session.merge(entity);
        }

        session.persist(entity);
        return entity;
    }

    /**
     * {@inheritDoc}
     * <p>Al borrar la oferta se borran también sus notas y entrevistas (cascade).</p>
     */
    @Override
    public void delete(Oferta entity) {
        this.sessionFactory.getCurrentSession().remove(entity);
    }

    /**
     * Busca una oferta por id con sus notas ya cargadas (LEFT JOIN FETCH), para poder
     * leerlas fuera de la transacción sin LazyInitializationException.
     * Las entrevistas no se cargan aquí: Hibernate no permite traer dos listas a la vez.
     *
     * @param id identificador de la oferta
     * @return la oferta con sus notas, si existe
     */
    public Optional<Oferta> findByIdConNotas(Long id) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("""
                        FROM Oferta o
                        LEFT JOIN FETCH o.notas
                        WHERE o.id = :id
                        """, Oferta.class)
                .setParameter("id", id)
                .uniqueResultOptional();
    }
    /**
     * Comprueba si ya existe una oferta con ese título en esa empresa.
     *
     * @param titulo título de la oferta
     * @param idEmpresa identificador de la empresa
     * @return {@code true} si la oferta ya existe
     */
    public boolean existeOferta(String titulo, Long idEmpresa) {
        return !this.sessionFactory.getCurrentSession()
                .createQuery("""
                        FROM Oferta o
                        WHERE o.titulo = :titulo
                        AND o.empresa.id = :idEmpresa
                        """, Oferta.class)
                .setParameter("titulo", titulo)
                .setParameter("idEmpresa", idEmpresa)
                .getResultList()
                .isEmpty();
    }
    /**
     * Cuenta las ofertas de cada empresa, de la que tiene más a la que tiene menos.
     * Cada fila es un array: [0] nombre de la empresa, [1] número de ofertas.
     *
     * @return lista (posiblemente vacía) con una fila por empresa
     */
    public List<Object[]> contarPorEmpresa() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("""
                        SELECT o.empresa.nombre, COUNT(o)
                        FROM Oferta o
                        GROUP BY o.empresa.nombre
                        ORDER BY COUNT(o) DESC, o.empresa.nombre ASC
                        """, Object[].class)
                .getResultList();
    }

    /**
     * Cuenta las ofertas de cada estado.
     * Cada fila es un array: [0] estado, [1] número de ofertas.
     *
     * @return lista (posiblemente vacía) con una fila por estado
     */
    public List<Object[]> contarPorEstado() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("""
                        SELECT o.estado, COUNT(o)
                        FROM Oferta o
                        GROUP BY o.estado
                        ORDER BY o.estado ASC
                        """, Object[].class)
                .getResultList();
    }

    /**
     * Cuenta las ofertas de cada mes de postulación, del más antiguo al más reciente.
     * Cada fila es un array: [0] año, [1] mes, [2] número de ofertas.
     *
     * @return lista (posiblemente vacía) con una fila por mes
     */
    public List<Object[]> contarPorMes() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("""
                        SELECT year(o.fechaPostulacion), month(o.fechaPostulacion), COUNT(o)
                        FROM Oferta o
                        GROUP BY year(o.fechaPostulacion), month(o.fechaPostulacion)
                        ORDER BY year(o.fechaPostulacion) ASC, month(o.fechaPostulacion) ASC
                        """, Object[].class)
                .getResultList();
    }
}