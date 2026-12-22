---
description: New updates and improvements
icon: clock-rotate-left
layout:
  width: default
  title:
    visible: true
  description:
    visible: true
  tableOfContents:
    visible: true
  outline:
    visible: true
  pagination:
    visible: true
  metadata:
    visible: true
  tags:
    visible: true
  actions:
    visible: true
  anchors:
    visible: true
---

# Changelog

{% embed url="https://github.com/Valorless/HavenBags/releases" %}

{% updates format="full" %}
{% update date="2026-09-15" tags="fix,minor-changes" %}
## v1.43.1.2967 — Hotfix

**Changed**: Upgrading bags now accepts Nexo and Oraxen items.

```yaml
upgrades:
  # Bag upgrades.
  # <> = Optional
  # MATERIAL:AMOUNT:<CUSTOMMODELDATA>
  # nexo:nexo-id:AMOUNT
  from-9-to-18: EMERALD:5:90000
  from-18-to-27: nexo:bag_upgrade_27:1
  #from-18-to-27: PAPER:1:84627
  from-27-to-36: oraxen:bag_upgrade_36:1
  #from-27-to-36: PAPER:1:84636
  from-36-to-45: PAPER:1:84645
  from-45-to-54: PAPER:1:84654
```

{% hint style="warning" %}
Upgrading bags through anvils does not work in this release.
{% endhint %}

**Fixed**: Texture skins (heads) now show when the bag already has an ItemModel skin.

**Fixed**: The give and create commands now respect binding arguments.

{% hint style="info" %}
These changes had not yet been pushed to the repository when published.
{% endhint %}
{% endupdate %}

{% update date="2026-08-06" tags="feature,improvement,fix" %}
## v1.43.0.2963 — Huge update & fixes

**Experimental Added**: HavenBags-Standalone runs without ValorlessUtils because it includes ValorlessUtils.

{% hint style="warning" %}
Standalone has not been play-tested. Use it only for testing, not production.
{% endhint %}

