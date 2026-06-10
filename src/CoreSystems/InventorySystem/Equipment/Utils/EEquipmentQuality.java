/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.InventorySystem.Equipment.Utils;

import CoreUtils.UDataContainer;

import java.awt.*;
import java.io.Serializable;

/**
 * Enumerator used for artifacts rarity
 */
public enum EEquipmentQuality implements Serializable {
    COMMON("Common", new Color(0xFFFFFF)), UNCOMMON("Uncommon", new Color(0x00FFA6)), RARE("Rare", new Color(0x0090FF)), EPIC("Epic", new Color(0x9F6CCD)), UNREAL("Unreal", new Color(0xFFFFBF00, true)), QUALITY_NONE(UDataContainer.NAME_NONE, new Color(0xFF0000));
    private final Color  RarityColor;
    private final String QualityName;

    EEquipmentQuality(String Quality,
                      Color color) {
        RarityColor = color;
        QualityName = Quality;
    }

    public Color getRarityColor() {
        return RarityColor;
    }

    public String getQualityName() {
        return QualityName;
    }
}
