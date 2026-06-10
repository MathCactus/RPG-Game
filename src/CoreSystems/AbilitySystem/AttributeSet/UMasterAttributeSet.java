/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.AttributeSet;

import CoreSystems.AbilitySystem.Implementation.IAttributeSetCallable;
import CoreSystems.AbilitySystem.Utils.FScalableFloat;
import CoreUtils.UDataContainer;
import CoreUtils.ULogger;
import org.apache.log4j.Logger;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Holds default attributes like Health/Armor Etc...
 */
public abstract class UMasterAttributeSet implements Serializable {
    /**
     * Attribute set logger
     */
    protected static  Logger                          log        = ULogger.getLogger(UMasterAttributeSet.class, "html");
    /**
     * Holds all the attributes within this set
     */
    private final     HashMap<String, FScalableFloat> Attributes = new HashMap<>();
    /**
     * Callback object to invoke when an attribute has changed
     */
    private transient IAttributeSetCallable           callable;

    /**
     * Initialize this attribute set
     */
    private UMasterAttributeSet() {
        MakeModifiers();
    }

    /**
     * Function used to define the attributes on children classes
     */
    protected abstract void MakeModifiers();

    /**
     * Initialize this attribute set
     *
     * @param callable the caller
     *
     * @see IAttributeSetCallable
     */
    public UMasterAttributeSet(IAttributeSetCallable callable) {
        this.callable = callable;
        MakeModifiers();
    }

    /**
     * Loads an attribute set from a file
     *
     * @param FilePath the attribute set path
     *
     * @return The list of all attributes within the file
     */
    public static ArrayList<FScalableFloat> LoadFromAttrFile(String FilePath) {
        File                      F               = new File(FilePath);
        ArrayList<FScalableFloat> AttributesFound = new ArrayList<>();

        if (F.getName().endsWith(".attr")) {
            if (!F.exists()) {
                System.err.printf("Failed to load Attributes from [%s]. Doesn't exist!\n", FilePath);
            } else {

                try {
                    BufferedReader reader = new BufferedReader(new FileReader(FilePath));
                    String         line   = reader.readLine();
                    while (line != null) {
                        try {
                            AttributesFound.add(new FScalableFloat(Float.parseFloat(line.split("->")[1]), line.split("->")[0].replace(" ", "")));
                        } catch (NumberFormatException e) {
                            System.err.println(e.getMessage());
                        }
                        line = reader.readLine();
                    }
                    reader.close();
                } catch (Exception e) {
                    System.err.printf("failed to read attribute in file [%s]\nTrace: [%S]\n", FilePath, e.getMessage());
                }
            }
        } else {
            System.err.printf("Invalid File! Expected [.attr] but got [%s]\n", FilePath);
        }
        return AttributesFound;
    }

    public void setCallable(IAttributeSetCallable callable) {
        this.callable = callable;
    }

    /**
     * Add attributes dynamically after this object has been instantiated
     *
     * @param Attribute The attribute to be added
     */
    public final void AddDynamicAttribute(FScalableFloat Attribute) {
        Attributes.put(Attribute.getName(), Attribute);
    }

    /**
     * Change an attribute within this set
     * <p>
     * If the attribute exists it will update the values with the new attribute
     *
     * @param NewAttribute the attribute to be changed
     */
    public final void ChangeAttribute(FScalableFloat NewAttribute) {
        FScalableFloat AttributeAffected = GetAttribute(NewAttribute.getName());
        if (AttributeAffected.IsValid()) {
            OnAttributeChanged(NewAttribute, AttributeAffected);
            Attributes.put(NewAttribute.getName(), NewAttribute);
            if (NewAttribute.getCurrentValue() != AttributeAffected.getCurrentValue()) {
                if (callable != null) {
                    callable.OnAttributeChanged(new FScalableFloat(NewAttribute), new FScalableFloat(AttributeAffected));
                }
            }
        }
        //        for (Map.Entry<String, FScalableFloat> Set : Attributes.entrySet()) {
        //            if (NewAttribute.getName().equals(Set.getKey())) {
        //                if (NewAttribute.getCurrentValue() != Set.getValue().getCurrentValue()) {
        //                    OnAttributeChanged(NewAttribute, Set.getValue());
        //                    if (callable != null) {
        //                        callable.OnAttributeChanged(new FScalableFloat(NewAttribute), new FScalableFloat(Set.getValue()));
        //                    }
        //                }
        //                Attributes.put(NewAttribute.getName(), NewAttribute);
        //                break;
        //            }
        //        }
    }

