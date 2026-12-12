package service;

import data.EmpresaRepository;
import models.Empresa;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class EmpresaService {

    private static final int LONGITUD_MAXIMA_NOMBRE = 100;
    private final SessionFactory sf;
    private final EmpresaRepository repo;

    /**
     * Crea el servicio.
     *
     * @param sf   fábrica de sesiones de Hibernate
     * @param repo repositorio de empresas
     */
    public EmpresaService(SessionFactory sf, EmpresaRepository repo) {
        this.sf = sf;
        this.repo = repo;
    }

    /**
     * Devuelve todas las empresas.
     *
     * @return lista con todas las empresas
     */
    public List<Empresa> findAll() {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Empresa> empresas = repo.findAll();
            tx.commit();
            return empresas;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Busca una empresa por su id.
     *
     * @param id identificador de la empresa
     * @return la empresa, si existe
     */
    public Optional<Empresa> findById(Long id) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Optional<Empresa> empresa = repo.findById(id);
            tx.commit();
            return empresa;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Guarda una empresa nueva. Si no trae fecha de registro, se le pone la de hoy.
     *
     * @param empresa empresa a guardar
     * @return la empresa guardada, con su id
     * @throws IllegalArgumentException si el nombre no es válido o ya existe
     */
    public Empresa save(Empresa empresa) {
        validar(empresa);
        if (empresa.getFechaRegistro() == null) {
            empresa.setFechaRegistro(LocalDate.now());
        }

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            if (repo.findByNombre(empresa.getNombre()).isPresent()) {
                throw new IllegalArgumentException("Ya existe una empresa con ese nombre.");
            }
            Empresa guardada = repo.save(empresa);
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
     * Actualiza una empresa existente. El id y la fecha de registro no se modifican.
     *
     * @param empresa empresa con los datos nuevos
     * @throws IllegalArgumentException si el nombre no es válido, ya existe o la empresa no existe
     */
    public void update(Empresa empresa) {
        validar(empresa);

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Empresa existente = repo.findById(empresa.getId())
                    .orElseThrow(() -> new IllegalArgumentException("La empresa no existe."));

            Optional<Empresa> mismoNombre = repo.findByNombre(empresa.getNombre());
            if (mismoNombre.isPresent() && mismoNombre.get().getId() != existente.getId()) {
                throw new IllegalArgumentException("Ya existe una empresa con ese nombre.");
            }

            existente.setNombre(empresa.getNombre());
            existente.setSector(empresa.getSector());
            existente.setWeb(empresa.getWeb());

            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Borra una empresa.
     *
     * @param id identificador de la empresa
     * @throws IllegalArgumentException si la empresa no existe o tiene ofertas o contactos asociados
     */
    public void deleteById(Long id) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            Empresa empresa = repo.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("La empresa no existe."));

            if (!empresa.getOfertas().isEmpty()) {
                throw new IllegalArgumentException(
                        "No se puede borrar la empresa porque tiene ofertas asociadas.");
            }
            if (!empresa.getContactos().isEmpty()) {
                throw new IllegalArgumentException(
                        "No se puede borrar la empresa porque tiene contactos asociados.");
            }

            repo.delete(empresa);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Comprueba que la empresa tiene nombre y sector, y que el nombre no es demasiado largo.
     *
     * @param empresa empresa a validar
     * @throws IllegalArgumentException si algún dato falta o no es válido
     */
    private void validar(Empresa empresa) {
        if (empresa.getNombre() == null || empresa.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la empresa es obligatorio.");
        }
        if (empresa.getSector() == null || empresa.getSector().isBlank()) {
            throw new IllegalArgumentException("El sector es obligatorio.");
        }
        if (empresa.getNombre().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los " + LONGITUD_MAXIMA_NOMBRE + " caracteres.");
        }
    }
}