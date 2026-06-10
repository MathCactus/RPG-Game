/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Tank.Attributes;

import CoreSystems.AbilitySystem.AttributeSet.UMasterAttributeSet;
import CoreSystems.AbilitySystem.Implementation.IAttributeSetCallable;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;

/**
 * Attributes test class
 */
public class RandomAttr extends UMasterAttributeSet {
    /**
     * Constructor
     *
     * @param callable caller
     */
    public RandomAttr(IAttributeSetCallable callable) {
        super(callable);
    }

    @Override
    protected void MakeModifiers() {
        for (FScalableFloat attr : UMasterAttributeSet.LoadFromAttrFile("Resources/Attributes/Attributes.attr")) {
            AddDynamicAttribute(attr);
        }

        /*
        AddDynamicAttribute(new FScalableFloat(15, UDataContainer.ATTRIBUTE_Health));
        AddDynamicAttribute(new FScalableFloat(10, UDataContainer.ATTRIBUTE_HealthMax));
        AddDynamicAttribute(new FScalableFloat(35, UDataContainer.ATTRIBUTE_Mana));
        */
    }

    @Override
    public void OnAttributeChanged(FScalableFloat NewAttribute,
                                   FScalableFloat OldAttribute) {

        //            System.out.printf("Attribute %s Changed: %f -> %f\n", NewAttribute.getName(), OldAttribute.getCurrentValue(), NewAttribute.getCurrentValue());

    }
}
