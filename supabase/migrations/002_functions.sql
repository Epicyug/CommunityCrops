create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  insert into public.profiles (id, full_name, email, phone, role)
  values (
    new.id,
    coalesce(new.raw_user_meta_data ->> 'full_name', split_part(new.email, '@', 1)),
    new.email,
    new.raw_user_meta_data ->> 'phone',
    case when new.raw_user_meta_data ->> 'role' = 'FARMER' then 'FARMER' else 'BUYER' end
  );
  return new;
end;
$$;

create trigger on_auth_user_created
  after insert on auth.users
  for each row execute function public.handle_new_user();

create or replace function public.owns_farm(p_farm_id bigint)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
  select exists (
    select 1 from public.farms
    where farm_id = p_farm_id and owner_id = (select auth.uid())
  );
$$;

create or replace function public.can_see_order(p_order_id bigint)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
  select exists (
    select 1 from public.orders
    where order_id = p_order_id and buyer_id = (select auth.uid())
  ) or exists (
    select 1 from public.order_farms ofm
    join public.farms f on f.farm_id = ofm.farm_id
    where ofm.order_id = p_order_id and f.owner_id = (select auth.uid())
  );
$$;

create or replace function public.checkout(p_fulfillment jsonb default '{}'::jsonb)
returns bigint
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_user     uuid := auth.uid();
  v_order_id bigint;
  r          record;
begin
  if v_user is null then
    raise exception 'You must be signed in to check out.';
  end if;

  if not exists (select 1 from public.cart_items where profile_id = v_user) then
    raise exception 'Your cart is empty.';
  end if;

  for r in
    select c.quantity, pl.listing_id, pl.product_name, pl.quantity_available, pl.is_active
    from public.cart_items c
    join public.produce_listings pl on pl.listing_id = c.listing_id
    where c.profile_id = v_user
    order by pl.listing_id
    for update of pl
  loop
    if not r.is_active then
      raise exception '% is no longer available.', r.product_name;
    elsif r.quantity > r.quantity_available then
      raise exception 'Only % of % left in stock.', r.quantity_available, r.product_name;
    end if;
  end loop;

  insert into public.orders (buyer_id) values (v_user) returning order_id into v_order_id;

  insert into public.order_items (order_id, listing_id, quantity, unit_price)
  select v_order_id, c.listing_id, c.quantity, pl.price
  from public.cart_items c
  join public.produce_listings pl on pl.listing_id = c.listing_id
  where c.profile_id = v_user;

  insert into public.order_farms (order_id, farm_id, fulfillment_type)
  select distinct v_order_id, pl.farm_id,
         case when p_fulfillment ->> pl.farm_id::text = 'DELIVERY' then 'DELIVERY' else 'PICKUP' end
  from public.cart_items c
  join public.produce_listings pl on pl.listing_id = c.listing_id
  where c.profile_id = v_user;

  update public.produce_listings pl
  set quantity_available = pl.quantity_available - c.quantity
  from public.cart_items c
  where c.profile_id = v_user and c.listing_id = pl.listing_id;

  delete from public.cart_items where profile_id = v_user;

  return v_order_id;
end;
$$;

create or replace function public.pay_order(p_order_id bigint)
returns void
language plpgsql
security definer
set search_path = ''
as $$
begin
  update public.orders
  set payment_status = 'PAID', status = 'CONFIRMED'
  where order_id = p_order_id
    and buyer_id = (select auth.uid())
    and status = 'PENDING'
    and payment_status = 'UNPAID';

  if not found then
    raise exception 'Order % cannot be paid.', p_order_id;
  end if;
end;
$$;

create or replace function public.request_restock(p_listing_id bigint, p_quantity integer)
returns bigint
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_id bigint;
begin
  if (select auth.uid()) is null then
    raise exception 'You must be signed in.';
  end if;
  if p_quantity is null or p_quantity <= 0 then
    raise exception 'Quantity must be greater than 0.';
  end if;
  if not exists (select 1 from public.produce_listings where listing_id = p_listing_id and is_active) then
    raise exception 'That listing is not available.';
  end if;

  insert into public.restock_requests (profile_id, listing_id, quantity)
  values ((select auth.uid()), p_listing_id, p_quantity)
  on conflict (profile_id, listing_id) where status = 'WAITING'
  do update set quantity = excluded.quantity
  returning request_id into v_id;

  return v_id;
end;
$$;

create or replace function public.fulfill_restock_requests()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_left     integer := new.quantity_available;
  v_order_id bigint;
  r          record;
begin
  if pg_trigger_depth() > 1 or not new.is_active or v_left <= 0 then
    return new;
  end if;
  if tg_op = 'UPDATE' and new.quantity_available <= old.quantity_available and old.is_active then
    return new;
  end if;

  for r in
    select request_id, profile_id, quantity
    from public.restock_requests
    where listing_id = new.listing_id and status = 'WAITING'
    order by created_at
    for update
  loop
    exit when v_left <= 0;
    continue when r.quantity > v_left;

    insert into public.orders (buyer_id, status, payment_status, is_auto_buy)
    values (r.profile_id, 'CONFIRMED', 'PAID', true)
    returning order_id into v_order_id;

    insert into public.order_items (order_id, listing_id, quantity, unit_price)
    values (v_order_id, new.listing_id, r.quantity, new.price);

    insert into public.order_farms (order_id, farm_id)
    values (v_order_id, new.farm_id);

    update public.restock_requests
    set status = 'FULFILLED', fulfilled_order_id = v_order_id
    where request_id = r.request_id;

    v_left := v_left - r.quantity;
  end loop;

  if v_left <> new.quantity_available then
    update public.produce_listings set quantity_available = v_left where listing_id = new.listing_id;
  end if;

  return new;
end;
$$;

create trigger on_listing_restock
  after insert or update of quantity_available, is_active on public.produce_listings
  for each row execute function public.fulfill_restock_requests();

revoke execute on function public.checkout(jsonb), public.pay_order(bigint),
  public.request_restock(bigint, integer) from anon, public;
grant execute on function public.checkout(jsonb), public.pay_order(bigint),
  public.request_restock(bigint, integer) to authenticated;
revoke execute on function public.handle_new_user(), public.fulfill_restock_requests() from anon, authenticated, public;
