insert into city (id, name) values
    (1, 'Quito'),
    (2, 'Guayaquil'),
    (3, 'Cuenca');

insert into cinema_complex (id, city_id, name, address) values
    (1, 1, 'CineCentral Mirador Norte', 'Av. de los Arrayanes N45-12'),
    (2, 1, 'CineCentral Valle Verde', 'Calle de las Magnolias S8-30'),
    (3, 2, 'CineCentral Puerto Azul', 'Av. del Estero 210'),
    (4, 3, 'CineCentral Puente Viejo', 'Calle de los Nogales 5-60');

insert into auditorium (id, cinema_complex_id, name, screening_format, row_count, seats_per_row) values
    (1, 1, 'Sala 1', 'STANDARD', 10, 12),
    (2, 1, 'Sala 2', 'THREE_DIMENSIONAL', 10, 12),
    (3, 1, 'Sala 3', 'IMAX', 10, 12),
    (4, 1, 'Sala 4', 'VIP', 4, 8),
    (5, 2, 'Sala 1', 'STANDARD', 10, 12),
    (6, 2, 'Sala 2', 'STANDARD', 10, 12),
    (7, 2, 'Sala 3', 'THREE_DIMENSIONAL', 10, 12),
    (8, 3, 'Sala 1', 'STANDARD', 10, 12),
    (9, 3, 'Sala 2', 'THREE_DIMENSIONAL', 10, 12),
    (10, 3, 'Sala 3', 'IMAX', 10, 12),
    (11, 3, 'Sala 4', 'VIP', 4, 8),
    (12, 4, 'Sala 1', 'STANDARD', 10, 12),
    (13, 4, 'Sala 2', 'THREE_DIMENSIONAL', 10, 12),
    (14, 4, 'Sala 3', 'VIP', 4, 8);

insert into movie (id, title, duration_in_minutes, age_rating, genres) values
    (1, 'El último faro de Andrómeda', 138, '12+', array['Ciencia ficción', 'Aventura']),
    (2, 'La casa de los relojes', 104, '15+', array['Terror', 'Misterio']),
    (3, 'Colibrí de medianoche', 96, 'Todo público', array['Animación', 'Familiar']),
    (4, 'Operación Niebla Roja', 121, '15+', array['Acción', 'Suspenso']),
    (5, 'Amor en la estación equivocada', 110, '12+', array['Comedia', 'Romance']),
    (6, 'Los hijos del volcán', 129, '12+', array['Drama', 'Aventura']);

insert into customer (id, full_name) values
    (1, 'Valentina Andrade'),
    (2, 'Mateo Cevallos'),
    (3, 'Camila Paredes'),
    (4, 'Sebastián Loor'),
    (5, 'Daniela Guamán');
