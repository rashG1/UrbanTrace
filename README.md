# 4PetalsBloom

A Spring Boot + Apache Pekko (Akka-typed) simulation of a small city's traffic network.

## Domain model

- **Flower** — an intersection with four **Petals** (`NORTH`, `EAST`, `SOUTH`, `WEST`), each of which can be
  open, closed, or blocked. A flower "blooms" while at least one petal is open.
- **Stem** — a road segment connecting two flowers.
- **Vehicle** — an actor travelling from an origin flower to a destination flower across stems.

Each flower, stem, and vehicle is backed by its own Pekko typed actor
(`org.freebyzone.fourpetalsbloom.actor.*`), supervised by a `SpawnProtocol`-based
`ActorSystem` configured in `config/ActorSystemConfig`.

## Running

```bash
./mvnw spring-boot:run
```

The city map is loaded at startup from `src/main/resources/city-map.json`.

## REST API

| Method | Path                                  | Description                         |
|--------|----------------------------------------|--------------------------------------|
| GET    | `/api/city`                            | Full city state (flowers + vehicles) |
| GET    | `/api/flowers/{id}`                    | Status of one flower                 |
| POST   | `/api/flowers/{id}/petals/block`       | Block a petal                        |
| POST   | `/api/flowers/{id}/petals/unblock`     | Unblock a petal                      |
| POST   | `/api/vehicles`                        | Spawn a vehicle                      |
| GET    | `/api/vehicles/{id}`                   | Status of one vehicle                |
| POST   | `/api/vehicles/{id}/block`             | Block a vehicle                      |
| POST   | `/api/vehicles/{id}/unblock`           | Unblock a vehicle                    |
| POST   | `/api/simulation/start`                | Start fake vehicle generation        |
| POST   | `/api/simulation/stop`                 | Stop fake vehicle generation         |
| GET    | `/api/simulation/status`               | Whether the simulation is running    |

Simulation behavior (spawn interval, max vehicles, auto-start) is configured under the
`simulation.*` keys in `application.properties`.

## Project layout

```
src/main/java/org/freebyzone/fourpetalsbloom/
├── FourPetalsBloomApplication.java
├── actor/        # flower, vehicle, stem actors + their commands/states
├── config/       # ActorSystem wiring
├── simulation/   # fake vehicle generation + simulation lifecycle
├── map/          # city map model + JSON loader
├── controller/   # REST controllers
├── dto/          # request/response payloads
├── service/      # bridges controllers/simulation to actors (ask pattern)
└── common/       # shared helpers (actor naming)
```
