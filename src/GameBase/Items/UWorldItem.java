/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Items;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Implementation.IAbilitySystemComponent;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreUtils.FTriplet;
import CoreUtils.UDataContainer;
import World.ItemEffects.UWorldObjectEffect;
import World.Tiles.UTileBlockingLayer;

import java.util.HashMap;

/**
 * World Item Example
 */
public class UWorldItem extends UItem {
    /**
     * The index of the block its stored so we can remove it later upon usage
     */
    private int BlockIndex = -1;

    public UWorldItem(int stacks) {
        super(stacks);
    }

    public UWorldItem(int stacks,
                      int blockIndex) {
        super(stacks);
        BlockIndex = blockIndex;
    }

    public UWorldItem() {
        super();
    }

    @Override
    public HashMap<Class<? extends UGameplayEffect>, USetByCallerMagnitudeSpec> GenerateItem() {
        HashMap<Class<? extends UGameplayEffect>, USetByCallerMagnitudeSpec> ItemEffects = new HashMap<>();

        int min = 10;
        int max = 25;

        USetByCallerMagnitudeSpec Spec = new USetByCallerMagnitudeSpec(
                new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag(UDataContainer.ATTRIBUTE_Gold), (float) Math.random() * (max - min + 1) + min)
        );
        ItemEffects.put(UWorldObjectEffect.class, Spec);
        return ItemEffects;
    }

    @Override
    public void ConsumeItem(IAbilitySystemComponent consumer) {
        super.ConsumeItem(consumer);
        try {
            UTileBlockingLayer.CollisionLayerOptimized[BlockIndex] = null;
            //this could probably fire a ArrayOutOfBoundsException
        } catch (Exception e) {
            // the item is somehow not attached to a world object then we should ignore
        }
    }

    public int getBlockIndex() {
        return BlockIndex;
    }

    public void setBlockIndex(int blockIndex) {
        BlockIndex = blockIndex;
    }
}
