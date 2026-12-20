/*
 * This file is part of Applied Energistics 2.
 * Copyright (c) 2026, TeamAppliedEnergistics, All rights reserved.
 *
 * Applied Energistics 2 is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Applied Energistics 2 is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Applied Energistics 2.  If not, see <http://www.gnu.org/licenses/lgpl>.
 */

package appeng.crafting.pattern;

import appeng.api.crafting.IPatternDetails;

/**
 * An input of one of AE2's own pattern types. This is not part of the API, since it makes guarantees about how the
 * input behaves that other implementations of {@link IPatternDetails.IInput} don't need to make.
 */
public interface AEPatternInput extends IPatternDetails.IInput {
    /**
     * Checks whether this input only accepts the first of its {@linkplain #getPossibleInputs() possible inputs}, and
     * nothing else. If so, {@link #isValid} returns true for exactly that key.
     */
    boolean acceptsOnlyPrimaryInput();
}
