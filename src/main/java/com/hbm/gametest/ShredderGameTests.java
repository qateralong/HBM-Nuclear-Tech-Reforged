package com.hbm.gametest;

import com.hbm.blocks.machine.ModMachineBlocks;
import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModUpgradeItems;
import net.minecraft.world.item.Items;
import com.hbm.items.ModMachineItems;
import com.hbm.tileentity.machine.TileEntityMachineShredder;
import dev.golem.core.gametest.GameTestHelpers;
import dev.golem.core.world.Recipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import java.util.List;
import java.util.Collections;
import com.hbm.Constants;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.items.ModItems;
import dev.golem.core.Ids;
import dev.golem.core.gametest.GameTests;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;

/** Shredder rows that the c: tag sweep must not invent. */
public final class ShredderGameTests {
    private ShredderGameTests() {}

    public static final GameTests.Suite TESTS = GameTests.suite(Constants.MOD_ID);
    public static final GameTests.Function UNTAGGED_PLATES = TESTS.function(
            "shredder_untagged_plates_give_scrap", 20, () -> ShredderGameTests::untaggedPlates);

    public static final GameTests.Function ALLOY_UPGRADE = TESTS.function(
            "reforged_shredder_upgrade", 40, () -> ShredderGameTests::upgradeRecipes);

    private static void upgradeRecipes(GameTestHelper helper) {
        var motor = new ItemStack(ModItems.motor.get());
        var plate = new ItemStack(ModItems.plate_titanium.get());
        var upgrade = new ItemStack(ModUpgradeItems.upgrade_smelter.get());
        var transformer = new ItemStack(ModBlocks.machine_transformer.get().asItem());
        for (var blade : List.of(ModMachineItems.blades_advanced_alloy.get(), ModMachineItems.blades_titanium.get())) {
            var result = Recipes.craftingResult(helper.getLevel(), 3, 3, List.of(
                    motor, new ItemStack(Items.HOPPER), motor,
                    new ItemStack(blade), upgrade, new ItemStack(blade),
                    plate, transformer, plate)).orElse(ItemStack.EMPTY);
            helper.assertTrue(result.is(ModUpgradeItems.upgrade_shredder.get()) && result.getCount() == 1,
                    "Upgrade must accept a pair of " + blade);
        }
        helper.succeed();
    }

    public static final GameTests.Function ALLOY_BLADES = TESTS.function(
            "reforged_blade_cycle", 100, () -> ShredderGameTests::bladeCycle);
    public static final GameTests.Function ALLOY_CRAFTING = TESTS.function(
            "reforged_alloy_storage", 40, () -> ShredderGameTests::storageAndCoil);

    private static void storageAndCoil(GameTestHelper helper) {
        var level = helper.getLevel();
        var ingot = ModItems.ingot_advanced_alloy.get();
        var block = Recipes.craftingResult(level, 3, 3, Collections.nCopies(9, new ItemStack(ingot))).orElse(ItemStack.EMPTY);
        helper.assertTrue(block.is(ModBlocks.block_advanced_alloy.get().asItem()) && block.getCount() == 1, "Pack nine ingots");
        var unpacked = Recipes.craftingResult(level, 1, 1, List.of(block)).orElse(ItemStack.EMPTY);
        helper.assertTrue(unpacked.is(ingot) && unpacked.getCount() == 9, "Recover all nine ingots");
        var wire = new ItemStack(ModItems.wire_dense_advancedalloy.get());
        var coil = Recipes.craftingResult(level, 2, 2, Collections.nCopies(4, wire)).orElse(ItemStack.EMPTY);
        helper.assertTrue(coil.is(BuiltInRegistries.ITEM.getValue(Ids.of("hbm", "hadron_coil_alloy")))
                && coil.getCount() == 1, "Dense coil from four wires");
        helper.succeed();
    }

