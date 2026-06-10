/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.InventorySystem.Equipment;

import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.InventorySystem.Equipment.EquipmentEffect.GE_Greaves;
import CoreSystems.InventorySystem.Equipment.Utils.EEquipmentQuality;
import CoreUtils.FTriplet;
import CoreUtils.UDataContainer;
import GraFX.Animation.UAnimationSequence;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;

/**
 * Greaves artifact
 */
public class Greaves extends UEquipment {
    public Greaves(int stacks,
                   BufferedImage itemImage,
                   UAnimationSequence AnimationSequence,
                   int Level) {
        super(stacks, itemImage, AnimationSequence, Level);
    }

    public Greaves(BufferedImage itemImage,
                   UAnimationSequence AnimationSequence,
                   int Level) {
        super(itemImage, AnimationSequence, Level);
    }

    public Greaves(BufferedImage itemImage,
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

        USetByCallerMagnitudeSpec Spec = new USetByCallerMagnitudeSpec(
                new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag(UDataContainer.ATTRIBUTE_HealthMax), (float) Math.random() * (maxHP - MinHP + 1) + MinHP),
                new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag(UDataContainer.ATTRIBUTE_Power), (float) Math.random() * (maxPower - minPower + 1) + minPower)

        );

        ItemEffects.put(GE_Greaves.class, Spec);
    }

    @Override
    protected void PreConstruct() {

    }

    @Override
    protected void Render(Graphics2D g) {

    }

    @Override
    public String EquipmentName() {
        return "Greaves";
    }
}
