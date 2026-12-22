---
icon: magnet
---

# Magnet

Bags with Magnet enabled attract nearby dropped items toward the player.&#x20;

Depending on the server’s configuration, items may move gradually or teleport instantly, and attraction can be limited to items matching the bag’s auto-pickup filter.&#x20;

{% hint style="info" %}
Full bags do not attract items.
{% endhint %}

<figure><img src="https://i.gyazo.com/c532ed96d9fccc5c35f09ff7d7bec6ec.gif" alt=""><figcaption></figcaption></figure>

<details>

<summary></summary>

<figure><img src="https://i.gyazo.com/37a12513023cda0d405c3a99a2f8b416.gif" alt=""><figcaption></figcaption></figure>

</details>

{% code overflow="wrap" %}
```yml
# Should players be able to magnify their bags?
# If enabled, nearby drops will move towards the player.
magnet:
  enabled: true
  tick-rate: 2 # How often the task should run.
  range: 5.0
  speed: 0.1
  vertical: false # Should drops ignore gravity to move vertically towards the player?
  require-autopickup: false
  only-autopickup-items: false
  instant: false # This will teleport the items to the player instantly,
  # instead of moving them over time.
```
{% endcode %}
