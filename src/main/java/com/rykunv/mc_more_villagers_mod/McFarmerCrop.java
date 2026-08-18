package com.rykunv.mc_more_villagers_mod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Optional;

public enum McFarmerCrop {
    WHEAT(Items.WHEAT_SEEDS, Blocks.WHEAT), CARROT(Items.CARROT, Blocks.CARROTS),
    POTATO(Items.POTATO, Blocks.POTATOES), BEETROOT(Items.BEETROOT_SEEDS, Blocks.BEETROOTS);

    private final Item seed;
    private final Block block;
    McFarmerCrop(Item seed, Block block) { this.seed = seed; this.block = block; }
    public Item seed() { return seed; }
    public Block block() { return block; }
    public ResourceLocation id() { return ResourceLocation.withDefaultNamespace(name().toLowerCase(java.util.Locale.ROOT)); }
    public static List<McFarmerCrop> ordered() { return List.of(WHEAT, CARROT, POTATO, BEETROOT); }
    public static Optional<McFarmerCrop> fromSeed(Item item) { return ordered().stream().filter(crop -> crop.seed == item).findFirst(); }
    public static Optional<McFarmerCrop> fromId(ResourceLocation id) { return ordered().stream().filter(crop -> crop.id().equals(id)).findFirst(); }
}
