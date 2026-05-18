# Модуль 01 — Auth (Аутентификация и авторизация)

**Статус:** ✅ Выполнен  
**Релиз:** MVP  
**Зависимости:** нет (первый модуль, все остальные зависят от него)

---

## Описание
Регистрация, вход, JWT-токены, роли пользователей (RBAC). Без этого модуля нельзя начинать ни один другой модуль с защищёнными эндпоинтами.

---

## Подзадачи

### 1. Настройка проекта
- [x] Добавить зависимости в build.gradle: spring-boot-starter-web, spring-boot-starter-security, spring-boot-starter-data-jpa, postgresql, jjwt, lombok, validation
- [x] Настроить application.yml: datasource, jpa, jwt-secret, jwt-expiration
- [x] Поднять PostgreSQL локально (Docker Compose)

### 2. Сущности БД
- [x] Создать entity `User` (id, email, phone, passwordHash, createdAt)
- [x] Создать entity `Role` (id, name: USER/ADMIN/DOCTOR/CONTENT_MANAGER)
- [x] Создать entity `UserRole` (связь many-to-many через @JoinTable)
- [x] Создать entity `RefreshToken` (id, token, userId, expiresAt)
- [x] Создать entity `PasswordResetToken` (id, token, userId, expiresAt, used)
- [x] Написать Flyway миграцию `V1__init_auth.sql` для всех таблиц

### 3. Repository слой
- [x] `UserRepository` — поиск по email, phone
- [x] `RoleRepository`
- [x] `RefreshTokenRepository`
- [x] `PasswordResetTokenRepository`

### 4. JWT утилиты
- [x] Класс `JwtTokenProvider` — генерация access token с ролями в payload
- [x] Метод `validateToken`
- [x] Метод `getUserIdFromToken`
- [x] Метод `getAuthentication` — без DB-запроса (роли из токена)

### 5. Spring Security конфигурация
- [x] `SecurityConfig` — фильтры, CORS, stateless session, RBAC
- [x] `JwtAuthenticationFilter` — перехват запросов, проверка токена
- [x] `UserDetailsServiceImpl` — загрузка пользователя из БД
- [x] `UserPrincipal` — реализация UserDetails

### 6. Service слой
- [x] `AuthService.register()` — регистрация, хэширование BCrypt
- [x] `AuthService.login()` — проверка по email или телефону, выдача токенов
- [x] `AuthService.refreshToken()` — обновление access token
- [x] `AuthService.logout()` — инвалидация refresh token
- [x] `AuthService.recoverPassword()` — генерация reset token (логируется в консоль)
- [x] `AuthService.resetPassword()` — установка нового пароля, инвалидация всех refresh токенов

### 7. REST API (POST /api/v1/auth/...)
- [x] `POST /register` — регистрация
- [x] `POST /login` — вход
- [x] `POST /refresh` — обновление токена
- [x] `POST /logout` — выход
- [x] `POST /recover` — запрос сброса пароля
- [x] `POST /reset-password` — установка нового пароля

### 8. DTO и валидация
- [x] `RegisterRequest`, `LoginRequest`, `TokenResponse`
- [x] `RefreshTokenRequest`, `RecoverPasswordRequest`, `ResetPasswordRequest`
- [x] `@Valid` аннотации на всех запросах
- [x] `GlobalExceptionHandler` — унифицированные ответы об ошибках

### 9. Тесты
- [ ] Unit тесты: `JwtTokenProvider`, `AuthService`
- [ ] Integration тесты: `/register`, `/login`, `/refresh`

---

## Результат модуля
Работающий JWT auth с ролями. Все следующие модули используют `@PreAuthorize` и токены из этого модуля.

## Запуск для проверки
```bash
# 1. Поднять инфраструктуру
docker-compose up -d postgres redis

# 2. Запустить приложение
./gradlew bootRun

# 3. Зарегистрироваться
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"password123","firstName":"Муслим","lastName":"Тест"}'

# 4. Войти
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"test@test.com","password":"password123"}'
```
