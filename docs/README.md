# Mossy Forest - libGDX practice asset pack

Copy everything in `assets/` into the `assets/` folder of your libGDX project. The other folders do not need to go into the game.

| Folder | Contents |
| --- | --- |
| `assets/atlas/` | 4 atlases: `hero`, `enemies` (enemies + boss), `fx` (effects + objects), `ui` (panels, buttons, icons) |
| `assets/maps/` | `level1.tmx`, `tileset.tsx`, `tileset.png` (16x16 tiles) - can be opened in Tiled |
| `assets/bg/` | 4 horizontally repeating 480x270 parallax background layers, 1 boss room background |
| `assets/ui/` | `skin.json` for Scene2D, `font8` and `font16` with full Vietnamese diacritics |
| `assets/sfx/` | 25 WAV sound effects |
| `assets/data/` | data for the player, enemies, boss, items, loot and animations |
| `sheets/` | each animation as a horizontal strip, for practising `TextureRegion.split` |
| `raw/` | individual frames, for practising with TexturePacker or editing the art |
| `preview/` | a GIF of each animation, gameplay mockups, a map of the whole level |

The assignment: `ASSIGNMENT.pdf` is for reading, `ASSIGNMENT.md` is for keeping in the repo and ticking off tasks. The image `preview/cac_lop_trang_bi.png` shows the separate body, armor, helmet and sword layers.

## Conventions

- Every sprite faces RIGHT. To face left, flip it horizontally.
- Pivot (the character's feet), measured from the bottom-left corner of the original frame:
  - hero: 96x88 frame, pivot (48, 8)
  - enemies: 80x64 frame, pivot (40, 8). The bat uses this pivot too; its body sits about 26 px above the pivot
  - boss: 208x160 frame, pivot (96, 8)
- Hitboxes in `animations.json` are measured from the pivot when facing right: `x, y` is the bottom-left corner, `w, h` is the size.
- Region names: `body/run`, `giap_sat/run`, `kiem_lua/attack1`, `slime_reu/walk`, `thach_vuong_p2/slam`, `icon/kiem_go`...
- Character draw order: body -> armor -> helmet -> weapon, all with the same frame index.
- The atlas has transparent borders trimmed, so add `offsetX` and `offsetY` when drawing.

## License

The art, sounds and fonts were made specifically for this assignment. You are free to use, modify and distribute them, including commercially.
