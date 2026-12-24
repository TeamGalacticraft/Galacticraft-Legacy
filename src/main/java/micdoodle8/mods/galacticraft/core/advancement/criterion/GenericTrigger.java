/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.advancement.criterion;

import java.util.*;

import micdoodle8.mods.galacticraft.core.Constants;

import net.minecraft.advancements.ICriterionInstance;
import net.minecraft.advancements.ICriterionTrigger;
import net.minecraft.advancements.PlayerAdvancements;
import net.minecraft.advancements.critereon.AbstractCriterionInstance;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;

public abstract class GenericTrigger implements ICriterionTrigger<ICriterionInstance>
{
    private final ResourceLocation id;
    private final Map<PlayerAdvancements, Listeners> listeners = new HashMap<>();

    public GenericTrigger(String id)
    {
        super();
        this.id = new ResourceLocation(Constants.ASSET_PREFIX, id);
    }

    @Override
    public ResourceLocation getId()
    {
        return this.id;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, ICriterionTrigger.Listener<ICriterionInstance> listener)
    {
        Listeners listeners = this.listeners.get(playerAdvancements);

        if (listeners == null)
        {
            listeners = new Listeners(playerAdvancements);
            this.listeners.put(playerAdvancements, listeners);
        }

        listeners.add(listener);
    }

    @Override
    public void removeListener(PlayerAdvancements advancements, ICriterionTrigger.Listener<ICriterionInstance> listener)
    {
        Listeners listeners = this.listeners.get(advancements);

        if (listeners != null)
        {
            listeners.remove(listener);

            if (listeners.isEmpty())
            {
                this.listeners.remove(advancements);
            }
        }
    }

    @Override
    public void removeAllListeners(PlayerAdvancements advancements)
    {
        this.listeners.remove(advancements);
    }

    /**
     * Trigger.
     *
     * @param playerMP the player
     */
    public void trigger(EntityPlayerMP playerMP)
    {
        Listeners listeners = this.listeners.get(playerMP.getAdvancements());

        if (listeners != null)
        {
            listeners.trigger(playerMP);
        }
    }

    public abstract static class Instance extends AbstractCriterionInstance
    {

        public Instance(ResourceLocation resourceLocation)
        {
            super(resourceLocation);
        }

        public abstract boolean test(EntityPlayerMP player);
    }

    static class Listeners
    {

        private final PlayerAdvancements playerAdvancements;
        private final Set<ICriterionTrigger.Listener<ICriterionInstance>> listeners = new HashSet<>();

        public Listeners(PlayerAdvancements advancements)
        {
            this.playerAdvancements = advancements;
        }

        public boolean isEmpty()
        {
            return this.listeners.isEmpty();
        }

        public void add(ICriterionTrigger.Listener<ICriterionInstance> listener)
        {
            this.listeners.add(listener);
        }

        public void remove(ICriterionTrigger.Listener<ICriterionInstance> listener)
        {
            this.listeners.remove(listener);
        }

        public void trigger(EntityPlayerMP player)
        {
            List<Listener<ICriterionInstance>> list = null;

            for (ICriterionTrigger.Listener<ICriterionInstance> listener : this.listeners)
            {
                if (listener.getCriterionInstance() instanceof Instance)
                {
                    if (((Instance) listener.getCriterionInstance()).test(player))
                    {
                        if (list == null)
                        {
                            list = new ArrayList<>();
                        }

                        list.add(listener);
                    }
                }
            }

            if (list != null)
            {
                for (ICriterionTrigger.Listener<ICriterionInstance> listener1 : list)
                {
                    listener1.grantCriterion(this.playerAdvancements);
                }
            }
        }
    }
}
