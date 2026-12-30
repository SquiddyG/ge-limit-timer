package com.squiddyg.gelimittimer;

import java.time.Instant;
import org.junit.Test;
import static org.junit.Assert.*;

public class LimitTimerTextTest
{
	private final Instant now = Instant.parse("2026-12-29T12:00:00Z");

	@Test
	public void formatsTheBuyLimitCountdownRatherThanOfferAge()
	{
		assertEquals("Reset ~2:14", LimitTimerText.format(now.plusSeconds(2 * 3600 + 14 * 60), now, true));
		assertEquals("Buy limit resets in ~2:14", LimitTimerText.format(now.plusSeconds(2 * 3600 + 14 * 60), now, false));
		assertEquals("Reset ~4:00", LimitTimerText.format(now.plusSeconds(4 * 3600), now, true));
	}

	@Test
	public void roundsUpFractionalMinutesAndNeverShowsZeroBeforeReset()
	{
		assertEquals("Reset ~0:02", LimitTimerText.format(now.plusMillis(60_100), now, true));
		assertEquals("Reset ~0:01", LimitTimerText.format(now.plusSeconds(60), now, true));
		assertEquals("Reset ~0:01", LimitTimerText.format(now.plusNanos(1), now, true));
	}

	@Test
	public void expiredTimersDisappear()
	{
		assertNull(LimitTimerText.format(now, now, true));
		assertNull(LimitTimerText.format(now.minusSeconds(10), now, false));
	}

	@Test
	public void missingOrImpossibleTimestampsAreUnknown()
	{
		assertEquals("Reset: unknown", LimitTimerText.format(null, now, true));
		assertEquals("Buy limit reset: unknown", LimitTimerText.format(null, now, false));
		assertEquals("Reset: unknown", LimitTimerText.format(now.plusSeconds(5 * 3600), now, true));
	}
}
