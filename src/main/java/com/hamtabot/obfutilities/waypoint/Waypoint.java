package com.hamtabot.obfutilities.waypoint;

import java.util.regex.Pattern;

public class Waypoint {
    /** A percent sign is only escaped where it would read as an escape, so "100%" is shared as is. */
    private static final Pattern AMBIGUOUS_PERCENT = Pattern.compile("%(?=7C|3B|5D|25)");
    private static final Pattern ESCAPE = Pattern.compile("%(7C|3B|5D|25)");

    public String name;
    public int x, y, z;
    public String dimension;
    public int color;
    public boolean enabled;

    public Waypoint() { this.enabled = true; this.color = 0xFF00E5FF; }

    public Waypoint(String name, int x, int y, int z, String dimension, int color) {
        this.name      = name;
        this.x         = x;
        this.y         = y;
        this.z         = z;
        this.dimension = dimension;
        this.color     = color;
        this.enabled   = true;
    }

    public String toShareString() {
        String dim = dimension.replace("minecraft:", "");
        return escape(name) + "|" + x + "|" + y + "|" + z + "|" + dim + "|" + Integer.toHexString(color);
    }

    /** These characters separate the fields, the waypoints and the end of the chat link. */
    private static String escape(String name) {
        return AMBIGUOUS_PERCENT.matcher(name).replaceAll("%25")
                .replace("|", "%7C").replace(";", "%3B").replace("]", "%5D");
    }

    private static String unescape(String name) {
        return ESCAPE.matcher(name).replaceAll(m -> String.valueOf((char) Integer.parseInt(m.group(1), 16)));
    }

    public static Waypoint fromShareString(String s) {
        try {
            if (s == null || s.length() > 512) return null;
            String[] p = s.split("\\|");
            if (p.length < 6) return null;
            int x = Integer.parseInt(p[1]);
            int y = Integer.parseInt(p[2]);
            int z = Integer.parseInt(p[3]);
            if (y < -2048 || y > 2048) return null;
            String dim = p[4].contains(":") ? p[4] : "minecraft:" + p[4];
            if (p[5].length() > 8) return null;
            int color = (int) (Long.parseLong(p[5], 16) & 0xFFFFFFFFL);
            String name = unescape(p[0]);
            if (name.length() > 64) name = name.substring(0, 64);
            return new Waypoint(name, x, y, z, dim, color);
        } catch (Exception e) { return null; }
    }

    public String getDimShort() {
        if (dimension == null) return "?";
        return dimension.replace("minecraft:", "");
    }
}