# Changelog

## 0.2.9 (since 0.2.8)

- Required **Steelframe Lib 0.1.0-beta.5+** across Minecraft 1.21.1, 26.1.2, and 26.3.
- Migrated all machine screens, floating windows, tabs, gauges, color picker, Mods configuration screen, and the Dimensional Flux Guide onto Steelframe Lib, unifying look and feel and improving screen paint performance.
- Enabled shared **Dimensional Flux Shard** ore generation via Steelframe Lib, added the shard and stone/deepslate ores to the creative tab, and included Dimensional Flux Shard in the Overworld mining profile (`steelframe:dimensional_flux_shard`).
- Added the **Generate shard ores** option (`worldgen.enableOreGeneration`, World tab) to stop this mod from generating Dimensional Flux Shard ores in new chunks. The ores still generate while another installed mod, such as Dimensional Flux, asks for them.
- Updated the Minecraft 26.3 build to NeoForge 26.3.0.115.
- The guide cover now shows the guide version, which changes only when the guide's information changes.
- Added a full-screen configuration editor under Mods, with four tabs, animated switches, contextual help, validated lists and per-option resets. Changes apply only with Done; server options are editable in a loaded singleplayer world, and script-controlled values remain read-only.
- The configuration help panel shows an example picture for options with a visible effect: the guide's speed and energy tables, machine screen appearance and Dimensional Death.
- Server clients now receive the effective configuration and script ownership, so the guide and configuration screen show the server's actual values.
- Reduced default energy costs by 88% for mining, crushing and furnace smelting, and by 90% for alloying; speeds and upgrade bonuses are unchanged. Existing server configuration values are preserved; see the Balance reference to adopt the new defaults.
- Added a live alloy-energy table to the guide and clarified mining attempts versus ore output.
- The energy bar of machine screens and Jade now follows the custom theme color.
- The screen color is now a **theme color**: Default (blue), Purple or any custom color. It tints the metal frame of the screens, selected buttons, switches, read-outs and bars, while icons stay white (only the Electric Furnace mode icon keeps its colored terminal). The White choice was removed; saved White settings become Default.
- The animated terminal on the front of the Miner, the Mechanical Crusher and the Electric Furnace now shows your theme color in the world, with all its animation and glow. Each player sees their own choice. Machines without power stay gray, and a powered Miner without a core still warns in yellow; the Miner's core, cage and lights keep the core color.
- Fixed the Electric Furnace terminal not glowing on Minecraft 26.1.2 and 26.3, which made it look darker than the Crusher's.
- Updated the crafting recipes using **Dimensional Flux Shard** (`#c:gems/dimensional_flux_shard`): the Quantum Core now uses a Dimensional Flux Shard instead of the Conduit (removing the old Conduit and optional Dimensional Block recipes), the Dimensional Tank replaces the two Dimensional Ports with two Dimensional Flux Shards, the Basic Dimensional Core replaces the four diamonds with Dimensional Flux Shards, the Dual Dimensional Tank replaces the two Pure Steel ingots with Dimensional Flux Shards, and the Miner Terminal adds a central Dimensional Flux Shard.
- Fixed JEI alloy recipes on Minecraft 26.1.2 and 26.3 showing one of each ingredient; they now show the amount each craft needs (for example, 3 + 1 + 2 for an EnderIO alloy).
- Recipe viewers now list alloys more cleanly: repeated recipes are shown once, recipes whose input or result is an empty tag are hidden, and recipes that differ only in one input's items share one entry that cycles through them.
- Added an Electric Furnace alloy: 1 gold ingot + 1 netherite scrap make 1 netherite ingot, with or without other mods installed.
- Fixed Oritech foundry alloys not running in the Electric Furnace on Minecraft 26.1.2 and 26.3.
- Alloys of other mods that another recipe already covers (the same alloy, or one needing more of the same items for the same result) are no longer listed or run twice; the mod's own recipes always stay.
- Forbidden Arcanus: the Electric Furnace now smelts what only the Clibano melts (for example Asterite Chunks into Asterite Ingots), and its Alloy mode runs the Clibano alloys of up to three materials, such as Deorum. The Clibano netherite alloy is left out because the mod's own netherite alloy covers it.
- Creative Dimensional Tank tooltips now show the origin (mod) of the endless liquid, and no longer show the "Creative only, no channels" line.
- Added Corrupted Wood: log, wood, stripped log and wood, planks, stairs, slab, fence, fence gate, door, trapdoor, pressure plate, button, sign, hanging sign, boat, boat with chest, leaves and vine, plus a shelf on Minecraft 26.1.2 and 26.3. It works like any other wood (crafting, fuel, tools, stripping, sounds) and only exists through tree corruption; it has no sapling.
- Dimensional Death now turns natural trees of any kind into Corrupted Wood on every Minecraft version, leaves included, and the vines of the tree become Corrupted Vines on the same faces. Logs and leaves placed by players are not affected. Tree conversions are data-driven through new `corruptible_logs`, `corruptible_wood`, `corruptible_stripped_logs`, `corruptible_stripped_wood`, `corruptible_leaves` and `corruptible_vines` block tags.
- Added Corrupted Tall Grass: Dimensional Death now turns tall grass and large ferns into a two-block corrupted plant with the vanilla tall grass shape (new `corruptible_tall_weeds` block tag); shears give two Corrupted Grass.
- Corrupted Grass now has the same shape and fullness as vanilla short grass.
- Corrupted Leaves drop purple falling leaf particles on Minecraft 26.1.2 and 26.3 instead of white ones.
- FTB Chunks maps now show corrupted land in purple shades: corrupted trees lighter, corrupted grass in the middle, and corrupted dirt and stone darker, instead of green trees.

