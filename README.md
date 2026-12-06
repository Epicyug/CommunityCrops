# CommunityCrops

An Android app that connects local farms with nearby buyers. Buyers find farms on a map, fill one cart from several farms, choose pickup or delivery for each farm, and pay. Farmers manage their farms, produce and stock, and work through incoming orders.

## Features

- Map of nearby farms (Google Maps) and a list of everything in stock
- Search across farms and produce
- One cart across many farms, with pickup or delivery chosen per farm
- Only in-stock items can be bought; stock is checked again at checkout
- Auto-buy: ask to be ordered automatically when sold-out produce is restocked
- Fake payment step (no real card is charged)
- Separate buyer and farmer views, chosen by the account's role
- Farmers: add farms (address is turned into a map pin), add and edit produce, update stock, mark orders ready and picked up or delivered, or cancel their part
- Email and password accounts with Supabase Auth; data in Supabase (Postgres with row-level security)

## Run it

1. Install Android Studio and open this folder.
2. Use JDK 17 or newer for Gradle (Settings > Build Tools > Gradle > Gradle JDK).
3. Optional, for the map: in Google Cloud Console create an API key and turn on Maps SDK for Android, then add this line to `local.properties`:
   ```
   MAPS_API_KEY=your-key-here
   ```
   Without a key the app still works; the home screen shows a note where the map would be.
4. Run the `app` configuration on an emulator or phone (Android 6.0 or newer).

The app talks to a shared Supabase project that is already set up, so there is no server to start. Backend details, SQL files and the API calls are in [supabase/README.md](supabase/README.md).

## Demo accounts

Password for all of them: `CommunityCrops-Demo1!`

| Email | Role |
|---|---|
| demo.buyer@communitycrops.test | Buyer |
| james.carter@communitycrops.test | Farmer (Tippecanoe Berry Farm) |
| maria.lopez@communitycrops.test | Farmer |
| priya.shah@communitycrops.test | Farmer |
| tom.becker@communitycrops.test | Farmer |
| linda.nguyen@communitycrops.test | Farmer |

A step-by-step walkthrough for presenting the app is in [DEMO.md](DEMO.md).

## Project layout

| Path | What is there |
|---|---|
| `app/src/main/java/com/example/cc/` | Screens (one Activity per screen) |
| `app/src/main/java/com/example/cc/data/` | Supabase client, saved login, data models |
| `app/src/main/res/layout/` | Screen layouts |
| `supabase/` | Database schema, rules, functions and demo data |
