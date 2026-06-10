/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.InventorySystem.Equipment;

import CoreSystems.InventorySystem.Equipment.Utils.EEquipmentQuality;
import CoreUtils.UMasterFunctionLibrary;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.Objects;
import java.util.Stack;

/**
 * Armor Builder
 * <p>
 * Used to generate armor pieces
 */
public final class UArmorBuilder {
    /**
     * Generate a list of random items
     *
     * @param Amount the max amount of items to generate
     * @param Level  the player Level
     *
     * @return a list of random armor
     */
    public static UEquipment[] GenerateRandomItems(int Amount,
                                                   int Level) {
        if (Amount < 0 || Level < 0) throw new IllegalArgumentException("Illegal Amount of items to generate or level");

        UEquipment[] RandomEquipment = new UEquipment[Amount];

        for (int EquipmentIndex = RandomEquipment.length - 1; EquipmentIndex >= 0; EquipmentIndex--) {
            RandomEquipment[EquipmentIndex] = GetRandomEquipment(Level);
        }

        return RandomEquipment;
    }

    /**
     * Get a random equipment
     *
     * @param mag player level
     *
     * @return a random equipment
     */
    private static UEquipment GetRandomEquipment(int mag) {
        int rand = UMasterFunctionLibrary.RandInt(0, 5);
        return switch (rand) {
            case 0 -> CreateChestPlate(mag);
            case 1 -> CreateGauntlets(mag);
            case 2 -> CreateGreaves(mag);
            case 3 -> CreateHelmet(mag);
            case 4 -> CreateWeapon(mag);
            default -> {
                throw new IllegalArgumentException(" Random Out Of Range");
            }
        };
    }