- Fixed other players being able to change a personal Dimensional Tank: only its owner can now change its code, padlock, sides and automation, clear its liquid or make it public; other players can still fill and drain it. Thanks to [Navaronee](https://www.curseforge.com/members/navaronee/projects) for the report on Dimensional Flux.
- Guide version 0.3.0: the Personal code page says that other players can only fill and drain a personal tank.
- Guide version 0.3.1: updated the displayed crafting recipes for the Quantum Core, Basic Dimensional Core, Miner Terminal, Dimensional Tank, and Dual Dimensional Tank to use Dimensional Flux Shards, and removed the alternative Dimensional Block recipe.
- Added a tank recipe: one Calcite block and 250 mB of Liquid Experience produce one Nautilus Shell, explained in the guide.
- Added Memory of the Ocean, earned by creating a Nautilus Shell in a tank.
- The guide now shows tank recipe diagrams for experience bottles and Nautilus Shells, with fluid amounts on hover.
- Fixed tank channel padlocks toggling without Shift on Minecraft 26.3; only Shift + left click changes the mode.
- Reduced side-configuration material buttons and their metal holders by two pixels in each dimension, preserving native icon sizes.
- Moved the Items tab chest icon one pixel down for improved visual alignment.

## 0.2.8 (since 0.2.7)

### 🧱 Minecraft versions

- Updated the Minecraft 1.21.1 build to NeoForge 21.1.266.

- 🆙 **New: Minecraft 26.1.2** (NeoForge 26.1.2.126, Java 25), with every feature of the other versions.
- 🔀 **1.21.1, 26.1.2 and 26.3 now get the same update**: every change below is on all three. The only differences are
  the optional mods that have no build for a version: JEI works everywhere; REI on 1.21.1 and 26.1.2 (REI first when
  both are installed); EMI and Polymorph on 1.21.1 only.
- ⚡ **Applied Energistics 2 power on 1.21.1 too**, with the same rules as on 26.x (below).

### 🔧 Changes in this update

- Fixed duplicate Jade energy bars when another overlay provider inspects the same machine.
- Applied Energistics 2 power comes only from an energy cell touching a machine or a quartz fiber on the cable face
  toward it. ME cables no longer connect to the machines or the Miner's energy ports, so they can pass right next to them.
- The side settings now show Applied Energistics 2 parts (interfaces, import and export buses, cables) facing the
  machine instead of a blank slot.
- Fixed the Electric Furnace's animated terminal texture lowering the block atlas mipmap level.
- Redesigned machine settings with labeled color buttons and an Apply to All Machines switch.
- Preserved machine and guide screen colors when Dark Mode is enabled.
- Added red drain and blue fill container slots to the single Dimensional Tank, with independent item routing and automation.
- Added reversible experience bottle filling using Liquid Experience, with datapack recipes and recipe viewer support.
- Clicking the arrow between the tank's container slots opens its conversion recipes.
- Tank conversion recipes display animated fluid gauges matching the tank screen in JEI, REI and EMI.
- Fixed blocky fluid textures in tank gauges caused by sampling atlas padding.
- Fixed a split reflection effect in narrow fluid gauges in recipe viewers.
- Added a channel padlock to single and dual tanks for independent storage, preserving shared and local contents separately. Shift + click switches modes; lock icons follow the selected white, blue or purple palette.
- Icons now use shared white artwork with runtime color masks, preserving colored details and furnace accent layers.
- Added a custom icon/toggle color picker with HSV sliders, hexadecimal input and saved per-machine or global preferences.
- Active toggles follow the selected accent; volume buttons use editable plus/minus sprites without text shadows.
- Custom colors now tint display glass and text, start with an orange swatch, and use an inset color sample in the picker; switch handles retain their neutral color.
- Selected icon buttons use a darker shade of the chosen accent for balanced contrast, including automation and power controls.
- Tanks in individual mode replace the channel bars on the front and lid with an amber pixel-art padlock on an even, slightly darker display.
- New single and dual tanks come with the channel locked (individual tank); unlock them to pick and use a code. Tanks already placed keep their mode.
- Tank tooltips show the channel in one line: "Channel open: <colors>" or "Channel locked: individual tank".
- Shorter, more direct tooltips across the machine and tank screens; the detailed explanations live in the guide.
- The guide is shorter and more focused: repeated explanations, integration boxes and obvious details were removed.
- The guide's energy section has a tip linking to Bigger Reactors Rework on CurseForge for players who need an FE source.
- Tank items now show their actual fluid levels, saved channel colors and padlock in the inventory and hand. Shared readings update from the server, including filling and draining in bucket mode.
- Added a short, configurable processing delay to each single tank container slot (5 ticks by default).
- Added sponge drying/wetting, all 16 concrete colors and optional nutritious stick conversion in the single tank. Experience bottles accept common tagged experience fluids.
- Experience bottles add to an existing tagged experience fluid; empty tanks receive the mod's own Liquid Experience.

### ✨ Added

- ⚪ **White icons, the new default**: the machine screens now show white icons unless you pick **Blue** or
  **Purple** in the Settings window. The energy bar, the volume bar and the terminal text stay blue with white icons.
  Settings saved with Purple keep Purple; everything else starts on White.
- 📕 **REI support** (optional): the same Crushing, Electric Furnace (Furnace) and Electric Furnace (Alloy) pages as
  in EMI and JEI, drawn with the machines' own elements; clicking a machine's work chamber opens them, and R / U work
  on the items inside machine slots. The pages follow REI's light or dark theme (slots, energy and heat parts darken
  with it). With EMI installed, EMI is used; with REI and JEI, REI.
- 🪟 **Recipe viewers make room**: the side tabs and the open windows of the machine screens (also while you drag a
  window over them) push EMI, JEI and REI's item lists out of the way instead of being covered.
- 🛢️ **Creative Dimensional Tank** (creative mode only, no recipe): one chamber of endless liquid for building and
  testing. The creative tab and EMI, JEI and REI list one already filled with each liquid of the game; pouring a
  liquid into an empty one picks it. Buckets, pipes and Auto Eject take as much as they want and it never runs out;
  while empty it voids what pipes send. It has no channels (no code, no personal code): sneak and use it with an
  empty hand, or press **Empty** on its screen, to empty it. Breaking it keeps the liquid on the item. In the
  inventory and the recipe viewers its icon shows the liquid inside.
