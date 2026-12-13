# planning.md - Track it v3.0

## Contexto
Aplicación "Tracker de Candidaturas Laborales" de 2º DAM (Acceso a Datos + Desarrollo de
Interfaces). La v1.0 era de consola, la v2.0 añadió interfaz JavaFX y persistencia con JDBC, y
la v3.0 migra la persistencia a Hibernate y añade notas con fecha, contactos y estadísticas.
Proyecto en pareja (Maria y Mariana). 

## Tecnologías
- Java con Maven. JavaFX 21.0.6 (FXML). Lombok. Hibernate (`hibernate-core` 7.4.13.Final).
  MySQL en Docker.
- La conexión se configura solo en `hibernate.cfg.xml` (URL, usuario y clave). 

## Arquitectura
`controllers` (+ FXML) → `service` → `data` (Repository con Hibernate) → MySQL.
- Paquetes: `controllers`, `service`, `data`, `models`, `utils`.
- `Repository<T, ID>`: `findById`, `findAll`, `save`, `delete`. Hay un `XRepository` por
  entidad (empresa, oferta, entrevista, nota y contacto) que usa `getCurrentSession()` y HQL.
  El repositorio NO abre ni cierra transacciones.
- Los servicios reciben el `SessionFactory` y sus repositorios, validan los datos y lanzan
  `IllegalArgumentException` con mensajes claros. Cada método es una transacción
  (`beginTransaction`, `commit` y, si falla, `rollback` y relanzar). El servicio no escribe HQL.
- `SessionFactoryProvider` (Singleton) crea el `SessionFactory` a partir de
  `hibernate.cfg.xml`, con `hbm2ddl.auto = validate`.
- `DataBaseInitializer` sigue con JDBC solo para ejecutar `schema.sql` y `data.sql` antes de
  crear el `SessionFactory`.
- Los controladores obtienen los servicios desde `Contexto`. La navegación entre pantallas se
  hace con `NavigateTo`.

## Modelo
- Relaciones: Empresa → Oferta, Oferta → Entrevista, Oferta → Nota y Empresa → Contacto
  (`@OneToMany` / `@ManyToOne`), con métodos `addX()` y `removeX()`.
- Oferta → Entrevista y Oferta → Nota con `cascade = ALL` y `orphanRemoval`. Empresa → Oferta y
  Empresa → Contacto sin cascade de borrado: una empresa con ofertas no se puede borrar.
- `Nota` (contenido y fecha) sustituye al texto `notas` de `Oferta`.
- Los ids son `long`; `save` comprueba `getId() != 0`.
- `Estadistica` (nombre y valor) es la fila de las tablas de estadísticas; no es una entidad.

## Reglas de interfaz
- Las pantallas se diseñan en Scene Builder (FXML en `src/main/resources/views/`).
  NO se construye la interfaz por código.
- Un único `src/main/resources/css/style.css` enlazado desde todos los FXML.
- Estilo claymorfismo lila del Figma (paleta #6856D1 / #7564D7).
- Textos de ayuda en Prompt Text; `fx:id` con prefijos `txt`, `cmb`, `tbl`, `col`, `btn`, `lbl`.
- Formularios en ventana modal; los errores se muestran en `lblError`.
- Navegación con botones: cada pantalla enlaza con las que le corresponden (Candidaturas →
  Empresas, Entrevistas y Estadísticas; Empresas → Contactos; Estadísticas y Contactos con
  botón para volver).
- Los controladores usan `ObservableList`, así las tablas y la lista de notas se actualizan solas.
- Detalle de la oferta: datos, historial de entrevistas y panel de notas (añadir y eliminar).
- Estadísticas: tres tablas (ofertas por empresa, porcentaje de cada estado, donde "aceptado"
  es el porcentaje de éxito, y ofertas por mes) con consultas HQL en `OfertaRepository`.

## Reglas de código
- Javadoc en la clase y en los métodos (no en los atributos).
- Sin imports sin usar ni código muerto (sin restos de JDBC, salvo el inicializador).
- HQL en bloque de texto, con alias de entidad y parámetros con nombre. Las listas lazy que
  necesita una pantalla se cargan con `LEFT JOIN FETCH`.
- Fechas con el formato `dd/MM/uuuu`.
- La importación del CSV se hace en una sola transacción: o se guardan todas las filas o
  ninguna. Cada nota del CSV se guarda como una `Nota` de su oferta.

## Uso de IA
Se ha usado el asistente OpenCode:
- Para comentarios JavaDoc
- Rellenar algunos métodos con supervisión
- Explicar si el código que estamos escribiendo es mejorable en algún aspecto. 
- Si algo no estaba definido, se preguntaba en vez de inventarlo.

## Plan de trabajo
1. Base común de Hibernate (Maria): `pom.xml`, `hibernate.cfg.xml`, `SessionFactoryProvider`,
   entidades, `Repository` y `schema.sql` / `data.sql`.
2. Repositorios y servicios: empresas, entrevistas y contactos (Maria); ofertas, notas,
   importación del CSV y estadísticas (Mariana).
3. Pantallas: contactos (Maria); panel de notas, estadísticas y botones de navegación (Mariana).
4. Cierre: prueba con la base de datos vacía, README, `planning.md` y `tasks.md`, vídeo y tag
   `v3.0`.

## Reparto
- Maria: base de Hibernate y entidades, repositorios y servicios de empresas, entrevistas y
  contactos, pantalla de contactos.
- Mariana: repositorios y servicios de ofertas y notas, importar CSV, detalle de la oferta
  (notas), estadísticas, contexto y navegación.

## Flujo de Git
Ramas `main`, `MariaAguilar` y `mariana`. Se integra en `main` mediante pull request.
`pom.xml`, `schema.sql`, `data.sql`, `Contexto.java` y `style.css` los tocan las dos: se avisa
antes y, si hay conflicto, se conserva lo de las dos. Mínimo 5 commits sustanciales por persona.
El tag `v3.0` se pone en `main` al final.
