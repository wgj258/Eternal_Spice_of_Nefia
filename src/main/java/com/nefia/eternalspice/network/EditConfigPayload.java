package com.nefia.eternalspice.network;

/** Host-only guide settings edit: client sends the complete desired values, server validates and persists. */
public record EditConfigPayload(String values) {
    public static EditConfigPayload of(int foodLevelCap, boolean elinDescription,
                                       boolean showIntuitiveDescription, boolean gourmetSystem) {
        return new EditConfigPayload(foodLevelCap + "," + (elinDescription ? 1 : 0) + ","
                + (showIntuitiveDescription ? 1 : 0) + "," + (gourmetSystem ? 1 : 0));
    }

    private String[] parts() {
        return values == null ? new String[0] : values.split(",", -1);
    }

    public int foodLevelCap() {
        String[] p = parts();
        try {
            return p.length > 0 ? Integer.parseInt(p[0]) : 15;
        } catch (NumberFormatException ignored) {
            return 15;
        }
    }

    public boolean elinDescription() { return flag(1, true); }
    public boolean showIntuitiveDescription() { return flag(2, false); }
    public boolean gourmetSystem() { return flag(3, true); }

    private boolean flag(int index, boolean fallback) {
        String[] p = parts();
        if (p.length <= index) return fallback;
        return p[index].equals("1") || Boolean.parseBoolean(p[index]);
    }
}
