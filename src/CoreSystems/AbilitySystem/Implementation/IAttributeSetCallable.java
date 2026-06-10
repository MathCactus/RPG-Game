/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Implementation;

import CoreSystems.AbilitySystem.Utils.FScalableFloat;

/**
 * Interface to implement On attribute changed callback
 */
public interface IAttributeSetCallable {
    /**
     * Called when an attribute changed
     *
     * @param NewAttribute the new attribute value
     * @param OldAttribute the old attribute value
     */
    void OnAttributeChanged(FScalableFloat NewAttribute,
                            FScalableFloat OldAttribute);
}
