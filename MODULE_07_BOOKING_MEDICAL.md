# Модуль 07 — Booking & Medical (Запись и медицинский модуль)

**Статус:** ⬜ Не начат  
**Релиз:** Release 2  
**Зависимости:**
- `MODULE_01_AUTH` — роли USER и DOCTOR
- `MODULE_10_NOTIFICATION` — уведомления о записи

---

## Описание
Запись на проверку зрения: выбор салона, врача, даты и времени. Ведение рецептов и результатов обследований. Роль DOCTOR управляет приёмами.

---

## Подзадачи

### 1. Сущности БД
- [ ] Entity `Clinic` (id, name, address, phone, city, latitude, longitude)
- [ ] Entity `Doctor` (id, userId, clinicId, specialization, bio, photoUrl)
- [ ] Entity `Schedule` (id, doctorId, dayOfWeek, startTime, endTime, slotDuration)
- [ ] Entity `Appointment` (id, userId, doctorId, clinicId, status, startTime, endTime, notes)
- [ ] Enum `AppointmentStatus`: SCHEDULED, CONFIRMED, COMPLETED, CANCELLED, NO_SHOW
- [ ] Entity `Prescription` (id, userId, doctorId, appointmentId, rightEye, leftEye, createdAt, expiresAt)
- [ ] Entity `EyeExamResult` (id, appointmentId, parameter, value, unit)
- [ ] Flyway миграции

### 2. Repository слой
- [ ] `ClinicRepository` — поиск по городу, координатам (ближайшие)
- [ ] `DoctorRepository` — поиск по clinicId, специализации
- [ ] `AppointmentRepository` — поиск по userId, doctorId, статусу, дате
- [ ] `PrescriptionRepository` — поиск по userId (актуальные рецепты)

### 3. Service слой — Booking
- [ ] `BookingService.getAvailableSlots(doctorId, date)` — свободные таймслоты
- [ ] `BookingService.book(userId, doctorId, slotTime)` — создать запись
- [ ] `BookingService.cancel(appointmentId)` — отмена записи
- [ ] `BookingService.confirm(appointmentId)` — подтверждение (DOCTOR)
- [ ] `BookingService.complete(appointmentId)` — завершение приёма (DOCTOR)

### 4. Service слой — Medical
- [ ] `MedicalService.createPrescription()` — создать рецепт (DOCTOR)
- [ ] `MedicalService.getPrescriptions(userId)` — рецепты пользователя
- [ ] `MedicalService.saveExamResult()` — сохранить результат обследования (DOCTOR)
- [ ] `MedicalService.getExamHistory(userId)` — история обследований

### 5. REST API

#### Публичные / пользователь:
- [ ] `GET /api/v1/clinics` — список салонов (фильтр по городу)
- [ ] `GET /api/v1/clinics/{id}/doctors` — врачи салона
- [ ] `GET /api/v1/doctors/{id}/slots?date=` — доступные слоты
- [ ] `POST /api/v1/appointments` — записаться на приём
- [ ] `GET /api/v1/appointments` — мои записи
- [ ] `DELETE /api/v1/appointments/{id}` — отменить запись
- [ ] `GET /api/v1/prescriptions` — мои рецепты

#### Врач (DOCTOR):
- [ ] `GET /api/v1/doctor/appointments` — расписание врача
- [ ] `PUT /api/v1/doctor/appointments/{id}/confirm`
- [ ] `PUT /api/v1/doctor/appointments/{id}/complete`
- [ ] `POST /api/v1/doctor/prescriptions` — создать рецепт
- [ ] `POST /api/v1/doctor/exam-results` — сохранить результаты

#### Административные:
- [ ] `POST /api/v1/admin/clinics` — создать салон
- [ ] `POST /api/v1/admin/doctors` — добавить врача
- [ ] `PUT /api/v1/admin/doctors/{id}/schedule` — настроить расписание

### 6. Kafka события
- [ ] Публикация `AppointmentBooked` — для уведомления пользователя и врача
- [ ] Публикация `AppointmentCancelled`

### 7. Тесты
- [ ] Unit тесты: `BookingService.getAvailableSlots()`, конфликты слотов
- [ ] Integration тесты: полный flow записи

---

## Результат модуля
Пользователи могут записаться к врачу. Врачи ведут приёмы и рецепты. Рецепты хранятся в профиле пользователя.