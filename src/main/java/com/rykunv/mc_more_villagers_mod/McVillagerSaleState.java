package com.rykunv.mc_more_villagers_mod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/** Persistent timing data for one villager's inventory-sale showcase. */
public final class McVillagerSaleState {
    public static final long REFRESH_DELAY_TICKS = 200L;
    private long scheduledRefreshAt = Long.MAX_VALUE;
    private long refreshedDay = Long.MIN_VALUE;
    private List<ResourceLocation> displayedItems = List.of();
    private long observedInventoryRevision = Long.MIN_VALUE;
    private boolean nextSaleAwardsVillagerExperience = true;

    public void scheduleRefresh(long gameTime) {
        scheduledRefreshAt = Math.min(scheduledRefreshAt, gameTime + REFRESH_DELAY_TICKS);
    }

    public void observeInventoryRevision(long revision, long gameTime) {
        if (observedInventoryRevision != revision) {
            observedInventoryRevision = revision;
            if (refreshedDay != Long.MIN_VALUE) {
                scheduleRefresh(gameTime);
            }
        }
    }

    /** Alternates 1 and 0 XP, making the vanilla career thresholds take twice as many sales. */
    public boolean consumeVillagerExperienceForSale() {
        boolean award = nextSaleAwardsVillagerExperience;
        nextSaleAwardsVillagerExperience = !nextSaleAwardsVillagerExperience;
        return award;
    }

    /** The XP that a newly created offer must expose to the vanilla trade-screen preview. */
    public boolean willAwardVillagerExperienceForNextSale() {
        return nextSaleAwardsVillagerExperience;
    }

    public boolean shouldRefresh(long gameTime, long minecraftDay) {
        return (refreshedDay == Long.MIN_VALUE && scheduledRefreshAt == Long.MAX_VALUE)
                || gameTime >= scheduledRefreshAt
                || (refreshedDay != Long.MIN_VALUE && minecraftDay > refreshedDay);
    }

    public void markRefreshed(long gameTime) {
        refreshedDay = Math.floorDiv(gameTime, 24_000L);
        scheduledRefreshAt = Long.MAX_VALUE;
    }

    public List<ResourceLocation> displayedItems() {
        return displayedItems;
    }

    public void setDisplayedItems(List<ResourceLocation> displayedItems) {
        this.displayedItems = List.copyOf(displayedItems);
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("ScheduledRefreshAt", scheduledRefreshAt);
        tag.putLong("RefreshedDay", refreshedDay);
        tag.putBoolean("NextSaleAwardsVillagerExperience", nextSaleAwardsVillagerExperience);
        ListTag items = new ListTag();
        displayedItems.forEach(id -> items.add(StringTag.valueOf(id.toString())));
        tag.put("DisplayedItems", items);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        scheduledRefreshAt = tag.contains("ScheduledRefreshAt") ? tag.getLong("ScheduledRefreshAt") : Long.MAX_VALUE;
        refreshedDay = tag.contains("RefreshedDay") ? tag.getLong("RefreshedDay") : Long.MIN_VALUE;
        nextSaleAwardsVillagerExperience = !tag.contains("NextSaleAwardsVillagerExperience")
                || tag.getBoolean("NextSaleAwardsVillagerExperience");
        List<ResourceLocation> restored = new ArrayList<>();
        for (int index = 0; index < tag.getList("DisplayedItems", StringTag.TAG_STRING).size(); index++) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getList("DisplayedItems", StringTag.TAG_STRING).getString(index));
            if (id != null) {
                restored.add(id);
            }
        }
        displayedItems = List.copyOf(restored);
    }
}
