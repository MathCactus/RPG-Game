/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.InventorySystem.Equipment;

import CoreSystems.AbilitySystem.GameplayEffects.UGameplayEffect;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.EGameplayEffectOperationType;
import CoreSystems.AbilitySystem.GameplayEffects.Utils.USetByCallerMagnitudeSpec;
import CoreSystems.AbilitySystem.Implementation.IAbilitySystemComponent;
import CoreSystems.AbilitySystem.Tags.FGameplayTag;
import CoreSystems.InventorySystem.Equipment.Utils.EEquipmentQuality;
import CoreSystems.InventorySystem.UInventoryItem;
import CoreUtils.FTriplet;
import CoreUtils.UMasterFunctionLibrary;
import GameBase.Core.IDynamic;
import GameBase.Items.Utils.IITemConsumer;
import GraFX.Animation.UAnimationSequence;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Parent class of equipment related items
 */
public abstract class UEquipment extends UInventoryItem implements IITemConsumer, IDynamic, Serializable {
    /**
     * Tells if this equipment has infinite usage
     */
    public static final     int                                                                  INFINITE         = -69;
    /**
     * The Item's image
     */
    private transient final BufferedImage                                                        ItemImage;
    /**
     * In case our item has an animated image
     */
    private transient final UAnimationSequence                                                   AnimationSequence;
    /**
     * Gold Cost
     */
    private final           int                                                                  Gold;
    /**
     * This item's quality
     */
    protected               EEquipmentQuality                                                    EquipmentQuality = EEquipmentQuality.QUALITY_NONE;
    /**
     * This Item's effects
     */
    protected               HashMap<Class<? extends UGameplayEffect>, USetByCallerMagnitudeSpec> ItemEffects;
    /**
     * Tells if this equipment is being Wielded
     */
    private                 boolean                                                              IsWielded;
    /**
     * Stacks
     */
    private                 int                                                                  Stacks;
    /**
     * The Item's image
     */
    private                 ImageIcon                                                            ItemIconImage;

    {
        PreConstruct();
    }

    public UEquipment(int stacks,
                      BufferedImage itemImage,
                      UAnimationSequence AnimationSequence,
                      int Level) {
        Construct();
        Stacks                 = stacks;
        ItemImage              = itemImage;
        this.AnimationSequence = AnimationSequence;
        GenerateEquipmentQuality(Level);
        GenerateItem(EquipmentQuality);
        Gold = EstimateGold();
        PostConstruct();
    }

    /**
     * First thing called on the constructor
     */
    protected abstract void Construct();

    /**
     * Generate the Item's rarity
     */
    protected void GenerateEquipmentQuality(int Level) {
        EquipmentQuality = EEquipmentQuality.values()[UMasterFunctionLibrary.IClamp(UMasterFunctionLibrary.RandInt(0, EEquipmentQuality.values().length - 1), 0, EEquipmentQuality.values().length - 1)];
    }

    protected abstract void GenerateItem(EEquipmentQuality quality);

    /**
     * Estimate the cost of this item
     *
     * @return the gold cost
     */
    private int EstimateGold() {
        float RarityInfluence = switch (getEquipmentQuality()) {
            case UNCOMMON -> 1f;
            case COMMON -> 2f;
            case RARE -> 3f;
            case EPIC -> 4f;
            case UNREAL -> 5f;
            default -> 0f;
        };
        int BaseGold = UMasterFunctionLibrary.RandInt(50, 50 + UMasterFunctionLibrary.RandInt(20, UMasterFunctionLibrary.RandInt(25, (int) (50 * RarityInfluence))));
        float Factor = switch (getEquipmentQuality()) {
            case UNCOMMON -> 1f;
            case COMMON -> 2f;
            case RARE -> 3.5f;
            case EPIC -> 5f;
            case UNREAL -> 10f;
            default -> 0f;
        };

        return (int) (BaseGold * (Factor * ItemEffects.size() * CountAttributes()));
    }

    private void PostConstruct() {
        ItemIconImage = new ImageIcon(ItemImage);
    }

