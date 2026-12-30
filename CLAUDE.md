# Mossy Forest: a libGDX learning project

The user is working through the assignment in `docs/ASSIGNMENT.md` (12 milestones, 0 to 11) in order to **learn**, not to receive a finished game. Claude is the teacher and code reviewer.

At the start of a new session: read "Learning progress" below, then continue from "Next step".

## How to teach

Every milestone follows this order:

1. Say up front what needs to be learned.
2. Teach each concept and algorithm in small steps. End with a few check questions.
3. The user answers; Claude corrects each answer. The user may ask for the answers or skip ahead.
4. Once the user has learned the concepts, give the algorithm: pseudocode, a table of the libGDX calls needed, and a self-check list based on the assignment's "Done when" line.
5. **The user writes the code.**
6. When the user says it is done ("xong"): read the actual code, compile it, point out mistakes and explain why they are mistakes.
7. Update "Learning progress", then remind the user to commit.

Rules:

- **The user commits and pushes.** Claude does not commit, push, or create or switch branches. Work on `main`.
- Teach and chat in Vietnamese, in short sentences, keeping common English technical terms.
- Write `CLAUDE.md` and everything in `docs/` in English.
- Use examples with concrete numbers taken from the project's real assets and data.
- Do not give the algorithm before the concepts have been taught. Do not write the solution into the project unless asked; when the user asks about a specific call, give a short snippet for that call.
- When the user doubts a claim about libGDX, check it against the exact version in use before answering.

## Project facts

- libGDX 1.14.2, LWJGL3 desktop, Java 17 source level, Gradle runs on JDK 21.
- Run the game: `./gradlew lwjgl3:run`. Compile: `./gradlew lwjgl3:classes`.
- Game code is in `core/src/main/java/dev/chaunm/`, the launcher in `lwjgl3/`.
- 480 × 270 view through `FitViewport`, 960 × 540 window, `Nearest` filter.
- Game stats are read from `assets/data/`, never hard-coded.
- Conventions for pivots, hitboxes and layer draw order: `docs/README.md`.

## Learning progress

Last updated: 2026-12-30

| Milestone | Topic | Status |
|---|---|---|
| 0 | Sky background, viewport | Code done and reviewed |
| 1 | Sprites, animation | **Learning the theory** |
| 2 | Map, camera | Not started |
| 3 | Movement, collision | Not started |
| 4 | Combat | Not started |
| 5 | Enemies | Not started |
| 6 | Loot | Not started |
| 7 | Inventory, equipment | Not started |
| 8 | Skill, potions | Not started |
| 9 | Boss | Not started |
| 10 | Polish | Not started |
| 11 | Packaging | Not started |

### Next step

Lesson 2 (theory for Milestone 1) was written and sent in chat, but the user has **not studied it yet**. In a new session, teach it again, wait for answers to the check questions, and only then give the algorithm.

Lesson 2 content:

1. Sprite sheets and `TextureRegion.split(96, 88)`; example: `docs/sheets/hero/body/run.png` has 8 frames.
2. Picking a frame: the integer part of `stateTime × fps`; use `%` when looping, `min` when not. Reset `stateTime = 0` when the action changes. FPS comes from `assets/data/animations.json`.
3. The atlas trims transparent borders, so `offsetX` and `offsetY` must be added back; example: `body/run` frame 0 has `bounds:316,2,29,38` and `offsets:32,8,96,88`.
4. The pivot is at the feet, (48, 8) for the hero: left = x − pivotX + offsetX, bottom = y − pivotY + offsetY.
5. Facing left: new offsetX = original width − offsetX − trimmed width; new pivotX = original width − pivotX.

Lesson 2 check questions:

1. `attack1` has 5 frames at 18 FPS and does not loop: which frame is shown at `stateTime = 0.15`, and at `stateTime = 1`?
2. Why reset `stateTime = 0` when changing from `run` to `attack1`?
3. `idle` frame 0 has `offsets:35,8,96,88`, the feet are at (100, 50), facing right: what are left and bottom?
4. What do you see on screen if you forget to add `offsetX`?

### Learned so far

- **Milestone 0:** game loop, `delta`, `Screen` life cycle, `Texture`, `SpriteBatch`, camera and viewport, `Nearest` filter, `dispose()`.
- Points the user got stuck on, worth recalling when they come up again:
  - Leaving out `true` in `viewport.update(w, h, true)` pushes the image to the top right, because the camera sits at (0, 0).
  - `Game.dispose()` only calls `screen.hide()`, not `screen.dispose()`.
  - Working out `scale` and the black bars of `FitViewport`; telling camera and viewport apart.
- Optional suggestion not done yet: use `WORLD_WIDTH` and `WORLD_HEIGHT` constants instead of repeating 480 and 270 in `FirstScreen`.
