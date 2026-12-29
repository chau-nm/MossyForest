# libGDX assignment: Mossy Forest

Dec 29, 2026 · @Nguyen Minh Chau

You will build a one-level pixel action platformer: control a knight who runs, jumps, dashes and slashes enemies, collect the equipment they drop, then defeat the boss, the Stone King.

## 1. The finished game

The player travels left to right through a forest 240 tiles long, crossing pits and spikes, fighting 24 enemies and opening 4 chests. At the end, the boss room gate drops shut and the fight against the Stone King begins.

![Gameplay mockup: the knight in a conical hat slashes a Skeleton Soldier in the night forest](preview/mockup_man_choi.png)

![Map of the whole level, from the starting point to the boss room](preview/map_level1.png)

**Required**

- Movement: run, jump higher the longer the key is held, dash through attacks
- Combat: 3-hit combo, air attack, Sword Wave skill that costs mana
- 4 enemy types, each with its own behaviour, dropping coins, potions and equipment
- 20-slot inventory and 6 equipment slots; weapon, helmet and armor must show on the character
- 1 boss with 2 phases
- HUD, pause, victory screen, defeat screen, checkpoints

**Out of scope:** multiple levels, shops, skill trees, online play.

### Controls

| Action | Key | Notes |
| --- | --- | --- |
| Run | ← → or A D | Turns instantly on the ground |
| Jump | Z or Space | Release early for a lower jump |
| Drop through a wooden platform | ↓ + Jump | One-way platforms only |
| Attack | X or J | Press again to continue the combo |
| Dash | C or Shift | Avoids damage for 0.15 seconds |
| Sword Wave | V or K | Costs 15 MP |
| Health potion, mana potion | 1, 2 | Quick use from the inventory |
| Interact | ↑ or E | Open chests, read signs |
| Inventory | I or Tab | The game pauses while it is open |
| Pause | Esc |  |

## 2. Game rules

### Player states

The player is in exactly one state at a time. Allow only the transitions in this table, and avoid stacking boolean flags.

| State | Animation | Can change to |
| --- | --- | --- |
| Idle, run | `idle`, `run` | Any state |
| Jump, fall | `jump`, `fall` | Air attack, dash, land, hurt |
| Land | `land` | Any state (visual only, never locks input) |
| Dash | `dash` | Idle, run or fall after 0.18 seconds |
| Attack 1, 2, 3 | `attack1` to `attack3` | Next attack, dash (after the damage frames), hurt |
| Air attack | `air_attack` | Fall, land, hurt |
| Sword Wave | `cast` | Idle, hurt |
| Drink potion | `drink` | Idle; getting hit cancels it without using up the potion |
| Hurt | `hurt` | Input locked for 0.25 seconds, then idle or fall |
| Dead | `death` | Defeat screen |

- **Combo:** pressing attack during an attack is remembered, and the next attack follows when the current one ends. After 0.35 seconds without a press, the combo returns to attack 1.
- **Damage happens only on the `hitFrames`** listed in `animations.json`. Each swing hits a given target only once.
- **Brief invulnerability:** after being hit, the player takes no damage for 0.9 seconds and flickers.
- **Forgiving controls:** a jump still works 0.08 seconds after leaving a ledge, and a jump pressed up to 0.10 seconds before landing still counts.

### Enemies

| Enemy | ID | Behaviour | Attack | How to beat it |
| --- | --- | --- | --- | --- |
| Moss Slime | `slime_reu` | Patrols, turns around at ledges | Crouches, then leaps forward | Hit it just after it lands |
| Poison Mushroom | `nam_doc` | Walks slowly inside its patrol area | Spits a spore in an arc | Stay close or jump over the shot |
| Ember Bat | `doi_than` | Hovers in place | Dives diagonally, then flies back | Air attack, or dash away |
| Skeleton Soldier | `linh_xuong` | Chases within its sight range | Pulls back, then makes a long spear thrust | Dash through and attack from behind |

Every enemy follows the same sequence: patrol → detect → telegraph → attack → rest. Touching an enemy’s body also deals damage.

### Hazards and respawning

