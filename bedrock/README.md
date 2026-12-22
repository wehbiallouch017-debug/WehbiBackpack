# WEHBI BACKPACK – Bedrock Add-on

This is an experimental Bedrock add-on for Minecraft 1.21+.

## Included
- Five custom items: copper, iron, gold, diamond and netherite.
- Crafting recipe for copper and shapeless tier-upgrade recipes.
- A script-powered personal storage menu. Use the backpack item to open it.
- Stored slot data is saved on the player with a dynamic property.
- Storage sizes: copper 9, iron 18, gold 27, diamond 36, netherite 54.

## Current limitations
- This is not yet a finished release and has not been tested in a live Bedrock world.
- The model/attachable is currently an item visual; it is **not yet worn on the player's back**.
- Upgrade recipes currently do not migrate stored contents between tiers. Empty the backpack before upgrading.
- Storage stores item type and count; item metadata such as enchantments, custom names and durability is not preserved.
- The Bedrock pack is separate from the Java Paper plugin. A shared cross-edition inventory and matching controls still need integration/testing.

Import the `.mcaddon` file into Minecraft Bedrock, activate both packs in a test world, and enable the required scripting API if the game prompts for it.
