create schema if not exists private;
grant usage on schema private to authenticated;
alter function public.owns_farm(bigint) set schema private;
alter function public.can_see_order(bigint) set schema private;
