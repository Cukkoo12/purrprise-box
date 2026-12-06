package com.cukkoo.purrprise;

import com.cukkoo.purrprise.block.GiftBoxBlock;
import com.cukkoo.purrprise.block.entity.GiftBoxBlockEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PurrpriseMod implements ModInitializer {
    public static final String MOD_ID = "purrprise";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Identifier CAT_MUSIC_ID = id("cat_music");
    public static final SoundEvent CAT_MUSIC_EVENT = SoundEvent.of(CAT_MUSIC_ID);

    public static final Identifier BOX_POP_ID = id("box_pop");
    public static final SoundEvent BOX_POP_EVENT = SoundEvent.of(BOX_POP_ID);

    public static final SimpleParticleType CONFETTI_PARTICLE = FabricParticleTypes.simple();

    public static final Block GIFT_BOX_BLOCK = new GiftBoxBlock(
            AbstractBlock.Settings.create()
                    .strength(0.8f)
                    .sounds(BlockSoundGroup.WOOL)
                    .nonOpaque()
                    .luminance(state -> state.get(GiftBoxBlock.OPEN) ? 7 : 0)
    );

    public static final Item GIFT_BOX_ITEM = new BlockItem(GIFT_BOX_BLOCK, new Item.Settings());

    public static final BlockEntityType<GiftBoxBlockEntity> GIFT_BOX_BLOCK_ENTITY =
            BlockEntityType.Builder.create(GiftBoxBlockEntity::new, GIFT_BOX_BLOCK).build(null);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        Registry.register(Registries.SOUND_EVENT, CAT_MUSIC_ID, CAT_MUSIC_EVENT);
        Registry.register(Registries.SOUND_EVENT, BOX_POP_ID, BOX_POP_EVENT);
        Registry.register(Registries.PARTICLE_TYPE, id("confetti"), CONFETTI_PARTICLE);
        Registry.register(Registries.BLOCK, id("gift_box"), GIFT_BOX_BLOCK);
        Registry.register(Registries.ITEM, id("gift_box"), GIFT_BOX_ITEM);
        Registry.register(Registries.BLOCK_ENTITY_TYPE, id("gift_box"), GIFT_BOX_BLOCK_ENTITY);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(GIFT_BOX_ITEM);
        });

        LOGGER.info("Purrprise Box initialized!");
    }
}