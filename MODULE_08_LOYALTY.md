# Модуль 08 — Loyalty (Программа лояльности)

**Статус:** ⬜ Не начат  
**Релиз:** Release 2  
**Зависимости:**
- `MODULE_01_AUTH` — пользователи
- `MODULE_04_ORDER` — начисление баллов после оплаты заказа (событие `PaymentSucceeded`)
- `MODULE_05_PAYMENT` — Kafka событие `PaymentSucceeded`

---

## Описание
Бонусные баллы, кэшбэк, уровни лояльности (Silver/Gold/Platinum), персональные акции.

---

## Подзадачи

### 1. Сущности БД
- [ ] Entity `LoyaltyAccount` (id, userId, totalPoints, availablePoints, tier, createdAt)
- [ ] Enum `LoyaltyTier`: STANDARD, SILVER, GOLD, PLATINUM
- [ ] Entity `PointTransaction` (id, loyaltyAccountId, type: EARN/SPEND/EXPIRE, amount, orderId, description, createdAt)
- [ ] Entity `LoyaltyTierRule` (id, tier, minTotalSpend, cashbackPercent, bonusMultiplier)
- [ ] Entity `PersonalPromo` (id, userId, discountType, value, minOrderAmount, expiresAt, used)
- [ ] Flyway миграции

### 2. Repository слой
- [ ] `LoyaltyAccountRepository` — по userId
- [ ] `PointTransactionRepository` — история транзакций пользователя
- [ ] `PersonalPromoRepository` — активные акции пользователя

### 3. Service слой
- [ ] `LoyaltyService.getAccount(userId)` — баланс и уровень
- [ ] `LoyaltyService.earnPoints(userId, orderId, amount)` — начислить баллы по кэшбэку уровня
- [ ] `LoyaltyService.spendPoints(userId, orderId, points)` — списать баллы при оплате
- [ ] `LoyaltyService.recalculateTier(userId)` — пересчитать уровень по суммарным тратам
- [ ] `LoyaltyService.expirePoints()` — scheduler: сгорание баллов (18 месяцев)
- [ ] `LoyaltyService.getTransactionHistory(userId)` — история

### 4. Kafka Consumer
- [ ] Слушать `PaymentSucceeded` → вызвать `earnPoints()`
- [ ] Слушать `OrderCancelled` → откатить начисленные баллы

### 5. REST API

#### Пользователь:
- [ ] `GET /api/v1/loyalty/account` — баланс, уровень, кэшбэк %
- [ ] `GET /api/v1/loyalty/transactions` — история баллов
- [ ] `GET /api/v1/loyalty/promos` — мои персональные акции

#### Административные:
- [ ] `POST /api/v1/admin/loyalty/promo` — создать персональную акцию для пользователя
- [ ] `GET /api/v1/admin/loyalty/tiers` — настройки уровней
- [ ] `PUT /api/v1/admin/loyalty/tiers/{tier}` — изменить условия уровня
- [ ] `POST /api/v1/admin/loyalty/grant` — ручное начисление баллов

### 6. DTO
- [ ] `LoyaltyAccountResponse` (points, tier, cashbackPercent, nextTierThreshold)
- [ ] `PointTransactionResponse`
- [ ] `PersonalPromoResponse`

### 7. Интеграция с корзиной
- [ ] При checkout — показывать доступные баллы к списанию
- [ ] `CartService.applyLoyaltyPoints()` — применить баллы (доработка модуля Cart)

### 8. Тесты
- [ ] Unit тесты: `recalculateTier()`, `earnPoints()`
- [ ] Integration тесты: Kafka consumer `PaymentSucceeded` → начисление

---

## Результат модуля
Полная loyalty-система. Пользователи копят и тратят баллы, получают персональные акции.