insert into cinema_complex (id, name, city, address) values
    (1, 'CineCentral Mirador Norte', 'Quito', 'Av. de los Arrayanes N45-12'),
    (2, 'CineCentral Puerto Azul', 'Guayaquil', 'Av. del Estero 210'),
    (3, 'CineCentral Puente Viejo', 'Cuenca', 'Calle de los Nogales 5-60');

insert into auditorium (id, cinema_complex_id, name, screening_format, row_count, seats_per_row) values
    (1, 1, 'Sala 1', 'STANDARD', 10, 12),
    (2, 1, 'Sala 2', 'IMAX', 10, 12),
    (3, 1, 'Sala 3', 'VIP', 4, 8),
    (4, 2, 'Sala 1', 'STANDARD', 10, 12),
    (5, 2, 'Sala 2', 'THREE_DIMENSIONAL', 10, 12),
    (6, 2, 'Sala 3', 'VIP', 4, 8),
    (7, 3, 'Sala 1', 'STANDARD', 10, 12),
    (8, 3, 'Sala 2', 'THREE_DIMENSIONAL', 10, 12);

insert into movie (id, title, duration_in_minutes, age_rating) values
    (1, 'El último faro de Andrómeda', 138, '12+'),
    (2, 'La casa de los relojes', 104, '15+'),
    (3, 'Colibrí de medianoche', 96, 'Todo público'),
    (4, 'Operación Niebla Roja', 121, '15+');

insert into customer (id, full_name) values
    (1, 'Valentina Andrade'),
    (2, 'Mateo Cevallos'),
    (3, 'Camila Paredes'),
    (4, 'Sebastián Loor'),
    (5, 'Daniela Guamán');
