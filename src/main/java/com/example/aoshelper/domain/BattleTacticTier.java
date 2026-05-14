package com.example.aoshelper.domain;

public enum BattleTacticTier {
    AFFRAY("Affray"),
    STRIKE("Strike"),
    DOMINATION("Domination");

    private final String displayName;

    BattleTacticTier(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
