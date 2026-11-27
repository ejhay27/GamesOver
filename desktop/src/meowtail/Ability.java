package meowtail;

public class Ability {
    private final String name;
    private final String color;
    private final int damage;
    private final int mana;
    private final int price;
    private final int element;

    public Ability(String name, int damage, int mana, int price, String color) {
        this(name, damage, mana, price, color, elementOf(name));
    }

    public Ability(String name, int damage, int mana, int price, String color, int element) {
        this.element = element;
        this.name = name;
        this.damage = damage;
        this.mana = mana;
        this.price = price;
        this.color = color;
    }

    public int getCooldown() {
        return damage <= 250 ? 1 : damage <= 450 ? 2 : 3;
    }

    public int getElement() {
        return element;
    }

    private static int elementOf(String name) {
        return switch (name) {
            case "Flame Paw", "Meteor Meow", "Solar Flare", "Inferno Paws", "Solar Scratch", "Nova Scratch", "Comet Claw" -> 1;
            case "Frost Paw", "Crystal Scratch", "Blizzard Paws", "Frozen Crown" -> 2;
            case "Thunder Stomp", "Thunder Meow", "Thunder Sun" -> 3;
            case "Void Claw", "Dread Roar", "Obsidian Rush", "Shadow Pounce", "Moon Claw", "Nightmare Stare", "Moonlit Fury", "Cataclysm Gaze", "Larry's Last Roar", "Lunar Eclipse" -> 4;
            case "Leaf Storm", "Petal Pounce", "Forest Spirit", "Verdant Roar" -> 5;
            case "Bubble Paw" -> 6;
            case "Wind Whisker", "Cloud Swipe", "Tempest Roar" -> 7;
            case "Iron Slam", "Titan Paw", "Pebble Claw" -> 8;
            case "Honey Swipe", "Golden Claw", "Honey Crown", "Star Pounce", "Aurora Paw", "Royal Scratch", "Royal Eclipse" -> 9;
            default -> 0;
        };
    }

    public String getName() {
        return name;
    }

    public int getDamage() {
        return damage;
    }

    public int getMana() {
        return mana;
    }

    public int getPrice() {
        return price;
    }

    public String getColor() {
        return color;
    }
}
