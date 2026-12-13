package net.takerudavis.butchers_delight_rechopped.common.compat.Jade;

import net.minecraft.world.level.block.AbstractSkullBlock;
import net.takerudavis.butchers_delight_rechopped.block.AbstractCarcassBlock;
import net.takerudavis.butchers_delight_rechopped.block.HookBlock;
import net.takerudavis.butchers_delight_rechopped.block.RoasterBlock;
import net.takerudavis.butchers_delight_rechopped.block.TanningRackBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class RechoppedJadePlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        CarcassInfoProvider provider = new CarcassInfoProvider();
        registration.registerBlockComponent(provider, AbstractCarcassBlock.class);
        registration.registerBlockComponent(provider, AbstractSkullBlock.class);
        registration.registerBlockComponent(provider, HookBlock.class);
        registration.registerBlockComponent(provider, RoasterBlock.class);
        registration.registerBlockComponent(provider, TanningRackBlock.class);
    }

}