**Added**: FeaturesGUI. Right-click a bag in the inventory to open a GUI and toggle features. Requested by [@Cr4zyGeek](https://github.com/Cr4zyGeek) in [#50](https://github.com/Valorless/HavenBags/issues/50).

**Added**: Auto-crafting. Items in a bag run through 3×3 crafting. Results and unused ingredients go into the chest.

**Added**: Vault Economy integration. This replaces EssentialsX-only support for Bag Insurance.

**Added**: Bag contents can stack in lore. This is enabled by default.

```yaml
lang.yml

# Should items stack, showing 2 stacks of 64 as x128, instead of 2 x64.
bag-content-stack: true
```

**Added**: Auto-pickup filters in `filters.yml` now support [ItemTags](https://minecraft.wiki/w/Item_tag_\(Java_Edition\)).

```yaml
filters.yml

filters:
  armor:
    displayname: '&eᴀʀᴍᴏʀ'
    gui:
      show: true
      icon: IRON_CHESTPLATE
    items:
      - '#minecraft:head_armor'
      - '#minecraft:chest_armor'
      - '#minecraft:leg_armor'
      - '#minecraft:foot_armor'
```

**Added**: You can create custom tags in `filters.yml` and use them in filters.

**Added**: Oraxen support. Use `oraxen:id` as you would use `nexo:id` for Nexo support.

**Changed**: Certain dependencies are no longer shaded, reducing the plugin file size.

**Changed**: Configuration validation has been adjusted.

**Changed**: Players cannot upgrade bags they do not own unless they have the bypass permission.

**Changed**: `/havenbags rawinfo` now returns the bag data model rather than the raw ItemMeta component.

**Changed**: When refilling with an empty hand, the item goes into that hand rather than the first empty slot.

**Fixed**: Players cannot upgrade bags to sizes they cannot open.

**Fixed**: Bags now auto-save only after changes.

**Fixed**: Economy integration now initializes correctly.

**API changes**: The `Data` model was renamed to `Bag`. Creating Ethereal bags through the API was corrected.

**Internal**: Methods now start with lowercase letters. `BagData` was renamed to `Database`. `Data` was renamed to `Bag`.

**Commit**: [`ed33cc8`](https://github.com/Valorless/HavenBags/commit/ed33cc849191ca0ece6bac6ce53081bdb4c2911d)\
**Pull**: [#51](https://github.com/Valorless/HavenBags/pull/51)
{% endupdate %}

{% update date="2026-05-11" tags="feature,fix" %}
## v1.42.1.2828 — Fixes & Nexo

**Added**: `config.yml` `bag.material` and custom-bag materials now support Nexo items with Nexo 1.23 or later.

```yaml
bag:
  # Item material if the bag-type is 'ITEM'
  # Supports Nexo by doing 'nexo:id'.
  material: nexo:cool_item
```

**Changed**: Bag items are now primarily created through one method.

**Changed**: BagCache's converter now logs at debug level rather than info level.

**Fixed**: Refactored how bags are selected for saving. This fixes saving errors.

**Fixed**: Errors when applying a skin, formatting null tooltip styles, and loading online-player heads in AdminGUI.

**API changes**:&#x20;

**Added**: `ItemStack` <- `createBagItem(boolean binding, int size, @Nullable Player player)`\
_&#x43;reates a new bag item directly from HavenBags' item factory, the same way /bag create does it._

**Added**: `ItemStack` <- `createCustomBagItem(String key, @Nullable Player player)`

**Added**: `List` <- `listCustomBags()`

**Added**: `boolean` <- `customBagRequiresPlayer(String key)`

Commit: [`712d5ee`](https://github.com/Valorless/HavenBags/commit/712d5ee6286a9002906ade4920f2792c6e580870)\
Pull: [#49](https://github.com/Valorless/HavenBags/pull/49)
{% endupdate %}

{% update date="2026-05-01" tags="feature,fix" %}
## v1.42.0.2806 — New features & fixes

{% hint style="warning" %}
HavenBags now requires ValorlessUtils v1.19.0.374.
{% endhint %}

**Added**: Crash detection attempts to save bag data after a soft crash. Hard crashes may prevent this.

**Added**: Hidden command `/havenbags debug resetTooltipStyle`. This resets every tooltip style in the database. Only operators can use it.

**Added**: Hardcore Bags. If a bag is destroyed or despawns, such as through fire or lava, its database data is deleted.

```yaml
# Should bags' data get deleted if the bag item is destroyed?
hardcore-bags:
  enabled: false
  unbound: true
  bound: true
  unused: true
  used: true
```

**Added**: Bag Insurance. Players pay a fee to restore or delete bags from the PlayerGUI. This requires EssentialsX.

```yaml
insurance:
  enabled: false
  default-cost: 1000
  type: PERCENT
  increment-value: 0.20
  cooldown-seconds: 300
  reset-time-seconds: 3600
  lore: "&fCost: &a$%cost%"
```

**Added**: Custom data can be applied to bags when they update, based on bag size. Data entries support NBT or plugin-namespaced PDC keys.

```yaml
custom-data:
  enabled: false
  '9':
    example:
      type: NBT
      key: 'coolKey'
      value: 44
    example2:
      type: PDC
      plugin: 'HavenBags'
      key: 'coolKey2'
      value: 'awesomeValue'
      pdc-type: STRING
```

**Added**: Bag health under Bag Protection. This protects bags while allowing them to break after a configurable threshold.

```yaml
protect-bags:
  bag-health:
    enabled: false
    damage-delay: 5
    health:
      default: 3
      '9': 3
      '18': 4
      '27': 5
      '36': 6
      '45': 8
      '54': 10
```

**Changed**: Bag Protection now has state-specific configuration values.

```yaml
Bag Protection:
  enabled: true
  unbound: true
  bound: true
  unused: true
  used: true
```

**Changed**: `/bag info` now includes additional information, omits lore, and allows copying UUIDs by clicking the message.

**Fixed**: The maximum-bags feature now respects permissions. Fixed an ItemModel issue on versions before 1.21.4. Fixed a typo in `createUnusedBagItem(int, boolean)`. Fixed tooltip backgrounds on versions after 1.21.3. Bag restoration now restores CustomModelData. SQLite and MySQL now correctly load Blacklist and TooltipStyle data.

**API changes**: Added `isBagEmpty` overloads for ItemStack, UUID, and String; `isBagHealthEnabled`; bag damage and health methods; `closeBag(String)`; and `getBagState(ItemStack)`. `BagDeletionEvent` now fires when a bag is deleted from the database rather than from the GUI.

Commit: `105df17`\
Pull: #45
{% endupdate %}

{% update date="2026-03-02" tags="fix" %}
## v1.41.2.2754 — Mod update & tooltip hotfix

Changed: HavenBagsPreview data is now stored in PDC alongside NBT to support older versions.

Fixed: Hot-swapping the result in the Upgrade GUI no longer overwrites the existing item.

Fixed: Tooltip styles on versions 1.21.3 or later no longer become `minecraft:null`. Any affected bag has its style reset after updating.

Commit: `eeb20f5`\
Pull: #32
{% endupdate %}

{% update date="2026-03-01" tags="fix" %}
## v1.41.1.2738 — Skin hotfixes

Fixed: Skins broken by v1.41.0 now work correctly.

Fixed: Unopened bags can now be skinned.

Commit: `76e61f4`\
Pull: #31
{% endupdate %}

{% update date="2026-02-24" tags="improvement,fix" %}
## v1.41.0.2733 — Performance updates

{% hint style="info" %}
The native version is now 1.21.11.
{% endhint %}

Important: Internal data storage was refactored to improve overall performance.

Added: Additional MySQL configuration.

```yaml
mysql:
  connect_timeout: 30 # Seconds
  socket_timeout: 60 # Seconds
  max_chunk_size: 200
```

Added: MySQL no longer saves all bags at once. It saves them in chunks of 200.

Changed: Updated the PvPManager dependency from v3.17.8 to v4.0.4. Optimized how bags are stored in the cache. Improved bag-item update performance. Moved `ValorlessUtils.SFX` to `HavenBags.utils.SFX` and `HavenBags.datamodels.Sound`.

Fixed: Lang no longer fetches offline players when null. Skin tokens now parse `%skin%` correctly. Giving bags now uses sizes 9, 18, 27, 36, 45, and 54. Tab completion reflects these sizes.

Commit: `6e37f81`\
Pull: #26
{% endupdate %}

{% update date="2026-01-27" tags="feature,fix" %}
## v1.40.0.2708 — Dupe fix & minor changes

{% hint style="danger" %}
Fixed a duplication issue where players could run the empty command with a bag still open. Update to this version as soon as possible.
{% endhint %}

Added: Custom bags can ignore the carry limit.

```yaml
bags:
  my_custom_bag:
    properties:
      carry-limit: true # Should this bag ignore the carry limit?
```

Changed: Configuration keys were reformatted. Old configurations are automatically backed up and updated.

Changed: Auto-save only logs when bags need saving.

Changed: Inventory Lock now has state-specific configuration values.

```yaml
# Should bags always remain in the player's inventory?
# Good to use alongside Soulbound, otherwise death will drop the item.
inventory-lock:
  enabled: false
  unbound: false
  bound: true
  unused: false
  used: true
```

Fixed: `/havenbags texture` works again on unbound and unused bags. It now reports missing textures.

Fixed: A typo that removed auto-pickup filters and blacklists when bags were created.

Fixed: Bag blacklists now work as whitelists. Whitelisted items can now be removed from bags.

Pull: #25\
Commit: `a676947`
{% endupdate %}

{% update date="2025-11-30" tags="improvement,fix" %}
## v1.39.3.2683 — Fixes & API fixes

Added: `HavenBagsAPI.createBag(Data bagData)` returns `Data`. It creates and persists a new bag from the supplied data object.

Added: `HavenBagsAPI.createUnusedBagItem(int size, boolean binding)` returns `ItemStack`.

Added: `isBound()` to the `Data` data model to distinguish bound bags.

Changed: `BagCreationObject.creator` now takes a `String` rather than `Player`. It expects the UUID as a string.

Changed: `HavenBagsAPI.BagOpenBy()` was renamed to `HavenBagsAPI.bagOpenBy()`.

Changed: Populated several variables in `Data` to prevent null exceptions.

Fixed: Display names now apply correctly to unused bags. PDC data now populates on created bag items. Pre-defined bag lore now applies correctly.

Removed: WeightTooltips were temporarily removed while resolving a permanent lore bug.

Commit: `43eeb3e`\
Pull: #24
{% endupdate %}

{% update date="2025-11-15" tags="fix" %}
## v1.39.2.2679 — Startup hotfix

Fixed: An issue preventing HavenBags from loading properly.

Commit: `050271e`\
Pull: #23
{% endupdate %}
{% endupdates %}
