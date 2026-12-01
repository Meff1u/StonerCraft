package net.meffiu.stonercraft.effect;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.item.HempStrain;

/**
 * Effect state. Nothing is kept on death. Only the strain of a bad trip and eaten food are saved: a
 * relog clears the lungs, but the effect itself and the food in the stomach survive it.
 */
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

    /** How much someone has overdone it, as of {@code time}; fades much slower than the cough's intensity. */
    public record SmokeExcess(float value, long time) {
    }

    /** A glide in progress: the height a tick ago and how far down it has carried the player. */
    public record Glide(double lastY, double descended) {
    }

    public static final AttachmentType<Glide> GLIDE = AttachmentRegistry.create(StonerCraft.id("glide"));
    public static final AttachmentType<SmokeIntensity> SMOKE_INTENSITY =
            AttachmentRegistry.create(StonerCraft.id("smoke_intensity"));
    public static final AttachmentType<CoughFit> COUGH_FIT = AttachmentRegistry.create(StonerCraft.id("cough_fit"));

    public static final AttachmentType<SmokeExcess> SMOKE_EXCESS =
            AttachmentRegistry.create(StonerCraft.id("smoke_excess"));

    /** The strain behind the current warning or bad trip; the client needs it for its look. */
    public static final AttachmentType<HempStrain> BAD_TRIP_STRAIN = AttachmentRegistry.create(
            StonerCraft.id("bad_trip_strain"), builder -> builder.persistent(HempStrain.CODEC)
                    .syncWith(HempStrain.STREAM_CODEC, AttachmentSyncPredicate.targetOnly()));

    /** On a mob: players in Nirvana who attacked its kind nearby, and until what game time it counts. */
    public static final AttachmentType<Map<UUID, Long>> PROVOKED_BY =
            AttachmentRegistry.create(StonerCraft.id("provoked_by"));

    /** Eaten hemp that has not kicked in yet. */
    public static final AttachmentType<List<Edibles.PendingDose>> PENDING_DOSES = AttachmentRegistry.create(
            StonerCraft.id("pending_doses"), builder -> builder.persistent(Edibles.PendingDose.CODEC.listOf()));

    /** Points of eaten food behind each strain effect; they set its level. */
    public static final AttachmentType<Map<HempStrain, Integer>> EDIBLE_POINTS = AttachmentRegistry.create(
            StonerCraft.id("edible_points"),
            builder -> builder.persistent(Codec.unboundedMap(HempStrain.CODEC, Codec.INT)));

    public static void initialize() {
    }
}
