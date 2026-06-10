/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreUtils;

import java.awt.*;
import java.io.IOException;
import java.util.Objects;

/**
 * Contains Game General Data
 */
public final class UDataContainer {
    public final static String NAME_NONE                = "NONE";
    /**
     * Static variables for attribute names To avoid Typos While making gameplay effects
     */
    //Hero related
    public final static String ATTRIBUTE_Health         = "Health";
    public final static String ATTRIBUTE_HealthMax      = "HPMax";
    public final static String ATTRIBUTE_HealthRegen    = "HPRegen";
    public final static String ATTRIBUTE_Mana           = "Mana";
    public final static String ATTRIBUTE_ManaMax        = "ManaMax";
    public final static String ATTRIBUTE_ManaRegen      = "ManaRegen";
    public final static String ATTRIBUTE_Armor          = "Armor";
    public final static String ATTRIBUTE_Power          = "Power";
    public final static String ATTRIBUTE_CriticalRating = "CritRate";
    public final static String ATTRIBUTE_CriticalDamage = "CritDamage";
    //Stats related
    public final static String ATTRIBUTE_XP             = "XP";
    public final static String ATTRIBUTE_XP_Max         = "XP_Max";
    public final static String ATTRIBUTE_Gold           = "Gold";
    public final static String ATTRIBUTE_Level          = "Level";
    //Gameplay tags
    public final static String GA_HIT_REACTION          = "HitReaction";
    public final static String GA_BaseAttack            = "GA_BaseAttack";
    //constants
    public static final double BILLION                  = 1000000000;
    //Game Settings
    public static       Font   GameFont;
    public static       Font   ROBOTO_LIGHT;

    // make the font
    static {
        try {
            GameFont = Font.createFont(Font.PLAIN, Objects.requireNonNull(UDataContainer.class.getResourceAsStream("/Fonts/RobotoMono-Medium.ttf"))).deriveFont(12f);
        } catch (FontFormatException | IOException e) {
            GameFont = null;
            System.out.println("Failed to load custom game font, Refer to the developer for further inspection");
            System.exit(69);
        }
    }

    // make the font
    static {
        try {
            ROBOTO_LIGHT = Font.createFont(Font.PLAIN, Objects.requireNonNull(UDataContainer.class.getResourceAsStream("/Fonts/Roboto-Light.ttf"))).deriveFont(12f);
        } catch (FontFormatException | IOException e) {
            ROBOTO_LIGHT = null;
            System.out.println("Failed to load custom game font, Refer to the developer for further inspection");
            System.exit(69);
        }
    }

    /**
     * Get all the declared attributes alongside their description
     *
     * @return a list of declared attributes
     */
    public static FTriplet<String, String, String>[] GetAllAttributes() {
        return new FTriplet[]{new FTriplet<>(ATTRIBUTE_Health, "Refers to the player health.", "Raw"),
                              new FTriplet<>(ATTRIBUTE_HealthMax, "Refers to the player maximum health points.", "Raw"),
                              new FTriplet<>(ATTRIBUTE_HealthRegen, "Refers to the player health regeneration per second.", "Raw"),
                              new FTriplet<>(ATTRIBUTE_Mana, "Refers to the player mana. Used to cast abilities", "Raw"),
                              new FTriplet<>(ATTRIBUTE_ManaMax, "Refers to the player maximum mana points.", "Raw"),
                              new FTriplet<>(ATTRIBUTE_ManaRegen, "Refers to the player mana regeneration per second.", "Raw"),
                              new FTriplet<>(ATTRIBUTE_Armor, "Refers to the player armor. Used to reduce incoming damage.", "Raw"),
                              new FTriplet<>(ATTRIBUTE_Power, "Refers to the player power. Used to calculate the damage output of attacks.", "Raw"),
                              new FTriplet<>(ATTRIBUTE_CriticalRating, "Refers to the critical rating. 50 critical rating means 50% of landing a critical hit.", "Percentage"),
                              new FTriplet<>(ATTRIBUTE_CriticalDamage, "Refers to the critical damage multiplier. 2.5 means that if a critical hit was landed the damage is multiplied by 2.5 aka 150%.", "Multiplier"),
                              new FTriplet<>(ATTRIBUTE_XP, "Refers to the player current eXPerience.", "Raw"),
                              new FTriplet<>(ATTRIBUTE_XP_Max, "Refers to the XP needed to level up.", "Raw"),
                              new FTriplet<>(ATTRIBUTE_Gold, "Refers to the player gold. Used to buy artifacts and/or upgrade existing ones.", "Raw"),
                              new FTriplet<>(ATTRIBUTE_Level, "Refers to the player level.", "Raw")};
    }
}
