---
icon: sliders
---

# config.yml

The `platform.yaml` file at the root of your project controls how it builds and deploys. Most fields are optional — sensible defaults are chosen based on framework auto-detection.

## debug

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>debug</td><td>boolean</td><td><em>false</em></td><td>Additional messages used for debugging</td></tr></tbody></table>

## check-updates

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>check-updates</td><td>boolean</td><td>true</td><td>Should we check for plugin updates?</td></tr></tbody></table>

## save-type

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>save-type</td><td>string</td><td>SQLITE</td><td>How should HavenBags store the bag data?</td></tr></tbody></table>

<details>

<summary>Database Types</summary>

<table><thead><tr><th width="150">Type</th><th>Description</th></tr></thead><tbody><tr><td>FILES</td><td>Store each bag as individual files.</td></tr><tr><td>SQLITE</td><td>Store all data in a database file.</td></tr><tr><td>MYSQL</td><td>Store all data in an external database.</td></tr><tr><td>MYSQLPLUS</td><td><p>Store all bags on an external database, loading/saving directly to the database.</p><p>Can be used to use bags across servers.</p></td></tr></tbody></table>

</details>

## mysql

<table data-search="false"><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>host</td><td>string</td><td>sqlite</td><td>How should HavenBags store the bag data?</td></tr><tr><td>port</td><td>integer</td><td>3306</td><td></td></tr><tr><td>name</td><td>string</td><td>minecraft</td><td>Database name</td></tr><tr><td>user</td><td>string</td><td>admin</td><td></td></tr><tr><td>password</td><td>string</td><td>pass</td><td></td></tr><tr><td>connect_timeout</td><td>integer</td><td>30</td><td>Connection timeout in seconds</td></tr><tr><td>socket_timeout</td><td>integer</td><td>60</td><td>Socket timeout in seconds</td></tr><tr><td>max_chunk_size</td><td>integer</td><td>300</td><td>Maximum number of bags to load/save in a single database chunk.<br>Adjust based on your server's performance and memory.</td></tr></tbody></table>

## auto-save

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>interval</td><td>integer</td><td>1200</td><td>How often should we save bags onto the server in seconds?<br>1200 = 20min</td></tr><tr><td>message</td><td>boolean</td><td>true</td><td>Should HavenBags write in the console when saving?</td></tr></tbody></table>

## language

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>language</td><td>string</td><td>en_us</td><td>Language used when translating material and item names</td></tr></tbody></table>

<details>

<summary>Supported Languages</summary>

| Key    | Name                 |
| ------ | -------------------- |
| en\_us | American English     |
| en\_gb | English              |
| en\_pt | Pirate Speak         |
| da\_dk | Danish               |
| de\_de | German               |
| es\_es | Spanish              |
| fr\_fr | French               |
| tr\_tr | Turkish              |
| nl\_nl | Dutch                |
| ja\_jp | Japanese             |
| ko\_kr | Korean               |
| zh\_cn | Chinese (Simplified) |
| ru\_ru | Russian              |
| pl\_pl | Polish               |
| pt\_pt | Portuguese           |
| pt\_br | Portuguese (Brazil)  |

</details>

## bag

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>type</td><td>string</td><td>HEAD</td><td>Should the bags use heads or items?<br>HEAD - use Player Heads.<br>ITEM - use regular items.</td></tr><tr><td>texture</td><td>base64</td><td><a data-footnote-ref href="#user-content-fn-1" title="note">eyJ0ZXh...</a></td><td><a data-footnote-ref href="#user-content-fn-2" title="note">Texture of the bag if the bag-type is 'HEAD'. Must be Base64 format.<br>You can get textu...</a></td></tr><tr><td>material</td><td>string</td><td>ENDER_CHEST</td><td>Item material if the bag-type is 'ITEM'<br><a data-footnote-ref href="#user-content-fn-3" title="note">Supports custom items</a></td></tr><tr><td>modeldata</td><td>integer</td><td>0</td><td>Custom Model Data if the bag-type is 'ITEM'</td></tr><tr><td>itemmodel</td><td>string</td><td></td><td>Item Model if the bag-type is 'ITEM'</td></tr><tr><td>tooltip-style</td><td>string</td><td></td><td>Tooltip Style</td></tr></tbody></table>

