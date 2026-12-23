/*
 * Copyright (c) 2026, HP
 * Copyright (c) 2018, Lotto <https://github.com/devLotto>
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

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableSet;
import com.google.inject.Provides;
import java.util.Set;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Renderable;
import net.runelite.api.gameval.NpcID;
import net.runelite.client.callback.Hooks;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.party.PartyService;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

/**
 * While enabled, hides players and thralls according to the configured hiding
 * options and draws colored outlines around players and thralls so they stay
 * visible.
 *
 * The player hiding logic is adapted from RuneLite's Entity Hider plugin
 * (net.runelite.client.plugins.entityhider.EntityHiderPlugin), and the outline
 * rendering is adapted from the Player Highlighter plugin by mezettle.
 */
@Slf4j
@PluginDescriptor(
	name = "Crowd Control",
	description = "Hides players, groups and thralls while keeping outlines visible",
	tags = {"hide", "players", "outline", "highlight", "crowd", "thralls", "visibility"},
	enabledByDefault = true
)
public class CrowdControlPlugin extends Plugin
{
	private static final Set<Integer> THRALL_IDS = ImmutableSet.of(
		NpcID.ARCEUUS_THRALL_GHOST_LESSER, NpcID.ARCEUUS_THRALL_SKELETON_LESSER, NpcID.ARCEUUS_THRALL_ZOMBIE_LESSER,
		NpcID.ARCEUUS_THRALL_GHOST_SUPERIOR, NpcID.ARCEUUS_THRALL_SKELETON_SUPERIOR, NpcID.ARCEUUS_THRALL_ZOMBIE_SUPERIOR,
		NpcID.ARCEUUS_THRALL_GHOST_GREATER, NpcID.ARCEUUS_THRALL_SKELETON_GREATER, NpcID.ARCEUUS_THRALL_ZOMBIE_GREATER,
		NpcID.THRALL_IMP_MAGIC_LESSER, NpcID.THRALL_IMP_RANGED_LESSER, NpcID.THRALL_IMP_MELEE_LESSER,
		NpcID.THRALL_IMP_MAGIC_SUPERIOR, NpcID.THRALL_IMP_RANGED_SUPERIOR, NpcID.THRALL_IMP_MELEE_SUPERIOR,
		NpcID.THRALL_IMP_MAGIC_GREATER, NpcID.THRALL_IMP_RANGED_GREATER, NpcID.THRALL_IMP_MELEE_GREATER
	);

	@Inject
	private Client client;

	@Inject
	private Hooks hooks;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private PartyService partyService;

	@Inject
	private CrowdControlConfig config;

	@Inject
	private CrowdControlOverlay overlay;

	private boolean hide2D;
	private boolean hideOthers;
	private boolean hideFriends;
	private boolean hidePartyMembers;
	private boolean hideClanMembers;
	private boolean hideFriendsChatMembers;
	private boolean hideIgnoredPlayers;
	private boolean hideLocalPlayer;
	private boolean hideThralls;

	private final Hooks.RenderableDrawListener drawListener = this::shouldDraw;

	@Provides
	CrowdControlConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(CrowdControlConfig.class);
	}

	@Override
	protected void startUp()
	{
		updateConfig();

		hooks.registerRenderableDrawListener(drawListener);
		overlayManager.add(overlay);
		log.debug("Crowd Control started");
	}

	@Override
	protected void shutDown()
	{
		hooks.unregisterRenderableDrawListener(drawListener);
		overlayManager.remove(overlay);
		log.debug("Crowd Control stopped");
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged e)
	{
		if (e.getGroup().equals(CrowdControlConfig.GROUP))
		{
			updateConfig();
		}
	}

	private void updateConfig()
	{
		hide2D = config.hide2D();

		hideOthers = config.hideOthers();
		hideFriends = config.hideFriends();
		hidePartyMembers = config.hidePartyMembers();
		hideClanMembers = config.hideClanMembers();
		hideFriendsChatMembers = config.hideFriendsChatMembers();
		hideIgnoredPlayers = config.hideIgnoredPlayers();
		hideLocalPlayer = config.hideLocalPlayer();
		hideThralls = config.hideThralls();
	}

	@VisibleForTesting
	boolean shouldDraw(Renderable renderable, boolean drawingUI)
	{
		if (renderable instanceof NPC)
		{
			NPC npc = (NPC) renderable;
			if (isThrall(npc))
			{
				return !isHidden(hideThralls, drawingUI);
			}
			return true;
		}

		if (!(renderable instanceof Player))
		{
			return true;
		}

		Player player = (Player) renderable;
		Player local = client.getLocalPlayer();

		if (player.getName() == null)
		{
			// group lookups below need a display name
			return true;
		}

		// Allow hiding local self in pvp, which is an established meta.
		// It is more advantageous than renderself due to being able to still render local player 2d
		if (player == local)
		{
			return !isHidden(hideLocalPlayer, drawingUI);
		}

		switch (getPlayerGroup(player))
		{
			case PARTY:
				return !isHidden(hidePartyMembers, drawingUI);
			case FRIEND:
				return !isHidden(hideFriends, drawingUI);
			case FRIENDS_CHAT:
				return !isHidden(hideFriendsChatMembers, drawingUI);
			case CLAN:
				return !isHidden(hideClanMembers, drawingUI);
			case IGNORED:
				return !isHidden(hideIgnoredPlayers, drawingUI);
			default:
				return !isHidden(hideOthers, drawingUI);
		}
	}

	boolean isThrall(NPC npc)
	{
		return THRALL_IDS.contains(npc.getId());
	}

	private boolean isHidden(boolean hideGroup, boolean drawingUI)
	{
		// 2D elements are only hidden alongside a hidden 3D model.
		return drawingUI ? hideGroup && hide2D : hideGroup;
	}

	PlayerGroup getPlayerGroup(Player player)
	{
		String name = player.getName();

		if (name != null && partyService.isInParty() && partyService.getMemberByDisplayName(name) != null)
		{
			return PlayerGroup.PARTY;
		}
		if (player.isFriend())
		{
			return PlayerGroup.FRIEND;
		}
		if (player.isFriendsChatMember())
		{
			return PlayerGroup.FRIENDS_CHAT;
		}
		if (player.isClanMember())
		{
			return PlayerGroup.CLAN;
		}
		if (name != null && client.getIgnoreContainer().findByName(name) != null)
		{
			return PlayerGroup.IGNORED;
		}

		return PlayerGroup.OTHERS;
	}
}
