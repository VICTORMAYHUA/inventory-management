# Inventory Management

![CI](../../actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.1-005F0F)
![Tomcat](https://img.shields.io/badge/Apache%20Tomcat-10.1-F8DC75)

Aplicación web **monolítica** para gestionar un inventario: categorías, productos, alertas de stock bajo e inicio de sesión con roles.
Está construida con **arquitectura en capas**, **principios SOLID** y **nombres descriptivos**. Se empaqueta como **WAR** y se ejecuta sobre **Apache Tomcat 10.1**.

## Ejecutar con un solo comando

Requisito: tener **Docker Desktop** instalado y abierto.

```bash
docker compose up --build
```

Después abre **http://localhost:8080** e inicia sesión:

| Usuario | Contraseña | Puede |
|---|---|---|
| `admin` | `Admin12345` | Ver, crear, editar y eliminar |
| `consultor` | `Consultor12345` | Solo consultar |

> Estas contraseñas son solo para probar en tu computadora. Para cambiarlas, copia `.env.example` como `.env` y edita los valores antes de levantar los contenedores.

Para detener todo: `Ctrl + C`, y luego `docker compose down`. Si además quieres borrar los datos, usa `docker compose down -v`.

## Funcionalidades

- **Resumen**: total de productos y categorías, valor total del inventario y lista de productos con stock bajo.
- **Productos**: listado con búsqueda por nombre o SKU, filtro por categoría, paginación, detalle, creación, edición y eliminación.
- **Categorías**: listado con cantidad de productos, creación, edición y eliminación. Una categoría con productos no se puede eliminar.
- **Seguridad**: inicio de sesión con formulario, contraseñas cifradas con BCrypt, protección CSRF y dos roles (`ADMIN` y `VIEWER`).
- **Validaciones** en el formulario (campos obligatorios, rangos, formato de SKU) y reglas de negocio en el dominio (SKU único, stock no negativo).
- **Páginas de error** propias: 404, 500 y acceso denegado.

## Arquitectura en capas

```mermaid
flowchart TB
    Browser([Navegador]) --> Presentation
    subgraph Tomcat[Apache Tomcat 10.1 · ROOT.war]
        Presentation["Presentación<br/>Controllers · Forms · Thymeleaf"]
        Application["Aplicación<br/>Services · Commands · Views · Mappers"]
        Domain["Dominio<br/>Entidades con reglas · Excepciones"]
        Infrastructure["Infraestructura<br/>Repositorios JPA · Seguridad · Configuración"]
        Presentation --> Application
        Application --> Domain
        Application --> Infrastructure
        Infrastructure --> Domain
    end
    Infrastructure --> Database[(PostgreSQL)]
```

```
src/main/java/com/inventory
├── InventoryManagementApplication.java   → arranque con "mvn spring-boot:run"
├── ServletInitializer.java               → arranque dentro de Tomcat (WAR)
├── presentation
│   ├── controller   → reciben la petición web y devuelven una vista
│   ├── form         → objetos enlazados a los formularios HTML, con sus validaciones
│   └── advice       → páginas de error globales
├── application
│   ├── dto/command  → datos de entrada de los casos de uso (records inmutables)
│   ├── dto/view     → datos listos para mostrar en las plantillas
│   ├── mapper       → conversión entidad → vista
│   └── service      → interfaces de los casos de uso
│       └── implementation
├── domain
│   ├── model        → entidades JPA con sus reglas de negocio
│   └── exception    → excepciones de negocio
└── infrastructure
    ├── persistence    → repositorios Spring Data JPA
    ├── security       → carga de usuarios desde la base de datos
    └── configuration  → seguridad y datos iniciales

src/main/resources
├── templates
│   ├── fragments/layout.html   → encabezado, menú, mensajes y pie reutilizables
│   ├── dashboard.html, login.html
│   ├── categories/  products/  → listado, formulario y detalle
│   └── error/                  → 404, 500 y acceso denegado
├── static/css/application.css
├── application.yml             → H2 en memoria (local)
└── application-postgres.yml    → PostgreSQL (Docker)
```

### Reglas entre capas

- **Las plantillas nunca reciben entidades.** Siempre reciben un `ProductView` o `CategoryView`. Así no hay errores de carga perezosa y la vista no puede modificar datos por accidente.
- **Los controladores no tienen lógica de negocio.** Validan el formulario, llaman al servicio y deciden qué vista mostrar.
- **La capa de aplicación no conoce los formularios web.** Recibe *commands* (`SaveProductCommand`), así el mismo servicio podría usarse desde una API REST.
- **Las reglas de negocio viven en las entidades.** Por ejemplo, `Product.adjustStock()` impide stock negativo y `Product.isBelowMinimumStock()` define qué es "stock bajo".

## Cómo se aplica SOLID

| Principio | Dónde se ve |
|---|---|
| **S** — Responsabilidad única | Cada clase hace una sola cosa: `ProductForm` valida la entrada, `ProductMapper` convierte, `ProductCommandServiceImplementation` ejecuta el caso de uso y `GlobalExceptionHandler` arma las páginas de error. |
| **O** — Abierto/cerrado | Las excepciones heredan de `ResourceNotFoundException` o `BusinessRuleViolationException`. Una excepción nueva funciona sin tocar el manejador ni los controladores. |
| **L** — Sustitución de Liskov | Los controladores trabajan con interfaces de servicio; cualquier implementación (incluidos los dobles de prueba) se puede usar en su lugar. |
| **I** — Segregación de interfaces | Lectura y escritura están separadas: `ProductQueryService` / `ProductCommandService` y `CategoryQueryService` / `CategoryCommandService`. |
| **D** — Inversión de dependencias | Los controladores dependen de interfaces, no de implementaciones. Toda inyección es por constructor (`@RequiredArgsConstructor`). |

## Convenciones de nombres

- Ningún nombre de una letra ni abreviado: `categoryIdentifier`, `businessRuleViolation`, `availableCategory`, `saveInvocation`. Tampoco `T` en los genéricos (`PageView<ContentType>`).
- Las implementaciones terminan en `Implementation`, no en `Impl`.
- Las pruebas describen el comportamiento: `shouldNotDeleteCategoryThatHasProducts`.
- La única excepción es `id`, la columna clave de las entidades JPA, que es el estándar de JPA.

## Ejecutar sin Docker

Con Java 21 y Maven instalados, usa la base H2 en memoria:

```bash
# Linux / macOS
ADMIN_PASSWORD=Admin12345 VIEWER_PASSWORD=Consultor12345 mvn spring-boot:run

# Windows PowerShell
$env:ADMIN_PASSWORD="Admin12345"; $env:VIEWER_PASSWORD="Consultor12345"; mvn spring-boot:run
```

### Desplegar el WAR en un Tomcat que ya tengas instalado

```bash
mvn clean package
cp target/inventory-management.war $CATALINA_HOME/webapps/ROOT.war
```

Antes de iniciar Tomcat, define las variables de entorno `SPRING_PROFILES_ACTIVE=postgres`, `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `ADMIN_PASSWORD` y `VIEWER_PASSWORD`. Por ejemplo, en `$CATALINA_HOME/bin/setenv.sh`.

## Variables de entorno

| Variable | Por defecto en Docker | Descripción |
|---|---|---|
| `APPLICATION_PORT` | `8080` | Puerto de tu computadora donde se publica Tomcat |
| `DATABASE_USERNAME` / `DATABASE_PASSWORD` | `inventory` / `inventory` | Credenciales de PostgreSQL |
| `ADMIN_USERNAME` / `ADMIN_PASSWORD` | `admin` / `Admin12345` | Usuario administrador inicial |
| `VIEWER_USERNAME` / `VIEWER_PASSWORD` | `consultor` / `Consultor12345` | Usuario de solo lectura inicial |
| `LOAD_SAMPLE_INVENTORY` | `true` | Carga categorías y productos de ejemplo si la base está vacía |

## Pruebas

```bash
mvn verify
```

Son pruebas unitarias con JUnit 5, Mockito y AssertJ sobre los servicios y las reglas del dominio. GitHub Actions las ejecuta en cada push.

## Próximas mejoras sugeridas

- Migraciones con **Flyway** en lugar de `ddl-auto: update`.
- Historial de **movimientos de stock** (entradas y salidas con fecha y usuario).
- Pruebas de integración con **Testcontainers** y pruebas de controladores con `@WebMvcTest`.
- Exportar el inventario a Excel o PDF.
