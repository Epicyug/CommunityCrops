# CommunityCrops

Android app for CNIT 355. It connects local farms with people nearby who want to buy from them.

Buyers can see farms on a map, search for produce, put items from different farms in one cart, pick pickup or delivery for each farm, and check out. Farmers get their own screens to add farms, list produce, change stock and handle orders.

## What it does

- Map of farms using OpenStreetMap (osmdroid), so no API key is needed
- Search by farm or by produce
- One cart for multiple farms, pickup or delivery per farm
- Stock is checked at checkout so you can't buy something that sold out
- Auto-buy: if something is sold out you can ask to get it automatically when it's restocked
- Fake payment screen (nothing is actually charged)
- Buyer and farmer accounts see different screens
- Farmers can add a farm by address, add/edit produce, update stock, and mark orders ready, done or cancelled

## Backend

We used Supabase for login and the database (Postgres). The SQL is in the `supabase` folder:

- `migrations/001_schema.sql` - tables
- `migrations/002_functions.sql` - checkout, payment, restock and auto-buy
- `migrations/003_rls.sql` and `004_private_helpers.sql` - row level security
- `migrations/005_complete_orders.sql` - marks an order done when every farm finishes
- `migrations/006_restore_stock_on_cancel.sql` - puts stock back if a farm cancels
- `seed.sql` - test accounts, 8 farms and their produce

The app already points at our Supabase project so you don't have to set anything up.

## Running it

1. Open the project in Android Studio
2. Make sure Gradle is using JDK 17 or newer
3. Run `app` on an emulator or a phone (Android 6.0+)

## Test accounts

Password for all of them is `CommunityCrops-Demo1!`

- demo.buyer@communitycrops.test (buyer)
- james.carter@communitycrops.test (farmer)
- maria.lopez@communitycrops.test (farmer)
- priya.shah@communitycrops.test (farmer)
- tom.becker@communitycrops.test (farmer)
- linda.nguyen@communitycrops.test (farmer)