- 🪣 **Tank items carry their liquid** (Dimensional Tank and Creative Dimensional Tank, not the dual tank): used on a
  tank, in any mode, the item fills it with as much as fits (the channel's liquid, or the endless creative one; a
  creative tank fills a whole Dimensional Tank at once). **Bucket mode** (sneak and use the item in the air to switch
  it): the item is not placed, it pours its liquid on the ground one bucket at a time (sneaking always pours) and picks
  up the liquid source you look at. Sneaking with a tank item against a tank places it.
- 🧹 **Empty a channel**: the code window of the Dimensional Tank and the Dual Dimensional Tank has an **Empty** button
  (one per chamber on the dual tank) that deletes the channel's liquid for every tank with that code. It takes two
  clicks, so it is not pressed by accident.
- 🔎 The creative tanks are also in the Tools and Utilities tab, right after the milk bucket, so searching a liquid in
  the creative inventory shows them right after its bucket.

### 🔄 Changed

- 🔘 **New buttons**: every button of the machine screens (tabs, windows, side configuration) has a new look: dark
  outline that turns cyan under the mouse, light border and slate inside; a switched-on button (toggle on, open tab) is gray and sunk, like
  one that cannot be used. The dark screens darken them too. With purple icons the outline under the mouse is purple.
- 🗂️ **Side configuration tabs stay in place**: every material tab (Items, Energy, Fluids...) is always shown in its own
  spot, the open one grayed like the tab of an open window, instead of the open tab disappearing (on the Miner the Energy tab used to turn
  into the Items tab).
- 🪟 **Glass read-outs**: the black terminal boxes of the screens (Miner status, tank contents, the automation line
  of the side windows, the Miner's filter and the info windows) are now glass viewports in the screen's own metal,
  sunk into the panel with rounded corners, a navy glass (dark purple with purple icons) and a faint diagonal
  reflection like the liquid gauges. The Miner's read-out has a status lamp (green while mining, orange when stopped,
  blinking amber while waiting, blinking red without a Core) and the tank read-outs are larger, with a small lamp in
  each stored liquid's color beside its name (unlit while empty). The Problems tab shows its yellow warning sign on a
  matching glass button, lined up with the other tab buttons.
- 💧 **Dimensional Tank gauges**: each chamber is now shown as a liquid gauge that matches the energy bar: a framed
  bar with level marks, the liquid in its own texture and color, and a moving reflection over it.
- The material tabs of the side configuration windows are larger and no longer have a colored ring (the icon tells
  the material).
- Stacked side tabs have a little more room between their buttons, and the Upgrades and Settings icons sit 1 px
  lower, centered on their buttons.
- 🛢️ **Liquid fills the tanks to the glass**: the liquid inside the Dimensional Tanks (single and dual) now reaches the
  windows instead of floating in the middle with a gap around it.

## 0.2.7 (since 0.2.6)

### 🧱 Minecraft 26.3

- 🆙 **Ported to Minecraft 26.3** (NeoForge 26.3.0.95, Java 25), with every feature of the 1.21.1 line. Machines,
  tanks and Miners save their data in the same format as before.
- 📘 EMI and Polymorph have no 26.x version yet, so their integrations are off on this line. JEI and Jade
  use their 26.3 versions; the KubeJS integration is built against KubeJS 26.1.2, waiting for a 26.3 release.
- ⚡ **Applied Energistics 2 power** (optional): the Crusher, the Electric Furnace and the Miner's energy ports join an
  ME network they touch and draw AE as energy (1 AE = 2 FE), with no channel and no idle cost.

### 🔄 Changed

- 🌡️ **Redline is a real challenge now**: setting speed 10 is no longer enough. A machine at speed 10 must run 10
  seconds in a row at full production, with all the energy (and, on the Miner, the Dimensional Matter) it needs and
  without stopping; a shortage or a stop starts the count again.

## 0.2.6 (since 0.2.5)

### ✨ Added

- 🔀 **Polymorph support** (optional, the mod still works without it): when an item put in the **Mechanical
  Crusher** or the **Electric Furnace** has more than one recipe with different results, a button near the outputs
  lists them and you pick which one the machine makes. The pick is remembered for that item on that machine (saved
  with the world, also used for items brought by pipes and automation) until you pick another.
  - Crusher: every `crushing` and `ore_crushing` recipe that accepts the item is offered; items handled only by tags
    (ores, ingots to dusts) have nothing to choose. Without a pick the result is the same as before.
  - Electric Furnace: blast furnace and furnace recipes are offered together, and the usual pair that makes the same
    result counts once, so plain ores show no button. The pick applies to every lane holding the item; the button
    shows the first lane that has something to choose. Alloys are not covered.
  - New compatibility box "Polymorph" in the guide's Automation chapter.
