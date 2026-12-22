---
icon: weight-hanging
---

# Weight

Item Weights adds a weight limit to bags, making their contents matter as well as their available slots.

Each item contributes its configured weight, multiplied by the number of items in the stack.

Once adding an item would exceed the bag’s limit, it cannot be added.

Server owners can configure item weights, including weights for supported custom items, and set limits globally or by bag size.

Encumbering
-----------

Encumbering adds consequences for carrying a heavily loaded bag.

When a bag exceeds the configured percentage of its weight limit, the player receives configured potion effects, such as slowness.

The effects are removed when the player is no longer encumbered.

{% hint style="info" %}
Each bag is checked individually: carrying several lighter bags does not combine their weights for the threshold.
{% endhint %}

<figure><img src="https://i.gyazo.com/dcfbadcafa39c0bc10a6017a725be064.png" alt=""><figcaption></figcaption></figure>

{% hint style="info" %}
To define weights, please refer to [weight.yml.md](../configuration/weight.yml.md "mention")
{% endhint %}
