create table public.profiles (
  id          uuid primary key references auth.users (id) on delete cascade,
  full_name   text not null,
  email       text not null unique,
  phone       text,
  role        text not null default 'BUYER' check (role in ('BUYER','FARMER')),
  created_at  timestamptz not null default now()
);

create table public.farms (
  farm_id     bigint generated always as identity primary key,
  owner_id    uuid not null references public.profiles (id) on delete cascade,
  farm_name   text not null unique,
  description text,
  street      text not null,
  city        text not null,
  state       char(2) not null,
  zip         text not null,
  latitude    numeric(9,6) not null check (latitude between -90 and 90),
  longitude   numeric(9,6) not null check (longitude between -180 and 180),
  created_at  timestamptz not null default now()
);

create table public.produce_listings (
  listing_id         bigint generated always as identity primary key,
  farm_id            bigint not null references public.farms (farm_id) on delete cascade,
  product_name       text not null,
  category           text not null check (category in ('VEGETABLE','FRUIT','DAIRY','EGGS','HONEY','OTHER')),
  unit               text not null check (unit in ('LB','EACH','DOZEN','PINT','BUNCH','GALLON','JAR')),
  price              numeric(8,2) not null check (price > 0),
  quantity_available integer not null default 0 check (quantity_available >= 0),
  is_active          boolean not null default true,
  created_at         timestamptz not null default now(),
  unique (farm_id, product_name)
);

create table public.cart_items (
  cart_item_id bigint generated always as identity primary key,
  profile_id   uuid not null references public.profiles (id) on delete cascade,
  listing_id   bigint not null references public.produce_listings (listing_id) on delete cascade,
  quantity     integer not null check (quantity > 0),
  added_at     timestamptz not null default now(),
  unique (profile_id, listing_id)
);

create table public.orders (
  order_id       bigint generated always as identity primary key,
  buyer_id       uuid not null references public.profiles (id),
  order_date     timestamptz not null default now(),
  status         text not null default 'PENDING' check (status in ('PENDING','CONFIRMED','COMPLETED','CANCELLED')),
  payment_status text not null default 'UNPAID' check (payment_status in ('UNPAID','PAID')),
  is_auto_buy    boolean not null default false
);

create table public.order_items (
  order_item_id bigint generated always as identity primary key,
  order_id      bigint not null references public.orders (order_id) on delete cascade,
  listing_id    bigint not null references public.produce_listings (listing_id),
  quantity      integer not null check (quantity > 0),
  unit_price    numeric(8,2) not null check (unit_price > 0),
  unique (order_id, listing_id)
);

create table public.order_farms (
  order_id           bigint not null references public.orders (order_id) on delete cascade,
  farm_id            bigint not null references public.farms (farm_id),
  fulfillment_type   text not null default 'PICKUP' check (fulfillment_type in ('PICKUP','DELIVERY')),
  fulfillment_status text not null default 'PENDING' check (fulfillment_status in ('PENDING','READY','FULFILLED','CANCELLED')),
  scheduled_date     date not null default (current_date + 2),
  primary key (order_id, farm_id)
);

create table public.restock_requests (
  request_id         bigint generated always as identity primary key,
  profile_id         uuid not null references public.profiles (id) on delete cascade,
  listing_id         bigint not null references public.produce_listings (listing_id) on delete cascade,
  quantity           integer not null check (quantity > 0),
  status             text not null default 'WAITING' check (status in ('WAITING','FULFILLED','CANCELLED')),
  fulfilled_order_id bigint references public.orders (order_id),
  created_at         timestamptz not null default now()
);

create unique index restock_one_waiting_per_listing
  on public.restock_requests (profile_id, listing_id) where status = 'WAITING';

create index on public.farms (owner_id);
create index on public.produce_listings (farm_id);
create index on public.cart_items (listing_id);
create index on public.orders (buyer_id);
create index on public.order_items (listing_id);
create index on public.order_farms (farm_id);
create index on public.restock_requests (listing_id) where status = 'WAITING';
create index on public.restock_requests (profile_id);
create index on public.restock_requests (fulfilled_order_id);
