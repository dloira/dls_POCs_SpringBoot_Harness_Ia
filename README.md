# springboot-api-rest

API REST de ejemplo con **Spring Boot 4** y **Java 21**. Gestiona **autores** y **libros** guardados en memoria y carga datos de ejemplo al arrancar.

El proyecto combina dos ideas de organización del código:

1. **Vertical slicing** (organizar por funcionalidad): el código se agrupa en carpetas `author/` y `book/`, una por cada parte del negocio.
2. **Arquitectura hexagonal** (puertos y adaptadores): dentro de cada slice, el código se separa en tres capas que dependen solo hacia dentro.

Esta guía explica ambas ideas paso a paso, pensada para que cualquier persona que empieza pueda entenderla y aplicarla.

## Índice

1. [Conceptos base](#1-conceptos-base)
2. [Vertical slicing: organizar por funcionalidad](#2-vertical-slicing-organizar-por-funcionalidad)
3. [Cómo conviven los slices con la hexagonal](#3-cómo-conviven-los-slices-con-la-hexagonal)
4. [Mapa del proyecto](#4-mapa-del-proyecto)
5. [Paso a paso dentro de un slice](#5-paso-a-paso-dentro-de-un-slice)
6. [Comunicación entre slices](#6-comunicación-entre-slices)
7. [Reglas automáticas con ArchUnit](#7-reglas-automáticas-con-archunit)
8. [Recorrido de una petición HTTP](#8-recorrido-de-una-petición-http)
9. [Cómo añadir una entidad o un slice nuevo](#9-cómo-añadir-una-entidad-o-un-slice-nuevo)
10. [Cómo cambiar el almacenamiento](#10-cómo-cambiar-el-almacenamiento)
11. [Errores típicos de quien empieza](#11-errores-típicos-de-quien-empieza)
12. [Ejecutar la aplicación y los tests](#12-ejecutar-la-aplicación-y-los-tests)
13. [Endpoints](#13-endpoints)
14. [Referencias](#14-referencias)

---

## 1. Conceptos base

### 1.1 Arquitectura hexagonal

Una aplicación tiene una **lógica de negocio** (las reglas: "un libro necesita un autor existente", "no se puede borrar un autor con libros") y **cosas externas** que la rodean: una API HTTP, una base de datos, un servicio externo…

La arquitectura hexagonal dice: **la lógica de negocio no debe depender de las cosas externas**. Las cosas externas se conectan a la lógica a través de **puertos** (interfaces) y **adaptadores** (implementaciones concretas). El dibujo de un hexágono es solo una metáfora: el número de lados no significa nada.

### 1.2 Vertical slicing

Es una forma de **agrupar el código por funcionalidad** en lugar de por tipo técnico. Cada funcionalidad (o entidad de negocio) es un **slice** o "rebanada vertical" que contiene todo lo necesario para hacer su trabajo.

### 1.3 Glosario

| Término | Qué significa | Ejemplo en este proyecto |
|---------|---------------|--------------------------|
| **Slice** | Carpeta que agrupa una funcionalidad completa. | `author/`, `book/` |
| **Dominio** | Modelos y reglas de negocio puras. No usa Spring ni HTTP. | `Book`, `Author` |
| **Caso de uso** | Una acción que el sistema sabe hacer. | "crear un libro", "listar autores" |
| **Puerto de entrada** (*driving port*) | Interfaz que expone los casos de uso. La usa quien *llama* a la aplicación. | `BookQueryUseCase`, `BookCommandUseCase` |
| **Puerto de salida** (*driven port*) | Interfaz que la aplicación *necesita* del exterior. | `BookRepositoryPort`, `AuthorExistencePort` |
| **Servicio de aplicación** | Clase que implementa los casos de uso usando puertos de salida. | `BookService` |
| **Adaptador de entrada** | Traduce algo externo (HTTP) en una llamada a un puerto de entrada. | `BookController` |
| **Adaptador de salida** | Implementa un puerto de salida con una tecnología concreta. | `InMemoryBookRepositoryAdapter` |
| **Bootstrap** | Paquete que arranca la aplicación y conecta los slices entre sí. | `DummyDataLoader`, `bootstrap/integration/` |
| **DTO** | Objeto que solo transporta datos por la frontera HTTP. | `BookRequest`, `BookResponse` |
| **ArchUnit** | Librería que comprueba reglas de arquitectura como tests. | `ArchitectureTest` |

---

## 2. Vertical slicing: organizar por funcionalidad

### 2.1 El problema de organizar por capa técnica

Una forma muy habitual de organizar un proyecto es por **tipo de clase**:

```
controllers/   AuthorController, BookController
services/      AuthorService, BookService
repositories/  AuthorRepository, BookRepository
models/        Author, Book
```

Parece ordenado, pero tiene un problema: para trabajar en **libros** tienes que abrir cuatro carpetas distintas, y es fácil que una parte de la funcionalidad de libros acabe mezclada con la de autores sin que nadie lo note. Con el tiempo, cualquier clase puede llamar a cualquier otra.

### 2.2 La alternativa: un slice por funcionalidad

```
author/    todo lo relacionado con autores
book/      todo lo relacionado con libros
```

Ahora, si quieres trabajar en libros, todo lo que necesitas está en `book/`. Y los límites entre funcionalidades se vuelven **explícitos**: si `book` quiere algo de `author`, tiene que pedirlo por un camino concreto (ver [sección 6](#6-comunicación-entre-slices)).

Esto es lo que se llama **vertical slicing**: cada slice "corta en vertical" la aplicación, de arriba (HTTP) a abajo (base de datos), y solo ocupa una funcionalidad.

```
 Organización por capas (horizontal)       Organización por slices (vertical)

 ┌──────────────────────────────┐          ┌─────────┬─────────┬─────────┐
 │  controllers                 │          │         │         │         │
 ├──────────────────────────────┤          │ author  │  book   │ shared  │
 │  services                    │          │         │         │         │
 ├──────────────────────────────┤          │  web    │  web    │         │
 │  repositories                │          │  logic  │  logic  │         │
 ├──────────────────────────────┤          │  data   │  data   │         │
 │  models                      │          │         │         │         │
 └──────────────────────────────┘          └─────────┴─────────┴─────────┘
```

### 2.3 Ventajas e inconvenientes

| Ventajas | Inconvenientes |
|----------|----------------|
| Trabajar en una funcionalidad es tocar una sola carpeta. | Hay más carpetas y más interfaces entre funcionalidades. |
| Los límites entre partes del negocio son visibles. | Con proyectos muy pequeños puede parecer demasiada estructura. |
| Es más fácil borrar o extraer una funcionalidad entera. | Hay que decidir bien dónde van las cosas compartidas. |

---

## 3. Cómo conviven los slices con la hexagonal

Cada slice **es una pequeña arquitectura hexagonal completa**. Los slices se colocan uno al lado del otro (vertical slicing) y dentro de cada uno se aplican las capas (hexagonal):

```
                     ┌───────────────── author ─────────────────┐   ┌────────────────── book ──────────────────┐
                     │                                           │   │                                         │
  HTTP ─► web  ────► │  port/in ─► application ─► port/out       │   │  port/in ─► application ─► port/out     │ ◄── HTTP
                     │                  │                        │   │                  │                      │
                     │               domain                      │   │               domain                    │
                     │                                           │   │                                         │
                     └───────────────────────────────────────────┘   └─────────────────────────────────────────┘
                              ▲                                                        ▲
                              └──────────── bootstrap (conecta slices) ────────────────┘
```

En resumen:

- **Slices (vertical)**: `author`, `book`. Cada uno es una funcionalidad de negocio.
- **Capas (hexagonal)**: dentro de cada slice, `domain` → `application` → `infrastructure`, con las dependencias apuntando hacia dentro.
- **Compartido**: `shared` contiene lo que todos usan (excepciones de negocio y el manejador global de errores).
- **Bootstrap**: el único paquete que conoce a todos los slices. Arranca la aplicación, carga datos de ejemplo y crea los adaptadores que conectan un slice con otro.

Dos reglas combinadas:

1. **Dentro de un slice**: las capas dependen solo hacia dentro (hexagonal).
2. **Entre slices**: un slice solo puede usar a otro a través de su **puerto de entrada** (`port/in`). Nunca usa sus servicios, repositorios o modelos internos (vertical slicing).

---

## 4. Mapa del proyecto

```
src/main/java/com/tti/springboot/webapp/springboot_api_rest/
│
├── SpringbootApiRestApplication.java       ← punto de entrada (main)
│
├── shared/                                 ← lo compartido por todos los slices
│   ├── domain/exception/
│   │   ├── ResourceNotFoundException.java       (algo no existe → 404)
│   │   └── BusinessRuleViolationException.java  (regla de negocio → 409)
│   └── infrastructure/web/
│       └── GlobalExceptionHandler.java          (convierte excepciones en respuestas HTTP)
│
├── author/                                 ← SLICE: autores
│   ├── domain/
│   │   └── Author.java
│   ├── application/
│   │   ├── port/in/        AuthorQueryUseCase, AuthorCommandUseCase, AuthorCommand
│   │   ├── port/out/       AuthorRepositoryPort, BookReferencePort
│   │   └── AuthorService.java
│   └── infrastructure/
│       ├── web/            AuthorController, dto/AuthorRequest, dto/AuthorResponse
│       ├── persistence/    InMemoryAuthorRepositoryAdapter
│       └── config/         AuthorConfig (crea AuthorService)
│
├── book/                                   ← SLICE: libros
│   ├── domain/
│   │   └── Book.java
│   ├── application/
│   │   ├── port/in/        BookQueryUseCase, BookCommandUseCase, BookCommand
│   │   ├── port/out/       BookRepositoryPort, AuthorExistencePort
│   │   └── BookService.java
│   └── infrastructure/
│       ├── web/            BookController, dto/BookRequest, dto/BookResponse
│       ├── persistence/    InMemoryBookRepositoryAdapter
│       └── config/         BookConfig (crea BookService)
│
└── bootstrap/                              ← conecta slices y arranca datos
    ├── DummyDataLoader.java                     (datos de ejemplo al arrancar)
    └── integration/
        ├── AuthorExistenceAdapter.java          (book → author)
        └── BookReferenceAdapter.java            (author → book)
```

Y los tests siguen la misma estructura:

```
src/test/java/.../springboot_api_rest/
├── ArchitectureTest.java                   ← reglas de arquitectura (ArchUnit)
├── ApiIntegrationTest.java                 ← prueba completa con HTTP
├── author/application/AuthorServiceTest.java
├── author/infrastructure/persistence/InMemoryAuthorRepositoryAdapterTest.java
├── author/infrastructure/web/AuthorControllerTest.java
├── book/application/BookServiceTest.java
├── book/infrastructure/persistence/InMemoryBookRepositoryAdapterTest.java
├── book/infrastructure/web/BookControllerTest.java
└── bootstrap/DummyDataLoaderTest.java
```

---

## 5. Paso a paso dentro de un slice

Vamos a construir un slice de dentro hacia fuera. Los ejemplos son del slice `book`; el slice `author` sigue exactamente el mismo patrón.

### Paso 1 · Dominio (`book/domain/`)

**Qué incluye**: `Book.java`, el modelo del negocio.

**Reglas**

- Solo Java puro. Nada de `@Entity`, `@RestController` ni anotaciones de Spring.
- No sabe nada de HTTP, JSON ni bases de datos.
- Las excepciones (en `shared/domain/exception/`) describen *qué* ha pasado, no *cómo* se muestra.

```java
public record Book(Long id, String title, String isbn, int publicationYear, BigDecimal price, Long authorId) {
    public Book withId(Long newId) {
        return new Book(newId, title, isbn, publicationYear, price, authorId);
    }
}
```

### Paso 2 · Puertos de entrada (`book/application/port/in/`)

**Qué incluye**: lo que el slice *sabe hacer*, en forma de interfaces.

| Fichero | Para qué sirve |
|---------|----------------|
| `BookQueryUseCase.java` | Consultas: `findAll`, `findById`, `findByAuthorId`. |
| `BookCommandUseCase.java` | Comandos que modifican: `create`, `update`, `delete`. |
| `BookCommand.java` | Datos para crear o actualizar un libro. |

Separamos **consultas** (leer) de **comandos** (escribir). Es el principio **I** de SOLID (*Interface Segregation*): cada cliente solo ve lo que necesita.

```java
public interface BookQueryUseCase {
    List<Book> findAll();
    Book findById(Long id);
    List<Book> findByAuthorId(Long authorId);
}
```

### Paso 3 · Puertos de salida (`book/application/port/out/`)

**Qué incluye**: lo que el slice *necesita del exterior*, expresado como interfaces.

| Fichero | Para qué sirve |
|---------|----------------|
| `BookRepositoryPort.java` | Guardar y leer libros. Lo implementa un adaptador de persistencia. |
| `AuthorExistencePort.java` | Saber si un autor existe. **No es un repositorio de autores**: es una necesidad del slice `book`, y la implementación vive fuera del slice (ver [sección 6](#6-comunicación-entre-slices)). |

Los nombres salen de lo que *necesita el negocio*, no de la tecnología. `BookRepositoryPort` es correcto; `JpaBookRepository` no lo sería aquí.

### Paso 4 · Servicio de aplicación (`book/application/BookService.java`)

**Qué hace**: implementa los puertos de entrada usando **solo puertos de salida**. Aquí viven las reglas de negocio.

```java
public class BookService implements BookQueryUseCase, BookCommandUseCase {

    private final BookRepositoryPort bookRepository;
    private final AuthorExistencePort authors;

    public BookService(BookRepositoryPort bookRepository, AuthorExistencePort authors) {
        this.bookRepository = bookRepository;
        this.authors = authors;
    }

    @Override
    public Book create(BookCommand command) {
        ensureAuthorExists(command.authorId());
        return bookRepository.save(toBook(null, command));
    }
    // ...
}
```

**Reglas**

- Recibe los puertos **por el constructor**.
- No tiene anotaciones de Spring. Se registra como bean en `BookConfig`, y así se puede probar con objetos Java normales.

### Paso 5 · Adaptadores de entrada (`book/infrastructure/web/`)

**Qué incluye**: `BookController`, `dto/BookRequest`, `dto/BookResponse`.

**Qué debe hacer un controlador**

1. Recibir la petición HTTP.
2. Convertir el DTO de entrada en un comando (`request.toCommand()`).
3. Llamar a **un caso de uso** (interfaz de `port/in`).
4. Convertir el resultado en DTO de salida y devolverlo.

**Lo que NO debe hacer**: reglas de negocio ni acceso a datos. Si un controlador tiene un `if` de negocio, esa regla debería estar en el servicio.

Los DTOs existen para que la API pueda cambiar (renombrar un campo, por ejemplo) sin tocar el dominio.

```java
@PostMapping
public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
    BookResponse created = BookResponse.from(commandUseCase.create(request.toCommand()));
    return ResponseEntity
            .created(ServletUriComponentsBuilder.fromCurrentRequest()
                    .path("/{id}").buildAndExpand(created.id()).toUri())
            .body(created);
}
```

### Paso 6 · Adaptadores de salida (`book/infrastructure/persistence/`)

**Qué incluye**: `InMemoryBookRepositoryAdapter`, que implementa `BookRepositoryPort` guardando en un `Map`.

Si mañana usamos una base de datos, escribimos otro adaptador que implemente el mismo puerto (ver [sección 10](#10-cómo-cambiar-el-almacenamiento)) **sin tocar el servicio**.

### Paso 7 · Configuración del slice (`book/infrastructure/config/`)

**Qué incluye**: `BookConfig`, que crea `BookService` y le entrega sus puertos de salida.

```java
@Configuration
public class BookConfig {

    @Bean
    BookService bookService(BookRepositoryPort bookRepository, AuthorExistencePort authors) {
        return new BookService(bookRepository, authors);
    }
}
```

Cada slice tiene su propia configuración. Así, añadir un slice nuevo no obliga a tocar un fichero común.

---

## 6. Comunicación entre slices

Este es el punto donde el vertical slicing exige más disciplina. El caso concreto del proyecto:

- Crear un **libro** necesita comprobar que su **autor** existe.
- Borrar un **autor** necesita comprobar que no tiene **libros**.

Ninguno de los dos slices puede importar los servicios o repositorios del otro. La solución tiene tres piezas:

```
   book                                     bootstrap/integration                     author
┌──────────────────────┐                  ┌────────────────────────┐              ┌──────────────────────┐
│ BookService          │ usa              │                        │ usa          │                      │
│   └─► AuthorExistence│ ◄── implementa ──│ AuthorExistenceAdapter │ ───────────► │ port/in              │
│       Port (port/out)│                  │                        │  (port/in)   │  AuthorQueryUseCase  │
└──────────────────────┘                  └────────────────────────┘              └──────────────────────┘

   author                                   bootstrap/integration                     book
┌──────────────────────┐                  ┌────────────────────────┐              ┌──────────────────────┐
│ AuthorService        │ usa              │                        │ usa          │                      │
│   └─► BookReference  │ ◄── implementa ──│ BookReferenceAdapter   │ ───────────► │ port/in              │
│       Port (port/out)│                  │                        │  (port/in)   │  BookQueryUseCase    │
└──────────────────────┘                  └────────────────────────┘              └──────────────────────┘
```

1. **Cada slice declara su propio puerto de salida** con lo que necesita (`AuthorExistencePort` en `book`, `BookReferencePort` en `author`). El puerto usa palabras del negocio propio, no del otro slice.
2. **Un adaptador en `bootstrap/integration`** implementa ese puerto usando el **puerto de entrada** del otro slice.
3. **`bootstrap` es el único paquete autorizado** a conocer ambos slices. Es el "pegamento".

### 6.1 ¿Por qué el adaptador vive en `bootstrap` y no en un slice?

Porque si `book` implementara un puerto de `author`, `book` tendría que importar código de `author`. Poniendo el adaptador en `bootstrap`, ningún slice depende del otro: solo `bootstrap` los une.

### 6.2 ¿Por qué `@Lazy` en `BookReferenceAdapter`?

Hay una dependencia circular en la creación de objetos:

```
AuthorService ─► BookReferenceAdapter ─► BookService ─► AuthorExistenceAdapter ─► AuthorService
```

Spring no puede crear objetos que dependen unos de otros en círculo cuando las dependencias van por constructor. Marcar una dependencia con `@Lazy` le dice a Spring que la cree cuando se use por primera vez, y el ciclo se rompe.

### 6.3 Checklist: "necesito datos de otro slice"

1. ¿Lo necesito solo para **tomar una decisión** (¿existe?, ¿tiene libros?)? → Crea un puerto de salida pequeño en tu slice.
2. Implementa ese puerto con un adaptador en `bootstrap/integration/` que llame al **puerto de entrada** del otro slice.
3. ¿Necesitas **muchos datos** del otro slice? Pide solo lo imprescindible y piensa si esos datos pertenecen realmente a tu slice.
4. **Nunca** importes un servicio, un repositorio o un modelo interno de otro slice.

---

## 7. Reglas automáticas con ArchUnit

Las reglas de arquitectura están escritas en `ArchitectureTest.java`. Se ejecutan como tests normales: si alguien rompe una regla, **el build falla**. Así la arquitectura no depende de que cada persona se acuerde de ella.

### 7.1 Reglas hexagonales

| Regla | Qué garantiza |
|-------|---------------|
| `domain_no_depende_de_capas_externas` | Los modelos no dependen de application, infrastructure, bootstrap ni Spring. |
| `application_no_depende_de_infraestructura` | Los casos de uso no dependen de adaptadores ni de Spring. |
| `shared_no_depende_de_los_slices` | Lo compartido no conoce a ningún slice concreto. |

### 7.2 Reglas de slices

| Regla | Qué garantiza |
|-------|---------------|
| `author_solo_usa_book_por_su_puerto_de_entrada` | `author` solo toca clases de `book` que estén en `port/in`. |
| `book_solo_usa_author_por_su_puerto_de_entrada` | `book` solo toca clases de `author` que estén en `port/in`. |
| `slices_no_dependen_de_bootstrap` | Los slices no conocen el paquete que los conecta. |

### 7.3 Ejemplo de violación

Si en `BookService` escribes:

```java
import com.tti.springboot.webapp.springboot_api_rest.author.application.AuthorService;
```

…el test `author_solo_usa_book_por_su_puerto_de_entrada` (o su simétrico) falla con un mensaje que indica la clase y la línea. La solución correcta es usar `AuthorExistencePort`, como hace el proyecto.

---

## 8. Recorrido de una petición HTTP

Esta sección sigue qué pasa desde que el cliente envía una petición hasta que recibe la respuesta.

### 8.1 Vista rápida

```
Cliente
  │  GET /api/v1/books/1
  ▼
Tomcat ──► DispatcherServlet (Spring MVC)
  │  ¿qué método atiende esta URL?
  ▼
book/infrastructure/web/BookController.findById()        ← adaptador de entrada
  │  queryUseCase.findById(1)                              (interfaz de book/application/port/in)
  ▼
book/application/BookService.findById()                   ← lógica del slice
  │  bookRepository.findById(1)                            (interfaz de book/application/port/out)
  ▼
book/infrastructure/persistence/InMemoryBookRepositoryAdapter.findById()  ← adaptador de salida
  │  map.get(1)
  ▼
Map en memoria
  │  (la respuesta sube por el mismo camino, convertida en cada capa)
  ▼
BookResponse → JSON → 200 OK → Cliente
```

### 8.2 Ejemplo A · Lectura correcta: `GET /api/v1/books/1`

| # | Quién | Qué ocurre |
|---|-------|------------|
| 1 | Cliente | Envía `GET http://localhost:8080/api/v1/books/1`. |
| 2 | Tomcat | Recibe la conexión HTTP y entrega la petición a Spring MVC. |
| 3 | `DispatcherServlet` | Punto de entrada único de Spring MVC. Busca qué método tiene `@GetMapping("/{id}")` bajo `/api/v1/books` y encuentra `BookController.findById`. |
| 4 | Spring MVC | `@PathVariable Long id` convierte el texto `"1"` en `1L`. Si no fuera un número, respondería 400 automáticamente. |
| 5 | `BookController` | Llama a `queryUseCase.findById(1)`. Solo conoce la interfaz `BookQueryUseCase`. |
| 6 | Inyección de dependencias | En ejecución, esa interfaz apunta al bean `BookService` creado en `BookConfig`. |
| 7 | `BookService` | Llama a `bookRepository.findById(1)`. Solo conoce la interfaz `BookRepositoryPort`. |
| 8 | `InMemoryBookRepositoryAdapter` | Busca en el mapa y devuelve un `Optional<Book>`. |
| 9 | `BookService` | Si está vacío, lanza `ResourceNotFoundException` (ver Ejemplo C). Si no, devuelve el `Book`. |
| 10 | `BookController` | Convierte el `Book` en `BookResponse.from(...)`. El dominio nunca sale hacia fuera; sale el DTO. |
| 11 | Jackson | Serializa el `BookResponse` a JSON. |
| 12 | `DispatcherServlet` → Cliente | Respuesta `200 OK`, `Content-Type: application/json`. |

### 8.3 Ejemplo B · Escritura con datos inválidos: `POST /api/v1/books`

| # | Quién | Qué ocurre |
|---|-------|------------|
| 1 | Cliente | Envía `POST /api/v1/books` con `title` vacío y `publicationYear` 1000. |
| 2 | `DispatcherServlet` | Encuentra `BookController.create()` (`@PostMapping`). |
| 3 | Jackson | Convierte el JSON en un `BookRequest`. |
| 4 | Bean Validation | Antes de entrar al método, `@Valid` comprueba `@NotBlank`, `@Min(1450)`… |
| 5 | Spring MVC | Hay errores: lanza `MethodArgumentNotValidException`. **`create()` nunca se ejecuta**. |
| 6 | `GlobalExceptionHandler` (`shared`) | Lo captura y construye un `ProblemDetail` 400 con un mapa `errors`. |
| 7 | Cliente | Recibe: |

```json
{
  "detail": "Validation failed",
  "status": 400,
  "title": "Bad Request",
  "errors": {
    "title": "no debe estar vacío",
    "publicationYear": "debe ser mayor que o igual a 1450",
    "isbn": "no debe estar vacío",
    "authorId": "no debe ser nulo"
  }
}
```

> **Idea clave**: la validación de formato ocurre en la capa web, antes del negocio. Por eso el servicio no comprueba si `title` está vacío.

### 8.4 Ejemplo C · Recurso inexistente: `GET /api/v1/books/999`

1. `BookController.findById(999)` llama a `BookService.findById(999)`.
2. `BookService` pide `bookRepository.findById(999)`, que devuelve vacío.
3. `BookService` lanza `ResourceNotFoundException` (del paquete `shared`, sin nada de HTTP).
4. La excepción sube hasta el `DispatcherServlet`.
5. `GlobalExceptionHandler` la intercepta y responde **404** con `{"detail":"Book with id 999 not found",...}`.

> **Idea clave**: el negocio lanza excepciones con significado de negocio; **es la capa web la que decide el código HTTP**.

### 8.5 Ejemplo D · Regla entre slices: `DELETE /api/v1/authors/1`

El autor 1 tiene libros. Aquí se ve la comunicación entre slices:

1. `AuthorController.delete(1)` llama a `AuthorService.delete(1)` (slice `author`).
2. `AuthorService` comprueba que el autor existe.
3. `AuthorService` pregunta a su puerto `BookReferencePort.hasBooks(1)`. **No conoce el slice `book`**.
4. La implementación de ese puerto es `BookReferenceAdapter` (en `bootstrap/integration`). Este adaptador llama al puerto de entrada `BookQueryUseCase.findByAuthorId(1)`.
5. `BookService` (slice `book`) consulta sus libros y devuelve una lista no vacía, así que `hasBooks` vale `true`.
6. `AuthorService` lanza `BusinessRuleViolationException` y no llega a borrar nada.
7. `GlobalExceptionHandler` responde **409 Conflict**.

---

## 9. Cómo añadir una entidad o un slice nuevo

### 9.1 Añadir una entidad a un slice existente

Ejemplo: añadir `Review` (reseña) dentro de `book/`. Siempre de dentro hacia fuera:

1. `book/domain/Review.java` (record Java puro).
2. `book/application/port/out/ReviewRepositoryPort.java`.
3. `book/application/port/in/ReviewQueryUseCase.java` y `ReviewCommandUseCase.java`, más su comando.
4. `book/application/ReviewService.java` que implemente los puertos de entrada.
5. `book/infrastructure/persistence/InMemoryReviewRepositoryAdapter.java`.
6. Un `@Bean` en `BookConfig` para `ReviewService`.
7. DTOs y `ReviewController` en `book/infrastructure/web/`.
8. Tests en las mismas carpetas (servicio, adaptador y `@WebMvcTest`).

### 9.2 Añadir un slice nuevo

Ejemplo: `publisher/` (editoriales).

1. Crea la carpeta `publisher/` con `domain/`, `application/` (`port/in`, `port/out`) e `infrastructure/` (`web`, `persistence`, `config`).
2. Implementa el slice igual que `book/`.
3. Si necesita datos de otro slice, sigue la [sección 6](#6-comunicación-entre-slices): puerto propio + adaptador en `bootstrap/integration`.
4. Si algún slice necesita datos de `publisher`, haz lo mismo en sentido contrario.
5. Añade el slice a las reglas de `ArchitectureTest` (ver [sección 7](#7-reglas-automáticas-con-archunit)).
6. Ejecuta `./mvnw verify`.

---

## 10. Cómo cambiar el almacenamiento

Queremos usar una base de datos en lugar de memoria, solo para `book`:

1. Crea `book/infrastructure/persistence/JpaBookRepositoryAdapter.java`, que implemente `BookRepositoryPort` con Spring Data JPA.
2. Quita `@Repository` de `InMemoryBookRepositoryAdapter` (o elimínalo) para que no haya dos implementaciones del mismo puerto.
3. `BookService` no cambia: sigue recibiendo un `BookRepositoryPort`.
4. Los tests de servicio (con mocks) no cambian. Los del adaptador JPA se escriben aparte.

Esto es el principio **D** de SOLID (*Dependency Inversion*): los servicios dependen de la abstracción, no del detalle.

---

## 11. Errores típicos de quien empieza

| Error | Por qué está mal | Qué hacer |
|-------|------------------|-----------|
| Un servicio usa un repositorio de otro slice. | Rompe el aislamiento: `book` pasa a depender de la base de datos de `author`. | Puerto propio + adaptador en `bootstrap/integration`. |
| Un controlador tiene `if` de negocio. | La regla queda pegada a HTTP y no se puede reutilizar ni testear fácilmente. | Mover la regla al servicio. |
| El dominio importa `org.springframework.*`. | El negocio queda atado al framework. | Lanzar excepciones de `shared/domain` y dejar las anotaciones en `infrastructure`. |
| Devolver la entidad de dominio directamente en el JSON. | Cualquier cambio interno rompe la API. | Usar un DTO de respuesta. |
| Añadir un `@Service` a una clase de `application`. | La lógica deja de ser independiente de Spring. | Crear el bean en `*Config`. |
| Ignorar un test de ArchUnit "porque es molesto". | La arquitectura se degrada poco a poco. | Corregir el código o, si la regla no encaja, discutirla en equipo y cambiarla de forma explícita. |

---

## 12. Ejecutar la aplicación y los tests

```bash
# Arrancar la API (http://localhost:8080)
./mvnw spring-boot:run

# Ejecutar todos los tests (incluidas las reglas de arquitectura) y comprobar la cobertura
./mvnw verify
```

- Para desactivar los datos de ejemplo: `app.dummy-data.enabled=false` en `application.properties`.
- El informe de cobertura se genera en `target/site/jacoco/index.html`.
- El build falla si la cobertura de líneas baja del **80 %** (propiedad `jacoco.line.minimum` del `pom.xml`).
- El build falla si se rompe alguna regla de `ArchitectureTest`.

---

## 13. Endpoints

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/v1/authors` | Lista autores |
| GET | `/api/v1/authors/{id}` | Obtiene un autor |
| POST | `/api/v1/authors` | Crea un autor |
| PUT | `/api/v1/authors/{id}` | Actualiza un autor |
| DELETE | `/api/v1/authors/{id}` | Borra un autor (409 si tiene libros) |
| GET | `/api/v1/books` | Lista libros; admite `?authorId=` |
| GET | `/api/v1/books/{id}` | Obtiene un libro |
| POST | `/api/v1/books` | Crea un libro (el autor debe existir) |
| PUT | `/api/v1/books/{id}` | Actualiza un libro |
| DELETE | `/api/v1/books/{id}` | Borra un libro |

Los errores se devuelven como `application/problem+json` (RFC 9457):

| Código | Cuándo |
|--------|--------|
| 400 | Datos inválidos en el cuerpo (validación) |
| 404 | El recurso no existe (también si el autor indicado al crear un libro no existe) |
| 409 | Se incumple una regla de negocio (p. ej., borrar un autor con libros) |

> **Nota de diseño**: cuando el autor indicado al crear un libro no existe, devolvemos **404** por simplicidad. En proyectos reales suele preferirse **422** (entidad no procesable) o **400**. Cambiarlo es sencillo: basta con ajustar el `GlobalExceptionHandler`.

---

## 14. Referencias

### Vertical slicing
- **Jimmy Bogard**, *Vertical Slice Architecture*: <https://www.jimmybogard.com/vertical-slice-architecture/>
- **Derek Comartin**, *Vertical Slice Architecture*: <https://www.youtube.com/@CodeOpinion> (serie de vídeos sobre slices y arquitectura)

### Arquitectura hexagonal
- **Alistair Cockburn**, creador del patrón (2005). *Hexagonal Architecture*: <https://alistair.cockburn.us/hexagonal-architecture/>
- **Wikipedia** (en inglés): <https://en.wikipedia.org/wiki/Hexagonal_architecture_(software)>
- **Herberto Graça**, *The Explicit Architecture*: compara hexagonal, cebolla y Clean Architecture: <https://herbertograca.com/2017/11/16/explicit-architecture-01-ddd-hexagonal-onion-clean-cqrs-how-i-put-it-all-together/>
- **Robert C. Martin (Uncle Bob)**, *The Clean Architecture*, con la regla de dependencias: <https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html>

### Reglas de arquitectura como tests
- **ArchUnit**, documentación oficial: <https://www.archunit.org/>
- **ArchUnit**, guía de usuario: <https://www.archunit.org/userguide/html/000_Index.html>

### Principios SOLID
- Wikipedia: <https://en.wikipedia.org/wiki/SOLID>

### Spring
- Spring Boot, documentación de referencia: <https://docs.spring.io/spring-boot/reference/>
- Spring MVC (web REST): <https://docs.spring.io/spring-framework/reference/web/webmvc.html>
- Spring Boot, testing: <https://docs.spring.io/spring-boot/reference/testing/>
- Validación de beans (Jakarta Bean Validation): <https://jakarta.ee/specifications/bean-validation/>

### HTTP y herramientas
- RFC 9457, *Problem Details for HTTP APIs*: <https://www.rfc-editor.org/rfc/rfc9457>
- JaCoCo, cobertura de código: <https://www.jacoco.org/jacoco/trunk/doc/>
