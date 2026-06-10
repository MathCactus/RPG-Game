/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.InventorySystem.Equipment;

import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.InventorySystem.Equipment.EquipmentEffect.GE_Helmet;
import CoreSystems.InventorySystem.Equipment.Utils.EEquipmentQuality;
import CoreUtils.FTriplet;
import CoreUtils.UDataContainer;
import GraFX.Animation.UAnimationSequence;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;

/**
 * Helmet artifact
 */
public class Helmet extends UEquipment {
    public Helmet(int stacks,
                  BufferedImage itemImage,
                  UAnimationSequence AnimationSequence,
                  int Level) {
        super(stacks, itemImage, AnimationSequence, Level);
    }

    public Helmet(BufferedImage itemImage,
                  UAnimationSequence AnimationSequence,
                  int Level) {
        super(itemImage, AnimationSequence, Level);
    }

    public Helmet(BufferedImage itemImage,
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

        USetByCallerMagnitudeSpec Spec = new USetByCallerMagnitudeSpec(
                new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag(UDataContainer.ATTRIBUTE_HealthMax), (float) Math.random() * (maxHP - MinHP + 1) + MinHP),
                new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag(UDataContainer.ATTRIBUTE_ManaMax), (float) Math.random() * (maxMana - minMana + 1) + minMana)

        );

        ItemEffects.put(GE_Helmet.class, Spec);
    }

    @Override
    protected void PreConstruct() {

    }

    @Override
    protected void Render(Graphics2D g) {

    }

    @Override
    public String EquipmentName() {
        return "Helmet";
    }
}
