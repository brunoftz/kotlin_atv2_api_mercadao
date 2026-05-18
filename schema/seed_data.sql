INSERT INTO public.products (id, name, description, sku, category) VALUES
    ('a1000001-0000-4000-8000-000000000001', 'Caneta Azul', 'Caneta esferográfica azul 1.0 mm', 'CANETA-AZUL-001', 'Papelaria'),
    ('a1000002-0000-4000-8000-000000000002', 'Caderno A4', 'Caderno brochura 200 folhas', 'CADERNO-A4-200', 'Papelaria'),
    ('a1000003-0000-4000-8000-000000000003', 'Grampeador', 'Grampeador de mesa até 25 folhas', 'GRAMP-25', 'Escritório'),
    ('a1000004-0000-4000-8000-000000000004', 'Resma Papel A4', 'Pacote com 500 folhas sulfite 75g', 'PAPEL-A4-500', 'Papelaria'),
    ('a1000005-0000-4000-8000-000000000005', 'Marcador Texto', 'Marca-texto amarelo', 'MARCA-TEX-AM', 'Papelaria');

INSERT INTO public.stock_items (product_id, quantity, unit_price, location) VALUES
    ('a1000001-0000-4000-8000-000000000001', 200, 2.50, 'Prateleira A1'),
    ('a1000001-0000-4000-8000-000000000001', 150, 2.45, 'Prateleira A2'),
    ('a1000002-0000-4000-8000-000000000002', 80, 18.90, 'Corredor B3'),
    ('a1000002-0000-4000-8000-000000000002', 40, 18.50, 'Corredor B4'),
    ('a1000003-0000-4000-8000-000000000003', 25, 35.00, 'Prateleira C1'),
    ('a1000004-0000-4000-8000-000000000004', 30, 28.99, 'Depósito D1'),
    ('a1000005-0000-4000-8000-000000000005', 120, 4.20, 'Prateleira A3');
