# BerryTools 1.0.1

Admin-only equipment GUI for **Paper 1.21.11** and **Java 21**.

## Features
- Main menu with separate categories for Tools, Armor and Special equipment.
- 27-slot main menu and preview; 54-slot item list.
- Item preview screen with a separate **Receive** button.
- Automatically applies the highest compatible level of enchantments from the running Paper registry.
- Skips curses and resolves incompatible enchantment pairs (for example Fortune vs. Silk Touch).
- Tools: Netherite pickaxe, shovel and hoe variants, shears and fishing rod.
- Armor: Netherite helmet, chestplate, leggings, Depth Strider boots and Frost Walker boots.
- Special equipment: Elytra.
- GUI clicks and drags are locked, so menu items cannot be moved out of the GUI.
- Items are granted only after clicking **Receive**; a full inventory is handled without dropping items.

## Commands
| Command | Description |
|---|---|
| /berrytools | Opens the GUI |
| /bt | Alias |
| /btools | Alias |
| /berrytools reload | Reloads config.yml |

## Permissions
- `berrytools.use` — open the GUI and receive items (default: OP)
- `berrytools.admin` — reload the config (default: OP)

## Installation
1. Download `BerryTools-1.0.1.jar` from the GitHub Actions artifact.
2. Stop your Paper 1.21.11 server.
3. Put the JAR into the `plugins` folder.
4. Start the server.
5. Give staff the `berrytools.use` permission.

This version focuses on tools and protective equipment.
