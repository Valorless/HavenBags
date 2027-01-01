---
icon: code
---

# API

## Repository & Dependency

HavenBags is hosted on JitPack through GitHub

{% code overflow="wrap" %}
```xml
<repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
</repository>

<dependency>
    <groupId>com.github.Valorless</groupId>
    <artifactId>HavenBags</artifactId>
    <version>main-SNAPSHOT</version>
	<!-- Either "main-SNAPSHOT" (Latest release), or like "1.40.0" from this list: https://github.com/Valorless/HavenBags/tags -->
</dependency>
```
{% endcode %}

Latest release: ![](https://img.shields.io/github/v/tag/Valorless/HavenBags) ![](https://img.shields.io/github/v/release/valorless/havenbags)

## JavaDocs

{% embed url="https://valorless.github.io/HavenBags" %}

## HavenBagsAPI

{% code overflow="wrap" %}
```java
ItemStack item = player.getInventory().getItemInMainHand();
if(HavenBagsAPI.isBag(item)){
    String bagUuid = HavenBagsAPI.getBagUUID(bagItem);
    Bag bagData = HavenBagsAPI.getBag(bagUuid);
    return bagData.hasMagnet();
}

List<Bag> bags = HavenBagsAPI.getBagsOnPlayer(player);
bags.forEach(bag -> {
	Bukkit.getLogger().info(
	    String.format("Bag '%s' is size %s.", 
			bet.getUuid(), bag.getSize())
	);
});

ItemStack item = player.getInventory().getItemInMainHand();
if(HavenBagsAPI.isBag(item)){
    ItemStack upgrade = HavenBagsAPI.upgradeBag(item, player);
    player.getInventory().setItemInMainHand(upgrade);
}
```
{% endcode %}

{% hint style="info" %}
[https://valorless.github.io/HavenBags/valorless/havenbags/api/HavenBagsAPI.html](https://valorless.github.io/HavenBags/valorless/havenbags/api/HavenBagsAPI.html)
{% endhint %}

## Events

{% code overflow="wrap" %}
```java
public class BagListener implements Listener{

	@EventHandler
	public void onBagCreate(BagCreateEvent event) {}

	@EventHandler
	public void onBagOpen(BagOpenEvent event) {}

	@EventHandler
	public void onPrepareUpgrade(PrepareUpgradeEvent event) {}
	
	//And more
}
```
{% endcode %}

{% hint style="info" %}
[https://valorless.github.io/HavenBags/valorless/havenbags/events/package-summary.html](https://valorless.github.io/HavenBags/valorless/havenbags/events/package-summary.html)
{% endhint %}
