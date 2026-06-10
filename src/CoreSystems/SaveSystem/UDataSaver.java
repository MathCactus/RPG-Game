/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.SaveSystem;

import CoreUtils.ULogger;
import GameBase.Core.GameModes.UDataRepository;
import GraFX.PlayerUI.UserDefinedUI.SelectionScreen.UDungeonButton;
import org.apache.log4j.Logger;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * Object used to save Data
 */
public class UDataSaver {
    private static final Logger     log       = ULogger.getLogger(UDataSaver.class, "html");
    private static final UDataSaver DataSaver = new UDataSaver();
    private              USaveSlot  SaveSlot;

    private UDataSaver() {
        SaveSlot = LoadSave();
    }

    /**
     * Load the saved game
     *
     * @return the save game file
     */
    private USaveSlot LoadSave() {
        log.debug("Loading Game CoreSystems.SaveSystem");

        File verify = new File("Saved/GameSave/");
        verify.mkdirs();

        USaveSlot save = null;
        verify = new File("Saved/GameSave/GameSave.ser");

        if (verify.exists()) {
            try {
                FileInputStream   fileIn = new FileInputStream("Saved/GameSave/GameSave.ser");
                ObjectInputStream in     = new ObjectInputStream(fileIn);
                save = (USaveSlot) in.readObject();
                in.close();
                fileIn.close();
                log.debug("Loaded Game CoreSystems.SaveSystem Successfully");
            } catch (IOException | ClassNotFoundException e) {
                log.fatal(String.format("Failed To Load Game SaveSlot, It may be Corrupted. Resetting GameSave...\nReset Status: %b", ResetGameSave()));
            }
        }

        //        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        //        if (save != null) System.out.println(format.format(save.LastSaveDate.getTime()));

        return save;
    }

    /**
     * Delete the last game save
     *
     * @return if it was successfully deleted
     */
    public boolean ResetGameSave() {
        log.debug("Resting Game CoreSystems.SaveSystem");
        File SaveFile = new File("Saved/GameSave/GameSave.ser");
        File Backup   = new File("Saved/GameSave/GameSave.ser.bak");

        try {
            Files.copy(SaveFile.toPath(), Backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
        boolean delete = SaveFile.delete();
        if (delete) SaveSlot = null;
        return delete;
    }

    public static UDataSaver getDataSaver() {
        return DataSaver;
    }

    public USaveSlot getSaveSlot() {
        return SaveSlot;
    }

    /**
     * Save used to to perform a quick save to save the dungeon states
     *
     * @param DungeonStates the dungeon states
     */
    public void QuickSave(UDungeonButton[] DungeonStates) {
        USaveSlot SaveSlot = LoadSave();
        if (SaveSlot != null) {
            //            SaveSlot.setInventory(UDataRepository.getGameData().getPlayerInventory());
            SaveSlot.setDungeonStates(DungeonStates);
            Save(SaveSlot);
        } else {
            USaveSlot save = new USaveSlot(UDataRepository.getGameData().getPlayerASC(), UDataRepository.getGameData().getHumanPlayerClass());

            save.setDungeonStates(DungeonStates);
            save.RegisterSave();
            save.setShop(UDataRepository.getGameData().getShop());
            try {
                File verify = new File("Saved/GameSave/");
                verify.mkdirs();
                FileOutputStream   fileOut = new FileOutputStream("Saved/GameSave/GameSave.ser");
                ObjectOutputStream out     = new ObjectOutputStream(fileOut);
                out.writeObject(save);
                out.close();
                fileOut.close();
                log.info("Game Saved Successfully");
            } catch (Exception e) {
                log.fatal("Game failed to save, The save game may be corrupted");
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Saves a modified save slot
     *
     * @param save the save slot to save
     */
    private void Save(USaveSlot save) {
        log.info("Saving Game");
        try {
            save.RegisterSave();
            save.setShop(UDataRepository.getGameData().getShop());
            //            save.setPlayerClass(UDataRepository.getGameData().getHumanPlayerClass());
            //            save.set
            File verify = new File("Saved/GameSave/");
            verify.mkdirs();
            FileOutputStream   fileOut = new FileOutputStream("Saved/GameSave/GameSave.ser");
            ObjectOutputStream out     = new ObjectOutputStream(fileOut);
            out.writeObject(save);
            out.close();
            fileOut.close();
            log.info("Game Saved Successfully");
            SaveSlot = save;
        } catch (Exception e) {
            log.fatal("Game failed to save, The save game may be corrupted");
            System.out.println(e.getMessage());
        }
    }

    /**
     * Save performed when the game window is closed
     * <p>
     * Only saves if there is a previous save file
     */
    public void FinalSave() {
        if (!SaveExists()) return;
        UDataRepository repo = UDataRepository.getGameData();
        if (repo.getPlayerInventory() != null) repo.getPlayerInventory().Finalize();
        if (repo.getPlayerASC() != null) repo.getPlayerASC().Finalize();
        QuickSave();
    }

    public boolean SaveExists() {
        return SaveSlot != null;
    }

    public void QuickSave() {
        USaveSlot SaveSlot = LoadSave();
        if (SaveSlot != null) {
            SaveSlot.setDungeonStates(SaveSlot.getDungeonStates());
            SaveSlot.setPlayerASC(UDataRepository.getGameData().getPlayerASC());
            SaveSlot.setPlayerClass(UDataRepository.getGameData().getHumanPlayerClass());
            //            SaveSlot.set
            SaveSlot.setInventory(UDataRepository.getGameData().getPlayerInventory());
            Save(SaveSlot);
        } else {
            Save();
        }
    }

    /**
     * Creates a new save slot and overrides the old one
     */
    private void Save() {
        log.info("Saving Game");
        USaveSlot save = new USaveSlot(UDataRepository.getGameData().getPlayerASC(), UDataRepository.getGameData().getHumanPlayerClass(), UDataRepository.getGameData().getPlayerInventory());
        try {
            save.RegisterSave();
            save.setShop(UDataRepository.getGameData().getShop());
            File verify = new File("Saved/GameSave/");
            verify.mkdirs();
            FileOutputStream   fileOut = new FileOutputStream("Saved/GameSave/GameSave.ser");
            ObjectOutputStream out     = new ObjectOutputStream(fileOut);
            out.writeObject(save);
            out.close();
            fileOut.close();
            log.info("Game Saved Successfully");
            SaveSlot = save;
        } catch (Exception e) {
            log.fatal("Game failed to save, The save game may be corrupted");
            System.out.println(e.getMessage());
        }
    }
}
