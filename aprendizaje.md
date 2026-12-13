# Aprendizaje — Mini Tasks

## Sesión 3 — `GET /v1/tasks/{id}` con TDD

### Preparación (antes del ciclo)
- `Task` y `TaskTest` estaban declaradas en el paquete `com.example.battleship.domain`
  dentro de la carpeta `minitask/`: se movieron a `minitask.domain`.
- `application.yaml` activaba Flyway pero faltaba la dependencia y la migración.
  Se añadió `spring-boot-starter-flyway` y `V1__create_tasks_table.sql`.
- `createsAndListsTasksInV1` fallaba (esperaba 1 tarea y había 2) porque los datos de V1
  viven en memoria en el controlador y el contexto de Spring se comparte entre tests.
  Se añadió `@DirtiesContext(AFTER_EACH_TEST_METHOD)` para que cada test sea independiente.

### Ciclo 1 — tarea existente
- **Rojo:** `getsExistingTaskByIdInV1` → `Status expected:<200> but was:<404>`.
  No existía ningún `@GetMapping("/{id}")` en `TaskControllerV1`.
- **Cambio:** método `get(@PathVariable Long id)` que busca en la lista en memoria
  (en esta fase devolvía `null` si no la encontraba: lo mínimo para el verde).
- **Verde:** 4/4 tests.

### Ciclo 2 — id inexistente → 404
- **Rojo:** `returns404ForUnknownTaskInV1` → `Status expected:<404> but was:<200>`.
  Devolver `null` desde un `@RestController` produce un 200 con cuerpo vacío.
- **Cambio:** `orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, ...))`.
- **Verde:** 5/5 tests.

## Sesión 4 — `TaskService` y normalización del título

### Preparación
- Se crearon `TaskRepository extends JpaRepository<Task, Long>` y `TaskService`
  (crear, buscar por id, listar). El servicio inicial guardaba `dto.title()` tal cual.

### Ciclo — el título se guarda sin espacios en los extremos
- **Rojo:** `createStripsTitleEdges` (repositorio mock; `save` devuelve su argumento) →
  `expected: "Repasar Spring Boot" but was: "  Repasar Spring Boot  "`.
- **Cambio:** `new Task(dto.title().strip())` en `TaskService.create`.
- **Verde:** 6/6 tests.

### Casos añadidos después
- `createKeepsInnerSpacesAndStartsNotCompleted`: conserva `"Repasar Spring Boot"` y
  `completed = false`. Pasó a la primera (comprueba que `strip()` no toca los espacios interiores).
- `findByIdReturnsExistingTask`, `findByIdThrowsWhenTaskDoesNotExist`,
  `findAllReturnsRepositoryTasks`: cubren la consulta y el listado del servicio.
  Pasaron a la primera porque esos métodos ya estaban escritos: no son evidencia de rojo.

## Estado al cierre
- Último test verde: **10/10** (`./mvnw test`).
- Nota: en la entidad `Task` el estado se llama `completed` (test semilla de la sesión 2);
  en `SimpleTask` (V1/V2) se llama `done`.

## Declaración de uso de IA
Lo usé para revisar el proyecto y corregir los errores de configuración.
