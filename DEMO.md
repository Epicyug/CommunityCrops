# Demo walkthrough (about 5 minutes)

Before you start, make sure no one else is mid-demo on the shared database. Raspberries at Tippecanoe Berry Farm should be sold out (0 in stock).

## 1. Buyer

1. Log in as `demo.buyer@communitycrops.test` (password `CommunityCrops-Demo1!`).
2. Home: point out the farm map and the in-stock list.
3. Search for "honey" to show search across farms.
4. Add Strawberries (Tippecanoe Berry Farm) and Honey (Battle Ground Honey Co.) to the cart.
5. Open a farm page and find Raspberries, which are sold out. Tap **Auto-buy** and ask for 2.
6. Cart: switch one farm to delivery, then check out and pay with the fake payment.
7. Account: show the paid order and the waiting auto-buy.
8. Log out from Settings.

## 2. Farmer

1. Log in as `james.carter@communitycrops.test`.
2. Open Tippecanoe Berry Farm, tap Raspberries, and set the stock to 10. The app says waiting buyers were ordered for automatically.
3. Incoming orders: the buyer's order and the new auto-buy order show only James's items.
4. Tap an order, choose **Mark ready**, then **Mark picked up** (or **Mark delivered**).

## 3. Back to the buyer

Log in as the buyer again. Account now shows the auto-buy order, and finished orders show as completed.

## Reset after the demo

Run this in the Supabase SQL editor to put the demo data back:

```sql
delete from restock_requests;
delete from order_items;
delete from order_farms;
delete from orders;
delete from cart_items;
update produce_listings set quantity_available = 0 where product_name = 'Raspberries';
```

Stock that the demo orders used up (for example Strawberries) stays lower until a farmer raises it again; the full starting values are in `supabase/seed.sql`.
