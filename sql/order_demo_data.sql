-- =============================================================
-- 订单演示数据（管理端订单明细页面用）
-- 用户端下单功能还没写，先手工插两条示例订单
-- =============================================================
USE reggie;

DELETE FROM order_detail WHERE order_id IN (10001, 10002);
DELETE FROM orders WHERE id IN (10001, 10002);

INSERT INTO `orders`
(`id`, `number`, `status`, `user_id`, `address_book_id`, `order_time`, `checkout_time`, `pay_method`, `pay_status`,
 `amount`, `remark`, `phone`, `address`, `user_name`, `consignee`, `delivery_status`, `tableware_status`)
VALUES
(10001, '2026112600001', 2, 1001, 1, '2026-11-26 11:30:00', '2026-11-26 11:31:00', 1, 1,
 110.00, '少放辣', '13312345678', '北京市昌平区建材城西路9号', '黑马', '黑马', 1, 0),
(10002, '2026112600002', 3, 1002, 2, '2026-11-26 12:15:00', '2026-11-26 12:16:00', 2, 1,
 88.00, NULL, '13800001111', '上海市徐汇区漕溪北路100号', '小明', '小明', 1, 0);

INSERT INTO `order_detail`
(`id`, `name`, `image`, `order_id`, `dish_id`, `setmeal_id`, `dish_flavor`, `number`, `amount`)
VALUES
(20001, '剁椒鱼头', '', 10001, 102, NULL, '中辣', 1, 68.00),
(20002, '开水白菜', '', 10001, 101, NULL, '无糖', 1, 42.00),
(20003, '工作日超值A餐', '', 10002, NULL, 201, NULL, 1, 88.00);
