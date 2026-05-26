package mod.food.block_put;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public class FoodPlacementHandler {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onPlayerRightClickBlock(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        EntityPlayer player = event.entityPlayer;
        if (player == null) {
            return;
        }

        World world = event.world;
        int x = event.x;
        int y = event.y;
        int z = event.z;

        ItemStack heldItem = player.getCurrentEquippedItem();
        if (!FoodPlacementHelper.canPlaceFood(world, x, y, z, heldItem, player.isSneaking())) {
            return;
        }

        if (world.isRemote) {
            return;
        }

        event.useBlock = Event.Result.DENY;
        event.useItem = Event.Result.DENY;
        event.setCanceled(true);

        if (!world.setBlock(x, y + 1, z, PlacedFoodRegistry.BLOCK_PLACED_FOOD, 0, 3)) {
            return;
        }

        TileEntity tile = world.getTileEntity(x, y + 1, z);
        if (!(tile instanceof TileEntityPlacedFood)) {
            TileEntityPlacedFood created = new TileEntityPlacedFood();
            world.setTileEntity(x, y + 1, z, created);
            tile = world.getTileEntity(x, y + 1, z);
            if (!(tile instanceof TileEntityPlacedFood)) {
                world.setBlockToAir(x, y + 1, z);
                return;
            }
        }

        ItemStack singleFood = heldItem.copy();
        singleFood.stackSize = 1;
        ((TileEntityPlacedFood) tile).setStoredFood(singleFood);

        heldItem.stackSize--;
        if (heldItem.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }

        player.inventory.markDirty();
        player.inventoryContainer.detectAndSendChanges();
    }
}
