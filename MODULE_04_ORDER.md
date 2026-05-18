# Модуль 04 — Order (Заказы)

**Статус:** ⬜ Не начат  
**Релиз:** MVP  
**Зависимости:**
- `MODULE_01_AUTH` — авторизация покупателя
- `MODULE_02_CATALOG` — данные о товарах, ценах
- `MODULE_03_CART` — содержимое корзины для создания заказа
- `MODULE_06_INVENTORY` — резервирование остатков при создании заказа

---

## Описание
Жизненный цикл заказа от оформления до доставки. Checkout в 4 шага: контакты → доставка → оплата → подтверждение.

---

## Подзадачи

### 1. Сущности БД
- [ ] Entity `Order` (id, userId, status, totalAmount, discountAmount, promoCode, createdAt, updatedAt)
- [ ] Entity `OrderItem` (id, orderId, productId, productName, sku, quantity, price, discountPrice)
- [ ] Entity `OrderAddress` (id, orderId, city, street, house, apartment, zip, recipientName, phone)
- [ ] Entity `Return` (id, orderId, reason, status, createdAt)
- [ ] Enum `OrderStatus`: PENDING, CONFIRMED, PAID, ASSEMBLING, SHIPPED, DELIVERED, CANCELLED, RETURNED
- [ ] Flyway миграции

### 2. Repository слой
- [ ] `OrderRepository` — поиск по userId, статусу, диапазону дат
- [ ] `OrderItemRepository`
- [ ] `ReturnRepository`

### 3. Service слой — Checkout
- [ ] `CheckoutService.initCheckout()` — из корзины создать черновик заказа (PENDING)
- [ ] `CheckoutService.setContacts()` — имя, email, телефон
- [ ] `CheckoutService.setDelivery()` — выбор способа доставки + адрес / пункт выдачи
- [ ] `CheckoutService.setPaymentMethod()` — выбор метода оплаты
- [ ] `CheckoutService.confirmOrder()` — финальное подтверждение, резервирование stock

### 4. Service слой — Управление заказами
- [ ] `OrderService.getById()` — получить заказ по id
- [ ] `OrderService.getByUser()` — история заказов пользователя
- [ ] `OrderService.cancel()` — отмена заказа (только статусы PENDING, CONFIRMED)
- [ ] `OrderService.reorder()` — повторить заказ (добавить все позиции в корзину)
- [ ] `OrderService.createReturn()` — оформить возврат
- [ ] `OrderService.updateStatus()` — смена статуса (ADMIN)

### 5. Промокоды
- [ ] Entity `PromoCode` (id, code, discountType: PERCENT/FIXED, value, minOrderAmount, usageLimit, usedCount, expiresAt)
- [ ] `PromoCodeService.validate()` — проверить код
- [ ] `PromoCodeService.apply()` — применить скидку к заказу

### 6. Доставка
- [ ] Entity `DeliveryMethod` (id, name: COURIER/PICKUP/PICKUP_POINT, price)
- [ ] Заглушки для CDEK и Boxberry (реальная интеграция — Release 2)
- [ ] `DeliveryService.calculateCost()` — расчёт стоимости

### 7. REST API

#### Checkout:
- [ ] `POST /api/v1/checkout/init` — создать черновик из корзины
- [ ] `PUT /api/v1/checkout/{orderId}/contacts`
- [ ] `PUT /api/v1/checkout/{orderId}/delivery`
- [ ] `PUT /api/v1/checkout/{orderId}/payment`
- [ ] `POST /api/v1/checkout/{orderId}/confirm`

#### Заказы пользователя:
- [ ] `GET /api/v1/orders` — история заказов
- [ ] `GET /api/v1/orders/{id}` — детали заказа
- [ ] `POST /api/v1/orders/{id}/cancel`
- [ ] `POST /api/v1/orders/{id}/reorder`
- [ ] `POST /api/v1/orders/{id}/return`

#### Административные:
- [ ] `GET /api/v1/admin/orders` — все заказы с фильтрами
- [ ] `PUT /api/v1/admin/orders/{id}/status`

### 8. DTO
- [ ] `OrderResponse`, `OrderDetailResponse`, `OrderItemResponse`
- [ ] `CheckoutRequest`, `DeliveryRequest`, `ContactsRequest`
- [ ] `ReturnRequest`

### 9. События (Kafka — подготовка)
- [ ] Публикация события `OrderCreated` после подтверждения
- [ ] Публикация события `OrderCancelled` при отмене

### 10. Тесты
- [ ] Unit тесты: `CheckoutService`, `PromoCodeService`
- [ ] Integration тесты: полный flow checkout

---

## Результат модуля
Полный checkout и управление заказами. Модуль Payment (следующий) привязывается к `orderId` из этого модуля.