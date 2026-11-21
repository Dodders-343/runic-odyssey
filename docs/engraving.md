# Engraving

Spell runes are made at the **Runic Engraver** from a blank rune and a catalyst. You can only engrave runes from domains you've unlocked with the Meditation Rune.

## The Runic Engraver

Craft it from 3 quartz, 2 emeralds, a copper ingot and 3 obsidian:

```
Q Q Q
E C E
O O O
```

Put a **blank rune** of the right domain in the left slot and the **catalyst** in the middle one. The spell rune appears on the right. Each domain has its own blank rune, crafted from clay and a themed ingredient, and each spell has its own catalyst.

## Power

Most runes can be engraved at **power 1-8** (Minimorph and Megamorph go up to 9). Choose it with the `-` and `+` buttons. Higher power makes a stronger spell, and costs more catalyst and XP.

- **Catalyst per power:** each recipe needs a set amount of catalyst per power, for example 1 at power 1 and 8 at power 8. The engraver never goes above the power your catalyst pays for, so if the power won't go higher, add more catalyst.
- **Fixed power:** some runes, such as Meditation and Ender Pocket, always engrave at the same power, however much catalyst you use.
- **Power tooltip:** hover the power controls to see how much catalyst the current power uses and, when the catalyst is holding you back, how much the next power needs.

## XP cost

Engraving costs experience. The cost appears in the bottom right of the engraver: green when you can afford it, red when you can't.

- **Shown as levels, paid in points:** each recipe costs a fixed number of XP points. The engraver shows that as a rough number of levels, for example `∼3.5`, worked out from your current level. Higher levels hold more points, so the same cost takes fewer levels the higher you are.
- **Small costs:** anything under one level shows a decimal, for example `∼0.4`. Larger costs are rounded to the nearest half level.
- **Power raises the cost:** stronger runes cost more, and rare catalysts cost more to engrave than common ones.
- **Server setting:** a server can scale every engraving cost up or down (see [Configuration](configuration.md)). The numbers you see in the engraver and JEI already include it.

## Engraving several runes

Put in several blank runes and enough catalyst, and the output holds as many runes as they can make. The cost shown is for all of them, and you need enough XP for the whole lot to take them.

- **Taking part of the output:** if your inventory can't fit them all, you're only charged for the runes you take. The rest stay in the engraver.
- **Runes that come in batches:** a few runes, such as **Ender Pocket**, make several runes for one lot of catalyst and XP. One Eye of Ender and 4 blank runes make 4 Ender Pocket Runes. These recipes always use whole batches: with 6 blank runes, 4 are used and 2 are left over.

## When something's wrong

If the inputs can't make a rune, a red ✕ appears over the arrow. Hover it to see why:

- you haven't unlocked that domain yet
- the catalyst doesn't engrave runes of that blank rune's domain
- there isn't enough catalyst for even the lowest power
- a batch recipe needs more blank runes, for example 4 for Ender Pocket

## Recipe panel

Once you know a domain, the book button on the engraver opens a panel listing every rune you can engrave. Each row shows the rune, its catalyst and the least catalyst it needs.

- **Filters:** the domain buttons along the top show or hide each domain. **All** and **None** switch them all at once.
- **Tooltips:** hover a recipe to see how power scales with catalyst, how many runes a batch makes, and its XP cost at the lowest and highest power, measured against your current level. If you're not high enough level to afford one, it says which level you need.

## JEI

With [JEI](https://www.curseforge.com/minecraft/mc-mods/jei) installed, every engraving recipe appears in the **Runic Engraving** category, including ones from domains you haven't unlocked yet. Each recipe shows:

- which domain it needs
- how power scales with catalyst
- a table of the catalyst and XP points needed at the lowest and highest power

Hover the table to see those costs in levels at your current level.
