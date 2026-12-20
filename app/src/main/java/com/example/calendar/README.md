# Программные компоненты календаря

**Основные этапы разработки: 1–6.**

В этой папке находятся Kotlin-файлы, реализующие функциональность приложения.

## Этап 1. Инициализация

- `TaskCalendarApplication.kt` — начальная настройка приложения.

## Этап 2. База данных

- `Task.kt` — модель задачи.
- `AppDatabase.kt` — база данных Room.
- `TaskDao.kt` — операции с базой данных.
- `TaskRepository.kt` — управление данными задач.

## Этап 3. Календарь

- `MainActivity.kt` — главный экран.
- `CalendarAdapter.kt` — отображение дней календаря.
- `TaskAdapter.kt` — список задач.
- `TaskViewModle.kt` — управление состоянием задач.
- `TaskViewModelFactory.kt` — создание модели представления.

## Этап 4. Управление задачами

- `AddTaskActivity.kt` — переход к добавлению задачи.
- `AddEditTaskActivity.kt` — создание и редактирование задачи.
- `TaskDetailActivity.kt` — просмотр информации о задаче.

## Этап 5. Уведомления

- `NotificationHelper.kt` — создание уведомлений.
- `TaskAlarmManager.kt` — планирование напоминаний.
- `TaskReminderReceiver.kt` — обработка напоминаний.

## Этап 6. Настройки

- `SettingsActivity.kt` — экран настроек.
- `ThemePreferences.kt` — сохранение настроек темы.
- `SystemBarsHelper.kt` — настройка системных панелей.
