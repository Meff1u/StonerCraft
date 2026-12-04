package net.meffiu.stonercraft.client.effect;

import net.meffiu.stonercraft.client.config.ClientConfig;
import net.meffiu.stonercraft.effect.ModEffects;
import net.meffiu.stonercraft.effect.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

/** Nirvana's looping hum, heard only by the affected player. */
public class NirvanaSoundInstance extends AbstractTickableSoundInstance {
    private static final float VOLUME = 0.6f;
    private static final float PITCH = 0.6f;
    // Milk or death remove the effect without a blend out, so the volume never jumps (1 s to silence)
    private static final float MAX_STEP_PER_TICK = VOLUME / 20;

    public NirvanaSoundInstance() {
        super(ModSounds.NIRVANA_AMBIENT, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0f;
        this.pitch = PITCH;
        follow(Minecraft.getInstance().player);
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        LocalPlayer player = Minecraft.getInstance().player;
        // Also stops at once when turned off in the settings while it plays
        if (player == null || !ClientConfig.get().nirvanaSound()) {
            stop();
            return;
        }
        follow(player);
        float target = VOLUME * HighVisuals.nirvanaStrength(1.0f);
        volume += Mth.clamp(target - volume, -MAX_STEP_PER_TICK, MAX_STEP_PER_TICK);
        if (volume <= 0.0f && !player.hasEffect(ModEffects.NIRVANA)) {
            stop();
        }
    }

    private void follow(LocalPlayer player) {
        x = player.getX();
        y = player.getEyeY();
        z = player.getZ();
    }
}
