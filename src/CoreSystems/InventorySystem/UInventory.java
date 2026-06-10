/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.InventorySystem;

import Core.URPGPanel;
import CoreSystems.AbilitySystem.Implementation.IAbilitySystemComponent;
import CoreSystems.InventorySystem.Equipment.*;
import CoreSystems.InventorySystem.Equipment.Utils.EEquipmentQuality;
import CoreUtils.FTriplet;
import CoreUtils.FTuple;
import CoreUtils.UDataContainer;
import CoreUtils.UMasterFunctionLibrary;
import GameBase.Core.GameModes.ADungeonSelection;
import GameBase.Core.GameModes.AGameInstance;
import GameBase.Core.GameModes.UDataRepository;
import GraFX.PlayerUI.UserDefinedUI.Buttons.UModernButton;
import GraFX.PlayerUI.UserDefinedUI.Events.UMajorEvent;
import GraFX.PlayerUI.UserDefinedUI.SelectionScreen.USelectButton;
import Heroes.Player.Base.APlayerParentDummy;
import InputHandler.InputMouseHandler;

import javax.swing.*;
import javax.swing.text.DefaultCaret;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Inventory System for our player
 * <p>
 * This inventory holds a list of {@link UEquipment}
 * This allows progress for the player as it needs to store somewhere the equipment obtained upon clearing the dungeon
 */
