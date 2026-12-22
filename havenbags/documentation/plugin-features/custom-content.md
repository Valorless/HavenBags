---
icon: grid-4
---

# Custom Content

Custom Content lets server administrators create preset inventories for custom bags.

It’s useful for starter kits, rewards, or any bag that should come with items already inside.

## Creating a preset

1. Run `/havenbags customcontent edit` to open the 54-slot editor.
2. Place the desired items in the editor.
3. Close the editor and run `/havenbags customcontent save <name>` to save the preset.

Presets are stored in `plugins/HavenBags/customcontent/<name>.yml`. To edit a saved preset, use `/havenbags customcontent load <name>`, make your changes, and save it again.

{% hint style="info" %}
These commands requires Operator status.
{% endhint %}

{% hint style="warning" %}
The editor is shared across all operators.
{% endhint %}

## Assigning a preset

Add `custom-content` to a bag definition in `custom-bags.yml`, using the preset name without `.yml`:

```yaml
bags:
  special_bag_2:
    custom-content: starter_kit
    # Other bag settings...
```

Reload HavenBags after changing the configuration.

Newly created bags using that definition receive the preset contents; existing bags are not updated.

## **Note**

Only slots within the bag’s configured size are included.

The editor is shared between administrators, so loading or changing its contents affects anyone else using it.

{% hint style="warning" %}
Assigning a preset with more items than the bag can contain, will fill the bag and destroy any items there wasn't space for.
{% endhint %}
