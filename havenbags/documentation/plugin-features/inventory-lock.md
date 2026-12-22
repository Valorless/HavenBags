---
icon: lock
---

# Inventory Lock

{% code overflow="wrap" %}
```yml
# Should bags always remain in the player's inventory?
# Good to use alongside Soulbound, otherwise death will drop the item.
inventory-lock:
  enabled: false
  unbound: false
  bound: true
  unused: false
  used: true
```
{% endcode %}

<a href="../configuration/config.yml.md#inventory-lock" class="button primary" data-icon="arrow-up-right-from-square">config.yml #inventory-lock</a>
