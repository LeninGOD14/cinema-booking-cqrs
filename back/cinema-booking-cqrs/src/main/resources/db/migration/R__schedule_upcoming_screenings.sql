select '${flyway:timestamp}' as migration_executed_at;

set local time zone 'America/Guayaquil';

insert into screening (movie_id, auditorium_id, starts_at, screening_format, seat_price)
select (auditorium.id + day_offset + slot.position) % 6 + 1,
       auditorium.id,
       (current_date + day_offset + slot.starts_at)::timestamptz,
       auditorium.screening_format,
       case auditorium.screening_format
           when 'STANDARD' then 5.50
           when 'THREE_DIMENSIONAL' then 7.00
           when 'IMAX' then 9.50
           when 'VIP' then 12.00
       end
from auditorium
cross join generate_series(0, 3) as day_offset
cross join (values
    (0, time '13:30'),
    (1, time '16:15'),
    (2, time '19:00'),
    (3, time '21:45')
) as slot (position, starts_at)
order by day_offset, auditorium.id, slot.position
on conflict (auditorium_id, starts_at) do nothing;
