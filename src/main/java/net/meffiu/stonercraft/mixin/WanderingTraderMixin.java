package net.meffiu.stonercraft.mixin;

import net.meffiu.stonercraft.trade.ModVillagerTrades;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Vanilla tags would only give seeds a random chance, so the trader gets its own extra trade set
@Mixin(WanderingTrader.class)
public abstract class WanderingTraderMixin extends AbstractVillager {
    private WanderingTraderMixin(EntityType<? extends AbstractVillager> type, Level level) {
        super(type, level);
    }

    @Inject(method = "updateTrades", at = @At("TAIL"))
    private void stonercraft$addHempSeedOffer(ServerLevel level, CallbackInfo ci) {
        addOffersFromTradeSet(level, getOffers(), ModVillagerTrades.HEMP_SEEDS_SET);
    }
}
