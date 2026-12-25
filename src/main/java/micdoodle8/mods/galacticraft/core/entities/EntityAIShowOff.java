/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;

/** Once in a while the boss stops in the middle of the fight and whirls his bows around like a gunslinger. */
public class EntityAIShowOff extends EntityAIBase
{

    private static final int LENGTH = 70;
    private static final int PAUSE = 600;

    private final EntitySkeletonBoss boss;
    private int chance = 250;
    private int notBefore = 100;
    private int ticks;

    public EntityAIShowOff(EntitySkeletonBoss boss)
    {
        this.boss = boss;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute()
    {
        EntityLivingBase target = this.boss.getAttackTarget();
        return target != null && this.boss.ticksExisted >= this.notBefore && this.boss.getRNG().nextInt(this.chance) == 0 && this.isFree()
            && this.boss.getEntitySenses().canSee(target);
    }

    @Override
    public boolean shouldContinueExecuting()
    {
        return this.ticks < LENGTH && this.isFree();
    }

    private boolean isFree()
    {
        return !this.boss.isBeingRidden() && this.boss.throwTimer + this.boss.postThrowDelay == 0;
    }

    @Override
    public void startExecuting()
    {
        this.ticks = 0;
        this.boss.getNavigator().clearPath();
        this.boss.setShowingOff(true);
    }

    @Override
    public void updateTask()
    {
        this.ticks++;
        EntityLivingBase target = this.boss.getAttackTarget();
        if (target != null)
        {
            this.boss.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
        }
    }

    @Override
    public void resetTask()
    {
        this.notBefore = this.boss.ticksExisted + PAUSE;
        this.boss.setShowingOff(false);
    }
}
