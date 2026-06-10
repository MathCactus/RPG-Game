/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package CoreSystems.AbilitySystem.Tags;

import java.io.Serializable;
import java.util.Objects;

/**
 * A Tag is an object with a friendly name.
 * Allow to other object know that something has
 * happened or its hopping by adding them unique tags
 */
public final class FGameplayTag implements Serializable {
    /**
     * Tag's name
     */
    private final String TagName;

    public FGameplayTag() {
        TagName = null;
    }

    public FGameplayTag(String tagName) {
        TagName = tagName;
    }

    public String getTagName() {
        return TagName;
    }

    public boolean IsValid() {
        return TagName != null;
    }

    //
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FGameplayTag that = (FGameplayTag) o;
        return Objects.equals(TagName, that.TagName);
    }

    @Override
    public String toString() {
        return "FGameplayTag{" + "TagName='" + TagName + '\'' + '}';
    }
}
