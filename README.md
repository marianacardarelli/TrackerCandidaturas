# Track it - Tracker de Candidaturas Laborales (v3.0)

Aplicación para llevar el seguimiento de las candidaturas de trabajo: empresas,
ofertas, entrevistas, contactos y notas. La v1.0 funcionaba por consola, la v2.0
tenía interfaz gráfica JavaFX con JDBC y MySQL, y en la v3.0 la persistencia pasa a
Hibernate y se añaden estadísticas, contactos y notas con fecha.

Proyecto de 2º DAM (CESUR), de Maria Aguilar y Mariana Cardarelli.

## Tecnologías

- Java 25 y Maven
- JavaFX 21.0.6 (pantallas FXML hechas en Scene Builder)
- Hibernate 7.4 (`hibernate-core`) y MySQL (en Docker) con MySQL Connector/J 26.10.0
- Lombok 1.18.48

## Funcionalidades

- Candidaturas: listado con filtros combinados (empresa, estado, salario mínimo y
  fecha desde), alta, edición, borrado, cambio de estado desde el formulario e
  importación desde CSV en una sola transacción (se guardan todas las filas o ninguna).
- Detalle de la candidatura: sus entrevistas (historial) y sus notas con fecha.
- Empresas: listado con buscador por nombre, alta y edición con validación, y
  borrado (no se puede borrar una empresa que tenga ofertas o contactos).
- Entrevistas: listado con filtro por resultado, alta y edición, y borrado. Cada
  entrevista pertenece a una oferta (candidatura).
- Contactos: listado con buscador por nombre o empresa, alta y edición con
  validación (empresa, nombre, puesto y email obligatorios) y borrado con
  confirmación. Cada contacto pertenece a una empresa.
- Estadísticas: ofertas por empresa, porcentaje de éxito por estado y ofertas por
  mes, calculadas con HQL.
- Navegación entre las pantallas de la aplicación.

## Arquitectura

Controladores (JavaFX y FXML) → servicios → repositorios (Hibernate) → MySQL.

Paquetes: `controllers`, `service`, `data`, `models` y `utils`. Las clases de
arranque (`Main` y `AppTracker`) están en el paquete por defecto.

- `models`: entidades con anotaciones JPA y Lombok (`Empresa`, `Oferta`, `Entrevista`,
  `Nota` y `Contacto`), con relaciones bidireccionales.
- `data`: interfaz `Repository<T, ID>` y un repositorio por entidad con consultas HQL.
  Los repositorios no abren transacciones. `SessionFactoryProvider` crea el
  `SessionFactory` una sola vez.
- `service`: validan los datos y gestionan la transacción de cada método
  (`beginTransaction`, `commit` y `rollback` si falla).
- `utils`: `Contexto` crea los servicios una sola vez y `NavigateTo` abre ventanas y
  cambia de pantalla.

Los FXML están en `src/main/resources/views/` y los estilos en
`src/main/resources/css/style.css`, enlazado desde todas las pantallas.

## Cómo ejecutarlo

1. Tener un contenedor de MySQL en Docker arrancado en el puerto 3307, con la
   base de datos `ad`.
2. La conexión (URL, usuario y contraseña) está en
   `src/main/resources/hibernate.cfg.xml`. Ya no hacen falta variables de entorno.
3. Ejecutar la clase `Main` (o `mvn javafx:run`). Al arrancar se crean las tablas con
   `schema.sql` y se cargan los datos de ejemplo de `data.sql` solo si la tabla
   `Empresa` está vacía. La primera pantalla es el listado de candidaturas.

Hibernate valida el esquema (`hbm2ddl.auto = validate`). Si se cambia `schema.sql` hay
que borrar las tablas antes de volver a ejecutar, en este orden: `Nota`, `Contacto`,
`Entrevista`, `Oferta` y `Empresa`.

Para probar la importación se puede usar el archivo `candidaturas.csv` de la raíz del
repositorio.

## Contribuciones

| Persona | Trabajo realizado |
|---|---|
| Maria | Base común de Hibernate (`pom.xml`, `hibernate.cfg.xml`, `SessionFactoryProvider`, `Repository`), entidades y `schema.sql`/`data.sql`, repositorios y servicios de Empresa, Entrevista y Contacto, y pantallas de contactos (listado y formulario) |
| Mariana | Repositorios y servicios de Oferta y Nota, importación de CSV en una transacción, estadísticas, detalle de candidatura con notas e historial de entrevistas, `Contexto` y navegación |
| Ambas | README, `planning.md`, `tasks.md`, vídeo y tag `v3.0` |


## Uso de IA

- Comentarios JavaDoc. 
- Ayuda con la generación de los archivos tasks.md, planning.md y README.md
- Planificación del proyecto y división equitativa del trabajo. 
- Revisión de nuestros métodos con posibles mejoras. 

## Versiones

- v1.0: versión de consola.
- v2.0: interfaz JavaFX, JDBC y MySQL (tag `v2.0`).
- v3.0: Hibernate, estadísticas, contactos y notas (tag `v3.0`).
