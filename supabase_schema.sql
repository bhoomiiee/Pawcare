-- ============================================
-- PawCare Supabase Schema
-- Run this in your Supabase SQL Editor
-- ============================================

-- Enable UUID extension
create extension if not exists "uuid-ossp";

-- PETS TABLE
create table public.pets (
    id uuid primary key default uuid_generate_v4(),
    user_id uuid references auth.users(id) on delete cascade not null,
    name text not null,
    species text not null,
    breed text default '',
    age integer default 0,
    weight float default 0,
    photo_url text,
    created_at timestamp with time zone default timezone('utc', now())
);

-- FEEDING SCHEDULE TABLE
create table public.feeding_schedule (
    id uuid primary key default uuid_generate_v4(),
    pet_id uuid references public.pets(id) on delete cascade not null,
    time time not null,
    portion text not null,
    notes text
);

-- VET APPOINTMENTS TABLE
create table public.vet_appointments (
    id uuid primary key default uuid_generate_v4(),
    pet_id uuid references public.pets(id) on delete cascade not null,
    appointment_date timestamp with time zone not null,
    reason text not null,
    notes text
);

-- VACCINATIONS TABLE
create table public.vaccinations (
    id uuid primary key default uuid_generate_v4(),
    pet_id uuid references public.pets(id) on delete cascade not null,
    vaccine_name text not null,
    date_given date not null,
    next_due date not null
);

-- HEALTH NOTES TABLE
create table public.health_notes (
    id uuid primary key default uuid_generate_v4(),
    pet_id uuid references public.pets(id) on delete cascade not null,
    note text not null,
    created_at timestamp with time zone default timezone('utc', now())
);

-- ============================================
-- ROW LEVEL SECURITY (RLS)
-- ============================================

-- Enable RLS on all tables
alter table public.pets enable row level security;
alter table public.feeding_schedule enable row level security;
alter table public.vet_appointments enable row level security;
alter table public.vaccinations enable row level security;
alter table public.health_notes enable row level security;

-- PETS: users can only see/edit their own pets
create policy "Users manage own pets" on public.pets
    for all using (auth.uid() = user_id);

-- FEEDING: access via pet ownership
create policy "Users manage own feeding schedules" on public.feeding_schedule
    for all using (
        pet_id in (select id from public.pets where user_id = auth.uid())
    );

-- VET APPOINTMENTS
create policy "Users manage own vet appointments" on public.vet_appointments
    for all using (
        pet_id in (select id from public.pets where user_id = auth.uid())
    );

-- VACCINATIONS
create policy "Users manage own vaccinations" on public.vaccinations
    for all using (
        pet_id in (select id from public.pets where user_id = auth.uid())
    );

-- HEALTH NOTES
create policy "Users manage own health notes" on public.health_notes
    for all using (
        pet_id in (select id from public.pets where user_id = auth.uid())
    );

-- ============================================
-- STORAGE BUCKET for pet photos
-- ============================================
-- Run in Supabase dashboard: Storage > New bucket
-- Name: pet-photos
-- Public: true (so photo URLs work without auth headers)

insert into storage.buckets (id, name, public)
values ('pet-photos', 'pet-photos', true)
on conflict do nothing;

create policy "Users upload own pet photos" on storage.objects
    for insert with check (
        bucket_id = 'pet-photos' and auth.uid() is not null
    );

create policy "Public read pet photos" on storage.objects
    for select using (bucket_id = 'pet-photos');

create policy "Users delete own pet photos" on storage.objects
    for delete using (
        bucket_id = 'pet-photos' and auth.uid() is not null
    );
