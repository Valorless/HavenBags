---
icon: sack
---

# custom-bags.yml

{% code overflow="wrap" %}
```yml
bags:
 special_bag:
  displayname: '&6Special Bag'
  material: ENDER_CHEST
  #material: nexo:nexo-id # May also be custom items.
  #texture: '' # Texture used if material is PLAYER_HEAD
  modeldata: 123
  #itemmodel: 'namespace:key' # Can also use itemmodels over modeldata.
  custom-content: fileNameTest3 # Use '/havenbags customcontent edit/save'
  lore:
   - ''
   - ''
  tooltip: 'namespace:key'
  properties:
   allow-skin-token: false
   upgradeable: true
   size: 45
   ownerless: false # false = it binds to the player using it.
   autopickup: mining # Use filters defined in filtering.yml
   blacklist:
    - DIAMOND
    - EMERALD-12345
    - DIRT:44453 # Define CustomModelData with either - or :
   whitelist: true # Should we treat the blacklist as a whitelist?
   ignoreglobalblacklist: true # Should we ignore the blacklist from blacklist.yml?
   carry-limit: true # Should this bag ignore the carry limit?
   autosort: true # Should this bag auto-sort its contents?
   autocraft: true # Should this bag auto-craft its contents?
   gui-title: '&6Special Bag :O' # Should this bag have a custom GUI title?
```
{% endcode %}

{% hint style="info" %}
For custom item use, please check out [Supported Plugins](https://app.gitbook.com/s/r8l1LLgcEINOihoZIGVi/supported-plugins "mention")
{% endhint %}
