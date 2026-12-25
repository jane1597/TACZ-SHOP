# TaCZ Shop

A Minecraft **1.20.1 Forge** multiplayer shop mod.

## Current features
- Press **F** to open the Survivor Supply screen (rebindable in Controls).
- Categories: Guns, Ammo, Armor, Equipment and Other.
- Discovers TaCZ guns, ammo and attachments from TaCZ's catalog, plus registered Superb Warfare guns and ammunition from the `superbwarfare` namespace. Other registered items are classified using item registry names and vanilla armor types.
- Earn points from mob XP drops: default **5 points per XP**.
- Sell the full stack in your selected hotbar slot.
- Server-authoritative purchases, sales and player balances.

## Build
Requires Java 17. Run `gradle build` with Gradle 8.8 or use the GitHub Actions workflow. The jar is in `build/libs`.

## Configuration
After first launch, edit `config/taczshop-common.toml`:
- `economy.killRewards`
- `economy.pointsPerXp`
- `shop.defaultBuyPrice`
- `shop.defaultSellPrice`
- `shop.maxStackPurchase`

## Compatibility notes
The shop discovers normal Forge-registered items, so additional registered guns, magazines and ammunition can appear without hard-coded mod dependencies. Superb Warfare is detected without a hard dependency, so it can remain optional. Its registered gun items are listed under Guns and recognized ammunition items under Ammo. Some modded weapon variants or attachments are stored as data/NBT rather than separate registered items; those variants may need dedicated integration before they can be individually listed. Item categorization is heuristic and can be refined with config overrides in a later update.

## Important
The F key is also Minecraft's default offhand-swap key. Change either binding in **Options → Controls** if they conflict.
