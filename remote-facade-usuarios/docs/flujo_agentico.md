# Flujo agéntico de trabajo

## Objetivo
Implementar en Java el patrón Remote Facade para un cliente que consulta un sistema distribuido de
usuarios (simulado localmente), con manejo documentado de fallos y demoras, y documentarlo con README,
UML en SVG e infografía.

## Entradas
- Enunciado del caso de uso, criterios de aceptación Remote Facade y entregables obligatorios.
- Infografía Remote Facade de referencia (adjunta a la actividad).
- Restricciones: Java sin dependencias externas, sin red real ni credenciales; nombres, variables y
  mensajes en español; UML solo en SVG dentro de `docs/uml/`.

## Pasos
1. Se entregó el enunciado al asistente (Claude) y se le pidió generar el repositorio completo.
2. El asistente definió los roles: interfaz `FachadaUsuarios`, implementación, tres servicios internos,
   cliente, DTO y un `CanalRemotoSimulado` para latencia y fallos.
3. Escribió el código, incluidas la política de fallos (reintentos, tiempo máximo, respuesta parcial,
   compensación) y `Principal` con 7 escenarios que se verifican solos.
4. Compiló y ejecutó el programa (JDK 21): las 7 verificaciones fueron correctas.
5. Generó README, este documento y los diagramas UML en SVG (validados como XML).
6. Generó la infografía `docs/infografia_patron.png` con Python y Pillow y la revisó visualmente.
7. El equipo revisa, ajusta y hace suyos los entregables antes de entregar.

## Agentes y herramientas
- Claude (asistente de IA): código, documentación, SVG e infografía.
- JDK 21: compilación y ejecución.
- Python + Pillow: dibujo de la infografía.
- Git: control de versiones y entrega por URL.

## Archivos generados
- `src/main/java/com/ejemplo/fachada/**` (código Java)
- `README.md`, `.gitignore`
- `docs/flujo_agentico.md`
- `docs/uml/diagrama_clases.svg`, `docs/uml/diagrama_secuencia.svg`
- `docs/infografia_patron.png` (generada con IA; a revisar por el equipo)

## Validación humana
Completar con nombre y fecha de quien valida cada punto:

- [ ] Se compiló y ejecutó el programa en un equipo del equipo y la salida coincide con el README.
- [ ] `ClienteUsuarios` solo importa la interfaz `FachadaUsuarios`, DTO y excepciones (no servicios ni canales).
- [ ] La fachada no contiene reglas de negocio, solo coordinación y manejo de fallos.
- [ ] Se entiende por qué la creación de cuenta no se reintenta y por qué existe la compensación.
- [ ] Los diagramas UML coinciden con el código y los SVG se ven bien en un navegador.
- [ ] La infografía coincide con lo implementado y se diferencia de la de referencia.
- [ ] La sección de riesgos del README (red, disponibilidad, seguridad) fue leída y discutida.
- [ ] Todos los integrantes pueden explicar el patrón y el código.

Correcciones hechas por el equipo tras la revisión: _(anotar aquí, o "ninguna")_.
