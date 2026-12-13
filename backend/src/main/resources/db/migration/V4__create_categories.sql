-- Lista fixa de categorias (RN23).
CREATE TABLE categories (
    id   smallint    PRIMARY KEY,
    name varchar(60) NOT NULL,
    slug varchar(60) NOT NULL,

    CONSTRAINT uk_categories_name UNIQUE (name),
    CONSTRAINT uk_categories_slug UNIQUE (slug)
);

INSERT INTO categories (id, name, slug) VALUES
    (1,  'Eletricista',            'eletricista'),
    (2,  'Encanador',              'encanador'),
    (3,  'Pintor',                 'pintor'),
    (4,  'Pedreiro',               'pedreiro'),
    (5,  'Marceneiro',             'marceneiro'),
    (6,  'Marido de aluguel',      'marido-de-aluguel'),
    (7,  'Diarista',               'diarista'),
    (8,  'Jardineiro',             'jardineiro'),
    (9,  'Manicure',               'manicure'),
    (10, 'Cabeleireiro',           'cabeleireiro'),
    (11, 'Barbeiro',               'barbeiro'),
    (12, 'Maquiador',              'maquiador'),
    (13, 'Fotógrafo',              'fotografo'),
    (14, 'Personal trainer',       'personal-trainer'),
    (15, 'Professor particular',   'professor-particular'),
    (16, 'Mecânico',               'mecanico'),
    (17, 'Técnico de informática', 'tecnico-de-informatica'),
    (18, 'Outros',                 'outros');
