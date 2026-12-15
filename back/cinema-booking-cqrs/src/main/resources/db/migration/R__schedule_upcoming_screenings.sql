select '${flyway:timestamp}' as migration_executed_at;

set local time zone 'America/Guayaquil';

insert into screening (movie_id, auditorium_id, starts_at)
select (auditorium.id + day_offset + slot.position) % 4 + 1,
       auditorium.id,
       (current_date + day_offset + slot.starts_at)::timestamptz
from auditorium
cross join generate_series(0, 3) as day_offset
cross join (values
    (0, time '15:00'),
    (1, time '18:00'),
    (2, time '21:00')
) as slot (position, starts_at)
order by day_offset, auditorium.id, slot.position
on conflict (auditorium_id, starts_at) do nothing;
