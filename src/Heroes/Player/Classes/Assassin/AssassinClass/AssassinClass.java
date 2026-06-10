/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Assassin.AssassinClass;

import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreUtils.FTriplet;
import CoreUtils.FTuple;
import CoreUtils.FVector2;
import CoreUtils.UDataContainer;
import GraFX.USpriteSheet;
import Heroes.Player.Base.APlayerParentDummy;
import Heroes.Player.Base.Shared.Effects.GE_GlobalEffect;
import Heroes.Player.Base.Shared.Effects.GE_InitValues;
import Heroes.Player.Base.Shared.Effects.GE_SpawnEffect;
import Heroes.Player.Classes.Assassin.Abilities.GA_BaseAttackAs;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;

import java.awt.event.MouseEvent;

/**
 * The playable Assassin class
 */
public class AssassinClass extends APlayerParentDummy {
    /**
     * Attack montage for a combo system
     */
    public final int Attack01MontageIndexFaceRight = 0;
    public final int Attack02MontageIndexFaceRight = 2;
    public final int Attack03MontageIndexFaceRight = 4;
    public final int Attack04MontageIndexFaceRight = 6;
    public final int RollIndexFaceRight            = 28;
    public final int RollIndexFaceLeft             = RollIndexFaceRight + 1;

    private AssassinClass() {
        super(null, null, 0);
    }

    public AssassinClass(USpriteSheet uSpriteSheet,
                         FVector2 fVector2,
                         int size) {
        super(uSpriteSheet, fVector2, size);

        GetAbilitySystemComponent().GrantAbility(GA_BaseAttackAs.class);

        //Initialize attributes for this class
        if (!GetAbilitySystemComponent().isDirty()) {
            //create an attribute set
            GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_InitValues.class,
                                                                  new USetByCallerMagnitudeSpec(new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Health), 55f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_HealthMax), 200f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_HealthRegen), 1f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Mana), 100f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_ManaMax), 150f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_ManaRegen), 1f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Power), 50f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Armor), 10f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_CriticalRating), 0.1f),
                                                                                                new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_CriticalDamage), 2f)));
        }
        GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_SpawnEffect.class, new USetByCallerMagnitudeSpec(new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Health), GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_HealthMax)), new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Mana), GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_ManaMax))));

        //Init passive effect
        GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_GlobalEffect.class);

        //adapt collision position and size
        ActorCollision.setCollisionHeight(ActorSize * 0.2f);
        ActorCollision.setCollisionWidth(ActorSize * 0.25f);
        ActorCollision.setCollisionYOffset(ActorSize * 0.65f);
        ActorCollision.setCollisionXOffset(ActorSize * 0.38f);

        getActorAnimationSequence().AddDynamicCaller(this);
        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack01MontageIndexFaceRight, new FTuple<>(Attack01MontageIndexFaceRight, 2));
        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack01MontageIndexFaceRight + 1, new FTuple<>(Attack01MontageIndexFaceRight + 1, 2));

        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack02MontageIndexFaceRight, new FTuple<>(Attack02MontageIndexFaceRight, 3));
        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack02MontageIndexFaceRight + 1, new FTuple<>(Attack02MontageIndexFaceRight + 1, 3));

        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack03MontageIndexFaceRight, new FTuple<>(Attack03MontageIndexFaceRight, 2));
        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack03MontageIndexFaceRight + 1, new FTuple<>(Attack03MontageIndexFaceRight + 1, 2));

        HitBackAnimIndex  = 0;
        HitRightAnimIndex = 12;
        HitLeftAnimIndex  = HitRightAnimIndex + 1;
        HitFrontAnimIndex = 0;
        ForceUIRepaint();
    }

    @Override
    protected void PreConstruct() {
        super.PreConstruct();
        MoveRightAnimIndex         = 10;
        MoveLeftAnimIndex          = MoveRightAnimIndex + 1;
        MoveDownFaceRightAnimIndex = MoveRightAnimIndex;
        MoveDownFaceLeftAnimIndex  = MoveLeftAnimIndex;
        MoveUpFaceRightAnimIndex   = MoveRightAnimIndex;
        MoveUpFaceLeftAnimIndex    = MoveLeftAnimIndex;
        IdleRight                  = 8;
        IdleLeft                   = IdleRight + 1;
        SpawnMontageIndex          = 7;
        getMovementComponent().setSpeed(300f);
    }

    @Override
    public void setASC(UAbilitySystemComponent Target) {
        //Initialize attributes for this class

        super.setASC(Target);
        GetAbilitySystemComponent().GrantAbility(GA_BaseAttackAs.class);

        //Init passive effect
        //        GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_GlobalEffect.class);

        ForceUIRepaint();
    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {
        super.Input(Mouse, Key);
        if (Mouse.getMouseButton() == MouseEvent.BUTTON1) {
            GetAbilitySystemComponent().TryActivateAbilityByClass(GA_BaseAttackAs.class);
        }
    }

    @Override
    protected void InventoryInitialized() {
        GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_SpawnEffect.class, new USetByCallerMagnitudeSpec(new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Health), GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_HealthMax)), new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Mana), GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_ManaMax))));
        ForceUIRepaint();
    }

    @Override
    public void OnAnimationNotify(int AnimationIndex,
                                  String NotifyName) {
        super.OnAnimationNotify(AnimationIndex, NotifyName);
        if (NotifyName.startsWith("Damage_")) UAbilitySystemComponent.SendGameplayEventToActor(this, new FGameplayTag("Damage"));
    }
}
