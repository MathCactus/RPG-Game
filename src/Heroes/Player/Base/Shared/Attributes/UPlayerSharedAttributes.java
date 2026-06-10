/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Base.Shared.Attributes;

import CoreSystems.AbilitySystem.AttributeSet.UMasterAttributeSet;
import CoreSystems.AbilitySystem.Implementation.IAttributeSetCallable;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreUtils.UDataContainer;
import CoreUtils.UMasterFunctionLibrary;

/**
 * common attributes to most of our entities
 */
public class UPlayerSharedAttributes extends UMasterAttributeSet {
    /**
     * Initialize this attribute set
     *
     * @param callable the observer listening for attribute changes
     *
     * @see IAttributeSetCallable
     */
    public UPlayerSharedAttributes(IAttributeSetCallable callable) {
        super(callable);
    }

    /**
     * Function used to define the attributes on children classes
     */
    @Override
    protected void MakeModifiers() {
        AddDynamicAttribute(new FScalableFloat(0f, UDataContainer.ATTRIBUTE_Health));
        AddDynamicAttribute(new FScalableFloat(0f, UDataContainer.ATTRIBUTE_HealthMax));
        AddDynamicAttribute(new FScalableFloat(0f, UDataContainer.ATTRIBUTE_HealthRegen));
        AddDynamicAttribute(new FScalableFloat(0f, UDataContainer.ATTRIBUTE_Mana));
        AddDynamicAttribute(new FScalableFloat(0f, UDataContainer.ATTRIBUTE_ManaMax));
        AddDynamicAttribute(new FScalableFloat(0f, UDataContainer.ATTRIBUTE_ManaRegen));
        AddDynamicAttribute(new FScalableFloat(0f, UDataContainer.ATTRIBUTE_Armor));
        AddDynamicAttribute(new FScalableFloat(0f, UDataContainer.ATTRIBUTE_Power));
        AddDynamicAttribute(new FScalableFloat(0f, UDataContainer.ATTRIBUTE_CriticalRating));
        AddDynamicAttribute(new FScalableFloat(0f, UDataContainer.ATTRIBUTE_CriticalDamage));

        AddDynamicAttribute(new FScalableFloat(0f, UDataContainer.ATTRIBUTE_XP));
        AddDynamicAttribute(new FScalableFloat(15f, UDataContainer.ATTRIBUTE_XP_Max));
        AddDynamicAttribute(new FScalableFloat(50f, UDataContainer.ATTRIBUTE_Gold));
        AddDynamicAttribute(new FScalableFloat(0f, UDataContainer.ATTRIBUTE_Level));
    }

    /**
     * Called when an attribute has changed
     * The parameters are passed by reference, any modification
     * applied on them will affect the value on the set
     *
     * @param NewAttribute the new attribute value
     * @param OldAttribute the attribute that was replaced
     */
    @Override
    public void OnAttributeChanged(FScalableFloat NewAttribute,
                                   FScalableFloat OldAttribute) {

        //clamp health to max health
        if (NewAttribute.getName().equals(UDataContainer.ATTRIBUTE_Health) && NewAttribute.getCurrentValue() > 0 && NewAttribute.getCurrentValue() > GetAttribute(UDataContainer.ATTRIBUTE_HealthMax).getCurrentValue()) {
            NewAttribute.setCurrentValue(UMasterFunctionLibrary.FClamp(NewAttribute.getCurrentValue(), 0f, GetAttribute(UDataContainer.ATTRIBUTE_HealthMax).getCurrentValue()));
            NewAttribute.setBaseValue(UMasterFunctionLibrary.FClamp(NewAttribute.getBaseValue(), 0f, GetAttribute(UDataContainer.ATTRIBUTE_HealthMax).getCurrentValue()));
        }

        //clamp mana to max mana
        if (NewAttribute.getName().equals(UDataContainer.ATTRIBUTE_Mana) && NewAttribute.getCurrentValue() > 0 && NewAttribute.getCurrentValue() > GetAttribute(UDataContainer.ATTRIBUTE_ManaMax).getCurrentValue()) {
            NewAttribute.setCurrentValue(UMasterFunctionLibrary.FClamp(NewAttribute.getCurrentValue(), 0f, GetAttribute(UDataContainer.ATTRIBUTE_ManaMax).getCurrentValue()));
            NewAttribute.setBaseValue(UMasterFunctionLibrary.FClamp(NewAttribute.getBaseValue(), 0f, GetAttribute(UDataContainer.ATTRIBUTE_ManaMax).getCurrentValue()));
        }
    }
}
