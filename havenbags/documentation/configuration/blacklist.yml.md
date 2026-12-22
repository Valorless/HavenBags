---
icon: sliders
---

# blacklist.yml

{% code overflow="wrap" %}
```yml
############################################################
# +------------------------------------------------------+ #
# |                      Blacklist                       | #
# +------------------------------------------------------+ #
############################################################

# Should we blacklist specific items from going into the bag?
# Works for both manual and auto-pickup.
enabled: false

# Should the Blacklist be treated as a Whitelist instead?
use-as-whitelist: false

# List of items unable to go into bags.
blacklist:
 # List of materials blacklisted.
 materials:
  - SPAWNER
  - DRAGON_EGG
 # List of item names blacklisted.
 # Only checked if the item has a custom name.
 displayname:
  - 'Domination Sword'
  - 'Decapitation Shovel'
  - 'Anti-air Axe'
  - 'Cheese'
 # List of CustomModelData blacklisted.
 custommodeldata:
  - 1234567
  - 70274
 # List of NBT blacklisted.
 # Does not support PDC data yet.
 nbt:
  - 'bag-uuid'
```
{% endcode %}

{% hint style="warning" %}
Old feature, might not support use of custom items. [Supported Plugins](https://app.gitbook.com/s/r8l1LLgcEINOihoZIGVi/supported-plugins "mention")
{% endhint %}
