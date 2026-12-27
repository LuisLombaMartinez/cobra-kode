# The thinking budget counts work, not real time

Every controller has a limited thinking budget, and a game must be reproducible from its configuration, seed and moves. Real time and real memory vary between machines and runs, so we count equivalents instead: **time** is steps of work (examining a cell, adding to or taking from a search structure), reset every tick, and **memory** is the most entries a controller holds at once, including what it keeps between ticks. The meter stops a controller that reaches either limit, and its snake continues straight.

## Considered Options

- **Milliseconds and bytes:** the obvious choice, rejected because the same game would play out differently on different hardware.
- **Counting only the cells examined:** rejected because a controller could copy the arena once and then search the copy for free.
- **Counting executed bytecode instructions:** can't be bypassed, but it is much more complex and the number is hard to relate to the algorithm being taught.

## Consequences

- Controllers must use the metered search structures instead of the ones in `java.util`. Java can't enforce this at runtime, so an automated architecture test does. It is a guard against mistakes, not a security boundary.
- Algorithms such as Dijkstra and A* contain no budget code. Controllers that want to adapt can read what they have left.
