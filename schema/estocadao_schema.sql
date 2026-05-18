CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS public.products (
    id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name        varchar(255) NOT NULL,
    description text,
    sku         varchar(100) NOT NULL UNIQUE,
    category    varchar(100),
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.stock_items (
    id          uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id  uuid NOT NULL REFERENCES public.products(id) ON DELETE CASCADE,
    quantity    integer NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    unit_price  numeric(12, 2) NOT NULL DEFAULT 0 CHECK (unit_price >= 0),
    location    varchar(255),
    updated_at  timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_stock_items_product_id ON public.stock_items(product_id);

CREATE OR REPLACE FUNCTION public.set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS products_updated_at ON public.products;
CREATE TRIGGER products_updated_at
    BEFORE UPDATE ON public.products
    FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

DROP TRIGGER IF EXISTS stock_items_updated_at ON public.stock_items;
CREATE TRIGGER stock_items_updated_at
    BEFORE UPDATE ON public.stock_items
    FOR EACH ROW EXECUTE FUNCTION public.set_updated_at();

CREATE OR REPLACE VIEW public.stock_summary AS
SELECT
    p.id   AS product_id,
    p.name AS product_name,
    COALESCE(SUM(s.quantity), 0)::integer AS total_quantity
FROM public.products p
LEFT JOIN public.stock_items s ON s.product_id = p.id
GROUP BY p.id, p.name;

ALTER TABLE public.products ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.stock_items ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS products_all ON public.products;
CREATE POLICY products_all ON public.products
    FOR ALL USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS stock_items_all ON public.stock_items;
CREATE POLICY stock_items_all ON public.stock_items
    FOR ALL USING (true) WITH CHECK (true);

GRANT SELECT ON public.stock_summary TO anon, authenticated, service_role;
GRANT ALL ON public.products TO anon, authenticated, service_role;
GRANT ALL ON public.stock_items TO anon, authenticated, service_role;
