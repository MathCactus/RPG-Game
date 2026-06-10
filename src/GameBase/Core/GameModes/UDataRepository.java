/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GameBase.Core.GameModes;

import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;
import CoreSystems.InventorySystem.UInventory;
import CoreSystems.ShopSystem.UShop;
import CoreUtils.EGameState;
import CoreUtils.FTuple;

/**
 * Static and accessible data everywhere for game core mechanics
 */
//This is not good practice, note to self: handle it differently next time
//this class is mostly package protected, since this is in the worlds package only worlds can access this data
public class UDataRepository {
    /**
     * Static reference to this data
     */
    private static final UDataRepository               GameData            = new UDataRepository();
    /**
     * The player class chosen to go in the dungeons
     */
    private static       Class<? extends AASBaseActor> HumanPlayerClass    = null;
    /**
     * The player ASC
     */
    private static       UAbilitySystemComponent       PlayerASC           = null;
    /**
     * The player Inventory
     */
    private static       UInventory                    PlayerInventory     = null;
    /**
     * A tuple representing the current dungeon and its finished state
     */
    private static       FTuple<EGameState, Boolean>   CurrentDungeonState = null;
    /**
     * True if the last dungeon was successful
     */
    private              boolean                       LastSuccessGameState;
    /**
     * The shop
     */
    private              UShop                         Shop                = null;

    private UDataRepository() {
    }

    public static UDataRepository getGameData() {
        return GameData;
    }

    public static FTuple<EGameState, Boolean> getCurrentDungeonState() {
        return CurrentDungeonState;
    }

    public static void setCurrentDungeonState(FTuple<EGameState, Boolean> currentDungeonState) {
        CurrentDungeonState = currentDungeonState;
    }

    public boolean isLastSuccessGameState() {
        return LastSuccessGameState;
    }

    void setLastSuccessGameState(boolean lastSuccessGameState) {
        LastSuccessGameState = lastSuccessGameState;
    }

    public UShop getShop() {
        return Shop;
    }

    void setShop(UShop shop) {
        Shop = shop;
    }

    public UInventory getPlayerInventory() {
        return PlayerInventory;
    }

    void setPlayerInventory(UInventory playerInventory) {
        PlayerInventory = playerInventory;
    }

    public UAbilitySystemComponent getPlayerASC() {
        return PlayerASC;
    }

    void setPlayerASC(UAbilitySystemComponent playerASC) {
        PlayerASC = playerASC;
    }

    public Class<? extends AASBaseActor> getHumanPlayerClass() {
        return HumanPlayerClass;
    }

    void setHumanPlayerClass(Class<? extends AASBaseActor> humanPlayerClass) {
        HumanPlayerClass = humanPlayerClass;
    }
}
