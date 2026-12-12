package data;

import com.mysql.cj.jdbc.MysqlDataSource;
import org.hibernate.cfg.Configuration;

import javax.sql.DataSource;

/**
 * Fábrica del {@link DataSource} de MySQL. Se crea una sola vez y se reutiliza.
 * La URL, el usuario y la contraseña se leen de {@code hibernate.cfg.xml}, para
 * que JDBC y Hibernate usen siempre la misma configuración.
 */
public class DataSourceFactory {

    /** Instancia única del {@link DataSource}. */
    private static DataSource dataSource = null;

    private DataSourceFactory() {
    }

    /**
     * Devuelve el {@link DataSource} compartido, creándolo si aún no existe.
     *
     * @return el {@link DataSource} configurado para MySQL con los datos de {@code hibernate.cfg.xml}
     */
    public static DataSource getDataSource() {
        if (dataSource == null) {
            Configuration cfg = new Configuration().configure();
            MysqlDataSource ds = new MysqlDataSource();
            ds.setURL(cfg.getProperty("hibernate.connection.url"));
            ds.setUser(cfg.getProperty("hibernate.connection.username"));
            ds.setPassword(cfg.getProperty("hibernate.connection.password"));
            dataSource = ds;
        }
        return dataSource;
    }
}