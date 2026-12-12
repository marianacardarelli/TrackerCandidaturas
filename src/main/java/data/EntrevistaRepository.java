package data;

import models.Entrevista;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class EntrevistaRepository implements Repository<Entrevista, Long> {
    private final SessionFactory sessionFactory;

    /**
     * Crea el repositorio.
     *
     * @param sf fábrica de sesiones de Hibernate
     */
    public EntrevistaRepository(SessionFactory sf) {
        this.sessionFactory = sf;
    }

    @Override
    public Optional<Entrevista> findById(Long id) {
        return Optional.ofNullable(
                this.sessionFactory
                        .getCurrentSession()
                        .find(Entrevista.class, id)
        );
    }

    @Override
    public List<Entrevista> findAll() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Entrevista e ORDER BY e.fecha DESC", Entrevista.class)
                .getResultList();
    }

    @Override
    public Entrevista save(Entrevista entity) {
        Session session = this.sessionFactory.getCurrentSession();

        boolean existe = entity.getId() != 0
                && session.find(Entrevista.class, entity.getId()) != null;

        if (existe) {
            return session.merge(entity);
        }

        session.persist(entity);
        return entity;
    }

    @Override
    public void delete(Entrevista entity) {
        this.sessionFactory.getCurrentSession().remove(entity);
    }

    /**
     * Devuelve las entrevistas de una oferta, de la más reciente a la más antigua.
     *
     * @param idOferta identificador de la oferta
     * @return entrevistas de esa oferta
     */
    public List<Entrevista> findByOferta(Long idOferta) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Entrevista e WHERE e.oferta.id = :idOferta ORDER BY e.fecha DESC",
                        Entrevista.class)
                .setParameter("idOferta", idOferta)
                .getResultList();
    }
}