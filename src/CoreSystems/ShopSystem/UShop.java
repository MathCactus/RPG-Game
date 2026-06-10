/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.ShopSystem;

import Core.URPGPanel;
import CoreSystems.AbilitySystem.Component.UAbilitySystemComponent;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreSystems.InventorySystem.Equipment.UArmorBuilder;
import CoreSystems.InventorySystem.Equipment.UEquipment;
import CoreSystems.InventorySystem.Equipment.Utils.EEquipmentQuality;
import CoreSystems.InventorySystem.UInventory;
import CoreUtils.*;
import GameBase.Core.GameModes.AGameInstance;
import GameBase.Core.GameModes.AShop;
import GameBase.Core.GameModes.UDataRepository;
import GameBase.Core.IDynamic;
import GraFX.PlayerUI.UserDefinedUI.Buttons.UModernButton;
import GraFX.PlayerUI.UserDefinedUI.Events.UMajorEvent;
import GraFX.PlayerUI.UserDefinedUI.SelectionScreen.USelectButton;
import InputHandler.InputMouseHandler;
import org.apache.log4j.Level;
import org.apache.log4j.Logger;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.text.DefaultCaret;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents the In-Game shop.
 * <p>
 * Allows player to purchase new equipment
 * <p>
 * The displayed items quality depend on the player's level
 */
public final class UShop implements Serializable, IDynamic {
    /**
     * Refresh rate in minutes of this shop
     */
    private static final     int                                               RefreshRateInMinutes = 2;
    /**
     * This shop's logger
     */
    private transient static Logger                                            log                  = ULogger.getLogger(UShop.class, "html");
    /**
     * Every items on this Shop
     */
    private final            TreeMap<EEquipmentQuality, ArrayList<UEquipment>> ShopItems            = new TreeMap<>(Comparator.reverseOrder());
    /**
     * Panel that holds all the buttons for the equipments
     * Each button represents one piece of equipment
     */
    private final            JPanel                                            InventoryButtons     = new JPanel(new GridLayout(0, 4, 10, 10)) {
        {
            setBorder(null);
            setFocusable(false);
            int width  = (int) (URPGPanel.WIDTH * 0.4f);
            int height = (int) (URPGPanel.HEIGHT * 0.9f);
            setBounds((URPGPanel.WIDTH - width) / 2, (URPGPanel.HEIGHT - height) / 2, width, height);
        }
    };
    /**
     * A scroll pane that wraps the buttons panel in case we have a lot of equipment
     */
    private final            JScrollPane                                       ScrollPane           = new JScrollPane(InventoryButtons) {
        {
            setBorder(null);
            int width  = (int) (URPGPanel.WIDTH * 0.4f);
            int height = (int) (URPGPanel.HEIGHT * 0.15f);
            setBounds((URPGPanel.WIDTH - width) / 2, (URPGPanel.HEIGHT - height) / 2, width, height);
            setFocusable(false);

            //            setVerticalScrollBarPolicy(VERTICAL_SCROLLBAR_ALWAYS);
        }

        @Override
        protected void processMouseMotionEvent(MouseEvent e) {
            super.processMouseMotionEvent(e);
            InputMouseHandler.x = getBounds().x + e.getX();
            InputMouseHandler.y = getBounds().y + e.getY();
        }
    };
    /**
     * The date at which the Shop should allow its items to refresh
     */
    private                  Calendar                                          RefreshDate          = Calendar.getInstance();
    /**
     * Shop Panel
     */
    private transient        JPanel                                            ShopUI;
    /**
     * The Shop Icon
     */
    private transient        FTuple<Image, String[]>                           ShopData;
    /**
     * The list of random speeches
     */
    private transient        ArrayList<FTuple<Image, String[]>>                RandomData;
    /**
     * Tells what was the last selected item
     */
    private transient        USelectButton                                     LastSelected         = null;
    private transient        JTextPane                                         equipmentStats;
    private                  JTextPane                                         dreamWords;

    public UShop() {
        UpdateRefreshTime();
        ShopUI = MakeShopUI();
    }

