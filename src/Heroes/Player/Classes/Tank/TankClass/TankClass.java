/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package Heroes.Player.Classes.Tank.TankClass;

import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreUtils.FTriplet;
import CoreUtils.FTuple;
import CoreUtils.FVector2;
import CoreUtils.UDataContainer;
import GraFX.USpriteSheet;
import Heroes.Player.Base.APlayerParentDummy;
import Heroes.Player.Base.Shared.Effects.GE_GlobalEffect;
import Heroes.Player.Base.Shared.Effects.GE_InitValues;
import Heroes.Player.Base.Shared.Effects.GE_SpawnEffect;
import Heroes.Player.Classes.Tank.Abilities.GA_BaseAttack;
import Heroes.Player.Classes.Tank.Abilities.GA_PassiveArmor;
import Heroes.Player.Classes.Tank.Abilities.GA_Roll;
import InputHandler.InputKeyHandler;
import InputHandler.InputMouseHandler;

import java.awt.event.MouseEvent;

/**
 * Playable tank class
 */
public class TankClass extends APlayerParentDummy {
    /**
     * Attack montage for a combo system
     */
    public final int Attack01MontageIndexFaceRight = 0;
    public final int Attack02MontageIndexFaceRight = 2;
    public final int Attack03MontageIndexFaceRight = 4;
    public final int Attack04MontageIndexFaceRight = 6;
    public final int RollIndexFaceRight            = 28;
    public final int RollIndexFaceLeft             = RollIndexFaceRight + 1;

    private TankClass() {
        super(null, null, 0);
    }

