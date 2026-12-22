---
icon: sword
---

# PvPManager

With [PvPManager](https://www.spigotmc.org/resources/pvpmanager.10610/) or [PvPManagerLite](https://www.spigotmc.org/resources/pvpmanager-lite.845/) you can prevent players from using bags, while engaged in active PvP, or are flagged for PvP.

{% code overflow="wrap" %}
```yml
// plugins.yml
plugins:
 PvPManager:
  enabled: true
  # Can players use bags when in pvp combat?
  tagged: false
  # Can players use bags if they have pvp on?
  pvp: false
  # Message sent to the player, if they can't use the bag.
  message: '&cYou cannot use this while in PvP.'
```
{% endcode %}