    /**
     * Refreshes the shop
     */
    private void UpdateRefreshTime() {
        if (log == null) log = ULogger.getLogger(UShop.class, "html");
        log.log(Level.INFO, "Refreshing Shop Items");
        RefreshUIData();

        ShopItems.clear();
        RefreshDate.setTimeInMillis(System.currentTimeMillis());
        RefreshDate.add(Calendar.MINUTE, RefreshRateInMinutes);
        RefreshShopItems();
    }

    private JPanel MakeShopUI() {
        return new JPanel() {
            {
                //                setOpaque(true);
                setBackground(new Color(3, 46, 64));

                int YPosition    = (int) (URPGPanel.HEIGHT * 0.2f);
                int CommonHeight = URPGPanel.HEIGHT - (YPosition * 2);
                int CommonWidth  = (int) (URPGPanel.WIDTH - ((URPGPanel.WIDTH * 0.21f) * 2));

                equipmentStats = new JTextPane() {
                    {
                        setFont(UDataContainer.GameFont.deriveFont(13f));
                        setFocusable(false);
                        // as this panel will constantly be updated we don't want to to scroll down each time
                        ((DefaultCaret) getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
                        setDocument(UMasterFunctionLibrary.MakeDefaultDocumentStyle(Color.black, new Color(0, 255, 166), new Color(255, 0, 0)));
                        setCaretPosition(0);
                    }
                };
                equipmentStats.setText(DisplayHelp());
                Color bg = new Color(173, 173, 173);
                equipmentStats.setBackground(bg);
                equipmentStats.setEditable(false);
                equipmentStats.setBounds((int) (URPGPanel.WIDTH * 0.005f), YPosition, (int) (CommonWidth / 3.3), CommonHeight);

                final UMajorEvent PlayerEvent = new UMajorEvent("INSUFFICIENT GOLD");

                PlayerEvent.setFocusable(false);
                PlayerEvent.setOpaque(true);
                PlayerEvent.setBackground(new Color(0, 0, 0, 0));
                PlayerEvent.setForeground(new Color(255, 178, 22));

                PlayerEvent.setFont(UDataContainer.GameFont.deriveFont(24f));

                PlayerEvent.setBounds(0, (int) ((URPGPanel.HEIGHT * 0.95)), URPGPanel.WIDTH, PlayerEvent.getFontMetrics(PlayerEvent.getFont()).getHeight() * 2);
                PlayerEvent.setVisible(false);
                PlayerEvent.setAutoDestroy(false);

                final JLabel Title = new JLabel("BLACKSMITH'S SHOP") {
                    {
                        setFont(UDataContainer.GameFont.deriveFont(60f));
                        setForeground(new Color(255, 162, 0));
                    }
                };
                Title.setHorizontalAlignment(SwingConstants.CENTER);
                Title.setBounds(0, (int) (URPGPanel.HEIGHT * 0.005f), URPGPanel.WIDTH, Title.getFontMetrics(Title.getFont()).getHeight());
                final JLabel Timer = new JLabel("The shop will refresh in xx:yy:zz") {
                    {
                        setFont(UDataContainer.GameFont.deriveFont(20f));
                        setForeground(new Color(255, 162, 0));
                    }

                    private final SimpleDateFormat formatter = new SimpleDateFormat("mm:ss");

                    @Override
                    protected void paintComponent(Graphics g) {
                        setText(String.format("The shop will refresh in %s", formatter.format(RefreshDate.getTimeInMillis() - System.currentTimeMillis())));
                        super.paintComponent(g);
                    }
                };
                final JLabel GoldDisplay = new JLabel("The shop will refresh in xx:yy:zz") {
                    {
                        setFont(UDataContainer.GameFont.deriveFont(20f));
                        setForeground(new Color(255, 162, 0));
                    }

                    @Override
                    protected void paintComponent(Graphics g) {
                        setText("Your Gold: " + (int) (UDataRepository.getGameData().getPlayerASC() == null
                                                       ? 0
                                                       : UDataRepository.getGameData().getPlayerASC().GetAttributeValue(UDataContainer.ATTRIBUTE_Gold)));
                        super.paintComponent(g);
                    }
                };
                Timer.setHorizontalAlignment(SwingConstants.CENTER);
                Timer.setBounds(0, Title.getBounds().y + Title.getBounds().height, URPGPanel.WIDTH, Title.getFontMetrics(Title.getFont()).getHeight());

                GoldDisplay.setHorizontalAlignment(SwingConstants.LEFT);
                GoldDisplay.setBounds(0, equipmentStats.getBounds().y - Title.getFontMetrics(Title.getFont()).getHeight(), URPGPanel.WIDTH, Title.getFontMetrics(Title.getFont()).getHeight());

                add(new JScrollPane(equipmentStats) {
                    {
                        setBounds(equipmentStats.getBounds());
                        setAutoscrolls(false);
                        setFocusable(false);
                        setOpaque(false);
                        setBackground(new Color(0, 0, 0, 0));
                        setFont(UDataContainer.GameFont);
                    }
                });
                add(Title);
                add(Timer);
                add(GoldDisplay);
                add(PlayerEvent);

                setLayout(null);
                RefreshShopButtons();
                setBounds(0, 0, URPGPanel.WIDTH, URPGPanel.HEIGHT);
                add(new JPanel() {
                    {

                        this.setLayout(new BorderLayout());
                        this.setBackground(new Color(0, 0, 0));
                        this.setBounds((int) (URPGPanel.WIDTH * 0.2f), YPosition, CommonWidth, CommonHeight);
                        this.add(ScrollPane);
                    }
                });

                dreamWords = new JTextPane() {
                    {
                        setBounds((int) (URPGPanel.WIDTH - (URPGPanel.WIDTH * 0.20)), YPosition, (int) (URPGPanel.WIDTH * 0.18), URPGPanel.HEIGHT - (int) (URPGPanel.HEIGHT * 0.6) - YPosition);
                        setEditable(false);
                        setFocusable(false);
                        setFont(UDataContainer.GameFont.deriveFont(14f));
                        setForeground(new Color(255, 162, 0));
                        setBackground(new Color(0, 0, 0));
                        setOpaque(false);
                        //                        System.out.println(ShopData.SecondPair[UMasterFunctionLibrary.RandInt(0, ShopData.SecondPair.length)]);
                        setText(String.format("A Message From Dream:\n\n%s", ShopData.SecondPair[UMasterFunctionLibrary.RandInt(0, ShopData.SecondPair.length)]));
                    }
                };
                add(new JScrollPane() {
                    {
                        setBounds(dreamWords.getBounds());
                        JViewport viewport = new JViewport();
                        viewport.setView(dreamWords);
                        setViewport(viewport);
                        viewport.setOpaque(false);
                        getViewport().setOpaque(false);
                        setOpaque(false);
                        setBorder(null);
                    }
                });

                add(new UModernButton() {
                    {
                        setText("EXIT");

                        setBounds((int) (URPGPanel.WIDTH * 0.005f), (int) (equipmentStats.getBounds().y + equipmentStats.getBounds().height * 1.1f), equipmentStats.getWidth() / 2, getFontMetrics(getFont()).getHeight() * 2);
                        addActionListener(E -> {
                            AShop shopWorld = ((AShop) AGameInstance.GetWorld());
                            if (shopWorld != null) {
                                shopWorld.OnExit();
                            }
                        });
                    }
                });
                add(new UModernButton() {
                    {
                        setText("BUY");

                        setBounds((int) (URPGPanel.WIDTH * 0.5f - equipmentStats.getWidth() / 2), (int) (equipmentStats.getBounds().y + equipmentStats.getBounds().height * 1.1f), equipmentStats.getWidth() / 2, getFontMetrics(getFont()).getHeight() * 2);
                        addActionListener(E -> {
                            UAbilitySystemComponent ASC       = UDataRepository.getGameData().getPlayerASC();
                            UInventory              Inventory = UDataRepository.getGameData().getPlayerInventory();
                            if (ASC != null) {
                                if (LastSelected != null) {
                                    FTuple<Integer, Integer> Indexes = new FTuple<>(LastSelected.getOffset().FirstValue, LastSelected.getOffset().SecondValue);
                                    UEquipment equipmentSelected = ShopItems.get(EEquipmentQuality.values()[Indexes.FirstPair == null
                                                                                                            ? 0
                                                                                                            : Indexes.FirstPair]).get(
                                            Indexes.SecondPair == null
                                            ? 0
                                            : Indexes.SecondPair);
                                    if (ASC.GetAttributeValue(UDataContainer.ATTRIBUTE_Gold) > equipmentSelected.getGold()) {
                                        if (Inventory != null) {
                                            ASC.TryToApplyDirtyAttributeChange(new FScalableFloat(ASC.GetAttributeValue(UDataContainer.ATTRIBUTE_Gold) - equipmentSelected.getGold(), UDataContainer.ATTRIBUTE_Gold));
                                            PlayerEvent.setEventText("SUCCESSFUL PURCHASE");
                                            PlayerEvent.setVisible(true);
                                            Inventory.AddEquipment(equipmentSelected);
                                        }
                                    } else {
                                        PlayerEvent.setEventText("INSUFFICIENT GOLD");
                                        PlayerEvent.setVisible(true);
                                    }
                                }
                            } else {
                                PlayerEvent.setEventText("INSUFFICIENT GOLD");
                                PlayerEvent.setVisible(true);
                            }
                        });
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(ShopData.FirstPair, (int) (URPGPanel.WIDTH - (URPGPanel.WIDTH * 0.25)), URPGPanel.HEIGHT - (int) (URPGPanel.HEIGHT * 0.6), (int) (URPGPanel.WIDTH * 0.25), (int) (URPGPanel.HEIGHT * 0.6), null);
            }
        };
    }

    private void RefreshUIData() {
        if (RandomData == null) {
            RandomData = new ArrayList<>() {
                {
                    try {
                        add(new FTuple<>(ImageIO.read(Objects.requireNonNull(UShop.class.getResourceAsStream("/Shop/character_cry.png"))), new String[]{
                                "Dad is mad at me because I tried to sell a 5 star cheaper ><.",
                                "Dad never lets me fight monsters like you do traveler. He says I'm still too young..."}));
                        add(new FTuple<>(ImageIO.read(Objects.requireNonNull(UShop.class.getResourceAsStream("/Shop/character_laugh.png"))), new String[]{
                                "Why was the blacksmith charged with? Forgery.",
                                "Why was the near-deaf smith in Victoria's Secret? He heard there was a huge sale on designer tongs.",
                                "Why do blind programmers use Java? Because they can't C."}));
                        add(new FTuple<>(ImageIO.read(Objects.requireNonNull(UShop.class.getResourceAsStream("/Shop/character_ooh.png"))), new String[]{
                                "Did you get a good artifact? Dad makes the best artifacts on this Land!",
                                "5 star artifacts are the best indeed! I once saw a traveller carrying a full 5 star set! He looked so shiny!"}));
                        add(new FTuple<>(ImageIO.read(Objects.requireNonNull(UShop.class.getResourceAsStream("/Shop/character_sad.png"))), new String[]{
                                "It's so sad when you have the perfect artifact in front of your eyes but you can't afford it...",
                                "I used to have an hamster... Dad said he had to go... But where?"}));
                        add(new FTuple<>(ImageIO.read(Objects.requireNonNull(UShop.class.getResourceAsStream("/Shop/character_smile.png"))), new String[]{
                                "What a wonderful day! I've been so productive today! I learned how to cut wood efficiently! Dad still doesn't allow me to do it by my self, he says it's too dangerous for me. One day I'll do it my self though!",
                                "I'm feeling happy today! How about you? Oh-Oh! Don't telling me! Let me guess! You're doing wonderful and you have a big smile in your face!"}));
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            };
        }

        ShopData = RandomData.get(new Random().nextInt(RandomData.size()));
        if (dreamWords != null) dreamWords.setText(String.format("A Message From Dream:\n\n%s", ShopData.SecondPair[UMasterFunctionLibrary.RandInt(0, ShopData.SecondPair.length)]));
    }

    /**
     * Updates the items display
     */
    private void RefreshShopItems() {
        ShopItems.clear();
        LastSelected = null;
        UAbilitySystemComponent playerASC = UDataRepository.getGameData().getPlayerASC();
        UEquipment[] uEquipments = UArmorBuilder.Generate10RandomItems((int) (playerASC != null
                                                                              ? playerASC.GetAttributeValue(UDataContainer.ATTRIBUTE_Level)
                                                                              : 0f));
        //        UEquipment[] uEquipments = UArmorBuilder.Generate10RandomItems(50);
        for (UEquipment uEquipment : uEquipments) {
            AddEquipment(uEquipment, true);
        }
        RefreshShopButtons();
    }

    private String DisplayHelp() {
        StringBuilder Out = new StringBuilder("Help:\n\n");
        Out.append("""
                   Welcome Traveler!
                                                    
                   Here you can buy equipment based on your current level before going to fight some monsters!
                   By clicking in one item it will display their stats.
                   If you buy an item you can view it in your inventory in game!
                                                    
                   """);
        Out.append(String.format("%12s\s\s\s\sType%n%n", "Attribute"));
        FTriplet<String, String, String>[] fTuples = UDataContainer.GetAllAttributes();
        for (int DataIndex = fTuples.length - 1; DataIndex >= 0; DataIndex--) {
            Out.append(String.format("%12s\s\s\s\s%s%n", fTuples[DataIndex].FirstValue, fTuples[DataIndex].ThirdValue));
        }
        Out.append("\n\nArmor Sets:");
        Out.append(String.format("%n%n%12s\s\sAttributes%n%n", "Armor"));
        Out.append(String.format("%12s%n%12s\s\s%s%n%12s\s\s%s%n%12s\s\s%s%n%n", "Weapon:", "", UDataContainer.ATTRIBUTE_Power, "", UDataContainer.ATTRIBUTE_CriticalRating, "", UDataContainer.ATTRIBUTE_CriticalDamage));

        Out.append(String.format("%12s%n%12s\s\s%s%n%12s\s\s%s%n%12s\s\s%s%n%n", "Chest Plate:", "", UDataContainer.ATTRIBUTE_HealthMax, "", UDataContainer.ATTRIBUTE_HealthRegen, "", UDataContainer.ATTRIBUTE_Armor));

        Out.append(String.format("%12s%n%12s\s\s%s%n%12s\s\s%s%n%12s\s\s%s%n%12s\s\s%s%n%n", "Gauntlets:", "", UDataContainer.ATTRIBUTE_HealthMax, "", UDataContainer.ATTRIBUTE_ManaMax, "", UDataContainer.ATTRIBUTE_ManaRegen, "", UDataContainer.ATTRIBUTE_Armor));

        Out.append(String.format("%12s%n%12s\s\s%s%n%12s\s\s%s%n%n", "Helmet:", "", UDataContainer.ATTRIBUTE_HealthMax, "", UDataContainer.ATTRIBUTE_ManaMax));

        Out.append(String.format("%12s%n%12s\s\s%s%n%12s\s\s%s%n%n", "Greaves:", "", UDataContainer.ATTRIBUTE_HealthMax, "", UDataContainer.ATTRIBUTE_Power));

        return Out.toString();
    }

    private void RefreshShopButtons() {
        InventoryButtons.removeAll();
        AtomicInteger index = new AtomicInteger();
        ShopItems.forEach((Rarity, ItemArray) -> {
            index.set(0);
            ItemArray.forEach(Item -> {
                InventoryButtons.add(new USelectButton(Item.getItemImage(), new FTriplet<>(Item.getEquipmentQuality().ordinal(), index.getAndIncrement(), new FTuple<>(0, 0))) {
                    {

                        setFocusable(false);
                        setFont(UDataContainer.GameFont.deriveFont(12f));
                        setBackground(Item.getEquipmentQuality().getRarityColor());
                        addActionListener(new ButtonListener());
                        setLayout(new BorderLayout());
                        add(new JTextPane() {
                            {
                                setDocument(UMasterFunctionLibrary.MakeDefaultDocumentStyle(Color.black, new Color(0, 255, 166), new Color(255, 0, 0)));
                                setEditable(false);
                                setFocusable(false);
                                setFont(UDataContainer.GameFont);
                                setText(Item.getStats(true, false, true, true));
                                setOpaque(false);
                                setBackground(new Color(0, 0, 0, 0));
                            }
                        }, BorderLayout.NORTH);
                        setOpaque(true);
                        add(new JLabel(new ImageIcon(Item.getItemIconImage().getImage().getScaledInstance(50, 50, BufferedImage.SCALE_SMOOTH))), BorderLayout.SOUTH);
                    }

                    @Override
                    protected void processMouseMotionEvent(MouseEvent e) {
                    }
                });
            });
        });
        ScrollPane.setViewportView(InventoryButtons);
    }

    /**
     * Internal Add a single equipment
     *
     * @param equipment the equipment to add
     * @param _IsLocal  tells if its a local call
     */
    private void AddEquipment(UEquipment equipment,
                              boolean _IsLocal) {
        Objects.requireNonNull(equipment);
        ArrayList<UEquipment> previsous = ShopItems.get(equipment.getEquipmentQuality());
        if (previsous == null) previsous = new ArrayList<>();
        previsous.add(equipment);
        ShopItems.put(equipment.getEquipmentQuality(), previsous);
    }

    public JPanel getShopUI() {
        if (ShopUI == null) ShopUI = MakeShopUI();
        return ShopUI;
    }

    public void InitShop() {
        RefreshUIData();
    }

    @Override
    public void Tick(double DeltaTime) {

        if ((((RefreshDate.getTimeInMillis() - System.currentTimeMillis()) / 1000)) <= 0) {
            UpdateRefreshTime();
        }
    }

    /**
     * Updates the equipment stats sui
     *
     * @param SelectedButton the currently selected button
     */
    private void UpdateStats(USelectButton SelectedButton) {
        if (SelectedButton == null) return;
        FTuple<Integer, Integer> Indexes = new FTuple<>(SelectedButton.getOffset().FirstValue, SelectedButton.getOffset().SecondValue);
        equipmentStats.setText("Statistics:\n  " + ShopItems.get(EEquipmentQuality.values()[Indexes.FirstPair == null
                                                                                            ? 0
                                                                                            : Indexes.FirstPair]).get(
                Indexes.SecondPair == null
                ? 0
                : Indexes.SecondPair).getStats(false, true, false, false) + "\n\n" + UDataRepository.getGameData().getPlayerInventory().Compare(ShopItems.get(EEquipmentQuality.values()[
                                                                                                                                                                      Indexes.FirstPair == null
                                                                                                                                                                      ? 0
                                                                                                                                                                      : Indexes.FirstPair]).get(
                Indexes.SecondPair == null
                ? 0
                : Indexes.SecondPair)));
    }

    /**
     * Inner class for items listeners
     * It allows the display panel to update the info about the currently selected item
     */
    private class ButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() instanceof USelectButton) {

                USelectButton EquipementSelected = (USelectButton) e.getSource();
                if (LastSelected != null && LastSelected != EquipementSelected) LastSelected.setBorder(EquipementSelected.getBorder());
                LastSelected = EquipementSelected;
                int BorderThickness = 3;
                LastSelected.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.RED, BorderThickness), BorderFactory.createEmptyBorder(LastSelected.getBorder().getBorderInsets(LastSelected).top - BorderThickness, LastSelected.getBorder().getBorderInsets(LastSelected).left - BorderThickness, LastSelected.getBorder().getBorderInsets(LastSelected).bottom - BorderThickness, LastSelected.getBorder().getBorderInsets(LastSelected).right - BorderThickness)));
                if (EquipementSelected.getOffset() != null) {
                    UpdateStats(EquipementSelected);
                }
            }
        }
    }
}