    public TankClass(USpriteSheet uSpriteSheet,
                     FVector2 fVector2,
                     int size) {
        super(uSpriteSheet, fVector2, size);
        //        System.out.println(GetAbilitySystemComponent());

        GetAbilitySystemComponent().GrantAbility(GA_BaseAttack.class);
        GetAbilitySystemComponent().GrantAbility(GA_Roll.class);
        GetAbilitySystemComponent().GrantAbility(GA_PassiveArmor.class);
        //Initialize attributes for this class
        if (!GetAbilitySystemComponent().isDirty()) {
            //create an attribute set
            GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_InitValues.class, new USetByCallerMagnitudeSpec(
                    new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Health), 55f),
                    new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_HealthMax), 650f),
                    new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_HealthRegen), 1f),
                    new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Mana), 149f),
                    new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_ManaMax), 150f),
                    new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_ManaRegen), 1f),
                    new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Power), 40f),
                    new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Armor), 20f),
                    new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_CriticalRating), 0f),
                    new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_CriticalDamage), 1.5f)));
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
        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack01MontageIndexFaceRight, new FTuple<>(Attack01MontageIndexFaceRight, 6));
        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack01MontageIndexFaceRight + 1, new FTuple<>(Attack01MontageIndexFaceRight + 1, 6));

        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack02MontageIndexFaceRight, new FTuple<>(Attack02MontageIndexFaceRight, 6));
        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack02MontageIndexFaceRight + 1, new FTuple<>(Attack02MontageIndexFaceRight + 1, 6));

        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack02MontageIndexFaceRight + 2, new FTuple<>(Attack02MontageIndexFaceRight, 13));
        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack02MontageIndexFaceRight + 3, new FTuple<>(Attack02MontageIndexFaceRight + 1, 13));

        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack03MontageIndexFaceRight, new FTuple<>(Attack03MontageIndexFaceRight, 9));
        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack03MontageIndexFaceRight + 1, new FTuple<>(Attack03MontageIndexFaceRight + 1, 9));

        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack04MontageIndexFaceRight, new FTuple<>(Attack04MontageIndexFaceRight, 7));
        getActorAnimationSequence().AddDynamicNotify("Damage_" + Attack04MontageIndexFaceRight + 1, new FTuple<>(Attack04MontageIndexFaceRight + 1, 7));

        getActorAnimationSequence().AddDynamicNotify("Roll_" + RollIndexFaceLeft, new FTuple<>(RollIndexFaceLeft, 10));
        getActorAnimationSequence().AddDynamicNotify("Roll_" + RollIndexFaceRight, new FTuple<>(RollIndexFaceRight, 10));

        HitBackAnimIndex  = 0;
        HitRightAnimIndex = 12;
        HitLeftAnimIndex  = HitRightAnimIndex + 1;
        HitFrontAnimIndex = 0;
        ForceUIRepaint();
    }

    @Override
    protected void PreConstruct() {
        super.PreConstruct();
        MoveRightAnimIndex         = 32;
        MoveLeftAnimIndex          = MoveRightAnimIndex + 1;
        MoveDownFaceRightAnimIndex = MoveRightAnimIndex;
        MoveDownFaceLeftAnimIndex  = MoveLeftAnimIndex;
        MoveUpFaceRightAnimIndex   = MoveRightAnimIndex;
        MoveUpFaceLeftAnimIndex    = MoveLeftAnimIndex;
        IdleRight                  = 16;
        IdleLeft                   = IdleRight + 1;
        SpawnMontageIndex          = 38;
        getMovementComponent().setSpeed(250f);
    }

    @Override
    public void setASC(UAbilitySystemComponent Target) {
        //Initialize attributes for this class

        super.setASC(Target);
        //                Target.GrantAbility(GA_BaseAttack.class);
        //                Target.GrantAbility(GA_Roll.class);
        //                Target.GrantAbility(GA_PassiveArmor.class);
        //
        //                //Init passive effect
        //                Target.ApplyGameplayEffectToSelf(GE_GlobalEffect.class);

        ForceUIRepaint();
    }

    @Override
    public void Input(InputMouseHandler Mouse,
                      InputKeyHandler Key) {
        super.Input(Mouse, Key);
        if (Mouse.getMouseButton() == MouseEvent.BUTTON1) {
            GetAbilitySystemComponent().TryActivateAbilityByClass(GA_BaseAttack.class);
        }
        if (Key.getAbil2().isClicked()) {
            GetAbilitySystemComponent().TryActivateAbilityByClass(GA_Roll.class);
        }
    }

    @Override
    protected void InventoryInitialized() {
        GetAbilitySystemComponent().ApplyGameplayEffectToSelf(GE_SpawnEffect.class, new USetByCallerMagnitudeSpec(new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Health), GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_HealthMax)), new FTriplet<>(EGameplayEffectOperationType.OVERRIDE, new FGameplayTag(UDataContainer.ATTRIBUTE_Mana), GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_ManaMax))));
        ForceUIRepaint();
    }

    @Override
    public void OnAttributeChanged(FScalableFloat NewAttribute,
                                   FScalableFloat OldAttribute) {
        super.OnAttributeChanged(NewAttribute, OldAttribute);
        if (NewAttribute.getName().equals(UDataContainer.ATTRIBUTE_Health)) {
            if (NewAttribute.getCurrentValue() / GetAbilitySystemComponent().GetAttributeValue(UDataContainer.ATTRIBUTE_HealthMax) < 0.3f && OldAttribute.getCurrentValue() != 0) {
                if (!GetAbilitySystemComponent().HasTag(new FGameplayTag("Wounded"))) {
                    GetAbilitySystemComponent().AddTag(new FGameplayTag("Wounded"));
                    UAbilitySystemComponent.SendGameplayEventToActor(this, new FGameplayTag("Wounded"));
                }
            } else {
                if (GetAbilitySystemComponent().HasTag(new FGameplayTag("Wounded")) || GetAbilitySystemComponent().IsAbilityRunning(GA_PassiveArmor.class)) {
                    GetAbilitySystemComponent().RemoveTag(new FGameplayTag("Wounded"));
                }
            }
        }
    }

    @Override
    public void OnAnimationNotify(int AnimationIndex,
                                  String NotifyName) {
        super.OnAnimationNotify(AnimationIndex, NotifyName);
        if (NotifyName.startsWith("Damage_")) UAbilitySystemComponent.SendGameplayEventToActor(this, new FGameplayTag("Damage"));
        if (NotifyName.startsWith("Roll_")) UAbilitySystemComponent.SendGameplayEventToActor(this, new FGameplayTag("Roll"));
    }
}
