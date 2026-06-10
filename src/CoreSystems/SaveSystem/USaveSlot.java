/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.SaveSystem;

import CoreSystems.AbilitySystem.BaseActor.AASBaseActor;
import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;
import CoreSystems.InventorySystem.UInventory;
import CoreSystems.ShopSystem.UShop;
import GraFX.PlayerUI.UserDefinedUI.SelectionScreen.UDungeonButton;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Calendar;

/**
 * The game save slot object
 */
public class USaveSlot implements Serializable {
    UAbilitySystemComponent       PlayerASC     = null;
    Class<? extends AASBaseActor> PlayerClass   = null;
    UDungeonButton[]              DungeonStates = null;
    UInventory                    inventory     = null;
    Calendar                      LastSaveDate  = Calendar.getInstance();
    UShop                         Shop          = null;

    USaveSlot() {
    }

    /**
     * Constructor of a save slot
     */
    USaveSlot(UAbilitySystemComponent playerASC,
              Class<? extends AASBaseActor> playerClass) {
        PlayerASC   = playerASC;
        PlayerClass = playerClass;
    }

    /**
     * Constructor of a save slot
     *
     * @param playerASC     the player ASC
     * @param playerClass   the player class
     * @param dungeonStates the dungeon states
     * @param inventory     the player inventory
     */
    public USaveSlot(UAbilitySystemComponent playerASC,
                     Class<? extends AASBaseActor> playerClass,
                     UDungeonButton[] dungeonStates,
                     UInventory inventory) {
        PlayerASC      = playerASC;
        PlayerClass    = playerClass;
        DungeonStates  = dungeonStates;
        this.inventory = inventory;
    }

    /**
     * Constructor of a save slot
     *
     * @param playerASC   the player ASC
     * @param playerClass the player class
     * @param inventory   the player inventory
     */
    public USaveSlot(UAbilitySystemComponent playerASC,
                     Class<? extends AASBaseActor> playerClass,
                     UInventory inventory) {
        PlayerASC      = playerASC;
        PlayerClass    = playerClass;
        this.inventory = inventory;
    }

    public Calendar getLastSaveDate() {
        return LastSaveDate;
    }

    public void setLastSaveDate(Calendar lastSaveDate) {
        LastSaveDate = lastSaveDate;
    }

    public UShop getShop() {
        return Shop;
    }

    void setShop(UShop shop) {
        Shop = shop;
    }

    void RegisterSave() {
        LastSaveDate.setTimeInMillis(System.currentTimeMillis());
    }

    public UAbilitySystemComponent getPlayerASC() {
        return PlayerASC;
    }

    void setPlayerASC(UAbilitySystemComponent playerASC) {
        PlayerASC = playerASC;
    }

    public Class<? extends AASBaseActor> getPlayerClass() {
        return PlayerClass;
    }

    void setPlayerClass(Class<? extends AASBaseActor> playerClass) {
        PlayerClass = playerClass;
    }

    public UInventory getInventory() {
        return inventory;
    }

    public void setInventory(UInventory inventory) {
        this.inventory = inventory;
    }

    public UDungeonButton[] getDungeonStates() {
        return DungeonStates;
    }

    void setDungeonStates(UDungeonButton[] dungeonStates) {
        DungeonStates = dungeonStates;
    }

    @Override
    public String toString() {
        return "USaveSlot{" + "\nPlayerASC=" + PlayerASC + "\n, PlayerClass=" + PlayerClass + "\n, DungeonStates=" + Arrays.toString(DungeonStates) + '}';
    }
}
