---
icon: display
---

# Player GUI

Give players access to restore or delete their own bags, lessening the load on staff from players constantly asking.

{% code overflow="wrap" %}
```yml
# GUI where the players can restore or delete their own bags.
player-gui:
  enabled: false
  # Can players restore their own bags?
  self-restore: true
  # Can players delete their own bags?
  self-delete: true
```
{% endcode %}

This GUI is accessed through the command `/havenbags gui` for regular players.\
For admins with the permission `havenbags.gui`, it will instead open the <a href="admin-gui.md" class="button primary small" data-icon="arrow-up-right-from-square">Admin GUI</a>

Check out the Insurance feature related to this

{% content-ref url="insurance.md" %}
[insurance.md](insurance.md)
{% endcontent-ref %}
