package com.faktocraft.gametest.machines;

import com.faktocraft.common.block.impl.machines.distillery.BlockEntityDistillery;
import com.faktocraft.common.block.impl.machines.distillery.DistilleryRegistry;
import com.faktocraft.common.fluid.ModFluids;
import com.faktocraft.common.registries.ModItems;
import com.faktocraft.common.util.transfer.IFluidHandler;
import com.faktocraft.gametest.GameTest;
import com.faktocraft.gametest.TestUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

public class DistilleryGameTest {

  private static final String TEMPLATE = "gametest_platform";
  private static final BlockPos POS = new BlockPos(1, 1, 1);
  private static final int BUCKET = 1000;
  private static final int WORK_TICKS = 150;

  private static BlockEntityDistillery place(GameTestHelper helper) {
    helper.setBlock(POS, DistilleryRegistry.DISTILLERY.defaultBlockState());
    if (!(TestUtil.blockEntity(helper, POS) instanceof BlockEntityDistillery distillery)) {
      throw TestUtil.assertion(helper, "no distillery block entity");
    }
    distillery.getBatteryStackHandler().setStackInSlot(0, new ItemStack(ModItems.BASIC_CAPACITOR));
    return distillery;
  }

  private static int pour(com.faktocraft.common.entity.block.FluidStorage tank, Fluid fluid) {
    return tank.fill(new FluidStack(fluid, BUCKET), IFluidHandler.FluidAction.EXECUTE);
  }

  private static int work(GameTestHelper helper, BlockEntityDistillery distillery) {
    BlockState state = helper.getBlockState(POS);
    for (int i = 0; i < WORK_TICKS; i++) {
      distillery.getEnergyStorage().setEnergy(distillery.getEnergyStorage().maxEnergy());
      distillery.tickWork(state);
    }
    return distillery.fuelTank.getFluidAmount();
  }

  @GameTest(template = TEMPLATE, timeoutTicks = 40)
  public static void oilAcidAndWaterMakeFuel(GameTestHelper helper) {
    BlockEntityDistillery distillery = place(helper);
    pour(distillery.oilTank, ModFluids.OIL.still());
    pour(distillery.acidTank, ModFluids.SULFURIC_ACID.still());
    pour(distillery.waterTank, Fluids.WATER);
    int fuel = work(helper, distillery);
    if (fuel < BlockEntityDistillery.FUEL_PER_OP) {
      throw TestUtil.assertion(helper, "a distillery fed with oil, acid and water made " + fuel + " mB of fuel");
    }
    helper.succeed();
  }

  @GameTest(template = TEMPLATE, timeoutTicks = 40)
  public static void waterPouredIntoTheOilAndAcidTanksMakesNoFuel(GameTestHelper helper) {
    BlockEntityDistillery distillery = place(helper);
    int wrong = pour(distillery.oilTank, Fluids.WATER) + pour(distillery.acidTank, Fluids.WATER);
    pour(distillery.waterTank, Fluids.WATER);
    int fuel = work(helper, distillery);
    if (wrong > 0 || fuel > 0) {
      throw TestUtil.assertion(helper, "the oil and acid tanks took " + wrong
          + " mB of water from the gui and the distillery made " + fuel + " mB of fuel out of it");
    }
    helper.succeed();
  }
}
