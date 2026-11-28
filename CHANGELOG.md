# Changelog

## 1.0.1 — 2025-11-28

- Added a project icon (storage block with the JEI badge), matching the visual style of Only Need One
  Chest. No code changes.

## 1.0.0 — 2025-11-28

First public release.

- JEI **+** button in the Only Need One Chest storage processor: fills the 3×3 crafting grid
  straight from the connected storage network, falling back to the player inventory.
- **Shift + +** additionally enables the processor's continuous crafting, so it keeps pulling
  ingredients from the network until they run out.
- JEI **R** / **U** and the ingredient panel now work for items shown inside the storage terminals
  (storage accessor, storage processor), instead of being ignored.
- Transfer goes through the mod's own client → server message path (`receive`), so the work happens
  on the server where the storage accessor lives.
