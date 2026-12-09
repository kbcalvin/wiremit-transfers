-- Wiremit Transfers Database
-- Task 1: Database schema

-- Create customers table
CREATE TABLE customers (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE
);



-- Create recipients table
CREATE TABLE recipients (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,

    CONSTRAINT fk_recipient_customer
                        FOREIGN KEY (customer_id)
                        REFERENCES customers(id),

    CONSTRAINT uq_recipient_customer
                        UNIQUE (id, customer_id)
);



-- Create transfers table
CREATE TABLE transfers (
                           id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                           customer_id BIGINT NOT NULL,
                           recipient_id BIGINT NOT NULL,
                           amount NUMERIC(10,2) NOT NULL,
                           fee NUMERIC(10,2) NOT NULL,
                           total NUMERIC(10,2) NOT NULL,
                           status VARCHAR(10) NOT NULL DEFAULT 'PENDING',
                           created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           CONSTRAINT fk_transfer_customer
                               FOREIGN KEY (customer_id)
                                   REFERENCES customers(id),

                           CONSTRAINT fk_transfer_recipient
                               FOREIGN KEY (recipient_id, customer_id)
                                   REFERENCES recipients(id, customer_id),

                           CONSTRAINT chk_transfer_amount
                               CHECK (amount BETWEEN 10.00 AND 1000.00),

                           CONSTRAINT chk_transfer_fee
                               CHECK (fee = ROUND(GREATEST(amount * 0.03, 2.00), 2)),

                           CONSTRAINT chk_transfer_total
                               CHECK (total = amount + fee),

                           CONSTRAINT chk_transfer_status
                               CHECK (status IN ('PENDING', 'PAID', 'FAILED', 'CANCELLED'))
);



-- Insert sample customers
INSERT INTO customers (name, email)
VALUES
    ('Kelly Candy', 'kelly@example.com'),
    ('Kudakwashe Bamusi', 'kuda@example.com'),
    ('Calvin Banda', 'calvin@example.com');



-- Insert sample recipients
INSERT INTO recipients (customer_id, name)
VALUES
    (1, 'Martha Grey'),
    (1, 'Tasha Moyo'),
    (2, 'Dons Marumisa'),
    (3, 'Nyasha Muti');


-- Insert sample transfers
INSERT INTO transfers (customer_id, recipient_id, amount, fee, total, status, created_at)
VALUES
    (1, 1, 100.00, 3.00, 103.00, 'PAID', CURRENT_TIMESTAMP - INTERVAL '2 days'),

    (1, 2, 50.00, 2.00, 52.00, 'PENDING', CURRENT_TIMESTAMP - INTERVAL '3 hours'),

    (1, 1, 250.00, 7.50, 257.50, 'PAID', CURRENT_TIMESTAMP - INTERVAL '1 day'),

    (1, 2, 10.00, 2.00, 12.00, 'FAILED', CURRENT_TIMESTAMP - INTERVAL '4 days'),

    (1, 1, 500.00, 15.00, 515.00, 'CANCELLED', CURRENT_TIMESTAMP - INTERVAL '5 days'),

    (2, 3, 1000.00, 30.00, 1030.00, 'PAID', CURRENT_TIMESTAMP - INTERVAL '1 month'),

    (2, 3, 66.67, 2.00, 68.67, 'PENDING', CURRENT_TIMESTAMP - INTERVAL '2 hours'),

    (2, 3, 200.00, 6.00, 206.00, 'PAID', CURRENT_TIMESTAMP - INTERVAL '3 days'),

    (2, 3, 80.00, 2.40, 82.40, 'PENDING', CURRENT_TIMESTAMP - INTERVAL '20 minutes'),

    (2, 3, 300.00, 9.00, 309.00, 'FAILED', CURRENT_TIMESTAMP - INTERVAL '1 month'),

    (1, 2, 177.00, 5.31, 182.31, 'PENDING', CURRENT_TIMESTAMP - INTERVAL '13 minutes');