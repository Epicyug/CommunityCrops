# CommunityCrops

CNIT 355 Final Project - Aarav Samal, Yug Patel, Nihal Alluru - December 2026

CommunityCrops is an Android app that connects local farms with people nearby who want to buy from them. Buyers can see farms on a map, search for produce, put items from different farms in one cart, pick pickup or delivery for each farm, and check out. Farmers get their own screens to add farms, list produce, change stock and handle orders.

## Contents

1. Features
2. Installing and running
3. Test accounts
4. How to use the app
5. Project structure
6. Backend and database
7. Outside code and libraries
8. Known limitations
9. Team

## 1. Features

- Map of nearby farms (OpenStreetMap, no API key needed) and a list of everything in stock
- Search by farm name or produce
- One cart for multiple farms, with pickup or delivery chosen per farm
- Stock is checked again at checkout, so two people can't buy the last item
- Auto-buy: request sold-out produce and it gets ordered automatically when the farmer restocks it
- Simulated payment step (no card is charged)
- Buyer and farmer accounts see different screens
- Farmers can add a farm by address (it gets turned into a map pin), add and edit produce, update stock, and mark orders ready, picked up / delivered, or cancelled
- Settings: light/dark theme, currency, default delivery, distance limit, miles or km, use phone location

## 2. Installing and running

**Option A - install the APK**

1. Copy `CommunityCrops.apk` to an Android phone (Android 6.0 or newer) or drag it onto a running emulator.
2. Open it and allow installing from unknown sources if asked.
3. The phone needs internet, since all data is on Supabase.

**Option B - build from source**

1. Open the `CC` folder in Android Studio.
2. Set the Gradle JDK to 17 or newer (Settings > Build, Execution, Deployment > Build Tools > Gradle).
3. Let Gradle sync, then run the `app` configuration on an emulator or phone.

From the command line: `./gradlew assembleDebug` builds `app/build/outputs/apk/debug/app-debug.apk`.

The app already points to our Supabase project, so there is no server to set up.

## 3. Test accounts

Password for all of them: `CommunityCrops-Demo1!`

| Email | Role |
|---|---|
| demo.buyer@communitycrops.test | Buyer |
| maria.lopez@communitycrops.test | Farmer (Wabash Valley Orchard, Prophetstown Greens) |
| james.carter@communitycrops.test | Farmer (Tippecanoe Berry Farm) |
| priya.shah@communitycrops.test | Farmer (Sugar Creek Dairy, Harvest Moon Acres) |
| tom.becker@communitycrops.test | Farmer (Wildcat Creek Farm) |
| linda.nguyen@communitycrops.test | Farmer |

You can also make a new account on the sign up screen and pick buyer or farmer.

## 4. How to use the app

**Buyer**

1. Log in as the demo buyer. The home tab shows the farm map and everything in stock.
2. Tap a pin once to see the farm name, tap it again to open the farm page.
3. Use the search tab to find a farm or a product.
4. Tap "Add to cart" on any item. Add items from two different farms.
5. Open the cart tab, choose pickup or delivery for each farm, and tap checkout, then pay.
6. The account tab shows your orders and any waiting auto-buy requests.
7. For sold-out items, tap "Auto-buy" and enter how many you want.

**Farmer**

1. Log in as a farmer. The home screen lists your farms.
2. Add a farm by typing its name and address.
3. Open a farm to add produce or change price and stock. Raising stock on a sold-out item fills any waiting auto-buy requests.
4. Open orders to mark your part of an order ready, then picked up or delivered, or cancel it. Cancelling puts the stock back on sale.

**Settings tab (buyer)** - theme, currency, deliver by default, how far away farms can be, miles or km, and whether to use your location (if off, distance is measured from Lafayette, IN).

## 5. Project structure

```
CC/
  app/src/main/java/com/example/cc/
    loadingScreen, loginPage, registerPage    start, login and sign up
    MainPage, BottomNav, TabFragment          buyer screen with the fixed nav bar
    HomeTab, SearchTab, CartTab,
    AccountTab, SettingsTab                   the five buyer tabs
    farmExample                               farm page for buyers
    farmerHomePage, farmerFarmPage,
    farmerOrdersPage                          farmer screens
    ListingAdapter                            produce list rows
    AppNavigator, CommunityCropsApp           routing by role, theme on start
    data/
      SupabaseClient                          all network calls
      SessionManager                          saved login
      AppSettings                             saved settings
      Models, Json, ShopActions               data classes and helpers
  app/src/main/res/                           layouts, colors, icons
  supabase/migrations/                        database SQL (run in order)
  supabase/seed.sql                           demo accounts, farms and produce
```

## 6. Backend and database

We used Supabase (hosted Postgres + Auth). The app talks to it directly over HTTPS, so there is no separate server.

Tables:

| Table | Holds |
|---|---|
| profiles | name, email, buyer or farmer role |
| farms | owner, address, coordinates |
| produce_listings | product, unit, price, stock |
| cart_items | each buyer's cart |
| orders | buyer, status, payment status, auto-buy flag |
| order_items | products in an order and the price at checkout |
| order_farms | each farm's part of an order: pickup/delivery and status |
| restock_requests | waiting auto-buy requests |

SQL files:

- `001_schema.sql` - tables
- `002_functions.sql` - sign up trigger, `checkout()`, `pay_order()`, `request_restock()`, auto-buy trigger
- `003_rls.sql` - 17 row level security policies (buyers only see their own carts/orders, farmers only edit their own farms)
- `004_private_helpers.sql` - moves helper functions out of the public API
- `005_complete_orders.sql` - marks an order complete when every farm is done
- `006_restore_stock_on_cancel.sql` - puts stock back when a farm cancels
- `seed.sql` - demo data

Checkout runs as one database function that locks the stock rows, so stock can't oversell.

## 7. Outside code and libraries

| What | Used for | Source |
|---|---|---|
| osmdroid 6.1.20 | map view | https://github.com/osmdroid/osmdroid |
| OpenStreetMap tiles | map images | https://www.openstreetmap.org/copyright |
| OkHttp 4.12 | HTTP requests | https://square.github.io/okhttp/ |
| Gson 2.11 | JSON parsing | https://github.com/google/gson |
| AndroidX AppCompat, ConstraintLayout, Material Components | UI | https://developer.android.com/jetpack/androidx |
| Supabase | database, auth, REST API | https://supabase.com/docs |
| Fenix font | app title font | Google Fonts, SIL Open Font License |
| Android Studio project template | Gradle files, launcher icons | Android Studio |

Each Java file has a header comment that says what it does and which library or docs it is based on.

## 8. Known limitations

- Payment is simulated, no real card processing (Stripe was planned but not done)
- No push notifications when an auto-buy order is placed
- No delivery fee or delivery address yet
- Currency conversion uses fixed rates, payment is always in US dollars
- Needs an internet connection

## 9. Team

- Aarav Samal
- Yug Patel
- Nihal Alluru
