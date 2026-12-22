---
icon: arrow-archery
---

# Quiver

Quiver lets you draw arrows from bags when using a bow or crossbow.

If you have no suitable arrows in your inventory, it takes one regular, spectral, or tipped arrow from a bag and places it in your inventory.

{% hint style="info" %}
A free inventory slot is required.
{% endhint %}

{% code overflow="wrap" %}
```yml
# Should bags be able to used as quivers?
# Will prioritize offhand over inventory.
quiver-bags: true

# Holding a shield while using the quiver feature tends to bug out.
# Here are a few fixes you can choose:
# 0 - No fix
# 1 - Semi fix, shield animation blocked and arrow gets drawn, but bow/crossbow isnt charged.
# 2 - Quivers are disabled if holding a shield.
quiver-shield-fix: 2
```
{% endcode %}
