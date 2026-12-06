create or replace function public.complete_finished_orders()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if not exists (
    select 1 from public.order_farms
    where order_id = new.order_id and fulfillment_status not in ('FULFILLED','CANCELLED')
  ) then
    update public.orders
    set status = case
      when exists (select 1 from public.order_farms where order_id = new.order_id and fulfillment_status = 'FULFILLED')
      then 'COMPLETED' else 'CANCELLED' end
    where order_id = new.order_id and status in ('PENDING','CONFIRMED');
  end if;
  return new;
end;
$$;

create trigger on_order_farm_status
  after update of fulfillment_status on public.order_farms
  for each row execute function public.complete_finished_orders();

revoke execute on function public.complete_finished_orders() from anon, authenticated, public;
