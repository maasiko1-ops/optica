# РПД  
## Проект: веб-платформа интернет-оптики уровня «Очкарик»

---

# 1. Общие сведения

## Наименование системы
Веб-платформа интернет-оптики с поддержкой:
- e-commerce
- медицинских услуг
- онлайн-записи
- loyalty-системы
- омниканальных продаж

---

# 2. Цель проекта

Разработка высоконагруженной платформы для:
- продажи очков, линз и аксессуаров
- записи на проверку зрения
- управления рецептами
- интеграции офлайн-магазинов
- построения loyalty ecosystem

---

# 3. Бизнес-цели

## Основные KPI
- увеличение online conversion rate
- снижение cart abandonment
- увеличение retention
- SEO-трафик
- рост повторных покупок
- омниканальность

---

# 4. Тип системы

Тип:
- distributed web application
- e-commerce platform
- medical booking system
- CMS platform

---

# 5. Пользовательские роли

# 5.1 Гость

## Возможности
- просмотр каталога
- поиск товаров
- просмотр салонов
- запись на проверку зрения
- добавление в корзину

---

# 5.2 Авторизованный пользователь

## Возможности
- оформление заказа
- просмотр истории заказов
- сохранение рецептов
- бонусная программа
- управление адресами
- избранное

---

# 5.3 Администратор

## Возможности
- управление каталогом
- управление ценами
- модерация контента
- управление заказами
- управление акциями
- аналитика

---

# 5.4 Врач/оптометрист

## Возможности
- просмотр расписания
- управление приемами
- ведение рецептов
- результаты диагностики

---

# 6. Функциональные требования

# 6.1 Авторизация и аутентификация

## Система должна поддерживать:
- регистрацию
- email login
- phone login
- JWT authentication
- refresh token
- password recovery
- OAuth2 login

---

# 6.2 Каталог товаров

## Система должна обеспечивать:

### Навигацию:
- категории
- подкатегории
- breadcrumbs

### Фильтрацию:
- бренд
- тип линз
- материал
- цена
- наличие
- цвет
- диоптрии

### Сортировку:
- популярность
- цена
- рейтинг
- новинки

---

# 6.3 Карточка товара

## Карточка должна содержать:
- изображения
- характеристики
- цену
- скидку
- наличие
- отзывы
- рекомендации
- SEO metadata

---

# 6.4 Поиск

## Функциональность:
- autocomplete
- typo tolerance
- faceted search
- search suggestions

---

# 6.5 Корзина

## Возможности:
- guest cart
- persistent cart
- merge cart
- промокоды
- бонусы
- пересчет скидок

---

# 6.6 Checkout

## Этапы:
1. Контакты
2. Доставка
3. Оплата
4. Подтверждение

---

# 6.7 Заказы

## Пользователь должен иметь возможность:
- просматривать статус
- отменять заказ
- повторять заказ
- оформлять возврат

---

# 6.8 Платежи

## Интеграции:
- ЮKassa
- Т-Банк
- СБП

## Поддержка:
- банковские карты
- Apple Pay
- Google Pay

---

# 6.9 Доставка

## Варианты:
- курьер
- самовывоз
- pickup point

## Интеграции:
- CDEK
- Boxberry

---

# 6.10 Система записи

## Возможности:
- выбор салона
- выбор врача
- календарь
- таймслоты
- уведомления

---

# 6.11 Медицинский модуль

## Хранение:
- рецептов
- обследований
- параметров зрения
- рекомендаций

---

# 6.12 Loyalty система

## Возможности:
- бонусные баллы
- cashback
- уровни лояльности
- персональные акции

---

# 6.13 CMS

## Контент:
- статьи
- SEO страницы
- новости
- акции
- landing pages

---

# 6.14 Уведомления

## Каналы:
- email
- SMS
- push
- Telegram

---

# 7. Нефункциональные требования

# 7.1 Производительность

## Требования:
- response time < 300ms
- checkout < 2 sec
- availability 99.95%

---

# 7.2 Масштабируемость

## Система должна поддерживать:
- horizontal scaling
- stateless services
- distributed cache

---

# 7.3 Безопасность

## Требования:
- HTTPS only
- JWT security
- RBAC
- rate limiting
- audit logs
- encryption

---

# 7.4 SEO

## Поддержка:
- SSR
- sitemap.xml
- robots.txt
- OpenGraph
- structured data

---

# 7.5 Логирование и мониторинг

## Использовать:
- Prometheus
- Grafana
- ELK stack

---

# 8. Архитектурные требования

# 8.1 Архитектурный стиль

Рекомендуемый подход:
- modular monolith на MVP
- дальнейший переход в microservices

