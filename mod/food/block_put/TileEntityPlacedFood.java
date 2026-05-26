package mod.food.block_put;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityPlacedFood extends TileEntity {

    private ItemStack storedFood;

    @SideOnly(Side.CLIENT)
    private boolean clientRenderRefreshRequested;

    public ItemStack getStoredFood() {
        return storedFood;
    }

    public void setStoredFood(ItemStack storedFood) {
        this.storedFood = storedFood;
        markDirty();

        if (worldObj != null) {
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
            worldObj.func_147479_m(xCoord, yCoord, zCoord);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);

        if (storedFood != null) {
            NBTTagCompound foodTag = new NBTTagCompound();
            storedFood.writeToNBT(foodTag);
            nbt.setTag("StoredFood", foodTag);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);

        if (nbt.hasKey("StoredFood")) {
            NBTTagCompound foodTag = nbt.getCompoundTag("StoredFood");
            storedFood = ItemStack.loadItemStackFromNBT(foodTag);
        } else {
            storedFood = null;
        }
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound nbt = new NBTTagCompound();
        writeToNBT(nbt);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, nbt);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());

        if (worldObj != null) {
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
            worldObj.func_147479_m(xCoord, yCoord, zCoord);
        }
        clientRenderRefreshRequested = false;
    }

    @Override
    public void updateEntity() {
        if (worldObj != null && worldObj.isRemote && !clientRenderRefreshRequested && storedFood != null) {
            worldObj.func_147479_m(xCoord, yCoord, zCoord);
            clientRenderRefreshRequested = true;
        }
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(
                xCoord,
                yCoord,
                zCoord,
                xCoord + 1,
                yCoord + 1,
                zCoord + 1
        );
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        return 64.0D * 64.0D;
    }
}
