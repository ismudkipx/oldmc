package me.mudkipx.oldmc.config;

public enum DebugLayout {
    MC_26_3("26.3"), MC_1_21_8("1.21.8"), OFF("off");

    static final DebugLayout DEFAULT = MC_1_21_8;
    final String key;

    DebugLayout(String key) {
        this.key = key;
    }

    static DebugLayout fromKey(String key) {
        for (var layout : values()) {
            if (layout.key.equals(key)) return layout;
        }
        return null;
    }
}
