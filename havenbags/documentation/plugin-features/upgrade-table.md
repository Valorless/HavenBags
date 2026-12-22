---
icon: desk
---

# Upgrade Table

Right-clicking a fletching table opens a customizable\
gui, where players can skin and upgrade their bags.

<figure><img src="https://i.gyazo.com/d7d5b777bf0841e625f0a2387456d387.png" alt=""><figcaption></figcaption></figure>

***

You can use <a href="https://polymart.org/product/6901/nexo" target="_blank">Nexo </a>or other plugins to create custom GUI like this

<figure><img src="https://i.gyazo.com/7117476d2f0602d00e8ec5c438a08d1d.png" alt=""><figcaption></figcaption></figure>

***

The UpgradeGUI is made to be customizable in the file `config.yml`&#x20;

{% code overflow="wrap" %}
```yml
# Custom GUI used to upgrade and skin bags.
upgrade-gui:
  enabled: true
  block: FLETCHING_TABLE
  noteblock: # Requires "block" to be NOTE_BLOCK.
    instrument: BASS_DRUM # https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Instrument.html
    note: 0
  title: '&eBag Upgrade'
  gui-size: 27 # Must be to the power of 9. i.e. Rows*9, 3*9 = 27
  slots:
    bag: 10 # Bag and Token can be used interchangeable.
    token: 12
    result: 15 # upgrade/skin result
  filler: GRAY_STAINED_GLASS_PANE # Set to AIR to have no fillers, useful when using custom gui.
  custom-filler:
    '0': LIME_STAINED_GLASS_PANE # Each corner of the 27 slot gui.
    '8': LIME_STAINED_GLASS_PANE
    '18': LIME_STAINED_GLASS_PANE
    '26': LIME_STAINED_GLASS_PANE
  success-sound: ENTITY_VILLAGER_WORK_FLETCHER # https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Sound.html
```
{% endcode %}

{% hint style="info" %}
For custom item use, please check out [Supported Plugins](https://app.gitbook.com/s/r8l1LLgcEINOihoZIGVi/supported-plugins "mention")
{% endhint %}
