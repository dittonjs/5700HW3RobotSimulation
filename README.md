# Skid-Steer Robot Simulation — CS 5700 Homework 3

A 2D top-down simulation of a skid-steer (differential-drive) robot used to teach the
**Observer** and **Command** design patterns. See [PLAN.md](PLAN.md) for the full design.

> **Status:** this repository currently contains the **complete working reference** — both
> patterns implemented and four example programs registered. The student starter (the same
> code with the pattern pieces hollowed into `// TODO(student)` stubs) is derived from this.

## Requirements

- JDK 25 is fetched automatically by the Gradle toolchain (Foojay resolver). JavaFX 25 is
  pulled from Maven Central by the `org.openjfx.javafxplugin`. No manual setup.

## Run

```bash
./gradlew run     # launch the simulation window
./gradlew test    # run the kinematics / sensor / pattern / integration tests
```

## Using the app

- **Environment** dropdown — switch between the three worlds:
  - *Obstacle Course* — find and touch the red ball (sonar + vision).
  - *Line Maze* — follow the winding line (line sensors).
  - *Temperature Gradient* — climb the heat map to the hot spot (temperature sensor).
- **Manual driving** — the ◄ Left / ▲ Forward / ▼ Back / ► Right / ■ Stop buttons (or the
  arrow keys + space) each issue a **Command** through the robot API. **Undo / Redo** walk
  the command history. **Reset** returns the robot to the start.
- **Program** dropdown + **Run Program** — launch a registered autonomous program; **Stop**
  hands control back. Try *Line Follower* in the Line Maze and *Hot Spot Seeker* in the
  Temperature Gradient — both complete their objective. *Ball Finder* wanders and homes on
  the ball when its vision sees red (finding it is the hard case students are asked to solve).
- **Telemetry** (right) — live sensor readouts, updated via the Observer pattern.

## Package map

| Package        | Responsibility |
|----------------|----------------|
| `geometry`     | `Vector2`, `Pose`, `Rectangle`, `Ray` (ray/AABB + ray/circle). |
| `observer`     | `Observer`, `Subject`, `AbstractSubject` — the Observer pattern. |
| `command`      | `Command`, `CommandInvoker`, `RobotActuator` (receiver) — the Command pattern. |
| `sensor`       | `Sensor<T>` (a Subject) + `Sonar`, `Vision`, `Temperature`, `Line`, and `RobotSensors` (the suite programs subscribe to). |
| `environment`  | `Environment` + the three worlds and their features. |
| `model`        | `Robot` — skid-steer kinematics, collision, sensor suite. |
| `api`          | `RobotApi`, `RobotProgram` (subscribe/act via `startProgram`/`stopProgram`), `ProgramRegistry`, `StudentPrograms`. |
| `programs`     | Example `RobotProgram`s (the reference solution's programs). |
| `sim`          | `Simulation`, `ProgramRunner`, `EnvironmentCatalog`. |
| `ui`           | JavaFX canvas + control / program / telemetry panels. |
| `app`          | `RobotSimulationApp` — wiring and the animation loop. |
