---
icon: palette
---

# Skin Tokens

Set the textures of bags using Skin Tokens.\
Create as many different skin tokens as your heart desires,\
and share them with your players.

<figure><img src="https://i.gyazo.com/4af7552f2c0e69246fe301d82a24b68b.png" alt=""><figcaption></figcaption></figure>

The style of the tokens can be defined in the file `config.yml`

{% code overflow="wrap" %}
```yml
token:
  skin:
    displayname: '&aSkin Token'
    # If material is PLAYER_HEAD, the head's texture will be the same as the skin.
    # Supports Nexo by doing 'nexo:id'.
    # nexo:nexo-id
    # oraxen:oraxen-id
    # craftengine:craftengine-id
    material: PLAYER_HEAD
    custommodeldata: 0 # 0 to ignore
    itemmodel: ''
    # If true, the token will use the skin's texture, instead of the default texture. if applicable.
    use-token-skin: true
    # Placeholders:
    # %skin% - Name of the skin found in textures.yml.
    lore:
      - '&7Combine with a bag in a fletching table to apply.'
      - '&7Skin: &e%skin%'
      # You can add extra lore in-game, with things such as which skin it is.
```
{% endcode %}

{% include "../.gitbook/includes/for-custom-item-use-please....md" %}
