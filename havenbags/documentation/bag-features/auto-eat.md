---
icon: carrot
---

# Auto-Eat

When a player’s hunger changes, Auto-Eat checks their bags for configured food and consumes a serving if it can restore hunger without exceeding the hunger bar.

Food is taken from the bag’s contents.

If enabled, the player will burp after auto-eating.

Players can set what items to eat using the <a href="../plugin-features/features-gui.md" class="button primary small" data-icon="arrow-up-right-from-square">Features GUI</a>

{% code overflow="wrap" %}
```yml
# Should bags be able to automatically eat food in the bag?
# Based on what is in the bag's food list.
auto-eat:
  enabled: true
  # InventoryType used for the GUI. Must be a valid InventoryType.
  # Ideally use either HOPPER or DISPENSER/DROPPER, as they are small and simple.
  size: DISPENSER
  sound: true # Should we play the eating sound when eating food from the bag?
```
{% endcode %}
