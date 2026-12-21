package com.ebicep.warlords.player.general;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

// TODO: fix the display issue with these in the current resource pack. Possibly just change them outright
public enum SpecType {

    DAMAGE("Damage", new ItemStack(Material.NETHER_WART, 1), "\uD83D\uDDE1", NamedTextColor.RED), //銌
    TANK("Tank", new ItemStack(Material.CLAY_BALL, 1), "◎", NamedTextColor.YELLOW), //鉰
    HEALER("Healer", new ItemStack(Material.CYAN_DYE), "⌘", NamedTextColor.GREEN), //銀

    ;

    public static final SpecType[] VALUES = values();
    public final String name;
    public final ItemStack itemStack;
    public final String symbol;
    private final NamedTextColor textColor;

    SpecType(String name, ItemStack itemStack, String symbol, NamedTextColor textColor) {
        this.name = name;
        this.itemStack = itemStack;
        this.symbol = symbol;
        this.textColor = textColor;
    }

    public Component getColoredSymbol() {
        return Component.text(symbol, textColor);
    }

    public NamedTextColor getTextColor() {
        return textColor;
    }
}
