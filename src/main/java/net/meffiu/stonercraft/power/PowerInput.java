package net.meffiu.stonercraft.power;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import team.reborn.energy.api.EnergyStorage;
import team.reborn.energy.api.base.SimpleEnergyStorage;

/**
 * Power for an electric device: a redstone signal, or else energy (E) from other mods in a small
 * buffer. Redstone comes first, so the buffer is not drained while a signal is on. Energy gives
 * no bonus; it only saves running redstone through a modded base.
 */
public class PowerInput {
    // 1000 E keeps the hungriest lamp lit for over 10 seconds after its cable is cut
    public static final long CAPACITY = 1000;
    // A low voltage cable of Tech Reborn moves 32 E/t
    public static final long MAX_INSERT = 32;

    private final Buffer buffer;
    private PowerSource source = PowerSource.NONE;

    /** @param onChanged called when pipes or cables change the stored energy, usually {@code setChanged} */
    public PowerInput(Runnable onChanged) {
        this.buffer = new Buffer(onChanged);
    }

    /**
     * Powers the device for one tick: free with a redstone signal, otherwise it takes
     * {@code perTick} E from the buffer if there is enough. Returns whether the device runs.
     */
    public boolean draw(boolean redstone, long perTick) {
        if (redstone) {
            source = PowerSource.REDSTONE;
        } else if (buffer.amount >= perTick) {
            buffer.amount -= perTick;
            source = PowerSource.ENERGY;
        } else {
            source = PowerSource.NONE;
        }
        return source != PowerSource.NONE;
    }

    /** For a tick with nothing to do: records what would power the device without drawing any energy. */
    public void standby(boolean redstone) {
        source = redstone ? PowerSource.REDSTONE : buffer.amount > 0 ? PowerSource.ENERGY : PowerSource.NONE;
    }

    public PowerSource source() {
        return source;
    }

    public long amount() {
        return buffer.amount;
    }

    /** Energy can be piped in from any side, never out. */
    public EnergyStorage storage() {
        return buffer;
    }

    public void save(ValueOutput output) {
        output.putLong("energy", buffer.amount);
    }

    public void load(ValueInput input) {
        buffer.amount = Math.clamp(input.getLongOr("energy", 0L), 0L, CAPACITY);
    }

    private static class Buffer extends SimpleEnergyStorage {
        private final Runnable onChanged;

        private Buffer(Runnable onChanged) {
            super(CAPACITY, MAX_INSERT, 0);
            this.onChanged = onChanged;
        }

        @Override
        protected void onFinalCommit() {
            onChanged.run();
        }
    }
}
