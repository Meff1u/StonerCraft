package net.meffiu.stonercraft.effect;

import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.meffiu.stonercraft.StonerCraft;

/** Short-lived effect state. Neither saved nor kept on death: a relog or respawn clears the lungs. */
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

    /** A glide in progress: the height a tick ago and how far down it has carried the player. */
    public record Glide(double lastY, double descended) {
    }

    public static final AttachmentType<Glide> GLIDE = AttachmentRegistry.create(StonerCraft.id("glide"));
    public static final AttachmentType<SmokeIntensity> SMOKE_INTENSITY =
            AttachmentRegistry.create(StonerCraft.id("smoke_intensity"));
    public static final AttachmentType<CoughFit> COUGH_FIT = AttachmentRegistry.create(StonerCraft.id("cough_fit"));

    /** On a mob: players in Nirvana who attacked its kind nearby, and until what game time it counts. */
    public static final AttachmentType<Map<UUID, Long>> PROVOKED_BY =
            AttachmentRegistry.create(StonerCraft.id("provoked_by"));

    public static void initialize() {
    }
}
