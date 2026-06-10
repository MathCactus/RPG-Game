/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.InventorySystem.Equipment;

import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.InventorySystem.Equipment.EquipmentEffect.GE_Weapon;
import CoreSystems.InventorySystem.Equipment.Utils.EEquipmentQuality;
import CoreUtils.FTriplet;
import CoreUtils.UDataContainer;
import GraFX.Animation.UAnimationSequence;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;

/**
 * Weapon artifact
 */
public class Weapon extends UEquipment {
    public Weapon(int stacks,
                  BufferedImage itemImage,
                  UAnimationSequence AnimationSequence,
                  int Level) {
        super(stacks, itemImage, AnimationSequence, Level);
    }

    public Weapon(BufferedImage itemImage,
                  UAnimationSequence AnimationSequence,
                  int Level) {
        super(itemImage, AnimationSequence, Level);
    }

    public Weapon(BufferedImage itemImage,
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

        int minPower = switch (quality) {
            case COMMON -> 2;
            case UNCOMMON -> 5;
            case RARE -> 10;
            case EPIC -> 15;
            case UNREAL -> 25;
            default -> 0;
        };

        int maxPower = switch (quality) {
            case COMMON -> 5;
            case UNCOMMON -> 10;
            case RARE -> 15;
            case EPIC -> 25;
            case UNREAL -> 45;
            default -> 0;
        };

        int minCrit = switch (quality) {
            case COMMON -> 0;
            case UNCOMMON -> 5;
            case RARE -> 10;
            case EPIC -> 20;
            case UNREAL -> 50;
            default -> 0;
        };

        int maxCrit = switch (quality) {
            case COMMON -> 5;
            case UNCOMMON -> 10;
            case RARE -> 20;
            case EPIC -> 50;
            case UNREAL -> 75;
            default -> 0;
        };

        USetByCallerMagnitudeSpec Spec = new USetByCallerMagnitudeSpec(
                new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag(UDataContainer.ATTRIBUTE_Power), (float) Math.random() * (maxPower - minPower + 1) + minPower),
                new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag(UDataContainer.ATTRIBUTE_CriticalRating), (float) (Math.random() * (maxCrit - minCrit + 1) + minCrit) / 100),
                new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag(UDataContainer.ATTRIBUTE_CriticalDamage), (float) (Math.random() * (maxCrit - minCrit + 1) + minCrit) / 100));

        ItemEffects.put(GE_Weapon.class, Spec);
    }

    @Override
    protected void PreConstruct() {

    }

    @Override
    protected void Render(Graphics2D g) {

    }

    @Override
    public String EquipmentName() {
        return "Weapon";
    }
}