- 🌙 **Dark screens**: a new **Settings** tab on the left of the Crusher, Electric Furnace, Miner and Dimensional
  Tank screens picks the screen color, **Light** (default) or **Dark**, changing on the spot. Only the gray parts
  darken (panel, slots, buttons, the machines' artwork); items, liquids and the screens keep their colors. All the
  screen icons were redrawn by hand in one color that reads on both looks, and the Polymorph recipe button follows
  the screen's color too.
  - The window close button has its own icon now.
  - Side tabs stacked on the same edge form one metal block with their buttons inside, instead of one block per
    tab.
  - The panel of every machine screen and window is flat now, without Minecraft's white and black bevel, and joined
    to the metal frame by a single line.
  - With **Dark Mode Everywhere** installed, it no longer darkens or recolors this mod's screens: they already have
    their own dark look.
  - **Apply to all machines** (on by default, one switch shared by every machine): the color you pick is used
    everywhere. Turned off, each machine keeps its own color, and the machine you turn it off on keeps the color it
    shows.
  - **Machine volume** in the same Settings window: 0 to 100 % in steps of 10 (100 % by default, 0 mutes), for each
    machine on its own; it changes the running sound of the Crusher, Electric Furnace and Miner. The silent
    Dimensional Tanks have no volume.
  - **Icon color**: the icons of the screens can be **Blue** (default) or **Purple**, picked in the same window. With
    Purple the energy bar is purple too, with the same shimmer, on the machine screens and in Jade, and the text of the
    terminal screens turns light purple.
  - The apply-to-all switch is a small button with its own icon beside the colors; it applies the screen color and
    the icon color (never the volume).
  - It is a choice of each player, saved on their computer (`config/dimensionalfluxminer-themes.json`), never on
    the server or in the world.

### 🔄 Changed

- 📖 **Guide reviewed**: shorter, more direct texts, repeated information removed (the Miner's redstone is explained
  once, in Automation and logistics) and the steel recipe now says it needs a mode with alloys.
- 💡 **Glowing panels**: the animated screen on the front of the Crusher and the Electric Furnace glows, like a
  LED panel, while the machine has energy, idle or working (only the screen, not the whole front, and no light around
  it); without energy it stays dark.
- 🔁 **Auto Input and Auto Eject are two buttons now**: in the Side Configuration (Crusher, Electric Furnace, Miner
  and Dimensional Tanks) the single button that cycled off, input, eject and both became two small switches at the
  top of the window, **Auto-Input** and **Auto-Eject**, each turned on and off by itself and lit while on. Liquid
  Experience, which only leaves the machine, keeps only Auto-Eject. Saved settings are kept.

### 🐛 Fixed

- 🧪 **Cognition**: the Experience Obelisk now takes the Electric Furnace's Liquid Experience out of the box (same
  20 mB per experience point); nothing to configure.
- 🚫 Hostile mobs could spawn on top of the Crusher, the Electric Furnace, the Dimensional Tanks and the Miner's parts;
  no mob spawns on any of them now.

## 0.2.5 (since 0.2.4)

### ✨ Added

