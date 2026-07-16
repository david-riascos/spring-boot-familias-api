# 👨‍👩‍👧 Familias API

API REST construida con **Spring Boot 4.1** para gestionar progenitores y descendientes, con arquitectura en capas, relaciones de base de datos, validaciones, manejo centralizado de errores y una suite de tests (unitarios + integración).

Este proyecto es mi primer desarrollo end-to-end en Spring Boot, construido como puente entre mi experiencia previa en PHP/Laravel y mi transición hacia Java/backend enterprise. Cada decisión de diseño aquí documentada nace de aplicar los pilares de la Programación Orientada a Objetos (herencia, composición, abstracción, polimorfismo) a un contexto real de framework.

## 📐 Arquitectura en capas

```
Cliente HTTP
     │
     ▼
┌─────────────┐
│ Controller  │  Recibe peticiones HTTP, valida entrada, delega al Service
└─────────────┘
     │
     ▼
┌─────────────┐
│  Service    │  Lógica de negocio: reglas, validaciones de dominio, orquestación
└─────────────┘
     │
     ▼
┌─────────────┐
│ Repository  │  Acceso a datos (interfaces JpaRepository, sin SQL manual)
└─────────────┘
     │
     ▼
┌─────────────┐
│  Entity/DB  │  Entidades JPA mapeadas a tablas reales
└─────────────┘
```

**Por qué en capas:** cada capa tiene una única responsabilidad y no conoce los detalles internos de las demás. El `Controller` no sabe cómo se guarda un dato en base de datos; el `Service` no sabe si la petición vino de HTTP, una cola de mensajes o una consola. Esto permite cambiar una capa (por ejemplo, migrar de H2 a PostgreSQL) sin tocar las demás.

```
src/main/java/com/davidriascos/familias_api/
├── model/                  # Entidades JPA
│   ├── Persona.java            (@MappedSuperclass, clase base abstracta)
│   ├── Progenitores.java       (@Entity, extiende Persona)
│   └── Descendientes.java      (@Entity, extiende Persona, relación @ManyToOne)
├── dto/                     # Objetos de entrada validados
│   ├── ProgenitorRequest.java
│   └── DescendienteRequest.java
├── repository/              # Interfaces de acceso a datos
│   ├── ProgenitoresRepository.java
│   └── DescendientesRepository.java
├── service/                 # Lógica de negocio
│   └── FamiliaService.java
├── controller/               # Endpoints REST
│   └── FamiliaController.java
└── custom/exception/         # Excepciones de dominio + manejo global
    ├── ProgenitorNoEncontradoException.java
    ├── DescendienteNoEncontradoException.java
    └── GlobalExceptionHandler.java
```

## 🧬 Herencia aplicada al modelo de datos

`Persona` es una clase abstracta (`@MappedSuperclass`) que concentra los atributos comunes a cualquier persona del dominio (nombre, apellidos, id):

```java
@MappedSuperclass
public abstract class Persona {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;
    protected String primerNombre;
    protected String segundoNombre;
    protected String primerApellido;
    protected String segundoApellido;
}
```

`Progenitores` y `Descendientes` **extienden** `Persona` (relación "es un"): ambos son personas, y heredan sus campos sin duplicar código. Cada uno se convierte en su propia tabla real gracias a `@Entity`, mientras que `Persona` nunca genera una tabla propia — solo aporta la estructura común, exactamente como una clase abstracta normal de Java aporta comportamiento a sus subclases sin poder instanciarse directamente.

## 🧩 Composición: descendientes y sus padres

Un `Descendiente` no **es** sus padres — **tiene** padres. Por eso la relación entre `Descendientes` y `Progenitores` no es herencia, es **composición**, modelada con `@ManyToOne`:

```java
@ManyToOne
@JoinColumn(name = "padre_id")
private Progenitores padre;

@ManyToOne
@JoinColumn(name = "madre_id")
private Progenitores madre;
```

Hibernate traduce esto automáticamente en columnas de clave foránea (`padre_id`, `madre_id`) con integridad referencial real en la base de datos — sin una sola línea de SQL escrita a mano. Los apellidos del descendiente se calculan a partir de sus padres en el momento de la creación:

```java
super(primerNombre, segundoNombre, padre.getPrimerApellido(), madre.getSegundoApellido());
```

## 💉 Inyección de dependencias

Cada capa recibe lo que necesita a través de su **constructor**, en vez de crear sus propias dependencias con `new`:

```java
@Service
public class FamiliaService {
    private final ProgenitoresRepository progenitoresRepository;
    private final DescendientesRepository descendientesRepository;

    public FamiliaService(ProgenitoresRepository progenitoresRepository,
                           DescendientesRepository descendientesRepository) {
        this.progenitoresRepository = progenitoresRepository;
        this.descendientesRepository = descendientesRepository;
    }
}
```

Spring construye automáticamente `ProgenitoresRepository` y `DescendientesRepository` (aunque son solo interfaces, sin implementación escrita por mí) y los entrega listos al `Service`. Esto es lo que permite, por ejemplo, reemplazar un repositorio real por uno simulado (`@Mock`) en los tests sin cambiar ni una línea de `FamiliaService`.

## 🎭 Abstracción: interfaces como contrato

```java
public interface ProgenitoresRepository extends JpaRepository<Progenitores, Long> {
}
```

