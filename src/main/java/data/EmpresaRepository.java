package data;

import models.Empresa;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class EmpresaRepository implements Repository<Empresa, Long> {

    private final SessionFactory sessionFactory;

    /**
     * Crea el repositorio.
     *
     * @param sf fábrica de sesiones de Hibernate
     */
    public EmpresaRepository(SessionFactory sf) {
        this.sessionFactory = sf;
    }

    @Override
    public Optional<Empresa> findById(Long id) {
        return Optional.ofNullable(
                this.sessionFactory
                        .getCurrentSession()
                        .find(Empresa.class, id)
        );
    }

    @Override
    public List<Empresa> findAll() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Empresa e ORDER BY e.nombre", Empresa.class)
                .getResultList();
    }

    @Override
    public Empresa save(Empresa entity) {
        Session session = this.sessionFactory.getCurrentSession();

        boolean existe = entity.getId() != 0
                && session.find(Empresa.class, entity.getId()) != null;

        if (existe) {
            return session.merge(entity);
        }

        session.persist(entity);
        return entity;
    }

    @Override
    public void delete(Empresa entity) {
        this.sessionFactory.getCurrentSession().remove(entity);
    }

    /**
     * Busca una empresa por nombre sin distinguir mayúsculas de minúsculas.
     *
     * @param nombre nombre de la empresa
     * @return la empresa, si existe
     */
    public Optional<Empresa> findByNombre(String nombre) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("FROM Empresa e WHERE lower(e.nombre) = lower(:nombre)", Empresa.class)
                .setParameter("nombre", nombre)
                .uniqueResultOptional();
    }
}