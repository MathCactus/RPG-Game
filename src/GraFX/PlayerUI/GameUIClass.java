/**********************************
 * Copyright (c)  @Da Costa David *
 **********************************/
package GraFX.PlayerUI;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Default UI Class
 * <p>
 * This class only holds and manipulates components it does NOT display nor interact with the game UI
 */
public abstract class GameUIClass {
    /**
     * All containers of this list
     */
    private final List<Container> UIContainers = new ArrayList<>();

    public GameUIClass() {

    }

    /**
     * Add a container to the list
     *
     * @param U the new container
     */
    public final void AddContainer(Container U) {
        UIContainers.add(U);
    }

    /**
     * Return all the elements within this class
     *
     * @return all the containers of the UI
     */
    public final ArrayList<Container> ConstructUI() {
        return (ArrayList<Container>) UIContainers;
    }

    /**
     * Force the UI Update
     */
    public final void ForceUpdate() {
        UIContainers.forEach(container -> {
            container.validate();
            container.repaint();
        });
    }

    /**
     * Hide the UI
     */
    public final void HideUI() {
        UIContainers.forEach(container -> {
            container.setVisible(false);
        });
    }

    /**
     * Show the UI
     */
    public final void ShowUI() {
        UIContainers.forEach(container -> {
            container.setVisible(true);
            container.invalidate();
        });
    }

    public void revalidate() {
        UIContainers.forEach(Component::revalidate);
    }
}
