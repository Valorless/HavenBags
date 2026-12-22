---
icon: down-to-bracket
---

# Auto-Pickup

Auto-Pickup sends eligible items directly into a bag instead of leaving them in your inventory.

Each bag uses a filter to determine which items it accepts, and filters can include supported custom items.

Depending on the server’s configuration, Auto Pickup can also move matching items from your inventory into your bags.

{% hint style="info" %}
Auto-pickup will continue to pick up items, even if your inventory is full.
{% endhint %}

<table data-view="cards"><thead><tr><th></th><th data-hidden data-card-cover data-type="image">Cover image</th></tr></thead><tbody><tr><td></td><td><a href="https://i.gyazo.com/d961edb36b10ac950092095668f4b63a.gif">https://i.gyazo.com/d961edb36b10ac950092095668f4b63a.gif</a></td></tr><tr><td></td><td><a href="https://i.gyazo.com/7946c32446da25a5f2b8285a3b3dab1b.png">https://i.gyazo.com/7946c32446da25a5f2b8285a3b3dab1b.png</a></td></tr><tr><td></td><td><a href="https://i.gyazo.com/9ba5ab6850c64e517f22009f2395169c.png">https://i.gyazo.com/9ba5ab6850c64e517f22009f2395169c.png</a></td></tr></tbody></table>

Players can set what filter to use using the <a href="../plugin-features/features-gui.md" class="button primary small" data-icon="arrow-up-right-from-square">Features GUI</a>, or the associated command `/havenbags autopickup <filter>`

{% code overflow="wrap" %}
```yml
# Can bags automatically pick up drops?
auto-pickup:
  enabled: true
  sound:
    key: 'ENTITY_ITEM_PICKUP'
    volume: 0.8
    pitch:
      min: 1.05
      max: 1.25
  # Should Auto-Pickup put items from the inventory into the bag as well?
  inventory:
    enabled: true
    events:
      onBlockBreak: true # For effect like "Teleport Drops" from AdvancedEnchants or EliteEnchants.
      onItemPickup: true # To add existing items in the inventory to the bag.
```
{% endcode %}

{% hint style="info" %}
For auto-pickup filters, please refer to [filtering.yml.md](../configuration/filtering.yml.md "mention")
{% endhint %}
