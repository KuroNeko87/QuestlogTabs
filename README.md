# Questlog Tabs
A small NeoForge 1.21.1 addon that makes [Questlog](https://github.com/infernalstudios/Questlog) one of the tabs of [Legendary Tabs](https://github.com/Alex-Hashtag/LegendaryTabs).

Without it, Questlog's inventory button lies on the same spot as the first tab.

- Questlog gets its own tab. Legendary Tabs places, draws and clicks it.
- The questlog screen shows the tab row as well.
- Questlog's mark for new and finished quests moves to the tab. Its `showBadge` and `bobbingBadge` settings still count.
- Questlog's own button stays when there is no room for tabs.

The tab is defined in `data/legendarytabs/tabs/questlog.json`, so a data pack can change its place or switch it off.

## Building
Put the Questlog and Legendary Tabs jars into `libs/`, then run `gradlew build` with Java 21. The jar lands in `build/libs`.

By KuroNeko87. MIT licence. Contains no code or pictures of either mod.

Development of this addon was assisted by Claude AI.
