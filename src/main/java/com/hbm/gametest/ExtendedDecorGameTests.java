package com.hbm.gametest;

import com.hbm.Constants;
import com.hbm.inventory.recipes.AssemblyMachineRecipes;
import com.hbm.inventory.recipes.PressRecipes;
import com.hbm.inventory.recipes.anvil.AnvilRecipes;
import com.hbm.items.machine.ItemStamp;
import dev.golem.core.Ids;
import dev.golem.core.gametest.GameTests;
import dev.golem.core.world.Recipes;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;

public final class ExtendedDecorGameTests {
    private ExtendedDecorGameTests() {}

    public static final GameTests.Suite TESTS = GameTests.suite(Constants.MOD_ID);
    public static final GameTests.Function PANELS = TESTS.function(
            "reforged_panels", 60, () -> ExtendedDecorGameTests::panels);
    public static final GameTests.Function SHAPES = TESTS.function(
            "reforged_panel_shapes", 60, () -> ExtendedDecorGameTests::shapes);
    public static final GameTests.Function FACTORIES = TESTS.function(
            "reforged_factory_parts", 60, () -> ExtendedDecorGameTests::factories);
    public static final GameTests.Function DIES = TESTS.function(
            "reforged_schrabidium_stamps", 60, () -> ExtendedDecorGameTests::dies);

    private static ItemStack item(String id) {
        if (id.isEmpty()) return ItemStack.EMPTY;
        var key = id.startsWith("@") ? Ids.of("minecraft", id.substring(1)) : Ids.of("hbm", id);
        return new ItemStack(BuiltInRegistries.ITEM.getValue(key));
    }

    private static ItemStack craft(GameTestHelper helper, String id, int count, String... ids) {
        var grid = Arrays.stream(ids).map(ExtendedDecorGameTests::item).toList();
        var out = Recipes.craftingResult(helper.getLevel(), 3, 3, grid).orElse(ItemStack.EMPTY);
        helper.assertTrue(!out.isEmpty() && out.is(item(id).getItem()) && out.getCount() == count,
                grid + " expected " + count + " " + id + ", got " + out);
        return out;
    }

    private static void panels(GameTestHelper helper) {
        String p = "hadron_plating", c = "plate_cast_steel", w = "plate_welded_steel";
        craft(helper, p, 3, c, c, "", c, c, "", "", "", "");
        craft(helper, p, 12, w, w, "", w, w, "", "", "", "");
        for (String color : List.of("blue", "yellow", "black", "red")) {
            craft(helper, p + "_" + (color.equals("red") ? "voltz" : color), 1,
                    p, "@" + color + "_dye", "", "", "", "", "", "", "");
        }
        craft(helper, p + "_striped", 1, "@black_dye", "@yellow_dye", p, "", "", "", "", "", "");
        craft(helper, p + "_glass", 1, "@glass", p, "", "", "", "", "", "", "");
        helper.succeed();
    }

    private static void shapes(GameTestHelper helper) {
        for (String p : List.of("hadron_plating", "hadron_plating_blue", "hadron_plating_black",
                "hadron_plating_yellow", "hadron_plating_striped", "hadron_plating_voltz",
                "factory_titanium_hull", "factory_advanced_hull")) {
            String s = p + "_slab";
            var slab = craft(helper, s, 6, p, p, p, "", "", "", "", "", "");
            craft(helper, p, 1, s, "", "", s, "", "", "", "", "");
            var stair = craft(helper, p + "_stairs", 4, p, "", "", p, p, "", p, p, p);
            helper.assertTrue(((BlockItem) slab.getItem()).getBlock() instanceof SlabBlock
                    && ((BlockItem) stair.getItem()).getBlock() instanceof StairBlock, "Shapes " + p);
        }
        helper.succeed();
    }

    private static void factories(GameTestHelper helper) {
        String p = "plate_titanium", i = "ingot_titanium", b = "battery_generic", r = "@redstone_block";
        craft(helper, "factory_titanium_hull", 1, p, i, p, i, "", i, p, i, p);
        craft(helper, "factory_core_titanium", 1, b, r, b, r, "factory_titanium_hull", r, b, r, b);
        AssemblyMachineRecipes.INSTANCE.registerRecipes();
        var hull = AssemblyMachineRecipes.INSTANCE.getRecipe("ass.factoryadvancedhull");
        helper.assertTrue(hull != null && hull.duration == 50 && hull.inputItem.length == 4
                && hull.inputItem[3].stacksize == 6 && hull.outputItem[0].is(item("factory_advanced_hull").getItem()),
                "Advanced casing recipe");
        b = "battery_advanced";
        String s = "block_sulfur", l = "block_lead", h = "factory_advanced_hull";
        craft(helper, "factory_core_advanced", 1, b, s, b, l, h, l, b, s, b);
        craft(helper, "factory_core_advanced", 1, b, l, b, s, h, s, b, l, b);
        helper.succeed();
    }

    private static void dies(GameTestHelper helper) {
        String base = "stamp_schrabidium_", flat = base + "flat", i = "ingot_schrabidium";
        craft(helper, flat, 1, "", "@redstone", "", "@brick", "@brick", "@brick", i, i, i);
        String r = "cmb_brick_reinforced", d = "plate_desh";
        craft(helper, "stamp_desh_flat", 1, r, d, r, d, flat, d, r, d, r);
        for (String shape : List.of("flat", "plate", "wire", "circuit")) {
            var die = item(base + shape);
            helper.assertTrue(die.getMaxDamage() == 4096 && die.getItem() instanceof ItemStamp stamp
                    && stamp.getStampType().name().equalsIgnoreCase(shape), shape);
            if (!shape.equals("flat")) {
                helper.assertTrue(AnvilRecipes.getConstruction().stream().anyMatch(row -> row.tierLower == 3
                        && row.input.size() == 1 && row.input.get(0).getDisplayStack().is(item(flat).getItem())
                        && row.output.get(0).stack.is(die.getItem())), "Anvil die " + shape);
            }
        }
        PressRecipes.register();
        var wire = PressRecipes.getOutput(item("ingot_advanced_alloy"), item(base + "wire"));
        helper.assertTrue(wire.is(item("wire_advancedalloy").getItem()) && wire.getCount() == 8, "Wire stamp");
        helper.succeed();
    }
}
