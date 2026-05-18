# Модуль 10 — Notification (Уведомления)

**Статус:** ⬜ Не начат  
**Релиз:** MVP (базовый email) / Release 2 (SMS, Push, Telegram)  
**Зависимости:**
- `MODULE_01_AUTH` — данные пользователя (email, phone)
- `MODULE_04_ORDER` — события заказов
- `MODULE_05_PAYMENT` — событие PaymentSucceeded
- `MODULE_07_BOOKING_MEDICAL` — событие AppointmentBooked
- `MODULE_08_LOYALTY` — начисление баллов

---

## Описание
Уведомления пользователей по всем каналам: email, SMS, push, Telegram. Работает через Kafka — подписывается на события других модулей.

---

## Подзадачи

### 1. Сущности БД
- [ ] Entity `NotificationLog` (id, userId, channel, type, status, sentAt, error)
- [ ] Entity `NotificationTemplate` (id, type, channel, subject, bodyTemplate)
- [ ] Entity `UserNotificationPreference` (id, userId, channel, isEnabled)
- [ ] Flyway миграции

### 2. Repository слой
- [ ] `NotificationLogRepository`
- [ ] `NotificationTemplateRepository`
- [ ] `UserNotificationPreferenceRepository`

### 3. Каналы уведомлений

#### Email (MVP):
- [ ] Добавить зависимость `spring-boot-starter-mail`
- [ ] `EmailService.send(to, subject, htmlBody)` — отправка через SMTP
- [ ] Шаблоны (Thymeleaf/Freemarker): заказ создан, заказ оплачен, сброс пароля, запись к врачу

#### SMS (Release 2):
- [ ] `SmsService` — интерфейс
- [ ] Интеграция с провайдером (SMSC.ru / SMS.ru)
- [ ] Шаблоны: код подтверждения, статус заказа

#### Push-уведомления (Release 2):
- [ ] Интеграция с Firebase Cloud Messaging (FCM)
- [ ] `PushService.send(userId, title, body)`

#### Telegram (Release 2):
- [ ] Telegram Bot API интеграция
- [ ] `TelegramService.send(chatId, message)`

### 4. Kafka Consumers
- [ ] Consumer `OrderCreated` → email "Ваш заказ #N принят"
- [ ] Consumer `PaymentSucceeded` → email "Заказ #N оплачен"
- [ ] Consumer `OrderCancelled` → email "Заказ #N отменён"
- [ ] Consumer `AppointmentBooked` → email/SMS подтверждения записи
- [ ] Consumer `BonusAccrued` → email о начислении баллов (Release 2)

### 5. Scheduler
- [ ] Напоминание о записи к врачу за 24 часа и за 2 часа
- [ ] Напоминание о незавершённом заказе (cart abandonment — Release 2)

### 6. REST API
- [ ] `GET /api/v1/notifications` — история уведомлений пользователя
- [ ] `PUT /api/v1/notifications/preferences` — настройки каналов
- [ ] `POST /api/v1/admin/notifications/send` — ручная рассылка (ADMIN)

### 7. DTO
- [ ] `NotificationLogResponse`
- [ ] `NotificationPreferenceRequest`

### 8. Тесты
- [ ] Unit тесты: `EmailService` с mock SMTP
- [ ] Integration тесты: Kafka consumer → отправка email

---

## Результат модуля
Автоматические уведомления на всех этапах: заказы, платежи, записи к врачу, бонусы.