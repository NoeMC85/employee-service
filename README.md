
# Microservicio de gestión de empleados
Java 17 / Spring Boot 2.7.18 / MySQL 8.

# Ejecución local (Docker)
Copia el archivo `.env.example` a `.env`, establece las cuatro contraseñas (las contraseñas de la API deben tener al menos 12 caracteres) y ejecuta `docker compose up --build -d`. Puedes verificar el estado con `docker compose logs -f api` y consultando http://localhost:8080/actuator/health. Para detener el servicio, utiliza `docker compose down` (los datos se conservan); si usas `docker compose down -v`, los datos se eliminarán.

# Compilación y pruebas
Con JDK 17 y Maven 3.9, ejecuta `mvn clean verify`. El informe de JaCoCo se genera en `target/site/jacoco/index.html`. Para ejecutarlo sin Docker, prepara una base de datos MySQL y un usuario, configura las variables `DB_URL`, `DB_USER`, `DB_PASSWORD`, `READER_PASSWORD` y `ADMIN_PASSWORD`, y luego ejecuta `mvn spring-boot:run`.

# API
Swagger: http://localhost:8080/swagger-ui.html (requiere credenciales de administrador). Importa el archivo `postman/Employee.postman_collection.json`, configura `adminPassword` y ejecuta las peticiones en orden. Autenticación básica: el rol `reader` tiene acceso de lectura (GET); el rol `admin` tiene acceso de lectura y escritura. Las operaciones POST siempre devuelven un array, incluso cuando se trata de un solo objeto. El tamaño máximo por lote es de 100 registros y la operación es atómica. Las operaciones PUT fusionan los campos proporcionados; si se envía un valor `null` explícito, se borra el campo opcional correspondiente, pero la operación será rechazada si el campo es obligatorio. No se permiten campos desconocidos (incluyendo `age` y `createdAt`). La edad (`age`) se calcula en UTC y no se persiste en la base de datos. La fecha de nacimiento debe seguir el formato `dd-MM-yyyy`. Los valores permitidos para el sexo son: `MALE`, `FEMALE`, `OTHER` y `UNSPECIFIED`. La operación DELETE realiza un borrado físico. La búsqueda coincide con el nombre, sin distinguir entre mayúsculas y minúsculas. La consulta de listado (GET) admite parámetros opcionales para la página (índice basado en cero) y el tamaño (de 1 a 100); si no se especifican parámetros, se devuelven todos los empleados. Códigos de estado: 200, 201, 204, 400, 401, 403, 404, 409, 503, 500. En caso de escrituras concurrentes, se utiliza bloqueo optimista (optimistic locking). 

# DevSecOps
Jenkins requiere Maven3, JDK17, Docker y la clave secreta nvd-api-key configurados. La canalización compila/prueba, escanea las dependencias y crea la imagen; no se asume ningún destino de despliegue. Spring Boot 2.7 es una versión anterior: el escaneo puede fallar debido a vulnerabilidades conocidas; no lo suprima sin revisarlo. La autenticación básica es solo para pruebas locales de API sin navegador; en producción se requiere HTTPS, proveedor de identidad externo, evaluación CSRF del navegador, administrador de secretos, limitación de velocidad, límites de tamaño de solicitud, privilegio mínimo de base de datos y paginación limitada. Docker vincula la API a la interfaz loopback. No se necesita un disyuntor distribuido para este CRUD independiente. El pool de la base de datos está limitado; hay sondas de estado disponibles. Flyway usa la cuenta de base de datos de la aplicación para esta demostración; en producción, se requieren credenciales de migración separadas.

# Flujo de Git
Crear la rama `develop` a partir de `main`; `feature/employee-api` a partir de `develop`; confirmar los cambios pequeños, enviarlos y abrir una solicitud de extracción a `develop`. Publicar la rama en `main` después de la revisión. No confirmar el archivo `.env`.

# Estado de verificación
Código fuente generado, pero no compilado ni ejecutado en el entorno de desarrollo (Maven y MySQL no disponibles). Se proporcionan pruebas unitarias; se recomienda realizar pruebas de integración con MySQL y de seguridad HTTP. No se garantiza la cobertura ni la ausencia de vulnerabilidades.