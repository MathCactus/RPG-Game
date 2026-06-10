/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreUtils;

import CoreSystems.InventorySystem.Equipment.Utils.EEquipmentQuality;
import GameBase.Core.GameModes.ADungeonOrLevelInstance;
import GameBase.Core.GameModes.AGameInstance;

import javax.swing.text.*;
import java.awt.*;
import java.io.Serializable;
import java.util.Locale;
import java.util.Random;

/**
 * Soecial Function library
 */
public class UMasterFunctionLibrary {
    /**
     * Counts how many elements there are in an array of any kind before meeting a null value
     *
     * @param data the data to check
     * @param <T>  any non primitive data type
     *
     * @return the number of valid consecutive objects
     */
    public static <T> int CountValidArrayElements(T[] data) {
        int count = 0;

        for (T CurrentData : data) {
            if (CurrentData != null) count++;
            else break;
        }
        return count;
    }

    /**
     * Get the distance between two actors
     *
     * @param Start  the starting point
     * @param Target the target point
     *
     * @return distance between the two
     */
    public static float DistanceTo(FVector2 Start,
                                   FVector2 Target) {
        return (float) Math.sqrt(Math.pow(Start.X - Target.X, 2) + Math.pow(Start.Y - Target.Y, 2));
    }

    /**
     * Converts a value that is in a range of values to the corresponding value in another range of values.
     * The end result will always be in the range of output values even if the original value is outside the range of input values.
     *
     * @param value     the value to map
     * @param InRangeA  input range A
     * @param InRangeB  input range B
     * @param OutRangeA Output range A
     * @param OutRangeB Output range B
     *
     * @return the mapped value
     */
    public static float MapRangeClamped(float value,
                                        float InRangeA,
                                        float InRangeB,
                                        float OutRangeA,
                                        float OutRangeB) {

        float clampedValue     = FClamp(value, InRangeA, InRangeB);
        float inRange          = InRangeA - InRangeB;
        float correctedInValue = clampedValue - InRangeB;
        float inPercentage     = (correctedInValue) / inRange;
        return (inPercentage * (InRangeA - InRangeB)) + InRangeB;
    }

    /**
     * Clamps a float Value
     *
     * @param Value the value to clamp
     * @param Min   the minimum value
     * @param Max   the max value
     *
     * @return the clamped value
     */
    public static float FClamp(float Value,
                               float Min,
                               float Max) {
        return Value < Min ? Min : Math.min(Value, Max);
    }

    /**
     * Clamps an int Value
     *
     * @param Value the value to clamp
     * @param Min   the minimum value
     * @param Max   the max value
     *
     * @return the clamped value
     */
    public static int IClamp(int Value,
                             int Min,
                             int Max) {
        return Value < Min ? Min : Math.min(Value, Max);
    }

    /**
     * Returns the current dungeon instance if we're currently on one
     *
     * @return the dungeon instance we're currently on if we're in one
     */
    public static ADungeonOrLevelInstance GetDungeonInstance() {
        return AGameInstance.GetWorld() instanceof ADungeonOrLevelInstance
               ? (ADungeonOrLevelInstance) AGameInstance.GetWorld()
               : null;
    }

    /**
     * get Random Int [min,max[
     *
     * @param min the min value
     * @param max the max value
     *
     * @return the random number
     */
    public static int RandInt(int min,
                              int max) {
        return (int) ((Math.random() * (max - min)) + min);
    }

    /**
     * Get a random value between 0 and 1
     *
     * @return the random value
     */
    public static double RandFloat() {
        double rangeMin = 0.0f;
        double rangeMax = 1.0f;
        Random r        = new Random();
        return rangeMin + (rangeMax - rangeMin) * r.nextDouble();
    }

    /**
     * Get a random value between A and B
     *
     * @return the random value
     */
    public static double RandFloat(double rangeMin,
                                   double rangeMax) {
        Random r = new Random();
        return rangeMin + (rangeMax - rangeMin) * r.nextDouble();
    }

    /**
     * Makes the default style document for coloured text on the UI
     *
     * @param BaseTextColor the base text color
     * @param PlusColor     the color to apply to the text fallowed by a + sign
     * @param MinusColor    the color to apply to the text fallowed by a - sign
     *
     * @return the doc
     */
    public static DefaultStyledDocument MakeDefaultDocumentStyle(Color BaseTextColor,
                                                                 final Color PlusColor,
                                                                 Color MinusColor) {

        return new DefDoc(BaseTextColor, PlusColor, MinusColor);
    }

    /**
     * Centers a string within a size
     *
     * @param str  the string to center
     * @param size the amount of characters allocated
     *
     * @return the centered string
     */
    public static String CenterString(String str,
                                      int size) {
        char PadChar = ' ';
        if (str == null || size <= str.length()) return str;

        StringBuilder sb = new StringBuilder(size);
        sb.append(String.valueOf(PadChar).repeat((size - str.length()) / 2));
        sb.append(str);
        while (sb.length() < size) {
            sb.append(PadChar);
        }
        return sb.toString();
    }

