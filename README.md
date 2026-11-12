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
note this mod was made with SOME(not all or most) ai created code and images

## Weapon recoil
In `RealGun.java` and `Coolassgun.java`, change each gun's values passed to `GunClientProxy.triggerRecoil`. The values are upward pitch, maximum random sideways yaw, and camera shake; `0` disables that component. Both guns share firing logic in `GunItem.java`; new guns can extend it and provide their own recoil and projectile settings.

Each gun also calls `shootBullet(level, player, damage, speed)`. Damage is in health points (2 points = 1 heart), before armor and other protection; speed is the initial projectile velocity in blocks per tick. The bullet uses the ammo item's appearance and disappears when it hits a block or entity.
