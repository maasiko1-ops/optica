# CLAUDE.md — Optika Backend (optika1)

## Проект

E-commerce платформа «Первая оптика» — интернет-магазин очков, линз, аксессуаров.  
Ориентир: ochkarik.ru

**Репозиторий фронтенда:** `/Users/muslim/IdeaProjects/optika-ui` (Next.js 16)

---

## Стек

| | |
|---|---|
| Java | 21 |
| Spring Boot | 3.4.5 |
| Security | Spring Security + JWT (JJWT 0.12.6) |
| БД | PostgreSQL 18 (Postgres.app) |
| Миграции | Flyway |
| ORM | JPA/Hibernate, `ddl-auto: validate` |
| Сборка | Gradle |
| Документация API | SpringDoc OpenAPI (`/swagger-ui`, `/api-docs`) |

Зависимости в `build.gradle`: web, validation, security, jjwt, data-jpa, data-redis, postgresql, flyway, kafka, mail, lombok, springdoc.

> Redis, Kafka и Mail сконфигурированы в `application.yml`, но **не используются** в текущем коде — заготовка для будущих модулей.

---

## Запуск

```bash
# PostgreSQL уже запущен через Postgres.app
# Запуск приложения:
./gradlew bootRun

# Сборка без тестов:
./gradlew build -x test
```

**Подключение к БД (psql):**
```bash
PGPASSWORD=optika /Applications/Postgres.app/Contents/Versions/18/bin/psql -U optika -h localhost -d optika
```

Credentials: `DB_USERNAME=optika`, `DB_PASSWORD=optika`, DB=`optika`, port `5432`.

---

## Конфигурация (`application.yml`)

```yaml
server.port: 8080
app.jwt.secret: optika-secret-key-... (можно менять в проде через JWT_SECRET)
app.jwt.access-token-expiration: 900000    # 15 мин
app.jwt.refresh-token-expiration: 604800000 # 7 дней
app.cors.allowed-origins: http://localhost:3000
```

---

## Структура пакетов

```
com.myproject.optika/
├── auth/
│   ├── config/         SecurityConfig, DataSeeder
│   ├── controller/     AuthController
│   ├── dto/            LoginRequest, RegisterRequest, TokenResponse, UserResponse, ...
│   ├── entity/         User, Role, RoleName, RefreshToken, PasswordResetToken
│   ├── repository/     UserRepository, RoleRepository, RefreshTokenRepository, PasswordResetTokenRepository
│   ├── security/       JwtTokenProvider, JwtAuthenticationFilter, UserDetailsServiceImpl, UserPrincipal
│   └── service/        AuthService
├── catalog/
│   ├── controller/     ProductController (публичные), AdminProductController (ROLE_ADMIN), CategoryController, BrandController
│   ├── dto/            ProductResponse, ProductDetailResponse, ProductCreateRequest, ProductUpdateRequest, CategoryResponse, BrandResponse
│   ├── entity/         Product, Category, Brand, Stock, ProductAttribute, ProductImage
│   ├── repository/     ProductRepository, ProductSpecification, CategoryRepository, BrandRepository, StockRepository
│   └── service/        ProductService, CategoryService, BrandService
├── cart/
│   ├── controller/     CartController
│   ├── dto/            CartResponse, CartItemResponse, AddToCartRequest, UpdateCartItemRequest
│   ├── model/          Cart, CartItem
│   └── service/        CartService, CartRepository  ← CartRepository лежит в service/ (не в отдельном repository/)
├── order/
│   ├── controller/     OrderController  ← содержит и user-эндпоинты и /admin/orders, /admin/stats
│   ├── dto/            OrderResponse, OrderItemResponse, CreateOrderRequest, AdminStatsResponse
│   ├── entity/         Order, OrderItem, OrderStatus, DeliveryMethod, PaymentMethod
│   ├── repository/     OrderRepository
│   └── service/        OrderService
└── common/
    ├── config/         WebConfig (CORS)
    └── exception/      BusinessException, ErrorResponse, GlobalExceptionHandler
```

---

## Flyway миграции

| Версия | Файл | Содержимое |
|---|---|---|
| V1 | `V1__init_auth.sql` | users, roles, user_roles, refresh_tokens, password_reset_tokens |
| V2 | `V2__catalog.sql` | categories, brands, products, product_attributes, product_images, stock |
| V3 | `V3__cart.sql` | carts, cart_items |
| V4 | `V4__orders.sql` | orders, order_items |

**Важно:** V4 использует `VARCHAR(20)` для полей status/delivery_method/payment_method — **не** PostgreSQL custom ENUM типы. Hibernate `@Enumerated(EnumType.STRING)` работает только с VARCHAR. Кастомные ENUM типы PostgreSQL несовместимы с этим подходом.

---

## API эндпоинты

