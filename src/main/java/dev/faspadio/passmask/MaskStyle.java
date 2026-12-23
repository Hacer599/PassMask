package dev.faspadio.passmask;

public enum MaskStyle {
    MOSAIC("mosaic"),
    SOFT("soft"),
    BLACK("black");

    private static final MaskStyle[] ORDER = values();
    private final String identifier;

    MaskStyle(String identifier) {
        this.identifier = identifier;
    }

    public String id() {
        return identifier;
    }

    public MaskStyle next() {
        return ORDER[(ordinal() + 1) % ORDER.length];
    }

    public static MaskStyle fromId(String identifier) {
        for (MaskStyle style : ORDER) {
            if (style.identifier.equals(identifier)) {
                return style;
            }
        }
        return MOSAIC;
    }
}
