package hu.blatantep;

public enum AimPart {
    HEAD("Fej", 1.62),
    BODY("Mell", 0.9),
    FEET("Láb", 0.05);

    public final String label;
    public final double yOffset;

    AimPart(String label, double yOffset) {
        this.label = label;
        this.yOffset = yOffset;
    }

    public AimPart next() {
        AimPart[] v = values();
        return v[(ordinal() + 1) % v.length];
    }
}
