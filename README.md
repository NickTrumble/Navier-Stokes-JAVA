# Navier--Stokes Flow Solver

A JavaFX, grid-based incompressible-flow experiment with an interactive renderer. The solver stores staggered horizontal and vertical velocity fields, pressure, density, divergence, curl, and solid boundaries in arrays.

Each simulation step applies advection, diffusion, a pressure projection, and boundary handling. Several grid loops use Java parallel streams. The UI can display different flow quantities and supports obstacles.

## Running

Requirements:

- JDK 17 or newer
- Maven

```text
mvn javafx:run
```

The application entry point is `Main`.

## Important limitation

This is a learning project, not a validated CFD solver. In particular, divergence behaviour still needs work, so the visual output should not be interpreted as physically verified flow data.

## Code map

- `Simulation` holds the fluid state and numerical update methods.
- `Boundaries` and `Bodies` define solid cells and interactions.
- `Renderer`, `GUI`, and `Colourmap` provide the JavaFX visualisation.
