# Модуль 09 — CMS (Управление контентом)

**Статус:** ⬜ Не начат  
**Релиз:** Release 2  
**Зависимости:**
- `MODULE_01_AUTH` — роль CONTENT_MANAGER и ADMIN

---

## Описание
Управление статьями, SEO-страницами, новостями, акциями и лендингами. Контент отдаётся через API в Next.js (SSR для SEO).

---

## Подзадачи

### 1. Сущности БД
- [ ] Entity `Page` (id, slug, title, content, metaTitle, metaDescription, status: DRAFT/PUBLISHED, publishedAt)
- [ ] Entity `Article` (id, slug, title, excerpt, content, authorId, categoryId, tags, status, publishedAt)
- [ ] Entity `ArticleCategory` (id, name, slug)
- [ ] Entity `Promotion` (id, title, description, imageUrl, startDate, endDate, isActive, landingSlug)
- [ ] Entity `Banner` (id, position, imageUrl, linkUrl, title, isActive, sortOrder)
- [ ] Flyway миграции

### 2. Repository слой
- [ ] `PageRepository` — поиск по slug, статусу
- [ ] `ArticleRepository` — поиск по slug, категории, тегам
- [ ] `PromotionRepository` — активные акции (по дате)
- [ ] `BannerRepository` — по позиции и isActive

### 3. Service слой
- [ ] `PageService.getBySlug()` — публичный
- [ ] `PageService.create()`, `update()`, `publish()`, `unpublish()` — CONTENT_MANAGER
- [ ] `ArticleService.getAll()` — с пагинацией, фильтром по категории/тегам
- [ ] `ArticleService.getBySlug()`
- [ ] `ArticleService.create()`, `update()`, `publish()`
- [ ] `PromotionService.getActive()` — текущие акции
- [ ] `PromotionService.create()`, `update()`
- [ ] `BannerService.getByPosition()` — баннеры для главной/каталога
- [ ] `BannerService.manage()` — ADMIN

### 4. REST API

#### Публичные:
- [ ] `GET /api/v1/pages/{slug}` — статическая страница
- [ ] `GET /api/v1/articles` — список статей (пагинация, фильтры)
- [ ] `GET /api/v1/articles/{slug}` — статья
- [ ] `GET /api/v1/promotions` — активные акции
- [ ] `GET /api/v1/banners?position=home` — баннеры

#### Управление (CONTENT_MANAGER):
- [ ] `POST/PUT /api/v1/cms/pages`
- [ ] `POST/PUT /api/v1/cms/articles`
- [ ] `POST/PUT /api/v1/cms/promotions`

#### Административные:
- [ ] `POST/PUT /api/v1/admin/banners`

### 5. SEO
- [ ] Генерация `sitemap.xml` — страницы, статьи, товары, категории
- [ ] Эндпоинт `GET /sitemap.xml`
- [ ] `robots.txt` — настройка
- [ ] OpenGraph поля для каждого типа контента

### 6. Медиа
- [ ] Загрузка изображений для статей и баннеров через MinIO/S3 (реиспользовать ImageService из Catalog)

### 7. Тесты
- [ ] Unit тесты: `PromotionService.getActive()` (граничные даты)
- [ ] Integration тесты: GET /articles, GET /pages/{slug}

---

## Результат модуля
Редакторы управляют контентом через API. Next.js рендерит страницы с SSR для SEO.