    //    public void SaveAttributes(){
    //        File F
    //    }

    /**
     * returns a copy of an attribute
     *
     * @param Attr The attribute to seek
     *
     * @return A copy of the attribute
     */
    public final FScalableFloat GetAttribute(String Attr) {
        //return a copy not a reference
        return new FScalableFloat(Attributes.get(Attr));
    }

    /**
     * Called when an attribute has changed
     *
     * @param NewAttribute the new attribute value
     * @param OldAttribute the attribute that was replaced
     */
    public abstract void OnAttributeChanged(FScalableFloat NewAttribute,
                                            FScalableFloat OldAttribute);

    /**
     * get all the attributes
     *
     * @return the attributes within this set
     */
    public HashMap<String, FScalableFloat> GetAttributes() {
        return Attributes;
    }

    @Override
    public String toString() {

        String finalresult = "UMasterAttributeSet{\n";

        for (Map.Entry<String, FScalableFloat> attr : Attributes.entrySet()) {
            finalresult += String.format("\t%s->%s\n", attr.getKey(), attr.getValue());
        }
        finalresult += "}";

        return finalresult;

        /*return "UMasterAttributeSet{" +
                "Attributes=" + Attributes +
                '}';*/
    }

    /**
     * Get all attributes data as a string
     *
     * @param Full        tells if the data should be complete
     * @param FilterEmpty tells if 0 based values should be ignored
     *
     * @return the string of all attributes data
     */
    public String GetAttributesData(boolean Full,
                                    boolean FilterEmpty) {
        StringBuilder FinalResult = new StringBuilder("Stats:\n\n");

        TreeMap<String, FScalableFloat> AttributesSorted = new TreeMap<>(Attributes);
        if (Full) {
            for (Map.Entry<String, FScalableFloat> attr : AttributesSorted.entrySet()) {
                String Extra     = "";
                float  baseValue = attr.getValue().getBaseValue();
                float  bonus     = attr.getValue().getBonus();
                if (attr.getKey().equals(UDataContainer.ATTRIBUTE_CriticalRating)) {
                    baseValue *= 100;
                    bonus *= 100;
                    Extra = "%";
                } else if (attr.getKey().equals(UDataContainer.ATTRIBUTE_CriticalDamage)) Extra = "x";
                if (FilterEmpty) {
                    if (attr.getValue().getCurrentValue() != 0) {
                        FinalResult.append(String.format(" %-12s= %-7s %+.0f\n", attr.getKey(), String.format("%.0f%s", baseValue, Extra), bonus));
                    }
                } else FinalResult.append(String.format(" %-12s= %-7s %+.0f\n", attr.getKey(), String.format("%.0f%s", baseValue, Extra), bonus));
            }
        } else {
            for (Map.Entry<String, FScalableFloat> attr : AttributesSorted.entrySet()) {
                if (FilterEmpty) {
                    if (attr.getValue().getCurrentValue() != 0) FinalResult.append(String.format("    %s->%.0f\n", attr.getKey(), attr.getValue().getCurrentValue()));
                } else FinalResult.append(String.format("    %s->%.0f\n", attr.getKey(), attr.getValue().getCurrentValue()));
            }
        }

        //        System.out.println(FinalResult.toString());

        return FinalResult.toString();
    }
}