- 🛢️ **Dimensional Tanks** (*Tanque Dimensional* and *Tanque Dimensional Duplo*), with no energy.
  - Recipes: the tank takes 4 Dimensional Steel Chassis, 2 Dimensional Ports, 2 Reinforced Eyes of Ender and 1
    Reinforced Structural Glass; the dual tank 2 Dimensional Tanks, 4 Reinforced Eyes of Ender, 2 Pure Steel and 1
    Dimensional Steel Chassis.
  - The **Dimensional Tank** holds **128 000 mB** of one liquid; the **Dual Dimensional Tank** has two separate
    chambers of 128 000 mB, **A** (right side of the front) and **B** (left side), each with its own liquid.
  - **Paired by code:** three of 16 colors (no dye needed) on the front panel, read left to right (the order counts), chosen in
    the code window (click the code on the screen). Every tank with the same kind and code shares one channel in the whole save, across
    dimensions and without the other tanks loaded. A single and a dual tank never share; dual tanks share A with A and B
    with B. New tanks start public, on white, white, white.
  - **Personal codes:** a diamond on the tank (or on the cursor, with the code window's button) makes its code personal, a
    channel of its own for that player apart from the public one with the same colors; sneaking with an empty hand (or
    the same button) makes it public again and gives the diamond back. New server options `tank.personalItem`
    (default `minecraft:diamond`) and `tank.anarchyMode` (default `false`: a broken personal tank drops as a public one
    plus the diamond), also settable by KubeJS.
  - The liquid lives in the channel, not in the tank: changing the code moves, copies and deletes nothing, and a broken
    tank keeps its code on the item (shown in its tooltip), so placing it again reconnects it.
  - Buckets and fluid containers on the block: a filled one empties into the tank, an empty one takes the liquid out;
    on the dual tank the right side (right face or the right half of the front) is A and the left is B. Also on the
    screen's reservoir. Pipes: every face except the front, one chamber per face, a new **Liquids** tab in the Side
    Configuration with its own Auto Input / Auto Eject (default OFF). A full chamber never spills into the other one.
    While Auto Eject is on, an input + output face only gives (pipe networks no longer bounce the last mB back in).
    Buckets work while sneaking too.
  - The block shows the liquid of each chamber and, in the liquid's own color, its gauge and (on the dual tank) the
    two lid stripes of A and B. The code is shown twice: on the front panel and on a matching panel on the lid.
    Glowing liquids such as lava light the area from inside the tank (the brightest chamber counts).
  - New guide chapter **Dimensional Tanks** (after "Automation and logistics"): recipes, the code, personal codes,
    buckets, pipes and how to read the block.
- 🧱 **Connected textures** on the loose Steel Chassis, Reinforced Structural Glass and the sides of the Ventilation
  Unit: blocks of the same kind side by side lose the frame where they touch and read as one surface, framed only
  around the outside. Glass blocks side by side also hide the faces between them.

### 🔄 Changed

- 📖 **Guide reviewed**: shorter, more direct texts, repeated information removed (the Miner's redstone is explained
  once, in Automation and logistics) and the steel recipe now says it needs a mode with alloys.
- 🌊 **Under water, the water now surrounds the mod's blocks** instead of stopping at their edge like a wall: the
  Crusher, the Electric Furnace, the Dimensional Tanks and every Miner part (the formed Miner too) can hold water, like
  a slab. Blocks placed in water keep it; worlds from before load with dry blocks, as they were.

## 0.2.4 (since 0.2.3)

### ✨ Added

- 🔌 **Smart faces on the Crusher and the Electric Furnace**, as on the Miner's ports: any cable or pipe that keeps
  pulling items from a face gets an **Item Output** there, and one that keeps pushing items in gets an **Item Input**.
  What the face already did is kept (an input face that a cable pulls from becomes input/output). The face is locked
  in the Side Configuration while the cable stays active ("Set by the cable pulling or pushing here") and is freed a few
  seconds after it stops; the route stays. A Logistics Networks node still comes first, and the Crusher's top stays a
  fixed input. Every configurable face now offers an item handler even with no route, so cables find it; it gives and
  takes nothing until the face gets its route. The cable timing is now shared code with the Miner, which works as
  before.

### 🔄 Changed

- 📖 **Guide reviewed**: shorter, more direct texts, repeated information removed (the Miner's redstone is explained
  once, in Automation and logistics) and the steel recipe now says it needs a mode with alloys.
- 🌐 The mod's **Website** button now opens the [showcase site](https://vindocel.github.io/Showcase-DFM/).

## 0.2.3 (since 0.2.2)

### ✨ Added

- 🔎 **Items named in the guide, shown.** As in the online guide, the first time a chapter names an item that helps to
  explain it (iron, coal and calcite on the progression path, the Miner parts, the cores...), the word gets a dotted
  underline; hovering it shows the item's icon and name.

### 🔄 Changed

- 📖 **Guide reviewed**: shorter, more direct texts, repeated information removed (the Miner's redstone is explained
  once, in Automation and logistics) and the steel recipe now says it needs a mode with alloys.
- 🔥 **The Alloy Smelter is now the Electric Furnace** (*Fornalha Elétrica*): an electric furnace that also has the
  alloy modes. ⚠️ **Breaks older worlds:** the ID changed to `dimensionalfluxminer:electric_furnace` and the old
  `alloy_smelter` is gone, so smelters placed or kept in older worlds disappear (with their items); craft them again.
  Everything else that carried the old name changed too, with no migration:
  - the crafting recipe (`dimensionalfluxminer:electric_furnace`), the loot table and the advancement
    (`dimensionalfluxminer:electric_furnace`; the old one is not kept);
  - the server config section `smelter` is now `electric_furnace` (`electric_furnace.alloyEnergyPerOperation`,
    `furnaceEnergyPerThreeItems`, `speedByLevel`, `furnacePowerByLevel`, `alloyPowerByLevel`,
    `externalAlloyRecipeTypes`): custom values under `smelter` are dropped and the defaults return;
  - KubeJS scripts and datapacks that name the old block, recipe or config keys need the new names; the recipe types
    (`alloying`, `tag_smelting`, `tag_blasting`) did not change;
  - translation keys, sounds and textures of the machine moved to `electric_furnace`.
- 🎨 **New mod logo.** The mod list shows the Dimensional Flux Miner logo (the split teal and violet cube with the
  name), and Catalogue's list shows the cube alone as the mod's icon.

## 0.2.2 — first release (since 0.2.1-beta.3)

### ✨ Added

- 🚀 **Ad Astra planets.** The Basic Core no longer drains the planets or the orbits (new dimension type tag
  `#dimensionalfluxminer:corruption_blocked`); there the Miner runs on Matter Injection. Each planet takes its own
  stone like the Overworld stone (0.5 DM, cobblestone 0.3), plus the blocks of other dimensions it generates:
  soul soil on the Moon; basalt, blackstone and magma blocks on Mercury and Venus; deepslate on Glacio. Also Mars
  conglomerate (0.3), Venus infernal spire blocks (0.5), Glacio permafrost (0.1, like dirt) and the Moon, Mars and
  Venus sands (0.3, like sand). Each block counts only on its own planet; obsidian counts everywhere.
- 👻 **Assembly preview with real blocks.** Holding a Miner Terminal shows the whole machine as see-through blocks
  where it would be built, facing you. Once the terminal is placed, the missing parts stay visible the same way (the
  next one pulses, a red outline where a block is in the way) until the machine forms; it no longer fades after 30
  seconds. Right-clicking the terminal still places the next part from your inventory, and a click with no part to
  place hides or shows the preview.
- ⚙️ **The Dimensional Crusher is now the Mechanical Crusher** (*Triturador Mecânico*). Its ID changed to
  `dimensionalfluxminer:mechanical_crusher`. ⚠️ The old `dimensional_crusher` ID is gone: crushers placed or kept in
  older worlds disappear, so craft them again. Datapacks and scripts that name the old recipe ID
  (`dimensionalfluxminer:dimensional_crusher`) need the new one.
- 🔵 **Energy is always light blue**, the color of the energy bar: the energy faces and tab of the Side Configuration
  were green.
- 📖 **A more complete guide.** Two new chapters: **Automation and logistics** (Side Configuration colors, Auto
  Input/Eject per material, redstone modes, cables on the Miner's ports, Logistics Networks nodes and the Smelter's
  alloy inputs, tick accelerators) and **Why did my machine stop?** (every Terminal and machine warning with its fix).
  New pages on breaking a machine, which core to craft first, the Drain needing loaded chunks, the Miner's filter, the
  Smelter's Inputs 1-3, Liquid Experience with other mods' pipes, alloys from other mods, lifeless worlds and the claim
  and spawn protections against Dimensional Death. The progression path starts with getting an energy source, and the
  part list and matter table were corrected. Long tables continue on the next page with their header, and mod
  integrations show as a short compatibility box that opens its full description.
- 🟫 **Terracotta and grass blocks** are matter in the Overworld: every terracotta (plain and the 16 colors) 0.5 DM,
  grass blocks 0.2 DM. On the guide's dimension pages every slot now cycles through a block family (stone and its
  variants, deepslate and its variants, dirt and grass, sand and red sand, the terracottas, the ores; the same for
  the Nether and the End), so the reader sees which families count, not a single item.
- 🏖️ **Sand and red sand** are now matter in the Overworld (0.3 DM). Blocks made from them (sandstone, glass) follow
  the variant rule.
- 🔗 **Logistics Networks on the Alloy Smelter in an Alloy mode.** A node side that receives items feeds the three
  inputs by default. It stays locked, but a click switches it through all lanes, lane 1, lane 2, lane 3 and back. A second node side
  means single lanes: the first side moves to lane 1 and the new one to lane 2, a third goes to lane 3. Taking
  another side's lane swaps them, and removing a side moves the others down to close the gap. A lane set by hand
  before the node is kept.

### 🔄 Changed

- 📖 **Guide reviewed**: shorter, more direct texts, repeated information removed (the Miner's redstone is explained
  once, in Automation and logistics) and the steel recipe now says it needs a mode with alloys.
- 🧱 **Miner middle layer.** The four corners of the middle layer are now Steel Chassis instead of Ventilation Units
  (6 Steel Chassis and 5 Ventilation Units in total). ⚠️ Miners built with the previous layout come apart when the
  world loads: their items drop and the blocks return to loose parts, ready to be rebuilt.

