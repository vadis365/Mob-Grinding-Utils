package mob_grinding_utils.datagen;

import com.google.common.collect.ImmutableSet;
import mob_grinding_utils.MGUBlockReg;
import mob_grinding_utils.ModBlocks;
import mob_grinding_utils.ModItems;
import mob_grinding_utils.Reference;
import mob_grinding_utils.blocks.*;
import mob_grinding_utils.client.render.StackSawItemRenderer;
import mob_grinding_utils.client.render.StackTankItemRenderer;
import mob_grinding_utils.client.render.StackXPSolidifierRenderer;
import mob_grinding_utils.util.RL;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.renderer.item.SpecialModelWrapper;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.data.DataGenerator;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nonnull;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class MGUBlocksAndItems extends ModelProvider {
    public MGUBlocksAndItems(DataGenerator gen) {
        super(gen.getPackOutput(), Reference.MOD_ID);
    }

    @Override
    protected void registerModels(@Nonnull BlockModelGenerators blocks, @Nonnull ItemModelGenerators items) {
        simpleBlock(blocks, ModBlocks.ABSORPTION_HOPPER, "absorption_hopper");
        simpleBlock(blocks, ModBlocks.DELIGHTFUL_DIRT, "delightful_dirt");
        simpleBlock(blocks, ModBlocks.DREADFUL_DIRT, "dreadful_dirt");
        simpleBlock(blocks, ModBlocks.DARK_OAK_STONE, "dark_oak_stone");
        simpleBlock(blocks, ModBlocks.SOLID_XP_BLOCK, "solid_xp_block");

        blocks.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.DRAGON_MUFFLER.getBlock())
                .with(PropertyDispatch.initial(BlockDragonMuffler.MODE)
                        .select(false, existingModel("dragon_muffler"))
                        .select(true, existingModel("dragon_muffler_boss_bar"))));

        blocks.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.WITHER_MUFFLER.getBlock())
                .with(PropertyDispatch.initial(BlockWitherMuffler.MODE)
                        .select(false, existingModel("wither_muffler"))
                        .select(true, existingModel("wither_muffler_boss_bar"))));

        blocks.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.SPIKES.getBlock())
                .with(PropertyDispatch.initial(BlockSpikes.FACING)
                .select(Direction.UP, existingModel("spikes"))
                .select(Direction.DOWN, existingModel("spikes").with(BlockModelGenerators.X_ROT_180))
                .select(Direction.NORTH, existingModel("spikes").with(BlockModelGenerators.X_ROT_90))
                .select(Direction.SOUTH, existingModel("spikes").with(BlockModelGenerators.X_ROT_270))
                .select(Direction.WEST, existingModel("spikes").with(BlockModelGenerators.X_ROT_270).with(BlockModelGenerators.Y_ROT_90))
                .select(Direction.EAST, existingModel("spikes").with(BlockModelGenerators.X_ROT_90).with(BlockModelGenerators.Y_ROT_90))));

        simpleBlock(blocks, ModBlocks.FLUID_XP_BLOCK, "fluid_xp");

        entityBlock(blocks, ModBlocks.TANK);
        entityBlock(blocks, ModBlocks.TANK_SINK);
        entityBlock(blocks, ModBlocks.JUMBO_TANK);

        blocks.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.XPSOLIDIFIER.getBlock())
                .with(PropertyDispatch.initial(BlockXPSolidifier.FACING).generate(dir -> existingModel("blank"))));

        generateItems(blocks, items);
    }

    private void generateItems(@Nonnull BlockModelGenerators blocks, @Nonnull ItemModelGenerators items) {
        simpleItem(items, ModItems.ABSORPTION_DOWNGRADE);
        simpleItem(items, ModItems.ABSORPTION_UPGRADE);
        simpleItem(items, ModItems.FAN_UPGRADE_HEIGHT);
        simpleItem(items, ModItems.FAN_UPGRADE_SPEED);
        simpleItem(items, ModItems.FAN_DOWNGRADE_SLOW);
        simpleItem(items, ModItems.FAN_UPGRADE_WIDTH);
        simpleItem(items, ModItems.SPAWNER_UPGRADE_HEIGHT);
        simpleItem(items, ModItems.SPAWNER_UPGRADE_WIDTH);
        simpleItem(items, ModItems.SAW_UPGRADE_ARTHROPOD);
        simpleItem(items, ModItems.SAW_UPGRADE_BEHEADING);
        simpleItem(items, ModItems.SAW_UPGRADE_FIRE);
        simpleItem(items, ModItems.SAW_UPGRADE_LOOTING);
        simpleItem(items, ModItems.SAW_UPGRADE_SHARPNESS);
        simpleItem(items, ModItems.SAW_UPGRADE_SMITE);
        simpleItem(items, ModItems.MOB_SWAB);
        simpleItem(items, ModItems.MOB_SWAB_USED);
        simpleItem(items, ModItems.FLUID_XP_BUCKET);
        simpleItem(items, ModItems.GM_CHICKEN_FEED);
        simpleItem(items, ModItems.GM_CHICKEN_FEED_CURSED);
        simpleItem(items, ModItems.NUTRITIOUS_CHICKEN_FEED);
        simpleItem(items, ModItems.NULL_SWORD);
        simpleItem(items, ModItems.ROTTEN_EGG);
        simpleItem(items, ModItems.GOLDEN_EGG);
        simpleItem(items, ModItems.SOLID_XP_MOULD_BLANK);
        simpleItem(items, ModItems.SOLID_XP_MOULD_BABY);
        simpleItem(items, ModItems.SOLID_XP_BABY);
        simpleItem(items, ModItems.XP_SOLIDIFIER_UPGRADE);
        simpleItem(items, ModItems.MONOCLE);

        blocks.itemModelOutput.accept(ModBlocks.SAW.getItem(),
                new SpecialModelWrapper.Unbaked(RL.mgu("item/saw"), Optional.empty(), new StackSawItemRenderer.UnbakedCodec()));

        blocks.itemModelOutput.accept(ModBlocks.TANK.getItem(),
                new SpecialModelWrapper.Unbaked(RL.mgu("item/tank"), Optional.empty(), new StackTankItemRenderer.UnbakedCodec()));

        blocks.itemModelOutput.accept(ModBlocks.JUMBO_TANK.getItem(),
                new SpecialModelWrapper.Unbaked(RL.mgu("item/jumbo_tank"), Optional.empty(), new StackTankItemRenderer.UnbakedCodec()));

        blocks.itemModelOutput.accept(ModBlocks.TANK_SINK.getItem(),
                new SpecialModelWrapper.Unbaked(RL.mgu("item/tank_sink"), Optional.empty(), new StackTankItemRenderer.UnbakedCodec()));

        blocks.itemModelOutput.accept(ModBlocks.XPSOLIDIFIER.getItem(),
                new SpecialModelWrapper.Unbaked(RL.mgu("item/xpsolidifier"), Optional.empty(), new StackXPSolidifierRenderer.UnbakedCodec()));

        existingBlockItem(blocks, ModBlocks.ABSORPTION_HOPPER, RL.mgu("item/absorption_hopper"));
        existingBlockItem(blocks, ModBlocks.XP_TAP, RL.mgu("item/xp_tap"));

        blocks.registerSimpleTintedItemModel(ModBlocks.DREADFUL_DIRT.getBlock(), ModelLocationUtils.getModelLocation(ModBlocks.DREADFUL_DIRT.getBlock()), ItemModelUtils.constantTint(BlockDreadfulDirt.TINTCOLOR));
        blocks.registerSimpleTintedItemModel(ModBlocks.DELIGHTFUL_DIRT.getBlock(), ModelLocationUtils.getModelLocation(ModBlocks.DELIGHTFUL_DIRT.getBlock()), ItemModelUtils.constantTint(BlockDelightfulDirt.TINTCOLOR));
    }

    private void existingBlockItem(BlockModelGenerators blocks, MGUBlockReg<?,?,?> blockItem, Identifier identifier) {
        blocks.itemModelOutput.accept(blockItem.getItem(),
                ItemModelUtils.plainModel(identifier));
    }

    private void simpleItem(ItemModelGenerators items, Supplier<? extends Item> itemSupplier) {
        items.generateFlatItem(itemSupplier.get(), ModelTemplates.FLAT_ITEM);
    }

    private void entityBlock(BlockModelGenerators blocks, Supplier<? extends Block> blockSupplier) {
        blocks.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(blockSupplier.get(), existingModel("blank")));
    }

    private static void simpleBlock(BlockModelGenerators blocks, Supplier<? extends Block> blockSupplier, String modelName) {
        blocks.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(blockSupplier.get(), existingModel(modelName)));
    }

    @Nonnull
    private static MultiVariant existingModel(String modelName) {
        return BlockModelGenerators.plainVariant(RL.mgu("block/" + modelName));
    }

    @Nonnull
    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        Set<Block> ignoreList = ImmutableSet.of(
                ModBlocks.FAN.get(),
                ModBlocks.SAW.get(),
                ModBlocks.XP_TAP.get(),
                ModBlocks.ENDER_INHIBITOR_ON.get(),
                ModBlocks.ENDER_INHIBITOR_OFF.get(),
                ModBlocks.ENTITY_CONVEYOR.get(),
                ModBlocks.TINTED_GLASS.get(),
                ModBlocks.ENTITY_SPAWNER.get()
        );

        return super.getKnownBlocks()
                .filter(block -> !ignoreList.contains(block.value()));
    }

/*    @Nonnull
    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return Stream.empty();
    }*/
}