---

# 8.2 Backend stack

| Компонент | Технология |
|---|---|
| Язык | Java 21 |
| Framework | Spring Boot 3 |
| Security | Spring Security |
| ORM | Hibernate |
| Build | Gradle |
| API | REST + GraphQL |

---

# 8.3 Frontend stack

| Компонент | Технология |
|---|---|
| Framework | Next.js |
| Язык | TypeScript |
| State | Redux Toolkit |
| UI | Tailwind |

---

# 8.4 Infrastructure

| Компонент | Технология |
|---|---|
| Containers | Docker |
| Orchestration | Kubernetes |
| CI/CD | GitLab CI |
| Gateway | Kong/Nginx |
| CDN | Cloudflare |

---

# 8.5 Data storage

| Назначение | Технология |
|---|---|
| Main DB | PostgreSQL |
| Cache | Redis |
| Search | Elasticsearch |
| Files | MinIO/S3 |

---

# 9. Архитектура модулей

# 9.1 Auth Module

## Обязанности:
- authentication
- authorization
- sessions
- token management

---

# 9.2 Catalog Module

## Обязанности:
- products
- categories
- filters
- search indexing

---

# 9.3 Cart Module

## Обязанности:
- cart storage
- promo processing
- discounts

---

# 9.4 Order Module

## Обязанности:
- order lifecycle
- payment coordination
- shipment tracking

---

# 9.5 Inventory Module

## Обязанности:
- stock management
- reservations
- warehouse sync

---

# 9.6 Medical Module

## Обязанности:
- prescriptions
- eye exams
- appointments

---

# 9.7 Loyalty Module

## Обязанности:
- bonuses
- cashback
- loyalty tiers

---

# 9.8 CMS Module

## Обязанности:
- pages
- SEO content
- blog

---

# 10. Основные сущности БД

# Users

```sql
users
profiles
addresses
roles
sessions
```

# Catalog

```sql
products
categories
brands
attributes
product_images
stocks
prices
```

# Orders

```sql
orders
order_items
payments
shipments
returns
```

# Medical

```sql
appointments
prescriptions
eye_exams
doctors
clinics
```

---

# 11. API требования

## Формат
- REST JSON
- GraphQL для каталога

## Версионирование

```text
/api/v1/
```

---

# 12. Интеграции

# Внешние системы

| Система | Назначение |
|---|---|
| ЮKassa | платежи |
| СДЭК | доставка |
| SMS provider | уведомления |
| Email provider | email |
| ERP | остатки |

---

# 13. Система ролей (RBAC)

| Роль | Права |
|---|---|
| USER | покупки |
| ADMIN | управление |
| DOCTOR | медданные |
| CONTENT_MANAGER | CMS |

---

# 14. Event-driven architecture

## Kafka events

```text
OrderCreated
PaymentSucceeded
StockReserved
AppointmentBooked
BonusAccrued
```

---

# 15. DevOps

# CI/CD pipeline

## Этапы:
1. build
2. test
3. static analysis
4. docker build
5. deploy

---

# 16. Тестирование

# Типы тестов

## Обязательно:
- unit
- integration
- e2e
- load testing
- security testing

---

# 17. Производственная инфраструктура

# Kubernetes cluster

```text
frontend
api-gateway
auth-service
catalog-service
order-service
payment-service
inventory-service
medical-service
notification-service
postgres
redis
kafka
elastic
```

---

# 18. Roadmap

# MVP

## Версия 1
- auth
- catalog
- cart
- orders
- payments

---

# Release 2
- booking
- loyalty
- CMS

---

# Release 3
- recommendations
- AI personalization
- analytics

---

# 19. Риски проекта

| Риск | Решение |
|---|---|
| Высокая нагрузка | cache + scaling |
| Сложный каталог | Elasticsearch |
| Интеграции | async architecture |
| SEO | SSR |

---

# 20. Ожидаемые результаты

## Итоговая система должна:
- выдерживать highload
- поддерживать омниканальность
- иметь SEO-ready архитектуру
- поддерживать медицинский функционал
- быть готовой к масштабированию

---

# 21. Рекомендуемая структура репозитория

```text
platform/
 ├── frontend/
 ├── backend/
 ├── infrastructure/
 ├── helm/
 ├── docs/
 └── scripts/
```

---

# 22. Рекомендуемая backend структура

```text
backend/
 ├── gateway
 ├── auth-service
 ├── catalog-service
 ├── cart-service
 ├── order-service
 ├── inventory-service
 ├── payment-service
 ├── medical-service
 ├── loyalty-service
 ├── cms-service
 └── notification-service
```