## 0.2.1 — unreleased (since 0.2.0-beta.4)

### ✨ Added

- ⛏️ **New Miner model and nine configurable ports.** The formed Miner has a new model and textures. Its base now has
  nine port faces (three on each side, three at the back), set in the new **Side Configuration** tab (left side, on
  top, as on the Crusher and Smelter):
  - one face for the **Item Output** and, with the Stabilized Core, one for the **Matter Input**; both may share a face,
    drawn half orange, half violet;
  - clicking a face offers the free role first, then both, then the role taken from another face (Item Output on
    one face: the next face goes Matter Input, both, Item Output);
  - **energy** enters through any face by default, and a blue port appears where a cable touches it; faces picked by
    hand are the only ones that take energy and stay visible; the clear button returns to the default;
  - **Auto Input / Auto Eject** moved into the Side Configuration;
  - the ports are painted in code: energy in the blue of the energy bar, Item Output orange, Matter Input violet.
- 🔗 Logistics Networks support: a node on a Miner port sets the port itself (a sending item channel takes the Item
  Output, a receiving item channel the Matter Input with the Stabilized Core, a receiving energy channel an energy
  face), reaches it from any side and locks it in the Side Configuration until the node is removed. The node's box
  is hidden (its wrench still shows it) and the port gets a thin frame in the network's color. On the Crusher and
  the Alloy Smelter, the side each node channel uses gets the route it needs and is locked in the Side Configuration;
  the node keeps its own look.
- 🔌 Dynamic Miner ports for any cable or pipe: a cable that keeps pulling items from a port face gets the Item
  Output there, one that keeps pushing Matter (Stabilized Core) gets the Matter Input. The face is locked in the Side
  Configuration while the cable stays active and is freed a few seconds after it stops; the role stays.
- 🔎 The Miner's filter has a search box (ore name in your language or family key; marks are kept), and each
  family's tooltip shows the ore's name.
- 🔒 Until a core is inserted, only the Core slot of the Miner works: settings, upgrades and the output stay locked,
  and the terminal asks for a core.
- 🟪 **Corrupted Terracotta**: Dimensional Death now turns every terracotta (plain, colored and glazed) into it; it
  counts as terracotta in recipes and tags. Calcite, dripstone blocks, Create's asurine and AE2's sky stone now
  corrupt into Corrupted Stone.
- 🛡️ **Claims protect against Dimensional Death.** With **FTB Chunks** or **Open Parties and Claims** installed (both
  optional), the Basic Core corrupts only unclaimed land or claims its owner may build in; a claim of someone else, or a
  check that fails or cannot decide, is left untouched and gives no DM. Every block of a column (terrain, water,
  plants, both halves of tall plants) is checked before anything changes, and an authorized column still gives 64 DM.
  Corrupted Water no longer flows or sinks across a claim border, even long after the Miner ran.
  - New server config: `corruption.enabled` (off = the Basic Core gets no matter), `corruption.blockedDimensions`,
    `corruption.respectSpawnProtection` (on), `corruption.protectedRegions` and `corruption.claimFailurePolicy`
    (`deny`: no corruption while an installed claim mod cannot be queried; `ignore`).
- 🕳️ **The void of the End.** Where few ore families are born (by default only the End), part of the Miner's attempts
  find nothing: they still cost their energy and 2 DM, and the ores share the rest (an End with a single modded ore no
  longer gives 100% of it). The void is 97% with one family and shrinks geometrically: about 93%, 83% and 58% with two,
  three and four, none from five families on. Datapacks set it per dimension with an entry
  `{"dimension", "empty_share", "min_families", "curve": "geometric" | "linear" | "step"}` in
  `dimensional_miner_resources`; the vanilla End, with no ores, still shows no resources. The Miner's details show the
  void chance.
- 🎚️ **Speed and energy of every level for modpacks.** New optional server config tables of all ten levels:
  `miner.speedByLevel`, `crusher.speedByLevel` and `smelter.speedByLevel` set the operations per tick of each level,
  and `miner.powerByLevel`, `crusher.powerByLevel`, `smelter.furnacePowerByLevel` and `smelter.alloyPowerByLevel` set
  its FE/t. They are empty by default, so nothing changes for players; a table that does not list the ten levels is
  ignored with a warning. Guide tables and machine screens follow them.
- 🟣 **Every terrain conversion of Dimensional Death is a datapack tag.** New tags `corruptible_dirt` (dirt →
  Corrupted Dirt), `corruptible_grass` (grass block → Corrupted Grass) and `corruptible_flowers` (flowers → wither
  rose) join the stone, sediment, terracotta and weed tags: the tag a block is in chooses the corrupted block that
  replaces it. Defaults are unchanged; only water stays fixed.
- 🔁 **Automation per material on the Alloy Smelter.** Items and Liquid Experience are automated apart: the item tab
  of the Side Configuration keeps OFF / Auto Input / Auto Eject / both, and the experience tab has its own Auto Eject,
  switched on and off by itself (liquid XP is only extracted, so it has no Auto Input). Existing Smelters keep ejecting
  XP if their Auto Eject was on.
