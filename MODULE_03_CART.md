# Модуль 03 — Cart (Корзина)

**Статус:** ⬜ Не начат  
**Релиз:** MVP  
**Зависимости:**
- `MODULE_01_AUTH` — различение гостя и авторизованного пользователя
- `MODULE_02_CATALOG` — получение актуальной цены и остатков товара

---

## Описание
Гостевая и персистентная корзина. Слияние корзин при входе. Промокоды, бонусы, пересчёт скидок.

---

## Подзадачи

### 1. Хранение корзины
- [ ] Добавить зависимость `spring-boot-starter-data-redis` в build.gradle
- [ ] Настроить Redis (Docker Compose + application.properties)
- [ ] Определить стратегию хранения:
  - Гостевая корзина → Redis (ключ: `cart:guest:{sessionId}`, TTL 7 дней)
  - Авторизованная → Redis (ключ: `cart:user:{userId}`)

### 2. Сущности / модели корзины
- [ ] `CartItem` (productId, quantity, price, discountPrice, productName, imageUrl)
- [ ] `Cart` (id, userId/sessionId, items: List<CartItem>, promoCode, totalPrice, discountAmount)
- [ ] Сериализация Cart в JSON для Redis

### 3. Service слой
- [ ] `CartService.getCart(userId/sessionId)` — получить корзину
- [ ] `CartService.addItem()` — добавить товар, проверить наличие в Stock (Catalog)
- [ ] `CartService.updateQuantity()` — изменить количество
- [ ] `CartService.removeItem()` — удалить позицию
- [ ] `CartService.clearCart()` — очистить корзину
- [ ] `CartService.mergeCart()` — слияние гостевой + авторизованной при логине
- [ ] `CartService.applyPromoCode()` — применить промокод (заглушка до модуля Order)
- [ ] `CartService.calculateTotal()` — пересчёт итоговой суммы с учётом скидок

### 4. REST API
- [ ] `GET /api/v1/cart` — получить корзину (гость по sessionId из cookie, юзер по токену)
- [ ] `POST /api/v1/cart/items` — добавить товар `{productId, quantity}`
- [ ] `PUT /api/v1/cart/items/{productId}` — изменить количество `{quantity}`
- [ ] `DELETE /api/v1/cart/items/{productId}` — удалить позицию
- [ ] `DELETE /api/v1/cart` — очистить корзину
- [ ] `POST /api/v1/cart/promo` — применить промокод `{code}`
- [ ] `POST /api/v1/cart/merge` — слияние корзин после логина (вызывается из Auth flow)

### 5. DTO
- [ ] `CartResponse` (items, promoCode, subtotal, discountAmount, total)
- [ ] `AddItemRequest` (productId, quantity)
- [ ] `UpdateQuantityRequest` (quantity)

### 6. Бизнес-правила
- [ ] Максимум 50 позиций в корзине
- [ ] Если товар вышел из наличия — пометить в корзине флагом `outOfStock`
- [ ] При слиянии корзин — суммировать quantity (но не превышать stock)

### 7. Тесты
- [ ] Unit тесты: `CartService.mergeCart()`, `calculateTotal()`
- [ ] Integration тесты с Redis: add, update, remove, merge

---

## Результат модуля
Работающая корзина. Модуль Order (следующий) читает корзину и создаёт заказ из её содержимого.