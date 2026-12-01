CREATE TABLE users (
                       id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                       phone           VARCHAR(15)  NOT NULL,
                       password_hash   VARCHAR(255) NOT NULL,
                       role            VARCHAR(20)  NOT NULL,
                       phone_verified  BOOLEAN      NOT NULL DEFAULT FALSE,
                       active          BOOLEAN      NOT NULL DEFAULT TRUE,
                       created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       CONSTRAINT uk_users_phone UNIQUE (phone),
                       CONSTRAINT chk_users_role CHECK (role IN ('DONOR', 'HOSPITAL'))
);

CREATE TABLE donors (
                        id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
                        user_id             BIGINT       NOT NULL,
                        name                VARCHAR(100) NOT NULL,
                        blood_group         VARCHAR(15)  NOT NULL,
                        city                VARCHAR(100) NOT NULL,
                        latitude            DOUBLE,
                        longitude           DOUBLE,
                        last_donation_date  DATE,
                        donation_count      INT          NOT NULL DEFAULT 0,
                        available           BOOLEAN      NOT NULL DEFAULT TRUE,
                        active              BOOLEAN      NOT NULL DEFAULT TRUE,
                        created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        CONSTRAINT uk_donors_user UNIQUE (user_id),
                        CONSTRAINT fk_donors_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE hospitals (
                           id          BIGINT AUTO_INCREMENT PRIMARY KEY,
                           user_id     BIGINT       NOT NULL,
                           name        VARCHAR(150) NOT NULL,
                           city        VARCHAR(100) NOT NULL,
                           address     VARCHAR(255),
                           latitude    DOUBLE,
                           longitude   DOUBLE,
                           active      BOOLEAN      NOT NULL DEFAULT TRUE,
                           created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                           CONSTRAINT uk_hospitals_user UNIQUE (user_id),
                           CONSTRAINT fk_hospitals_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE emergency_requests (
                                    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
                                    hospital_id       BIGINT      NOT NULL,
                                    blood_group       VARCHAR(15) NOT NULL,
                                    units_needed      INT         NOT NULL,
                                    units_fulfilled   INT         NOT NULL DEFAULT 0,
                                    urgency           VARCHAR(20) NOT NULL DEFAULT 'HIGH',
                                    status            VARCHAR(30) NOT NULL DEFAULT 'PENDING',
                                    escalation_level  INT         NOT NULL DEFAULT 0,
                                    version           BIGINT      NOT NULL DEFAULT 0,
                                    active            BOOLEAN     NOT NULL DEFAULT TRUE,
                                    created_at        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    updated_at        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                    CONSTRAINT fk_requests_hospital FOREIGN KEY (hospital_id) REFERENCES hospitals (id),
                                    CONSTRAINT chk_requests_units CHECK (units_needed > 0 AND units_fulfilled >= 0)
);

CREATE TABLE donor_responses (
                                 id            BIGINT AUTO_INCREMENT PRIMARY KEY,
                                 request_id    BIGINT      NOT NULL,
                                 donor_id      BIGINT      NOT NULL,
                                 status        VARCHAR(20) NOT NULL DEFAULT 'NOTIFIED',
                                 notified_at   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 responded_at  TIMESTAMP   NULL,
                                 CONSTRAINT uk_response_request_donor UNIQUE (request_id, donor_id),
                                 CONSTRAINT fk_responses_request FOREIGN KEY (request_id) REFERENCES emergency_requests (id),
                                 CONSTRAINT fk_responses_donor   FOREIGN KEY (donor_id)   REFERENCES donors (id)
);
