package mod.food.block_put;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class BlockPlacedFood extends BlockContainer {

    public BlockPlacedFood() {
        super(Material.circuits);
        setBlockName("placedFood");
        setHardness(0.0F);
        setLightOpacity(0);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return new TileEntityPlacedFood();
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public boolean canCollideCheck(int metadata, boolean hitIfLiquid) {
        return true;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }

        ItemStack held = player.getCurrentEquippedItem();
        if (held != null) {
            return false;
        }

        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntityPlacedFood)) {
            return true;
        }

        TileEntityPlacedFood placedFood = (TileEntityPlacedFood) tile;
        ItemStack stored = placedFood.getStoredFood();
        if (stored != null) {
            ItemStack toGive = stored.copy();
            if (!player.inventory.addItemStackToInventory(toGive)) {
                dropBlockAsItem(world, x, y, z, toGive);
            }
        }

        world.setBlockToAir(x, y, z);
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityPlacedFood) {
                ItemStack stored = ((TileEntityPlacedFood) tile).getStoredFood();
                if (stored != null) {
                    dropBlockAsItem(world, x, y, z, stored.copy());
                }
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        super.onNeighborBlockChange(world, x, y, z, neighbor);

        if (world.isAirBlock(x, y - 1, z) && !world.isRemote) {
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister iconRegister) {
        // Invisible block: no icon needed.
    }
}
