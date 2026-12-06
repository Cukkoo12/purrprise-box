package com.cukkoo.purrprise.block;

import net.minecraft.util.StringIdentifiable;

public enum BoxColor implements StringIdentifiable {
    RED("red"),
    PINK("pink"),
    BLUE("blue"),
    BLACK("black");

    private final String name;

    BoxColor(String name) {
        this.name = name;
    }

    @Override
    public String asString() {
        return this.name;
    }
}