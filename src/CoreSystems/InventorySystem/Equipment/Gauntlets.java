/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.InventorySystem.Equipment;

import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.InventorySystem.Equipment.EquipmentEffect.GE_Gauntlets;
import CoreSystems.InventorySystem.Equipment.Utils.EEquipmentQuality;
import CoreUtils.FTriplet;
import CoreUtils.UDataContainer;
import GraFX.Animation.UAnimationSequence;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;

/**
 * Gauntlet artifact
 */
public class Gauntlets extends UEquipment {
    public Gauntlets(int stacks,
                     BufferedImage itemImage,
                     UAnimationSequence AnimationSequence,
                     int Level) {
        super(stacks, itemImage, AnimationSequence, Level);
    }

    public Gauntlets(BufferedImage itemImage,
                     UAnimationSequence AnimationSequence,
                     int Level) {
        super(itemImage, AnimationSequence, Level);
    }

    public Gauntlets(BufferedImage itemImage,
                     UAnimationSequence AnimationSequence,
                     EEquipmentQuality quality) {
        super(itemImage, AnimationSequence, quality);
    }

    @Override
    protected void Construct() {

    }

    @Override
    protected void GenerateItem(EEquipmentQuality quality) {
        ItemEffects = new HashMap<>();

        int minArmor = switch (quality) {
            case COMMON -> 1;
            case UNCOMMON -> 5;
            case RARE -> 10;
            case EPIC -> 25;
            case UNREAL -> 45;
            default -> 0;
        };

        int maxArmor = switch (quality) {
            case COMMON -> 5;
            case UNCOMMON -> 10;
            case RARE -> 25;
            case EPIC -> 45;
            case UNREAL -> 80;
            default -> 0;
        };

        int MinHP = switch (quality) {
            case COMMON -> 5;
            case UNCOMMON -> 20;
            case RARE -> 100;
            case EPIC -> 500;
            case UNREAL -> 1000;
            default -> 0;
        };

        int maxHP = switch (quality) {
            case COMMON -> 20;
            case UNCOMMON -> 100;
            case RARE -> 500;
            case EPIC -> 1000;
            case UNREAL -> 2000;
            default -> 0;
        };

        float minMana = switch (quality) {
            case COMMON -> 5;
            case UNCOMMON -> 10;
            case RARE -> 25;
            case EPIC -> 50;
            case UNREAL -> 100;
            default -> 0;
        };

        float maxMana = switch (quality) {
            case COMMON -> 20;
            case UNCOMMON -> 50;
            case RARE -> 100;
            case EPIC -> 300;
            case UNREAL -> 500;
            default -> 0;
        };

        float minManaRegen = switch (quality) {
            case COMMON -> 0.5f;
            case UNCOMMON -> 2;
            case RARE -> 5;
            case EPIC -> 10;
            case UNREAL -> 15;
            default -> 0;
        };

        float maxManaRegen = switch (quality) {
            case COMMON -> 2;
            case UNCOMMON -> 3;
            case RARE -> 10;
            case EPIC -> 15;
            case UNREAL -> 20;
            default -> 0;
        };

        USetByCallerMagnitudeSpec Spec = new USetByCallerMagnitudeSpec(
                new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag(UDataContainer.ATTRIBUTE_HealthMax), (float) Math.random() * (maxHP - MinHP + 1) + MinHP),
                new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag(UDataContainer.ATTRIBUTE_ManaMax), (float) Math.random() * (maxMana - minMana + 1) + minMana),
                new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag(UDataContainer.ATTRIBUTE_ManaRegen), (float) Math.random() * (maxManaRegen - minManaRegen + 1) + minManaRegen),
                new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag(UDataContainer.ATTRIBUTE_Armor), (float) Math.random() * (maxArmor - minArmor + 1) + minArmor)

        );

        ItemEffects.put(GE_Gauntlets.class, Spec);
    }

    @Override
    protected void PreConstruct() {

    }

    @Override
    protected void Render(Graphics2D g) {

    }

    @Override
    public String EquipmentName() {
        return "Gauntlet";
    }
}