Esta interfaz no tiene ningún método implementado, y aun así `FamiliaService` ya puede llamar `save()`, `findById()`, `findAll()`, `delete()`. Spring Data JPA genera la implementación real en tiempo de ejecución a partir del contrato. El resto del código nunca necesita saber cómo se ejecuta la consulta SQL por debajo — solo confía en que el contrato se cumple.

## ⚠️ Excepciones personalizadas

Las excepciones de dominio (`ProgenitorNoEncontradoException`, `DescendienteNoEncontradoException`) extienden `RuntimeException` (*unchecked*) en vez de `Exception` (*checked*), porque representan errores de lógica de negocio — no condiciones externas que deban forzar `try-catch` en cada capa que las atraviesa:

```java
public class ProgenitorNoEncontradoException extends RuntimeException {
    public ProgenitorNoEncontradoException(Long id) {
        super("Progenitor con ID: " + id + ", No encontrado");
    }
}
```

Un `@RestControllerAdvice` centraliza el manejo de todas las excepciones de la aplicación, en vez de repetir `try-catch` en cada método del controlador:

```java
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {
    @ExceptionHandler(ProgenitorNoEncontradoException.class)
    public ResponseEntity<String> handleProgenitorNoEncontrado(ProgenitorNoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }
}
```

> **Nota sobre Spring Boot 4:** el `@Order(Ordered.HIGHEST_PRECEDENCE)` es necesario porque, a partir de esta versión, Spring Boot activa por defecto un manejador interno de errores (`ProblemDetail`, RFC 9457) que intercepta excepciones comunes como `MethodArgumentNotValidException` antes que los manejadores personalizados, a menos que se les dé prioridad explícita.

## 🚀 Tecnologías

- Java 17 · Spring Boot 4.1 (Spring Framework 7)
- Spring Web MVC, Spring Data JPA, Bean Validation
- Base de datos H2 (en memoria)
- Maven
- JUnit 5, Mockito, MockMvc

## ▶️ Cómo ejecutar

```bash
./mvnw spring-boot:run
```

La aplicación queda disponible en `http://localhost:8080`.

**Consola H2** (inspección de la base de datos en desarrollo):
```
http://localhost:8080/h2-console
```
| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:mem:familiasdb` |
| Usuario | `sa` |
| Contraseña | *(vacío)* |

> ⚠️ La base de datos es en memoria: se reinicia (y pierde todos los datos) cada vez que se detiene la aplicación.

## 📡 Endpoints

### Progenitores

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/familias/progenitores` | Crea un progenitor |
| `GET` | `/api/familias/progenitores` | Lista todos los progenitores |
| `GET` | `/api/familias/progenitores/{id}` | Busca un progenitor por id |
| `PUT` | `/api/familias/progenitores/{id}` | Actualiza un progenitor |
| `DELETE` | `/api/familias/progenitores/{id}` | Elimina un progenitor |

### Descendientes

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/familias/descendientes` | Agrega un hijo a progenitores existentes |
| `GET` | `/api/familias/descendientes` | Lista todos los descendientes |
| `GET` | `/api/familias/descendientes/{id}` | Busca un descendiente por id |
| `PUT` | `/api/familias/descendientes/{id}` | Actualiza un descendiente |
| `DELETE` | `/api/familias/descendientes/{id}` | Elimina un descendiente |

**Ejemplo de creación (Progenitor):**
```json
POST /api/familias/progenitores
{
    "primerNombre": "Carlos",
    "segundoNombre": "Andres",
    "primerApellido": "Garcia",
    "segundoApellido": "Perez"
}
```

**Ejemplo de creación (Descendiente):**
```json
POST /api/familias/descendientes
{
    "padreId": 1,
    "madreId": 2,
    "nombreHijo": "Juan",
    "segundoNombreHijo": "David",
    "fechaNacimiento": "2015-03-20"
}
```

## ✅ Validaciones

Bean Validation (`@NotBlank`, `@NotNull`, `@Past`) sobre los DTOs de entrada. Una petición inválida responde `400 Bad Request` con el detalle por campo:

```json
{
    "primerNombre": "El primer nombre es obligatorio"
}
```

## ⚠️ Manejo de errores

| Situación | Código HTTP |
|---|---|
| Progenitor no encontrado | `404` |
| Descendiente no encontrado | `404` |
| Validación fallida | `400` |

## 🧪 Testing

### Tests unitarios (`FamiliaServiceTest`)

Prueban `FamiliaService` de forma aislada, simulando los repositorios con Mockito (`@Mock`, `@InjectMocks`). No tocan base de datos real — rápidos y enfocados en lógica de negocio pura: creación, búsqueda, actualización, eliminación, y validación de excepciones cuando un id no existe.

### Tests de integración (`FamiliaControllerIntegrationTest`)

Levantan el contexto completo de Spring (`@SpringBootTest` + `@AutoConfigureMockMvc`) y simulan peticiones HTTP reales con `MockMvc`, incluyendo un flujo completo: crear padre → crear madre → crear hijo → verificar que los apellidos se heredaron correctamente.

**Ejecutar todos los tests:**
```bash
./mvnw test
```

## 🗺️ Próximos pasos

- [ ] Migrar de H2 en memoria a PostgreSQL con persistencia real
- [ ] Paginación en los endpoints de listado
- [ ] Documentación interactiva con OpenAPI/Swagger
- [ ] Autenticación y autorización

## 👤 Autor

**David Riascos**
Desarrollador Full Stack (PHP/Laravel) en transición hacia Java/Spring Boot y prácticas DevOps.
📍 Cali, Colombia