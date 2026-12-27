# Cobra Kode

Several snakes share an arena and compete for apples, each driven by its own algorithm. It is a game you already understand, built the way production software is built, so you can study the algorithms, the design patterns and the engineering around them.

## Run it

You need Java 25.

```sh
./gradlew :app:installDist
./app/build/install/cobra-kode/bin/cobra-kode
```

That plays A* against Dijkstra. To change the game, describe it in JSON, in a file or through standard input:

```sh
echo '{"snakes": ["astar", "bfs", "random"], "seed": 42}' | ./app/build/install/cobra-kode/bin/cobra-kode -
```

| Setting | Default | Meaning |
|---|---|---|
| `snakes` | `["astar", "dijkstra"]` | One to four of `astar`, `dijkstra`, `bfs` and `random` |
| `seed` | random | The same configuration and seed always give the same game |
| `arena` | `{"width": 20, "height": 20}` | |
| `snakeLength` | `3` | Length at the start |
| `apples` | `1` | Apples in the arena at once |
| `corpseTicks` | `1` | How long a KO'd snake stays as an obstacle |
| `mode` | `"standard"` | `standard` (length wins) or `last-snake-standing` (survival wins) |
| `tickLimit` | `500` | |
| `budget` | `{"time": 3000, "memory": 1000}` | The [thinking budget](docs/adr/0001-thinking-budget-counts-work-not-time.md). A limit left out is unlimited |
| `output` | `{"terminal": true, "tickMillis": 100}` | Add `"file": "game.txt"` to save every tick |

## How it fits together

| Module | Role | Depends on |
|---|---|---|
| `engine` | The rules, as a pure function from a state and moves to the next state and its events | nothing |
| `controllers` | The algorithms, and the budget they think within | `engine` |
| `runner` | The game loop and replays | `engine`, `controllers` |
| `renderer-ascii` | Draws games as text, in the terminal or a file | `runner` |
| `app` | Reads the configuration and wires the rest together | all of them |

The project's vocabulary is in [GLOSSARY.md](GLOSSARY.md).

## Develop

`./gradlew build` compiles everything and runs all the tests.
