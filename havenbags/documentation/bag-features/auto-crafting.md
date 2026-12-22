---
icon: hammer-crash
---

# Auto-Crafting

Auto Craft condenses groups of nine matching items into a crafting result when a valid recipe exists.

For example, nine iron ingots can become an iron block.

Items without a matching recipe remain unchanged; crafted items that cannot fit in the bag are dropped at the player’s location.

```yml
# Should bags be allowed to auto-craft items in it?
# This will attempt to craft any 3x3 recipe, and put the result in the bag.
# This will automatically sort the items in the bag.
auto-craft:
  enabled: true
```

