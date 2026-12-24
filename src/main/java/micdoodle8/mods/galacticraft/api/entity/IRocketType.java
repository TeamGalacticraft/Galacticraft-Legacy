/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.entity;

import net.minecraft.util.text.translation.I18n;

import lombok.Getter;

public interface IRocketType
{

    enum EnumRocketType
    {

        DEFAULT(0, "", false, 2),
        INVENTORY27(1, I18n.translateToLocal("gui.rocket_type.0"), false, 20),
        INVENTORY36(2, I18n.translateToLocal("gui.rocket_type.1"), false, 38),
        INVENTORY54(3, I18n.translateToLocal("gui.rocket_type.2"), false, 56),
        PREFUELED(4, I18n.translateToLocal("gui.rocket_type.3"), true, 2);

        @Getter
        private final int index;
        @Getter
        private final String tooltip;
        private final boolean preFueled;
        @Getter
        private final int inventorySpace;

        EnumRocketType(int index, String tooltip, boolean preFueled, int inventorySpace)
        {
            this.index = index;
            this.tooltip = tooltip;
            this.preFueled = preFueled;
            this.inventorySpace = inventorySpace;
        }

        public boolean getPreFueled()
        {
            return this.preFueled;
        }
    }

    EnumRocketType getType();

    int getRocketTier();
}
