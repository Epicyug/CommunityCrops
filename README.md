# CommunityCrops

CNIT 355 Final Project - Aarav Samal, Yug Patel, Nihal Alluru - December 2026

CommunityCrops is an Android application which provides connectivity between local farmers and people around them who wish to purchase produce. The buyers will be able to view the farms based on maps (using OpenStreetMap, without needing an API key), search for products, add products from various farms in one cart, select pickup or delivery option for each farm separately, and check out. On the other hand, the farmers have their own interface to add farms, add the available produce, modify stocks, and manage their orders.

## Contents

1. Features
2. Installation and execution
3. Test user accounts
4. Application usage guide
5. Project structure
6. Back end and database
7. Outside code and libraries
8. Limitations
9. Team

## 1. Features

- Maps of nearby farms (using OpenStreetMap, with no API key necessary), and a list of every available product.
- Search for farms or products either way.
- One shopping cart to include products from multiple farms. Pick the pickup or delivery method per farm.
- Stock of the selected products is checked again while checking out, hence ensuring no overselling occurs to multiple buyers simultaneously.
- Automatically purchase: Request any out-of-stock products, and once restocked, the system purchases it for you.
- Simulated payments (there are no payments involved, no card charges).
- Different interfaces for buyers and farmers, based on the role chosen at sign up.
- Farmers can add farms (the address is turned into a map pin), add and edit produce, update stock, and mark orders ready, picked up or delivered, or cancel them.
- Settings for theme, currency, default delivery, distance limit, miles or kilometers, and location.

## 2. Installation and execution

There are two ways that you can execute this program.

For option A, you should copy CommunityCrops.apk onto your Android device (version 6.0+), or drag it into the emulator. After doing so, open it and grant permission for installation if prompted. Note that it requires internet access, because all data resides in Supabase. The APK will not open on a Windows or Mac computer directly, it has to be installed on Android.

For option B, you may open the CC directory within Android Studio (File > Open) and configure the Gradle JDK version to 17+ (Settings > Build, Execution, Deployment > Build Tools > Gradle). Once synced, pick an emulator and build/run the app configuration with the green Run button.

Alternatively, if you are using terminal/command prompt: `gradlew assembleDebug` generates `app/build/outputs/apk/debug/app-debug.apk`. There isn't a need to set up any server, since the application points at our Supabase project.

## 3. Test user accounts

Password for all accounts: `CommunityCrops-Demo1!`

| Email | Role |
|---|---|
| demo.buyer@communitycrops.test | Buyer |
| maria.lopez@communitycrops.test | Farmer (Wabash Valley Orchard, Prophetstown Greens) |
| james.carter@communitycrops.test | Farmer (Tippecanoe Berry Farm) |
| priya.shah@communitycrops.test | Farmer (Sugar Creek Dairy, Harvest Moon Acres) |
| tom.becker@communitycrops.test | Farmer (Wildcat Creek Farm) |
| linda.nguyen@communitycrops.test | Farmer |

However, it is possible to register another account yourself and select whether it will be a buyer or a farmer.

## 4. Application usage guide

**Buyer**

The user account must log into the buyer demo account to view the system features.

1. In the home tab of the buyer account, the map will display all the farms along with their products available in stock.
2. Tapping on a pin once shows the farm name, and tapping it a second time opens up the farm page.
3. In the search tab, you may search the products and farms you want.
4. Clicking the "add to cart" option on the desired products adds those to your shopping cart. Select at least two farms' different products.
5. In the cart page, the buyer selects pickup/delivery for each farm and clicks check out, followed by paying for the selected products from various farms.
6. The account tab displays the buyer's orders and waiting auto-buy requests.
7. In cases where the item is out of stock, selecting the "auto-buy" option helps buyers place their requests with the number they want. Once the farmer restocks the item, the order is placed automatically, which is useful for items that sell quickly.

**Farmer**

1. Login as a farmer, where you see a list of all your farms.
2. To create a new farm, you enter the name and address of the farm.
3. After creating the farm, click on it to start adding the produce. You may increase the stock on any sold out item, fulfilling all auto buy orders for the product.
4. The incoming orders page allows marking orders ready, then picked up or delivered, and cancelling them. In case of cancellation, the items return into stock.

**Settings Tab (buyer)** – Theme selection, currency choice, automatic deliveries selection, maximum distance for the farms available (miles or kilometers), using geolocation data or using Lafayette, Indiana as base point.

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
    AppNavigator, CommunityCropsApp           sends users to the right screens, sets theme
    data/
      SupabaseClient                          all network calls
      SessionManager                          saved login
      AppSettings                             saved settings
      Models, Json, ShopActions               data classes and helpers
  app/src/main/res/                           layouts, colors, icons
  supabase/migrations/                        database SQL (run in order)
  supabase/seed.sql                           demo accounts, farms and produce
```

## 6. Back end and database

Used Supabase which includes PostgreSQL with authentication capabilities. Communication between the front-end application and the back-end takes place via HTTPS, so there is no separate server of our own.

Tables created include:

| Table | Holds |
|---|---|
| profiles | name, email, buyer or farmer role |
| farms | owner, address, map coordinates |
| produce_listings | product, unit, price, stock |
| cart_items | each buyer's cart |
| orders | buyer, status, payment status, auto-buy flag |
| order_items | products in an order and the price at checkout |
| order_farms | each farm's part of an order: pickup/delivery and status |
| restock_requests | waiting auto-buy requests |

SQL files (in `supabase/migrations`, run in order):

- `001_schema.sql` - tables
- `002_functions.sql` - sign up trigger, `checkout()`, `pay_order()`, `request_restock()`, auto-buy trigger
- `003_rls.sql` - 17 row level security policies (buyers only see their own carts and orders, farmers only edit their own farms)
- `004_private_helpers.sql` - moves helper functions out of the public API
- `005_complete_orders.sql` - marks an order complete when every farm is done
- `006_restore_stock_on_cancel.sql` - puts stock back when a farm cancels
- `seed.sql` - demo data

Checkout process executes in one function which locks down the stock rows so no extra selling occurs.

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

Every single Java file is accompanied by comments at the top explaining purpose, as well as the source documentation for libraries or inspiration.

## 8. Limitations

It has been noticed that there are some limitations regarding this application. First of all, payment simulation is present, while actual payments have not been processed using Stripe due to time constraints. Push notifications have not yet been implemented in case of placing orders automatically. Delivery charges are still missing, along with the feature of selecting addresses for deliveries. Currency conversions have static exchange rates, and the transactions happen in USD. The app also needs an internet connection to work.

## 9. Team

- Aarav Samal
- Yug Patel
- Nihal Alluru
