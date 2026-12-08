package net.meffiu.stonercraft.client.animation;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.animation.layered.modifier.AbstractFadeModifier;
import com.zigythebird.playeranimcore.animation.layered.modifier.MirrorModifier;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import com.zigythebird.playeranimcore.easing.EasingType;
import com.zigythebird.playeranimcore.enums.PlayState;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.item.BongItem;
import net.meffiu.stonercraft.item.JointItem;
import net.meffiu.stonercraft.item.LitJointItem;
import net.meffiu.stonercraft.item.ModItems;
import net.meffiu.stonercraft.item.RollingPaperItem;
import net.meffiu.stonercraft.item.VaporizerItem;
import net.meffiu.stonercraft.item.WateringCanItem;
import net.meffiu.stonercraft.network.PlayerAnimationPayload;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Body animations of smoking and watering, played with Player Animation Library.
 * Animations are written for the right hand and mirrored when the left one does the work.
 */
public final class ModPlayerAnimations {
    // Held-use animations, driven by the item in use, which vanilla syncs for every player
    private static final Identifier USE_LAYER = StonerCraft.id("use");
    // One-off animations from PlayerAnimationPayload; above USE so a cough cuts into a puff
    private static final Identifier ACTION_LAYER = StonerCraft.id("action");
    // PAL: 1000 is emotes, 1500 and up gameplay
    private static final int USE_PRIORITY = 1500;
    private static final int ACTION_PRIORITY = 1600;

    private static final Identifier JOINT_PUFF = StonerCraft.id("joint_puff");
    private static final Identifier JOINT_EXHALE = StonerCraft.id("joint_exhale");
    private static final Identifier VAPORIZER_PUFF = StonerCraft.id("vaporizer_puff");
    private static final Identifier VAPORIZER_EXHALE = StonerCraft.id("vaporizer_exhale");
    private static final Identifier VAPORIZER_LOAD = StonerCraft.id("vaporizer_load");
    private static final Identifier ROLLING = StonerCraft.id("rolling");
    private static final Identifier LIGHT_IGNITER = StonerCraft.id("light_igniter");
    private static final Identifier LIGHT_FIRE = StonerCraft.id("light_fire");
    private static final Identifier LIGHT_LIGHTER = StonerCraft.id("light_lighter");
    private static final Identifier LIGHT_LIGHTER_DONE = StonerCraft.id("light_lighter_done");
    private static final Identifier COUGH = StonerCraft.id("cough");
    private static final Identifier BONG_HIT = StonerCraft.id("bong_hit");
    private static final Identifier BONG_EXHALE = StonerCraft.id("bong_exhale");
    private static final Identifier BONG_HIT_LIGHTER = StonerCraft.id("bong_hit_lighter");
    private static final Identifier BONG_PACK = StonerCraft.id("bong_pack");
    private static final Identifier WATERING_POUR = StonerCraft.id("watering_pour");
    // Every animated bone at rest: fading into it eases the body back after an interrupted use
    private static final Identifier REST = StonerCraft.id("rest");

    private static final int FADE_TICKS = 3;
    private static final int REST_FADE_TICKS = 5;
    // The pouring animation is a loop that starts in the pose, so the fade is the whole lift
    private static final int POUR_FADE_TICKS = 6;
    // After a joint is lit the flame burns on until the thumb shuts the lid (light_lighter_done)
    private static final int LIGHTER_CLOSE_DELAY = 3;

    // First person shows the third-person arms during an animation; only the ones doing something
    private static final FirstPersonConfiguration ONE_HAND = new FirstPersonConfiguration(true, false, true, false, false);
    private static final FirstPersonConfiguration BOTH_HANDS = new FirstPersonConfiguration(true, true, true, true, false);

    private static final Map<Avatar, UseState> USE_STATES = new WeakHashMap<>();

    public static final int LIGHTER_SHUT = 0;
    public static final int LIGHTER_OPEN = 1;
    public static final int LIGHTER_BURNING = 2;

    private ModPlayerAnimations() {
    }

