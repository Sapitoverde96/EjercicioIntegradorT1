# Jobflow — Gestor de candidaturas laborales

Aplicación desarrollada por **Valentin Leyton Golla** y **Ciro Álvarez Garrido** (2DAM, Grupo 1) para el Ejercicio Integrador del primer trimestre.

El proyecto ha evolucionado en tres entregas:

| Versión | Etiqueta | Contenido principal |
|---|---|---|
| v1.0 | `v1.0` | Persistencia en archivos CSV e interfaz de línea de comandos (CLI). |
| v2.0 | `v2.0` | Persistencia JDBC sobre MySQL e interfaz gráfica JavaFX + FXML. |
| **v3.0** (esta entrega) | `v3.0` | Hibernate, estadísticas, historial de entrevistas, contactos profesionales y notas con fecha. |

---

## Novedades de la versión 3.0

| Historia | Funcionalidad |
|---|---|
| HU14 | Incorporación de Hibernate y pantalla de **estadísticas**. |
| HU15 | Entrevistas gestionadas con Hibernate e **historial completo** en el detalle de cada candidatura. |
| HU16 | Gestión de **contactos profesionales** y su vinculación con candidaturas. |
| HU17 | **Notas con fecha** en cada oferta. |

Además, se ha unificado el aspecto de las cabeceras, los botones y la barra de navegación.

El botón **Asistente IA** aparece desactivado: el asistente todavía no está implementado.

---

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java 25 | Lenguaje y runtime. |
| Maven | Gestión de dependencias y compilación. |
| MySQL 8 | Base de datos relacional. |
| Hibernate 7 (Jakarta Persistence) | Entrevistas, estadísticas, contactos y notas, con consultas JPQL. |
| JDBC | Candidaturas, empresas, importación del CSV y creación del esquema. |
| JavaFX 25 + FXML | Interfaz gráfica. |
| Lombok | Generación de *getters* y *setters* en las entidades. |
| Scene Builder | Maquetación de las vistas `.fxml`. |
| Figma | Prototipo y manual de estilo de la versión 1.0. |

---

## Requisitos

- **Java 25** o superior.
- **Maven 3.9** o superior.
- **MySQL 8** en ejecución.

---

## Instalación

```bash
git clone https://github.com/Sapitoverde96/EjercicioIntegradorT1.git
cd EjercicioIntegradorT1
git checkout v3.0
mvn clean package
```

---

## Configuración de la base de datos

La aplicación ejecuta `schema.sql` al arrancar y crea las tablas que falten. La base de datos indicada en la URL debe existir, salvo que la URL incluya `createDatabaseIfNotExist=true`.

Cada ajuste se busca en este orden:

1. Variables de entorno:
   ```powershell
   $env:DB_URL="jdbc:mysql://localhost:3306/database?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   $env:DB_USER="root"
   $env:DB_PSWD="tu_contraseña"
   ```
2. Un archivo `database.properties` en la raíz del proyecto:
   ```properties
   db.url=jdbc:mysql://localhost:3306/database?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   db.username=root
   db.password=tu_contraseña
   ```
3. Si no existe ese archivo, los valores de `src/main/resources/database.properties` (MySQL en el puerto `32768`, usuario `usr` y contraseña `pwd`).

La misma configuración se usa para JDBC y para Hibernate.

---

## Ejecución

```bash
mvn clean javafx:run
```

La primera vez que arranca con la tabla `offer` vacía, la aplicación importa [`candidaturas.csv`](candidaturas.csv) dentro de una transacción. Si el CSV no existe, carga los datos de ejemplo de `data.sql`.

---

## Funcionalidades

### Candidaturas
- Listado en `TableView` con ordenación por columnas.
- Filtros combinables por puesto, empresa, estado, fecha y salario mínimo, con un botón para limpiarlos.
- Cambio de estado desde el desplegable de la columna «Estado».
- Alta, edición y borrado con validación de campos.
- Resumen con el total de candidaturas, las pendientes y las entrevistas.

### Detalle de candidatura
- Datos de la oferta y de la empresa asociada.
- Historial de entrevistas, con alta, edición y borrado.
- **Notas con fecha:** se añaden, editan y eliminan, se ordenan de la más reciente a la más antigua y admiten hasta 500 caracteres.

