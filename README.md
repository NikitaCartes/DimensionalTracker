## Dimensional Tracker

Server-side Fabric, NeoForge and Forge 1.20.1 mod that colors nicknames based on the dimension a player is in.  
Compatible with VT AFK Display, [Sessility](https://modrinth.com/mod/sessility) Mod and [Text Placeholder API](https://modrinth.com/mod/placeholder-api)

This mod utilizes vanilla scoreboard teams to color nicknames and provide optional placeholders.  
Placeholders require [Text Placeholder API](https://modrinth.com/mod/placeholder-api) and are available on Fabric only.

#### [CurseForge](https://legacy.curseforge.com/minecraft/mc-mods/dimensional-tracker), [Modrinth](https://modrinth.com/mod/dimensionaltracker), [My Discord](https://discord.gg/UY4nhvUzaK)

## Customization  
With default settings:  
Dark Green = Overworld  
Dark Red = The Nether  
Dark Purple = The End  

Config file is located in `config/DimensionalTracker.properties`.

#### Team configuration
If you don't want to be detected, simply join a different team.  
You can modify your team's color, add a prefix or suffix using the standard Minecraft [`/team` command](https://minecraft.wiki/w/Commands/team).  

To add support for non-vanilla dimensions, create a team named `dimTracker.<namespace>_<dimension_name>`:
   - `minecraft` namespace is stripped: `minecraft:overworld` -> `dimTracker.overworld`
   - other namespaces are joined with `_`, `/` becomes `_`: `mymod:arena` -> `dimTracker.mymod_arena`, `mymod:deep/dark` -> `dimTracker.mymod_deep_dark`

#### Placeholder Configuration (Fabric only)
Dimensional Tracker provides three placeholders:
   - `%dimensional-tracker:dimension_color%`: The color of the dimension the player is in
   - `%dimensional-tracker:dimension_name%`: The name of the dimension the player is in
   - `%dimensional-tracker:dimension_id%`: The id of the dimension the player is in
You can configure the placeholders in the config file.

#### Time statistics (Fabric only)
With [Polymer](https://modrinth.com/mod/polymer) installed, Dimensional Tracker counts the time that each player spends in each dimension.  
Each dimension gets the statistic `minecraft.custom:dimensionaltracker.time_<dimension>`.  
To see the values, use `/polymer stats minecraft:custom` or a scoreboard objective with this criterion.  
To count a non-vanilla dimension, add `<namespace>_<dimension_name>.name` to the config file.  
Set `enable-time-stats=false` to disable the statistics.

## Why this mod instead of datapacks?  
Because of how datapacks work they should check dimensions every tick. It's okay for singleplayer, but on servers it can cause lag.  
In testing, I saw that it can take up to 30% of MSPT for 10 players:
![img.png](datapack.webp)

## Example of how it works using Immersive Portals

![image.webp](image.webp)