package com.hbm.gametest;

import com.hbm.Constants;
import com.hbm.inventory.NTMItemHandler;
import com.hbm.lib.Library;
import com.hbm.items.machine.ItemBattery;
import dev.golem.core.Ids;
import dev.golem.core.gametest.GameTests;
import dev.golem.core.world.Recipes;
import java.util.Arrays;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;

public final class ExtendedBatteryGameTests {
    private ExtendedBatteryGameTests() {}

    public static final GameTests.Suite TESTS = GameTests.suite(Constants.MOD_ID);
    public static final GameTests.Function STORAGE = TESTS.function(
            "reforged_battery_storage", 40, () -> ExtendedBatteryGameTests::storage);
    public static final GameTests.Function CRAFT = TESTS.function(
            "reforged_battery_crafting", 40, () -> ExtendedBatteryGameTests::craft);
    public static final GameTests.Function MIX = TESTS.function(
            "reforged_neoveline", 40, () -> ExtendedBatteryGameTests::mix);

    public static final GameTests.Function TRANSFER = TESTS.function(
            "reforged_battery_transfer", 40, () -> ExtendedBatteryGameTests::transfer);

    private static void transfer(GameTestHelper helper) {
        var slot = new NTMItemHandler(1);
        var stack = item("battery_trixite");
        var battery = (ItemBattery) stack.getItem();
        battery.setCharge(stack, 180_000);
        slot.setStackInSlot(0, stack);
        long power = Library.chargeItemsFromTE(slot, 0, 100_000, 500_000);
        helper.assertTrue(power == 60_000 && battery.getCharge(slot.getStackInSlot(0)) == 220_000,
                "Trixite input limit");
        power = Library.chargeTEFromItems(slot, 0, power, 500_000);
        helper.assertTrue(power == 260_000 && battery.getCharge(slot.getStackInSlot(0)) == 20_000,
                "Trixite output limit");
        helper.succeed();
    }

    private static ItemStack item(String id) {
        if (id.isEmpty()) return ItemStack.EMPTY;
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Ids.of(
                id.equals("paper") || id.equals("redstone") ? "minecraft" : "hbm", id)));
    }

    private static ItemStack craftGrid(GameTestHelper helper, String expected, String... ids) {
        var grid = Arrays.stream(ids).map(ExtendedBatteryGameTests::item).toList();
        var result = Recipes.craftingResult(helper.getLevel(), 3, 3, grid).orElse(ItemStack.EMPTY);
        helper.assertTrue(!result.isEmpty() && result.is(item(expected).getItem()), expected + " got " + result);
        return result;
    }

    private static void storage(GameTestHelper helper) {
        var stack = item("battery_spark_cell_power");
        var battery = (ItemBattery) stack.getItem();
        helper.assertTrue(battery.getMaxCharge(stack) == 100_000_000_000_000L
                && battery.getChargeRate(stack) == 500_000_000_000L, "Spark capacity and rate");
        battery.setCharge(stack, 0);
        battery.chargeBattery(stack, 500_000_000_000L);
        var copy = stack.copy();
        battery.dischargeBattery(copy, 1);
        helper.assertTrue(battery.getCharge(copy) == 499_999_999_999L
                && battery.getCharge(stack) == 500_000_000_000L, "Independent 64-bit charge");
        battery.chargeBattery(stack, Long.MAX_VALUE);
        helper.assertTrue(battery.getCharge(stack) == battery.getMaxCharge(stack), "Overflow clamp");
        var trixite = item("battery_trixite");
        var asymmetric = (ItemBattery) trixite.getItem();
        helper.assertTrue(asymmetric.getChargeRate(trixite) == 40_000
                && asymmetric.getDischargeRate(trixite) == 200_000, "Trixite rates");
        helper.succeed();
    }

    private static void craft(GameTestHelper helper) {
        String p = "plate_aluminium", w = "wire_fine_aluminium", b = "battery_generic";
        var basic = craftGrid(helper, b, "", w, "", p, "redstone", p, p, "redstone", p);
        var cell = craftGrid(helper, "battery_red_cell", w, b, w, p, b, p, w, b, w);
        var spark = craftGrid(helper, "battery_spark", "plate_dineutronium", "", "",
                "powder_spark_mix", "", "", "powder_spark_mix", "", "");
        for (var stack : new ItemStack[] {basic, cell, spark}) {
            helper.assertTrue(((ItemBattery) stack.getItem()).getCharge(stack) == 0, "Empty " + stack);
        }
        var su = craftGrid(helper, "battery_su", "paper", "", "", "redstone", "", "", "powder_coal", "", "");
        var disposable = (ItemBattery) su.getItem();
        helper.assertTrue(disposable.getCharge(su) == 1500 && disposable.getChargeRate(su) == 0, "Single use");
        helper.succeed();
    }

    private static void mix(GameTestHelper helper) {
        for (String suffix : new String[] {"", "_tiny"}) {
            var dusts = Arrays.stream("co60 sr90 i131 cs137 xe135 au198 pb209 at209 actinium".split(" "))
                    .map(id -> "powder_" + id + suffix).toArray(String[]::new);
            craftGrid(helper, "powder_radspice" + suffix, dusts);
        }
        helper.succeed();
    }
}
