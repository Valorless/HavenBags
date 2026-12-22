---
icon: box-isometric
---

# CraftEngine

HavenBags support using CraftEngine items.\
Say we have a custom bag items in CraftEngine with the id 'default:small\_backpack'; we can use that directly in HavenBags' own configs.

{% code overflow="wrap" %}
```yml
// config.yml
bag:
  type: ITEM
  material: 'craftengine:default:small_backpack'
```
{% endcode %}

In Auto-pickup filters.

{% code overflow="wrap" %}
```yml
// filtering.yml
filters:
 # Filter name, as shown when typing the command.
 plants:
  # Display name, shown in the bag's lore.
  displayname: '&aPlants'
  # Items that this filter will pick up.
  items:
    # Seeds
    - craftengine:default:blue_rose
```
{% endcode %}

Or even in the weight of items.

{% code overflow="wrap" %}
```yml
// weight.yml
stone: 2.5
craftengine:default:compacted_stone: 22.5
```
{% endcode %}
