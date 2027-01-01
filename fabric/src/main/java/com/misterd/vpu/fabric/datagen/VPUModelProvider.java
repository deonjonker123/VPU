package com.misterd.vpu.fabric.datagen;

import com.misterd.vpu.Vanillaplusutils;
import com.misterd.vpu.block.*;
import com.misterd.vpu.block.custom.PostBlock;
import com.misterd.vpu.block.custom.RopeBlock;
import com.misterd.vpu.item.VPUArmorMaterials;
import com.misterd.vpu.item.VPUItems;
import com.misterd.vpu.util.SconceMount;
import com.misterd.vpu.util.VPUBlockStateProperties;
import com.misterd.vpu.util.VerticalSlabType;
import com.mojang.math.Transformation;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.client.renderer.blockentity.ShulkerBoxRenderer;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.special.ShulkerBoxSpecialRenderer;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.joml.Matrix4f;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static net.minecraft.client.data.models.BlockModelGenerators.*;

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

    private static final float REINFORCEMENT_SCALE = 1.0075F;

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

    public VPUModelProvider(FabricPackOutput output) {
        super(output);
    }

    private static TextureMapping textures(String side, String top, String bottom) {
        return new TextureMapping()
                .put(TextureSlot.SIDE, blockTexture(side))
                .put(TextureSlot.TOP, blockTexture(top))
                .put(TextureSlot.BOTTOM, blockTexture(bottom));
    }

    private static Material blockTexture(String name) {
        return new Material(Identifier.withDefaultNamespace("block/" + name));
    }

    private static MultiVariant horizontalVariant(Identifier model, Direction facing) {
        return plainVariant(model).with(switch (facing) {
            case EAST -> Y_ROT_90;
            case SOUTH -> Y_ROT_180;
            case WEST -> Y_ROT_270;
            default -> NOP;
        });
    }

    private void createVerticalSlab(BlockModelGenerators gen, Block slabBlock, Block fullBlock) {
        TextureMapping mapping = VERTICAL_SLAB_TEXTURES.getOrDefault(fullBlock, TextureMapping.cube(fullBlock));
        Identifier modelId = VERTICAL_SLAB_TEMPLATE.create(slabBlock, mapping, gen.modelOutput);
        gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(slabBlock)
                .with(PropertyDispatch.initial(VPUBlockStateProperties.VERTICAL_SLAB_TYPE)
                        .select(VerticalSlabType.NORTH, plainVariant(modelId))
                        .select(VerticalSlabType.SOUTH, plainVariant(modelId).with(Y_ROT_180))
                        .select(VerticalSlabType.EAST, plainVariant(modelId).with(Y_ROT_90))
                        .select(VerticalSlabType.WEST, plainVariant(modelId).with(Y_ROT_270))
                        .select(VerticalSlabType.DOUBLE, plainVariant(ModelLocationUtils.getModelLocation(fullBlock)))));
        gen.registerSimpleItemModel(slabBlock, modelId);
    }

    private void createPost(BlockModelGenerators gen, Block post, Block fullBlock) {
        TextureMapping mapping = VERTICAL_SLAB_TEXTURES.getOrDefault(fullBlock, TextureMapping.cube(fullBlock));
        Identifier modelId = POST_TEMPLATE.create(post, mapping, gen.modelOutput);
        gen.blockStateOutput.accept(MultiPartGenerator.multiPart(post)
                .with(condition().term(PostBlock.NORTH_WEST, true), plainVariant(modelId))
                .with(condition().term(PostBlock.NORTH_EAST, true), postVariant(modelId, Y_ROT_90))
                .with(condition().term(PostBlock.SOUTH_EAST, true), postVariant(modelId, Y_ROT_180))
                .with(condition().term(PostBlock.SOUTH_WEST, true), postVariant(modelId, Y_ROT_270)));
        gen.registerSimpleItemModel(post, modelId);
    }

    private static MultiVariant postVariant(Identifier model, VariantMutator rotation) {
        return plainVariant(model).with(rotation).with(UV_LOCK);
    }

    private void createGlassPane(BlockModelGenerators gen, Block pane, Block glass) {
        TextureMapping mapping = TextureMapping.pane(glass, pane).forceAllTranslucent();
        Identifier post = ModelTemplates.STAINED_GLASS_PANE_POST.create(pane, mapping, gen.modelOutput);
        Identifier side = ModelTemplates.STAINED_GLASS_PANE_SIDE.create(pane, mapping, gen.modelOutput);
        Identifier sideAlt = ModelTemplates.STAINED_GLASS_PANE_SIDE_ALT.create(pane, mapping, gen.modelOutput);
        Identifier noSide = ModelTemplates.STAINED_GLASS_PANE_NOSIDE.create(pane, mapping, gen.modelOutput);
        Identifier noSideAlt = ModelTemplates.STAINED_GLASS_PANE_NOSIDE_ALT.create(pane, mapping, gen.modelOutput);
        gen.blockStateOutput.accept(MultiPartGenerator.multiPart(pane)
                .with(plainVariant(post))
                .with(condition().term(BlockStateProperties.NORTH, true), plainVariant(side))
                .with(condition().term(BlockStateProperties.EAST, true), plainVariant(side).with(Y_ROT_90))
                .with(condition().term(BlockStateProperties.SOUTH, true), plainVariant(sideAlt))
                .with(condition().term(BlockStateProperties.WEST, true), plainVariant(sideAlt).with(Y_ROT_90))
                .with(condition().term(BlockStateProperties.NORTH, false), plainVariant(noSide))
                .with(condition().term(BlockStateProperties.EAST, false), plainVariant(noSideAlt))
                .with(condition().term(BlockStateProperties.SOUTH, false), plainVariant(noSideAlt).with(Y_ROT_90))
                .with(condition().term(BlockStateProperties.WEST, false), plainVariant(noSide).with(Y_ROT_270)));
        Identifier item = ModelTemplates.FLAT_ITEM.create(pane.asItem(), TextureMapping.layer0(glass), gen.modelOutput);
        gen.registerSimpleItemModel(pane, item);
    }

    private void createWoodWall(BlockModelGenerators gen, Block wall, Block planks) {
        TextureMapping mapping = new TextureMapping().put(TextureSlot.WALL, TextureMapping.getBlockTexture(planks));
        Identifier post = ModelTemplates.WALL_POST.create(wall, mapping, gen.modelOutput);
        Identifier lowSide = ModelTemplates.WALL_LOW_SIDE.create(wall, mapping, gen.modelOutput);
        Identifier tallSide = ModelTemplates.WALL_TALL_SIDE.create(wall, mapping, gen.modelOutput);
        Identifier inventory = ModelTemplates.WALL_INVENTORY.create(wall, mapping, gen.modelOutput);
        gen.blockStateOutput.accept(createWall(wall, plainVariant(post), plainVariant(lowSide), plainVariant(tallSide)));
        gen.registerSimpleItemModel(wall, inventory);
    }

    private void createHopper(BlockModelGenerators gen, Block hopper) {
        Identifier down = ModelLocationUtils.getModelLocation(hopper);
        Identifier side = ModelLocationUtils.getModelLocation(hopper, "_side");
        gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(hopper)
                .with(PropertyDispatch.initial(BlockStateProperties.FACING_HOPPER)
                        .select(Direction.DOWN, plainVariant(down))
                        .select(Direction.NORTH, plainVariant(side))
                        .select(Direction.EAST, plainVariant(side).with(Y_ROT_90))
                        .select(Direction.SOUTH, plainVariant(side).with(Y_ROT_180))
                        .select(Direction.WEST, plainVariant(side).with(Y_ROT_270))));
    }

    private void createCopperSconce(BlockModelGenerators gen, WeatherState state, Block copper) {
        Block sconce = VPUBlocks.COPPER_SCONCES.get(state).asBlock();
        Block waxedSconce = VPUBlocks.WAXED_COPPER_SCONCES.get(state).asBlock();
        TextureMapping mapping = new TextureMapping()
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(copper))
                .put(SCONCE_IRON, TextureMapping.getBlockTexture(copper))
                .put(SCONCE_RIVET, TextureMapping.getBlockTexture(Blocks.ANVIL));

        Map<SconceMount, Identifier> models = new EnumMap<>(SconceMount.class);
        for (SconceMount mount : SconceMount.values()) {
            String suffix = mount == SconceMount.BLOCK ? "" : "_" + mount.getSerializedName();
            ModelTemplate template = new ModelTemplate(Optional.of(Vanillaplusutils.id("block/sconce" + suffix)), Optional.empty(),
                    TextureSlot.PARTICLE, SCONCE_IRON, SCONCE_RIVET);
            models.put(mount, template.createWithSuffix(sconce, suffix, mapping, gen.modelOutput));
        }

        for (Block block : List.of(sconce, waxedSconce)) {
            gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
                    .with(PropertyDispatch.initial(BlockStateProperties.HORIZONTAL_FACING, VPUBlockStateProperties.SCONCE_MOUNT)
                            .generate((facing, mount) -> horizontalVariant(models.get(mount), facing))));
            gen.registerSimpleItemModel(block, models.get(SconceMount.BLOCK));
        }
    }

    private void createBrazier(BlockModelGenerators gen, Block brazier, Identifier unlit, Identifier lit) {
        gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(brazier)
                .with(PropertyDispatch.initial(BlockStateProperties.LIT)
                        .select(false, plainVariant(unlit))
                        .select(true, plainVariant(lit))));
        gen.registerSimpleItemModel(brazier, unlit);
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
        Identifier unlit = unlitTemplate.create(brazier, mapping, gen.modelOutput);
        Identifier lit = litTemplate.createWithSuffix(brazier, "_lit", mapping, gen.modelOutput);
        createBrazier(gen, brazier, unlit, lit);
        createBrazier(gen, waxedBrazier, unlit, lit);
    }

    private void createRope(BlockModelGenerators gen, Block rope) {
        Identifier middle = ModelLocationUtils.getModelLocation(rope);
        Identifier end = ModelLocationUtils.getModelLocation(rope, "_end");
        Identifier hook = ModelLocationUtils.getModelLocation(rope, "_hook");
        gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(rope)
                .with(PropertyDispatch.initial(BlockStateProperties.HORIZONTAL_FACING, RopeBlock.HOOKED, RopeBlock.END)
                        .generate((facing, hooked, last) -> hooked ? horizontalVariant(hook, facing) : plainVariant(last ? end : middle))));
    }

    private void createWallCarpet(BlockModelGenerators gen, Block wallCarpet, Block carpet) {
        Identifier model = ModelLocationUtils.getModelLocation(carpet);
        gen.blockStateOutput.accept(MultiPartGenerator.multiPart(wallCarpet)
                .with(condition().term(BlockStateProperties.DOWN, true), plainVariant(model))
                .with(condition().term(BlockStateProperties.SOUTH, true), hangingVariant(model, NOP))
                .with(condition().term(BlockStateProperties.WEST, true), hangingVariant(model, Y_ROT_90))
                .with(condition().term(BlockStateProperties.NORTH, true), hangingVariant(model, Y_ROT_180))
                .with(condition().term(BlockStateProperties.EAST, true), hangingVariant(model, Y_ROT_270)));
    }

    private static MultiVariant hangingVariant(Identifier model, VariantMutator rotation) {
        return plainVariant(model).with(X_ROT_90).with(rotation);
    }

    private void createUtilityBlocks(BlockModelGenerators gen) {
        createPoweredCube(gen, VPUUtilityBlocks.REDSTONE_COG.asBlock(), "_on");
        VPUShulkerBlocks.REINFORCED_SHULKER_BOXES.forEach((box, vanillaBox) -> createShulkerBox(gen, box.asBlock(), vanillaBox));
    }

    private void createShulkerBox(BlockModelGenerators gen, Block box, Block vanillaBox) {
        gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(box, gen.createParticleOnlyBlockModel(box, vanillaBox)));

        DyeColor color = ((ShulkerBoxBlock) vanillaBox).getColor();
        ShulkerBoxSpecialRenderer.Unbaked shell = color == null ? new ShulkerBoxSpecialRenderer.Unbaked() : new ShulkerBoxSpecialRenderer.Unbaked(color);
        ShulkerBoxSpecialRenderer.Unbaked reinforcement = new ShulkerBoxSpecialRenderer.Unbaked(Vanillaplusutils.id("reinforced_overlay"), 0.0F);
        Transformation transformation = ShulkerBoxRenderer.modelTransform(Direction.UP);
        Transformation reinforcementTransformation = new Transformation(new Matrix4f()
                .translation(0.5F, 0.5F, 0.5F)
                .scale(REINFORCEMENT_SCALE)
                .translate(-0.5F, -0.5F, -0.5F)
                .mul(transformation.getMatrix()));

        Identifier base = ModelTemplates.SHULKER_BOX_INVENTORY.create(box.asItem(), TextureMapping.particle(vanillaBox), gen.modelOutput);
        ItemModel.Unbaked model = ItemModelUtils.composite(
                ItemModelUtils.specialModel(base, transformation, shell),
                ItemModelUtils.specialModel(base, reinforcementTransformation, reinforcement));
        gen.itemModelOutput.accept(box.asItem(), model);
    }

    private void createPoweredCube(BlockModelGenerators gen, Block block, String poweredSuffix) {
        TextureMapping poweredTextures = TextureMapping.cube(TextureMapping.getBlockTexture(block, poweredSuffix));
        Identifier unpowered = ModelTemplates.CUBE_ALL.create(block, TextureMapping.cube(block), gen.modelOutput);
        Identifier powered = ModelTemplates.CUBE_ALL.createWithSuffix(block, poweredSuffix, poweredTextures, gen.modelOutput);
        gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
                .with(PropertyDispatch.initial(BlockStateProperties.POWERED)
                        .select(false, plainVariant(unpowered))
                        .select(true, plainVariant(powered))));
        gen.registerSimpleItemModel(block, unpowered);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators gen) {
        createUtilityBlocks(gen);
        gen.createTrivialCube(VPUBlocks.CHARCOAL_BLOCK.asBlock());
        gen.createFurnace(VPUBlocks.KILN.asBlock(), TexturedModel.ORIENTABLE);
        gen.registerSimpleItemModel(VPUBlocks.KILN.asBlock(), ModelLocationUtils.getModelLocation(VPUBlocks.KILN.asBlock()));
        gen.registerSimpleItemModel(VPUBlocks.SCONCE.asBlock(), Vanillaplusutils.id("block/sconce"));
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
        VPUBlocks.WOOD_VERTICAL_SLABS.forEach((slab, fullBlock) -> createVerticalSlab(gen, slab.asBlock(), fullBlock));
        VPUBlocks.STONE_VERTICAL_SLABS.forEach((slab, fullBlock) -> createVerticalSlab(gen, slab.asBlock(), fullBlock));
        VPUCopperBlocks.VERTICAL_SLABS.forEach(copper -> {
            createVerticalSlab(gen, copper.slab().asBlock(), copper.fullBlock());
            createVerticalSlab(gen, copper.waxedSlab().asBlock(), copper.fullBlock());
        });
        VPUPostBlocks.POSTS.forEach((post, fullBlock) -> createPost(gen, post.asBlock(), fullBlock));
        VPUBlocks.WOOD_WALLS.forEach((wall, planks) -> createWoodWall(gen, wall.asBlock(), planks));
        createGlassPane(gen, VPUGlassBlocks.TINTED_GLASS_PANE.asBlock(), Blocks.TINTED_GLASS);
        VPUCarpetBlocks.WALL_CARPETS.forEach((wallCarpet, carpet) -> createWallCarpet(gen, wallCarpet.asBlock(), carpet));
    }

    @Override
    public void generateItemModels(ItemModelGenerators gen) {
        gen.generateFlatItem(VPUDecorBlocks.ROPE.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUBlocks.FILTERED_HOPPER.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.COAL_BITS.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.CHARCOAL_BITS.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.OBSIDIAN_BOAT.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.OBSIDIAN_CHEST_BOAT.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.STONE_PAXEL.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.IRON_PAXEL.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.DIAMOND_PAXEL.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.NETHERITE_PAXEL.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.BUILDERS_TROWEL.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.EMERALD_PAXEL.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.EMERALD_SWORD.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.EMERALD_PICKAXE.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.EMERALD_AXE.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.EMERALD_SHOVEL.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        gen.generateFlatItem(VPUItems.EMERALD_HOE.asItem(), ModelTemplates.FLAT_HANDHELD_ITEM);
        createArmor(gen, VPUItems.EMERALD_HELMET, ItemModelGenerators.TRIM_PREFIX_HELMET);
        createArmor(gen, VPUItems.EMERALD_CHESTPLATE, ItemModelGenerators.TRIM_PREFIX_CHESTPLATE);
        createArmor(gen, VPUItems.EMERALD_LEGGINGS, ItemModelGenerators.TRIM_PREFIX_LEGGINGS);
        createArmor(gen, VPUItems.EMERALD_BOOTS, ItemModelGenerators.TRIM_PREFIX_BOOTS);
        gen.generateFlatItem(VPUItems.EMERALD_HORSE_ARMOR.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateFlatItem(VPUItems.EMERALD_NAUTILUS_ARMOR.asItem(), ModelTemplates.FLAT_ITEM);
        gen.generateSpear(VPUItems.EMERALD_SPEAR.asItem());
    }

    private static void createArmor(ItemModelGenerators gen, ItemLike armor, Identifier trimPrefix) {
        gen.generateTrimmableItem(armor.asItem(), VPUArmorMaterials.EMERALD.assetId(), trimPrefix, false);
    }
}