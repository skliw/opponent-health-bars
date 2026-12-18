package com.opponenthealthbars;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.lang.reflect.Proxy;
import net.runelite.api.NPC;
import net.runelite.api.gameval.NpcID;
import org.junit.Test;

public class RaidBossesTest
{
	private final OpponentTracker tracker = new OpponentTracker(null, null, null);
	private final RaidBosses bosses = new RaidBosses(tracker);

	private int id = NpcID.VERZIK_PHASE1;
	private boolean npcDead;
	private final NPC npc = (NPC) Proxy.newProxyInstance(NPC.class.getClassLoader(), new Class<?>[]{NPC.class},
		(proxy, method, args) ->
		{
			switch (method.getName())
			{
				case "getId":
					return id;
				case "isDead":
					return npcDead;
				case "hashCode":
					return 1;
				case "equals":
					return proxy == args[0];
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		});

	@Test
	public void mainBossesOnly()
	{
		assertTrue(RaidBosses.isBoss(NpcID.OLM_HEAD));
		assertTrue(RaidBosses.isBoss(NpcID.TOB_BLOAT_HARD));
		assertFalse(RaidBosses.isBoss(NpcID.RAIDS_SKELETONMYSTIC_A));
		assertFalse(RaidBosses.isBoss(NpcID.TOB_NYLOCAS_FIGHTING_MELEE));
		assertFalse(RaidBosses.isBoss(NpcID.VERZIK_INITIAL));
	}

	@Test
	public void untouchedBossShowsUntilItLeaves()
	{
		bosses.onSpawn(npc);
		bosses.keepShowing();
		assertTrue(tracker.getOpponents().iterator().next().isShowable());

		bosses.onDespawn(npc);
		tracker.onDespawn(npc);
		bosses.keepShowing();
		assertFalse(tracker.isTracked(npc));
	}

	@Test
	public void deadBossStaysGoneUntilItsNextPhase()
	{
		bosses.onSpawn(npc);
		bosses.keepShowing();
		npcDead = true;
		tracker.getOpponents().iterator().next().checkDead(1);
		bosses.keepShowing();

		// Its bar times out, and doesn't come back at full health
		tracker.onDespawn(npc);
		npcDead = false;
		bosses.keepShowing();
		assertFalse(tracker.isTracked(npc));

		id = NpcID.VERZIK_PHASE2;
		bosses.onChanged(npc, true);
		bosses.keepShowing();
		assertTrue(tracker.isTracked(npc));
	}

	@Test
	public void newPhaseReplacesABarStillShowingDead()
	{
		bosses.onSpawn(npc);
		bosses.keepShowing();
		npcDead = true;
		tracker.getOpponents().iterator().next().checkDead(1);
		npcDead = false;

		id = NpcID.VERZIK_PHASE2;
		bosses.onChanged(npc, true);
		bosses.keepShowing();
		assertEquals(1, tracker.getOpponents().size());
		assertFalse(tracker.isTrackedDead(npc));
	}
}
