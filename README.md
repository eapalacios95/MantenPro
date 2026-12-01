# MantenPro – Combustibles del Atlántico

Sistema de escritorio para la gestión de tickets de mantenimiento de equipos (bombas de combustible, compresores y generadores eléctricos) de las estaciones de servicio de Combustibles del Atlántico.

**Java SE 11+ · Swing (MDI) · SQLite con JDBC · Jackson · java.net.http.HttpClient · JUnit 5 · Maven**

---

## 1. Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 11 o superior (probado con 17 y 21) |
| Apache NetBeans | 17 o superior (trae Maven integrado) |
| Internet | Solo para descargar dependencias la primera vez y para el módulo de integración REST |

No hay que instalar SQLite: el controlador `sqlite-jdbc` trae el motor incluido.

## 2. Abrir y ejecutar en NetBeans

1. **File → Open Project…** y selecciona la carpeta `MantenPro` (NetBeans la reconoce como proyecto Maven por el `pom.xml`).
2. Clic derecho en el proyecto → **Clean and Build** (`Shift+F11`). La primera vez Maven descarga las dependencias.
3. **Run Project** (`F6`). La clase principal es `hn.uth.poo.mantenpro.app.MantenProApp`.
4. Para correr las pruebas: clic derecho → **Test** (`Alt+F6`).

La primera vez que se ejecuta se crea el archivo `mantenpro.db` en la carpeta del proyecto, con las tablas y 36 registros de ejemplo.
**Para volver a la base inicial**, cierra el programa y borra `mantenpro.db`.

### Desde la terminal (opcional)

```bash
mvn clean package          # compila, corre las pruebas y genera el JAR
java -jar target/mantenpro-1.0.0-jar-with-dependencies.jar
mvn test                   # solo pruebas
```

## 3. Estructura de paquetes

```
hn.uth.poo.mantenpro
├── app           MantenProApp (main)
├── modelo        Estacion, Direccion, Tecnico, Equipo (abstracta), BombaCombustible, Compresor,
│                 GeneradorElectrico, Mantenible (interfaz), Ticket, RegistroAtencion,
│                 EstadoTicket, Prioridad, TipoEquipo (enums), Validaciones
├── excepciones   MantenProException y sus hijas: ValidacionException, ReglaNegocioException,
│                 EntidadNoEncontradaException, DatosException, IntegracionException
├── conexion      ConexionSQLite (foreign_keys ON), InicializadorBD (ejecuta los scripts)
├── dao           Repositorio<T, ID>, TecnicoDAO, EstacionDAO, EquipoDAO, TicketDAO, ClimaDAO, PublicacionDAO
├── servicio      TecnicoServicio, EstacionServicio, EquipoServicio, TicketServicio,
│                 ClimaServicio, PublicacionServicio  ← reglas de negocio
├── controlador   Un controlador por módulo; convierte los datos del formulario y llama al servicio
├── vista         VentanaPrincipal (JDesktopPane) y un JInternalFrame por módulo
└── integracion   ClienteHttp, ClienteClima (Open-Meteo), ClientePublicacion (JSONPlaceholder), DTO JSON
```

Flujo: **vista → controlador → servicio → dao → SQLite**. La vista no contiene SQL.

## 4. Base de datos

- Script completo (creación + datos): `sql/mantenpro.sql`
- El programa usa las copias en `src/main/resources/db/schema.sql` y `datos.sql`.
- Tablas: `tecnico`, `estacion`, `equipo`, `ticket`, `registro_atencion`, más `consulta_clima` y `publicacion_informe` (historial de la integración REST).
- Todas las sentencias usan `PreparedStatement` y `try-with-resources`.
- Transacciones con `commit`/`rollback` en `TicketDAO.insertar` (ticket + estado del equipo) y `TicketDAO.cerrarTicket` (atención final + ticket CERRADO + equipo operativo).

## 5. Cálculo polimórfico del costo de revisión

Cada subclase sobrescribe `calcularCostoMantenimiento()`. Si el equipo tiene **más de 5,000 horas de uso** se aplica un recargo del 10 % (× 1.10).

| Equipo | Fórmula | Ejemplo |
|---|---|---|
| Bomba de combustible | 1,800 + 150 × mangueras | 4 mangueras → **Lps. 2,400.00** |
| Compresor | 2,500 + 500 si la presión es mayor de 150 PSI | 175 PSI, 5,400 h → (3,000) × 1.10 = **Lps. 3,300.00** |
| Generador eléctrico | 3,200 + 20 × kW | 100 kW → **Lps. 5,200.00** |

> El grupo puede ajustar estas fórmulas; solo hay que actualizar la subclase, las pruebas de `ModeloTest` y el informe.

