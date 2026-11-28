CREATE TABLE IF NOT EXISTS tokens_renovacion (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario VARCHAR(120) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    token_hash CHAR(64) NOT NULL,
    expira DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_tokens_renovacion_hash UNIQUE (token_hash)
) ENGINE=InnoDB;
