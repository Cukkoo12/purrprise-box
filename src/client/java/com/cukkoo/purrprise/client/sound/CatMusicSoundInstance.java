package com.cukkoo.purrprise.client.sound;

import com.cukkoo.purrprise.PurrpriseMod;
import com.cukkoo.purrprise.block.GiftBoxBlock;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;

public class CatMusicSoundInstance extends MovingSoundInstance {
    private final BlockPos pos;

    public CatMusicSoundInstance(BlockPos pos) {
        super(PurrpriseMod.CAT_MUSIC_EVENT, SoundCategory.RECORDS, SoundInstance.createRandom());
        this.pos = pos;
        this.x = pos.getX() + 0.5;
        this.y = pos.getY() + 0.5;
        this.z = pos.getZ() + 0.5;
        this.volume = 1.0f;
        this.pitch = 1.0f;
        this.repeat = false;
        this.attenuationType = AttenuationType.LINEAR;
    }

    @Override
    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            this.setDone();
            return;
        }

        BlockState state = client.world.getBlockState(this.pos);
        // Kutu kırılırsa veya kapak kapanırsa müziği anında sustur
        if (!(state.getBlock() instanceof GiftBoxBlock) || !state.get(GiftBoxBlock.OPEN)) {
            this.setDone();
        }
    }
}
