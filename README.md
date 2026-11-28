# Only Need One Chest: JEI+

<img src="icon.png" width="128" alt="mod icon">

A small JEI plugin that adds recipe transfer — the **+** button — to
[Only Need One Chest](https://github.com/iMoonDay/OnlyNeedOneChest)'s storage processor, and
teaches JEI what item sits under the cursor in its storage terminals.

> Unofficial add-on. Not made by, endorsed by, or affiliated with iMoonDay (Only Need One Chest)
> or mezz (Just Enough Items). All credit for the storage mod belongs to its author.

## The problem

Only Need One Chest ships integrations for REI and EMI, but none for JEI. Two things break
because of that:

- **+** never appears when you look up a recipe, so the only way to fill the 3×3 grid is to drag
  ingredients in by hand.
- Pressing **R** or **U** on an item inside the storage terminal does nothing, because the
  terminal draws its item grid itself instead of using vanilla slots, and JEI has no way to know
  what is under the cursor.

## What this mod does

- Registers a JEI `IUniversalRecipeTransferHandler` for the storage processor. **+** fills the
  grid straight from the connected storage network, falling back to your inventory.
- **Shift + +** fills the grid and keeps it filled: the processor keeps crafting from the network
  until the ingredients run out.
- Registers a JEI GUI handler for the storage terminal screens, restoring **R** / **U** (and the
  ingredient panel) for items in the network.

## Requirements

| Mod | Version |
|---|---|
| Minecraft | 1.20.1 |
| Fabric Loader | 0.15.0+ |
| [Fabric API](https://modrinth.com/mod/fabric-api) | 0.92.x |
| [Only Need One Chest](https://modrinth.com/mod/on1chest) | 1.1.1 |
| [Just Enough Items](https://modrinth.com/mod/jei) | 15.x |

Only the Fabric build of Only Need One Chest is supported (that is the only one it ships).

## Installation

1. Drop the jar into `mods/`.
2. Make sure JEI and Only Need One Chest are installed too.
3. Open a storage processor, look up a recipe in JEI, press **+**.

## How it works

- `On1ChestJeiPlugin` is the `jei_mod_plugin` entrypoint: it registers the transfer handler and the
  GUI handler.
- `StorageProcessorTransferHandler` builds the tag the mod's own `receive(CompoundTag)` expects and
  sends it with `sendMessage` — the same client → server path REI and EMI use. Calling
  `fillInputs` directly would do nothing: it runs on the server, where the storage accessor lives.
- `StorageTerminalGuiHandler` maps the cursor position onto the terminal's slot list and reports
  the item under the mouse via `getClickableIngredientUnderMouse`.
- The terminal's GUI origin (`leftPos` / `topPos`) is protected in vanilla and has no getter, so
  the mod ships a Fabric access widener for those two fields.
- No mixins, no bytecode patching, no redistribution of the original jar — public API calls only.

## Building

```bash
./gradlew build
# -> build/libs/on1chest-jei-1.20.1-<version>.jar
```

The two dependency jars live in `libs/` and are used as `modCompileOnly`, so the build works
offline and nothing is bundled into the output. `scripts/strip-loom-version.py` removes the
`Fabric-Loom-Version` manifest attribute from those jars before building; newer JEI releases
declare a Loom version that the Loom used here refuses to load.

## License

MIT — see [LICENSE](LICENSE).
