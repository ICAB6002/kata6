DROP TABLE IF EXISTS people;

CREATE TABLE people (
                        id       INTEGER PRIMARY KEY,
                        name     TEXT    NOT NULL,
                        birthday TEXT    NOT NULL
);

INSERT INTO people (id, name, birthday) VALUES
                                            (1, 'Ana García', '1998-03-14'),
                                            (2, 'Luis Pérez', '2001-07-02'),
                                            (3, 'Marta Suárez', '1995-11-23'),
                                            (4, 'Carlos Medina', '2003-01-30'),
                                            (5, 'Lucía Hernández', '1999-09-08'),
                                            (6, 'Pablo Rodríguez', '1997-05-17');