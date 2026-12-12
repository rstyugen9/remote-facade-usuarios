# Patrón Remote Facade: cliente de un sistema distribuido de usuarios

## 1. Problema y caso de uso

Un sistema de usuarios está repartido en varios servicios internos de grano fino:
**cuentas** (nombre, correo), **preferencias** (idioma, tema) y **actividad** (últimos accesos).
Si el cliente los llamara uno por uno tendría que conocer cada servicio y su ubicación, y cada
paso sería un viaje por la red (lento y propenso a fallos).

**Caso de uso:** un cliente consulta el perfil completo de un usuario y registra usuarios nuevos.
Todo ocurre localmente: la red, la latencia y los fallos se simulan con un componente de prueba
(`CanalRemotoSimulado`). No hay red real, credenciales ni dependencias externas.

## 2. Patrón aplicado: Remote Facade

Una **Remote Facade** es una interfaz remota sencilla, de **grano grueso**, delante de un conjunto de
servicios de grano fino. Cada operación expresa una acción de negocio completa y la fachada
coordina internamente varias llamadas.

| Rol del patrón | Clase |
|---|---|
| Interfaz remota (Remote Facade) | `fachada/FachadaUsuarios` |
| Implementación de la fachada | `fachada/FachadaUsuariosImpl` |
| Servicios internos de grano fino | `servicios/ServicioCuentas`, `ServicioPreferencias`, `ServicioActividad` (+ implementaciones `...EnMemoria`) |
| Cliente | `cliente/ClienteUsuarios` (solo conoce `FachadaUsuarios`) |
| DTO de grano grueso | `dto/PerfilCompletoDto`, `SolicitudRegistroDto`, `ResultadoRegistroDto` |
| Red simulada (componente de prueba) | `simulacion/CanalRemotoSimulado` |

Operaciones de la fachada:

- `consultarPerfilCompleto(id)`: coordina **tres** servicios (cuentas, preferencias, actividad) y devuelve un único `PerfilCompletoDto`.
- `registrarUsuario(solicitud)`: coordina **dos** servicios (cuentas y preferencias) como una sola operación.

La fachada **solo coordina y adapta**; las reglas de negocio siguen en los servicios.

### Cómo maneja la fachada los fallos y demoras

| Situación | Manejo | Escenario |
|---|---|---|
| Fallo transitorio de comunicación | 1 reintento y la respuesta sale completa | 2 |
| Servicio no crítico lento (supera 250 ms) | Se corta la espera, se reintenta una vez y se responde **parcial** con avisos | 3 |
| Servicio crítico (cuentas) caído | Error claro `FachadaNoDisponibleException` y no se llama a los demás servicios | 4 |
| Error de negocio (usuario inexistente) | Se propaga sin reintentos; no es un fallo de red | 5 |
| Fallo a mitad de un registro | **Compensación**: se elimina la cuenta creada para no dejar datos a medias | 7 |
| Crear cuenta (no idempotente) | **Sin reintentos** para no duplicar cuentas | 6 y 7 |

## 3. Desacoplamiento que aporta la fachada

- **De ubicación:** el cliente solo usa `FachadaUsuarios`; no sabe dónde están los servicios ni cuántos hay.
- **De detalle interno:** se pueden dividir, fusionar o mover servicios sin cambiar el cliente.
- **De comunicación:** una llamada del cliente sustituye a varias; en la demostración, 1 llamada del cliente
  equivale a 3 internas.
- **De errores:** el cliente recibe errores comprensibles (`FachadaNoDisponibleException`), no detalles de cada servicio.
- **Punto único de política:** tiempos máximos, reintentos y compensaciones están en un solo lugar.

## 4. Riesgos que siguen existiendo

