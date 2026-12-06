package dev.xardas.nekorodynamictrees.plus;

/** Fixed values of what Dynamic Trees Plus has as config options (its defaults). */
public final class PlusSettings {
    /** Bone meal speeds up cactus growth. */
    public static final boolean CAN_BONE_MEAL_CACTUS = false;
    /** Cacti prickle only while the entity moves, like berry bushes. */
    public static final boolean CACTUS_PRICKLE_ON_MOVE_ONLY = true;
    /** Cacti destroy items that touch them. */
    public static final boolean CACTUS_KILL_ITEMS = false;
    /** With Dynamic Trees' replaceVanillaSapling: a placed mushroom becomes its dynamic version at once. */
    public static final boolean REPLACE_MUSHROOM_SAPLING_ON_PLACEMENT = false;
    /** With Dynamic Trees' replaceVanillaSapling: a mushroom growing into a huge one grows the dynamic version. */
    public static final boolean REPLACE_MUSHROOM_SAPLING_ON_GROWTH = true;

    private PlusSettings() { }
}
