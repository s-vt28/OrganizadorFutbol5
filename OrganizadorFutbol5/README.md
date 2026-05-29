# Organizador de Partidos de Fútbol 5

Sistema en Java con **interfaz gráfica Swing** (tema oscuro deportivo) para administrar
los partidos semanales de una comunidad de fútbol 5. Implementa el ciclo completo:
creación de partidos, gestión de lista de inscriptos, penalizaciones por infracciones,
armado tentativo de equipos visualizados sobre una cancha real, y calificaciones post-partido.

## Características de la UI

- **Vista por pestañas**: Comunidad / Partido / Equipos / Calificaciones / Infracciones
- **Cancha visual**: los dos equipos se muestran enfrentados sobre una cancha de fútbol
  5 dibujada, con jugadores posicionados en formación 1-2-2
- **Stepper del ciclo de vida** del partido: EN ARMADO → JUGADO → CONFIRMADO
- **Panel de notificaciones** en vivo con feed de eventos (jugadores desplazados,
  lista completa, partido creado, etc.)
- **Tema oscuro deportivo** con paleta personalizada y componentes Swing custom
- **Datos precargados**: 12 jugadores listos para usar al abrir la app

---

## 1. Cómo abrir el proyecto en Apache NetBeans

### Opción A — Abrir como proyecto Ant (recomendada)

1. Descomprimir `OrganizadorFutbol5.zip`.
2. En NetBeans: **File → Open Project...**
3. Seleccionar la carpeta `OrganizadorFutbol5/` y abrir.
4. Click derecho sobre el proyecto → **Run**.

> Si NetBeans pide regenerar archivos del proyecto, aceptar.

### Opción B — Ejecutar desde la consola con Ant

```bash
cd OrganizadorFutbol5
ant clean
ant run
```

### Opción C — Ejecutar sin Ant (sólo con `javac` y `java`)

```bash
cd OrganizadorFutbol5
mkdir -p build/classes
find src -name "*.java" > sources.txt
javac -d build/classes -encoding UTF-8 @sources.txt
java -Dfile.encoding=UTF-8 -cp build/classes com.futbol5.main.Main
```

**Requerimientos:** JDK 8 o superior.

---

## 2. Estructura del proyecto

```
OrganizadorFutbol5/
├── build.xml                       ← script Ant (build/run/jar/clean)
├── manifest.mf
├── README.md
├── nbproject/
│   ├── project.xml
│   └── project.properties
├── src/com/futbol5/
│   ├── enums/        ModoSuscripcion, FormaParticipacion, EstadoPartido, MotivoInfraccion
│   ├── exceptions/   PartidoException + 3 subclases específicas
│   ├── interfaces/   INotificador, IOrdenadorJugadores, ICriterioOrdenamiento, IAlgoritmoArmado
│   ├── model/        Jugador, Partido, Inscripcion, Equipo, Calificacion, Infraccion
│   ├── criterios/    CriterioPromedioHistorico, CriterioUltimoPartido
│   ├── algoritmos/   AlgoritmoParImpar, AlgoritmoAlternado
│   ├── servicios/    OrganizadorPartidos (facade), NotificadorConsola, OrdenadorJugadoresStandard
│   └── main/         Main (demo)
└── test/                           ← reservado para tests futuros
```

---

## 3. Puntos de entrada de cada caso de uso

Todos los casos de uso entran por la fachada **`OrganizadorPartidos`** (paquete `servicios`).
Esta es la clase que un administrador o un usuario común usaría.

