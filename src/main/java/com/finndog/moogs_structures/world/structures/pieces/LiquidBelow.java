package com.finndog.moogs_structures.world.structures.pieces;

import com.finndog.moogs_structures.utils.GeneralUtils;
import com.finndog.moogs_structures.utils.StrictOptionalField;
import com.finndog.moogs_structures.world.structures.GenericJigsawStructure;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

import java.util.Optional;

/**
 * A pool element's rule that it is only placed over a liquid, set as {@code requires_liquid_below} on a
 * {@code versioned_single_pool_element}: at least {@code min_fraction} of the columns under the piece have
 * {@code fluid} (any liquid when not given) in the piece's lowest row or the {@code depth} rows under it. A
 * placement that fails is refused while the structure is laid out, so the assembler tries the next candidate
 * as it does for a piece that doesn't fit.
 *
 * <p>The columns are read from the generator's terrain before caves, carvers and features, on the
 * {@link GenericJigsawStructure#footprintShare} grid, so the answer only depends on the seed.
 */
public record LiquidBelow(Optional<Fluid> fluid, double minFraction, int depth) {
    public static final Codec<LiquidBelow> CODEC = RecordCodecBuilder.<LiquidBelow>create(instance -> instance.group(
            StrictOptionalField.of(BuiltInRegistries.FLUID.byNameCodec(), "fluid").forGetter(LiquidBelow::fluid),
            StrictOptionalField.of(Codec.doubleRange(0.0, 1.0), "min_fraction", 0.5).forGetter(LiquidBelow::minFraction),
            StrictOptionalField.of(Codec.intRange(0, 64), "depth", 1).forGetter(LiquidBelow::depth)
    ).apply(instance, LiquidBelow::new)).flatXmap(LiquidBelow::check, LiquidBelow::check);

    private static DataResult<LiquidBelow> check(LiquidBelow rule) {
        if (rule.fluid.isPresent() && sameFluid(rule.fluid.get(), Fluids.EMPTY)) {
            return DataResult.error(() -> "requires_liquid_below \"fluid\" is a liquid, not minecraft:empty");
        }
        return DataResult.success(rule);
    }

    /** Reads a terrain column at x, z. */
    public interface Columns {
        NoiseColumn at(int x, int z);
    }

    /** Whether a piece in {@code box}, where it ends up in the world, has enough of this liquid under it. */
    public boolean holds(BoundingBox box, Columns columns) {
        return this.minFraction <= 0 || share(box, columns) >= this.minFraction;
    }

    /** The share of the sampled columns under {@code box} with this liquid in its lowest row or the {@code depth} rows under it. */
    public double share(BoundingBox box, Columns columns) {
        return GenericJigsawStructure.footprintShare(box, (x, z) -> {
            NoiseColumn column = columns.at(x, z);
            for (int y = box.minY(); y >= box.minY() - this.depth; y--) {
                if (matches(GeneralUtils.blockIn(column, y).getFluidState())) {
                    return true;
                }
            }
            return false;
        });
    }

    /** Whether two fluids are the same liquid, its still and flowing forms alike. 26.4 has one fluid for both. */
    private static boolean sameFluid(Fluid a, Fluid b) {
        //? if <26.4 {
        return a.isSame(b);
        //?} else {
        /*return a == b;
        *///?}
    }

    private boolean matches(FluidState state) {
        return this.fluid.isPresent() ? !state.isEmpty() && sameFluid(state.getType(), this.fluid.get()) : !state.isEmpty();
    }
}
