/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Tests;

import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreUtils.FTriplet;
import CoreUtils.FVector2;
import CoreUtils.UDataContainer;
import GraFX.USpriteSheet;
import Heroes.Player.Base.Shared.Attributes.UPlayerSharedAttributes;
import Heroes.Player.Classes.Tank.Effects.PlayerHeal;
import org.junit.Before;
import org.junit.Test;

import java.awt.*;

import static junit.framework.TestCase.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * tests the ASC
 */
public class UTestASC {
    AASBaseActor Dummy = new AASBaseActor(new USpriteSheet("/Sprite/character/PlayerSheet.png", 89, 76, false), new FVector2(0, 0), 128) {
        @Override
        public void PrepareSceneRender(Graphics2D g) {

        }

        @Override
        public void OnAttributeChanged(FScalableFloat NewAttribute,
                                       FScalableFloat OldAttribute) {

        }
    };

    @Before
    public void Check() {
        assertNotNull(Dummy);
        assertNotNull(Dummy.GetAbilitySystemComponent());
        assertNotNull(Dummy.getActorCollision());
        assertNotNull(Dummy.getActorVisual());
        assertNotNull(Dummy.getMovementComponent());
        Dummy.GetAbilitySystemComponent().CreatedAttributeSet(UPlayerSharedAttributes.class);

        //apply a gameplay effect with a set by caller at runtime (and not predefined in the effect class)
        //add 5HP , default is 0
        Dummy.GetAbilitySystemComponent().ApplyGameplayEffectToSelf(PlayerHeal.class, new USetByCallerMagnitudeSpec(new FTriplet<>(EGameplayEffectOperationType.ADD, new FGameplayTag("Heal"), 5f)));
    }

    @Test
    public void CheckSetByCaller() {
        //check if our health has changed
        assertEquals(5f, Dummy.GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_Health));
    }
}
