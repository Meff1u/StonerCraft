package net.meffiu.stonercraft.entity;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The figure of a bad trip. It never exists on the server: the client adds it to the tripping
 * player's own level only, so nobody else can see it and nothing can touch it.
 */
public class BadTripGuy extends Entity {
    // The head follows the watched player; the body turns after it slowly, and only when the head
    // can't turn any further
    private static final float MAX_HEAD_TURN = 60.0f;
    private static final float BODY_TURN_PER_TICK = 2.0f;

    private @Nullable Entity watched;
    private float headYRot;
    private float headYRotO;

    public BadTripGuy(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public void watch(Entity target) {
        watched = target;
        float yaw = yawTowards(target);
        setYRot(yaw);
        headYRot = yaw;
        setOldRot();
        headYRotO = yaw;
    }

    @Override
    public void tick() {
        headYRotO = headYRot;
        if (watched == null || watched.isRemoved()) {
            return;
        }
        float target = yawTowards(watched);
        float body = getYRot();
        float off = Mth.wrapDegrees(target - body);
        if (Math.abs(off) > MAX_HEAD_TURN) {
            body += Math.clamp(off - Math.copySign(MAX_HEAD_TURN, off), -BODY_TURN_PER_TICK, BODY_TURN_PER_TICK);
            setYRot(body);
        }
        headYRot = body + Math.clamp(Mth.wrapDegrees(target - body), -MAX_HEAD_TURN, MAX_HEAD_TURN);
    }

    private float yawTowards(Entity target) {
        Vec3 to = target.position().subtract(position());
        return (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90.0f;
    }

    public float getHeadYRot(float partialTicks) {
        return Mth.rotLerp(partialTicks, headYRotO, headYRot);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
        throw new IllegalStateException("Bad Trip Guy exists only on the client");
    }

    @Override
    public final boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }
}
