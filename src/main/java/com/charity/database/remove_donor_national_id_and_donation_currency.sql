-- Run once on existing databases after backing up any values that must be retained.
USE CharityDB;

ALTER TABLE Donor
    DROP INDEX UQ_Donor_NationalId,
    DROP COLUMN nationalId;

ALTER TABLE Donation
    DROP COLUMN currency;