| Caso de uso                                  | Método de entrada                                                |
|----------------------------------------------|------------------------------------------------------------------|
| Crear partido                                | `OrganizadorPartidos.crearPartido(LocalDateTime)`                |
| Agregar jugadores                            | `OrganizadorPartidos.agregarJugadorAPartidoActual(...)`          |
| Bajarse de un partido                        | `OrganizadorPartidos.bajarJugadorDePartidoActual(...)`           |
| Registrar ausencia                           | `OrganizadorPartidos.registrarAusencia(Jugador)`                 |
| Mover jugador de un equipo a otro            | `OrganizadorPartidos.moverJugadorDeEquipo(Jugador)`              |
| Generar equipos tentativos                   | `OrganizadorPartidos.generarEquipos(algoritmo, criterio)`        |
| Confirmar partido                            | `OrganizadorPartidos.marcarPartidoActualComoJugado()` + `confirmarPartidoActual()` |
| Agregar crítica y puntaje                    | `OrganizadorPartidos.calificarJugador(...)`                      |
| Sanción del administrador (alta infracción)  | `OrganizadorPartidos.sancionarJugador(Jugador)`                  |
| Quitar infracción                            | `OrganizadorPartidos.quitarInfraccion(Jugador, Infraccion)`      |
| Registrar jugador en la comunidad            | `OrganizadorPartidos.registrarJugador(Jugador)`                  |

---

## 4. Decisiones de diseño

### 4.1. Patrones aplicados

| Patrón                         | Dónde                                                  | Por qué                                                                                                          |
|--------------------------------|--------------------------------------------------------|------------------------------------------------------------------------------------------------------------------|
| **Strategy** (criterio orden)  | `ICriterioOrdenamiento` + 2 implementaciones           | La consigna pide poder agregar **nuevos criterios a futuro**. Cumple OCP.                                        |
| **Strategy** (armado equipos)  | `IAlgoritmoArmado` + 2 implementaciones                | La consigna pide poder agregar **nuevos algoritmos a futuro**. Cumple OCP.                                       |
| **Dependency Inversion**       | `INotificador`, `IOrdenadorJugadores`                  | La consigna pide **no desarrollar** sus implementaciones. `Partido` depende de las abstracciones.                |
| **Facade**                     | `OrganizadorPartidos`                                  | Punto único de entrada para los casos de uso, simplifica el acceso al modelo.                                    |
| **Clase de asociación**        | `Inscripcion` (Jugador ↔ Partido)                      | Centraliza la información específica de "este jugador en este partido": forma, momento de inscripción, ausencia. |
| **Excepciones del dominio**    | `PartidoException` + subclases                         | Errores de negocio distinguibles (lista completa, jugador penalizado, partido confirmado).                       |

### 4.2. Por qué `Inscripcion` y no atributos en `Jugador` o en `Partido`

Si la "forma" (estándar/solidario) se guardara en `Jugador`, no se podría tener al mismo
jugador con formas distintas en distintos partidos. Si se guardara en `Partido` como
mapa, se acoplaría el `Partido` a detalles internos del jugador. `Inscripcion` es la
solución natural y mantiene cada clase con una sola responsabilidad (**SRP**).

### 4.3. Regla "lista completa": 10 jugadores **totales**, no 10 estándar

Releyendo la consigna:

> *"El sistema no deja agregar más jugadores cuando la lista tiene 10 con la plaza asegurada (modo estándar). Un jugador puede agregarse al partido y desplazar de la lista al solidario."*

Si el cupo fuera "10 estándar", uno podría agregar 10 estándar + N solidarios sin
límite, lo cual rompe la idea de partido de 5 vs 5. Por eso interpreto:

- **Cupo máximo total = 10**.
- Si la lista llega a 10 y todos son estándar → no entra nadie más.
- Si la lista llega a 10 pero hay al menos un solidario → un nuevo estándar desplaza al
  solidario más antiguo. El nuevo NO puede ser solidario (la lista ya está llena).

### 4.4. Notificaciones

`Partido` recibe el `INotificador` por constructor (DIP). La consigna explícitamente
pide **no implementar** el envío real. Para la demo se incluye un `NotificadorConsola`
en el paquete `servicios`, pero está claramente marcado como "sólo para demo".

### 4.5. Ordenamiento de jugadores