    public EEquipmentQuality getEquipmentQuality() {
        return EquipmentQuality;
    }

    public void setEquipmentQuality(EEquipmentQuality equipmentQuality) {
        EquipmentQuality = equipmentQuality;
    }

    private int CountAttributes() {
        AtomicInteger counter = new AtomicInteger();
        ItemEffects.forEach((EffectClass, Spec) -> {
            Spec.getDataCopy().forEach(SpecData -> {
                if (SpecData.ThirdValue != 0) counter.incrementAndGet();
            });
        });
        return counter.get();
    }

    public UEquipment(BufferedImage itemImage,
                      UAnimationSequence AnimationSequence,
                      int Level) {
        Stacks = INFINITE;
        Construct();
        ItemImage              = itemImage;
        this.AnimationSequence = AnimationSequence;
        GenerateEquipmentQuality(Level);
        GenerateItem(EquipmentQuality);
        Gold = EstimateGold();
        PostConstruct();
    }

    public UEquipment(BufferedImage itemImage,
                      UAnimationSequence AnimationSequence,
                      EEquipmentQuality quality) {
        Stacks = INFINITE;
        Construct();
        EquipmentQuality       = quality;
        ItemImage              = itemImage;
        this.AnimationSequence = AnimationSequence;
        GenerateItem(quality);
        Gold = EstimateGold();
        PostConstruct();
    }

    /**
     * Run before at initializer
     */
    protected abstract void PreConstruct();

    public int getGold() {
        return Gold;
    }

    public ImageIcon getItemIconImage() {
        return ItemIconImage;
    }

    @Override
    public void Tick(double DeltaTime) {
        if (AnimationSequence != null) AnimationSequence.Tick(DeltaTime);
    }

    //default consumer behavior
    @Override
    public void ConsumeItem(IAbilitySystemComponent consumer) {
        //it only makes sense if we have at least one consumable
        Objects.requireNonNull(consumer.GetAbilitySystemComponent());
        if (Stacks > 0) {
            Stacks--;
            for (Map.Entry<Class<? extends UGameplayEffect>, USetByCallerMagnitudeSpec> effect : ItemEffects.entrySet()) {
                if (effect != null && consumer.GetAbilitySystemComponent() != null) {
                    consumer.GetAbilitySystemComponent().ApplyGameplayEffectToSelf(effect.getKey(), effect.getValue());
                }
            }
        } else if (Stacks == INFINITE) {
            for (Map.Entry<Class<? extends UGameplayEffect>, USetByCallerMagnitudeSpec> effect : ItemEffects.entrySet()) {
                if (effect != null && consumer.GetAbilitySystemComponent() != null) {
                    consumer.GetAbilitySystemComponent().ApplyGameplayEffectToSelf(effect.getKey(), effect.getValue());
                }
            }
        }
    }

    /**
     * Removes this item's effects that were previously applied
     *
     * @param consumer the item consumer
     */
    public void RemoveItem(IAbilitySystemComponent consumer) {
        Objects.requireNonNull(consumer.GetAbilitySystemComponent());
        for (Class<? extends UGameplayEffect> effect : ItemEffects.keySet()) {
            if (effect != null && consumer.GetAbilitySystemComponent() != null) {
                consumer.GetAbilitySystemComponent().RemoveGameplayEffect(effect);
            }
        }
    }

    /**
     * Render this item to the screen if needed
     *
     * @param g the graphics to render on
     */
    protected abstract void Render(Graphics2D g);

    public int getStacks() {
        return Stacks;
    }

    public HashMap<Class<? extends UGameplayEffect>, USetByCallerMagnitudeSpec> getItemEffects() {
        return ItemEffects;
    }

    public BufferedImage getItemImage() {
        return ItemImage;
    }

    public UAnimationSequence getAnimationSequence() {
        return AnimationSequence;
    }

