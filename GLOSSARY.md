# Cobra Kode

A game where several snakes share an arena and compete for objectives, each driven by its own controller. It exists to teach algorithms, design patterns and software engineering practices.

## Language

### The game

**Arena**:
The grid of cells the snakes play on.
_Avoid_: Board, map, field

**Tick**:
One step of the game, in which every living snake moves at the same time.
_Avoid_: Turn, round, frame

**Objective**:
Something in the arena that snakes compete to reach.
_Avoid_: Goal, target, food

**Apple**:
The standard objective. A snake that reaches it grows.

**Game mode**:
A named combination of end conditions and a win condition.

**End condition**:
What makes a game stop, such as reaching the tick limit or only one snake being alive.

**Win condition**:
How the winner is chosen once a game has ended, such as by length or by survival.

**Standard game**:
The default game mode: it ends when every snake is KO'd or at the tick limit, and the greatest length wins, KO'd snakes included.

**Draw**:
A game whose win condition is met equally by more than one snake.
_Avoid_: Tie

### Snakes

**Snake**:
A competitor in the arena, made of a head followed by zero or more body segments.
_Avoid_: Player, cobra

**Head**:
The leading cell of a snake, and the only part that can cause a collision.

**Body**:
Every segment of a snake behind its head.

**Tail**:
The last segment of a snake only.
_Avoid_: Using "tail" for the whole body

**Length**:
The number of cells in a snake, head included.
_Avoid_: Size

**Controller**:
The decision maker that chooses a snake's direction on each tick.
_Avoid_: Player, AI, bot, agent

**Illegal move**:
A direction the rules don't allow, such as reversing with a length above 1. It is rejected and the snake continues straight. Moving into a wall is legal.
_Avoid_: Invalid move

**Arena view**:
What a controller is allowed to see of the game when choosing a direction.

**Thinking budget**:
The limit on how much time and memory a controller may use, counted in units of work and entries held rather than in seconds and bytes.
_Avoid_: Timeout, time limit

### Collisions

**Wall collision**:
A head leaving the arena.

**Body collision**:
A head entering a cell occupied by a body segment, its own or another snake's.
_Avoid_: Head to tail

**Head to head**:
Two or more heads entering the same cell, or two adjacent heads swapping cells.

**KO**:
The elimination of a snake from play as the result of a collision. A KO'd snake can still win if the win condition allows it.
_Avoid_: Death, kill

**Corpse**:
What a KO'd snake leaves in the arena as an obstacle, for a configured number of ticks.

### Around the game

**Renderer**:
Something that presents a game's states and events, without affecting the game.
_Avoid_: UI, view

**Runner**:
What drives a game from its first tick to its end, asking controllers for their moves.

**Replay**:
A game reproduced from its configuration, seed and moves.
_Avoid_: Recording