    private static void bladeCycle(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModMachineBlocks.machine_shredder.get().defaultBlockState());
        var machine = GameTestHelpers.blockEntity(helper, pos, TileEntityMachineShredder.class);
        var plate = new ItemStack(ModItems.plate_advanced_alloy.get());
        var ingot = new ItemStack(ModItems.ingot_advanced_alloy.get());
        var air = ItemStack.EMPTY;
        var blade = Recipes.craftingResult(level, 3, 3, List.of(air, plate, air, plate, ingot, plate, air, plate, air))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(blade.is(ModMachineItems.blades_advanced_alloy.get()) && blade.getMaxDamage() == 256
                && blade.getMaxStackSize() == 1, "Advanced blade crafting and durability");
        int left = TileEntityMachineShredder.SLOT_BLADE_LEFT;
        int right = TileEntityMachineShredder.SLOT_BLADE_RIGHT;
        helper.assertTrue(machine.canPlaceItemThroughFace(left, blade, Direction.UP)
                && machine.canPlaceItemThroughFace(right, blade, Direction.UP), "Both blade slots must accept the alloy");
        machine.inventory.setStackInSlot(right, blade.copy());
        blade.setDamageValue(255);
        machine.inventory.setStackInSlot(left, blade);
        machine.inventory.setStackInSlot(0, new ItemStack(ModItems.ingot_advanced_alloy.get(), 2));
        machine.power = 1000;
        var abs = helper.absolutePos(pos);
        for (int i = 0; i <= TileEntityMachineShredder.PROCESSING_SPEED; i++) {
            TileEntityMachineShredder.serverTick(level, abs, level.getBlockState(abs), machine);
        }
        var spent = machine.inventory.getStackInSlot(left);
        helper.assertTrue(spent.getDamageValue() == 256 && machine.inventory.getStackInSlot(right).getDamageValue() == 1,
                "Both blades must wear once without destroying the spent blade");
        helper.assertTrue(machine.inventory.getStackInSlot(9).is(ModItems.powder_advanced_alloy.get())
                && machine.inventory.getStackInSlot(0).getCount() == 1 && machine.power == 700 && machine.bladesBroken(),
                "The final cycle must finish and the next must not start");
        helper.assertTrue(machine.canTakeItemThroughFace(left, spent, Direction.DOWN)
                && !machine.canTakeItemThroughFace(right, machine.inventory.getStackInSlot(right), Direction.DOWN),
                "Only the spent blade may be extracted");
        var repaired = Recipes.craftingResult(level, 3, 1, List.of(plate, spent, plate)).orElse(ItemStack.EMPTY);
        helper.assertTrue(repaired.is(ModMachineItems.blades_advanced_alloy.get()) && repaired.getDamageValue() == 0,
                "Two plates restore the blade");
        machine.inventory.setStackInSlot(left, repaired);
        TileEntityMachineShredder.serverTick(level, abs, level.getBlockState(abs), machine);
        helper.assertTrue(machine.progress == 1 && !machine.bladesBroken(), "Resume after repair");
        helper.succeed();
    }

    public static void init() {}

    // 1.7 keeps these plates out of its ore dictionary, so they shred to scrap. The insulator to
    // polymer powder row was a dupe: 2 polymer bars craft 8 insulators.
    private static void untaggedPlates(GameTestHelper helper) {
        for (String id : new String[]{"plate_polymer", "plate_desh", "plate_bismuth", "plate_dineutronium",
                "plate_euphemium", "plate_armor_titanium", "plate_kevlar"}) {
            ItemStack out = ShredderRecipes.getShredderResult(
                    new ItemStack(BuiltInRegistries.ITEM.getValue(Ids.of(Constants.MOD_ID, id))));
            helper.assertTrue(out.is(ModItems.scrap.get()), id + " shreds to " + out);
        }
        ItemStack bar = ShredderRecipes.getShredderResult(new ItemStack(ModItems.ingot_polymer.get()));
        helper.assertTrue(bar.is(ModItems.powder_polymer.get()) && bar.getCount() == 1, "polymer bar shreds to " + bar);
        helper.succeed();
    }
}