    public String getStats(boolean DataOnly,
                           boolean Inline,
                           boolean KeepDecorator,
                           boolean EstimateGoldCost) {

        StringBuilder out = new StringBuilder(DataOnly
                                              ? KeepDecorator
                                                ? UMasterFunctionLibrary.CenterString("-- " + EquipmentName() + " --", 20) + "\n"
                                                : ""
                                              : "Item :" + EquipmentName() + "\n  Quality: " + getEquipmentQuality().getQualityName() + "\n\n");

        TreeMap<String, FTriplet<EGameplayEffectOperationType, FGameplayTag, Float>> SortedItems = new TreeMap<>();
        ItemEffects.forEach((GE_class, spec) -> spec.getDataCopy().forEach(triplet -> SortedItems.put(triplet.SecondValue.getTagName(), triplet)));

        //        for (USetByCallerMagnitudeSpec Spec : SortedItems.values()) {
        for (FTriplet<EGameplayEffectOperationType, FGameplayTag, Float> SpecData : SortedItems.values()) {
            if (!DataOnly) {
                if (SpecData.ThirdValue != 0) {
                    out.append(String.format("Affects Attribute: %s\nOperation: %s \n  Magnitude: %.2f\n\n", SpecData.SecondValue.getTagName(), SpecData.FirstValue.GetOperationType(), SpecData.ThirdValue));
                }
            } else {
                if (SpecData.ThirdValue != 0) {
                    if (Inline) {
                        out.append(String.format("%-12s->%8.1f ", SpecData.SecondValue.getTagName(), SpecData.ThirdValue));
                    } else {
                        out.append(String.format("%-12s->%.1f\n", SpecData.SecondValue.getTagName(), SpecData.ThirdValue));
                    }
                }
            }
        }
        if (EstimateGoldCost) {
            out.append(String.format("%-12s->%d$", "Gold Cost", Gold));
        }
        //        }
        return out.toString();
    }

    public abstract String EquipmentName();

    /**
     * Compare two equipments
     * if the param is null it will simply send this equipment's properties
     *
     * @param E the equipment to compare to
     *
     * @return a string containing info about the comparison
     */
    public String CompareTo(UEquipment E) {

        StringBuilder Out = new StringBuilder("Comparison:\n");

        AtomicInteger                                                                Longest     = new AtomicInteger();
        TreeMap<String, FTriplet<EGameplayEffectOperationType, FGameplayTag, Float>> SortedItems = new TreeMap<>();
        ItemEffects.forEach((GE_class, spec) -> {
            spec.getDataCopy().forEach(triplet -> {
                SortedItems.put(triplet.SecondValue.getTagName(), triplet);
                Longest.set(Math.max(triplet.SecondValue.getTagName().length(), Longest.get()));
            });
        });
        if (E != null) {
            TreeMap<String, FTriplet<EGameplayEffectOperationType, FGameplayTag, Float>> SortedOtherItems = new TreeMap<>();
            E.ItemEffects.forEach((GE_class, spec) -> {
                spec.getDataCopy().forEach(triplet -> {
                    SortedOtherItems.put(triplet.SecondValue.getTagName(), triplet);
                });
            });

            for (FTriplet<EGameplayEffectOperationType, FGameplayTag, Float> SpecData : SortedItems.values()) {
                float difference = (SortedOtherItems.get(SpecData.SecondValue.getTagName()) == null
                                    ? 0
                                    : SortedOtherItems.get(SpecData.SecondValue.getTagName()).ThirdValue) - SpecData.ThirdValue;
                //            System.out.println();
                Out.append(String.format("  %-" + (Longest.get() + 1) + "s -> " + (difference < 0
                                                                                   ? ""
                                                                                   : "+") + "%.0f\n", SpecData.SecondValue.getTagName(), difference));
            }
        } else {
            for (FTriplet<EGameplayEffectOperationType, FGameplayTag, Float> SpecData : SortedItems.values()) {
                Out.append(String.format("  %-" + (Longest.get() + 1) + "s -> +%.0f\n", SpecData.SecondValue.getTagName(), SpecData.ThirdValue));
            }
        }
        return Out.toString();
    }

    public boolean isWielded() {
        return IsWielded;
    }

    public void setWielded(boolean wielded) {
        IsWielded = wielded;
    }

    @Override
    public String toString() {
        return getClass().toString();
    }
}
