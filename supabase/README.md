# CommunityCrops backend (Supabase)

- Project URL: `https://jmlkwxomorkxevxtqqbf.supabase.co`
- Publishable key: `sb_publishable_6PKrulhE-dJljCP7C5A-rA_HAeDyZpP`

The publishable key is safe to ship in the app; access is controlled by row-level security.

## Files

| File | What it does |
|---|---|
| `migrations/001_schema.sql` | 8 tables: profiles, farms, produce_listings, cart_items, orders, order_items, order_farms, restock_requests |
| `migrations/002_functions.sql` | Sign-up trigger, `checkout()`, `pay_order()` (fake payment), `request_restock()`, auto-buy trigger |
| `migrations/003_rls.sql` | Row-level security rules |
| `migrations/004_private_helpers.sql` | Moves policy helper functions out of the public API |
| `migrations/005_complete_orders.sql` | Marks an order completed (or cancelled) once every farm in it is done |
| `migrations/006_restore_stock_on_cancel.sql` | Puts stock back on sale when a farm cancels its part of an order |
| `seed.sql` | Demo accounts, 8 farms, 28 listings |

## Demo accounts

All use the password `CommunityCrops-Demo1!`.

| Email | Role |
|---|---|
| demo.buyer@communitycrops.test | Buyer |
| maria.lopez@communitycrops.test | Farmer (Wabash Valley Orchard, Prophetstown Greens) |
| james.carter@communitycrops.test | Farmer (Tippecanoe Berry Farm) |
| priya.shah@communitycrops.test | Farmer (Sugar Creek Dairy, Harvest Moon Acres) |
| tom.becker@communitycrops.test | Farmer (Wildcat Creek Farm) |
| linda.nguyen@communitycrops.test | Farmer (Battle Ground Honey Co., Otterbein Family Farm) |

## Calls the app makes

| Action | Call |
|---|---|
| Sign up | `POST /auth/v1/signup` with `data: {full_name, role}` (`role` = `BUYER` or `FARMER`) |
| Log in | `POST /auth/v1/token?grant_type=password` |
| Browse farms / listings | `GET /rest/v1/farms`, `GET /rest/v1/produce_listings` |
| Cart | `GET/POST/PATCH/DELETE /rest/v1/cart_items` |
| Checkout | `POST /rest/v1/rpc/checkout` with `{"p_fulfillment": {"<farm_id>": "DELIVERY"}}` |
| Pay (fake) | `POST /rest/v1/rpc/pay_order` with `{"p_order_id": 1}` |
| Auto-buy when restocked | `POST /rest/v1/rpc/request_restock` with `{"p_listing_id": 11, "p_quantity": 2}` |
| Farmer restocks | `PATCH /rest/v1/produce_listings?listing_id=eq.11` with `{"quantity_available": 20}` |
| Farmer marks order ready | `PATCH /rest/v1/order_farms?order_id=eq.1&farm_id=eq.3` with `{"fulfillment_status": "READY"}` |
