/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Utils;

import CoreSystems.AbilitySystem.AttributeSet.UMasterAttributeSet;
import CoreSystems.AbilitySystem.Implementation.IAbilitySystemComponent;

import java.io.Serializable;

/**
 * Context class
 */
public class UContextHandle implements Serializable {
    /**
     * owner
     */
    public final IAbilitySystemComponent Owner;
    /**
     * Target
     */
    public final IAbilitySystemComponent TargetOwner;
    /**
     * Owner AttributeSet
     */
    public final UMasterAttributeSet     OwnerAttributeSet;
    /**
     * Target AttributeSet
     */
    public final UMasterAttributeSet     TargetAttributeSet;

    /**
     * Default constructor
     */
    private UContextHandle() {

        TargetOwner        = null;
        Owner              = null;
        OwnerAttributeSet  = null;
        TargetAttributeSet = null;
    }

    /**
     * Default constructor
     *
     * @param owner              the owner
     * @param targetOwner        the target
     * @param ownerAttributeSet  the owner attribute set
     * @param targetAttributeSet the target attribute set
     */
    public UContextHandle(IAbilitySystemComponent owner,
                          IAbilitySystemComponent targetOwner,
                          UMasterAttributeSet ownerAttributeSet,
                          UMasterAttributeSet targetAttributeSet) {
        Owner              = owner;
        TargetOwner        = targetOwner;
        OwnerAttributeSet  = ownerAttributeSet;
        TargetAttributeSet = targetAttributeSet;
    }

    @Override
    public String toString() {
        return "UContextHandle{" + "Owner=" + Owner + ", TargetOwner=" + TargetOwner + '}';
    }
}
