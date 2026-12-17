# BetterSplitStack for Minecraft 1.7.10

![icon](icon.png)

Hold the right mouse button over a stack, drag horizontally to choose a quantity, then release to pick it up. A quick click takes half, rounded up. Drag to zero to cancel.

Install BetterSplitStack and [UniMixins](https://github.com/LegacyModdingMC/UniMixins) on the Forge server and on each client that wants precise splitting. Players without BetterSplitStack can join and use the normal inventory controls.

ModularUI2 is optional. Its item slots support the slider, while filter slots and crafting results keep their own click behavior.

Adjust the delay, slider size and colors in `config/bettersplitstack.cfg`.

Build with JDK 25 and `./gradlew build`. The mod targets Java 8.

Backported from [Blue-Beaker/BetterSplitStack](https://github.com/Blue-Beaker/BetterSplitStack) 1.0.2.
