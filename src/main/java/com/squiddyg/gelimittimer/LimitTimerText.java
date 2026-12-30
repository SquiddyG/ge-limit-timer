package com.squiddyg.gelimittimer;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

final class LimitTimerText
{
	static String format(Instant reset, Instant now, boolean compact)
	{
		String prefix = compact ? "Reset " : "Buy limit resets in ";
		if (reset == null || reset.isAfter(now.plus(Duration.ofHours(4))))
		{
			return compact ? "Reset: unknown" : "Buy limit reset: unknown";
		}
		if (!reset.isAfter(now)) { return null; }
		// Round up so a running timer never says 0:00 before it expires.
		long millis = Duration.between(now, reset).toMillis();
		long minutes = (millis + 59_999) / 60_000;
		if (minutes == 0) { minutes = 1; }
		return prefix + "~" + String.format(Locale.ROOT, "%d:%02d", minutes / 60, minutes % 60);
	}
}
