# Модуль 02 — Catalog (Каталог товаров)

**Статус:** ✅ Выполнен  
**Релиз:** MVP  
**Зависимости:** `MODULE_01_AUTH` (защита admin-эндпоинтов роль ADMIN)

---

## Описание
Категории, товары (очки, линзы, аксессуары), фильтрация, сортировка, поиск. Основа всего магазина.

---

## Подзадачи

### 1. Сущности БД
- [ ] Entity `Category` (id, name, slug, parentId, imageUrl)
- [ ] Entity `Brand` (id, name, slug, logoUrl)
- [ ] Entity `Product` (id, name, slug, description, brandId, categoryId, price, discountPrice, sku)
- [ ] Entity `ProductAttribute` (id, productId, key, value) — диоптрии, материал, цвет, тип линз
- [ ] Entity `ProductImage` (id, productId, url, isPrimary, sortOrder)
- [ ] Entity `Stock` (id, productId, warehouseId, quantity)
- [ ] Flyway миграции для всех таблиц каталога

### 2. Repository слой
- [ ] `CategoryRepository` — дерево категорий
- [ ] `BrandRepository`
- [ ] `ProductRepository` — поиск с фильтрами (Spring Data Specifications)
- [ ] `StockRepository`

### 3. Service слой
- [ ] `CategoryService` — CRUD категорий, построение дерева
- [ ] `BrandService` — CRUD брендов
- [ ] `ProductService.getById()`, `getBySlug()`
- [ ] `ProductService.search()` — фильтрация по бренду, цене, цвету, материалу, наличию
- [ ] `ProductService.create()`, `update()`, `delete()` — только ADMIN
- [ ] `StockService.getAvailability()`

### 4. REST API

#### Публичные (гость + пользователь):
- [ ] `GET /api/v1/categories` — дерево категорий
- [ ] `GET /api/v1/categories/{slug}/products` — товары категории + фильтры
- [ ] `GET /api/v1/products` — поиск с фильтрами (?brand=&minPrice=&maxPrice=&color=&inStock=)
- [ ] `GET /api/v1/products/{slug}` — карточка товара
- [ ] `GET /api/v1/brands` — список брендов

#### Административные (ADMIN):
- [ ] `POST /api/v1/admin/products` — создание товара
- [ ] `PUT /api/v1/admin/products/{id}` — редактирование
- [ ] `DELETE /api/v1/admin/products/{id}` — удаление
- [ ] `POST /api/v1/admin/categories` — создание категории
- [ ] `POST /api/v1/admin/brands` — создание бренда

### 5. DTO
- [ ] `ProductResponse` (краткий — для списка), `ProductDetailResponse` (полный — для карточки)
- [ ] `CategoryResponse`, `BrandResponse`
- [ ] `ProductFilterRequest` — параметры фильтрации
- [ ] `ProductCreateRequest`, `ProductUpdateRequest`

### 6. Изображения
- [ ] Интеграция с MinIO/S3 для загрузки изображений товаров
- [ ] `ImageService.upload()`, `delete()`

### 7. SEO
- [ ] Поле `metaTitle`, `metaDescription`, `metaKeywords` в Product и Category
- [ ] Уникальный `slug` для каждого товара и категории

### 8. Тесты
- [ ] Unit тесты: `ProductService`, фильтрация
- [ ] Integration тесты: GET /products, фильтры

---

## Результат модуля
Полный каталог с фильтрами. Следующий модуль (Cart) использует `productId` и цену из этого модуля.