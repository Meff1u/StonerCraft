package net.meffiu.stonercraft.datagen;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.datagen.v1.builder.SoundTypeBuilder;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricSoundsProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.meffiu.stonercraft.effect.ModSounds;
import net.minecraft.core.HolderLookup;
import net.minecraft.sounds.SoundEvents;

public class ModSoundProvider extends FabricSoundsProvider {
    public ModSoundProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void configure(HolderLookup.Provider registries, SoundExporter exporter) {
        // A donkey's grunt, pitched at random, passes for a game-style cough. The subtitle key is
        // subtitles.stonercraft.cough
        exporter.add(ModSounds.COUGH, SoundTypeBuilder.of(ModSounds.COUGH)
                .sound(SoundTypeBuilder.RegistrationBuilder.ofEvent(SoundEvents.DONKEY_HURT)));
        // The conduit's hum, slowed down by the sound instance, until we have our own loop
        exporter.add(ModSounds.NIRVANA_AMBIENT, SoundTypeBuilder.of(ModSounds.NIRVANA_AMBIENT)
                .sound(SoundTypeBuilder.RegistrationBuilder.ofEvent(SoundEvents.CONDUIT_AMBIENT)));
        // Bad trip: the warden's heartbeat, until we have our own
        exporter.add(ModSounds.HEARTBEAT, SoundTypeBuilder.of(ModSounds.HEARTBEAT)
                .sound(SoundTypeBuilder.RegistrationBuilder.ofEvent(SoundEvents.WARDEN_HEARTBEAT)));
    }

    @Override
    public String getName() {
        return "Sounds";
    }
}
