---
icon: chevrons-up
---

# Bag Upgrades

Define regular or custom items,\
which players can use to upgrade their bags.

<figure><img src="https://i.gyazo.com/36f5f96890158dc4492bf1d60a6b2581.png" alt=""><figcaption></figcaption></figure>

Upgrade items can be defined in the file `config.yml`

{% code overflow="wrap" %}
```yml
# Bag Upgrades
upgrades:
  # Can players upgrade bags?
  enabled: false
  # Should bags keep their texture or upgrade to the next bag size?
  # (Ignored if 'bag-textures' is disabled)
  keep-texture: false
  # Bag upgrades.
  # <> = Optional
  # MATERIAL:AMOUNT:<CUSTOMMODELDATA>
  # nexo:nexo-id:AMOUNT
  # oraxen:oraxen-id:AMOUNT
  # craftengine:craftengine-id:AMOUNT
  from-9-to-18: EMERALD:5:90000
  from-18-to-27: DIAMOND:10:90001
  from-27-to-36: NETHERITE_INGOT:1:90002
  from-36-to-45: NETHERITE_BLOCK:1:90003
  from-45-to-54: END_CRYSTAL:1
```
{% endcode %}

{% include "../.gitbook/includes/for-custom-item-use-please....md" %}
