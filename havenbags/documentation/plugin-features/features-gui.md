---
icon: display
---

# Features GUI

Change settings of bags with ease using the FeatureGUI.\
Simple right-click the bag in your inventory to open it.\
_(if enabled, and using default settings)_

<figure><img src="https://i.gyazo.com/a962268a94c8674e1ec64ed4b5e4347c.gif" alt=""><figcaption></figcaption></figure>

{% hint style="info" %}
Originally intended to be a replacement to using commands related to the same features.
{% endhint %}

{% code overflow="wrap" %}
```yml
# GUI where the players can view and toggle different features for the bags.
# Materials support Nexo & Oraxen by doing 'nexo:id' or 'oraxen:id'.
features-gui:
  enabled: true
  # The action used to open the GUI.
  # Doing this click action on the bag in the inventory will open the GUI.
  # Available actions: DOUBLE_CLICK, LEFT, RIGHT, SHIFT_LEFT, SHIFT_RIGHT, MIDDLE
  opens-by: RIGHT
  # GUI title
  titles:
    main: '&eHavenBags Features'
    auto-pickup: '&eAuto-Pickup'
  # Slot size of the GUI. Must be to the power of 9. i.e. Rows*9, 3*9 = 27.
  gui-size: 27
  # Used to fill empty slots in the GUI, so it looks nicer. Set to AIR to have no fillers, useful when using custom gui.
  filler: GRAY_STAINED_GLASS_PANE
  # Custom fillers for specific slots. Will override the main filler for the specified slots.
  custom-filler:
    '0': LIME_STAINED_GLASS_PANE # Each corner of the 27 slot gui.
    '8': LIME_STAINED_GLASS_PANE
    '18': LIME_STAINED_GLASS_PANE
    '26': LIME_STAINED_GLASS_PANE
  # Buttons for toggling features.
  # Will skip any features that are disabled in the main config.
  # Slot can also be set to -1 to disable.
  slots:
    auto-pickup:
      slot: 9
      material:
        # Supports Nexo by doing 'nexo:id'.
        # nexo:nexo-id
        # oraxen:oraxen-id
        # craftengine:craftengine-id
        enabled: LIME_WOOL
        disabled: RED_WOOL
      name: '&eAuto-Pickup'
      lore:
        - '&7Automatically pick up drops.'
    auto-craft:
      slot: 11
      material:
        enabled: LIME_WOOL
        disabled: RED_WOOL
      name: '&eAuto-Craft'
      lore:
        - '&7Automatically craft items in the bag.'
        - '&8Will attempt to craft any 3x3 recipe.'
    magnet:
      slot: 13
      material:
        enabled: LIME_WOOL
        disabled: RED_WOOL
      name: '&eMagnet'
      lore:
        - '&7Nearby drops will move towards the player.'
    auto-sort:
      slot: 15
      material:
        enabled: LIME_WOOL
        disabled: RED_WOOL
      name: '&eAuto-Sort'
      lore:
        - '&7Automatically sort items in the bag.'
    refilling:
      slot: 17
      material:
        enabled: LIME_WOOL
        disabled: RED_WOOL
      name: '&eAuto-Refill'
      lore:
        - '&7Automatically refill stacks in the inventory from the bag.'
  pages-customization:
    # "rows" of 6 means 5 rows of items, and 1 row of buttons.
    # The buttons are always in the bottom row.
    rows: 6
    # Should the GUI hide the page navigation buttons if there is only 1 page?
    # The Return button will still be shown.
    hide-one-page-navigation: false
    # The slots for the buttons range from 0 to 8, and are always in the bottom row of the inventory.
    # The slots are in order from left to right.
    return:
      slot: 8
      # Can any vanilla material, to use the default head-with-textures, leave it "default".
      # Supports Nexo by doing 'nexo:id'.
      # nexo:nexo-id
      # oraxen:oraxen-id
      # craftengine:craftengine-id
      material: default
      name: '&eReturn'
      lore:
        - '&7Return to the main menu.'
    next-page:
      slot: 5
      material: default
      name: '&eNext Page'
      lore:
        - '&7Go to the next page.'
    prev-page:
      slot: 3
      material: default
      name: '&ePrevious Page'
      lore:
        - '&7Go to the previous page.'
    page-indicator:
      slot: 4
      material: default
      # Placeholder %page% is available, to both name and lore.
      name: '&fPage: %page%'
      lore:
        - '&7Shows the current page.'
```
{% endcode %}

{% include "../.gitbook/includes/for-custom-item-use-please....md" %}