`Partido.generarEquipos(...)` delega el ordenamiento en `IOrdenadorJugadores`. La
consigna explícitamente pide **no implementar el algoritmo de ordenamiento**, sólo
definir la interfaz. Para la demo se incluye un `OrdenadorJugadoresStandard` que usa
`Collections.sort`, también marcado como "sólo para demo".

### 4.6. Penalización (2 infracciones en últimos 10 partidos)

El método `Jugador.estaPenalizado(List<Partido> ultimos10)` se llama con la lista de
los últimos 10 partidos del sistema (no de un jugador particular). Esto es coherente
con la consigna y es el `OrganizadorPartidos` quien sabe cuáles son esos partidos.

Cada vez que se genera una infracción, `Partido` verifica si el jugador pasó a estar
penalizado y, si su inscripción actual era ESTANDAR, la convierte a SOLIDARIO
automáticamente.

---

## 5. Diagrama de clases (descripción textual)

```
                              ┌──────────────────────┐
                              │ OrganizadorPartidos  │
                              │----------------------│
                              │ - jugadores          │
                              │ - partidos           │
                              │ - partidoActual      │
                              │ - notificador        │
                              │ - ordenador          │
                              │----------------------│
                              │ + crearPartido()     │
                              │ + agregarJugador()   │
                              │ + bajarJugador()     │
                              │ + generarEquipos()   │
                              │ + confirmar()        │
                              │ + calificar()        │
                              │ + sancionar()        │
                              └──────────┬───────────┘
                                         │ * crea / coordina
                                         ▼
       ┌────────────┐         ┌─────────────────────┐         ┌───────────┐
       │ Jugador    │ * ────► │ Inscripcion         │ ◄──── * │ Partido   │
       │------------│         │---------------------│         │-----------│
       │ - nombre   │         │ - jugador           │         │ - fecha   │
       │ - email    │         │ - forma             │         │ - estado  │
       │ - modo     │         │ - momentoInscripcion│         │ - equipoA │
       │ - forma    │         │ - ausente           │         │ - equipoB │
       │ - infracs  │         └─────────────────────┘         │ - califs  │
       └─────┬──────┘                                         └─────┬─────┘
             │ *                                                    │ 2
             │                                                      ▼
             ▼                                                ┌───────────┐
       ┌────────────┐                                         │ Equipo    │
       │ Infraccion │                                         │-----------│
       │------------│                                         │ - nombre  │
       │ - motivo   │                                         │ - jugadors│
       │ - fecha    │                                         └───────────┘
       │ - partido  │
       └────────────┘

       ┌──────────────────────┐               ┌──────────────────────┐
       │ <<interface>>        │               │ <<interface>>        │
       │ ICriterioOrdenamient │               │ IAlgoritmoArmado     │
       │----------------------│               │----------------------│
       │ +calcularPuntaje()   │               │ +armarEquipos()      │
       └──┬───────────────┬───┘               └──┬───────────────┬───┘
          │               │                      │               │
          ▼               ▼                      ▼               ▼
   PromedioHistorico   UltimoPartido       AlgoritmoParImpar  AlgoritmoAlternado

       ┌──────────────────────┐               ┌──────────────────────┐
       │ <<interface>>        │               │ <<interface>>        │
       │ INotificador         │               │ IOrdenadorJugadores  │
       │ (NO se implementa)   │               │ (NO se implementa)   │
       └──────────────────────┘               └──────────────────────┘
```

---

## 6. Diagrama de secuencia: agregar jugador desplazando a un solidario

**Escenario:** la lista tiene 10 inscriptos, 9 ESTANDAR y 1 SOLIDARIO (Emiliano).
Llega Lautaro y pide entrar en forma ESTANDAR.

