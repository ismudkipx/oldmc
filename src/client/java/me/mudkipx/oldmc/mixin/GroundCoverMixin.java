package me.mudkipx.oldmc.mixin;

import me.mudkipx.oldmc.config.OldMCOptions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusFlowerBlock;
import net.minecraft.world.level.block.FireflyBushBlock;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.LeafLitterBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.ShortDryGrassBlock;
import net.minecraft.world.level.block.TallDryGrassBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({FlowerBedBlock.class, LeafLitterBlock.class, BushBlock.class, FireflyBushBlock.class, ShortDryGrassBlock.class,
        TallDryGrassBlock.class, CactusFlowerBlock.class})
abstract class GroundCoverMixin extends VegetationBlock {
    protected GroundCoverMixin(Properties properties) {
        super(properties);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return oldmc$isHidden(state) ? RenderShape.INVISIBLE : super.getRenderShape(state);
    }

    @Unique
    private static boolean oldmc$isHidden(BlockState state) {
        if (state.is(Blocks.BUSH) || state.is(Blocks.FIREFLY_BUSH)) {
            return OldMCOptions.HIDE_BUSHES.enabled();
        }
        if (state.is(Blocks.SHORT_DRY_GRASS) || state.is(Blocks.TALL_DRY_GRASS)) {
            return OldMCOptions.HIDE_DRY_GRASS.enabled();
        }
        if (state.is(Blocks.CACTUS_FLOWER)) return OldMCOptions.HIDE_CACTUS_FLOWERS.enabled();
        if (state.is(Blocks.LEAF_LITTER)) return OldMCOptions.HIDE_LEAF_LITTER.enabled();
        return OldMCOptions.flowerBedMode().hides(state.getBlock());
    }
}
