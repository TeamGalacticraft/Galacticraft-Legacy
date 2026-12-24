/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

public interface ITumblable
{

    void setTumbling(float value);

    float getTumbleAngle(float partial);

    float getTumbleAxisX();

    float getTumbleAxisZ();
}
