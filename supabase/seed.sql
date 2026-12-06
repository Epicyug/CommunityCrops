do $$
declare
  u record;
begin
  for u in
    select * from (values
      ('maria.lopez@communitycrops.test',   'Maria Lopez',   'FARMER'),
      ('james.carter@communitycrops.test',  'James Carter',  'FARMER'),
      ('priya.shah@communitycrops.test',    'Priya Shah',    'FARMER'),
      ('tom.becker@communitycrops.test',    'Tom Becker',    'FARMER'),
      ('linda.nguyen@communitycrops.test',  'Linda Nguyen',  'FARMER'),
      ('demo.buyer@communitycrops.test',    'Demo Buyer',    'BUYER')
    ) as t(email, full_name, role)
  loop
    insert into auth.users (
      instance_id, id, aud, role, email, encrypted_password, email_confirmed_at,
      raw_app_meta_data, raw_user_meta_data, created_at, updated_at,
      confirmation_token, recovery_token, email_change, email_change_token_new
    ) values (
      '00000000-0000-0000-0000-000000000000', gen_random_uuid(), 'authenticated', 'authenticated',
      u.email, extensions.crypt('CommunityCrops-Demo1!', extensions.gen_salt('bf')), now(),
      '{"provider":"email","providers":["email"]}',
      jsonb_build_object('full_name', u.full_name, 'role', u.role),
      now(), now(), '', '', '', ''
    );
  end loop;

  insert into auth.identities (id, user_id, provider_id, identity_data, provider, last_sign_in_at, created_at, updated_at)
  select gen_random_uuid(), id, id::text,
         jsonb_build_object('sub', id::text, 'email', email, 'email_verified', true),
         'email', now(), now(), now()
  from auth.users where email like '%@communitycrops.test';
end $$;

insert into public.farms (owner_id, farm_name, description, street, city, state, zip, latitude, longitude)
select p.id, f.farm_name, f.description, f.street, f.city, 'IN', f.zip, f.lat, f.lng
from (values
  ('maria.lopez@communitycrops.test',  'Wabash Valley Orchard',   'Family apple and pear orchard.',        '4120 N 9th St Rd',     'Lafayette',      '47904', 40.468210, -86.875430),
  ('maria.lopez@communitycrops.test',  'Prophetstown Greens',     'Leafy greens and summer vegetables.',   '5800 Burnett Rd',      'West Lafayette', '47906', 40.502310, -86.849120),
  ('james.carter@communitycrops.test', 'Tippecanoe Berry Farm',   'U-pick and pre-picked berries.',        '2900 County Rd 300 W', 'West Lafayette', '47906', 40.441870, -86.968540),
  ('priya.shah@communitycrops.test',   'Sugar Creek Dairy',       'Grass-fed dairy products.',             '7100 State Rd 26 E',   'Lafayette',      '47905', 40.404520, -86.760310),
  ('priya.shah@communitycrops.test',   'Harvest Moon Acres',      'Fall squash, pumpkins and root crops.', '1650 S 500 E',         'Lafayette',      '47905', 40.371240, -86.794560),
  ('tom.becker@communitycrops.test',   'Wildcat Creek Farm',      'Free-range eggs and green beans.',      '3300 E 200 N',         'Lafayette',      '47905', 40.430560, -86.786430),
  ('linda.nguyen@communitycrops.test', 'Battle Ground Honey Co.', 'Local raw honey and beeswax.',          '310 Main St',          'Battle Ground',  '47920', 40.508930, -86.841270),
  ('linda.nguyen@communitycrops.test', 'Otterbein Family Farm',   'Onions, potatoes, carrots and garlic.', '9 N Oxford St',        'Otterbein',      '47970', 40.490210, -87.096480)
) as f(owner_email, farm_name, description, street, city, zip, lat, lng)
join public.profiles p on p.email = f.owner_email;

insert into public.produce_listings (farm_id, product_name, category, unit, price, quantity_available, is_active)
select fm.farm_id, l.product_name, l.category, l.unit, l.price, l.qty, l.active
from (values
  ('Wabash Valley Orchard',   'Honeycrisp Apples', 'FRUIT',     'LB',      2.50, 200, true),
  ('Wabash Valley Orchard',   'Gala Apples',       'FRUIT',     'LB',      2.00, 180, true),
  ('Wabash Valley Orchard',   'Apple Cider',       'OTHER',     'GALLON',  7.00,  40, true),
  ('Wabash Valley Orchard',   'Bartlett Pears',    'FRUIT',     'LB',      2.75,  90, true),
  ('Prophetstown Greens',     'Kale',              'VEGETABLE', 'BUNCH',   3.00,  60, true),
  ('Prophetstown Greens',     'Spinach',           'VEGETABLE', 'LB',      4.00,  50, true),
  ('Prophetstown Greens',     'Heirloom Tomatoes', 'VEGETABLE', 'LB',      3.50, 120, true),
  ('Prophetstown Greens',     'Sweet Corn',        'VEGETABLE', 'EACH',    0.75, 300, true),
  ('Tippecanoe Berry Farm',   'Strawberries',      'FRUIT',     'PINT',    4.50,  80, true),
  ('Tippecanoe Berry Farm',   'Blueberries',       'FRUIT',     'PINT',    5.00,  70, true),
  ('Tippecanoe Berry Farm',   'Raspberries',       'FRUIT',     'PINT',    5.50,   0, true),
  ('Sugar Creek Dairy',       'Whole Milk',        'DAIRY',     'GALLON',  4.25,  60, true),
  ('Sugar Creek Dairy',       'Cheddar Cheese',    'DAIRY',     'LB',      8.00,  35, true),
  ('Sugar Creek Dairy',       'Butter',            'DAIRY',     'LB',      6.50,  30, true),
  ('Harvest Moon Acres',      'Pie Pumpkins',      'VEGETABLE', 'EACH',    6.00,  75, true),
  ('Harvest Moon Acres',      'Butternut Squash',  'VEGETABLE', 'EACH',    2.50,  90, true),
  ('Harvest Moon Acres',      'Sweet Potatoes',    'VEGETABLE', 'LB',      1.75, 140, true),
  ('Wildcat Creek Farm',      'Free-Range Eggs',   'EGGS',      'DOZEN',   5.00, 100, true),
  ('Wildcat Creek Farm',      'Duck Eggs',         'EGGS',      'DOZEN',   8.00,   0, true),
  ('Wildcat Creek Farm',      'Green Beans',       'VEGETABLE', 'LB',      3.00,  60, true),
  ('Battle Ground Honey Co.', 'Wildflower Honey',  'HONEY',     'JAR',     9.00,  50, true),
  ('Battle Ground Honey Co.', 'Clover Honey',      'HONEY',     'JAR',     8.50,  45, true),
  ('Battle Ground Honey Co.', 'Honeycomb',         'HONEY',     'JAR',    12.00,  15, true),
  ('Battle Ground Honey Co.', 'Beeswax Candles',   'OTHER',     'EACH',    6.00,  30, false),
  ('Otterbein Family Farm',   'Yellow Onions',     'VEGETABLE', 'LB',      1.25, 150, true),
  ('Otterbein Family Farm',   'Red Potatoes',      'VEGETABLE', 'LB',      1.50, 200, true),
  ('Otterbein Family Farm',   'Carrots',           'VEGETABLE', 'BUNCH',   2.50,  70, true),
  ('Otterbein Family Farm',   'Garlic',            'VEGETABLE', 'EACH',    1.00,   0, true)
) as l(farm_name, product_name, category, unit, price, qty, active)
join public.farms fm on fm.farm_name = l.farm_name;
