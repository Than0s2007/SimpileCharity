/* =====================================================
   Charity Management System - MariaDB schema (v2)
   متوافق مع الـ Models الجديدة (AidType / DonationType = Enum)
   ===================================================== */

CREATE DATABASE IF NOT EXISTS CharityDB
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE CharityDB;

SET NAMES utf8mb4;

/* ---------- Drop (لو الـ script اتشغل أكتر من مرة) ---------- */
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS Aid_Beneficiary;
DROP TABLE IF EXISTS Aid_Donation;
DROP TABLE IF EXISTS Beneficiary_Phone;
DROP TABLE IF EXISTS Donor_Phone;
DROP TABLE IF EXISTS Aid;
DROP TABLE IF EXISTS Donation;
DROP TABLE IF EXISTS Beneficiary;
DROP TABLE IF EXISTS Volunteer;
DROP TABLE IF EXISTS Donor;

SET FOREIGN_KEY_CHECKS = 1;

/* ---------- 1. Donor ---------- */
CREATE TABLE Donor (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    country     VARCHAR(60)  NULL,
    city        VARCHAR(60)  NULL
) ENGINE=InnoDB;

/* ---------- 2. Volunteer ---------- */
CREATE TABLE Volunteer (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(100) NOT NULL,
    gender  VARCHAR(10)  NULL,
    phone   VARCHAR(20)  NULL,
    `role`  VARCHAR(60)  NULL,
    CONSTRAINT CK_Volunteer_Gender CHECK (gender IN ('Male', 'Female'))
) ENGINE=InnoDB;

/* ---------- 3. Beneficiary ---------- */
CREATE TABLE Beneficiary (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    casteType  VARCHAR(100) NULL,          -- نص حر
    city       VARCHAR(60)  NULL,
    street     VARCHAR(150) NULL,
    report     TEXT         NULL           -- وصف حالة المستفيد واحتياجاته
) ENGINE=InnoDB;

/* ---------- 4. Donation ----------
   `type` = 'FINANCIAL' أو 'IN_KIND'
   مالي  : amount > 0 + paymentMethod مطلوبين
   عيني : amount = NULL، واسم الصنف ومواصفاته في description
*/
CREATE TABLE Donation (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    `type`         VARCHAR(20)   NOT NULL,      -- 'FINANCIAL' أو 'IN_KIND'
    amount         DECIMAL(12,2) NULL,
    description    VARCHAR(500)  NULL,
    paymentMethod  VARCHAR(50)   NULL,
    `date`         DATE          NOT NULL DEFAULT (CURDATE()),
    donorId        INT           NOT NULL,
    volunteerId    INT           NULL,

    CONSTRAINT FK_Donation_Donor
        FOREIGN KEY (donorId) REFERENCES Donor(id),
    CONSTRAINT FK_Donation_Volunteer
        FOREIGN KEY (volunteerId) REFERENCES Volunteer(id),

    CONSTRAINT CK_Donation_TypeAmount CHECK (
        (`type` = 'FINANCIAL'
            AND amount IS NOT NULL AND amount > 0
            AND paymentMethod IS NOT NULL)
        OR
        (`type` = 'IN_KIND' AND amount IS NULL)
    )
) ENGINE=InnoDB;

/* ---------- 5. Aid ----------
   `type` = 'FINANCIAL' أو 'IN_KIND'
   مالي  : amount > 0
   عيني : amount = NULL، والوصف في description
*/
CREATE TABLE Aid (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    `type`       VARCHAR(20)   NOT NULL,        -- 'FINANCIAL' أو 'IN_KIND'
    amount       DECIMAL(12,2) NULL,
    description  VARCHAR(500)  NULL,
    `date`       DATE          NOT NULL DEFAULT (CURDATE()),

    CONSTRAINT CK_Aid_TypeAmount CHECK (
        (`type` = 'FINANCIAL'
            AND amount IS NOT NULL AND amount > 0)
        OR
        (`type` = 'IN_KIND' AND amount IS NULL)
    )
) ENGINE=InnoDB;

/* ---------- 6. Donor_Phone ---------- */
CREATE TABLE Donor_Phone (
    donorId  INT         NOT NULL,
    phone    VARCHAR(20) NOT NULL,
    PRIMARY KEY (donorId, phone),
    CONSTRAINT FK_DonorPhone_Donor
        FOREIGN KEY (donorId) REFERENCES Donor(id) ON DELETE CASCADE
) ENGINE=InnoDB;

/* ---------- 7. Beneficiary_Phone ---------- */
CREATE TABLE Beneficiary_Phone (
    beneficiaryId  INT         NOT NULL,
    phone          VARCHAR(20) NOT NULL,
    PRIMARY KEY (beneficiaryId, phone),
    CONSTRAINT FK_BenPhone_Beneficiary
        FOREIGN KEY (beneficiaryId) REFERENCES Beneficiary(id) ON DELETE CASCADE
) ENGINE=InnoDB;

/* ---------- 8. Aid_Donation (M:N) ----------
   usedAmount: المبلغ المأخوذ من التبرع ده للمساعدة دي
   (NULL لو التبرع عيني)
*/
CREATE TABLE Aid_Donation (
    aidId       INT           NOT NULL,
    donationId  INT           NOT NULL,
    usedAmount  DECIMAL(12,2) NULL,
    PRIMARY KEY (aidId, donationId),
    CONSTRAINT FK_AidDonation_Aid
        FOREIGN KEY (aidId) REFERENCES Aid(id) ON DELETE CASCADE,
    CONSTRAINT FK_AidDonation_Donation
        FOREIGN KEY (donationId) REFERENCES Donation(id),
    CONSTRAINT CK_AidDonation_Used CHECK (usedAmount IS NULL OR usedAmount > 0)
) ENGINE=InnoDB;

/* ---------- 9. Aid_Beneficiary (M:N) ---------- */
CREATE TABLE Aid_Beneficiary (
    aidId          INT NOT NULL,
    beneficiaryId  INT NOT NULL,
    PRIMARY KEY (aidId, beneficiaryId),
    CONSTRAINT FK_AidBen_Aid
        FOREIGN KEY (aidId) REFERENCES Aid(id) ON DELETE CASCADE,
    CONSTRAINT FK_AidBen_Beneficiary
        FOREIGN KEY (beneficiaryId) REFERENCES Beneficiary(id)
) ENGINE=InnoDB;

/* ---------- Indexes ---------- */
CREATE INDEX IX_Donation_Date ON Donation(`date`);
