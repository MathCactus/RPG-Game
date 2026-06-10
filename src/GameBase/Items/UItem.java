/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Items;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Implementation.IAbilitySystemComponent;
import GameBase.Items.Utils.IItem;

import java.util.HashMap;
import java.util.Map;

/**
 * An item in game represents a one use time consumable
 * <p>
 * if this item is placed on a map such like a chest upon consumption the item shall be gone
 * <p>
 * if this item is an inventory item it may be reusable
 */
public abstract class UItem implements IItem {
    /**
     * the list of the effects of this item
     */
    private final HashMap<Class<? extends UGameplayEffect>, USetByCallerMagnitudeSpec> ItemEffects;
    /**
     * How many instances of this item do we own
     */
    private       int                                                                  Stacks = 1;

    public UItem(int stacks) {
        Stacks      = stacks;
        ItemEffects = GenerateItem() == null ? new HashMap<>() : GenerateItem();
    }

    public UItem() {
        ItemEffects = GenerateItem() == null ? new HashMap<>() : GenerateItem();
    }

    //default consumer behavior
    @Override
    public void ConsumeItem(IAbilitySystemComponent consumer) {
        //it only makes sense if we have at least one consumable
        if (consumer != null) {
            if (Stacks > 0) {
                Stacks--;
                for (Map.Entry<Class<? extends UGameplayEffect>, USetByCallerMagnitudeSpec> effect : ItemEffects.entrySet()) {
                    if (effect != null && consumer.GetAbilitySystemComponent() != null) {
                        consumer.GetAbilitySystemComponent().ApplyGameplayEffectToSelf(effect.getKey(), effect.getValue());
                    }
                }
            }
        }
    }

    /**
     * Removes this item's effects that were previsouly applied
     *
     * @param consumer the item consumer
     */
    public void RemoveItem(IAbilitySystemComponent consumer) {
        if (consumer != null) {
            for (Class<? extends UGameplayEffect> effect : ItemEffects.keySet()) {
                if (effect != null && consumer.GetAbilitySystemComponent() != null) {
                    consumer.GetAbilitySystemComponent().RemoveGameplayEffect(effect);
                }
            }
        }
    }

    public int getStacks() {
        return Stacks;
    }

    public void setStacks(int stacks) {
        Stacks = stacks;
    }

    /**
     * Add stacks to this item
     *
     * @param Stacks the number of sticks to add
     *
     * @return the new amount of stacks
     */
    public int StackUp(int Stacks) {
        this.Stacks += Stacks;
        return this.Stacks;
    }

    public HashMap<Class<? extends UGameplayEffect>, USetByCallerMagnitudeSpec> getItemEffects() {
        return ItemEffects;
    }

    @Override
    public String toString() {
        return "UItem{" + "ItemEffects=" + ItemEffects + ", Stacks=" + Stacks + '}';
    }
}
