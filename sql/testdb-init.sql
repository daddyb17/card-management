SET NOCOUNT ON;

IF DB_ID(N'TESTDB') IS NULL
BEGIN
    CREATE DATABASE [TESTDB];
END;
GO

USE [TESTDB];
GO

IF OBJECT_ID(N'dbo.[transaction]', N'U') IS NOT NULL
    DROP TABLE dbo.[transaction];
IF OBJECT_ID(N'dbo.card', N'U') IS NOT NULL
    DROP TABLE dbo.card;
IF OBJECT_ID(N'dbo.cardholder', N'U') IS NOT NULL
    DROP TABLE dbo.cardholder;
GO

CREATE TABLE dbo.cardholder (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    name NVARCHAR(120) NOT NULL,
    ic_no NVARCHAR(50) NOT NULL,
    email NVARCHAR(150) NOT NULL,
    phone NVARCHAR(30) NOT NULL,
    created_at DATETIME2 NOT NULL CONSTRAINT DF_cardholder_created_at DEFAULT SYSDATETIME(),
    CONSTRAINT UQ_cardholder_ic_no UNIQUE (ic_no),
    CONSTRAINT UQ_cardholder_email UNIQUE (email)
);
GO

CREATE TABLE dbo.card (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    cardholder_id BIGINT NOT NULL,
    masked_pan NVARCHAR(30) NOT NULL,
    bin NVARCHAR(6) NOT NULL,
    status NVARCHAR(20) NOT NULL,
    card_type NVARCHAR(20) NOT NULL,
    created_at DATETIME2 NOT NULL CONSTRAINT DF_card_created_at DEFAULT SYSDATETIME(),
    updated_at DATETIME2 NOT NULL CONSTRAINT DF_card_updated_at DEFAULT SYSDATETIME(),
    CONSTRAINT FK_card_cardholder FOREIGN KEY (cardholder_id) REFERENCES dbo.cardholder(id),
    CONSTRAINT CK_card_status CHECK (status IN (N'ACTIVE', N'BLOCKED')),
    CONSTRAINT CK_card_type CHECK (card_type IN (N'DEBIT', N'CREDIT'))
);
GO

CREATE TABLE dbo.[transaction] (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    card_id BIGINT NOT NULL,
    amount DECIMAL(18,2) NOT NULL,
    currency NVARCHAR(10) NOT NULL,
    merchant_name NVARCHAR(160) NOT NULL,
    txn_time DATETIME2 NOT NULL CONSTRAINT DF_transaction_txn_time DEFAULT SYSDATETIME(),
    CONSTRAINT FK_transaction_card FOREIGN KEY (card_id) REFERENCES dbo.card(id)
);
GO

CREATE INDEX IX_card_cardholder_id ON dbo.card(cardholder_id);
CREATE INDEX IX_transaction_card_id ON dbo.[transaction](card_id);
CREATE INDEX IX_transaction_card_id_txn_time ON dbo.[transaction](card_id, txn_time DESC);
GO