### Auth — `/api/v1/auth`
| Метод | URL | Тело / Параметры |
|---|---|---|
| POST | `/login` | `{ login, password }` (login = email или phone) |
| POST | `/register` | `{ email, phone?, firstName?, lastName?, password }` |
| POST | `/refresh` | `{ refreshToken }` |
| POST | `/logout` | `{ refreshToken }` |
| GET | `/me` | — (Bearer token) |

### Catalog — `/api/v1` (публичные)
| Метод | URL | Параметры |
|---|---|---|
| GET | `/products` | `category`, `brand`, `minPrice`, `maxPrice`, `inStock`, `q`, `sort`, `page`, `size` |
| GET | `/products/{slug}` | — |
| GET | `/products/by-id/{id}` | — (для admin редактирования) |
| GET | `/products/badge/{badge}` | badge = hit / new / sale |
| GET | `/categories` | — |
| GET | `/brands` | — |

### Admin — `/api/v1/admin` (ROLE_ADMIN)
| Метод | URL | |
|---|---|---|
| GET | `/products` | список товаров (пагинация) |
| POST | `/products` | создать товар |
| PUT | `/products/{id}` | обновить |
| DELETE | `/products/{id}` | удалить |
| GET | `/orders` | все заказы |
| PATCH | `/orders/{id}/status` | сменить статус |
| GET | `/stats` | dashboard статистика |

### Orders — `/api/v1/orders` (ROLE_USER)
| Метод | URL | |
|---|---|---|
| POST | `/` | создать заказ из корзины |
| GET | `/` | мои заказы |
| GET | `/{id}` | детали заказа |

### Cart — `/api/v1/cart` (ROLE_USER)
| Метод | URL | |
|---|---|---|
| GET | `/` | получить корзину |
| POST | `/items` | добавить товар `{ productId, quantity }` |
| PUT | `/items/{productId}` | обновить количество `{ quantity }` |
| DELETE | `/items/{productId}` | удалить позицию |
| DELETE | `/` | очистить корзину |

---

## DataSeeder

Запускается при старте если БД пуста. Создаёт:
- **Admin:** `admin@optika.ru` / `Admin123!`
- **8 брендов:** Ray-Ban, ACUVUE, Alcon, Bausch & Lomb, CooperVision, Bollé, Polaroid, Emporio Armani
- **14 категорий** (линзы, очки, оправы, аксессуары и др.)
- **11 товаров** с атрибутами, изображениями Unsplash, stock

---

## Статус модулей

| Модуль | Статус | Примечания |
|---|---|---|
| AUTH | ✅ Готов | JWT access+refresh, BCrypt, ролевая модель |
| CATALOG | ✅ Готов | ProductSpecification, SSR-ready пагинация |
| CART | ✅ Готов | price/name snapshot при добавлении |
| ORDER | ✅ Готов | OrderService.create() читает корзину, создаёт заказ, очищает корзину — в одной транзакции |
| ADMIN API | ✅ Готов | stats, products CRUD, order status |
| PAYMENT | ❌ Не начат | Планировался Stripe или ЮКасса |
| BOOKING | ❌ Не начат | Запись к врачу-офтальмологу |
| LOYALTY | ❌ Не начат | Бонусные баллы |
| IMAGE UPLOAD | ❌ Не начат | MinIO/S3 сконфигурирован, контроллера нет |
| EMAIL | ❌ Не начат | SMTP сконфигурирован, отправки нет |

---

## Известные особенности и решения

- **CartRepository** лежит в `cart/service/` а не в `cart/repository/` — исторически сложилось, не переносить без нужды.
- **`@Query` с FETCH JOIN** в CartRepository: `SELECT c FROM Cart c LEFT JOIN FETCH c.items WHERE c.userId = :userId` — нужен чтобы избежать LazyInitializationException.
- **OrderController** содержит и пользовательские (`/api/v1/orders`) и админские (`/api/v1/admin/orders`, `/api/v1/admin/stats`) эндпоинты в одном файле.
- **ProductController** имеет эндпоинт `/by-id/{id}` (без `@PreAuthorize`) — используется фронтендом для редактирования товара в admin (клиент получает данные с JWT).
- **PostgreSQL psql path:** `/Applications/Postgres.app/Contents/Versions/18/bin/psql`

---

## Следующие шаги (бэкенд)

1. **IMAGE UPLOAD** — контроллер для загрузки файлов в MinIO (уже подключён в зависимостях)
2. **PAYMENT** — интеграция платёжного шлюза (Stripe test mode или ЮКасса)
3. **EMAIL** — подтверждение заказа, восстановление пароля (SMTP уже в конфиге)
4. **BOOKING** — сущности Appointment, TimeSlot, Doctor; эндпоинты записи
5. **LOYALTY** — бонусные баллы, история начислений