- Spikes: lose 20 HP and get knocked upward.
- Pits: lose 20 HP and return to the nearest safe ground.
- Out of HP: respawn at the last checkpoint with full HP, keeping all items. Dead enemies stay dead; the boss restarts at full health.

## 3. Stats and formulas

Every number is already in `assets/data/`. Read them from the files instead of hard-coding them. Units are pixels and seconds.

### Player

| Stat | Value | Stat | Value |
| --- | --- | --- | --- |
| HP | 100 | Run speed | 115 |
| MP | 50, regenerates 1 per second, +3 per hit landed | Jump velocity | 330 |
| Attack | 10 | Gravity | 900 |
| Defense | 0 | Maximum fall speed | 420 |
| Critical hit | 5% chance, ×1.5 damage | Dash | 270 for 0.18 seconds |
| Collision box | 14 × 32 | Dash cooldown | 0.6 seconds |

With these numbers, a jump is about 60 px high (3.8 tiles) and 84 px long (5.3 tiles).

### Damage

```java
int raw = Math.round(attack * multiplier * MathUtils.random(0.9f, 1.1f));
if (MathUtils.random() < critChance) raw = Math.round(raw * critMultiplier);
int damage = Math.max(1, raw - target.defense);
```

Multipliers: attack 1 = 1.0; attack 2 = 1.1; attack 3 = 1.6; air attack = 1.1; Sword Wave = 2.2 and pierces targets.

### Enemies

| Enemy | HP | Attack | Defense | Speed | Coins | Equipment drop chance | Count |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Moss Slime | 30 | 8 | 0 | 35 | 2–4 | 15% | 7 |
| Ember Bat | 22 | 9 | 0 | 55 | 2–5 | 15% | 7 |
| Poison Mushroom | 40 | 10 | 1 | 22 | 3–6 | 25% | 6 |
| Skeleton Soldier | 70 | 14 | 2 | 45 | 6–10 | 40% | 4 |

### Boss: the Stone King

The boss (`thach_vuong`) has 900 HP and 4 defense, and touching it costs 12 HP. At 50% health it roars, switches to the `thach_vuong_p2` sprites and attacks 1.3 times faster.

![Boss fight mockup: the Stone King in phase 2](preview/mockup_boss.png)

| Attack | Damage | When it is used | Phase 1 | Phase 2 | How to avoid it |
| --- | --- | --- | --- | --- | --- |
| Ground slam | 25 | Player within 90 px | Yes | Yes | Back away when the boss raises both arms |
| Shockwave | 18 | Created by the ground slam | 1 direction, 150 px/s | 2 directions, 190 px/s | Jump over it |
| Rock throw | 20 | Player farther than 90 px | 1 rock | 2 rocks | Dash toward the boss |
| Falling rocks | 20 | Any distance | No | 5 rocks, 0.7-second warning | Leave the shadows on the floor |

Estimated time to beat the boss if you land hits about 40% of the time: Wooden Sword 58 seconds, Iron Sword 38 seconds, Fire Sword 29 seconds.

## 4. Loot, inventory and equipment

### Loot drops

1. When an enemy dies, it always drops coins, has a 15% chance to drop a potion, then rolls its own equipment chance.
2. If equipment drops, roll the rarity: Common 60, Rare 28, Epic 10, Legendary 2.
3. Pick a random item of that rarity.
4. After 6 enemies in a row without equipment, the next one is guaranteed to drop some.
5. Items pop up and fall to the ground with a `loot_*` light beam matching their rarity. Within 40 px they are pulled to the player, and contact picks them up.
6. If the inventory is full, the item stays on the ground and the text “Inventory full” appears.

On average, one playthrough yields about 5 pieces of equipment from enemies, plus 4 chests. The chests always contain the Conical Hat, Iron Sword, Iron Armor and Jade Amulet. The boss always drops the Dragon Helmet.

### Equipment list

The name in code font is the item ID used in `items.json` and the atlases.