    public static void initialize() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(USE_LAYER, USE_PRIORITY, ModPlayerAnimations::controller);
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(ACTION_LAYER, ACTION_PRIORITY, ModPlayerAnimations::controller);
        ClientTickEvents.END_LEVEL_TICK.register(ModPlayerAnimations::tick);
    }

    /** Plays a one-off animation the server sent. */
    public static void play(AbstractClientPlayer player, PlayerAnimationPayload.Animation animation, InteractionHand hand) {
        PlayerAnimationController controller = layer(player, ACTION_LAYER);
        if (controller == null) {
            return;
        }
        Identifier id = switch (animation) {
            case LIGHT_IGNITER -> LIGHT_IGNITER;
            case LIGHT_FIRE -> LIGHT_FIRE;
            case COUGH -> COUGH;
        };
        start(controller, id, isLeft(player, hand), BOTH_HANDS, FADE_TICKS);
    }

    private static PlayerAnimationController controller(Avatar avatar) {
        // Only triggered animations: the state handler never picks one itself
        PlayerAnimationController controller = new PlayerAnimationController(avatar, (c, state, setter) -> PlayState.STOP);
        controller.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
        // First, so it mirrors the fades added after it as well
        controller.addModifierLast(new MirrorModifier());
        return controller;
    }

    private static void tick(ClientLevel level) {
        for (AbstractClientPlayer player : level.players()) {
            UseState state = USE_STATES.computeIfAbsent(player, p -> new UseState());
            Use use = Use.of(player);
            // A hit keeps the animation it started with: lighting the bowl changes what Use.of would pick
            if (use != null && use.isBongHit() && state.use != null && state.use.isBongHit()) {
                use = state.use;
            }
            if (use != state.use) {
                PlayerAnimationController controller = layer(player, USE_LAYER);
                if (controller != null) {
                    if (use != null) {
                        state.left = isLeft(player, player.getUsedItemHand());
                        start(controller, use.hold, state.left, use.firstPerson, use.fadeTicks);
                    } else {
                        finish(controller, state);
                    }
                }
                if (use == null && state.use == Use.JOINT_LIGHT && state.ticks >= state.use.duration - 1) {
                    state.flameUntil = level.getGameTime() + LIGHTER_CLOSE_DELAY;
                }
                state.use = use;
            }
            if (use != null) {
                state.ticks = player.getTicksUsingItem();
            }
        }
    }

    /**
     * The lighter's look for the item model (stonercraft:lighter): 0 shut, 1 lid open, 2 burning. Follows the
     * held use of the other hand, which vanilla syncs for every player, so it needs no packets of its own.
     */
    public static int lighterPhase(LivingEntity owner, long gameTime) {
        UseState state = owner instanceof Avatar avatar ? USE_STATES.get(avatar) : null;
        if (state == null) {
            return LIGHTER_SHUT;
        }
        if (owner.isUsingItem() && state.use == Use.JOINT_LIGHT) {
            int ticks = owner.getTicksUsingItem();
            return ticks < JointItem.LIGHTER_OPEN_TICK ? LIGHTER_SHUT : ticks < JointItem.LIGHTER_STRIKE_TICK ? LIGHTER_OPEN : LIGHTER_BURNING;
        }
        if (owner.isUsingItem() && state.use == Use.BONG_LIGHTER) {
            int ticks = owner.getTicksUsingItem();
            if (ticks < BongItem.LIGHTER_OPEN_TICK || ticks >= BongItem.LIGHTER_CLOSE_TICK) {
                return LIGHTER_SHUT;
            }
            return ticks >= BongItem.LIGHTER_STRIKE_TICK && ticks <= BongItem.LIGHTER_FLAME_END_TICK ? LIGHTER_BURNING : LIGHTER_OPEN;
        }
        return gameTime < state.flameUntil ? LIGHTER_BURNING : LIGHTER_SHUT;
    }

    /** The use stopped: a finished puff exhales, anything cut short eases back to rest. */
    private static void finish(PlayerAnimationController controller, UseState state) {
        boolean completed = state.ticks >= state.use.duration - 1;
        if (completed && state.use.done == null) {
            // Rolling ends at rest by itself
            return;
        }
        Identifier next = completed ? state.use.done : REST;
        start(controller, next, state.left, state.use.firstPerson, completed ? FADE_TICKS : REST_FADE_TICKS);
    }

    private static void start(PlayerAnimationController controller, Identifier animation, boolean left,
            FirstPersonConfiguration firstPerson, int fadeTicks) {
        if (controller.getModifier(0) instanceof MirrorModifier mirror) {
            mirror.enabled = left;
        }
        // PAL reads this straight from the controller, past the mirror modifier, so swap the sides here
        controller.setFirstPersonConfiguration(left ? mirrored(firstPerson) : firstPerson);
        controller.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(fadeTicks, EasingType.EASE_IN_OUT_SINE), animation);
    }

    private static FirstPersonConfiguration mirrored(FirstPersonConfiguration config) {
        return new FirstPersonConfiguration(config.isShowLeftArm(), config.isShowRightArm(),
                config.isShowLeftItem(), config.isShowRightItem(), config.isShowArmor());
    }

    private static @Nullable PlayerAnimationController layer(AbstractClientPlayer player, Identifier id) {
        return PlayerAnimationAccess.getPlayerAnimationLayer(player, id) instanceof PlayerAnimationController controller
                ? controller : null;
    }

    private static boolean isLeft(AbstractClientPlayer player, InteractionHand hand) {
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        return arm == HumanoidArm.LEFT;
    }

    private enum Use {
        // Lighting a joint with a lighter: the flame shows in the other hand (lighterPhase)
        JOINT_LIGHT(ModItems.JOINT, JointItem.LIGHTER_TICKS, LIGHT_LIGHTER, LIGHT_LIGHTER_DONE, BOTH_HANDS, FADE_TICKS),
        JOINT(ModItems.LIT_JOINT, LitJointItem.PUFF_TICKS, JOINT_PUFF, JOINT_EXHALE, ONE_HAND, FADE_TICKS),
        VAPORIZER(ModItems.VAPORIZER, VaporizerItem.PUFF_TICKS, VAPORIZER_PUFF, VAPORIZER_EXHALE, ONE_HAND, FADE_TICKS),
        // Ends at rest by itself; the first puff may follow straight away
        VAPORIZER_LOAD(null, VaporizerItem.LOAD_TICKS, ModPlayerAnimations.VAPORIZER_LOAD, null, BOTH_HANDS, FADE_TICKS),
        ROLLING_PAPER(ModItems.ROLLING_PAPER, RollingPaperItem.ROLL_TICKS, ROLLING, null, BOTH_HANDS, FADE_TICKS),
        // Any of the bongs; which one of the two the other hand decides
        BONG(null, BongItem.HIT_TICKS, BONG_HIT, BONG_EXHALE, BOTH_HANDS, FADE_TICKS),
        // A cold bowl lit with a lighter: the free hand holds the flame over it
        BONG_LIGHTER(null, BongItem.HIT_TICKS, BONG_HIT_LIGHTER, BONG_EXHALE, BOTH_HANDS, FADE_TICKS),
        BONG_PACK(null, BongItem.PACK_TICKS, ModPlayerAnimations.BONG_PACK, null, BOTH_HANDS, FADE_TICKS),
        // Pouring never completes: letting go always eases back to rest
        WATERING_CAN(ModItems.WATERING_CAN, WateringCanItem.USE_TICKS, WATERING_POUR, null, ONE_HAND, POUR_FADE_TICKS);

        private final @Nullable Item item;
        private final int duration;
        private final Identifier hold;
        private final @Nullable Identifier done;
        private final FirstPersonConfiguration firstPerson;
        private final int fadeTicks;

        Use(@Nullable Item item, int duration, Identifier hold, @Nullable Identifier done, FirstPersonConfiguration firstPerson,
                int fadeTicks) {
            this.item = item;
            this.duration = duration;
            this.hold = hold;
            this.done = done;
            this.firstPerson = firstPerson;
            this.fadeTicks = fadeTicks;
        }

        private boolean isBongHit() {
            return this == BONG || this == BONG_LIGHTER;
        }

        private static @Nullable Use of(AbstractClientPlayer player) {
            if (!player.isUsingItem()) {
                return null;
            }
            ItemStack used = player.getUseItem();
            if (used.getItem() instanceof BongItem) {
                if (BongItem.actionOf(player, used) == BongItem.Action.PACK) {
                    return BONG_PACK;
                }
                return BongItem.lightsWithLighter(player, used, player.getTicksUsingItem(), player.level().getGameTime())
                        ? BONG_LIGHTER : BONG;
            }
            if (used.is(ModItems.VAPORIZER) && VaporizerItem.isLoading(used)) {
                return VAPORIZER_LOAD;
            }
            for (Use use : values()) {
                if (use.item != null && used.is(use.item)) {
                    return use;
                }
            }
            return null;
        }
    }

    private static final class UseState {
        private @Nullable Use use;
        private int ticks;
        private boolean left;
        private long flameUntil;
    }
}
