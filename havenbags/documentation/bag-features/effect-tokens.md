---
icon: wand-magic-sparkles
---

# Effect Tokens

Effect tokens can be applied to bags in order to give players potion effects, while carrying the bag.

Effects are defined within `effects.yml`

{% code overflow="wrap" %}
```yml
effects:
 # effect name, as shown when typing the command.
 dragonscale:
  # Display name, shown in the bag's lore.
  displayname: '&6Dragon Scale'
  # potions that this effect will give.
  # https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/potion/PotionEffectType.html
  # Effects are often refreshed, so things like absorption may be a bad idea.
  potions:
   'FIRE_RESISTANCE': 1
   'RESISTANCE': 1
   
 herosblessing:
  displayname: '&aHero''s Blessing'
  potions:
   'HERO_OF_THE_VILLAGE': 1
   'STRENGTH': 2
```
{% endcode %}

The style of the tokens can be defined in the file `config.yml`

{% code overflow="wrap" %}
```yml
effects:
  refresh-rate: 100 # How often the task should run. 100 ticks = 5s.

token:
  effect:
    displayname: '&eEffect Token'
    material: PLAYER_HEAD
    # Supports Nexo by doing 'nexo:id'.
    # nexo:nexo-id
    # oraxen:oraxen-id
    # craftengine:craftengine-id
    # base64 texture for PLAYER_HEAD material, can also be a value from textures.yml.
    texture: 'eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNmMzNGQxMmY3YWM5MzliMTE1MWQxMjE0NmQwMjM5ZWYwMTg4ZTQwM2VlMTk2NmQzZGIxOTllNjY0ZmYzODI4MyJ9fX0='
    custommodeldata: 0 # 0 to ignore
    itemmodel: ''
    # Placeholders:
    # %effect% - Name of the effect found in effects.yml.
    lore:
      - '&7Combine with a bag in a fletching table to apply.'
      - '&7Effect: &e%effect%'
      # You can add extra lore in-game, with things such as effect effects.
```
{% endcode %}

{% include "../.gitbook/includes/for-custom-item-use-please....md" %}
