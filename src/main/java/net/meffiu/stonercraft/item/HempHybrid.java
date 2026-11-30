package net.meffiu.stonercraft.item;

/**
 * Names of the six strain pairs. The name does not depend on which strain is the mother,
 * the tooltip shows the order next to it.
 */
public enum HempHybrid {
    MEADOW_KUSH("meadow_kush", HempStrain.PLAINS, HempStrain.HIGHLAND),
    GOLDEN_HAZE("golden_haze", HempStrain.PLAINS, HempStrain.SAVANNA),
    LAGOON_DREAM("lagoon_dream", HempStrain.PLAINS, HempStrain.JUNGLE),
    EMBER_KUSH("ember_kush", HempStrain.HIGHLAND, HempStrain.SAVANNA),
    VIOLET_MIST("violet_mist", HempStrain.HIGHLAND, HempStrain.JUNGLE),
    MONSOON_HAZE("monsoon_haze", HempStrain.SAVANNA, HempStrain.JUNGLE);

    private final String name;
    private final HempStrain first;
    private final HempStrain second;

    HempHybrid(String name, HempStrain first, HempStrain second) {
        this.name = name;
        this.first = first;
        this.second = second;
    }

    /** The hybrid of two different strains, in either order. */
    public static HempHybrid of(HempStrain a, HempStrain b) {
        for (HempHybrid hybrid : values()) {
            if ((hybrid.first == a && hybrid.second == b) || (hybrid.first == b && hybrid.second == a)) {
                return hybrid;
            }
        }
        throw new IllegalArgumentException("No hybrid of " + a + " and " + b);
    }

    public String translationKey() {
        return "hybrid.stonercraft." + name;
    }
}
