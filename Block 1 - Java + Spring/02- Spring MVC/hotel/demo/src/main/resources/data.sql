CREATE TABLE habitaciones (
    id SERIAL PRIMARY KEY,
    numero VARCHAR(10) NOT NULL UNIQUE,
    piso INT NOT NULL,
    tipo VARCHAR(50) NOT NULL, -- ej: 'individual', 'doble', 'suite'
    capacidad INT NOT NULL DEFAULT 2 CHECK (capacidad > 0),
    precio_noche NUMERIC(10, 2) NOT NULL CHECK (precio_noche >= 0),
    estado VARCHAR(20) NOT NULL DEFAULT 'disponible' CHECK (estado IN ('disponible', 'ocupada', 'limpieza', 'mantenimiento')),
    descripcion TEXT,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO habitaciones (numero, piso, tipo, capacidad, precio_noche, estado, descripcion) VALUES
('101', 1, 'individual', 1, 75.00, 'disponible', 'Habitación individual interior con cama de 105 cm y escritorio.'),
('102', 1, 'individual', 1, 80.00, 'ocupada', 'Habitación individual exterior con vistas al jardín.'),
('103', 1, 'doble', 2, 110.00, 'disponible', 'Habitación doble estándar con dos camas individuales.'),
('104', 1, 'doble', 2, 115.00, 'limpieza', 'Habitación doble con cama de matrimonio y balcón.'),
('201', 2, 'doble', 2, 120.00, 'disponible', 'Habitación doble superior en segunda planta con luz natural.'),
('202', 2, 'doble', 3, 145.00, 'ocupada', 'Habitación doble con cama supletoria para tercer huésped.'),
('203', 2, 'suite', 2, 210.00, 'disponible', 'Junior Suite con salón independiente y bañera de hidromasaje.'),
('204', 2, 'doble', 2, 115.00, 'mantenimiento', 'Habitación doble estándar en revisión de climatización.'),
('301', 3, 'suite', 4, 280.00, 'disponible', 'Suite familiar con dos dormitorios y terraza panorámica.'),
('302', 3, 'suite', 2, 320.00, 'ocupada', 'Suite presidencial en última planta con vistas despejadas.');