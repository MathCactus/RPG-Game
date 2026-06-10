/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Global.Shared.Abilities.Utils;

import CoreUtils.FVector2;

/**
 * Payload to send to hit reaction ability
 */
public class UHitReactionPayload {
    public final FVector2 AttackerForwardVector;
    public final FVector2 SourcePosition;
    public final FVector2 ImpulseMagnitude;
    public final int      SourceActorSize;

    public UHitReactionPayload(FVector2 attackerForwardVector,
                               FVector2 sourcePosition,
                               FVector2 impulseMagnitude,
                               int sourceActorSize) {
        AttackerForwardVector = attackerForwardVector;
        SourcePosition        = sourcePosition;
        ImpulseMagnitude      = impulseMagnitude;
        SourceActorSize       = sourceActorSize;
    }
}
