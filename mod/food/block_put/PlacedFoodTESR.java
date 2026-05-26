package mod.food.block_put;

import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class PlacedFoodTESR extends TileEntitySpecialRenderer {

    private final RenderItem itemRenderer = new RenderItem();

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (!(tile instanceof TileEntityPlacedFood)) {
            return;
        }

        ItemStack stack = ((TileEntityPlacedFood) tile).getStoredFood();
        if (stack == null || stack.getItem() == null) {
            return;
        }

        EntityItem renderEntity = new EntityItem(tile.getWorldObj(), 0.0D, 0.0D, 0.0D, stack.copy());
        renderEntity.hoverStart = 0.0F;
        renderEntity.age = 0;

        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y + 0.20D, z + 0.5D);
        GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
        GL11.glScalef(0.75F, 0.75F, 0.75F);
        GL11.glDisable(GL11.GL_CULL_FACE);

        RenderItem.renderInFrame = true;
        itemRenderer.doRender(renderEntity, 0.0D, 0.0D, 0.0D, 0.0F, partialTicks);
        RenderItem.renderInFrame = false;

        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }
}