- 📜 **KubeJS support (optional).** Everything the server configuration and the datapacks change can now come from
  a KubeJS server script, applied with `/reload`; without KubeJS nothing changes:
  - the five recipe types: `event.recipes.dimensionalfluxminer.crushing`, `ore_crushing`, `alloying`, `tag_smelting`
    and `tag_blasting`, with functions such as `.resultTag()`, `.byproduct({id, count, chance})` and `.xp()`;
  - `DimensionalFluxMinerEvents.config`: any option of `dimensionalfluxminer-server.toml`, with the same limits; a
    script value wins over the file without being written to it, and the players' guide shows it;
  - `DimensionalFluxMinerEvents.matterValues`: Dimensional Matter values of items and tags, per dimension, or removed;
  - `DimensionalFluxMinerEvents.resourceProfiles`: Resource Profile entries and void rules, in the datapack format,
    winning over the datapacks;
  - the mod's block and entity tags through KubeJS's own `ServerEvents.tags`.
  See the new KubeJS part of the [Customization Guide](docs/CUSTOMIZATION.md#15-kubejs-scripts).
- 📚 New documentation: the [Customization Guide](docs/CUSTOMIZATION.md) (every server option, datapack format,
  limit and example), [docs/BALANCE.md](docs/BALANCE.md) (every balance number) and
  [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) (code layout, tests, development rules). The README links to them.

### 🔄 Changed

- 📖 **Guide reviewed**: shorter, more direct texts, repeated information removed (the Miner's redstone is explained
  once, in Automation and logistics) and the steel recipe now says it needs a mode with alloys.
- 🧱 **New Miner assembly.** The bottom layer has 7 Dimensional Ports around a Steel Chassis (and the terminal); the
  middle layer has glass on both sides and a Steel Chassis at the back. ⚠️ Miners built with the old layout come apart
  when the world loads: their items drop and the blocks return to loose parts, ready to be rebuilt.
- ⚡ **Fixed energy cost per operation.** Every operation costs the same FE at every speed, so a faster speed asks
  for more FE/t in exactly the same proportion (no discount, no penalty; the Miner's double cost at speeds 6–9 is gone).
  Production per speed is unchanged.
  - Miner: 200 000 FE per attempt (filtered and lost attempts included): 2 500 FE/t at speed 1 up to 12 800 000 FE/t
    at speed 10.
  - Crusher: 20 000 FE per input item (10 000 with the upgrade), not per product: 100 → 1 280 000 FE/t.
  - Alloy Smelter: the cost follows the job really done. Smelting: 50 000 / 3 FE per item, only on the lanes that
    work (250 FE/t at speed 1 with three lanes). Alloy: 30 000 FE per execution of one unit of each ingredient; a
    recipe asking for two units of an ingredient costs twice that (150 FE/t at speed 1 for a 10 s recipe). The
    upgrade halves both.
  - Fractions of FE are carried from tick to tick (no rounding drift), and the work in progress and that fraction
    survive a save and reload. Without enough FE a machine slows down in proportion and never works for free.
  - **Server config migration:** the old `miner/crusher/smelter.minimumFEPerTick` and `maximumFEPerTick` keys are
    replaced by `miner.energyPerAttempt`, `crusher.energyPerOperation`, `smelter.alloyEnergyPerOperation` and
    `smelter.furnaceEnergyPerThreeItems`. A custom power curve cannot be carried over: NeoForge removes the old keys
    (with a warning in the log) and the new costs start at their defaults. `miner.minimumProductionRate` and
    `maximumProductionRate` are kept.
- 🌀 **Dimensional Matter with the Efficiency Upgrade.** Every item in the Matter Input now gives `+ min(value, 0.2 DM)`
  instead of a flat +0.5 DM: dirt 0.1 → 0.2, cobblestone 0.3 → 0.5, stone 0.5 → 0.7, obsidian 1.0 → 1.2. Base values,
  the 5 000 DM buffer and the 2 DM per attempt are unchanged.
  - An ore the Miner can make in that dimension never gives back more than 2 DM (emerald and ancient debris stay at
    2 DM with the upgrade), so reinjecting the output can never create matter.
  - Recipe variants with the upgrade are worth their share of the upgraded block, so cutting a block into slabs no
    longer multiplies the bonus (a stone slab: 0.2 → 0.3 DM, two slabs never beat one stone).
  - A variant worth less than 0.1 DM per piece is no longer rounded up to 0.1 DM: coarse dirt (2 dirt + 2 gravel → 4)
    is not matter any more.
  - The filter recovery keeps its own rule: `min(value + 0.5, 2) DM`.
- ⚖️ **Ore distribution of the Miner.** Family weights now use the generation score to the power of 0.75 instead of a
  square root: every family is still present, but rare and endgame ores no longer get an outsized share. Vanilla
  Overworld diamond 7.6% → 5.3%, emerald 6.5% → 4.2%, iron 26.5% → 34.4%; Nether ancient debris 7.6% → 3.2%. Datapack
  share overrides are unchanged.
- 🚀 **Performance** (same production, energy, DM and corruption): the Miner's attempt loop allocates half as much and
  runs about twice as fast at speed 10 (one slot search per result instead of a simulated and a real insertion, one
  "changed" mark per cycle, a cached production curve, rolls by binary search with identical results); the survey
  checks columns without building a full plan and keeps its queue unboxed; claim checks ask a chunk-based claim mod
  once per chunk and read the server rules parsed once; the Alloy Smelter remembers furnace recipes per item, which
  makes automated insertion about five times cheaper.
- 🧩 Internal cleanup with no gameplay change: the Miner's output, matter buffer, attempts and metrics, the Alloy
  Smelter's energy, recipe caches and output planning, and the Corrupted Water conversion now live in their own
  classes. Saves, NBT and IDs are unchanged.

### 🐛 Fixed

- 🧪 **Cognition**: the Experience Obelisk now takes the Electric Furnace's Liquid Experience out of the box (same
  20 mB per experience point); nothing to configure.
- Alloy Smelter speed: speed 10 is **64 operations per lane per tick** (192 for the three furnace lanes, 64 standard
  alloys), no longer 192 per lane. Speed 10 uses 3 200 000 FE/t smelting with three lanes and 1 920 000 FE/t on alloys.
- Alloy Smelter slots hold at most **64 items** each, inputs and outputs alike, like every other machine slot.
- The Miner only finds the ore variants that can generate in its dimension. A vein that lists one variant per stone
  (stone, deepslate, netherrack, end stone, a modded stone) now only counts the variants of the stone the dimension's
  terrain is made of: in All the Mods' The Other it finds the Other ores, not the Overworld or End ones.
- Allthemodium's Unobtainium is rare in the End again: it is fixed at 0.1% of the End's attempts (it came out at about
  0.7%). Resource files now accept `neoforge:conditions`, so this entry only loads with Allthemodium installed.
- EvilCraft's Dark Ore shows up in the Miner: it had no Crusher product (EvilCraft does not tag the Dark Gem by
  material), so its family was dropped. It now crushes into 2 Dark Gems (3 with the upgrade).
