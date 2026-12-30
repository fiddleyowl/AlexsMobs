package com.github.alexthe666.alexsmobs.block;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.entity.AMEntityRegistry;
import com.github.alexthe666.alexsmobs.item.AMBlockItem;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.github.alexthe666.alexsmobs.item.BlockItemAMRender;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class AMBlockRegistry {
        public static final UnaryOperator<BlockBehaviour.Properties> PURPUR_PLANKS_PROPERTIES = properties -> properties
                        .mapColor(MapColor.COLOR_PINK).strength(0.5F, 1.0F).sound(BlockSoundSets.WOOD);

        public static final DeferredRegister.Blocks DEF_REG = DeferredRegister.createBlocks(AlexsMobs.MODID);
        public static final DeferredHolder<Block, Block> BANANA_PEEL = registerBlockAndItem("banana_peel",
                        properties -> new BlockBananaPeel(properties),
                        new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE), false);
        public static final DeferredHolder<Block, Block> HUMMINGBIRD_FEEDER = registerBlockAndItem("hummingbird_feeder",
                        properties -> new BlockHummingbirdFeeder(properties));
        public static final DeferredHolder<Block, Block> CROCODILE_EGG = registerBlockAndItem("crocodile_egg",
                        properties -> new BlockReptileEgg(properties, AMEntityRegistry.CROCODILE));
        public static final DeferredHolder<Block, Block> GUSTMAKER = registerBlockAndItem("gustmaker",
                        properties -> new BlockGustmaker(properties));
        public static final DeferredHolder<Block, Block> STRADDLITE_BLOCK = registerBlockAndItem("straddlite_block",
                        properties -> new Block(properties.mapColor(MapColor.METAL)
                                        .requiresCorrectToolForDrops()
                                        .strength(1.0F, 1200.0F).sound(BlockSoundSets.ANCIENT_DEBRIS)),
                        new Item.Properties().fireResistant(), false);
        public static final DeferredHolder<Block, Block> PLATYPUS_EGG = registerBlockAndItem("platypus_egg",
                        properties -> new BlockReptileEgg(properties, AMEntityRegistry.PLATYPUS));
        public static final DeferredHolder<Block, Block> LEAFCUTTER_ANTHILL = registerBlockAndItem("leafcutter_anthill",
                        properties -> new BlockLeafcutterAnthill(properties));
        public static final DeferredHolder<Block, Block> LEAFCUTTER_ANT_CHAMBER = registerBlockAndItem(
                        "leafcutter_ant_chamber", properties -> new BlockLeafcutterAntChamber(properties));
        public static final DeferredHolder<Block, Block> CAPSID = registerBlockAndItem("capsid",
                        properties -> new BlockCapsid(properties));
        public static final DeferredHolder<Block, Block> VOID_WORM_BEAK = registerBlockAndItem("void_worm_beak",
                        properties -> new BlockVoidWormBeak(properties));
        public static final DeferredHolder<Block, Block> VOID_WORM_EFFIGY = registerBlockAndItem("void_worm_effigy",
                        properties -> new BlockVoidWormEffigy(properties));
        public static final DeferredHolder<Block, Block> TERRAPIN_EGG = registerBlockAndItem("terrapin_egg",
                        properties -> new BlockTerrapinEgg(properties));
        public static final DeferredHolder<Block, Block> RAINBOW_GLASS = registerBlockAndItem("rainbow_glass",
                        properties -> new BlockRainbowGlass(properties));
        public static final DeferredHolder<Block, Block> BISON_FUR_BLOCK = registerBlockAndItem("bison_fur_block",
                        properties -> new Block(properties.mapColor(MapColor.COLOR_BROWN)
                                        .strength(0.6F, 1.0F)
                                        .sound(BlockSoundSets.WOOL)));
        public static final DeferredHolder<Block, Block> BISON_CARPET = registerBlockAndItem("bison_carpet",
                        properties -> new BlockBisonCarpet(properties));
        public static final DeferredHolder<Block, Block> SAND_CIRCLE = registerBlockAndItem("sand_circle",
                        properties -> new SandCircleBlock(14406560, properties),
                        new Item.Properties(), false, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.SAND));
        public static final DeferredHolder<Block, Block> RED_SAND_CIRCLE = registerBlockAndItem("red_sand_circle",
                        properties -> new SandCircleBlock(11098145, properties),
                        new Item.Properties(), false, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.RED_SAND));
        public static final DeferredHolder<Block, Block> ENDER_RESIDUE = registerBlockAndItem("ender_residue",
                        properties -> new BlockEnderResidue(properties));
        public static final DeferredHolder<Block, Block> TRANSMUTATION_TABLE = registerBlockAndItem(
                        "transmutation_table",
                        properties -> new BlockTransmutationTable(properties), new Item.Properties().rarity(Rarity.EPIC).fireResistant(),
                        true);
        public static final DeferredHolder<Block, Block> SCULK_BOOMER = registerBlockAndItem("sculk_boomer",
                        properties -> new BlockSculkBoomer(properties));
        public static final DeferredHolder<Block, Block> SKUNK_SPRAY = DEF_REG.registerBlock("skunk_spray",
                        properties -> new BlockSkunkSpray(properties));
        public static final DeferredHolder<Block, Block> BANANA_SLUG_SLIME_BLOCK = registerBlockAndItem(
                        "banana_slug_slime_block", properties -> new BlockBananaSlugSlime(properties));
        public static final DeferredHolder<Block, Block> CRYSTALIZED_BANANA_SLUG_MUCUS = registerBlockAndItem(
                        "crystalized_banana_slug_mucus", properties -> new BlockCrystalizedMucus(properties));
        public static final DeferredHolder<Block, Block> CAIMAN_EGG = registerBlockAndItem("caiman_egg",
                        properties -> new BlockReptileEgg(properties, AMEntityRegistry.CAIMAN));
        public static final DeferredHolder<Block, Block> TRIOPS_EGGS = registerBlockAndItem("triops_eggs",
                        properties -> new BlockTriopsEggs(properties));

        public static final DeferredHolder<Block, Block> PURPUR_PLANKS = registerBlockAndItem("purpur_planks",
                        properties -> new Block(PURPUR_PLANKS_PROPERTIES.apply(properties)));
        public static final DeferredHolder<Block, Block> PURPUR_PLANKS_STAIRS = registerBlockAndItem(
                        "purpur_planks_stairs",
                        properties -> new StairBlock(PURPUR_PLANKS.get().defaultBlockState(), PURPUR_PLANKS_PROPERTIES.apply(properties)));
        public static final DeferredHolder<Block, Block> PURPUR_PLANKS_SLAB = registerBlockAndItem("purpur_planks_slab",
                        properties -> new SlabBlock(PURPUR_PLANKS_PROPERTIES.apply(properties)));
        public static final DeferredHolder<Block, Block> PURPUR_PLANKS_WALL = registerBlockAndItem("purpur_planks_wall",
                        properties -> new WallBlock(PURPUR_PLANKS_PROPERTIES.apply(properties)));
        
        // End Pirate blocks
        public static final DeferredHolder<Block, Block> END_PIRATE_DOOR = registerBlockAndItem("end_pirate_door", properties -> new BlockEndPirateDoor(properties));
        public static final DeferredHolder<Block, Block> END_PIRATE_TRAPDOOR = registerBlockAndItem("end_pirate_trapdoor", properties -> new TrapDoorBlock(BlockSetType.DEFAULT_WOOD, properties.mapColor(MapColor.TERRACOTTA_PURPLE).lightLevel((state) -> 3).strength(3.0F).sound(BlockSoundSets.GLASS).noOcclusion()));
        public static final DeferredHolder<Block, Block> END_PIRATE_ANCHOR = registerBlockAndItem("end_pirate_anchor", properties -> new BlockEndPirateAnchor(properties), new Item.Properties(), true);
        public static final DeferredHolder<Block, Block> END_PIRATE_ANCHOR_WINCH = registerBlockAndItem("end_pirate_anchor_winch", properties -> new BlockEndPirateAnchorWinch(properties), new Item.Properties(), true);
        public static final DeferredHolder<Block, Block> END_PIRATE_SHIP_WHEEL = registerBlockAndItem("end_pirate_ship_wheel", properties -> new BlockEndPirateShipWheel(properties), new Item.Properties(), true);
        public static final DeferredHolder<Block, Block> END_PIRATE_FLAG = registerBlockAndItem("end_pirate_flag", properties -> new BlockEndPirateFlag(properties));
        public static final DeferredHolder<Block, Block> PHANTOM_SAIL = registerBlockAndItem("phantom_sail", properties -> new BlockEndPirateSail(properties, false));
        public static final DeferredHolder<Block, Block> SPECTRE_SAIL = registerBlockAndItem("spectre_sail", properties -> new BlockEndPirateSail(properties, true));

        public static DeferredHolder<Block, Block> registerBlockAndItem(String name, Function<BlockBehaviour.Properties, Block> block) {
                return registerBlockAndItem(name, block, new Item.Properties(), false);
        }

        public static DeferredHolder<Block, Block> registerBlockAndItem(String name, Function<BlockBehaviour.Properties, Block> block,
                        Item.Properties blockItemProps, boolean specialRender) {
                return registerBlockAndItem(name, block, blockItemProps, specialRender, BlockBehaviour.Properties::of);
        }

        private static DeferredHolder<Block, Block> registerBlockAndItem(String name, Function<BlockBehaviour.Properties, Block> block,
                        Item.Properties blockItemProps, boolean specialRender, Supplier<BlockBehaviour.Properties> properties) {
                DeferredHolder<Block, Block> blockObj = DEF_REG.registerBlock(name, block, properties);
                AMItemRegistry.DEF_REG.registerItem(name,
                                props -> specialRender ? new BlockItemAMRender(blockObj, props)
                                                : new AMBlockItem(blockObj, props), () -> blockItemProps.useBlockDescriptionPrefix());
                return blockObj;
        }

        public static class SandCircleBlock extends FallingBlock {
                private final int dustColor;

                public SandCircleBlock(int dustColor, Properties props) {
                        super(props);
                        this.dustColor = dustColor;
                }

                @Override
                public int getDustColor(BlockState state, BlockGetter level, BlockPos pos) {
                        return dustColor;
                }
        }
}
