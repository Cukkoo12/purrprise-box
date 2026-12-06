package com.cukkoo.purrprise;

import com.cukkoo.purrprise.block.entity.GiftBoxBlockEntity;
import com.cukkoo.purrprise.client.particle.ConfettiParticle;
import com.cukkoo.purrprise.client.render.GiftBoxBlockEntityRenderer;
import com.cukkoo.purrprise.client.sound.CatMusicSoundInstance;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

public class PurrpriseClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlock(PurrpriseMod.GIFT_BOX_BLOCK, RenderLayer.getCutout());
        BlockEntityRendererFactories.register(PurrpriseMod.GIFT_BOX_BLOCK_ENTITY, GiftBoxBlockEntityRenderer::new);
        ParticleFactoryRegistry.getInstance().register(PurrpriseMod.CONFETTI_PARTICLE, ConfettiParticle.Factory::new);

        GiftBoxBlockEntity.clientMusicStarter = pos -> {
            MinecraftClient client = MinecraftClient.getInstance();
            client.getSoundManager().play(new CatMusicSoundInstance(pos));
        };
    }
}