package eu.midnightdust.blur.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
//? if > 1.21.5 {
import net.minecraft.client.renderer.state.gui.GuiRenderState;
//?}

@Mixin(GuiGraphicsExtractor.class)
public interface GuiRenderStateGetter {
    //? if > 1.21.5 {
    @Accessor @Final
    GuiRenderState getGuiRenderState();
    //?}
}
