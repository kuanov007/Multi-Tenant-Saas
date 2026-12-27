CREATE TABLE companies (
                           id BIGSERIAL PRIMARY KEY,
                           name VARCHAR(150) NOT NULL,
                           slug VARCHAR(100) NOT NULL UNIQUE,
                           is_active BOOLEAN NOT NULL DEFAULT TRUE,
                           created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP WITH TIME ZONE,
                           is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE UNIQUE INDEX idx_company_slug ON companies (slug);

CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       company_id BIGINT REFERENCES companies(id),
                       full_name VARCHAR(100) NOT NULL,
                       username VARCHAR(60) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       phone VARCHAR(20),
                       role VARCHAR(20) NOT NULL,
                       is_active BOOLEAN NOT NULL DEFAULT TRUE,
                       created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP WITH TIME ZONE,
                       is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
                       CONSTRAINT chk_user_role CHECK (role IN ('SUPER_ADMIN', 'OWNER', 'SELLER'))
);

CREATE INDEX idx_user_company_role ON users (company_id, role);
CREATE UNIQUE INDEX idx_user_username ON users (username);

CREATE TABLE products (
                          id BIGSERIAL PRIMARY KEY,
                          company_id BIGINT NOT NULL REFERENCES companies(id),
                          name VARCHAR(150) NOT NULL,
                          sku VARCHAR(50),
                          category VARCHAR(50),
                          size VARCHAR(20),
                          color VARCHAR(30),
                          image_url VARCHAR(500),
                          cost_price NUMERIC(12, 2) NOT NULL,
                          sell_price NUMERIC(12, 2) NOT NULL,
                          quantity INT NOT NULL DEFAULT 0,
                          version BIGINT NOT NULL DEFAULT 0, -- Optimistic Locking
                          created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP WITH TIME ZONE,
                          is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
                          CONSTRAINT uk_product_company_sku UNIQUE (company_id, sku),
                          CONSTRAINT chk_product_qty_non_negative CHECK (quantity >= 0)
);

CREATE INDEX idx_product_company_active ON products (company_id, is_deleted);

CREATE TABLE sales (
                       id BIGSERIAL PRIMARY KEY,
                       company_id BIGINT NOT NULL REFERENCES companies(id),
                       product_id BIGINT NOT NULL REFERENCES products(id),
                       seller_id BIGINT NOT NULL REFERENCES users(id),
                       quantity INT NOT NULL,
                       unit_price NUMERIC(12, 2) NOT NULL,
                       cost_price NUMERIC(12, 2) NOT NULL, -- Snapshot: o'sha paytdagi kelish narxi
                       total_amount NUMERIC(12, 2) NOT NULL,
                       payment_type VARCHAR(20) NOT NULL,
                       created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP WITH TIME ZONE,
                       is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
                       CONSTRAINT chk_sale_payment_type CHECK (payment_type IN ('CASH', 'CARD', 'TRANSFER', 'DEBT')),
                       CONSTRAINT chk_sale_qty_positive CHECK (quantity > 0)
);

CREATE INDEX idx_sale_company_created ON sales (company_id, created_at);
CREATE INDEX idx_sale_seller_created ON sales (seller_id, created_at);

CREATE TABLE expenses (
                          id BIGSERIAL PRIMARY KEY,
                          company_id BIGINT NOT NULL REFERENCES companies(id),
                          user_id BIGINT NOT NULL REFERENCES users(id),
                          title VARCHAR(150) NOT NULL,
                          amount NUMERIC(12, 2) NOT NULL,
                          payment_type VARCHAR(20) NOT NULL,
                          note TEXT,
                          created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP WITH TIME ZONE,
                          is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
                          CONSTRAINT chk_expense_payment_type CHECK (payment_type IN ('CASH', 'CARD', 'TRANSFER')),
                          CONSTRAINT chk_expense_amount_positive CHECK (amount > 0)
);

CREATE INDEX idx_expense_company_created ON expenses (company_id, created_at);
CREATE INDEX idx_expense_user_created ON expenses (user_id, created_at);