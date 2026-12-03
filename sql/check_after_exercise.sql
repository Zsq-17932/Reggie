USE reggie;
DELETE FROM shopping_cart;
DELETE FROM address_book;
DELETE FROM user;
SELECT id, username, token_version, password = MD5('123456') AS pwd_is_123456, status FROM employee;
SELECT COUNT(*) AS users FROM user;
