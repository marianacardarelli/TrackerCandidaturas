package service;

import data.OfertaRepository;
import models.Estadistica;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

/**
 * Calcula las estadísticas de las ofertas a partir de las consultas del repositorio.
 * Es la capa responsable de las transacciones: abre la transacción, llama al
 * repositorio y hace commit o rollback.
 */
public class EstadisticasService {

    private final SessionFactory sf;
    private final OfertaRepository ofertaRepo;

    /**
     * Crea el servicio.
     *
     * @param sf fábrica de sesiones de Hibernate
     * @param ofertaRepository repositorio de ofertas
     */
    public EstadisticasService(SessionFactory sf, OfertaRepository ofertaRepository) {
        this.sf = sf;
        this.ofertaRepo = ofertaRepository;
    }

    /**
     * Número de ofertas de cada empresa, de la que tiene más a la que tiene menos.
     *
     * @return una fila por empresa con su número de ofertas
     */
    public List<Estadistica> ofertasPorEmpresa() {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Object[]> filas = ofertaRepo.contarPorEmpresa();
            tx.commit();

            List<Estadistica> resultado = new ArrayList<>();
            for (Object[] fila : filas) {
                resultado.add(new Estadistica((String) fila[0], String.valueOf(fila[1])));
            }
            return resultado;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Porcentaje que representa cada estado sobre el total de ofertas.
     * La fila "aceptado" es el porcentaje de éxito (aceptadas / totales).
     *
     * @return una fila por estado con su porcentaje
     */
    public List<Estadistica> porcentajePorEstado() {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Object[]> filas = ofertaRepo.contarPorEstado();
            tx.commit();

            long total = 0;
            for (Object[] fila : filas) {
                total += ((Number) fila[1]).longValue();
            }

            List<Estadistica> resultado = new ArrayList<>();
            for (Object[] fila : filas) {
                double porcentaje = ((Number) fila[1]).longValue() * 100.0 / total;
                resultado.add(new Estadistica((String) fila[0], String.format("%.1f %%", porcentaje)));
            }
            return resultado;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Número de ofertas de cada mes de postulación, del más antiguo al más reciente.
     *
     * @return una fila por mes, con el mes escrito como "MM/aaaa"
     */
    public List<Estadistica> ofertasPorMes() {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            List<Object[]> filas = ofertaRepo.contarPorMes();
            tx.commit();

            List<Estadistica> resultado = new ArrayList<>();
            for (Object[] fila : filas) {
                int anio = ((Number) fila[0]).intValue();
                int mes = ((Number) fila[1]).intValue();
                resultado.add(new Estadistica(String.format("%02d/%d", mes, anio), String.valueOf(fila[2])));
            }
            return resultado;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }
}