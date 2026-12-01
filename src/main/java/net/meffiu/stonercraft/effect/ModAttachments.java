package net.meffiu.stonercraft.effect;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.meffiu.stonercraft.StonerCraft;

/** Short-lived smoker state. Neither saved nor kept on death: a relog or respawn clears the lungs. */
public class ModAttachments {
    /** How much someone has smoked lately, as of {@code time}; it fades from there. */
    public record SmokeIntensity(float value, long time) {
    }

    /**
     * The last coughing fit, when the next one is due, and the coughs still to come in this one:
     * how many, when the next of them sounds and at what pitch and volume.
     */
    public record CoughFit(long time, long next, int coughsLeft, long coughAt, float pitch, float volume) {
    }

    public static final AttachmentType<SmokeIntensity> SMOKE_INTENSITY =
            AttachmentRegistry.create(StonerCraft.id("smoke_intensity"));
    public static final AttachmentType<CoughFit> COUGH_FIT = AttachmentRegistry.create(StonerCraft.id("cough_fit"));

    public static void initialize() {
    }
}
