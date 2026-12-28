---
icon: circle-question
---

# FAQ

#### 1. Is HavenBags made using AI?

I write the code myself, but use AI for JavaDocs and sometimes to get started on an idea, that I don't know how to start.\
Or languages I don't know.

#### 2. Will bags be removed from players when a bag is deleted?

Reactively yes; When a player attempts to open a deleted bag, the item is then removed from the player.\
But HavenBags don't go through inventories to proactively remove bags.

### 3. How do I upgrade bags through crafting?

The only way to do this, is if your crafting plugin supports HavenBags' API `HavenBagsAPI.upgradeBag()` & `HavenBagsAPI.upgradeBagPreview()`\
The reason is that the internal database in HavenBags needs to properly change the data associated with the bag in question, and simply changing the item won't have any effect.\
I've working with MehBoss to support HavenBags in [CustomRecipes](https://www.spigotmc.org/resources/%E2%96%BA%E2%96%BA-custom-crafting-recipes-1-8-x-1-21-x-per-recipe-perms-create-your-own-recipes-%E2%97%84%E2%97%84.36925/) if you'd like to try it out.

You can always add crafting \*new\* bags to any plugin that supports an in-game recipe creator, such as Nexo, Oraxen, CraftEngine, CustomRecipes, and so on.\
_&#x54;he bag used in the recipe must be completely clean, not used at all._