## bag-custom-model-datas

_Want CustomModelData per size instead?_\
_You can fill these with the same method as above._\
_Existing bags are not updated._\
_Accepts item models too._

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>enabled</td><td>boolean</td><td>false</td><td></td></tr><tr><td>size-9/54</td><td>integer</td><td>0</td><td></td></tr><tr><td>size-ownerless-9/54</td><td>integer</td><td>0</td><td></td></tr></tbody></table>

## bag-textures

_Want textures per size instead?_\
_You can fill these with the same method as above._\
_Existing bags are not updated._

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>enabled</td><td>boolean</td><td>false</td><td></td></tr><tr><td>size-9/54</td><td>string</td><td></td><td></td></tr><tr><td>size-ownerless-9/54</td><td>string</td><td></td><td></td></tr></tbody></table>

## capacity-based-textures

_Should we change the bag's texture regardless of other settings,_\
_based on how full the bag is?_

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>enabled</td><td>boolean</td><td>false</td><td></td></tr><tr><td>textures</td><td></td><td></td><td>Defined capacities and their defined textures.<br>If a bag is over the capacity defined, they get the texture.</td></tr></tbody></table>

Textures example:

{% code overflow="wrap" %}
```yml
capacity-based-textures:
  enabled: false
  textures:
    '0': ''
    '25': ''
    '50': ''
    '70': ''
    '90': ''
```
{% endcode %}

## sound

_Sounds:_ [_https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Sound.html_](https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Sound.html)

<table data-search="false"><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>open.key</td><td>string</td><td>ITEM_BUNDLE_INSERT</td><td><em>Sound played when opening a bag.</em></td></tr><tr><td>open.volume</td><td>double</td><td>1.0</td><td></td></tr><tr><td>open.pitch</td><td>double</td><td>1.0</td><td></td></tr><tr><td>close.key</td><td>string</td><td>ITEM_BUNDLE_DROP_CONTENTS</td><td>Sound played when closing a bag.</td></tr><tr><td>close.volume</td><td>double</td><td>1.0</td><td></td></tr><tr><td>close.pitch</td><td>double</td><td>1.0</td><td></td></tr><tr><td>inventory-full.key</td><td>string</td><td>ENTITY_VILLAGER_NO</td><td>Legacy entry, no effect in new versions</td></tr><tr><td>inventory-full.volume</td><td>double</td><td>1.0</td><td>Legacy entry, no effect in new versions</td></tr><tr><td>inventory-full.pitch</td><td>double</td><td>1.0</td><td>Legacy entry, no effect in new versions</td></tr></tbody></table>

## max-bags

_The max amount of bags a player can create._\
_Note that if they lose a bag, they'll need it restored,_\
_or their max-bags would essentially be 8. (if 9)_\
_(Ownerless bags do not count)_

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>max-bags</td><td>integer</td><td>9</td><td><em>Set 0 for unlimited</em></td></tr></tbody></table>

## carry-limit

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>carry-limit</td><td>integer</td><td>3</td><td>How many bags the player can carry at a time.<br>Set 0 for unlimited.</td></tr></tbody></table>

## hardcore-bags

_Should bags' data get deleted if the bag item is destroyed?_

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>enabled</td><td>boolean</td><td>false</td><td></td></tr><tr><td>unbound</td><td>boolean</td><td>true</td><td></td></tr><tr><td>bound</td><td>boolean</td><td>true</td><td></td></tr><tr><td>unused</td><td>boolean</td><td>true</td><td></td></tr><tr><td>used</td><td>boolean</td><td>true</td><td></td></tr></tbody></table>