| Slot | Common | Rare | Epic | Legendary |
| --- | --- | --- | --- | --- |
| Weapon | Wooden Sword `kiem_go`: Attack +3 | Iron Sword `kiem_sat`: Attack +8 | Fire Sword `kiem_lua`: Attack +13, burns for 3 × 3 |  |
| Helmet | Conical Hat `non_la`: HP +10, Defense +1 | Iron Helmet `mu_sat`: HP +20, Defense +2 |  | Dragon Helmet `mu_rong`: HP +40, Defense +4, crit +5% |
| Armor | Leather Armor `giap_da`: HP +15, Defense +2 | Iron Armor `giap_sat`: HP +30, Defense +4 |  | Dragon Armor `giap_rong`: HP +60, Defense +7 |
| Boots | Cloth Boots `giay_vai`: speed +6 | Iron Boots `giay_sat`: Defense +2, speed +4 | Wind Boots `giay_gio`: speed +15, dash cooldown −0.15 seconds |  |
| Ring | Copper Ring `nhan_dong`: Attack +1 | Silver Ring `nhan_bac`: MP +20, crit +3% | Blood Ring `nhan_mau`: Attack +3, 5% lifesteal |  |
| Amulet | Wooden Amulet `bua_go`: HP +10 | Jade Amulet `bua_ngoc`: HP +15, MP +15 |  | Dragon Amulet `bua_rong`: Attack +4, HP +30, crit +5% |

Potions: Small Health Potion `thuoc_mau_nho` restores 30 HP, Large Health Potion `thuoc_mau_lon` restores 70 HP, Mana Potion `thuoc_nang_luong` restores 30 MP. Potions stack up to 10; equipment does not stack.

### Inventory rules

![Mockup of the equipment and inventory window](preview/mockup_tui_do.png)

- 20 slots, arranged as 5 columns × 4 rows. The slot frame changes colour with rarity.
- Select an item and press **Equip**: the old item returns to the slot that was just freed, so swapping works even with a full inventory.
- **Unequip** with a full inventory: refuse and show an error; never lose the item.
- The description panel shows the name, stats and difference from the equipped item: increases in green, decreases in red.
- Final stats = base stats + total equipment bonuses, recalculated from scratch on every change. Do not add and subtract incrementally.
- Equipping an item that raises maximum HP does not heal. If current HP exceeds the maximum after unequipping, clamp it to the maximum.
- Weapons, helmets and armor have their own sprites on the character in every animation. Boots, rings and amulets have icons only.

## 5. Asset pack

Copy the contents of this package's `assets/` folder into your project’s `assets/` folder.

| Path | What it is for |
| --- | --- |
| `atlas/hero.atlas` | The character and 9 equipment layers, 15 animations |
| `atlas/enemies.atlas` | 4 enemy types and the 2-phase boss |
| `atlas/fx.atlas` | Slash trails, sparks, projectiles, shockwaves, light beams, chests, gate, torches |
| `atlas/ui.atlas` | Panels, buttons, item slots, health bars, 26 icons |
| `maps/level1.tmx` | The level: 240 × 24 tiles of 16 px, editable in Tiled |
| `bg/` | 4 scrolling background layers and 1 boss room background, all 480 × 270 |
| `ui/skin.json`, `font8`, `font16` | Scene2D skin and fonts with full Vietnamese diacritics |
| `sfx/` | 25 sound effects |
| `data/` | Game data in JSON |

Use the `sheets/` and `raw/` folders to practise slicing sprite sheets and packing your own atlas. `preview/` has a GIF of every animation.

![Enemies, boss, item icons and effects in the asset pack](preview/sheet_enemies_items.png)

### Character animations

| Name | Frames | FPS | Loops | Damage frames (counting from 0) |
| --- | --- | --- | --- | --- |
| `idle` | 6 | 8 | Yes |  |
| `run` | 8 | 14 | Yes |  |
| `jump` | 3 | 12 |  |  |
| `fall` | 2 | 8 | Yes |  |
| `land` | 2 | 16 |  |  |
| `dash` | 4 | 20 | Yes |  |
| `attack1` | 5 | 18 |  | 2, 3 |
| `attack2` | 5 | 18 |  | 2, 3 |
| `attack3` | 6 | 16 |  | 2, 3 |
| `air_attack` | 4 | 18 |  | 1, 2 |
| `cast` | 5 | 14 |  | Fires on frame 3 |
| `hurt` | 2 | 10 |  |  |
| `drink` | 4 | 8 |  |  |
| `death` | 7 | 9 |  |  |
| `victory` | 6 | 8 | Yes |  |

