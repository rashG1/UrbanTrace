# 4 Petals Bloom — Control Room

A small React admin UI for the controllers this project already exposes:
simulation, vehicles, flower nodes and stems.

## Running

Two terminals. **Backend first**, then the frontend.

### 1. Backend (port 8080)

From the project root, either run `FourPetalsBloomApplication` from IntelliJ,
or use Maven:

```bash
mvn spring-boot:run
```

Check it is up: <http://localhost:8080/simulation/status>

### 2. Frontend (port 5173)

```bash
cd frontend
npm install     # first time only
npm run dev
```

Open <http://localhost:5173>.

Calls to `/api/*` are proxied to the backend by Vite, so the browser only ever
talks to one origin and the backend needs no CORS configuration. To point at a
backend on another port:

```bash
BACKEND_URL=http://localhost:8081 npm run dev
```

## What each tab does

| Tab | Controller | What you can do |
| --- | --- | --- |
| Overview | `SimulationController`, `VehicleController` | Start a run of 1–180 minutes, stop it, watch messages and vehicle counts. Send a single device message by hand. |
| Vehicles | `VehicleController` | Every vehicle the city knows: type, state, current flower and petal, route so far. Block and release. Filter by type. |
| Flower nodes | `FlowerController`, `CityMapController` | One card per flower with its four petals, total detections and the distinct vehicles its device has seen. |
| Stems | `StemController` | Create a stem over chosen flowers, then run a presence check and see which flowers answered. |

## Seeing the core rule

The point of the model is that a vehicle actor is created **once**, on first
sighting, and only moved afterwards. To watch it happen:

1. Overview tab → send a device message for `V100` at `F1`.
2. Send another for `V100` at `F2`.

The Vehicles tab shows **one** `V100` whose route is `F1 → F2`, not two vehicles.

## Notes

- `npm run build` produces a static bundle in `dist/`. Serving that from a
  different origin than the backend *would* need CORS on the Spring side —
  the dev proxy is what avoids it today.
- The UI polls every 2 seconds. Turn it off with the **Auto refresh** checkbox
  in the header if you want a frozen view.
