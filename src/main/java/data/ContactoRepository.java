package data;

import models.Contacto;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class ContactoRepository implements Repository<Contacto, Long> {
    private final SessionFactory sessionFactory;

    public ContactoRepository(SessionFactory sf) {
        this.sessionFactory = sf;
    }

    @Override
    public Optional<Contacto> findById(Long id) {
        return Optional.ofNullable(
                this.sessionFactory
                        .getCurrentSession()
                        .find(Contacto.class, id)
        );
    }

    @Override
    public List<Contacto> findAll() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Contacto c ORDER BY c.nombre", Contacto.class)
                .getResultList();
    }

    @Override
    public Contacto save(Contacto entity) {
        Session session = this.sessionFactory.getCurrentSession();

        boolean existe = entity.getId() != 0
                && session.find(Contacto.class, entity.getId()) != null;

        if (existe) {
            return session.merge(entity);
        }

        session.persist(entity);
        return entity;
    }

    @Override
    public void delete(Contacto entity) {
        this.sessionFactory.getCurrentSession().remove(entity);
    }

    /**
     * Devuelve los contactos de una empresa, ordenados por nombre.
     *
     * @param idEmpresa identificador de la empresa
     * @return contactos de esa empresa
     */
    public List<Contacto> findByEmpresa(Long idEmpresa) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Contacto c WHERE c.empresa.id = :idEmpresa ORDER BY c.nombre",
                        Contacto.class)
                .setParameter("idEmpresa", idEmpresa)
                .getResultList();
    }
}