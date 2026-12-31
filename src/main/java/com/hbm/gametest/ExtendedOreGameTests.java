package com.hbm.gametest;

import com.hbm.Constants;
import com.hbm.blocks.ModOreBlocks;
import com.hbm.blocks.ModTerrainBlocks;
import com.hbm.world.feature.Meteorite;
import dev.golem.core.Ids;
import dev.golem.core.gametest.GameTests;
import dev.golem.core.world.Recipes;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import dev.golem.core.world.Biomes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class ExtendedOreGameTests {
    private ExtendedOreGameTests() {}

    public static final GameTests.Suite TESTS = GameTests.suite(Constants.MOD_ID);
    public static final GameTests.Function VEINS = TESTS.function(
            "reforged_ore_veins", 200, () -> ExtendedOreGameTests::veins);
    public static final GameTests.Function NITAN = TESTS.function(
            "reforged_nitan", 200, () -> ExtendedOreGameTests::nitan);
    public static final GameTests.Function METEOR = TESTS.function(
            "reforged_meteor", 100, () -> ExtendedOreGameTests::meteor);
    public static final GameTests.Function SMELT = TESTS.function(
            "reforged_ore_smelting", 60, () -> ExtendedOreGameTests::smelt);

    private static PlacedFeature ore(Biome biome, String id) {
        for (var holder : biome.getGenerationSettings().features().get(6)) {
            if (holder.unwrapKey().map(key -> Ids.keyId(key).toString()).orElse("").equals("hbm:" + id)) {
                return holder.value();
            }
        }
        throw new AssertionError("Missing ore feature " + id);
    }

    private static void veins(GameTestHelper helper) {
        var level = helper.getLevel();
        var origin = helper.absolutePos(new BlockPos(0, 62, 0));
        checkVein(helper, level, origin, "extended_copper", Blocks.COPPER_ORE);
        checkVein(helper, level, origin, "extended_malachite", ModOreBlocks.stone_resource_malachite.get());
        helper.succeed();
    }

    private static void checkVein(GameTestHelper helper, ServerLevel level, BlockPos origin, String id, Block block) {
        var feature = ore(level.getBiome(origin).value(), id).feature().value();
        var box = BlockPos.betweenClosed(origin, origin.offset(19, 9, 19));
        for (var pos : box) level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
        try {
            for (int i = 0; i < 12; i++) {
                feature.place(level, level.getChunkSource().getGenerator(), RandomSource.create(41L + i),
                        origin.offset(2, 5, 2));
            }
            int found = 0;
            for (var pos : box) if (level.getBlockState(pos).is(block)) found++;
            helper.assertTrue(found > 0, "Empty vein " + id);
        } finally {
            for (var pos : box) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        }
    }

    private static void nitan(GameTestHelper helper) {
        Biome nether = Biomes.holder(helper.getLevel().registryAccess(), net.minecraft.world.level.biome.Biomes.NETHER_WASTES).value();
        helper.assertTrue(nether != null, "Missing Nether");
        for (String layer : List.of("floor", "roof")) {
            var feature = ore(nether, "ore_depth_nether_nitan_" + layer);
            var config = (com.hbm.world.feature.DepthDepositFeature.Config) feature.feature().value().config();
            helper.assertTrue(config.ore().is(ModOreBlocks.ore_depth_nether_nitan.get())
                    && config.host().is(Blocks.NETHERRACK) && config.size() == 7 && config.fill() == 0.6F, layer);
        }
        helper.succeed();
    }

    private static void meteor(GameTestHelper helper) {
        class Sample extends Meteorite {
            void run() {
                var palette = getRandomOre();
                helper.assertTrue(palette.size() == 55 && palette.stream().distinct().count() == 13, "Meteor variants");
                helper.assertTrue(Collections.frequency(palette, ModTerrainBlocks.ore_meteor("copper").defaultBlockState()) == 8
                        && Collections.frequency(palette, ModTerrainBlocks.ore_meteor("starmetal").defaultBlockState()) == 1,
                        "Meteor weights");
                var origin = helper.absolutePos(new BlockPos(0, 48, 0));
                var level = helper.getLevel();
                generateBox(level, RandomSource.create(37L), origin, palette);
                for (var pos : BlockPos.betweenClosed(origin.offset(-1, -1, -1), origin.offset(1, 1, 1))) {
                    helper.assertTrue(palette.contains(level.getBlockState(pos)), "Invalid meteor core");
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        new Sample().run();
        helper.succeed();
    }

    private static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Ids.of("hbm", id)));
    }

    private static void smelt(GameTestHelper helper) {
        for (String metal : List.of("uranium", "thorium", "titanium", "tungsten", "lead", "lithium", "starmetal")) {
            String output = switch (metal) {
                case "thorium" -> "ingot_th232";
                case "lithium" -> "lithium";
                default -> "ingot_" + metal;
            };
            int count = switch (metal) {
                case "uranium", "thorium" -> 2;
                case "lithium", "starmetal" -> 1;
                default -> 3;
            };
            var result = Recipes.smeltingResult(helper.getLevel(), item("ore_meteor_" + metal)).orElse(ItemStack.EMPTY);
            helper.assertTrue(result.is(item(output).getItem()) && result.getCount() == count, metal + " got " + result);
        }
        for (String metal : List.of("reiium", "weidanium", "verticium", "unobtainium", "daffergon")) {
            var ingot = Recipes.smeltingResult(helper.getLevel(), item("ore_" + metal)).orElse(ItemStack.EMPTY);
            helper.assertTrue(ingot.is(item("ingot_" + metal).getItem()), "Smelting " + metal);
            var block = Recipes.craftingResult(helper.getLevel(), 3, 3, Collections.nCopies(9, ingot)).orElse(ItemStack.EMPTY);
            helper.assertTrue(block.is(item("block_" + metal).getItem()), "Packing " + metal);
            var unpack = Recipes.craftingResult(helper.getLevel(), 1, 1, List.of(block)).orElse(ItemStack.EMPTY);
            helper.assertTrue(unpack.is(ingot.getItem()) && unpack.getCount() == 9, "Unpacking " + metal);
        }
        helper.succeed();
    }
}
