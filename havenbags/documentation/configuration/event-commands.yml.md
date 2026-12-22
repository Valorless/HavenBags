---
description: Feature added in v1.44.0
icon: rectangle-terminal
---

# event-commands.yml

Event Commands allow you to run commands based on the various events called by HavenBags, including cancelling the opening of bags.

{% code overflow="wrap" %}
```yml
event-commands:
  # If enabled is set to false, all event commands will be ignored.
  enabled: false

  #Commands without /, as the slash is just for the client to know its a command, the server itself doesnt use slashes.
  # Triggers when the bag is opened and the player is sneaking. If the player isnt sneaking, it will trigger onBagOpen instead.
  onBagOpen-shift:
    - action:cancel # cancels the real opening
    - command@player:<command the player will use> # no slash either
    - command@player:spawn # example
    - command@console:msg %player% Doing a custom command

  # Triggers when the bag is closed.
  # onBagClose cannot use action:cancel, as it would cancel the saving of the bag contents, which is not desired.
  onBagClose:
    - command@console:msg %player% Closed the bag

  # Triggers when the bag is upgraded. This event is triggered after the upgrade is completed.
  # onBagUpgrade cannot use action:cancel, as it would cancel the upgrade itself.
  # This event has no -shift variant, as upgrading a bag is not affected by sneaking.
  onBagUpgrade:
    - command@console:msg %player% Upgraded the bag

  # Triggers when the bag is given a skin in the UpgradeGUI. This event is triggered after the upgrade is completed.
  # onBagSkin cannot use action:cancel, as it would cancel the upgrade itself.
  # This event has no -shift variant, as upgrading a bag is not affected by sneaking.
  onBagSkin:
    - command@console:msg %player% changed the bag skin

  # Triggers when the bag is given an effect in the UpgradeGUI. This event is triggered after the upgrade is completed.
  # onBagEffect cannot use action:cancel, as it would cancel the upgrade itself.
  # This event has no -shift variant, as upgrading a bag is not affected by sneaking.
  onBagEffect:
    - command@console:msg %player% changed the bag effect
```
{% endcode %}
