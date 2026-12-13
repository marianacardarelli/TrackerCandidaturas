# tasks.md - Track it v3.0

## 1. Base de Hibernate
- `pom.xml` con `hibernate-core`, `hibernate.cfg.xml` y `SessionFactoryProvider` (Maria)
- Entidades `Empresa`, `Oferta` y `Entrevista` anotadas, y `Nota` y `Contacto` nuevas (Maria)
- `schema.sql` y `data.sql`: tablas `Nota` y `Contacto`, sin la columna `notas` en `Oferta`,
  ids en `bigint` y `salario` en `double` (Maria)
- Interfaz `Repository<T, ID>` (Maria)
- `DataSourceFactory` lee la conexión de `hibernate.cfg.xml` (Mariana)

## 2. Repositorios y servicios de empresas, entrevistas y contactos (Maria)
- `EmpresaRepository` y `EmpresaService`: nombre duplicado y empresa con ofertas o contactos
- `EntrevistaRepository` y `EntrevistaService`, con `findByOferta`
- `ContactoRepository` y `ContactoService` con sus validaciones

## 3. Repositorios y servicios de ofertas, notas y estadísticas (Mariana)
- `OfertaRepository` (con consulta de la oferta y sus notas con `LEFT JOIN FETCH`) y `OfertaService`
- `NotaRepository` y `NotaService`: añadir y eliminar notas
- Importar CSV en una sola transacción (`ImportacionService`); cada nota del CSV es una `Nota`
- Estadísticas: consultas HQL en `OfertaRepository` y `EstadisticasService` (ofertas por empresa,
  porcentaje por estado y ofertas por mes)
- Borrados `DAO.java` y los `...JdbcDAO` (Mariana y Maria)

## 4. Contexto
- Servicios de empresa, entrevista y contacto (Maria)
- Servicios de oferta, nota, importación y estadísticas (Mariana)

## 5. Pantallas de contactos (Maria)
- Listado con buscador
- Formulario de alta y edición con validación
- Accesibilidad básica: orden de tabulación y botón por defecto en los formularios

## 6. Pantallas de candidaturas (Mariana)
- Detalle de candidatura con historial de entrevistas y panel de notas con fecha (añadir y eliminar)
- Quitar el campo de notas del formulario de oferta
- Pantalla de estadísticas con tres tablas resumen

## 7. Navegación y estilos
- Botones de navegación entre Candidaturas, Empresas, Entrevistas, Estadísticas y Contactos
  (Mariana y Maria)
- `style.css` compartido por todas las pantallas (Maria y Mariana)

## 8. Documentación y entrega
- planning.md
- tasks.md
- README v3.0
- Probar con la base de datos vacía
- Vídeo
- Tag v3.0
