USE reggie;
-- 清掉自动化测试产生的数据，保留手工插入的 2 条演示订单（id 10001、10002）
DELETE FROM order_detail WHERE order_id NOT IN (10001, 10002);
DELETE FROM orders WHERE id NOT IN (10001, 10002);
DELETE FROM shopping_cart;
DELETE FROM address_book;
DELETE FROM user;

SELECT (SELECT COUNT(*) FROM user) AS u,
       (SELECT COUNT(*) FROM address_book) AS addr,
       (SELECT COUNT(*) FROM shopping_cart) AS cart,
       (SELECT COUNT(*) FROM orders) AS o,
       (SELECT COUNT(*) FROM order_detail) AS od,
       (SELECT COUNT(*) FROM dish) AS dish,
       (SELECT COUNT(*) FROM setmeal) AS setmeal,
       (SELECT COUNT(*) FROM category) AS cat;
