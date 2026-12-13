CREATE TABLE IF NOT EXISTS company(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(80) NOT NULL,
    industry   VARCHAR(80) NOT NULL,
    website    VARCHAR(80),
    date       DATE        NOT NULL
);

CREATE TABLE IF NOT EXISTS offer(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(80) NOT NULL,
    company_id  BIGINT      NOT NULL,
    status      ENUM('accepted', 'rejected', 'pending', 'interview') NOT NULL,
    date        DATE        NOT NULL,
    link        VARCHAR(255),
    description VARCHAR(255),
    notes       VARCHAR(255),
    salary      DECIMAL(10, 2),

    CONSTRAINT fk_company_id FOREIGN KEY (company_id)
        REFERENCES company(id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS interview(
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    offer_id BIGINT NOT NULL,
    date     DATE   NOT NULL,
    notes    VARCHAR(255),
    type     ENUM('telephone', 'technical', 'onsite', 'online') NOT NULL,
    outcome  ENUM('pending', 'positive', 'negative')            NOT NULL,

    CONSTRAINT fk_offer_id FOREIGN KEY (offer_id)
        REFERENCES offer(id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS contact(
                                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                      name VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL,
    phone VARCHAR(30),
    company_id BIGINT NOT NULL,
    position VARCHAR(80) NOT NULL,
    date DATE NOT NULL,
    notes VARCHAR(255),

    CONSTRAINT fk_contact_company
    FOREIGN KEY (company_id)
    REFERENCES company(id)
    ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS contact_offer(
                                            contact_id BIGINT NOT NULL,
                                            offer_id BIGINT NOT NULL,

                                            PRIMARY KEY (contact_id, offer_id),

    CONSTRAINT fk_contact_offer_contact
    FOREIGN KEY (contact_id)
    REFERENCES contact(id)
    ON DELETE CASCADE,

    CONSTRAINT fk_contact_offer_offer
    FOREIGN KEY (offer_id)
    REFERENCES offer(id)
    ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS offer_note(
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    offer_id BIGINT       NOT NULL,
    date     DATE         NOT NULL,
    content  VARCHAR(500) NOT NULL,

    CONSTRAINT fk_offer_note_offer FOREIGN KEY (offer_id)
        REFERENCES offer(id)
        ON DELETE CASCADE
);