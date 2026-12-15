# Guns and Fihs

A Minecraft 1.21.1 NeoForge mod that introduces custom firearms, unique ores, and specialized crafting mechanics to your world. 

## Features
* **Custom Ores:** Mine the new Gun Ore (requires an Iron Pickaxe or better) to gather resources.
* **The Gun Forge:** A custom utility block used for crafting your weaponry. 
* **Firearms & Ammunition:** Features fully registered items including the base Gun, Pistol, and Ammo.
* **Dedicated Creative Tab:** Easily access all mod blocks and items in the custom "Fihs" creative mode tab.

## Installation (For Players)
1. Download and install [NeoForge for Minecraft 1.21.1](https://neoforged.net/).
2. Download the latest release of **Guns and Fihs** from the Releases tab.
3. Drop the `.jar` file into your `.minecraft/mods` folder.
4. Launch the game using the NeoForge profile.

## Building from Source (For Developers)
If you want to compile the mod yourself or contribute to the code:

1. Clone this repository to your local machine:
   ```bash
   git clone [https://github.com/YOUR-USERNAME/Guns_and_fihs.git](https://github.com/YOUR-USERNAME/Guns_and_fihs.git)
   ```


## Weapon recoil
In `RealGun.java`, `Coolassgun.java` and `Minigun.java`, change each gun's values passed to `GunClientProxy.triggerRecoil`. The values are upward pitch, maximum random sideways yaw, and camera shake; `0` disables that component. Guns also kick back in the player's hand, harder when the upward pitch is higher. The guns share firing logic in `GunItem.java`; new guns can extend it and provide their own recoil and projectile settings. Extend `ScopedGun` for a gun with a scope (set `getScopeZoom`), or `AutomaticGun` for a gun that fires while right click is held.

The Real Gun and COOL ASS GUN also call `shootBullet(level, player, damage, speed)`. Damage is in health points (2 points = 1 heart), before armor and other protection; speed is the initial projectile velocity in blocks per tick. The bullet uses the ammo item's appearance and disappears when it hits a block or entity.

The Minigun is different: hold right click to spin it up for a second, then it fires 10 and later 20 shots per second, using one ammo per shot. Its damage, speed, spread and timing are the constants at the top of `Minigun.java`.

## Gun models
The guns are 3D models in `assets/guns_and_fihs/models/item/`. Every part is a named box, so you can open and edit them in [Blockbench](https://www.blockbench.net/). They all share the texture `gun_parts.png`. The minigun has three versions (`minigun`, `minigun_spin_1`, `minigun_spin_2`) with the barrels in different positions; the game cycles through them while it is in use.

## Reloading
Every gun has a magazine. Press R to reload, or right click with an empty gun. Putting the gun away cancels the reload. Each gun sets its own `getMagazineSize` and `getReloadTicks`. Creative players do not need ammo, but still reload.

## Scope
Hold Z with the Sniper or the COOL ASS GUN to look through the scope. The key can be changed in Options > Controls, under Guns and Fihs.

## Gun Forge recipes
The Gun Forge lists every recipe of type `guns_and_fihs:gun_forging`, so a new recipe file in `data/guns_and_fihs/recipe` shows up by itself.

## Secret recipes
A Gun Forge recipe with `"secret": true` is hidden in the Gun Forge and in JEI, and cannot be crafted, until the player enters the secret code. Each player only has to do that once per world. To change the code, run `set-secret-code.ps1` and build the mod again; everyone then needs the new code.

## JEI
Gun Forge recipes show up in [JEI](https://www.curseforge.com/minecraft/mc-mods/jei) when it is installed. JEI is optional.

## KubeJS
[KubeJS](https://www.curseforge.com/minecraft/mc-mods/kubejs) scripts can add, change and remove Gun Forge recipes. KubeJS is optional. Put this in `kubejs/server_scripts/guns.js` and run `/reload`:
```js
ServerEvents.recipes(event => {
  // Output first, then everything it costs
  event.recipes.guns_and_fihs.gun_forging('guns_and_fihs:sniper', [
    '32x guns_and_fihs:gun',
    '8x minecraft:diamond'
  ]).id('guns_and_fihs:sniper') // Using an existing id replaces that recipe

  // Hidden until the player enters the secret code
  event.recipes.guns_and_fihs.gun_forging('minecraft:elytra', '64x guns_and_fihs:gun').secret(true)

  // Remove a recipe, or swap one ingredient
  event.remove({ id: 'guns_and_fihs:minigun' })
  event.replaceInput({ id: 'guns_and_fihs:realgun' }, 'minecraft:blaze_rod', 'minecraft:ender_pearl')
})
```
Use items, not tags, for the ingredients. An amount cannot be more than one stack, so items that do not stack, like the guns that shoot, can only be asked for once.


## Notes
note this mod was made with SOME(not all or most) ai created code and images