The picture below is a preview with the layers already combined. In the atlas, the body, armor, helmet and weapon are separate layers.

![Preview of the 15 character animations in table order, with two equipment sets already combined](preview/sheet_hero.png)

Enemies have `idle`, `walk`, `attack`, `hurt` and `death`. The boss has `idle`, `walk`, `slam`, `throw`, `roar`, `hurt` and `death`. Their frame counts and FPS are in `animations.json`.

### Conventions to remember

- Every sprite faces right.
- The pivot is where the feet touch the ground, measured from the bottom-left corner of the original frame: player (48, 8), enemies (40, 8), boss (96, 8).
- Draw the character in the order body → armor → helmet → weapon, using the same frame index. For example: `body/run`, `giap_sat/run`, `non_la/run`, `kiem_lua/run`.
- The atlas has transparent borders trimmed, so you must add `offsetX` and `offsetY`. This is the easiest thing to get wrong; here is a sample method:

```java
/** Draws the region so that its pivot lands exactly on (x, y). */
void drawPivot(Batch batch, TextureAtlas.AtlasRegion r,
               float x, float y, float pivotX, float pivotY, boolean faceLeft) {
    float w = r.getRegionWidth(), h = r.getRegionHeight();
    float px = faceLeft ? r.originalWidth - pivotX : pivotX;
    float ox = faceLeft ? r.originalWidth - r.offsetX - w : r.offsetX;
    float left = Math.round(x) - px + ox;
    float bottom = Math.round(y) - pivotY + r.offsetY;
    batch.draw(r, faceLeft ? left + w : left, bottom, faceLeft ? -w : w, h);
}
```

### Layers in level1.tmx

| Layer | Meaning |
| --- | --- |
| `back`, `front` | Decoration behind and in front of the character |
| `ground` | Solid ground, blocks from every side |
| `oneway` | Wooden platforms, block only when falling from above |
| `hazard` | Spikes |
| `points` | `player_spawn`, `checkpoint_1`, `checkpoint_2`, `sign`, `gate`, `boss_trigger`, `boss_spawn` |
| `enemies` | Enemy type in `type`, patrol area in `patrolMinX` and `patrolMaxX` |
| `chests` | The item inside each chest, in the `item` property |

## 6. Suggested code architecture

Keep three parts separate: data (JSON), game rules (which never touch graphics) and rendering. You can then test the inventory and damage without opening a game window.

| Package | Main classes | Responsibility |
| --- | --- | --- |
| `core` | `RungReuGame`, `Assets`, `GameInput` | Startup, asset loading with `AssetManager`, mapping keys to actions |
| `screen` | `LoadingScreen`, `PlayScreen`, `ResultScreen` | Life cycle of each screen |
| `data` | `ItemDef`, `EnemyDef`, `AnimDef`, `GameData` | Reading JSON into objects |
| `world` | `Level`, `Physics`, `CameraRig`, `Parallax` | Map, collision, camera |
| `entity` | `Entity`, `Player`, `Enemy`, `Boss`, `Projectile`, `LootDrop`, `Chest` | State and behaviour |
| `combat` | `Stats`, `DamageCalc`, `HitBox` | Formulas, attacks |
| `item` | `ItemStack`, `Inventory`, `Equipment`, `LootTable` | Inventory, equipment, loot |
| `render` | `Animator`, `HeroRenderer`, `FxSystem` | Layered character drawing, effects |
| `ui` | `Hud`, `InventoryWindow`, `BossBar` | Scene2D |

### The loop on each frame

1. Turn key presses into actions, and buffer jump and attack presses.
2. Accumulate time and run the game rules in fixed steps of 1/60 second, at most 5 steps per frame.
3. In each step: player → enemies → projectiles → attack collisions → loot → remove dead objects.
4. Update the camera, then draw: background → `back` → `ground`, `oneway`, `hazard` → objects → player → effects → `front` → HUD.

