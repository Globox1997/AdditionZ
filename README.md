# AdditionZ
AdditionZ adds random features to the game.

### Installation
AdditionZ is a mod built for both the [Fabric Loader](https://fabricmc.net/) and [NeoForge](https://neoforged.net/).

- **Fabric:** requires [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api), [Cloth Config API](https://www.curseforge.com/minecraft/mc-mods/cloth-config) and [LibZ](https://www.curseforge.com/minecraft/mc-mods/libz) to be installed separately.
- **NeoForge:** requires [Cloth Config API](https://www.curseforge.com/minecraft/mc-mods/cloth-config) and [LibZ](https://www.curseforge.com/minecraft/mc-mods/libz) to be installed separately.

### License
#### Source Code
The source code in this repository is licensed under the MIT License.
See the LICENSE file for details.

#### Assets
All assets (including but not limited to images, audio, models, and other media)
are **All Rights Reserved** and may not be used, modified, or redistributed
without explicit permission from the copyright holder.

### Datapacks
AdditionZ provides a new recipe type for the fletching table where new recipes can get added.  
If you don't know how to create a datapack check out [Data Pack Wiki](https://minecraft.fandom.com/wiki/Data_Pack) website and try to create your first one for the vanilla game.  
The new recipe files have to be inside a recipe folder, just like vanilla recipes.  
An example for a recipe can be found below:  

```json
{
    "type": "minecraft:fletching",
    "top": {
        "item": "minecraft:flint"
    },
    "middle": {
        "item": "minecraft:stick"
    },
    "bottom": {
        "item": "minecraft:feather"
    },
    "addition": {
        "item": "minecraft:potion",
        "data": "{Potion:\"minecraft:harming\"}"
    },
    "result": {
        "item": "minecraft:tipped_arrow",
        "count": 6,
        "data": "{Potion:\"minecraft:harming\"}"
    }
}
```
Only the "addition" and "result" item can have nbt information.\
The "addition" field is not necessary!

Since v1.2.2 you can now change entity experience drops with a simple datapack.
File must be stored under `data/modid/entity_experience`.
```json
{
    "minecraft:zombie": 200,
    "minecraft:skeleton": 100
}
```

Since v1.3.5 you can now change the breeding experience with a simple datapack.
File must be stored under `data/modid/breeding_experience`.
```json
{
    "minecraft:cow": 5,
    "minecraft:chicken": 2
}
```

Since v1.3.5 you can now change the fishing experience with a simple datapack.
File must be stored under `data/modid/fishing_experience`.
```json
{
    "minecraft:cod": 5,
    "minecraft:saddle": 2
}
```

Since v1.3.5 you can now add villager trades with a simple datapack.
File must be stored under `data/modid/villager_trades`.
```json
{
  "toolsmith": {
    "1": [
      {
        "type": "buy",
        "item": "minecraft:coal",
        "price": 1,
        "count": 15,
        "maxUses": 16,
        "priceMultiplier": 0.05,
        "experience": 2,
        "playerExperience": 5
      },
      {
        "type": "sell",
        "item": "minecraft:stone_pickaxe",
        "price": 1,
        "count": 1,
        "maxUses": 12,
        "priceMultiplier": 0.05,
        "experience": 1,
        "playerExperience": 3
      }
    ]
  }
}
```

Professions can be namespaced to add trades to modded professions, e.g. `"mymod:blacksmith"`. Without a namespace `minecraft` is used.  
`"wandering_trader"` adds trades to the wandering trader. 
Instead of an array a level can be an object with `count` and `trades`. The villager then gets `count` random trades of that level instead of all of them.  
Each trade can have an optional `components` object which gets applied to the traded item. For `buy` trades the item of the player has to match these components.
```json
{
  "librarian": {
    "2": {
      "count": 1,
      "trades": [
        {
          "type": "sell",
          "item": "minecraft:enchanted_book",
          "price": 20,
          "components": {
            "minecraft:stored_enchantments": {
              "levels": {
                "minecraft:mending": 1
              }
            }
          }
        },
        {
          "type": "sell",
          "item": "minecraft:potion",
          "price": 5,
          "components": {
            "minecraft:potion_contents": {
              "potion": "minecraft:strong_healing"
            }
          }
        }
      ]
    }
  }
}
```
