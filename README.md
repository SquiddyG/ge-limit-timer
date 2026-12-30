# GE Limit Timer

A small RuneLite plugin that displays estimated buy-limit reset countdowns directly on GE buy offers.

## Status

Version 0.1.0 is ready for manual in-game testing. **Not submitted to the RuneLite Plugin Hub.**

## What it shows

- On the main offer grid: a compact label such as **Reset ~2:14**, centred on the buy offer's progress bar.
- On an individual buy offer's status screen: **Buy limit resets in ~2:14** under the item description.
- If no timing record exists: **Reset: unknown**. It never creates a guessed four-hour countdown for an old offer.
- Expired countdowns disappear. Sell offers and empty slots have no labels.

Completed or cancelled buy offers retain their label until collected. The timer belongs to the item, not the offer slot, so replacing or repricing an offer does not deliberately restart it.

## Timing source and limitations

This plugin depends on RuneLite's standard **Grand Exchange** plugin and reads its per-account buy-limit reset records. Keep its **Enable GE limit reset timer** option enabled so it records purchases. RuneLite manages recording and saving those timestamps; GE Limit Timer only displays them and never changes them. The Plugin Dependency mechanism enables the standard plugin when necessary.

The `~` marks an estimate. This is the same locally observed timing information used by RuneLite, not an authoritative countdown supplied by Jagex. Purchases on mobile, another client, or while tracking was unavailable can make records incomplete or inaccurate. A missing record does not mean your limit is available. This plugin cannot recover an exact earlier purchase time or combine all shared-limit item variants.

Separate-economy worlds (including Hardcore, Deadman, seasonal and beta worlds) are excluded because the standard records do not separate those economies. This initial version targets ordinary OSRS worlds. Display placement still needs testing in the live game across client layouts and UI scaling.

## No extra account or service

No external account, API key, web service, price feed or subscription. The plugin makes no network requests and saves no separate trading history. RuneLite may sync its standard GE settings/timestamps if you already use RuneLite settings sync.

## Build and test

Requires JDK 11. The Gradle wrapper is included.

```sh
./gradlew build
./gradlew run
```

On Windows, use `gradlew.bat build` and `gradlew.bat run`. The launcher opens a normal RuneLite development client; login is manual and uses the regular game servers. The plugin does not place, modify, cancel or collect offers.

Automated tests cover timer formatting/expiry, unknown data, buy/sell filtering, offer selection and progress-bar positioning.

Manual checklist before release:

- Enable **GE Limit Timer** in the development client and confirm the standard **Grand Exchange** plugin is enabled.
- Open an active buy offer with an existing RuneLite timer; check the individual status screen and the main offer grid.
- Verify the correct item/timer when clicking between offers and moving the mouse over other slots.
- Observe an ordinary purchase and confirm its record appears without restarting the client.
- Check missing records show unknown, expired timers disappear, and sells/empty slots stay clear.
- Reprice or move an offer and confirm a known running timer is retained.
- Relog, restart and switch accounts; check the standard account-specific records are used.
- Check fixed/resizable layouts and UI scaling; ensure labels do not cover important offer controls.
- Disable the plugin; confirm its labels disappear and the native GE interface remains unchanged.

Plugin Hub submission will wait for manual testing and the repository owner's request.