**Red**
- La red no es fiable: la latencia, los cortes y los tiempos agotados siguen ocurriendo; la fachada los gestiona, no los elimina.
- Tras un tiempo agotado no se sabe si el servicio llegó a ejecutar la operación (estado incierto), por eso hay compensación y no se reintenta la creación.
- Las llamadas internas son secuenciales: la latencia total se suma (ver los 588 ms del escenario 3). Se podría paralelizar.
- Entre cliente y fachada también hay red real en un sistema verdadero; aquí no se simula ese tramo.

**Disponibilidad**
- La fachada es un **punto único de fallo y posible cuello de botella**: si cae, el cliente no accede a nada.
- La respuesta parcial mejora la disponibilidad, pero el cliente debe saber interpretar `completo` y `avisos`.
- Si cuentas cae, la fachada no puede responder aunque otros servicios estén vivos.

**Seguridad**
- La fachada es un punto de entrada concentrado: necesita autenticación, autorización, validación de entradas y límites de uso. Este ejercicio **no** implementa nada de eso.
- Los DTO de grano grueso pueden enviar más datos de los necesarios; hay que revisarlos (ver el patrón DTO).
- El tráfico entre fachada y servicios debería ir cifrado y autenticado; la simulación local no lo representa.
- Los mensajes de error no deben filtrar detalles internos (aquí se ocultan en `FachadaNoDisponibleException`).

**Diseño**
- Riesgo de que la fachada crezca y se vuelva un "objeto dios" con lógica de negocio; debe mantenerse delgada.

## 5. Estructura de carpetas

```
remote-facade-usuarios/
├── README.md
├── .gitignore
├── src/main/java/com/ejemplo/fachada/
│   ├── Principal.java                  (ensambla y ejecuta los 7 escenarios)
│   ├── cliente/ClienteUsuarios.java
│   ├── fachada/FachadaUsuarios.java, FachadaUsuariosImpl.java
│   ├── dto/PerfilCompletoDto.java, SolicitudRegistroDto.java, ResultadoRegistroDto.java
│   ├── excepciones/ (4 excepciones)
│   ├── servicios/ (3 interfaces + 3 implementaciones en memoria + 2 records)
│   └── simulacion/CanalRemotoSimulado.java
└── docs/
    ├── flujo_agentico.md
    ├── infografia_patron.png
    └── uml/diagrama_clases.svg, diagrama_secuencia.svg
```

## 6. Requisitos

- JDK 17 o superior (probado con JDK 21). Sin dependencias externas.
- Git (para clonar).

## 7. Cómo ejecutar

Desde la raíz del repositorio:

**Linux / macOS**
```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -Dstdout.encoding=UTF-8 -cp out com.ejemplo.fachada.Principal
```

**Windows (PowerShell)**
```powershell
mkdir out -Force
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -Dstdout.encoding=UTF-8 -cp out com.ejemplo.fachada.Principal
```

La demostración tarda unos 2 segundos (incluye esperas simuladas). Cada escenario imprime
`[Verificación] ... CORRECTO`; si alguna falla, el programa termina con código 1.

### Salida esperada (resumen)

```
=== Escenario 1: consulta normal ===
   >> Llamadas del cliente: 1 | llamadas internas coordinadas por la fachada: 3
=== Escenario 3: demora excesiva en un servicio no crítico ===
   [Fachada] Fallo en 'consultar actividad' (El servicio de actividad no respondió en 250 ms). Reintento 1 de 1.
          Completo : no (respuesta parcial)
          AVISO    : Actividad reciente no disponible por el momento.
=== Escenario 7: fallo a mitad del registro ===
   [Fachada] Compensación: se elimina la cuenta 4 para no dejar un registro a medias.
RESULTADO: todas las verificaciones fueron correctas.
```

## 8. UML y documentación

- `docs/uml/diagrama_clases.svg`: roles del patrón.
- `docs/uml/diagrama_secuencia.svg`: consulta de perfil completo.
- `docs/flujo_agentico.md`: flujo de trabajo asistido por IA.
- `docs/infografia_patron.png`: infografía del patrón.
