package service;

import data.EmpresaRepository;
import data.OfertaRepository;
import models.Empresa;
import models.Oferta;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import utils.LectorCsv;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Reglas de negocio de la importación: lee el CSV, valida las candidaturas
 * y las guarda en la base de datos en una sola transacción: o se guardan todas
 * o no se guarda ninguna.
 */
public class ImportacionService {

    /** Sector que se asigna a las empresas creadas durante la importación. */
    private static final String SECTOR_POR_DEFECTO = "Sin especificar";

    private final SessionFactory sf;
    private final EmpresaRepository empresaRepo;
    private final OfertaRepository ofertaRepo;

    /**
     * Crea el servicio.
     *
     * @param sf fábrica de sesiones de Hibernate
     * @param empresaRepository repositorio de empresas
     * @param ofertaRepository repositorio de ofertas
     */
    public ImportacionService(SessionFactory sf, EmpresaRepository empresaRepository,
                              OfertaRepository ofertaRepository) {
        this.sf = sf;
        this.empresaRepo = empresaRepository;
        this.ofertaRepo = ofertaRepository;
    }

    /**
     * Importa las candidaturas de un CSV que está en resources. Las empresas que no
     * existen se crean, y las ofertas que ya existen (mismo título y misma empresa)
     * se omiten. Si ocurre cualquier error se deshace todo.
     *
     * @param ruta ruta del archivo dentro de resources, por ejemplo "/candidaturas.csv"
     * @return número de candidaturas nuevas guardadas
     * @throws IllegalArgumentException si el archivo no existe o alguna línea no es válida
     */
    public int importarCsv(String ruta) {
        List<Oferta> ofertas = LectorCsv.leerOfertas(ruta);
        for (int i = 0; i < ofertas.size(); i++) {
            validar(ofertas.get(i), i + 1);
        }

        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            int importadas = 0;
            for (Oferta oferta : ofertas) {
                Empresa empresa = buscarOCrearEmpresa(oferta.getEmpresa().getNombre());
                if (!ofertaRepo.existeOferta(oferta.getTitulo(), empresa.getId())) {
                    oferta.setEmpresa(empresa);
                    ofertaRepo.save(oferta);
                    importadas++;
                }
            }
            tx.commit();
            return importadas;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Devuelve la empresa con ese nombre y, si no existe, la crea
     * con el sector {@link #SECTOR_POR_DEFECTO}. Debe llamarse dentro de una transacción.
     *
     * @param nombre nombre de la empresa
     * @return la empresa existente o recién creada
     */
    private Empresa buscarOCrearEmpresa(String nombre) {
        Optional<Empresa> existente = empresaRepo.findByNombre(nombre);
        if (existente.isPresent()) {
            return existente.get();
        }

        Empresa nueva = new Empresa();
        nueva.setNombre(nombre);
        nueva.setSector(SECTOR_POR_DEFECTO);
        nueva.setFechaRegistro(LocalDate.now());
        return empresaRepo.save(nueva);
    }

    /**
     * Comprueba que la candidatura tiene título, empresa y un estado válido.
     *
     * @param oferta   candidatura a validar
     * @param posicion posición de la candidatura en el CSV, para indicarla en el error
     * @throws IllegalArgumentException si algún dato falta o no es válido
     */
    private void validar(Oferta oferta, int posicion) {
        if (oferta.getTitulo().isBlank()) {
            throw new IllegalArgumentException("Candidatura " + posicion + ": el título es obligatorio.");
        }
        if (oferta.getEmpresa().getNombre().isBlank()) {
            throw new IllegalArgumentException("Candidatura " + posicion + ": la empresa es obligatoria.");
        }
        if (!Oferta.ESTADOS.contains(oferta.getEstado())) {
            throw new IllegalArgumentException("Candidatura " + posicion + ": el estado debe ser uno de "
                    + Oferta.ESTADOS + ".");
        }
    }
}