CREATE TABLE clients (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    age INTEGER NOT NULL CHECK (age >= 0)
);

CREATE TABLE service_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE service_requests (
    id BIGSERIAL PRIMARY KEY,
    client_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    description TEXT,
    CONSTRAINT fk_service_request_client
        FOREIGN KEY (client_id) REFERENCES clients(id),
    CONSTRAINT fk_service_request_category
        FOREIGN KEY (category_id) REFERENCES service_categories(id)
);

CREATE INDEX idx_service_requests_client_id ON service_requests(client_id);
CREATE INDEX idx_service_requests_category_id ON service_requests(category_id);
