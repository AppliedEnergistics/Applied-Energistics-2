package appeng.menu;

import net.minecraft.world.inventory.Slot;

/**
 * Used to group {@link net.minecraft.world.inventory.Slot slots} in a menu into specific semantics, which are then
 * positioned on the screen from a {@link appeng.client.gui.style.ScreenStyle}.
 *
 * @param playerSide Indicates whether a slot is considered to be part of the items that a player carries.
 * @param section    The Vanilla slot section that slots with this semantic are assigned to. Vanilla screens group slots
 *                   by section for keyboard navigation and narration.
 * @see SlotSemantics For a registry of slot semantics.
 */
public record SlotSemantic(String id, boolean playerSide, int quickMovePriority, Slot.Section section) {
    public SlotSemantic(String id, boolean playerSide, int quickMovePriority) {
        this(id, playerSide, quickMovePriority, Slot.Section.CONTAINER);
    }
}