    /**
     * Custom document
     */
    private static class DefDoc extends DefaultStyledDocument implements Serializable {
        //based on https://stackoverflow.com/a/14403065
        final   StyleContext cont = StyleContext.getDefaultStyleContext();
        //        final   AttributeSet attrWhite;
        private Color        BaseTextColor;
        private Color        PlusColor;
        private Color        MinusColor;

        public DefDoc(Color baseTextColor,
                      Color plusColor,
                      Color minusColor) {
            BaseTextColor = baseTextColor;
            PlusColor     = plusColor;
            MinusColor    = minusColor;
            //            attrWhite     = cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, BaseTextColor);
        }

        public void remove(int offs,
                           int len) throws BadLocationException {
            super.remove(offs, len);

            String text   = getText(0, getLength());
            int    before = findLastNonWordChar(text, offs);
            if (before < 0) before = 0;
            int after = findFirstNonWordChar(text, offs);

            final String CurrentString = text.substring(before, after);
            if (CurrentString.matches("(\\W)*(unreal)")) setCharacterAttributes(before, after - before, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, EEquipmentQuality.UNREAL.getRarityColor()), false);
            else if (CurrentString.matches("(\\W)*(epic)")) setCharacterAttributes(before, after - before, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, EEquipmentQuality.EPIC.getRarityColor()), false);
            else if (CurrentString.matches("(\\W)*(rare)")) setCharacterAttributes(before, after - before, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, EEquipmentQuality.RARE.getRarityColor()), false);
            else if (CurrentString.matches("(\\W)*(uncommon)")) setCharacterAttributes(before, after - before, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, EEquipmentQuality.UNCOMMON.getRarityColor()), false);
            else if (CurrentString.matches("(\\W)*(common)")) setCharacterAttributes(before, after - before, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, EEquipmentQuality.COMMON.getRarityColor()), false);
            else if (CurrentString.matches("\\+\\d+")) setCharacterAttributes(before, after - before, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, PlusColor), false);
            else if (CurrentString.matches("-\\d+")) setCharacterAttributes(before, after - before, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, MinusColor), false);
            else if (CurrentString.matches("^\\$\\d+")) setCharacterAttributes(before, after - before, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, new Color(255, 162, 0)), false);
            else setCharacterAttributes(before, after - before, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, BaseTextColor), false);
        }

        private int findLastNonWordChar(String text,
                                        int index) {
            while (--index >= 0) {
                if (String.valueOf(text.charAt(index)).matches("\\W")) {
                    break;
                }
            }
            return index;
        }

        private int findFirstNonWordChar(String text,
                                         int index) {
            while (index < text.length()) {
                if (String.valueOf(text.charAt(index)).matches("\\W")) {
                    break;
                }
                index++;
            }
            return index;
        }

        public void insertString(int offset,
                                 String str,
                                 AttributeSet a) throws BadLocationException {
            super.insertString(offset, str, a);

            String text   = getText(0, getLength());
            int    before = findLastNonWordChar(text, offset);
            if (before < 0) before = 0;
            int after = findFirstNonWordChar(text, offset + str.length());
            int wordL = before;
            int wordR = before;

            while (wordR <= after) {
                if (wordR == after || String.valueOf(text.charAt(wordR)).matches("\\W")) {
                    final String CurrentString = text.substring(wordL, wordR).toLowerCase(Locale.ROOT);
                    if (CurrentString.matches("(\\W)*(unreal)")) setCharacterAttributes(wordL, wordR - wordL, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, EEquipmentQuality.UNREAL.getRarityColor()), false);
                    else if (CurrentString.matches("(\\W)*(epic)")) setCharacterAttributes(wordL, wordR - wordL, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, EEquipmentQuality.EPIC.getRarityColor()), false);
                    else if (CurrentString.matches("(\\W)*(rare)")) setCharacterAttributes(wordL, wordR - wordL, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, EEquipmentQuality.RARE.getRarityColor()), false);
                    else if (CurrentString.matches("(\\W)*(uncommon)")) setCharacterAttributes(wordL, wordR - wordL, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, EEquipmentQuality.UNCOMMON.getRarityColor()), false);
                    else if (CurrentString.matches("(\\W)*(common)")) setCharacterAttributes(wordL, wordR - wordL, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, EEquipmentQuality.COMMON.getRarityColor()), false);
                    else if (CurrentString.matches("\\+\\d+")) setCharacterAttributes(wordL, wordR - wordL, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, PlusColor), false);
                    else if (CurrentString.matches("-\\d+")) setCharacterAttributes(wordL, wordR - wordL, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, MinusColor), false);
                    else if (CurrentString.matches("^\\$\\d+")) setCharacterAttributes(wordL, wordR - wordL, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, new Color(255, 162, 0)), false);
                    else setCharacterAttributes(wordL, wordR - wordL, cont.addAttribute(cont.getEmptySet(), StyleConstants.Foreground, BaseTextColor), false);
                    wordL = wordR;
                }
                wordR++;
            }
        }
    }
}
