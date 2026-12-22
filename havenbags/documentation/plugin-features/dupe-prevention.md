---
icon: shield-keyhole
---

# Dupe Prevention

If multiple of the same bags are detected, a warning will be sent in the console,\
and one of the players will have their bag forcefully closed.\
Additonal hidden methods are also active.

## How it works

HavenBags keeps track of all bags and their states.

If a bag is already open, another player cannot open the same bag until it's been marked as closed.

{% hint style="warning" %}
Attempting to trick HavenBags by not sending packets, will cause the bag to be frozen in an open state, and will be forcefully closed and saved by the server to prevent duping items.
{% endhint %}

Cheating attempts are logged in the console, so admins can see which players and what bags are in question.

## Recorded Dupes

Back in January 2026 in versions 1.39.3 or older, dupers found a way to dupe the entire bag's content, over and over as they pleased.

They discovered that you were able to run the command `/havenbags empty` while the bag was open.

This caused the bag to drop all of its content, and when the player closed the bag, it'd be filled again with the content in the open GUI, creating an infinite loop of free items.

> At the time it didn't occur to me that players could run commands with an inventory open, so I tightened the restrictions to prevent any content altering commands from being run, while the bag was open.

This issue was patched within a few hours, and should've only cause minimal damage to affected servers.

Huge thanks to users @FlameBeast25 and @pigpeppagood, who reported the dupe to me right after it was discovered :heart:

***

_As an added bonus, I created a secret dev build, which would ban anyone attempting to use the dupe after it was fixed._\
_It was really fun watching dupers waste their time getting bags on my server, to just get caught in my rat trap_ :mouse\_trap:

> Dupers quickly discovered my own server, which had the plugin on it, so my staff and I decided to have some fun with the rat infestation.

## Any ideas for new prevention?

Hit me up on the [Discord server](https://discord.gg/yyEPqSeXF9), or create an Issue on [GitHub](https://github.com/Valorless/HavenBags/issues) ^^