### Empresas y entrevistas
- Gestión de empresas con formulario de alta y edición, y borrado en cascada.
- Gestión de entrevistas con tipo, resultado y notas.

### Contactos profesionales
- Alta, edición y borrado de contactos asociados a una empresa.
- Vinculación y desvinculación de cada contacto con una o varias candidaturas.

### Estadísticas
- Total de candidaturas y porcentaje de éxito (ofertas aceptadas).
- Ofertas por empresa, por estado y por mes.

---

## Estructura de la base de datos

```text
company(id, name, industry, website, date)
offer(id, title, company_id FK, status, date, link, description, notes, salary)
interview(id, offer_id FK, date, notes, type, outcome)
contact(id, name, email, phone, company_id FK, position, date, notes)
contact_offer(contact_id FK, offer_id FK)
offer_note(id, offer_id FK, date, content)
```

Todas las claves ajenas usan `ON DELETE CASCADE`:

- Al borrar una empresa se eliminan sus ofertas y sus contactos.
- Al borrar una oferta se eliminan sus entrevistas, sus notas y sus vínculos con contactos.
- Al borrar un contacto se eliminan sus vínculos, pero no las ofertas.

---

## Estructura del código

```text
src/main/java/com/cesur/valciro/
├── EjercicioIntegradorLauncher.java
├── EjercicioIntegradorRunnable.java
├── business/
│   ├── models/          # Entidades y enums
│   └── services/        # Validaciones y transacciones de Hibernate
├── data/
│   ├── config/          # Datasource, SessionFactory, esquema e importador CSV
│   ├── dao/             # DAOs JDBC (candidaturas y empresas)
│   └── repositories/    # Repositorios Hibernate
└── presentation/
    ├── ViewManager.java # Navegación y carga de FXML
    └── controllers/     # Controladores JavaFX
```

Los archivos FXML, el CSS y los recursos gráficos están en `src/main/resources/com/cesur/valciro/`. La configuración de Hibernate está en `src/main/resources/hibernate.cfg.xml`.

---

## Pruebas

El proyecto no incluye pruebas automatizadas en esta entrega.

---

## Datos de prueba

- CSV inicial: [`candidaturas.csv`](candidaturas.csv).
- Esquema SQL: [`src/main/resources/schema.sql`](src/main/resources/schema.sql).
- Datos de ejemplo alternativos: [`src/main/resources/data.sql`](src/main/resources/data.sql).

---

## Versión 1.0 — Archivos + CLI

Se conserva en la etiqueta `v1.0`. Trabaja sobre un archivo CSV cuyo nombre se guarda en `config.txt`, con este formato por línea:

```text
id;titulo;estado;empresa;fechaPostulacion
```

```bash
git checkout v1.0
mvn clean package
java -cp target/classes com.cesur.valciro.Run listar
java -cp target/classes com.cesur.valciro.Run listar --estado pendiente --empresa Indra
java -cp target/classes com.cesur.valciro.Run añadir --titulo "Dev Java" --empresa "Indra" --estado pendiente --fecha 02/03/2026
java -cp target/classes com.cesur.valciro.Run ver 13
java -cp target/classes com.cesur.valciro.Run borrar 13
java -cp target/classes com.cesur.valciro.Run importar candidaturas.csv
```

Los estados admitidos son `pendiente`, `entrevista`, `rechazado` y `aceptado`.

---

## Prototipo y manual de estilo

El prototipo interactivo de Figma y el manual de estilo se entregaron junto con la versión 1.0. El enlace público de solo lectura se encuentra en la entrega del aula.

---

## Contribuciones

| Miembro | v1.0 | v2.0 | v3.0 |
|---|---|---|---|
| **Ciro Álvarez Garrido** | Persistencia CSV en Repository, conversión de entidades a CSV, listar/añadir/ver en Service, generación de ID y controladores de ver/borrar/importar. Prototipo Figma. | Diseño visual JavaFX, vistas FXML y revisión de la interfaz. | Hibernate, estadísticas, entrevistas y contactos (HU14–HU16). |
| **Valentin Leyton Golla** | Entidad y enum, Config y su Repository, Repository/Service/Controller restantes, refactorización, Javadoc y README. | Capa JDBC (DAOs y conexión), importación del CSV a MySQL y documentación. | Notas con fecha (HU17), unificación visual y documentación. |

El detalle de las aportaciones está disponible en el historial de commits del repositorio.