### Collision

- Move along X first, resolve collisions, then move along Y. Doing both at once gets the character stuck on wall corners.
- A wooden platform blocks only when the character is falling **and** their feet were at or above its surface on the previous step.
- Box2D is not needed. Writing box-versus-tile collision yourself is the most valuable part of this assignment.

### Display

Use `FitViewport(480, 270)` for the world, with a 960 × 540 or 1440 × 810 window. Set every texture to `Nearest`. Round the camera position to whole pixels so that no gaps appear between tiles.

## 7. Roadmap: 12 milestones

Work in order. Each milestone must run and meet its **Done when** line before you start the next; commit after each one.

### Milestone 0: Project setup

- [ ] Create the project with [gdx-liftoff](https://github.com/libgdx/gdx-liftoff): libGDX 1.14.2, Desktop (LWJGL3), JDK 21
- [ ] Copy `assets/` into the project; 960 × 540 window titled “Mossy Forest”
- [ ] Draw `bg_1_sky.png` across the whole screen through `FitViewport(480, 270)`

**Done when:** resizing the window never distorts the image and the pixels stay sharp.

### Milestone 1: Sprites and animation

- [ ] Slice `sheets/hero/body/run.png` with `TextureRegion.split(96, 88)` and play it in place
- [ ] Do the same with `hero.atlas` using `findRegions("body/run")`
- [ ] Write an `Animator` that reads FPS and loop mode from `animations.json`
- [ ] Write `drawPivot`, and draw a red cross at the pivot to check it
- [ ] Number keys cycle through all 15 animations, arrow keys flip the direction

**Done when:** the feet stay fixed at the pivot, even when flipped.

### Milestone 2: Map and camera

- [ ] Load `level1.tmx` and draw the back and front layers separately
- [ ] Camera follows the player and stops at the map edges
- [ ] 4 background layers scroll with factors 0, 0.15, 0.35 and 0.6

**Done when:** you can cross all 3,840 px without seeing gaps between tiles or seams in the background.

### Milestone 3: Movement

- [ ] Gravity, running, and per-axis collision with `ground`
- [ ] Variable jump height, late jump off ledges, buffered jump
- [ ] One-way wooden platforms and dropping through them
- [ ] Dash with cooldown, `dust` effect on landing
- [ ] F1 toggles the collision boxes

**Done when:** you can get from the start to the boss room using only running and jumping. With the numbers in section 3, every platform and chest is reachable.

### Milestone 4: Combat

- [ ] State machine following the table in section 2
- [ ] 3-hit combo, air attack, `slash_1` and `slash_2` trails
- [ ] Hitbox flips with the character and is active only on `hitFrames`
- [ ] A stationary dummy with HP to test on; floating damage numbers
- [ ] 0.05-second freeze on hit, `hit_spark` effect, `hit` sound

**Done when:** repeated presses produce all 3 attacks, and each swing damages the dummy exactly once.

### Milestone 5: Enemies

- [ ] Shared `Enemy` class, stats read from `enemies.json`, positions read from the map
- [ ] Moss Slime, Poison Mushroom, Ember Bat, Skeleton Soldier, in that order
- [ ] Attack telegraphs, stagger when hit, death animation followed by `poof`
- [ ] The player loses HP, gets knocked back and flickers

**Done when:** enemies never fall off ledges or walk through walls, and every attack can be avoided.

### Milestone 6: Loot

- [ ] `LootTable` takes a `Random` parameter so it can be tested
- [ ] Items pop up, fall, rest on the ground, show a light beam, get pulled in and picked up
- [ ] Chests: opening animation, drop the item set in the map, open only once
- [ ] Guaranteed drop after 6 misses

**Done when:** a test of 100,000 rolls gives rarity rates within 1 percentage point of the target.

### Milestone 7: Inventory and equipment

- [ ] `Inventory` and `Equipment` in plain Java with unit tests, no UI yet
- [ ] Scene2D window using `skin.json`: 6 equipment slots, 20 inventory slots, stats panel
- [ ] Description panel with comparison; Equip, Unequip, Use and Drop buttons
- [ ] Character preview in the window that updates as soon as equipment changes
- [ ] `HeroRenderer` draws body, armor, helmet and weapon on the same frame

**Done when:** you can change equipment mid-run without the layers drifting apart, and there is no way to lose or duplicate an item.

### Milestone 8: Skill and potions

- [ ] Sword Wave: MP cost, cooldown, 220 px range, pierces enemies, uses a `Pool`
- [ ] Fire Sword burns targets and uses the `slash_fire` trail
- [ ] Drinking potions, with the `heal` effect
- [ ] HUD: portrait, HP, MP, coins, 3 quick slots, cooldown ring

**Done when:** the skill cannot be used without enough MP, and a sound tells the player so.

### Milestone 9: Boss

- [ ] Crossing `boss_trigger`: the gate drops, the camera locks to the room, the boss roars, its health bar appears
- [ ] Ground slam with shockwave, rock throw
- [ ] Phase 2: roar, sprite change, falling rocks and 2 shockwaves
- [ ] Screen shake on the ground slam
- [ ] Death: collapse animation, several `explosion` effects, Dragon Helmet drop, gate opens

**Done when:** you can beat the boss with the Wooden Sword without being hit. If that is impossible, the telegraphs are still too short.

### Milestone 10: Polish

- [ ] Checkpoints, defeat screen, victory screen with time, coins and enemies defeated
- [ ] Pause, volume control, all 25 sounds in use
- [ ] Save and load with JSON: position, items, equipment, coins

**Done when:** you can quit mid-level, reopen the game and still have all your items.

### Milestone 11: Packaging

- [ ] Build a runnable file with Gradle and test it on another computer
- [ ] Call `dispose()` on every `Texture`, `Batch`, `Sound` and `Stage`
- [ ] Ask someone who has never played it to try it, and note 3 places where they get stuck

**Done when:** that person finishes the level without any explanation from you.

## 8. Testing and grading

### Recommended unit tests

- [ ] Damage lower than defense still removes 1 HP
- [ ] Equipping then unequipping an item restores the exact original stats
- [ ] Full inventory: swapping equipment works, unequipping is refused
- [ ] Potions stack to 10, then start a new slot
- [ ] Saving then loading restores the same inventory

### Common problems

| Symptom | Cause | Fix |
| --- | --- | --- |
| Character jitters when the frame changes | `offsetX` and `offsetY` not applied | Use `drawPivot` |
| Helmet and sword drift off the body | Each layer keeps its own time | Share one `stateTime` across all layers |
| One slash removes HP several times | Hitbox checked on every step | Keep a list of targets already hit, and clear it when a new swing starts |
| Falling through the floor when the computer lags | Time step too large | Fixed 1/60-second step with a cap on steps per frame |
| Gaps between tiles | Camera at a fractional position | Round the camera to whole pixels |
| Character still attacks while the inventory is open | Input reaches both places | `InputMultiplexer`, with the `Stage` first |
| Vietnamese text missing | Java files not saved as UTF-8 | Set `compileJava.options.encoding = 'UTF-8'` |

### Grading

| Area | Points | Full marks when |
| --- | --- | --- |
| Movement and collision | 20 | Smooth, never stuck on corners, variable jump and dash both work |
| Combat and animation | 20 | All states present, damage on the correct frames |
| Enemies | 15 | 4 distinct behaviours with telegraphs |
| Boss | 15 | 2 phases, 4 attacks, all avoidable |
| Loot, inventory, equipment | 20 | Follows the rules in section 4, sprites change with equipment |
| Code and tests | 10 | Data read from files, unit tests present, no memory leaks |

70 points is a pass; from 90 points, you are ready for the extensions.

### Extensions

- **Easy:** double jump, minimap, gamepad support
- **Medium:** upgrade equipment with coins; a Dragon set bonus for wearing the helmet, armor and amulet together
- **Hard:** design level 2 yourself in Tiled, draw a new enemy starting from `raw/`, write a white-flash shader for hits
