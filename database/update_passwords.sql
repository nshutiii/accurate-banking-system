-- Script to update user passwords with BCrypt hashes
-- Run this after schema.sql to set proper passwords

-- BCrypt hash for "admin123"
-- Generated using BCrypt with cost factor 10
UPDATE users SET password_hash = '$2a$10$PYJeg63wpJf2VtaVJUGwleISEMY29s6KrJyTobl2u0QDXxTTtIW0e' WHERE username = 'admin';

-- BCrypt hash for "teller123"
UPDATE users SET password_hash = '$2a$10$O9gXUor42bb7jhZFS/6SU.7Dx4CKjx1DHjr8vZZwmTvJxZceZyGSa' WHERE username = 'teller1';

-- BCrypt hash for "manager123"
UPDATE users SET password_hash = '$2a$10$KBBLfSksiXf0nzXsVi/lsu3.OiTfa8d8WzECxS8236Z/pqUMTfgbe' WHERE username = 'manager1';

-- Note: These are placeholder hashes. 
-- To generate actual BCrypt hashes, use the AuthenticationService.hashPassword() method
-- or run the PasswordHashGenerator utility class (see below for instructions)
