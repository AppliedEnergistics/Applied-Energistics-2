package appeng.menu;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import appeng.util.BootstrapMinecraft;

@BootstrapMinecraft
class LockedSlotSwapTest {
    @ParameterizedTest
    @CsvSource({
            "0, 0",   // locked hotbar slot
            "40, 40", // locked offhand
            "40, 0",  // unrelated hotbar slot
            "0, 40",  // unrelated offhand
            "0, 1"    // unrelated hotbar slot
    })
    void swapRespectsOnlyTheSelectedSlotLock(int locked, int button) {
        var player = mock(Player.class);
        var inventory = new Inventory(player, new EntityEquipment());
        when(player.getInventory()).thenReturn(inventory);
        var menu = new AEBaseMenu(null, 0, inventory, null) {
            {
                lockPlayerInventorySlot(locked);
                createPlayerInventorySlots(inventory);
            }
        };
        inventory.setItem(button, new ItemStack(Items.STICK));
        inventory.setItem(9, new ItemStack(Items.DIRT));

        menu.clicked(9, button, ContainerInput.SWAP, player);

        assertSame(locked == button ? Items.STICK : Items.DIRT, inventory.getItem(button).getItem());
        assertSame(locked == button ? Items.DIRT : Items.STICK, inventory.getItem(9).getItem());
    }
}
