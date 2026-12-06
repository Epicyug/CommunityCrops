alter table public.profiles         enable row level security;
alter table public.farms            enable row level security;
alter table public.produce_listings enable row level security;
alter table public.cart_items       enable row level security;
alter table public.orders           enable row level security;
alter table public.order_items      enable row level security;
alter table public.order_farms      enable row level security;
alter table public.restock_requests enable row level security;

create policy "own profile read" on public.profiles
  for select to authenticated using (id = (select auth.uid()));
create policy "own profile update" on public.profiles
  for update to authenticated using (id = (select auth.uid())) with check (id = (select auth.uid()));
revoke update on public.profiles from authenticated;
grant update (full_name, phone) on public.profiles to authenticated;

create policy "farms are public" on public.farms
  for select to anon, authenticated using (true);
create policy "farmer creates own farm" on public.farms
  for insert to authenticated with check (
    owner_id = (select auth.uid())
    and exists (select 1 from public.profiles where id = (select auth.uid()) and role = 'FARMER'));
create policy "farmer updates own farm" on public.farms
  for update to authenticated using (owner_id = (select auth.uid())) with check (owner_id = (select auth.uid()));
create policy "farmer deletes own farm" on public.farms
  for delete to authenticated using (owner_id = (select auth.uid()));

create policy "listings are public" on public.produce_listings
  for select to anon, authenticated using (true);
create policy "farmer adds listing" on public.produce_listings
  for insert to authenticated with check ((select public.owns_farm(farm_id)));
create policy "farmer updates listing" on public.produce_listings
  for update to authenticated using ((select public.owns_farm(farm_id))) with check ((select public.owns_farm(farm_id)));
create policy "farmer deletes listing" on public.produce_listings
  for delete to authenticated using ((select public.owns_farm(farm_id)));

create policy "own cart" on public.cart_items
  for all to authenticated using (profile_id = (select auth.uid())) with check (profile_id = (select auth.uid()));

create policy "see related orders" on public.orders
  for select to authenticated using ((select public.can_see_order(order_id)));
create policy "see related order items" on public.order_items
  for select to authenticated using ((select public.can_see_order(order_id)));
create policy "see related order farms" on public.order_farms
  for select to authenticated using ((select public.can_see_order(order_id)));

create policy "farmer updates fulfillment" on public.order_farms
  for update to authenticated using ((select public.owns_farm(farm_id))) with check ((select public.owns_farm(farm_id)));
revoke update on public.order_farms from authenticated;
grant update (fulfillment_status, scheduled_date) on public.order_farms to authenticated;

create policy "own restock requests read" on public.restock_requests
  for select to authenticated using (profile_id = (select auth.uid()));
create policy "own restock requests cancel" on public.restock_requests
  for update to authenticated using (profile_id = (select auth.uid())) with check (profile_id = (select auth.uid()) and status = 'CANCELLED');
revoke update on public.restock_requests from authenticated;
grant update (status) on public.restock_requests to authenticated;

revoke execute on function public.owns_farm(bigint), public.can_see_order(bigint) from anon, public;
grant execute on function public.owns_farm(bigint), public.can_see_order(bigint) to authenticated;
