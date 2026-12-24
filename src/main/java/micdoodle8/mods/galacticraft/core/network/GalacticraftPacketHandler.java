/*
 * Copyright (c) 2026 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.INetHandler;
import net.minecraft.world.World;

import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.relauncher.Side;

import lombok.Getter;
import lombok.Setter;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Queues;

import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

@Sharable
public class GalacticraftPacketHandler extends SimpleChannelInboundHandler<IPacket>
{

    private final Map<Side, Map<Integer, Queue<PacketPlayerPair>>> packetMap;

    public GalacticraftPacketHandler()
    {
        Map<Side, Map<Integer, Queue<PacketPlayerPair>>> map = new HashMap<>();
        for (Side side : Side.values())
        {
            Map<Integer, Queue<PacketPlayerPair>> sideMap = new ConcurrentHashMap<>();
            map.put(side, sideMap);
        }

        this.packetMap = ImmutableMap.copyOf(map);
        if (GCCoreUtil.getEffectiveSide() == Side.CLIENT)
        {
            TickHandlerClient.addPacketHandler(this);
        }
        TickHandlerServer.addPacketHandler(this);
    }

    public void unload(World world)
    {
        Side side = world.isRemote ? Side.CLIENT : Side.SERVER;
        int dimId = GCCoreUtil.getDimensionID(world);
        Queue<PacketPlayerPair> queue = this.getQueue(side, dimId);
        queue.clear();
    }

    public void tick(World world)
    {
        PacketPlayerPair pair;
        Side side = world.isRemote ? Side.CLIENT : Side.SERVER;
        int dimID = GCCoreUtil.getDimensionID(world);
        Queue<PacketPlayerPair> queue = this.getQueue(side, dimID);
        while ((pair = queue.poll()) != null)
        {
            switch (side)
            {
                case CLIENT:
                    pair.getPacket().handleClientSide(pair.getPlayer());
                    break;
                case SERVER:
                    pair.getPacket().handleServerSide(pair.getPlayer());
                    break;
            }
        }
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, IPacket msg)
    {
        INetHandler netHandler = ctx.channel().attr(NetworkRegistry.NET_HANDLER).get();
        Side side = ctx.channel().attr(NetworkRegistry.CHANNEL_SOURCE).get();
        EntityPlayer player = GalacticraftCore.proxy.getPlayerFromNetHandler(netHandler);

        if (player == null)
        {
            return;
        }

        if (side != null)
        {
            this.getQueue(side, msg.getDimensionID()).add(new PacketPlayerPair(msg, player));
        }
    }

    private Queue<PacketPlayerPair> getQueue(Side side, int dimID)
    {
        Map<Integer, Queue<PacketPlayerPair>> map = this.packetMap.get(side);
        if (!map.containsKey(dimID))
        {
            map.put(dimID, Queues.newConcurrentLinkedQueue());
        }
        return map.get(dimID);
    }

    @Setter
    @Getter
    private static final class PacketPlayerPair
    {

        private IPacket packet;
        private EntityPlayer player;

        public PacketPlayerPair(IPacket packet, EntityPlayer player)
        {
            this.packet = packet;
            this.player = player;
        }

    }
}
