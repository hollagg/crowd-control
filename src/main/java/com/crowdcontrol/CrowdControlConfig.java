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
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup(CrowdControlConfig.GROUP)
public interface CrowdControlConfig extends Config
{
	String GROUP = "crowd-control";

	@ConfigSection(
		name = "Hiding",
		description = "Which players and thralls are hidden while Crowd Control is enabled.",
		position = 1
	)
	String HIDING_SECTION = "hiding";

	@ConfigSection(
		name = "Outline style",
		description = "Outline toggles, size, feathering and radius for players and thralls.",
		position = 2
	)
	String STYLE_SECTION = "style";

	@ConfigSection(
		name = "Outline colors",
		description = "Outline color for each group of players and for thralls.",
		position = 3
	)
	String COLORS_SECTION = "colors";

	@ConfigItem(
		keyName = "hide2D",
		name = "Hide 2D",
		description = "Also hide 2D elements, such as overhead prayers, for any player whose model is hidden.",
		position = 1,
		section = HIDING_SECTION
	)
	default boolean hide2D()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideOthers",
		name = "Hide others",
		description = "Hide players that are not friends, party members, clan members, friends chat members or ignored players.",
		position = 2,
		section = HIDING_SECTION
	)
	default boolean hideOthers()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideFriends",
		name = "Hide friends",
		description = "Hide your friends.",
		position = 3,
		section = HIDING_SECTION
	)
	default boolean hideFriends()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hidePartyMembers",
		name = "Hide party members",
		description = "Hide members of your RuneLite party.",
		position = 4,
		section = HIDING_SECTION
	)
	default boolean hidePartyMembers()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideClanMembers",
		name = "Hide clan members",
		description = "Hide members of your clan.",
		position = 5,
		section = HIDING_SECTION
	)
	default boolean hideClanMembers()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideFriendsChatMembers",
		name = "Hide friends chat members",
		description = "Hide members of your friends chat.",
		position = 6,
		section = HIDING_SECTION
	)
	default boolean hideFriendsChatMembers()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideIgnoredPlayers",
		name = "Hide ignored players",
		description = "Hide players on your ignore list.",
		position = 7,
		section = HIDING_SECTION
	)
	default boolean hideIgnoredPlayers()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideLocalPlayer",
		name = "Hide local player",
		description = "Hide your own player's 3D model.",
		position = 8,
		section = HIDING_SECTION
	)
	default boolean hideLocalPlayer()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideThralls",
		name = "Hide thralls",
		description = "Hide Arceuus thralls.",
		position = 9,
		section = HIDING_SECTION
	)
	default boolean hideThralls()
	{
		return false;
	}

	@ConfigItem(
		keyName = "outlineColor",
		name = "Other players color",
		description = "Outline color for other players within the highlight radius.",
		position = 1,
		section = COLORS_SECTION
	)
	@Alpha
	default Color outlineColor()
	{
		return new Color(0, 0, 255, 100);
	}

	@ConfigItem(
		keyName = "friendsColor",
		name = "Friends color",
		description = "Outline color for friends within the highlight radius.",
		position = 2,
		section = COLORS_SECTION
	)
	@Alpha
	default Color friendsColor()
	{
		return new Color(0, 255, 255, 100);
	}

	@ConfigItem(
		keyName = "partyColor",
		name = "Party members color",
		description = "Outline color for party members within the highlight radius.",
		position = 3,
		section = COLORS_SECTION
	)
	@Alpha
	default Color partyColor()
	{
		return new Color(128, 0, 255, 100);
	}

	@ConfigItem(
		keyName = "clanColor",
		name = "Clan members color",
		description = "Outline color for clan members within the highlight radius.",
		position = 4,
		section = COLORS_SECTION
	)
	@Alpha
	default Color clanColor()
	{
		return new Color(255, 128, 0, 100);
	}

	@ConfigItem(
		keyName = "friendsChatColor",
		name = "Friends chat members color",
		description = "Outline color for friends chat members within the highlight radius.",
		position = 5,
		section = COLORS_SECTION
	)
	@Alpha
	default Color friendsChatColor()
	{
		return new Color(255, 0, 255, 100);
	}

	@ConfigItem(
		keyName = "ignoredColor",
		name = "Ignored players color",
		description = "Outline color for ignored players within the highlight radius.",
		position = 6,
		section = COLORS_SECTION
	)
	@Alpha
	default Color ignoredColor()
	{
		return new Color(128, 128, 128, 100);
	}

	@ConfigItem(
		keyName = "selfColor",
		name = "Self color",
		description = "Outline color for your own player.",
		position = 7,
		section = COLORS_SECTION
	)
	@Alpha
	default Color selfColor()
	{
		return new Color(0, 255, 0, 100);
	}

	@ConfigItem(
		keyName = "underfootColor",
		name = "Underfoot color",
		description = "Outline color for players standing underneath you.",
		position = 8,
		section = COLORS_SECTION
	)
	@Alpha
	default Color underfootColor()
	{
		return new Color(255, 0, 0, 100);
	}

	@ConfigItem(
		keyName = "thrallColor",
		name = "Thralls color",
		description = "Outline color for thralls within the highlight radius.",
		position = 9,
		section = COLORS_SECTION
	)
	@Alpha
	default Color thrallColor()
	{
		return new Color(255, 200, 0, 100);
	}

	@ConfigItem(
		keyName = "outlinePlayers",
		name = "Outline players",
		description = "Draw outlines around players. Turn off to hide players without drawing outlines.",
		position = 1,
		section = STYLE_SECTION
	)
	default boolean outlinePlayers()
	{
		return true;
	}

	@ConfigItem(
		keyName = "outlineThralls",
		name = "Outline thralls",
		description = "Draw outlines around thralls within the highlight radius.",
		position = 2,
		section = STYLE_SECTION
	)
	default boolean outlineThralls()
	{
		return false;
	}

	@ConfigItem(
		keyName = "borderWidth",
		name = "Outline border width",
		description = "Width of the outline around a player or thrall.",
		position = 3,
		section = STYLE_SECTION
	)
	@Range(min = 1)
	default int borderWidth()
	{
		return 3;
	}

	@ConfigItem(
		keyName = "borderFeather",
		name = "Outline feather",
		description = "Amount to feather the outline around a player or thrall.",
		position = 4,
		section = STYLE_SECTION
	)
	@Range(min = 0)
	default int borderFeather()
	{
		return 5;
	}

	@ConfigItem(
		keyName = "highlightRadius",
		name = "Highlight radius",
		description = "Players and thralls within this many tiles of you will be outlined.",
		position = 5,
		section = STYLE_SECTION
	)
	@Range(min = 0)
	default int highlightRadius()
	{
		return 3;
	}

	@ConfigItem(
		keyName = "highlightSelf",
		name = "Highlight self",
		description = "Outline your own player when outlines are enabled. If turned off and 2D is hidden, your player is completely invisible.",
		position = 6,
		section = STYLE_SECTION
	)
	default boolean highlightSelf()
	{
		return false;
	}
}
