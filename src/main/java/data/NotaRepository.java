package data;

import models.Nota;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class NotaRepository implements Repository<Nota, Long> {

    private final SessionFactory sessionFactory;

    /**
     * Crea el repositorio.
     *
     * @param sf fábrica de sesiones de Hibernate
     */
    public NotaRepository(SessionFactory sf) {
        this.sessionFactory = sf;
    }

    @Override
    public Optional<Nota> findById(Long id) {
        return Optional.ofNullable(
                this.sessionFactory
                        .getCurrentSession()
                        .find(Nota.class, id)
        );
    }

    /**
     * {@inheritDoc}
     * <p>Devuelve las notas de la más reciente a la más antigua.</p>
     */
    @Override
    public List<Nota> findAll() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("""
                        FROM Nota n
                        ORDER BY n.fecha DESC, n.id DESC
                        """, Nota.class)
                .getResultList();
    }

    /**
     * {@inheritDoc}
     * <p>Si la nota ya existe en la base de datos la actualiza (merge); si no, la crea (persist).</p>
     */
    @Override
    public Nota save(Nota entity) {
        Session session = this.sessionFactory.getCurrentSession();

        boolean existe = entity.getId() != 0
                && session.find(Nota.class, entity.getId()) != null;

        if (existe) {
            return session.merge(entity);
        }

        session.persist(entity);
        return entity;
    }

    @Override
    public void delete(Nota entity) {
        this.sessionFactory.getCurrentSession().remove(entity);
    }

    /**
     * Busca las notas de una oferta, de la más reciente a la más antigua.
     *
     * @param idOferta identificador de la oferta
     * @return lista (posiblemente vacía) con las notas de esa oferta
     */
    public List<Nota> findByOferta(Long idOferta) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("""
                        FROM Nota n
                        WHERE n.oferta.id = :idOferta
                        ORDER BY n.fecha DESC, n.id DESC
                        """, Nota.class)
                .setParameter("idOferta", idOferta)
                .getResultList();
    }
}