## protect-bags

_Should bags be protected from being destroyed by things such as Fire, Lava, Cactus, and other things?_

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>enabled</td><td>boolean</td><td>false</td><td></td></tr><tr><td>unbound</td><td>boolean</td><td>true</td><td></td></tr><tr><td>bound</td><td>boolean</td><td>true</td><td></td></tr><tr><td>unused</td><td>boolean</td><td>true</td><td></td></tr><tr><td>used</td><td>boolean</td><td>true</td><td></td></tr><tr><td>bag-health.enabled</td><td>boolean</td><td>false</td><td>Should protected bags have a certain amount of health, before they break?</td></tr><tr><td>bag-health.damage-delay</td><td>integer</td><td>5</td><td>Delay between taking damage.</td></tr><tr><td>bag-health.health</td><td></td><td></td><td>Health based on the amount of slots.</td></tr></tbody></table>

Health example:

{% code overflow="wrap" %}
```yml
protect-bags:
  bag-health:
    health:
      # Default health if the desired slot isnt on the list.
      default: 3
      '9': 3
      '18': 4
      '27': 5
      '36': 6
      '45': 8
      '54': 10
```
{% endcode %}

## protect-bags-players

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>protect-bags-players</td><td>boolean</td><td>false</td><td>Should dropped bags only be able to be picked up by their owner?</td></tr></tbody></table>

## bags-in-bags

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>bags-in-bags</td><td>boolean</td><td>false</td><td>Can bags be put inside other bags?</td></tr></tbody></table>

## bags-in-shulkers

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>bags-in-shulkers</td><td>boolean</td><td>true</td><td>Can bags be put inside shulkers?</td></tr></tbody></table>

## bags-in-bundles

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>bags-in-bundles</td><td>boolean</td><td>false</td><td>Can bags be put inside bundles?</td></tr></tbody></table>

## inventory-lock

_Should bags always remain in the player's inventory?_\
_Good to use alongside Soulbound, otherwise death will drop the item._

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>enabled</td><td>boolean</td><td>false</td><td></td></tr><tr><td>unbound</td><td>boolean</td><td>false</td><td></td></tr><tr><td>bound</td><td>boolean</td><td>true</td><td></td></tr><tr><td>unused</td><td>boolean</td><td>false</td><td></td></tr><tr><td>used</td><td>boolean</td><td>false</td><td></td></tr></tbody></table>

## soulbound

_Should bags be kept through death?_\
_May be incompatible with other plugins._

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>soulbound</td><td>boolean</td><td>false</td><td></td></tr></tbody></table>

## old-help-menu

<table><thead><tr><th width="155">Setting</th><th width="88">Type</th><th width="145">Default</th><th>Description</th></tr></thead><tbody><tr><td>old-help-menu</td><td>boolean</td><td>false</td><td>Should /havenbags help, show commands without mouseover text, and the information below each command?</td></tr></tbody></table>

To be continued, from auto-pickup

[^1]: eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGNiM2FjZGMxMWNhNzQ3YmY3MTBlNTlmNGM4ZTliM2Q5NDlmZGQzNjRjNjg2OTgzMWNhODc4ZjA3NjNkMTc4NyJ9fX0=

[^2]: Texture of the bag if the bag-type is 'HEAD'. Must be Base64 format.\
    You can get textures from [https://minecraft-heads.com/](https://minecraft-heads.com/)\
    The texture by default: [https://minecraft-heads.com/custom-heads/decoration/1906-bag](https://minecraft-heads.com/custom-heads/decoration/1906-bag)\
    At the bottom of the page there's a section called "For Developers".\
    Inside "For Developers" is a value based off of a large amount of random letters, numbers and symbols. That is the Base64 texture.

[^3]: [nexo:nexo-id](../supported-plugins/nexo.md)\
    [oraxen:oraxen-id](../supported-plugins/oraxen.md)\
    [craftengine:craftengine-id](../supported-plugins/craftengine.md)