public class UInventory implements Serializable {
    /**
     * Panel that holds all the buttons for the equipments
     * Each button represents one piece of equipment
     */
    private final     JPanel                                            InventoryButtons = new JPanel(new GridLayout(0, 4, 10, 10)) {
        {
            int width  = (int) (URPGPanel.WIDTH * 0.4f);
            int height = (int) (URPGPanel.HEIGHT * 0.9f);
            setFocusable(false);
            setBounds((URPGPanel.WIDTH - width) / 2, (URPGPanel.HEIGHT - height) / 2, width, height);
        }
    };
    /**
     * A scroll pane that wraps the buttons panel in case we have a lot of equipment
     */
    private final     JScrollPane                                       ScrollPane       = new JScrollPane(InventoryButtons) {
        {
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
     * Every items on this inventory
     */
    private final     TreeMap<EEquipmentQuality, ArrayList<UEquipment>> InventoryItems   = new TreeMap<>(Comparator.reverseOrder());
    /**
     * Title
     */
    private final     JLabel                                            Title            = new JLabel("INVENTORY") {
        {
            setFont(UDataContainer.GameFont.deriveFont(60f));
            setForeground(new Color(255, 162, 0));
        }
    };
    /**
     * Warning message to notify the player that the game isn't paused
     */
    private final     JLabel                                            Disclaimer       = new JLabel("WARNING, The game is still running in the background!") {
        {
            setFont(UDataContainer.GameFont.deriveFont(25f));
            setForeground(new Color(255, 110, 0));
        }
    };
    /**
     * Tells if we're in read only mode
     */
    private           boolean                                           READ_ONLY;
    /**
     * The currently equipped helmet
     */
    private           Helmet                                            Helmet           = null;
    /**
     * The currently equipped Weapon
     */
    private           Weapon                                            Weapon           = null;
    /**
     * The currently equipped Greaves
     */
    private           Greaves                                           Greaves          = null;
    /**
     * The currently equipped Gauntlets
     */
    private           Gauntlets                                         Gauntlets        = null;
    /**
     * The currently equipped ChestPlate
     */
    private           ChestPlate                                        ChestPlate       = null;
    /**
     * The owner of this component
     */
    private transient IAbilitySystemComponent                           Owner            = null;
    /**
     * The panel that holds the whole UI of the inventory
     */
    private transient JPanel                                            InventoryUI;
    /**
     * Container to display info about the current arsenal
     */
    private transient JTextPane                                         HeroStats;
    /**
     * Displays info about the currently selected item
     */
    private transient JTextPane                                         EquipmentStats;
    /**
     * Tells what was the last selected item
     */
    private transient USelectButton                                     LastSelected     = null;

    /**
     * Constructor
     */
    public UInventory() {
        //we only initialize this object once
        //this inventory is serializable but we are not gonna save the UI as it can be reconstructed each time we open the inventory UI menu
        //therefore we only want to initialize this UI once when the player has never saved before
        //this will force on the getter to create a new UI each time thus we avoid saving useless or objects that are not serializable (such as Buffered images that raise exceptions)
        InventoryUI = MakeInventoryUI();
    }

    /**
     * make the UI of this Inventory
     *
     * @return the inventory UI
     */
    private JPanel MakeInventoryUI() {
        //Make the new inventory UI
        return new JPanel() {
            private final String str = "By the @RPG Team. Motivated students at CYU TECH PARIS.";

            {
                setFocusable(false);
                setBackground(new Color(3, 46, 64));
                int YPosition    = (int) (URPGPanel.HEIGHT * 0.2f);
                int CommonHeight = URPGPanel.HEIGHT - (YPosition * 2);
                int CommonWidth  = (int) (URPGPanel.WIDTH - ((URPGPanel.WIDTH * 0.2f) * 2));
                EquipmentStats = new JTextPane() {
                    {
                        setFont(UDataContainer.GameFont.deriveFont(13f));
                        setFocusable(false);
                        setDocument(UMasterFunctionLibrary.MakeDefaultDocumentStyle(Color.BLACK, Color.green, new Color(255, 0, 0)));
                        setCaretPosition(0);
                        ((DefaultCaret) getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
                    }
                };

                HeroStats = new JTextPane() {
                    {
                        setFont(UDataContainer.GameFont.deriveFont(13f));
                        setFocusable(false);
                        // as this panel will constantly be updated we don't want to to scroll down each time
                        ((DefaultCaret) getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
                        setDocument(UMasterFunctionLibrary.MakeDefaultDocumentStyle(Color.black, new Color(0, 255, 166), new Color(255, 0, 0)));
                        setCaretPosition(0);
                    }

                    @Override
                    public boolean getScrollableTracksViewportWidth() {
                        // Only track viewport width when the viewport is wider than the preferred width
                        return getUI().getPreferredSize(this).width <= getParent().getSize().width;
                    }

                    @Override
                    public Dimension getPreferredSize() {
                        // Avoid substituting the minimum width for the preferred width when the viewport is too narrow
                        return getUI().getPreferredSize(this);
                    }

                    @Override
                    protected void paintComponent(Graphics g) {
                        if (Owner != null) {
                            setText(Owner.GetAbilitySystemComponent().GetAttributesData(true) + "\n\n" + GetEquipmentData());
                        } else if (UDataRepository.getGameData().getPlayerASC() != null) {
                            setText(UDataRepository.getGameData().getPlayerASC().GetAttributesData(true) + "\n\n" + GetEquipmentData());
                        }
                        super.paintComponent(g);
                    }
                };
                HeroStats.setText("Dummy Hero Stats");
                Color bg = new Color(173, 173, 173);
                HeroStats.setBackground(bg);
                HeroStats.setEditable(false);
                HeroStats.setBounds((int) (URPGPanel.WIDTH * 0.005f), YPosition, (int) (CommonWidth / 3.3), CommonHeight);

                EquipmentStats.setText(InventoryHelp());
                EquipmentStats.setEditable(false);
                EquipmentStats.setBackground(bg);
                EquipmentStats.setBounds(URPGPanel.WIDTH - ((int) ((URPGPanel.WIDTH * 0.005f) + (CommonWidth / 3.5))), YPosition, (int) (CommonWidth / 3.5), CommonHeight);

                JButton exit = new UModernButton("EXIT") {
                    {
                        setFocusable(false);
                        setFont(UDataContainer.GameFont.deriveFont(14f));
                    }
                };

                JButton EquipButton = new UModernButton("Equip Selected") {
                    {
                        setFocusable(false);
                        setFont(UDataContainer.GameFont.deriveFont(14f));
                    }
                };

                exit.setBounds((int) (HeroStats.getBounds().x * 1.2f), (int) (HeroStats.getBounds().y + HeroStats.getBounds().height * 1.1f), CommonWidth / 6, exit.getFontMetrics(exit.getFont()).getHeight() * 2);

                EquipButton.setBounds(URPGPanel.WIDTH - CommonWidth / 4 - (HeroStats.getBounds().x), (int) (EquipmentStats.getBounds().y + EquipmentStats.getBounds().height * 1.1f), CommonWidth / 4, EquipButton.getFontMetrics(EquipButton.getFont()).getHeight() * 2);

                Title.setHorizontalAlignment(SwingConstants.CENTER);
                Title.setBounds(0, (int) (URPGPanel.HEIGHT * 0.005f), URPGPanel.WIDTH, Title.getFontMetrics(Title.getFont()).getHeight());

                Disclaimer.setHorizontalAlignment(SwingConstants.CENTER);
                Disclaimer.setBounds(0, Title.getBounds().y + Title.getBounds().height + 5, URPGPanel.WIDTH, Title.getFontMetrics(Title.getFont()).getHeight());

                final UMajorEvent PlayerEvent = new UMajorEvent("Equipped XXX (XYZ)");

                PlayerEvent.setFocusable(false);
                PlayerEvent.setOpaque(true);
                PlayerEvent.setBackground(new Color(0, 0, 0, 0));
                PlayerEvent.setForeground(new Color(255, 178, 22));

                PlayerEvent.setFont(UDataContainer.GameFont.deriveFont(24f));

                PlayerEvent.setBounds(0, (int) ((URPGPanel.HEIGHT * 0.95)), URPGPanel.WIDTH, PlayerEvent.getFontMetrics(PlayerEvent.getFont()).getHeight() * 2);
                PlayerEvent.setVisible(false);
                PlayerEvent.setAutoDestroy(false);
                EquipButton.addActionListener(e -> {
                    if (LastSelected != null) {

                        FTuple<Integer, Integer> Indexes = new FTuple<>(LastSelected.getOffset().FirstValue, LastSelected.getOffset().SecondValue);
                        UEquipment EquipmentSelected = InventoryItems.get(EEquipmentQuality.values()[Indexes.FirstPair == null
                                                                                                     ? 0
                                                                                                     : Indexes.FirstPair]).get(
                                Indexes.SecondPair == null
                                ? 0
                                : Indexes.SecondPair);
                        Equip(EquipmentSelected);
                        PlayerEvent.setEventText(String.format("Equipped %s ( %s )", EquipmentSelected.EquipmentName(), EquipmentSelected.getEquipmentQuality().getQualityName()));
                        PlayerEvent.setVisible(true);
                    }
                });
                exit.addActionListener(e -> {
                    final Component[] components = URPGPanel.getGameUI().getComponents();
                    boolean           Exists     = false;
                    for (int ComponentIndex = components.length - 1; ComponentIndex >= 0; ComponentIndex--) {
                        if (components[ComponentIndex] == InventoryUI) {
                            Exists = true;
                            break;
                        }
                    }
                    if (Exists) {
                        URPGPanel.getGameUI().remove(InventoryUI);
                        URPGPanel.getGameUI().invalidate();
                        if (AGameInstance.GetWorld() instanceof ADungeonSelection) {
                            ((ADungeonSelection) AGameInstance.GetWorld()).CloseInventory();
                        }
                        if (!READ_ONLY) {
                            if (Owner instanceof APlayerParentDummy) {
                                ((APlayerParentDummy) Owner).getUIReference().ShowUI();
                            }
                        }
                    }
                });

                add(EquipButton);
                add(exit);
                add(PlayerEvent);
                if (!READ_ONLY) {
                    Disclaimer.setText("WARNING, The game is still running in the background!");
                } else {
                    Disclaimer.setText("READ-ONLY mode. Armor effects are not being applied.");
                }
                add(Disclaimer);
                add(new JScrollPane(EquipmentStats) {
                    {
                        setBounds(EquipmentStats.getBounds());
                        setAutoscrolls(false);
                        setFocusable(false);
                        setOpaque(false);
                        setBackground(new Color(0, 0, 0, 0));
                        setFont(UDataContainer.GameFont);

                        //                        getVerticalScrollBar().addAdjustmentListener(e -> e.getAdjustable().setValue(e.getAdjustable().getValue()));
                    }
                });
                add(new JScrollPane(HeroStats) {
                    {
                        setBounds(HeroStats.getBounds());
                        setAutoscrolls(false);
                        setFocusable(false);
                        setOpaque(false);
                        setBackground(new Color(0, 0, 0, 0));
                        setFont(UDataContainer.GameFont);
                        //                        getVerticalScrollBar().addAdjustmentListener(e -> e.getAdjustable().setValue(e.getAdjustable().getValue()));
                    }
                });
                //                add(HeroStats);
                //                add(EquipmentStats);
                add(Title);

                ConstructUI();
                setLayout(null);
                setBounds(0, 0, URPGPanel.WIDTH, URPGPanel.HEIGHT);
                add(new JPanel() {
                    {

                        this.setLayout(new BorderLayout());
                        this.setBackground(new Color(0, 0, 0));
                        this.setBounds((int) (URPGPanel.WIDTH * 0.2f), YPosition, CommonWidth, CommonHeight);
                        this.add(ScrollPane);
                    }
                });
            }
        };
    }

    /**
     * Get all the equipped equipment data
     *
     * @return a string of the gathered data
     */
    private String GetEquipmentData() {
        UEquipment[] equipped = new UEquipment[]{Weapon, Helmet, Greaves, Gauntlets, ChestPlate};

        StringBuilder Out = new StringBuilder("Equipped:\n");

        for (UEquipment uEquipment : equipped) {
            if (uEquipment != null) {
                Out.append("\s").append(uEquipment.EquipmentName()).append("\s\s( ").append(uEquipment.getEquipmentQuality().getQualityName()).append(" )\n\s\s\s").append(uEquipment.getStats(true, false, false, false).replaceAll("\n", "\n\s\s\s")).append("\n");
            }
        }

        return Out.toString();
    }

    /**
     * Display inventory help
     *
     * @return a string of the inventory help
     */
    public String InventoryHelp() {
        StringBuilder Out = new StringBuilder("Help:\n\n");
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

    /**
     * Equips an item on the player
     *
     * @param E the piece of armor to equip
     */
    public void Equip(UEquipment E) {
        if (E instanceof Helmet) Equip((Helmet) E);
        if (E instanceof Greaves) Equip((Greaves) E);
        if (E instanceof Gauntlets) Equip((Gauntlets) E);
        if (E instanceof ChestPlate) Equip((ChestPlate) E);
        if (E instanceof Weapon) Equip((Weapon) E);
        UpdateStats(LastSelected);
    }

    /**
     * Rebuild all the items
     */
    private void ConstructUI() {
        InventoryButtons.removeAll();
        AtomicInteger index = new AtomicInteger();
        InventoryItems.forEach((Rarity, ItemArray) -> {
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
                                setEditable(false);
                                setFocusable(false);
                                setFont(UDataContainer.GameFont);
                                setText(Item.getStats(true, false, true, false));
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
     * Equips an item on the player
     *
     * @param E the piece of armor to equip
     */
    public void Equip(Helmet E) {
        if (E != null) {
            Helmet = E;
            if (!READ_ONLY) {
                Objects.requireNonNull(Owner);
                Helmet.RemoveItem(Owner);
                Helmet.ConsumeItem(Owner);
            }
        }
    }

    /**
     * Equips an item on the player
     *
     * @param E the piece of armor to equip
     */
    public void Equip(Greaves E) {
        if (E != null) {
            Greaves = E;
            if (!READ_ONLY) {
                Objects.requireNonNull(Owner);
                Greaves.RemoveItem(Owner);
                Greaves.ConsumeItem(Owner);
            }
        }
    }

    /**
     * Equips an item on the player
     *
     * @param E the piece of armor to equip
     */
    public void Equip(Gauntlets E) {
        if (E != null) {
            Gauntlets = E;
            if (!READ_ONLY) {
                Objects.requireNonNull(Owner);
                Gauntlets.RemoveItem(Owner);
                Gauntlets.ConsumeItem(Owner);
            }
        }
    }

    /**
     * Equips an item on the player
     *
     * @param E the piece of armor to equip
     */
    public void Equip(ChestPlate E) {
        if (E != null) {

            ChestPlate = E;
            if (!READ_ONLY) {
                Objects.requireNonNull(Owner);
                ChestPlate.RemoveItem(Owner);
                ChestPlate.ConsumeItem(Owner);
            }
        }
    }

    /**
     * Equips an item on the player
     *
     * @param E the piece of armor to equip
     */
    public void Equip(Weapon E) {
        if (E != null) {
            Weapon = E;
            if (!READ_ONLY) {
                Objects.requireNonNull(Owner);
                Weapon.RemoveItem(Owner);
                Weapon.ConsumeItem(Owner);
            }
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
        EquipmentStats.setText("Statistics:\n  " + InventoryItems.get(EEquipmentQuality.values()[Indexes.FirstPair == null
                                                                                                 ? 0
                                                                                                 : Indexes.FirstPair]).get(
                Indexes.SecondPair == null
                ? 0
                : Indexes.SecondPair).getStats(false, true, false, false) + "\n\n" + Compare(InventoryItems.get(EEquipmentQuality.values()[
                                                                                                                        Indexes.FirstPair == null
                                                                                                                        ? 0
                                                                                                                        : Indexes.FirstPair]).get(
                Indexes.SecondPair == null
                ? 0
                : Indexes.SecondPair)));
    }

    /**
     * Compares two equipments
     *
     * @param E the equipment to compare
     *
     * @return a string of the equipment comparison
     */
    public String Compare(UEquipment E) {
        if (E instanceof Helmet) return Compare((Helmet) E);
        if (E instanceof Greaves) return Compare((Greaves) E);
        if (E instanceof Gauntlets) return Compare((Gauntlets) E);
        if (E instanceof ChestPlate) return Compare((ChestPlate) E);
        if (E instanceof Weapon) return Compare((Weapon) E);
        return "";
    }

    /**
     * Compare the currently equipped armor with another one
     *
     * @param E the piece of armor to compare against
     *
     * @return a string containing the comparison info
     */
    private String Compare(Helmet E) {
        return E == null ? "" : Helmet == null ? E.CompareTo(null) : Helmet.CompareTo(E);
    }

    /**
     * Compare the currently equipped armor with another one
     *
     * @param E the piece of armor to compare against
     *
     * @return a string containing the comparison info
     */
    private String Compare(Greaves E) {
        return E == null ? "" : Greaves == null ? E.CompareTo(null) : Greaves.CompareTo(E);
    }

    /**
     * Compare the currently equipped armor with another one
     *
     * @param E the piece of armor to compare against
     *
     * @return a string containing the comparison info
     */
    private String Compare(Gauntlets E) {
        return E == null ? "" : Gauntlets == null ? E.CompareTo(null) : Gauntlets.CompareTo(E);
    }

    /**
     * Compare the currently equipped armor with another one
     *
     * @param E the piece of armor to compare against
     *
     * @return a string containing the comparison info
     */
    private String Compare(ChestPlate E) {
        return E == null ? "" : ChestPlate == null ? E.CompareTo(null) : ChestPlate.CompareTo(E);
    }

    /**
     * Compare the currently equipped armor with another one
     *
     * @param E the piece of armor to compare against
     *
     * @return a string containing the comparison info
     */
    private String Compare(Weapon E) {
        return E == null ? "" : Weapon == null ? E.CompareTo(null) : Weapon.CompareTo(E);
    }

    /**
     * Initialize the Inventory
     * <p>
     * WARNING: This method shall only be invoked once the ability system has been fully initialized otherwise it will invoke errors
     */
    public void InitializeInventory() {
        Objects.requireNonNull(Owner, "Fatal Initialization Internal Error\nThis inventory is lacking an owner!");
        if (!Owner.GetAbilitySystemComponent().ISASCReady())
            throw new RuntimeException("Fatal Initialisation Internal Error", new Throwable("The ASC is NOT ready"));
        if (Helmet != null) Helmet.ConsumeItem(Owner);
        if (Weapon != null) Weapon.ConsumeItem(Owner);
        if (Greaves != null) Greaves.ConsumeItem(Owner);
        if (Gauntlets != null) Gauntlets.ConsumeItem(Owner);
        if (ChestPlate != null) ChestPlate.ConsumeItem(Owner);
    }

    /**
     * Internal Add a single equipment
     *
     * @param equipment the equipment to add
     */
    public void AddEquipment(UEquipment equipment) {
        AddEquipment(equipment, false);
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
        ArrayList<UEquipment> previsous = InventoryItems.get(equipment.getEquipmentQuality());
        if (previsous == null) previsous = new ArrayList<>();
        previsous.add(equipment);
        InventoryItems.put(equipment.getEquipmentQuality(), previsous);
        if (!_IsLocal) {
            RefreshInventoryUI();
        }
    }

    /**
     * Refreshes the buttons inside the pannel
     */
    private void RefreshInventoryUI() {
        ConstructUI();
    }

    /**
     * Add aa list of equipment
     *
     * @param equipments the list of equipments to add
     */
    public void AddAllEquipment(UEquipment[] equipments) {
        for (UEquipment equipment : equipments) {
            AddEquipment(equipment, true);
        }
        RefreshInventoryUI();
    }

    /**
     * get the UI of this Inventory
     *
     * @return the inventory UI
     */
    public JPanel GetInventoryUI() {
        if (InventoryUI == null) {
            InventoryUI = MakeInventoryUI();
            RefreshInventoryUI();
        } else {
            if (!READ_ONLY) {
                Disclaimer.setText("WARNING, The game is still running in the background!");
            } else {
                Disclaimer.setText("READ-ONLY mode. Armor effects are not being applied.");
            }
        }
        return InventoryUI;
    }

    public boolean isREAD_ONLY() {
        return READ_ONLY;
    }

    public void setREAD_ONLY(boolean READ_ONLY) {
        this.READ_ONLY = READ_ONLY;
    }

    /**
     * Prepare this object for world travel or game closure
     */
    public final void Finalize() {
        if (Owner != null) {
            if (Helmet != null) Helmet.RemoveItem(Owner);
            if (Weapon != null) Weapon.RemoveItem(Owner);
            if (Greaves != null) Greaves.RemoveItem(Owner);
            if (Gauntlets != null) Gauntlets.RemoveItem(Owner);
            if (ChestPlate != null) ChestPlate.RemoveItem(Owner);
        }
    }

    public CoreSystems.InventorySystem.Equipment.Helmet getHelmet() {
        return Helmet;
    }

    public CoreSystems.InventorySystem.Equipment.Weapon getWeapon() {
        return Weapon;
    }

    public CoreSystems.InventorySystem.Equipment.Greaves getGreaves() {
        return Greaves;
    }

    public CoreSystems.InventorySystem.Equipment.Gauntlets getGauntlets() {
        return Gauntlets;
    }

    public CoreSystems.InventorySystem.Equipment.ChestPlate getChestPlate() {
        return ChestPlate;
    }

    public JTextPane getHeroStats() {
        return HeroStats;
    }

    public JTextPane getEquipmentStats() {
        return EquipmentStats;
    }

    public JLabel getTitle() {
        return Title;
    }

    public JLabel getDisclaimer() {
        return Disclaimer;
    }

    public IAbilitySystemComponent getOwner() {
        return Owner;
    }

    public void setOwner(IAbilitySystemComponent owner) {
        Owner = owner;
    }

    /**
     * Inner class for items listener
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
