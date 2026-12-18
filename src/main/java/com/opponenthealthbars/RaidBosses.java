package com.opponenthealthbars;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.NPC;
import net.runelite.api.gameval.NpcID;

/**
 * The main bosses of the Chambers of Xeric and the Theatre of Blood that are nearby, for "Always show in raids": their
 * bars stay up while the player isn't attacking. The Tombs of Amascut and the Fractured Archive use the game's own boss
 * bar, which already lasts the whole fight. Client thread only.
 */
@Singleton
class RaidBosses
{
	// Forms where the boss is fought or waiting. Left out are the forms it has while spawning, dying or between phases,
	// when its health means nothing
	private static final Set<Integer> IDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
		// Chambers of Xeric
		NpcID.RAIDS_TEKTON_WAITING, NpcID.RAIDS_TEKTON_WALKING_STANDARD, NpcID.RAIDS_TEKTON_FIGHTING_STANDARD,
		NpcID.RAIDS_TEKTON_WALKING_ENRAGED, NpcID.RAIDS_TEKTON_FIGHTING_ENRAGED, NpcID.RAIDS_TEKTON_HAMMERING,
		NpcID.RAIDS_VASANISTIRIO_DORMANT, NpcID.RAIDS_VASANISTIRIO_WALKING, NpcID.RAIDS_VASANISTIRIO_HEALING,
		NpcID.RAIDS_VESPULA_FLYING, NpcID.RAIDS_VESPULA_ENRAGED, NpcID.RAIDS_VESPULA_WALKING,
		NpcID.RAIDS_VANGUARD_DORMANT, NpcID.RAIDS_VANGUARD_WALKING, NpcID.RAIDS_VANGUARD_MELEE,
		NpcID.RAIDS_VANGUARD_RANGED, NpcID.RAIDS_VANGUARD_MAGIC,
		NpcID.RAIDS_DOGODILE_SUBMERGED, NpcID.RAIDS_DOGODILE_JUNIOR, NpcID.RAIDS_DOGODILE,
		NpcID.RAIDS_ICEDEMON_NONCOMBAT, NpcID.RAIDS_ICEDEMON_COMBAT,
		NpcID.OLM_HAND_RIGHT, NpcID.OLM_HEAD, NpcID.OLM_HAND_LEFT,
		// Theatre of Blood: normal, entry (story) and hard mode
		NpcID.TOB_MAIDEN_100, NpcID.TOB_MAIDEN_70, NpcID.TOB_MAIDEN_50, NpcID.TOB_MAIDEN_30,
		NpcID.TOB_MAIDEN_100_STORY, NpcID.TOB_MAIDEN_70_STORY, NpcID.TOB_MAIDEN_50_STORY, NpcID.TOB_MAIDEN_30_STORY,
		NpcID.TOB_MAIDEN_100_HARD, NpcID.TOB_MAIDEN_70_HARD, NpcID.TOB_MAIDEN_50_HARD, NpcID.TOB_MAIDEN_30_HARD,
		NpcID.TOB_BLOAT, NpcID.TOB_BLOAT_STORY, NpcID.TOB_BLOAT_HARD,
		NpcID.NYLOCAS_BOSS_MELEE, NpcID.NYLOCAS_BOSS_MAGIC, NpcID.NYLOCAS_BOSS_RANGED,
		NpcID.NYLOCAS_BOSS_MELEE_STORY, NpcID.NYLOCAS_BOSS_MAGIC_STORY, NpcID.NYLOCAS_BOSS_RANGED_STORY,
		NpcID.NYLOCAS_BOSS_MELEE_HARD, NpcID.NYLOCAS_BOSS_MAGIC_HARD, NpcID.NYLOCAS_BOSS_RANGED_HARD,
		NpcID.TOB_SOTETSEG_NONCOMBAT, NpcID.TOB_SOTETSEG_COMBAT,
		NpcID.TOB_SOTETSEG_NONCOMBAT_STORY, NpcID.TOB_SOTETSEG_COMBAT_STORY,
		NpcID.TOB_SOTETSEG_NONCOMBAT_HARD, NpcID.TOB_SOTETSEG_COMBAT_HARD,
		NpcID.TOB_XARPUS_COMBAT, NpcID.TOB_XARPUS_COMBAT_STORY, NpcID.TOB_XARPUS_COMBAT_HARD,
		NpcID.VERZIK_PHASE1, NpcID.VERZIK_PHASE2, NpcID.VERZIK_PHASE3,
		NpcID.VERZIK_PHASE1_STORY, NpcID.VERZIK_PHASE2_STORY, NpcID.VERZIK_PHASE3_STORY,
		NpcID.VERZIK_PHASE1_HARD, NpcID.VERZIK_PHASE2_HARD, NpcID.VERZIK_PHASE3_HARD)));

	private final OpponentTracker tracker;
	private final Set<NPC> nearby = new HashSet<>();
	// Bosses seen dead: once their bar has gone it must not come back at full health
	private final Set<NPC> dead = new HashSet<>();

	@Inject
	RaidBosses(OpponentTracker tracker)
	{
		this.tracker = tracker;
	}

	static boolean isBoss(int npcId)
	{
		return IDS.contains(npcId);
	}

	void onSpawn(NPC npc)
	{
		if (isBoss(npc.getId()))
		{
			nearby.add(npc);
		}
	}

	/**
	 * The NPC has changed form, as bosses do between phases. One that was dead and is now in a fighting form has started
	 * a new phase.
	 *
	 * @param showing whether bosses always show, so the new phase's bar starts straight away
	 */
	void onChanged(NPC npc, boolean showing)
	{
		if (!isBoss(npc.getId()))
		{
			nearby.remove(npc);
			return;
		}
		nearby.add(npc);
		if (!npc.isDead())
		{
			dead.remove(npc);
			if (showing)
			{
				tracker.forgetDead(npc);
			}
		}
	}

	void onDespawn(NPC npc)
	{
		nearby.remove(npc);
		dead.remove(npc);
	}

	void clear()
	{
		nearby.clear();
		dead.clear();
	}

	/**
	 * Keep every living boss nearby tracked, as if it were being fought.
	 */
	void keepShowing()
	{
		for (NPC npc : nearby)
		{
			if (npc.isDead() || tracker.isTrackedDead(npc))
			{
				dead.add(npc);
			}
			else if (tracker.isTracked(npc))
			{
				dead.remove(npc);
				tracker.keepShowing(npc);
			}
			else if (!dead.contains(npc))
			{
				tracker.keepShowing(npc);
			}
		}
	}
}
