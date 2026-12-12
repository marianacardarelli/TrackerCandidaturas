package utils;

import data.*;
import org.hibernate.SessionFactory;
import service.*;

import javax.sql.DataSource;

public final class Contexto {

    private static final DataSource DATA_SOURCE = DataSourceFactory.getDataSource();

    private static final SessionFactory SESSION_FACTORY = SessionFactoryProvider.getSessionFactory();

    private static final EmpresaService EMPRESA_SERVICE =
            new EmpresaService(SESSION_FACTORY, new EmpresaRepository(SESSION_FACTORY));
    private static final OfertaService OFERTA_SERVICE =
            new OfertaService(new OfertaJdbcDAO(DATA_SOURCE));

    private static final EntrevistaService ENTREVISTA_SERVICE =
            new EntrevistaService(SESSION_FACTORY, new EntrevistaRepository(SESSION_FACTORY));

    private static final ContactoService CONTACTO_SERVICE =
            new ContactoService(SESSION_FACTORY, new ContactoRepository(SESSION_FACTORY));

    private static final ImportacionService IMPORTACION_SERVICE =
            new ImportacionService(new ImportacionJdbcDAO(DATA_SOURCE));

    private Contexto() {
    }

    /**
     * @return servicio de empresas compartido por toda la aplicación
     */
    public static EmpresaService getEmpresaService() {
        return EMPRESA_SERVICE;
    }

    /**
     * @return servicio de ofertas compartido por toda la aplicación
     */
    public static OfertaService getOfertaService() {
        return OFERTA_SERVICE;
    }

    /**
     * @return servicio de entrevistas compartido por toda la aplicación
     */
    public static EntrevistaService getEntrevistaService() {
        return ENTREVISTA_SERVICE;
    }

    /**
     * @return servicio de importación de candidaturas desde CSV
     */
    public static ImportacionService getImportacionService() {
        return IMPORTACION_SERVICE;
    }

    /**
     * @return servicio de contactos compartido por toda la aplicación
     */
    public static ContactoService getContactoService() {
        return CONTACTO_SERVICE;
    }
}
