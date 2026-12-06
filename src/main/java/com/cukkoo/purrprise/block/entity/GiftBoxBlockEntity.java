package com.cukkoo.purrprise.block.entity;

import com.cukkoo.purrprise.PurrpriseMod;
import com.cukkoo.purrprise.block.GiftBoxBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class GiftBoxBlockEntity extends BlockEntity {
    public static final int SHOW_DURATION_TICKS = 245;
    public static Consumer<BlockPos> clientMusicStarter = pos -> {};

    private int remainingTicks = 0;
    private int animationTicks = 0;
    private float lidAngle = 0.0f;
    private float prevLidAngle = 0.0f;
    private boolean clientSoundTriggered = false;

    public GiftBoxBlockEntity(BlockPos pos, BlockState state) {
        super(PurrpriseMod.GIFT_BOX_BLOCK_ENTITY, pos, state);
    }

    public void startShow() {
        this.remainingTicks = SHOW_DURATION_TICKS;
        this.animationTicks = 0;
        this.markDirty();
    }

    public int getAnimationTicks() {
        return this.animationTicks;
    }

    public float getLidAngle() {
        return this.lidAngle;
    }

    public float getPrevLidAngle() {
        return this.prevLidAngle;
    }

    public static void tick(World world, BlockPos pos, BlockState state, GiftBoxBlockEntity be) {
        boolean isOpen = state.get(GiftBoxBlock.OPEN);
        be.prevLidAngle = be.lidAngle;

        if (isOpen) {
            be.animationTicks++;
            be.lidAngle = Math.min(1.0f, be.lidAngle + 0.16f);

            if (!world.isClient) {
                if (be.remainingTicks > 0) {
                    be.remainingTicks--;
                } else {
                    world.setBlockState(pos, state.with(GiftBoxBlock.OPEN, false), Block.NOTIFY_ALL);
                    world.playSound(null, pos, SoundEvents.BLOCK_CHEST_CLOSE, SoundCategory.BLOCKS, 0.75f, 1.35f);
                    be.markDirty();
                }
            } else {
                if (!be.clientSoundTriggered) {
                    be.clientSoundTriggered = true;
                    clientMusicStarter.accept(pos);
                }

                if (be.animationTicks % 18 == 0) {
                    world.addParticle(
                            ParticleTypes.NOTE,
                            pos.getX() + 0.5 + (world.random.nextDouble() - 0.5) * 0.35,
                            pos.getY() + 1.05,
                            pos.getZ() + 0.5 + (world.random.nextDouble() - 0.5) * 0.35,
                            world.random.nextDouble(),
                            0.0,
                            0.0
                    );
                }
            }
        } else {
            be.lidAngle = Math.max(0.0f, be.lidAngle - 0.16f);
            be.animationTicks = 0;
            be.clientSoundTriggered = false;
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        nbt.putInt("RemainingTicks", this.remainingTicks);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        this.remainingTicks = nbt.getInt("RemainingTicks");
    }

    @Nullable
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registryLookup) {
        return createNbt(registryLookup);
    }
}