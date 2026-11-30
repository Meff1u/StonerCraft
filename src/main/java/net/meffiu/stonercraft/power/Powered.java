package net.meffiu.stonercraft.power;

/** A block entity that runs on redstone or energy through a {@link PowerInput}. */
public interface Powered {
    PowerInput power();
}
