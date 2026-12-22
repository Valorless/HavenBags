---
description: Texture entries must be base64
icon: sliders
---

# textures.yml

{% code overflow="wrap" %}
```yml
# Quick use textures for /bags texture <texture> & Skin Tokens

# Keep texture names under 30 characters.
textures:
 Default: 'eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGNiM2FjZGMxMWNhNzQ3YmY3MTBlNTlmNGM4ZTliM2Q5NDlmZGQzNjRjNjg2OTgzMWNhODc4ZjA3NjNkMTc4NyJ9fX0='

# List of item models that can be used for creating tokens, though the /bag token itemmodel <itemmodel> command.
# Must be in the format of namespace:key.
itemmodels:
 Default: 'namespace:key'
```
{% endcode %}
