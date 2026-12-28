package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.*;
import com.misterd.vpu.block.custom.PostBlock;
import com.misterd.vpu.block.custom.RopeBlock;
import com.misterd.vpu.item.VPUItems;
import com.misterd.vpu.util.SconceMount;
import com.misterd.vpu.util.VPUBlockStateProperties;
import com.misterd.vpu.util.VerticalSlabType;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.core.Direction;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.blockstates.Condition;
import net.minecraft.data.models.blockstates.MultiPartGenerator;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplate;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.data.models.model.TexturedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class VPUModelProvider extends FabricModelProvider {
    private static final ModelTemplate VERTICAL_SLAB_TEMPLATE = new ModelTemplate(
            Optional.of(Vanillaplusutils.id("block/vertical_slab")),
            Optional.empty(),
            TextureSlot.BOTTOM, TextureSlot.TOP, TextureSlot.SIDE
    );

    private static final ModelTemplate POST_TEMPLATE = new ModelTemplate(
            Optional.of(Vanillaplusutils.id("block/post")),
            Optional.empty(),
            TextureSlot.BOTTOM, TextureSlot.TOP, TextureSlot.SIDE
    );

    private static final TextureSlot SCONCE_IRON = TextureSlot.create("iron");
    private static final TextureSlot SCONCE_RIVET = TextureSlot.create("rivet");

    private static final Map<Block, TextureMapping> VERTICAL_SLAB_TEXTURES = Map.of(
            Blocks.SANDSTONE, textures("sandstone", "sandstone_top", "sandstone_bottom"),
            Blocks.RED_SANDSTONE, textures("red_sandstone", "red_sandstone_top", "red_sandstone_bottom"),
            Blocks.CUT_SANDSTONE, textures("cut_sandstone", "sandstone_top", "sandstone_top"),
            Blocks.CUT_RED_SANDSTONE, textures("cut_red_sandstone", "red_sandstone_top", "red_sandstone_top"),
            Blocks.SMOOTH_SANDSTONE, textures("sandstone_top", "sandstone_top", "sandstone_top"),
            Blocks.SMOOTH_RED_SANDSTONE, textures("red_sandstone_top", "red_sandstone_top", "red_sandstone_top"),
            Blocks.QUARTZ_BLOCK, textures("quartz_block_side", "quartz_block_top", "quartz_block_top"),
            Blocks.SMOOTH_QUARTZ, textures("quartz_block_bottom", "quartz_block_bottom", "quartz_block_bottom"),
            Blocks.BLACKSTONE, textures("blackstone", "blackstone_top", "blackstone_top")
    );

    public VPUModelProvider(FabricDataOutput output) {
        super(output);
    }

    private static TextureMapping textures(String side, String top, String bottom) {
        return new TextureMapping()
                .put(TextureSlot.SIDE, ResourceLocation.withDefaultNamespace("block/" + side))
                .put(TextureSlot.TOP, ResourceLocation.withDefaultNamespace("block/" + top))
                .put(TextureSlot.BOTTOM, ResourceLocation.withDefaultNamespace("block/" + bottom));
    }

    private static Variant variant(ResourceLocation model) {
        return Variant.variant().with(VariantProperties.MODEL, model);
    }

    private static Variant variant(ResourceLocation model, VariantProperties.Rotation rotation) {
        return variant(model).with(VariantProperties.Y_ROT, rotation);
    }

    private static Variant horizontalVariant(ResourceLocation model, Direction facing) {
        return switch (facing) {
            case EAST -> variant(model, VariantProperties.Rotation.R90);
            case SOUTH -> variant(model, VariantProperties.Rotation.R180);
            case WEST -> variant(model, VariantProperties.Rotation.R270);
            default -> variant(model);
        };
    }

    private static Variant barrelVariant(ResourceLocation model, Direction facing) {
        Variant variant = variant(model);
        if (facing == Direction.UP) return variant;
        if (facing == Direction.DOWN) return variant.with(VariantProperties.X_ROT, VariantProperties.Rotation.R180);

        variant.with(VariantProperties.X_ROT, VariantProperties.Rotation.R90);
        return switch (facing) {
            case EAST -> variant.with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90);
            case SOUTH -> variant.with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180);
            case WEST -> variant.with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270);
            default -> variant;
        };
    }

    private void createVerticalSlab(BlockModelGenerators gen, Block slabBlock, Block fullBlock) {
        TextureMapping mapping = VERTICAL_SLAB_TEXTURES.getOrDefault(fullBlock, TextureMapping.cube(fullBlock));
        ResourceLocation modelId = VERTICAL_SLAB_TEMPLATE.create(slabBlock, mapping, gen.modelOutput);
        gen.blockStateOutput.accept(MultiVariantGenerator.multiVariant(slabBlock)
                .with(PropertyDispatch.property(VPUBlockStateProperties.VERTICAL_SLAB_TYPE)
                        .select(VerticalSlabType.NORTH, variant(modelId))
                        .select(VerticalSlabType.SOUTH, variant(modelId, VariantProperties.Rotation.R180))
                        .select(VerticalSlabType.EAST, variant(modelId, VariantProperties.Rotation.R90))
                        .select(VerticalSlabType.WEST, variant(modelId, VariantProperties.Rotation.R270))
                        .select(VerticalSlabType.DOUBLE, variant(ModelLocationUtils.getModelLocation(fullBlock)))));
        gen.delegateItemModel(slabBlock, modelId);
    }

    private void createPost(BlockModelGenerators gen, Block post, Block fullBlock) {
        TextureMapping mapping = VERTICAL_SLAB_TEXTURES.getOrDefault(fullBlock, TextureMapping.cube(fullBlock));
        ResourceLocation modelId = POST_TEMPLATE.create(post, mapping, gen.modelOutput);
        gen.blockStateOutput.accept(MultiPartGenerator.multiPart(post)
                .with(Condition.condition().term(PostBlock.NORTH_WEST, true), variant(modelId))
                .with(Condition.condition().term(PostBlock.NORTH_EAST, true), postVariant(modelId, VariantProperties.Rotation.R90))
                .with(Condition.condition().term(PostBlock.SOUTH_EAST, true), postVariant(modelId, VariantProperties.Rotation.R180))
                .with(Condition.condition().term(PostBlock.SOUTH_WEST, true), postVariant(modelId, VariantProperties.Rotation.R270)));
        gen.delegateItemModel(post, modelId);
    }

    private static Variant postVariant(ResourceLocation model, VariantProperties.Rotation rotation) {
        return variant(model, rotation).with(VariantProperties.UV_LOCK, true);
    }

    private void createGlassPane(BlockModelGenerators gen, Block pane, Block glass, Block edge) {
        TextureMapping mapping = new TextureMapping()
                .put(TextureSlot.PANE, TextureMapping.getBlockTexture(glass))
                .put(TextureSlot.EDGE, TextureMapping.getBlockTexture(edge, "_top"));
        ResourceLocation post = ModelTemplates.STAINED_GLASS_PANE_POST.create(pane, mapping, gen.modelOutput);
        ResourceLocation side = ModelTemplates.STAINED_GLASS_PANE_SIDE.create(pane, mapping, gen.modelOutput);
        ResourceLocation sideAlt = ModelTemplates.STAINED_GLASS_PANE_SIDE_ALT.create(pane, mapping, gen.modelOutput);
        ResourceLocation noSide = ModelTemplates.STAINED_GLASS_PANE_NOSIDE.create(pane, mapping, gen.modelOutput);
        ResourceLocation noSideAlt = ModelTemplates.STAINED_GLASS_PANE_NOSIDE_ALT.create(pane, mapping, gen.modelOutput);
        gen.blockStateOutput.accept(MultiPartGenerator.multiPart(pane)
                .with(variant(post))
                .with(Condition.condition().term(BlockStateProperties.NORTH, true), variant(side))
                .with(Condition.condition().term(BlockStateProperties.EAST, true), variant(side, VariantProperties.Rotation.R90))
                .with(Condition.condition().term(BlockStateProperties.SOUTH, true), variant(sideAlt))
                .with(Condition.condition().term(BlockStateProperties.WEST, true), variant(sideAlt, VariantProperties.Rotation.R90))
                .with(Condition.condition().term(BlockStateProperties.NORTH, false), variant(noSide))
                .with(Condition.condition().term(BlockStateProperties.EAST, false), variant(noSideAlt))
                .with(Condition.condition().term(BlockStateProperties.SOUTH, false), variant(noSideAlt, VariantProperties.Rotation.R90))
                .with(Condition.condition().term(BlockStateProperties.WEST, false), variant(noSide, VariantProperties.Rotation.R270)));
        ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(pane.asItem()), TextureMapping.layer0(glass), gen.modelOutput);
    }

    private void createWoodWall(BlockModelGenerators gen, Block wall, Block planks) {
        TextureMapping mapping = new TextureMapping().put(TextureSlot.WALL, TextureMapping.getBlockTexture(planks));
        ResourceLocation post = ModelTemplates.WALL_POST.create(wall, mapping, gen.modelOutput);
        ResourceLocation lowSide = ModelTemplates.WALL_LOW_SIDE.create(wall, mapping, gen.modelOutput);
        ResourceLocation tallSide = ModelTemplates.WALL_TALL_SIDE.create(wall, mapping, gen.modelOutput);
        ResourceLocation inventory = ModelTemplates.WALL_INVENTORY.create(wall, mapping, gen.modelOutput);
        gen.blockStateOutput.accept(BlockModelGenerators.createWall(wall, post, lowSide, tallSide));
        gen.delegateItemModel(wall, inventory);
    }

    private void createHopper(BlockModelGenerators gen, Block hopper) {
        ResourceLocation down = ModelLocationUtils.getModelLocation(hopper);
        ResourceLocation side = ModelLocationUtils.getModelLocation(hopper, "_side");
        gen.blockStateOutput.accept(MultiVariantGenerator.multiVariant(hopper)
                .with(PropertyDispatch.property(BlockStateProperties.FACING_HOPPER)
                        .select(Direction.DOWN, variant(down))
                        .select(Direction.NORTH, variant(side))
                        .select(Direction.EAST, variant(side, VariantProperties.Rotation.R90))
                        .select(Direction.SOUTH, variant(side, VariantProperties.Rotation.R180))
                        .select(Direction.WEST, variant(side, VariantProperties.Rotation.R270))));
    }

    private void createChest(BlockModelGenerators gen, Block chest, Block particle) {
        ResourceLocation model = ModelTemplates.PARTICLE_ONLY.create(chest, TextureMapping.particle(particle), gen.modelOutput);
        gen.blockStateOutput.accept(MultiVariantGenerator.multiVariant(chest, variant(model)));
        gen.delegateItemModel(chest, ResourceLocation.withDefaultNamespace("item/chest"));
    }

    private void createBarrel(BlockModelGenerators gen, Block barrel) {
        TextureMapping openTextures = TextureMapping.cubeBottomTop(barrel).put(TextureSlot.TOP, TextureMapping.getBlockTexture(barrel, "_top_open"));
        ResourceLocation closedModel = ModelTemplates.CUBE_BOTTOM_TOP.create(barrel, TextureMapping.cubeBottomTop(barrel), gen.modelOutput);
        ResourceLocation openModel = ModelTemplates.CUBE_BOTTOM_TOP.createWithSuffix(barrel, "_open", openTextures, gen.modelOutput);
        gen.blockStateOutput.accept(MultiVariantGenerator.multiVariant(barrel)
                .with(PropertyDispatch.properties(BlockStateProperties.FACING, BlockStateProperties.OPEN)
                        .generate((facing, open) -> barrelVariant(open ? openModel : closedModel, facing))));
        gen.delegateItemModel(barrel, closedModel);
    }

    private void createCopperSconce(BlockModelGenerators gen, WeatherState state, Block copper) {
        Block sconce = VPUBlocks.COPPER_SCONCES.get(state).asBlock();
        Block waxedSconce = VPUBlocks.WAXED_COPPER_SCONCES.get(state).asBlock();
        TextureMapping mapping = new TextureMapping()
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(copper))
                .put(SCONCE_IRON, TextureMapping.getBlockTexture(copper))
                .put(SCONCE_RIVET, TextureMapping.getBlockTexture(Blocks.ANVIL));

        Map<SconceMount, ResourceLocation> models = new EnumMap<>(SconceMount.class);
        for (SconceMount mount : SconceMount.values()) {
            String suffix = mount == SconceMount.BLOCK ? "" : "_" + mount.getSerializedName();
            ModelTemplate template = new ModelTemplate(Optional.of(Vanillaplusutils.id("block/sconce" + suffix)), Optional.empty(),
                    TextureSlot.PARTICLE, SCONCE_IRON, SCONCE_RIVET);
            models.put(mount, template.createWithSuffix(sconce, suffix, mapping, gen.modelOutput));
        }

        for (Block block : List.of(sconce, waxedSconce)) {
            gen.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block)
                    .with(PropertyDispatch.properties(BlockStateProperties.HORIZONTAL_FACING, VPUBlockStateProperties.SCONCE_MOUNT)
                            .generate((facing, mount) -> horizontalVariant(models.get(mount), facing))));
            gen.delegateItemModel(block, models.get(SconceMount.BLOCK));
        }
    }

    private void createBrazier(BlockModelGenerators gen, Block brazier, ResourceLocation unlit, ResourceLocation lit) {
        gen.blockStateOutput.accept(MultiVariantGenerator.multiVariant(brazier)
                .with(PropertyDispatch.property(BlockStateProperties.LIT)
                        .select(false, variant(unlit))
                        .select(true, variant(lit))));
        gen.delegateItemModel(brazier, unlit);
    }

    private void createCopperBrazier(BlockModelGenerators gen, WeatherState state, Block copper) {
        Block brazier = VPUDecorBlocks.COPPER_BRAZIERS.get(state).asBlock();
        Block waxedBrazier = VPUDecorBlocks.WAXED_COPPER_BRAZIERS.get(state).asBlock();
        TextureMapping mapping = new TextureMapping()
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(copper))
                .put(SCONCE_IRON, TextureMapping.getBlockTexture(copper))
                .put(SCONCE_RIVET, TextureMapping.getBlockTexture(Blocks.ANVIL));
        ModelTemplate unlitTemplate = new ModelTemplate(Optional.of(Vanillaplusutils.id("block/brazier")), Optional.empty(),
                TextureSlot.PARTICLE, SCONCE_IRON, SCONCE_RIVET);
        ModelTemplate litTemplate = new ModelTemplate(Optional.of(Vanillaplusutils.id("block/brazier_lit")), Optional.empty(),
                TextureSlot.PARTICLE, SCONCE_IRON, SCONCE_RIVET);
        ResourceLocation unlit = unlitTemplate.create(brazier, mapping, gen.modelOutput);
        ResourceLocation lit = litTemplate.createWithSuffix(brazier, "_lit", mapping, gen.modelOutput);
        createBrazier(gen, brazier, unlit, lit);
        createBrazier(gen, waxedBrazier, unlit, lit);
    }

    private void createRope(BlockModelGenerators gen, Block rope) {
        ResourceLocation middle = ModelLocationUtils.getModelLocation(rope);
        ResourceLocation end = ModelLocationUtils.getModelLocation(rope, "_end");
        ResourceLocation hook = ModelLocationUtils.getModelLocation(rope, "_hook");
        gen.blockStateOutput.accept(MultiVariantGenerator.multiVariant(rope)
                .with(PropertyDispatch.properties(BlockStateProperties.HORIZONTAL_FACING, RopeBlock.HOOKED, RopeBlock.END)
                        .generate((facing, hooked, last) -> hooked ? horizontalVariant(hook, facing) : variant(last ? end : middle))));
    }

    private void createWallCarpet(BlockModelGenerators gen, Block wallCarpet, Block carpet) {
        ResourceLocation model = ModelLocationUtils.getModelLocation(carpet);
        gen.blockStateOutput.accept(MultiPartGenerator.multiPart(wallCarpet)
                .with(Condition.condition().term(BlockStateProperties.DOWN, true), variant(model))
                .with(Condition.condition().term(BlockStateProperties.SOUTH, true), hangingVariant(model, VariantProperties.Rotation.R0))
                .with(Condition.condition().term(BlockStateProperties.WEST, true), hangingVariant(model, VariantProperties.Rotation.R90))
                .with(Condition.condition().term(BlockStateProperties.NORTH, true), hangingVariant(model, VariantProperties.Rotation.R180))
                .with(Condition.condition().term(BlockStateProperties.EAST, true), hangingVariant(model, VariantProperties.Rotation.R270)));
    }

    private static Variant hangingVariant(ResourceLocation model, VariantProperties.Rotation rotation) {
        return variant(model, rotation).with(VariantProperties.X_ROT, VariantProperties.Rotation.R90);
    }

    private void createUtilityBlocks(BlockModelGenerators gen) {
        createPoweredCube(gen, VPUUtilityBlocks.REDSTONE_COG.asBlock(), "_on");
        createPoweredCube(gen, VPUUtilityBlocks.REDSTONE_CLOCK.asBlock(), "_pulse");

        Block bank = VPUUtilityBlocks.XP_BANK.asBlock();
        ResourceLocation bankModel = ModelLocationUtils.getModelLocation(bank);
        gen.blockStateOutput.accept(MultiVariantGenerator.multiVariant(bank, variant(bankModel)));
        gen.delegateItemModel(bank, bankModel);
    }

    private void createPoweredCube(BlockModelGenerators gen, Block block, String poweredSuffix) {
        TextureMapping poweredTextures = TextureMapping.cube(TextureMapping.getBlockTexture(block, poweredSuffix));
        ResourceLocation unpowered = ModelTemplates.CUBE_ALL.create(block, TextureMapping.cube(block), gen.modelOutput);
        ResourceLocation powered = ModelTemplates.CUBE_ALL.createWithSuffix(block, poweredSuffix, poweredTextures, gen.modelOutput);
        gen.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block)
                .with(PropertyDispatch.property(BlockStateProperties.POWERED)
                        .select(false, variant(unpowered))
                        .select(true, variant(powered))));
        gen.delegateItemModel(block, unpowered);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators gen) {
        createUtilityBlocks(gen);
        gen.createTrivialCube(VPUBlocks.CHARCOAL_BLOCK.asBlock());
        gen.createFurnace(VPUBlocks.KILN.asBlock(), TexturedModel.ORIENTABLE);
        gen.delegateItemModel(VPUBlocks.KILN.asBlock(), ModelLocationUtils.getModelLocation(VPUBlocks.KILN.asBlock()));
        gen.delegateItemModel(VPUBlocks.SCONCE.asBlock(), Vanillaplusutils.id("block/sconce"));
        createCopperSconce(gen, WeatherState.UNAFFECTED, Blocks.COPPER_BLOCK);
        createCopperSconce(gen, WeatherState.EXPOSED, Blocks.EXPOSED_COPPER);
        createCopperSconce(gen, WeatherState.WEATHERED, Blocks.WEATHERED_COPPER);
        createCopperSconce(gen, WeatherState.OXIDIZED, Blocks.OXIDIZED_COPPER);
        createBrazier(gen, VPUDecorBlocks.BRAZIER.asBlock(), Vanillaplusutils.id("block/brazier"), Vanillaplusutils.id("block/brazier_lit"));
        createCopperBrazier(gen, WeatherState.UNAFFECTED, Blocks.COPPER_BLOCK);
        createCopperBrazier(gen, WeatherState.EXPOSED, Blocks.EXPOSED_COPPER);
        createCopperBrazier(gen, WeatherState.WEATHERED, Blocks.WEATHERED_COPPER);
        createCopperBrazier(gen, WeatherState.OXIDIZED, Blocks.OXIDIZED_COPPER);
        createRope(gen, VPUDecorBlocks.ROPE.asBlock());
        createHopper(gen, VPUBlocks.FILTERED_HOPPER.asBlock());
        createHopper(gen, VPUBlocks.FAST_HOPPER.asBlock());
        createChest(gen, VPUBlocks.IRON_CHEST.asBlock(), Blocks.IRON_BLOCK);
        createChest(gen, VPUBlocks.EMERALD_CHEST.asBlock(), Blocks.EMERALD_BLOCK);
        createChest(gen, VPUBlocks.DIAMOND_CHEST.asBlock(), Blocks.DIAMOND_BLOCK);
        createChest(gen, VPUBlocks.NETHERITE_CHEST.asBlock(), Blocks.NETHERITE_BLOCK);
        VPUBlocks.BARRELS.values().forEach(barrel -> createBarrel(gen, barrel.asBlock()));
        VPUBlocks.EFFIGIES.values().forEach(effigy -> gen.delegateItemModel(effigy.asBlock(), ModelLocationUtils.getModelLocation(effigy.asBlock())));
        VPUBlocks.WOOD_VERTICAL_SLABS.forEach((slab, fullBlock) -> createVerticalSlab(gen, slab.asBlock(), fullBlock));
        VPUBlocks.STONE_VERTICAL_SLABS.forEach((slab, fullBlock) -> createVerticalSlab(gen, slab.asBlock(), fullBlock));
        VPUCopperBlocks.VERTICAL_SLABS.forEach(copper -> {
            createVerticalSlab(gen, copper.slab().asBlock(), copper.fullBlock());
            createVerticalSlab(gen, copper.waxedSlab().asBlock(), copper.fullBlock());
        });
        VPUPostBlocks.POSTS.forEach((post, fullBlock) -> createPost(gen, post.asBlock(), fullBlock));
        VPUBlocks.WOOD_WALLS.forEach((wall, planks) -> createWoodWall(gen, wall.asBlock(), planks));
        createGlassPane(gen, VPUGlassBlocks.TINTED_GLASS_PANE.asBlock(), Blocks.TINTED_GLASS, VPUGlassBlocks.TINTED_GLASS_PANE.asBlock());
        VPUCarpetBlocks.WALL_CARPETS.forEach((wallCarpet, carpet) -> createWallCarpet(gen, wallCarpet.asBlock(), carpet));
    }

    @Override
    public void generateItemModels(ItemModelGenerators gen) {
        gen.generateFlatItem(VPUDecorBlocks.ROPE.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUBlocks.FILTERED_HOPPER.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUBlocks.FAST_HOPPER.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.COAL_BITS.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.CHARCOAL_BITS.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.IRON_CHEST_UPGRADE.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.EMERALD_CHEST_UPGRADE.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.DIAMOND_CHEST_UPGRADE.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.NETHERITE_CHEST_UPGRADE.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.OBSIDIAN_BOAT.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.OBSIDIAN_CHEST_BOAT.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.STONE_PAXEL.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.IRON_PAXEL.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.DIAMOND_PAXEL.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.NETHERITE_PAXEL.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.BUILDERS_TROWEL.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.CRAFTING_TABLE_ON_A_STICK.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.EMERALD_PAXEL.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.EMERALD_SWORD.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.EMERALD_PICKAXE.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.EMERALD_AXE.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.EMERALD_SHOVEL.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.EMERALD_HOE.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateArmorTrims((ArmorItem) VPUItems.EMERALD_HELMET.asItem());
        gen.generateArmorTrims((ArmorItem) VPUItems.EMERALD_CHESTPLATE.asItem());
        gen.generateArmorTrims((ArmorItem) VPUItems.EMERALD_LEGGINGS.asItem());
        gen.generateArmorTrims((ArmorItem) VPUItems.EMERALD_BOOTS.asItem());
        gen.generateFlatItem(VPUItems.EMERALD_HORSE_ARMOR.asItem(), ModelTemplates.FLAT_ITEM);
    }
}