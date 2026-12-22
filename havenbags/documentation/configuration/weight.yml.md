---
icon: weight-hanging
---

# weight.yml

{% code overflow="wrap" %}
```yml
## NOTE: Any bags without a weight limit, will be given the default limit, or per size.
## You can manually set weight limits using /havenbags weight <limit>.
## (Bags without limits have to be used to apply default limits)

# Define how heavy items are.
# This list is not sorted alphabetically, but instead by type.
# Planks, beds, and so on, are all grouped.

# Do bags have a weight limit?
enabled: false

# Default weight limit.
weight-limit: 3500

# Weight limits per bag size.
# (Overwrites 'weight-limit')
weight-per-size: true
weight-size-9: 1300
weight-size-18: 2400
weight-size-27: 3500
weight-size-36: 4600
weight-size-45: 5700
weight-size-54: 6800

# Additional lore shown on items in the bag, showing their weight.
# Placeholders:
# %weight%
# Requires ProtocolLib.
weight-tooltip: '&7Weight: &f%weight%'

# Can players become over-encumbered?
over-encumber:
 enabled: false
 # At what weight % should we encumber players?
 percent: 80
 # What effects should we give the player?
 # Format: EFFECT:LEVEL
 # https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/potion/PotionEffectType.html
 effects:
  - SLOWNESS:1
 # Message sent to the player when they become over-encumbered.
 message: '&cYou feel over-encumbered.'
 # Message sent to the player when they stop being over-encumbered.
 not: '&aYou feel lighter.'

# Show current and max weight on the bag's tooltip.
# Placeholders:
# %bar% ----- [⬛⬛⬛⬛⬛⬛⬜⬜⬜⬜] (Looks better in-game)
# %weight% -- Current weight.
# #limit% --- Weight limit.
# %percent% - Weight percent.
#weight-lore: 'Weight: %weight%/%limit% (%percent%)'
weight-lore: '&7Weight: %bar% &7%percent% (%weight%/%limit%)'

# Length of the bar.
bar-length: 10

# Style of the bar. (1 character only)
bar-style: '⬜'
fill-style: '⬛'

# Start and end of the bar.
bar-start: '['
bar-end: ']'

# Set the colors of %bar%.
# Supports Hex colors.
bar-color: '&7'
fill-color: '&e'

# Show 'weight-lore' above the player's action bar, when an item is picked up.
weight-text-pickup: true

# Message sent when the weight limit is reached, and no items can be added.
# Placeholders:
# %item% ------------- Item name.
# %weight% ------ Item attempted to be put in the bag.
# %remaining% - Remaining weight the bag can carry.
bag-cant-carry: '&cCannot carry any more items.\n%item% weighs %weight%, but you can only carry %remaining%.'

### Item/Block Weight
# If you want to help create more realistic or better weights,
# please post on the plugin github, what you think the weights should be like. :)
# Note: These values are not validated, so if any are removed, they may cause issues.
STONE: 2

# Base weight for any items not listed.
default-weight: 1

## Want specific CustomModelData to have custom weight?
# You can do MATERIAL-CMD, like:
STONE-12345: 100

# Supports Nexo by doing 'nexo:id'.
# nexo:nexo-id
# oraxen:oraxen-id
# craftengine:craftengine-id

GRANITE: 2
POLISHED_GRANITE: 2
DIORITE: 2
POLISHED_DIORITE: 2
...
```
{% endcode %}

{% hint style="info" %}
The file proceeds to list a total of 1514 lines, only showing \~100 lines.
{% endhint %}

{% include "../.gitbook/includes/for-custom-item-use-please....md" %}
