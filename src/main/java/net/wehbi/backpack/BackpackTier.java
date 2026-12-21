
package net.wehbi.backpack;

public enum BackpackTier {

    COPPER("Kupfer", 9),
    IRON("Eisen", 18),
    GOLD("Gold", 27),
    DIAMOND("Diamant", 36),
    NETHERITE("Netherite", 54);

    private final String displayName;
    private final int slots;

    BackpackTier(String displayName, int slots) {
        this.displayName = displayName;
        this.slots = slots;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getSlots() {
        return slots;
    }

    public BackpackTier getNextTier() {
        int next = ordinal() + 1;

        if (next >= values().length) {
            return null;
        }

        return values()[next];
    }
}

