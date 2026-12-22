---
icon: box-isometric
---

# Nexo

HavenBags support using Nexo items.\
Say we have a custom bag items in Nexo with the id 'small\_backpack'; we can use that directly in HavenBags' own configs.

{% code overflow="wrap" %}
```yml
// config.yml
bag:
  type: ITEM
  material: 'nexo:small_backpack'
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
    - nexo:blue_rose
```
{% endcode %}

Or even in the weight of items.

{% code overflow="wrap" %}
```yml
// weight.yml
stone: 2.5
nexo:compacted_stone: 22.5
```
{% endcode %}
