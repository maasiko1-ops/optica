# Модуль 06 — Inventory (Управление остатками)

**Статус:** ⬜ Не начат  
**Релиз:** MVP (нужен до Order — резервирование остатков)  
**Зависимости:**
- `MODULE_02_CATALOG` — productId из каталога

---

## Описание
Управление складскими остатками, резервирование при оформлении заказа, освобождение при отмене. Синхронизация с ERP (заглушка на MVP).

---

## Подзадачи

### 1. Сущности БД
- [ ] Entity `Warehouse` (id, name, address, type: MAIN/STORE)
- [ ] Entity `Stock` (id, productId, warehouseId, quantity, reserved)
- [ ] Entity `StockReservation` (id, productId, warehouseId, orderId, quantity, reservedAt, expiresAt)
- [ ] Flyway миграции

### 2. Repository слой
- [ ] `StockRepository` — getAvailable (quantity - reserved), findByProductId
- [ ] `StockReservationRepository` — findByOrderId, findExpired

### 3. Service слой
- [ ] `InventoryService.getAvailableQuantity(productId)` — доступное количество
- [ ] `InventoryService.reserve(orderId, items)` — зарезервировать товары при подтверждении заказа
- [ ] `InventoryService.release(orderId)` — освободить резерв при отмене заказа
- [ ] `InventoryService.deduct(orderId)` — списать резерв после оплаты
- [ ] `InventoryService.releaseExpiredReservations()` — scheduler: освобождение истёкших резервов (TTL 30 мин)
- [ ] `InventoryService.updateStock()` — ручное обновление остатков (ADMIN)

### 4. REST API

#### Публичные:
- [ ] `GET /api/v1/products/{productId}/availability` — доступное количество

#### Административные:
- [ ] `GET /api/v1/admin/warehouses` — список складов
- [ ] `GET /api/v1/admin/inventory` — остатки с фильтрами
- [ ] `PUT /api/v1/admin/inventory/{productId}` — обновить остаток вручную

### 5. Scheduler
- [ ] `@Scheduled` задача каждые 5 минут — освобождение истёкших резерваций

### 6. ERP синхронизация (заглушка)
- [ ] Интерфейс `ErpSyncService.syncStock()` — реализация в Release 2

### 7. Kafka события
- [ ] Публикация `StockReserved` после резервирования
- [ ] Публикация `StockReleased` после освобождения

### 8. Тесты
- [ ] Unit тесты: concurrency при одновременном резервировании (race condition)
- [ ] Integration тесты: reserve → deduct → release flow

---

## Результат модуля
Надёжное управление остатками. Модуль Order использует `reserve()` и `release()` из этого модуля.