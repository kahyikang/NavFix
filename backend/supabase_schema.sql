create extension if not exists pgcrypto;
create schema if not exists navfix_private;
revoke all on schema navfix_private from public;

create table if not exists public.app_admins (
    user_id uuid primary key references auth.users(id) on delete cascade
);

create table if not exists public.reports (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null default auth.uid() references auth.users(id),
    room_id text not null,
    facility_id text not null,
    facility_name text not null,
    issue_type text not null,
    description text not null,
    status text not null default 'Pending' check (status in ('Pending', 'Under Review', 'In Progress', 'Resolved')),
    photo_path text,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.report_status_events (
    id bigint generated always as identity primary key,
    report_id uuid not null references public.reports(id) on delete cascade,
    status text not null check (status in ('Pending', 'Under Review', 'In Progress', 'Resolved')),
    changed_by uuid references auth.users(id),
    changed_at timestamptz not null default now()
);

create table if not exists public.room_issue_counts (
    room_id text primary key,
    open_count integer not null default 0 check (open_count >= 0)
);

create table if not exists public.facility_issue_counts (
    room_id text not null,
    facility_id text not null,
    open_count integer not null default 0 check (open_count >= 0),
    primary key (room_id, facility_id)
);

create index if not exists reports_user_created_idx on public.reports (user_id, created_at desc);
create index if not exists reports_room_status_idx on public.reports (room_id, status);
create index if not exists report_events_report_idx on public.report_status_events (report_id, changed_at);

alter table public.app_admins enable row level security;
alter table public.reports enable row level security;
alter table public.report_status_events enable row level security;
alter table public.room_issue_counts enable row level security;
alter table public.facility_issue_counts enable row level security;

create policy "admin_list_self" on public.app_admins for select to authenticated using (user_id = (select auth.uid()));
create policy "report_read_owner_or_admin" on public.reports for select to authenticated using (
    user_id = (select auth.uid())
    or exists (select 1 from public.app_admins a where a.user_id = (select auth.uid()))
);
create policy "report_submit_owner" on public.reports for insert to authenticated with check (
    user_id = (select auth.uid()) and status = 'Pending'
);
create policy "report_admin_update" on public.reports for update to authenticated using (
    exists (select 1 from public.app_admins a where a.user_id = (select auth.uid()))
) with check (
    exists (select 1 from public.app_admins a where a.user_id = (select auth.uid()))
);
create policy "event_read_for_report" on public.report_status_events for select to authenticated using (
    exists (select 1 from public.reports r where r.id = report_id)
);
create policy "room_count_read" on public.room_issue_counts for select to anon, authenticated using (true);
create policy "facility_count_read" on public.facility_issue_counts for select to anon, authenticated using (true);

grant usage on schema public to anon, authenticated;
grant select on public.app_admins to authenticated;
grant select, insert on public.reports to authenticated;
grant update (status) on public.reports to authenticated;
grant select on public.report_status_events to authenticated;
grant select on public.room_issue_counts to anon, authenticated;
grant select on public.facility_issue_counts to anon, authenticated;

create or replace function navfix_private.touch_report_updated_at()
returns trigger
language plpgsql
set search_path = ''
as $$
begin
    new.updated_at := now();
    return new;
end;
$$;

create or replace function navfix_private.refresh_room_count(room text)
returns void
language plpgsql
security definer
set search_path = ''
as $$
begin
    insert into public.room_issue_counts(room_id, open_count)
    values (room, (select count(*)::integer from public.reports r where r.room_id = room and r.status <> 'Resolved'))
    on conflict (room_id) do update set open_count = excluded.open_count;
end;
$$;

create or replace function navfix_private.refresh_facility_count(room text, facility text)
returns void
language plpgsql
security definer
set search_path = ''
as $$
begin
    insert into public.facility_issue_counts(room_id, facility_id, open_count)
    values (room, facility, (select count(*)::integer from public.reports r where r.room_id = room and r.facility_id = facility and r.status <> 'Resolved'))
    on conflict (room_id, facility_id) do update set open_count = excluded.open_count;
end;
$$;

create or replace function navfix_private.on_report_status_change()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
    if tg_op = 'INSERT' then
        insert into public.report_status_events(report_id, status, changed_by)
        values (new.id, new.status, auth.uid());
    elsif old.status is distinct from new.status then
        insert into public.report_status_events(report_id, status, changed_by)
        values (new.id, new.status, auth.uid());
    end if;
    perform navfix_private.refresh_room_count(new.room_id);
    perform navfix_private.refresh_facility_count(new.room_id, new.facility_id);
    return new;
end;
$$;

drop trigger if exists report_updated_at_trigger on public.reports;
create trigger report_updated_at_trigger
before update on public.reports
for each row execute function navfix_private.touch_report_updated_at();

drop trigger if exists report_status_change_trigger on public.reports;
create trigger report_status_change_trigger
after insert or update of status on public.reports
for each row execute function navfix_private.on_report_status_change();

create or replace function public.navfix_update_report_status(p_report_id uuid, p_new_status text)
returns setof public.reports
language sql
security invoker
set search_path = ''
as $$
    update public.reports
    set status = p_new_status
    where id = p_report_id
    returning *;
$$;

revoke all on function public.navfix_update_report_status(uuid, text) from public, anon;
grant execute on function public.navfix_update_report_status(uuid, text) to authenticated;

revoke all on all functions in schema navfix_private from public, anon, authenticated;

insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('navfix-photos', 'navfix-photos', false, 8388608, array['image/jpeg','image/png','image/webp'])
on conflict (id) do nothing;

create policy "photo_insert_own_folder" on storage.objects for insert to authenticated
with check (bucket_id = 'navfix-photos' and (storage.foldername(name))[1] = (select auth.uid())::text);

create policy "photo_read_own_or_admin" on storage.objects for select to authenticated
using (
    bucket_id = 'navfix-photos' and (
        (storage.foldername(name))[1] = (select auth.uid())::text
        or exists (select 1 from public.app_admins a where a.user_id = (select auth.uid()))
    )
);
