# Cómo crear un API REST con Spring Boot y PostgreSQL

Este README explica cómo crear un API RESTful en Java usando Spring Boot, conectando a una base de datos PostgreSQL (en Docker) y mostrando cómo manejar respuestas personalizadas con códigos de estado HTTP.

## 1. Requisitos previos
- Java 17+ (o compatible con tu Spring Boot)
- Maven
- Docker

## 2. Levantar PostgreSQL con Docker
Ejecuta en tu terminal:

```
docker run --name mi-postgres -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=practica_db -p 5432:5432 -d postgres:15
```

## 3. Estructura básica del proyecto

```
src/
    main/
        java/
            com/example/demo/
                DemoApplication.java
                Persona.java
                Mensaje.java
                PersonaRepository.java
                DemoService.java
                DemoController.java
        resources/
            application.properties
```

## 4. Configuración de la base de datos
En `src/main/resources/application.properties`:

```
spring.datasource.url=jdbc:postgresql://localhost:5432/practica_db
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

## 5. Dependencias en `pom.xml`
Asegúrate de tener:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

## 6. Crear una entidad JPA (ejemplo: Persona)

```java
@Entity
public class Persona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    private String email;
    // getters y setters
}
```

## 7. Crear una entidad en memoria (ejemplo: Mensaje)

```java
public class Mensaje {
    private String texto;
    // getters y setters
}
```

## 8. Crear un repositorio JPA

```java
public interface PersonaRepository extends JpaRepository<Persona, Long> {}
```

## 9. Crear la capa de servicio y el controlador REST

### DemoService (lógica de negocio)

```java
@Service
public class DemoService {
    @Autowired
    private PersonaRepository personaRepository;
    private List<Mensaje> mensajes = new CopyOnWriteArrayList<>();

    // Métodos para Persona
    public List<Persona> getAllPersonas() {
        return personaRepository.findAll();
    }

    public Persona savePersona(Persona persona) {
        return personaRepository.save(persona);
    }

    // Métodos para Mensaje
    public List<Mensaje> getAllMensajes() {
        return mensajes;
    }

    public Mensaje saveMensaje(Mensaje mensaje) {
        mensajes.add(mensaje);
        return mensaje;
    }
}
```

### DemoController (solo recibe peticiones y responde)

```java
@RestController
@RequestMapping("/api")
public class DemoController {
    @Autowired
    private DemoService demoService;

    // CRUD Persona
    @GetMapping("/personas")
    public ResponseEntity<List<Persona>> getAllPersonas() {
        List<Persona> personas = demoService.getAllPersonas();
        return ResponseEntity.ok(personas);
    }

    @PostMapping("/personas")
    public ResponseEntity<?> createPersona(@RequestBody Persona persona) {
        if (persona.getNombre() == null || persona.getEmail() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Nombre y email son obligatorios");
        }
        Persona saved = demoService.savePersona(persona);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // CRUD Mensaje (en memoria)
    @GetMapping("/mensajes")
    public ResponseEntity<List<Mensaje>> getAllMensajes() {
        return ResponseEntity.ok(demoService.getAllMensajes());
    }

    @PostMapping("/mensajes")
    public ResponseEntity<?> createMensaje(@RequestBody Mensaje mensaje) {
        if (mensaje.getTexto() == null || mensaje.getTexto().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("El texto del mensaje es obligatorio");
        }
        Mensaje saved = demoService.saveMensaje(mensaje);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
```

## 10. Personalizar respuestas HTTP

Para personalizar mensajes y códigos de estado, usa `ResponseEntity` y los enums de `HttpStatus` en el controlador:

```java
return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Mensaje personalizado");
```

## 11. Probar la API

Puedes usar Postman, curl o cualquier cliente HTTP:

- `GET /api/personas` — Lista personas
- `POST /api/personas` — Crea persona (JSON: `{ "nombre": "Juan", "email": "juan@mail.com" }`)
- `GET /api/mensajes` — Lista mensajes
- `POST /api/mensajes` — Crea mensaje (JSON: `{ "texto": "Hola mundo" }`)

## 12. Buenas prácticas
- Valida los datos de entrada y responde con mensajes claros y el status adecuado.
- Usa DTOs para separar entidades de la base de datos del modelo expuesto en la API (opcional para proyectos pequeños).
- Documenta tus endpoints y ejemplos de uso.
- Maneja excepciones globales con `@ControllerAdvice` para respuestas uniformes.

---

¡Listo! Así puedes crear y documentar un API REST profesional con Spring Boot y PostgreSQL, incluyendo manejo de respuestas personalizadas por HTTP status.
