/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.GameplayEffects.Utils;

/**
 * Defines Gameplay Effect Modifiers Operation Type
 */
public enum EGameplayEffectOperationType {
    ADD("+"), MULTIPLY("*"), DIVIDE("/"), OVERRIDE("Override"), ATTRIBUTE_BASED("Attribute Based"), CUSTOM_EXECUTION_CALCULATION("Custom"), SET_BY_CALLER("Set By Caller");
    private String OP;

    EGameplayEffectOperationType(String OperationCharacter) {
        OP = OperationCharacter;
    }

    public String GetOperationType() {
        return OP;
    }
}
