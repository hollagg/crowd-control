/*
 * Copyright (c) 2026, HP
 * Copyright (c) 2023, mezettle
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *   list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *   this list of conditions and the following disclaimer in the documentation
 *   and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.crowdcontrol;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;

/**
 * Draws outlines around players and thralls while Crowd Control is enabled.
 * Adapted from Player Highlighter's PlayerHighlighterOverlay by mezettle.
 */
public class CrowdControlOverlay extends Overlay
{
	private final Client client;
	private final CrowdControlConfig config;
	private final CrowdControlPlugin plugin;
	private final ModelOutlineRenderer modelOutlineRenderer;

	@Inject
	private CrowdControlOverlay(Client client, CrowdControlConfig config, CrowdControlPlugin plugin, ModelOutlineRenderer modelOutlineRenderer)
	{
		this.client = client;
		this.config = config;
		this.plugin = plugin;
		this.modelOutlineRenderer = modelOutlineRenderer;

		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final Player localPlayer = client.getLocalPlayer();
		if (localPlayer == null)
		{
			return null;
		}

		final WorldPoint localLocation = localPlayer.getWorldLocation();
		if (localLocation == null)
		{
			return null;
		}

		final int borderWidth = config.borderWidth();
		final int borderFeather = config.borderFeather();
		final int highlightRadius = config.highlightRadius();

		if (config.outlinePlayers())
		{
			for (Player player : client.getPlayers())
			{
				if (player == localPlayer)
				{
					continue;
				}

				final WorldPoint playerLocation = player.getWorldLocation();
				if (playerLocation == null)
				{
					continue;
				}

				final int distance = localLocation.distanceTo(playerLocation);
				if (distance == 0)
				{
					modelOutlineRenderer.drawOutline(player, borderWidth, config.underfootColor(), borderFeather);
				}
				else if (distance <= highlightRadius)
				{
					final Color color = colorFor(plugin.getPlayerGroup(player));
					modelOutlineRenderer.drawOutline(player, borderWidth, color, borderFeather);
				}
			}

			if (config.highlightSelf())
			{
				modelOutlineRenderer.drawOutline(localPlayer, borderWidth, config.selfColor(), borderFeather);
			}
		}

		if (config.outlineThralls())
		{
			final Color thrallColor = config.thrallColor();
			for (NPC npc : client.getNpcs())
			{
				if (npc == null || !plugin.isThrall(npc))
				{
					continue;
				}

				final WorldPoint npcLocation = npc.getWorldLocation();
				if (npcLocation == null)
				{
					continue;
				}

				if (localLocation.distanceTo(npcLocation) <= highlightRadius)
				{
					modelOutlineRenderer.drawOutline(npc, borderWidth, thrallColor, borderFeather);
				}
			}
		}

		return null;
	}

	private Color colorFor(PlayerGroup group)
	{
		switch (group)
		{
			case PARTY:
				return config.partyColor();
			case FRIEND:
				return config.friendsColor();
			case FRIENDS_CHAT:
				return config.friendsChatColor();
			case CLAN:
				return config.clanColor();
			case IGNORED:
				return config.ignoredColor();
			default:
				return config.outlineColor();
		}
	}
}
