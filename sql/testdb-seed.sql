SET NOCOUNT ON;

USE [TESTDB];

BEGIN TRY
    BEGIN TRANSACTION;

    DELETE FROM dbo.[transaction];
    DELETE FROM dbo.card;
    DELETE FROM dbo.cardholder;

    DBCC CHECKIDENT ('dbo.cardholder', RESEED, 0);
    DBCC CHECKIDENT ('dbo.card', RESEED, 0);
    DBCC CHECKIDENT ('dbo.[transaction]', RESEED, 0);

    INSERT INTO dbo.cardholder (name, ic_no, email, phone, created_at)
    VALUES
        (N'Amir Khan', N'900101-14-1234', N'amir.khan@example.com', N'+60123456789', '2026-01-10T09:00:00'),
        (N'Siti Nurhaliza', N'920415-08-5678', N'siti.nurhaliza@example.com', N'+60177654321', '2026-01-12T11:30:00'),
        (N'Jason Lim', N'880923-10-4521', N'jason.lim@example.com', N'+60199887766', '2026-01-14T14:15:00'),
        (N'Priya Nair', N'950730-05-7788', N'priya.nair@example.com', N'+60112233445', '2026-01-18T16:45:00'),
        (N'Daniel Tan', N'910201-06-3399', N'daniel.tan@example.com', N'+60125556677', '2026-01-21T08:20:00');

    INSERT INTO dbo.card (cardholder_id, masked_pan, bin, status, card_type, created_at, updated_at)
    SELECT id, N'455612******0198', N'455612', N'ACTIVE', N'DEBIT', '2026-01-11T10:00:00', '2026-02-25T09:00:00'
    FROM dbo.cardholder WHERE email = N'amir.khan@example.com';

    INSERT INTO dbo.card (cardholder_id, masked_pan, bin, status, card_type, created_at, updated_at)
    SELECT id, N'521839******4432', N'521839', N'BLOCKED', N'CREDIT', '2026-01-22T12:00:00', '2026-02-10T17:20:00'
    FROM dbo.cardholder WHERE email = N'amir.khan@example.com';

    INSERT INTO dbo.card (cardholder_id, masked_pan, bin, status, card_type, created_at, updated_at)
    SELECT id, N'411111******7788', N'411111', N'ACTIVE', N'DEBIT', '2026-01-13T13:10:00', '2026-02-24T08:50:00'
    FROM dbo.cardholder WHERE email = N'siti.nurhaliza@example.com';

    INSERT INTO dbo.card (cardholder_id, masked_pan, bin, status, card_type, created_at, updated_at)
    SELECT id, N'543210******1122', N'543210', N'ACTIVE', N'CREDIT', '2026-01-25T15:00:00', '2026-02-26T11:05:00'
    FROM dbo.cardholder WHERE email = N'siti.nurhaliza@example.com';

    INSERT INTO dbo.card (cardholder_id, masked_pan, bin, status, card_type, created_at, updated_at)
    SELECT id, N'489537******3344', N'489537', N'ACTIVE', N'DEBIT', '2026-01-15T09:20:00', '2026-02-22T14:30:00'
    FROM dbo.cardholder WHERE email = N'jason.lim@example.com';

    INSERT INTO dbo.card (cardholder_id, masked_pan, bin, status, card_type, created_at, updated_at)
    SELECT id, N'601199******5566', N'601199', N'BLOCKED', N'CREDIT', '2026-01-28T16:10:00', '2026-02-05T10:10:00'
    FROM dbo.cardholder WHERE email = N'priya.nair@example.com';

    INSERT INTO dbo.card (cardholder_id, masked_pan, bin, status, card_type, created_at, updated_at)
    SELECT id, N'356789******9900', N'356789', N'ACTIVE', N'DEBIT', '2026-01-19T08:05:00', '2026-02-27T12:35:00'
    FROM dbo.cardholder WHERE email = N'daniel.tan@example.com';

    INSERT INTO dbo.card (cardholder_id, masked_pan, bin, status, card_type, created_at, updated_at)
    SELECT id, N'400000******6677', N'400000', N'ACTIVE', N'CREDIT', '2026-01-30T18:00:00', '2026-02-28T19:00:00'
    FROM dbo.cardholder WHERE email = N'daniel.tan@example.com';

    INSERT INTO dbo.[transaction] (card_id, amount, currency, merchant_name, txn_time)
    SELECT c.id, v.amount, v.currency, v.merchant_name, v.txn_time
    FROM (
        VALUES
            (N'455612******0198', CAST(125.50 AS DECIMAL(18,2)), N'MYR', N'Tesco Mid Valley', CAST('2026-02-20T10:12:00' AS DATETIME2)),
            (N'455612******0198', CAST(42.90 AS DECIMAL(18,2)), N'MYR', N'Grab', CAST('2026-02-22T19:44:00' AS DATETIME2)),
            (N'455612******0198', CAST(18.70 AS DECIMAL(18,2)), N'MYR', N'Starbucks KLCC', CAST('2026-02-24T08:31:00' AS DATETIME2)),
            (N'521839******4432', CAST(760.00 AS DECIMAL(18,2)), N'MYR', N'Apple Online Store', CAST('2026-02-07T13:05:00' AS DATETIME2)),
            (N'521839******4432', CAST(89.00 AS DECIMAL(18,2)), N'MYR', N'Netflix', CAST('2026-02-08T21:20:00' AS DATETIME2)),
            (N'411111******7788', CAST(220.40 AS DECIMAL(18,2)), N'MYR', N'Watsons', CAST('2026-02-18T16:10:00' AS DATETIME2)),
            (N'411111******7788', CAST(15.20 AS DECIMAL(18,2)), N'MYR', N'FamilyMart', CAST('2026-02-21T11:28:00' AS DATETIME2)),
            (N'411111******7788', CAST(58.60 AS DECIMAL(18,2)), N'MYR', N'Boost', CAST('2026-02-23T09:52:00' AS DATETIME2)),
            (N'543210******1122', CAST(1330.00 AS DECIMAL(18,2)), N'MYR', N'AirAsia', CAST('2026-02-14T07:45:00' AS DATETIME2)),
            (N'543210******1122', CAST(275.30 AS DECIMAL(18,2)), N'MYR', N'Zalora', CAST('2026-02-19T20:11:00' AS DATETIME2)),
            (N'489537******3344', CAST(309.90 AS DECIMAL(18,2)), N'MYR', N'Lotus''s', CAST('2026-02-15T17:03:00' AS DATETIME2)),
            (N'489537******3344', CAST(67.80 AS DECIMAL(18,2)), N'MYR', N'ShopeePay', CAST('2026-02-20T22:40:00' AS DATETIME2)),
            (N'489537******3344', CAST(12.00 AS DECIMAL(18,2)), N'MYR', N'MRT KL', CAST('2026-02-25T07:18:00' AS DATETIME2)),
            (N'601199******5566', CAST(499.00 AS DECIMAL(18,2)), N'MYR', N'IKEA', CAST('2026-02-03T12:55:00' AS DATETIME2)),
            (N'601199******5566', CAST(34.50 AS DECIMAL(18,2)), N'MYR', N'Foodpanda', CAST('2026-02-04T19:07:00' AS DATETIME2)),
            (N'356789******9900', CAST(5.00 AS DECIMAL(18,2)), N'MYR', N'Parking App', CAST('2026-02-22T08:02:00' AS DATETIME2)),
            (N'356789******9900', CAST(149.99 AS DECIMAL(18,2)), N'MYR', N'Steam', CAST('2026-02-26T23:14:00' AS DATETIME2)),
            (N'400000******6677', CAST(980.00 AS DECIMAL(18,2)), N'MYR', N'Agoda', CAST('2026-02-16T18:26:00' AS DATETIME2)),
            (N'400000******6677', CAST(245.00 AS DECIMAL(18,2)), N'MYR', N'Uniqlo', CAST('2026-02-27T14:48:00' AS DATETIME2)),
            (N'400000******6677', CAST(21.30 AS DECIMAL(18,2)), N'MYR', N'7-Eleven', CAST('2026-02-28T09:33:00' AS DATETIME2))
    ) v(masked_pan, amount, currency, merchant_name, txn_time)
    INNER JOIN dbo.card c
        ON c.masked_pan = v.masked_pan;

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;

SELECT 'cardholder' AS table_name, COUNT(*) AS total FROM dbo.cardholder
UNION ALL
SELECT 'card', COUNT(*) FROM dbo.card
UNION ALL
SELECT 'transaction', COUNT(*) FROM dbo.[transaction];