- Carry On can no longer pick up the blocks of a formed Miner (loose parts still can).
- A thin see-through line at the top of the Miner's back wall, seen from the front, is closed.
- A Miner copied and pasted with Building Gadgets no longer comes out invisible: pasted blocks come back loose and
  the machine forms again once the paste is complete.

### 🧪 Tests

- New GameTest suites for the energy per operation and the ten speeds, the level tables, the Smelter's 64 per lane,
  Dimensional Matter with the upgrade, ore distribution and the void, claims and server protections, the corruption
  tags, the exact equivalence of every optimization, and the Smelter's automation per material (including old saves);
  JUnit tests for the matter math, the ore weights, the void curve and the level tables. An opt-in benchmark
  (`DFM_BENCHMARK=1`). 125 GameTests in total.

## 0.2.0 — unreleased (since 0.2.0-beta.2)

### ✨ Added

- 📖 **Dimensional Flux Guide**: a new book, earned with your first Pure Steel (more copies: book + Pure Steel +
  Reinforced Eye of Ender, shapeless).
  - A 3D book model that stands upright; using it opens the book in the hand with an animation, it stays half
    open while you read, a leaf turns in your hand with every page and it closes when you leave the guide.
  - The guide is a real book: presentation and clickable contents on the first spread, chapters running page after
    page, page-turn animation and sounds, a violet ribbon back to the contents.
  - 9 chapters: introduction, materials and recipes, Dimensional Crusher, Alloy Smelter, building the Miner (with a
    rotatable 3D view, layer by layer, loose parts or formed), running the Miner, dimensions (what each dimension
    accepts and which core works there), speed and the Efficiency Upgrade, Dimensional Death.
  - Live data: crafting recipes from the server, speed tables and matter values from the server configuration and
    datapacks; item tooltips and buttons to the EMI / JEI recipes.
- 🏆 **20 advancements**, from the first Crusher to half of the drain area corrupted. "Forged in the Flux" (first Pure Steel)
  gives the guide; the hidden "World Breaker" rewards a Dimensional Efficiency Upgrade.
- ⛏️ The Miner now finds the ores of **Malum** (soulstone, brilliance, blazing quartz, cthonic gold, natural quartz)
  and all ores of **Forbidden Arcanus** (runic stone and its variants, Stella Arcanum); the Crusher doubles them
  into their own drops, except Stella Arcanum, which always gives a single Stellarite Piece.
- 🧱 New matter for the Stabilized core: in the Nether, glowstone, soul sand and soul soil (1 DM), nether bricks
  (1.5 DM), nylium and magma blocks (0.5 DM); **obsidian** (1 DM) in any dimension; with **Allthemodium**, ancient stone
  (0.5 DM) and ancient dirt (0.1 DM) in The Other.
  In the End, purpur blocks (0.5 DM) and the dragon egg (10 DM). Blocks made from accepted blocks in a stonecutter, a furnace or a crafting grid
  (polished, smooth, bricks, cracked, mossy, stairs, slabs, walls..., modded ones included) are accepted in the same
  dimension, worth the blocks spent divided by the items made.
- 🔥 With **Create** installed, the Alloy Smelter makes **Andesite Alloy** from one andesite and one iron or zinc nugget.

### 🔄 Changed

- 📖 **Guide reviewed**: shorter, more direct texts, repeated information removed (the Miner's redstone is explained
  once, in Automation and logistics) and the steel recipe now says it needs a mode with alloys.
- ⚡ **New energy costs.** Miner: 2 500 FE/t at speed 1 up to 5 000 000 FE/t at speed 10; speeds 1–5 follow the
  geometric scale and speeds 6–9 cost double, so running fast is paid for (production per speed is unchanged).
  Crusher: 1 500 → 1 000 000 FE/t. Alloy Smelter: 2 500 → 2 000 000 FE/t. Existing worlds keep the values in their
  server config.
- 🔩 The mod's steel is now **Pure Steel** (*Aço Puro*): it no longer shares the common steel tags, and the mod's
  recipes only take Pure Steel, so steel from other mods cannot skip the Crusher and the Smelter.
- 💧 **Corrupted Water no longer waters land plants**: farmland next to it stays dry and sugar cane cannot grow beside
  it. Kelp and seagrass still live in it.
- ☠️ The corruption is now called **Dimensional Death** (*Morte Dimensional*) in game.
- 🏷️ The JAR name now includes the Minecraft version (`dimensionalfluxminer-<minecraft>-<version>.jar`).
- 🚢 Releases: tags may carry the Minecraft line (`v0.2.0-beta.3+1.21.1`), alphas and betas take their version from
  the tag, and a release must come from the branch of its Minecraft line (`mc/<version>`).
- 📘 README rewritten and reorganized.
- 🧹 Texture cleanup: each machine now reads its static textures from a single atlas holding only the regions its
  model uses (Alloy Smelter, Crusher, Miner); animated and state-dependent textures stay separate. Unused textures,
  models and OBJ geometry were removed (196 → 138 textures).

### 🐛 Fixed

- 🧪 **Cognition**: the Experience Obelisk now takes the Electric Furnace's Liquid Experience out of the box (same
  20 mB per experience point); nothing to configure.
- The Matter Input no longer takes ores of another dimension: an ore only becomes DM in a dimension where that exact ore
  generates (Overworld diamond ore is refused in the Nether), through the port and through the automatic input alike.
- A newly built Miner no longer lights up and plays its power-on sound before it receives any energy.
- EMI no longer reports the mod's block and entity tags as untranslated.

### 🧪 Tests

- New GameTests: guide recipe, advancement and reward loading, cobblestone counting, Corrupted Water never hydrating
  farmland or sugar cane (with water controls), an unpowered new Miner staying gray, Pure Steel not being common steel,
  Malum and Forbidden Arcanus ores, Create andesite alloy, matter accepted only in its own dimension. New JUnit tests for the "1 000 operations per second for
  5 seconds" streak. 70 GameTests in total.