```
 :Cliente            :OrganizadorPartidos      partidoActual:Partido    :Inscripcion   :INotificador
    │                          │                          │                  │                │
    │ agregarJugador(          │                          │                  │                │
    │   Lautaro,ESTANDAR)      │                          │                  │                │
    ├─────────────────────────►│                          │                  │                │
    │                          │ obtenerUltimos10Partidos │                  │                │
    │                          ├──┐                       │                  │                │
    │                          │◄─┘                       │                  │                │
    │                          │ agregarJugador(          │                  │                │
    │                          │   Lautaro,ESTANDAR,...)  │                  │                │
    │                          ├─────────────────────────►│                  │                │
    │                          │                          │ validarNoConfirmado()             │
    │                          │                          ├──┐               │                │
    │                          │                          │◄─┘               │                │
    │                          │                          │ estaInscripto(Lautaro): false     │
    │                          │                          ├──┐               │                │
    │                          │                          │◄─┘               │                │
    │                          │                          │ estaPenalizado(): false           │
    │                          │                          ├──┐               │                │
    │                          │                          │◄─┘               │                │
    │                          │                          │ listaEstaCompleta(): true         │
    │                          │                          ├──┐               │                │
    │                          │                          │◄─┘               │                │
    │                          │                          │ primerSolidario(): Emiliano       │
    │                          │                          ├──┐               │                │
    │                          │                          │◄─┘               │                │
    │                          │                          │ remove(Emiliano) │                │
    │                          │                          ├──┐               │                │
    │                          │                          │◄─┘               │                │
    │                          │                          │ notificar("Jugador desplazado")   │
    │                          │                          ├──────────────────────────────────►│
    │                          │                          │                  │                │
    │                          │                          │ new Inscripcion(Lautaro,ESTANDAR) │
    │                          │                          ├─────────────────►│                │
    │                          │                          │ add(inscripcion) │                │
    │                          │                          ├──┐               │                │
    │                          │                          │◄─┘               │                │
    │                          │                          │ listaEstaCompleta(): true         │
    │                          │                          ├──┐               │                │
    │                          │                          │◄─┘               │                │
    │                          │ (no notifica "lista completa" porque ya estaba completa)     │
    │                          │                          │                  │                │
    │◄─────────────────────────┤                          │                  │                │
```

**Puntos clave del escenario:**

1. La validación inicial detecta que `listaEstaCompleta()` devuelve `true`.
2. El nuevo jugador NO es solidario → se busca `primerSolidario()` para desplazar.
3. El primer solidario (Emiliano, más antiguo) sale de la lista.
4. Se notifica el desplazamiento.
5. Se agrega la nueva inscripción.
6. No se vuelve a notificar "lista completa" porque ya lo estaba.

---

## 7. Salida esperada al ejecutar

Al correr `Main.java` se ejecuta una demo end-to-end de todos los casos de uso,
incluyendo el escenario del diagrama de secuencia. La consola mostrará:

- Creación del partido con inscripción automática de frecuentes.
- Agregar un ocasional que completa la lista.
- **Desplazamiento del solidario** (escenario clave).
- Rechazo al intentar agregar a un 11º jugador.
- Baja con suplente.
- Armado de equipos con dos algoritmos distintos y dos criterios distintos.
- Cambio manual de equipo.
- Confirmación del partido.
- Carga de calificaciones.
- Sanción del administrador llevando al jugador a estado penalizado.

---

## 8. Anexo: cómo agregar un nuevo algoritmo o criterio (OCP)

**Agregar un nuevo algoritmo de armado:**

```java
public class AlgoritmoMiNuevoCriterio implements IAlgoritmoArmado {
    @Override
    public Equipo[] armarEquipos(List<Inscripcion> ordenadas) {
        // ... lógica de reparto
    }
    @Override
    public String getNombre() { return "Mi algoritmo"; }
}
```

Y se usa con: `sistema.generarEquipos(new AlgoritmoMiNuevoCriterio(), criterio);`

**Agregar un nuevo criterio de ordenamiento:**

```java
public class CriterioMixto implements ICriterioOrdenamiento {
    @Override
    public double calcularPuntaje(Jugador jugador) {
        // ... cálculo
    }
    @Override
    public String getNombre() { return "Mi criterio"; }
}
```

Ninguna clase del modelo necesita ser modificada → cumple OCP.
