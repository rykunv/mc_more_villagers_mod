package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Optional;

public enum McFarmerCrop {
    WHEAT(Items.WHEAT_SEEDS, Items.WHEAT, Blocks.WHEAT), CARROT(Items.CARROT, Items.CARROT, Blocks.CARROTS),
    POTATO(Items.POTATO, Items.POTATO, Blocks.POTATOES), BEETROOT(Items.BEETROOT_SEEDS, Items.BEETROOT, Blocks.BEETROOTS);

    private final Item seed;
    private final Item produce;
    private final Block block;
    McFarmerCrop(Item seed, Item produce, Block block) { this.seed = seed; this.produce = produce; this.block = block; }
    public Item seed() { return seed; }
    public Item produce() { return produce; }
    public Block block() { return block; }
    public ResourceLocation id() { return ResourceLocation.withDefaultNamespace(name().toLowerCase(java.util.Locale.ROOT)); }
    public static List<McFarmerCrop> ordered() { return List.of(WHEAT, CARROT, POTATO, BEETROOT); }
    public static Optional<McFarmerCrop> fromSeed(Item item) { return ordered().stream().filter(crop -> crop.seed == item).findFirst(); }
    public static Optional<McFarmerCrop> fromId(ResourceLocation id) { return ordered().stream().filter(crop -> crop.id().equals(id)).findFirst(); }
    public static McFarmerCrop fromChoice(McFarmerCropChoice.Kind kind) { return valueOf(kind.name()); }
}
