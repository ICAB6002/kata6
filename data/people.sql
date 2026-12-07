DROP TABLE IF EXISTS people;

CREATE TABLE people (
                        id       INTEGER PRIMARY KEY,
                        name     TEXT    NOT NULL,
                        birthday TEXT    NOT NULL
);

INSERT INTO people (id, name, birthday) VALUES
                                            (1, 'Ana García', '1998-03-14'),
                                            (2, 'Javier Ramos', '2000-12-05'),
                                            (3, 'Marta Suárez', '1995-11-23'),
                                            (4, 'Carlos Medina', '2003-01-30'),
                                            (5, 'Elena Castro', '1994-06-21'),
                                            (6, 'Pablo Rodríguez', '1997-05-17');