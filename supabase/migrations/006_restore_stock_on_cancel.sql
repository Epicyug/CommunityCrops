create or replace function public.restore_stock_on_cancel()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if new.fulfillment_status = 'CANCELLED' and old.fulfillment_status <> 'CANCELLED' then
    update public.produce_listings pl
    set quantity_available = pl.quantity_available + oi.quantity
    from public.order_items oi
    where oi.order_id = new.order_id
      and oi.listing_id = pl.listing_id
      and pl.farm_id = new.farm_id;
  end if;
  return new;
end;
$$;

create trigger on_order_farm_cancel
  after update of fulfillment_status on public.order_farms
  for each row execute function public.restore_stock_on_cancel();

revoke execute on function public.restore_stock_on_cancel() from anon, authenticated, public;
