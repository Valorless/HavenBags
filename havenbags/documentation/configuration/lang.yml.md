---
icon: language
---

# lang.yml

{% code overflow="wrap" %}
```yml
############################################################
# +------------------------------------------------------+ #
# |                      Messages                        | #
# +------------------------------------------------------+ #
############################################################

### NOTE: You cannot change %s. %s is used when formatting messages.
# You may move %s around, but cannot rename it.
# In addition will any % cause errors, as they're using for parsing.

# Prefix in front of all plugin messages. '' for blank.
# [HavenBags]
prefix: '&7[&#55FF55H&#55FF71a&#55FF8Ev&#55FFAAe&#55FFC6n&#55FFE3B&#55FFFFa&#55FFFFg&#55FFFFs&7] &r'

# Message sent if the command is missing some args.
# Some commands have their own messages.
malformed-command: '&cUnknown command, are you missing some parameters?'

# Message sent if the specific command feature is disabled.
# i.e auto-pickup.
feature-disabled: '&cSorry, this feature is disabled.'

no-permission: '&cYou do not have permission to use this.'

### Player ###

# Message sent to player should their bag's content fail to load.
# Likely case is the data file in '/plugins' is missing.
bag-load-error: '&cBag failed to load.\nPlease notify staff.'

# Message sent to the player when a bag is renamed.
# %name% - bag's new name.
bag-rename: '&fRenamed bag to %name%.'

# Message sent to the player if they remove a bag's custom name.
bag-rename-reset: '&fReset bag''s name.'

# Message sent to the player if they attempt to rename an item that is not a bag.
bag-cannot-rename: '&cYou can only rename bags.'

# Message sent to the player if they attempt to open a bag bound to another player,
# or doesn't have permission to open this size.
bag-cannot-use: '&cYou cannot use this bag.'

# Message sent to the player if the bag does not exist on the server.
bag-does-not-exist: '&cThis bag does not exist.'

# Message sent to the player if their inventory is full when a bag is exited.
inventory-full: '&cInventory full, dropping bag on the ground!'

# Message sent to the player if the bag is already open.
bag-already-open: '&cThis bag is already open!'

# Message sent to the player when they've reached the bag limit.
max-bags: '&cSorry, you cannot make any more bags.'

# Message sent if clicking on a bag item, while inside another bag.
bag-in-bag-error: '&cBags cannot be put inside other bags.'

# Message sent if clicking on a bag item, while inside a shulker box.
bag-in-shulker-error: '&cBags cannot be put inside shulker boxes.'

# Message sent if clicking a bundle with a bag.
bag-in-bundles-error: '&cBags cannot be put inside bundles.'

# Message sent if item clicked is blacklisted.
item-blacklisted: '&cSorry, this item cannot go into bags.'

# Message sent to the player when trusting a player.
# %trusted% - Trusted player's name.
player-trusted: '&aAdded %trusted% as trusted.'

# Message sent to the player when untrusting a player.
# %trusted% - Trusted player's name.
player-untrusted: '&eRemoved %trusted% as trusted.'

# Message sent to the player when an arrow cannot be drawn from the bags.
quiver-no-space: '&cNo space available in inventory, cannot draw arrow!'

# Message sent to the player if they cant carry any more bags.
# %max% - Carry limit
carry-limit: '&cSorry, you cannot carry more than %max% bags.'

# Message sent when the player toggles auto-pickup.
auto-pickup-command: '&fAuto-pickup has been set to: %value%.'

# Message sent when the player toggles auto-sorting.
auto-sort-command: '&fAuto-sort has been set to: %value%.'

# Message sent when the player toggles magnet.
magnet-command: '&fMagnetic has been set to: %value%.'

# Message sent when the player toggles refill.
refill-command: '&fRefill has been set to: %value%.'

# Message sent when the player toggles refill.
effects-command: '&fEffect has been set to: %value%.'

# Message sent when the player toggles auto-crafting.
auto-craft-command: '&fAuto-craft has been set to: %value%.'

# Message sent to the player trying to open their Ethereal bag, which
# is currently being viewed by someone with 'havenbags.ethereal.admin'.
ethereal-open-admin: '&cThis bag is currently being viewed by an admin.'

# Messages relating to the insurance feature.
insurance:
 fail: '&cYou do not have enough money.'
 cooldown: '&cYour insurance is still on cooldown.'

### Admin ###

# Message sent when attempting to fetch a player which does not exist.
player-no-exist: '&cNo bags found for this player.'

# Message sent when '/bags restore' fails to locate bag of specific UUID.
bag-not-found: '&cNo bag found with that UUID.'

# If no size is given.
bag-ownerless-no-size: '&cOwnerless bag must have a size.'

# Message sent to the player when given a bag.
# %name% - Name of the bag.
bag-given: '&aYou''ve been given an %name%!'

# If size contains anything not numbers.
# %value% - Size given by command user.
number-conversion-error: '&cCannot convert ''%value%'' to a number!'

# Bags found of player'.
# %player% - Name of the player specified.
bags-of: 'Bags of %player%:'

# Message sent to admins if they attempt to open a player's Ethereal bag,
# while the player is using it.
ethereal-open: '&cThe player is currently using their bag.'

# Message sent if that texture wasnt found.
# %texture% - value given.
bag-texture-not-found: 'No texture called %texture% found.'

############################################################
# +------------------------------------------------------+ #
# |                      Bag GUI                         | #
# +------------------------------------------------------+ #
############################################################

# Leave empty to use the bag's name.
bag-inventory-title: ''

# Should the inventory title of the bag be per size?
# if 'true' this will ignore 'bag-inventory-title'
per-size-title: false

bag-inventory-title-9: ''
bag-inventory-title-18: ''
bag-inventory-title-27: ''
bag-inventory-title-36: ''
bag-inventory-title-45: ''
bag-inventory-title-54: ''

############################################################
# +------------------------------------------------------+ #
# |                      Bag Item                        | #
# +------------------------------------------------------+ #
############################################################

# When an unbound bag gets bound.
# The player can rename this.
# %player% - Player's name.
bag-bound-name: '&a%player%''s Bag'

# Name of the unbound bag item.
bag-unbound-name: '&aUnbound Bag'

# Name of an unused ownerless bag.
bag-ownerless-unused: '&aUnused Bag'

# Name of a used ownerless bag.
bag-ownerless-used: '&aBag'

### Lore ###

# Bag lore.
bag-lore:
 - '&fA well crafted bag, suited for carrying stuff.'
 - '&8⏵ ᴜꜱᴇ ᴛᴏ ᴏᴘᴇɴ'
 - '&8⏵ ʀɪɢʜᴛ-ᴄʟɪᴄᴋ ᴛᴏ ᴏᴘᴇɴ ꜰᴇᴀᴛᴜʀᴇꜱ'

## Additional bag lore, will always be after 'bag-lore'
# Placeholders are connected to the config entries with the same name.
# %bound-to%
# %bag-size%
# %bag-effect%
# %bag-auto-pickup%
# %bag-autocraft%
# %bag-trusted%
# %bag-autosort%
# %bag-magnet%
# %bag-weight% ------- Uses the 'weight-lore' from weight.yml.
## Extra
# %slots-used% - How many used slots in the bag.
# %slots-free% - How many free slots in the bag.
bag-lore-add:
 - '%bound-to%'
 - '%bag-size%'
 - '%bag-effect%'
 - '%bag-auto-pickup%'
 - '%bag-autocraft%'
 - '%bag-trusted%'
 - '%bag-autosort%'
 - '%bag-magnet%'
 - '%bag-refill%'
 - '%bag-weight%'
 # Bag content will always be at the bottom.

# Who the bag is bound to, if bound.
# %owner% - Bag owner's name.
bound-to: '&7Bound to %owner%'

# Bag size in slots.
# %size% - Bag size.
bag-size: '&7Size: %size%'

# Should contents be shown in the lore?
show-bag-content: true
# If false, ignore the rest below.

# Content preview.
bag-content-title: '&7Content:'

# How many items should be previewed in the tooltip.
bag-content-preview-size: 5

# Content preview entry.
# %item% - Item name.
bag-content-item: '&7%item%'

# Content preview entry with amount.
# %item% - Item name.
# %amount% - Item amount.
bag-content-item-amount: '&7%item% &7x%amount%'

# If bag content exceeds the number of bag-content-preview-size.
bag-content-and-more: '  &7And more..'

# Should items stack, showing 2 stacks of 64 as x128, instead of 2 x64.
bag-content-stack: true

# If bag has an effect.
# %effect% - effect displayname.
bag-effect: '&7Effect: %effect%'

# Should the effect not be shown on bags?
bag-effect-hide: false

# If bag has auto-pickup enabled.
# %filter% - filter displayname.
bag-auto-pickup: '&7Auto Loot: %filter%'

# If bag has trusted players.
# %trusted% - trusted players.
bag-trusted: '&7Trusted: %trusted%'

# If the bag has auto-sort enabled.
# %sorting% - bag-autosort-on or bag-autosort-off, depending on on/off.
bag-autosort: '&7Auto-Sort: %sorting%'
bag-autosort-on: '&aOn'
bag-autosort-off: '&cOff'

# Should the be hidden if 'off' ?
bag-autosort-off-hide: false

# If the bag has magnet enabled.
# %magnet% - bag-magnet-on or bag-magnet-off, depending on on/off.
bag-magnet: '&7Magnetic: %magnet%'
bag-magnet-on: '&aOn'
bag-magnet-off: '&cOff'

# Should the be hidden if 'off' ?
bag-magnet-off-hide: false

# If the bag has refill enabled.
# %refill% - bag-refill-on or bag-refill-off, depending on on/off.
bag-refill: '&7Refilling: %refill%'
bag-refill-on: '&aOn'
bag-refill-off: '&cOff'

# Should the be hidden if 'off' ?
bag-refill-off-hide: false

# If the bag has auto-craft enabled.
# %crafting% - bag-autocraft-on or bag-autocraft-off, depending on on/off.
bag-autocraft: '&7Auto-Craft: %crafting%'
bag-autocraft-on: '&aOn'
bag-autocraft-off: '&cOff'

# Should the be hidden if 'off' ?
bag-autocraft-off-hide: false

############################################################
# +------------------------------------------------------+ #
# |                      Admin GUI                       | #
# +------------------------------------------------------+ #
############################################################

# Page Titles
# Title for viewing a player's bags, is the 'bags-of' value, located above.
gui-main: '&aHaven&bBags &rGUI'
gui-create: '&aHaven&bBags &rCreation GUI'
gui-restore: '&aHaven&bBags &rRestoration GUI'
gui-preview: '&aHaven&bBags &rPreview GUI'
gui-delete: '&aHaven&bBags &cDeletion GUI'
gui-confirm: '&aHaven&bBags &4&lDELETE&r this bag?'

### GUI Buttons ###
# Creation
main-create: '&aBag Creation'
main-create-lore:
 - '&7Create bags easy.'
 
# Restoration
main-restore: '&bBag Restoration'
main-restore-lore: 
 - '&7Restore bags of online players.'
 - ''
 - '&7Only the basic bag with it''s content will be restored.'
 - '&7Things such as weight and auto-pickup filter, will not be restored.'
 
# Preview
main-preview: '&dBag Preview'
main-preview-lore: 
 - '&7Preview bags of online players.'
 - '&7You can take items from the preview,'
 - '&7without affecting the real bag.'
 
# Deletion
main-delete: '&4Bag Deletion'
main-delete-lore: 
 - '&7Delete bags of online players.'
 - '&c&oDeleted bags cannot be restored!'
 
# Cancel
confirm-cancel: '&4Cancel'
confirm-cancel-lore: 
 - '&7Cancel deletion of this bag.'
 
# Confirm
confirm-confirm: '&aConfirm'
confirm-confirm-lore: 
 - '&7Confirm deletion of this bag.'
 - '&7This cannot be undone.'
 
# Return
return: '&eReturn'
return-lore:
 - '&7Go back.'
 
# Page Indicator
# %page% - Current page number.
page: '&fPage: %page%'

# Next Page
next-page: '&aNext Page'

# Previous Page
prev-page: '&cPrevious Page'

############################################################
# +------------------------------------------------------+ #
# |                      Player GUI                      | #
# +------------------------------------------------------+ #
############################################################

# Page Titles
playergui-title-main: '&aHaven&bBags &rPlayer GUI'
playergui-title-confirm: '&aHaven&bBags &4&lDELETE&r this bag?'

# Bags found of player'.
# %player% - Name of the player specified.
playergui-bags-of: 'Bags of %player%:'

 ### GUI Buttons ###
# Restoration
playergui-restore: '&bBag Restoration'
playergui-restore-lore: 
 - '&7Restore bags.'
 - ''
 - '&7Only the basic bag with it''s content will be restored.'
 - '&7Things such as weight and auto-pickup filter, will not be restored.'
 
# Deletion
playergui-delete: '&4Bag Deletion'
playergui-delete-lore: 
 - '&7Delete bags.'
 - '&c&oDeleted bags cannot be restored!'
 
# Cancel
playergui-cancel: '&4Cancel'
playergui-cancel-lore: 
 - '&7Cancel deletion of this bag.'
 
# Confirm
playergui-confirm: '&aConfirm'
playergui-confirm-lore: 
 - '&7Confirm deletion of this bag.'
 - '&7This cannot be undone.'
 
```
{% endcode %}
