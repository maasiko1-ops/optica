# Модуль 05 — Payment (Платежи)

**Статус:** ⬜ Не начат  
**Релиз:** MVP  
**Зависимости:**
- `MODULE_01_AUTH` — авторизация
- `MODULE_04_ORDER` — orderId, сумма к оплате, смена статуса заказа после оплаты

---

## Описание
Интеграция с ЮKassa, Т-Банк, СБП. Поддержка карт, Apple Pay, Google Pay. Webhook-обработка событий оплаты.

---

## Подзадачи

### 1. Сущности БД
- [ ] Entity `Payment` (id, orderId, amount, currency, status, provider, providerPaymentId, createdAt, updatedAt)
- [ ] Enum `PaymentStatus`: PENDING, SUCCEEDED, FAILED, CANCELLED, REFUNDED
- [ ] Enum `PaymentProvider`: YOOKASSA, TBANK, SBP
- [ ] Flyway миграция

### 2. Repository слой
- [ ] `PaymentRepository` — поиск по orderId, providerPaymentId

### 3. Интеграция ЮKassa
- [ ] Добавить HTTP-клиент (RestClient / WebClient)
- [ ] `YooKassaClient.createPayment()` — создание платежа, получение URL для редиректа
- [ ] `YooKassaClient.getPayment()` — проверка статуса
- [ ] `YooKassaClient.refundPayment()` — возврат средств
- [ ] Настройка API-ключей в application.properties

### 4. Интеграция Т-Банк (заглушка на MVP)
- [ ] `TBankClient` — интерфейс, реализация — Release 2

### 5. СБП (заглушка на MVP)
- [ ] `SBPClient` — интерфейс, реализация — Release 2

### 6. Service слой
- [ ] `PaymentService.initiate()` — создать платёж через провайдера, вернуть URL оплаты
- [ ] `PaymentService.handleWebhook()` — обработать входящее уведомление от провайдера
- [ ] `PaymentService.refund()` — инициировать возврат
- [ ] `PaymentService.getStatus()` — текущий статус платежа

### 7. Webhook обработка
- [ ] Верификация подписи входящего webhook (HMAC)
- [ ] При `PaymentSucceeded` → обновить `Payment.status`, вызвать `OrderService.updateStatus(PAID)`
- [ ] Публикация Kafka события `PaymentSucceeded`
- [ ] При `PaymentFailed` → обновить статус, уведомить пользователя

### 8. REST API
- [ ] `POST /api/v1/payments/initiate` — создать платёж `{orderId, provider}`
- [ ] `GET /api/v1/payments/{orderId}/status` — статус платежа
- [ ] `POST /api/v1/payments/webhook/yookassa` — webhook от ЮKassa (публичный, с верификацией)
- [ ] `POST /api/v1/payments/webhook/tbank` — webhook от Т-Банк
- [ ] `POST /api/v1/admin/payments/{paymentId}/refund` — возврат (ADMIN)

### 9. DTO
- [ ] `PaymentInitRequest` (orderId, provider, returnUrl)
- [ ] `PaymentInitResponse` (paymentId, redirectUrl, status)
- [ ] `PaymentStatusResponse`

### 10. Безопасность
- [ ] Webhook endpoints без JWT (только HMAC-верификация провайдера)
- [ ] Хранение API-ключей в переменных окружения, не в коде
- [ ] Логирование всех платёжных событий (audit log)

### 11. Тесты
- [ ] Unit тесты: `PaymentService.handleWebhook()`
- [ ] Integration тесты с мок-сервером ЮKassa

---

## Результат модуля
Работающий приём платежей через ЮKassa. MVP готов. Release 2 добавит Т-Банк и СБП.