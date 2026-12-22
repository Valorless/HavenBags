---
icon: trash-can
---

# Auto-Void

Auto-Void destroys items that match a bag’s void list instead of storing them.

It applies during Auto Pickup, so the item must first match the bag’s pickup filter, and the server-wide Auto-Void setting must be enabled.

Players can set what items to void using the <a href="../plugin-features/features-gui.md" class="button primary small" data-icon="arrow-up-right-from-square">Features GUI</a>

{% hint style="danger" %}
_Voided items cannot be restored_
{% endhint %}

{% code overflow="wrap" %}
```yml
# Should bags be able to automatically void items picked up?
# Based on what is in the bag's void list.
auto-void:
  enabled: true
  # InventoryType used for the GUI. Must be a valid InventoryType.
  # Ideally use either HOPPER or DISPENSER/DROPPER, as they are small and simple.
  size: HOPPER
  # Should we play the void sound when voiding items from the bag?
  sound:
    enabled: true
    key: 'BLOCK_LAVA_EXTINGUISH'
    volume: 0.3
    pitch: 1.0
```
{% endcode %}