## 6. Reglas de negocio (se validan en la capa de servicio)

1. Flujo `ABIERTO → EN_PROCESO → CERRADO`; un ticket CERRADO no cambia de estado.
2. Un técnico no puede tener más de 5 tickets EN_PROCESO.
3. Un ticket de prioridad ALTA deja el equipo fuera de servicio (y no se puede volver a marcar operativo hasta cerrar el ticket).
4. No se elimina una estación ni un equipo que tenga tickets abiertos.

## 7. Integración REST

| Función | Método | URL |
|---|---|---|
| Clima de la estación | GET | `https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}&current=temperature_2m,precipitation` |
| Publicar informe | POST | `https://jsonplaceholder.typicode.com/posts` → responde **201** |
| Actualizar informe | PUT | `https://jsonplaceholder.typicode.com/posts/{id}` → 200 |
| Eliminar informe | DELETE | `https://jsonplaceholder.typicode.com/posts/{id}` → 200 |

Se controlan: códigos distintos de 200/201, falta de Internet, tiempo de espera (10 s), JSON inválido y campos faltantes. Si algo falla, el módulo muestra el mensaje y el resto del sistema sigue funcionando.
JSONPlaceholder **no guarda** los datos: el POST siempre devuelve `id: 101`, y PUT/DELETE solo funcionan sobre los ids 1 a 100 (por eso el campo "ID remoto" viene en 1).

## 8. Pruebas (26 pruebas JUnit 5)

| Clase | Qué prueba |
|---|---|
| `ModeloTest` (10) | Costos de cada tipo, polimorfismo con `List<Mantenible>`, descripción < 10 caracteres, ABIERTO→CERRADO, reabrir cerrado, setters con validación, composición/agregación |
| `ReglasNegocioTest` (6) | Las 4 reglas, transacción de cierre, código repetido y filtros con streams, sobre una base SQLite temporal |
| `EquipoDAOTest` (3) | CRUD con base temporal, llave primaria y `PRAGMA foreign_keys` |
| `JsonTest` (3) | Conversión de JSON de ejemplo de Open-Meteo, campos faltantes/JSON inválido, informe de cierre |
| `ClienteHttpTest` (4) | 200, 404, 201 y sin conexión, usando un servidor HTTP local (sin Internet) |

## 9. Guion para la defensa (prueba de cada funcionalidad)

| # | Funcionalidad | Cómo demostrarla |
|---|---|---|
| 1 | MDI | Abrir Técnicos, Estaciones y Equipos (`Ctrl+1/2/3`); cerrar una y las otras siguen abiertas |
| 2 | Estaciones y técnicos | Crear, editar y eliminar una estación nueva. Intentar eliminar **EST-01** → se rechaza (tiene tickets abiertos) |
| 3 | Equipos | Registrar un equipo de cada tipo. Repetir el código **EQ-0001** → se rechaza |
| 4 | Crear ticket | Tickets → Nuevo ticket. Escribir "Falla" (5 letras) → se rechaza |
| 5 | Cambio de estado | Seleccionar TK-0002 (ABIERTO) → Cerrar ticket → se rechaza. Seleccionar TK-0003 (CERRADO) → Cambiar estado a ABIERTO → se rechaza |
| 6 | Costo y consultas | Comparar con calculadora la columna Costo de un equipo de cada tipo (tabla de la sección 5). Botón **Ver abiertos** |
| 7 | Clima | Integración REST → Clima, elegir estación → temperatura, precipitación y aviso de lluvia |
| 8 | Informe de cierre | Integración REST → Publicar informe → POST → se muestra **HTTP 201 Created** |
| Extra | Persistencia | Cerrar el programa, volver a abrirlo y mostrar que los cambios siguen ahí |
| Extra | Manejo de error | Desconectar el Wi-Fi y consultar el clima → mensaje claro, el sistema sigue funcionando |

## 10. Uso de Inteligencia Artificial

Este proyecto se desarrolló con apoyo de un asistente de IA (Claude, de Anthropic). Según la política de la asignatura, el grupo debe declararlo en los anexos del informe y cada integrante debe poder explicar y modificar en vivo la parte que le corresponde.

## 11. Documentación (`docs/`)

| Carpeta | Contenido |
|---|---|
| `docs/diagramas/` | Diagramas UML (casos de uso, clases, paquetes), arquitectura, entidad-relación y Gantt en PNG, con sus fuentes editables (`.dot` para Graphviz, `.py` para matplotlib). |
| `docs/capturas/` | Capturas del sistema usadas en el informe técnico. |

Para regenerar un diagrama Graphviz: `dot -Tpng docs/diagramas/clases.dot -o clases.png`.
