# Mossy Forest: a libGDX learning project

The user is working through the assignment in `docs/ASSIGNMENT.md` (12 milestones, 0 to 11) in order to **learn**, not to receive a finished game. Claude is the teacher and code reviewer.

At the start of a new session: read "Learning progress" below, then continue from "Next step".

## How to teach

Every milestone follows this order:

1. Say up front what needs to be learned.
2. Teach that lesson's own foundations first, thoroughly (game concepts, design patterns, why the code is structured that way): the problem, the idea, a small code example, where it appears in this game, common mistakes, then check questions. Only after that, teach the lesson's concepts and algorithms in small steps, with their own check questions.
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

## Foundations per milestone

Lesson N covers milestone N − 1 (lesson 2 = milestone 1). Each lesson has its own foundations; they are not one block for the whole game.

The user wants general game-programming knowledge, not only the steps to finish the assignment. Teach these with the milestone that needs them, always as problem first, then pattern, then where it appears in this game.

| Milestone | Foundations |
|---|---|
| 1 | Update vs render, definition vs state (Flyweight), data-driven design, composition over inheritance |
| 2 | World space vs screen space, tilemaps, parallax depth |
| 3 | Euler integration, fixed timestep, AABB collision, game feel (coyote time, jump buffer) |
| 4 | State pattern and FSM, Command (input to action), hitbox vs hurtbox, hit stop |
| 5 | Enemy AI with FSM, Factory, inheritance vs composition, telegraphs |
| 6 | Weighted random, bad-luck protection, dependency injection of `Random` for tests |
| 7 | Separating model and view, Observer, invariants (never lose or duplicate an item) |
| 8 | Object Pool, garbage collection, cooldowns |
| 9 | Phased boss FSM, difficulty and fairness |
| 10-11 | Serialization, resource ownership, playtesting |

## Project facts

- libGDX 1.14.2, LWJGL3 desktop, Java 17 source level, Gradle runs on JDK 21.
- Run the game: `./gradlew lwjgl3:run`. Compile: `./gradlew lwjgl3:classes`.
- Game code is in `core/src/main/java/dev/chaunm/`, the launcher in `lwjgl3/`.
- 480 × 270 view through `FitViewport`, 960 × 540 window, `Nearest` filter.
- Game stats are read from `assets/data/`, never hard-coded.
- Conventions for pivots, hitboxes and layer draw order: `docs/README.md`.

## Learning progress

Last updated: 2026-12-31

| Milestone | Topic | Status |
|---|---|---|
| 0 | Sky background, viewport | Code done and reviewed |
| 1 | Sprites, animation | **Coding, step 4 of 4** |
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

Milestone 1 theory is done. The user is coding it in four small steps, each runnable on its own:

1. Run in place from `assets/practice/run.png` with `TextureRegion.split`: **done and reviewed**.
2. Switch to `hero.atlas`, write `drawPivot`, draw a red cross at the feet: **done and reviewed**. `assets/practice/` can be deleted.
3. Write `Animator` (`play`, `restart`, `update`, frame index, finished) and read FPS and loop mode from `animations.json`. 3a: `AnimDef` and `Animator` with hard-coded numbers, **done and reviewed**. 3b: `AnimLibrary` (a singleton, the user's choice; compare with passing it in at milestone 6) reads the JSON into a `Map<String, AnimDef>`, **done and reviewed**. `Animator` returns only a frame index, so body, armor, helmet and weapon can share it later.
4. Number keys cycle through the 15 animations, arrow keys flip the direction: **algorithm given, user is coding**. This is the last step of milestone 1.

The pivot and offset idea was hard for the user. What worked: a sheet of paper held by its left edge, "− pivot, + offset", small examples with one idea at a time, and annotated pictures made from the real sprites (yellow box = original 96 × 88 cell, blue box = trimmed atlas image).

Lesson 2 content, for reference:

1. Sprite sheets and `TextureRegion.split(96, 88)`; example: `docs/sheets/hero/body/run.png` has 8 frames.
2. Picking a frame: the integer part of `stateTime × fps`; use `%` when looping, `min` when not. Reset `stateTime = 0` when the action changes. FPS comes from `assets/data/animations.json`.
3. The atlas trims transparent borders, so `offsetX` and `offsetY` must be added back; example: `body/run` frame 0 has `bounds:316,2,29,38` and `offsets:32,8,96,88`.
4. The pivot is at the feet, (48, 8) for the hero: left = x − pivotX + offsetX, bottom = y − pivotY + offsetY.
5. Facing left: new offsetX = original width − offsetX − trimmed width; new pivotX = original width − pivotX.

### Learned so far

- **Milestone 0:** game loop, `delta`, `Screen` life cycle, `Texture`, `SpriteBatch`, camera and viewport, `Nearest` filter, `dispose()`.
- Points the user got stuck on, worth recalling when they come up again:
  - Leaving out `true` in `viewport.update(w, h, true)` pushes the image to the top right, because the camera sits at (0, 0).
  - `Game.dispose()` only calls `screen.hide()`, not `screen.dispose()`.
  - `(int) stateTime * 14` truncates before multiplying; it must be `(int) (stateTime * 14)`.
  - `SpriteBatch` and `ShapeRenderer` must not be open at the same time: end one before beginning the other.
  - `equals` on a record compares values, so `attack1` and `attack2` (both 5, 18, false) look the same; `Animator.play` uses `!=` on the shared `AnimDef` instead.
  - Dividing two `int`s drops the fraction (5 / 18 = 0); cast one to `float`.
  - `Optional.of(null)` throws; use `Optional.ofNullable`.
  - The last frame index is the frame count − 1.
  - Working out `scale` and the black bars of `FitViewport`; telling camera and viewport apart.
- Optional suggestion not done yet: use `WORLD_WIDTH` and `WORLD_HEIGHT` constants instead of repeating 480 and 270 in `FirstScreen`.