    /**
     * Generate piece of armor
     *
     * @param Magnitude the level of the player
     *
     * @return the newly created piece of armor
     */
    public static ChestPlate CreateChestPlate(int Magnitude) {
        try {
            return new ChestPlate(1, ImageIO.read(Objects.requireNonNull(UArmorBuilder.class.getResource("/Heroes/Equipment/chestplate.png"))), null, Magnitude);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generate piece of armor
     *
     * @param Magnitude the level of the player
     *
     * @return the newly created piece of armor
     */
    public static Gauntlets CreateGauntlets(int Magnitude) {
        try {
            return new Gauntlets(1, ImageIO.read(Objects.requireNonNull(UArmorBuilder.class.getResource("/Heroes/Equipment/gauntlet.png"))), null, Magnitude);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generate piece of armor
     *
     * @param Magnitude the level of the player
     *
     * @return the newly created piece of armor
     */
    public static Greaves CreateGreaves(int Magnitude) {
        try {
            return new Greaves(1, ImageIO.read(Objects.requireNonNull(UArmorBuilder.class.getResource("/Heroes/Equipment/greaves.png"))), null, Magnitude);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generate piece of armor
     *
     * @param Magnitude the level of the player
     *
     * @return the newly created piece of armor
     */
    public static Helmet CreateHelmet(int Magnitude) {
        try {
            return new Helmet(1, ImageIO.read(Objects.requireNonNull(UArmorBuilder.class.getResource("/Heroes/Equipment/helmet.png"))), null, Magnitude);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generate piece of armor
     *
     * @param Magnitude the level of the player
     *
     * @return the newly created piece of armor
     */
    public static Weapon CreateWeapon(int Magnitude) {
        try {
            return new Weapon(1, ImageIO.read(Objects.requireNonNull(UArmorBuilder.class.getResource("/Heroes/Equipment/weapon.png"))), null, Magnitude);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generate a list of 10 random items
     *
     * @param Level the player Level
     *
     * @return a list of random armor
     */
    public static UEquipment[] Generate10RandomItems(int Level) {
        if (Level < 0) throw new IllegalArgumentException("Illegal Level for item generation");

        int FiveStartAmount  = GetAmount(Level)[0];
        int FourStartAmount  = GetAmount(Level)[1];
        int ThreeStartAmount = GetAmount(Level)[2];
        int TwoStartAmount   = GetAmount(Level)[3];

        int FiveStartDropChance  = GetOdds(Level)[0];
        int FourStartDropChance  = GetOdds(Level)[1];
        int ThreeStartDropChance = GetOdds(Level)[2];
        int TwoStartDropChance   = GetOdds(Level)[3];

        UEquipment[] RandomEquipment = new UEquipment[10];

        Stack<UEquipment> Stack = new Stack<>();

        for (int ArrayIndex = FiveStartAmount; ArrayIndex > 0; ArrayIndex--) {
            if (UMasterFunctionLibrary.RandInt(0, 100) < FiveStartDropChance) {
                Stack.add(GetRandomEquipment(EEquipmentQuality.UNREAL));
            }
        }
        for (int ArrayIndex = FourStartAmount; ArrayIndex > 0; ArrayIndex--) {
            if (UMasterFunctionLibrary.RandInt(0, 100) < FourStartDropChance) {
                Stack.add(GetRandomEquipment(EEquipmentQuality.EPIC));
            }
        }
        for (int ArrayIndex = ThreeStartAmount; ArrayIndex > 0; ArrayIndex--) {
            if (UMasterFunctionLibrary.RandInt(0, 100) < ThreeStartDropChance) {
                Stack.add(GetRandomEquipment(EEquipmentQuality.RARE));
            }
        }
        for (int ArrayIndex = TwoStartAmount; ArrayIndex > 0; ArrayIndex--) {
            if (UMasterFunctionLibrary.RandInt(0, 100) < TwoStartDropChance) {
                Stack.add(GetRandomEquipment(EEquipmentQuality.UNCOMMON));
            }
        }

        while (Stack.size() < 10) {
            Stack.add(GetRandomEquipment(EEquipmentQuality.COMMON));
        }

        final Object[] objects = Stack.toArray();
        for (int EqIndex = objects.length - 1; EqIndex >= 0; EqIndex--) {
            RandomEquipment[EqIndex] = (UEquipment) objects[EqIndex];
        }

        return RandomEquipment;
    }

    /**
     * Determinate the number of drops for each category at most
     *
     * @param level the level
     *
     * @return a list of max items that could be obtained for each rarity
     */
    private static int[] GetAmount(int level) {
        if (level < 10) {
            return new int[]{0, 0, 0, UMasterFunctionLibrary.RandInt(0, 2)};
        } else if (level < 20) {
            return new int[]{0, 0, UMasterFunctionLibrary.RandInt(0, 6), 3};
        } else if (level < 30) {
            return new int[]{0, UMasterFunctionLibrary.RandInt(0, 2), UMasterFunctionLibrary.RandInt(2, 5), 5};
        } else if (level < 40) {
            return new int[]{UMasterFunctionLibrary.RandInt(0, 2),
                             UMasterFunctionLibrary.RandInt(2, 4),
                             UMasterFunctionLibrary.RandInt(3, 5),
                             2};
        } else {
            return new int[]{UMasterFunctionLibrary.RandInt(1, 3),
                             UMasterFunctionLibrary.RandInt(2, 4),
                             UMasterFunctionLibrary.RandInt(3, 5),
                             1};
        }
    }

    /**
     * Determinate the odds of each rarity
     *
     * @param level the level
     *
     * @return a list of odds in descendant order
     */
    private static int[] GetOdds(int level) {
        if (level < 10) {
            return new int[]{1, 2, 10, 25};
        } else if (level < 20) {
            return new int[]{2, 15, 50, 100};
        } else if (level < 30) {
            return new int[]{15, 45, 100, 100};
        } else if (level < 40) {
            return new int[]{40, 80, 100, 100};
        } else {
            return new int[]{100, 100, 100, 100};
        }
    }

    /**
     * Get a random equipment
     *
     * @param Quality The Equipment quality
     *
     * @return a random equipment
     */
    private static UEquipment GetRandomEquipment(EEquipmentQuality Quality) {
        int rand = UMasterFunctionLibrary.RandInt(0, 5);
        return switch (rand) {
            case 0 -> CreateChestPlate(Quality);
            case 1 -> CreateGauntlets(Quality);
            case 2 -> CreateGreaves(Quality);
            case 3 -> CreateHelmet(Quality);
            case 4 -> CreateWeapon(Quality);
            default -> {
                throw new IllegalArgumentException(" Random Out Of Range");
            }
        };
    }

    /**
     * Generate piece of armor
     *
     * @return the newly created piece of armor
     */
    public static ChestPlate CreateChestPlate(EEquipmentQuality quality) {
        try {
            return new ChestPlate(ImageIO.read(Objects.requireNonNull(UArmorBuilder.class.getResource("/Heroes/Equipment/chestplate.png"))), null, quality);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generate piece of armor
     *
     * @return the newly created piece of armor
     */
    public static Gauntlets CreateGauntlets(EEquipmentQuality quality) {
        try {
            return new Gauntlets(ImageIO.read(Objects.requireNonNull(UArmorBuilder.class.getResource("/Heroes/Equipment/gauntlet.png"))), null, quality);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generate piece of armor
     *
     * @return the newly created piece of armor
     */
    public static Greaves CreateGreaves(EEquipmentQuality quality) {
        try {
            return new Greaves(ImageIO.read(Objects.requireNonNull(UArmorBuilder.class.getResource("/Heroes/Equipment/greaves.png"))), null, quality);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generate piece of armor
     *
     * @return the newly created piece of armor
     */
    public static Helmet CreateHelmet(EEquipmentQuality quality) {
        try {
            return new Helmet(ImageIO.read(Objects.requireNonNull(UArmorBuilder.class.getResource("/Heroes/Equipment/helmet.png"))), null, quality);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generate piece of armor
     *
     * @return the newly created piece of armor
     */
    public static Weapon CreateWeapon(EEquipmentQuality quality) {
        try {
            return new Weapon(ImageIO.read(Objects.requireNonNull(UArmorBuilder.class.getResource("/Heroes/Equipment/weapon.png"))), null, quality);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
