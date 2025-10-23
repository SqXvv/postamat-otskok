# Бесконечный Отскок - Система Постаматов

## Описание проекта

**Бесконечный Отскок** - это комплексная система управления постаматами, состоящая из Android-приложения для управления аппаратной частью, FastAPI backend для обработки бизнес-логики и React админ-панели для управления системой.

### Основные возможности
- Управление ячейками постамата через Android-устройство
- Веб-интерфейс для администрирования товаров и заказов
- API для интеграции с внешними системами
- Защитный режим при потере связи
- Kiosk-режим для блокировки Android-устройства
- Мониторинг состояния устройств через heartbeat

## Архитектура системы

```
Клиент (браузер) <-> Админ-панель (React)
                        |
                        v
Backend API (FastAPI) <-> База данных (SQLite/PostgreSQL)
                        ^
                        |
Android устройство <-> Плата TrueDimension-Vending-485-12-1
```

### Компоненты системы

#### 1. Android приложение (androidotskok)
- **Технологии**: Java, Android SDK, USB Serial
- **Функции**:
  - Управление платой TrueDimension-Vending-485-12-1 через USB
  - Kiosk-режим для блокировки устройства
  - HTTP-сервер для API взаимодействия
  - Heartbeat для связи с backend
  - Управление ячейками постамата

#### 2. Backend API (BESKONEJNII_OTSKOK)
- **Технологии**: Python, FastAPI, SQLAlchemy, SQLite
- **Функции**:
  - REST API для товаров, заказов, ячеек
  - Управление устройствами через hardware API
  - Система heartbeat и команд
  - Защитный режим при потере связи

#### 3. Админ-панель (BESKONEJNII_OTSKOK_ADMIN)
- **Технологии**: React, JavaScript, CSS
- **Функции**:
  - Управление товарами и заказами
  - Мониторинг состояния ячеек
  - Открытие ячеек через интерфейс

## Установка и запуск

### Требования
- Python 3.8+
- Node.js 16+
- Android Studio (для сборки Android приложения)
- USB плата TrueDimension-Vending-485-12-1

### Backend (BESKONEJNII_OTSKOK)

```bash
cd BESKONEJNII_OTSKOK
pip install -r requirements.txt
python -m uvicorn app.main:app --reload
```

API будет доступен по адресу: http://localhost:8000

### Админ-панель (BESKONEJNII_OTSKOK_ADMIN)

```bash
cd BESKONEJNII_OTSKOK_ADMIN
npm install
npm start
```

Приложение будет доступно по адресу: http://localhost:3000

### Android приложение (androidotskok)

1. Откройте проект в Android Studio
2. Подключите устройство с Android API 21+
3. Соберите и установите APK

## API Документация

### Backend API Endpoints

#### Товары
- `GET /api/products` - Получить все товары
- `POST /api/products` - Создать товар

#### Заказы
- `GET /api/orders` - Получить все заказы
- `POST /api/orders` - Создать заказ
- `DELETE /api/orders/{id}` - Удалить заказ

#### Ячейки
- `GET /api/cells` - Получить все ячейки
- `POST /api/cells/{number}/open` - Открыть ячейку

#### Hardware
- `POST /api/hardware/heartbeat` - Heartbeat от устройства
- `POST /api/hardware/cells/{number}/open` - Открыть ячейку через hardware
- `GET /api/hardware/status` - Статус системы

## Структура проекта

```
.
├── androidotskok/                    # Android приложение
│   └── app/src/main/java/com/otskok/cellmanager/
│       ├── activities/               # Activity классы
│       ├── managers/                 # Менеджеры (Heartbeat, Kiosk)
│       ├── utils/                    # Утилиты (SerialCommunication)
│       └── services/                 # Сервисы (AndroidHttpServer)
├── BESKONEJNII_OTSKOK/              # Backend API
│   ├── app/
│   │   ├── main.py                   # FastAPI приложение
│   │   ├── crud.py                   # CRUD операции
│   │   ├── models.py                 # SQLAlchemy модели
│   │   ├── schemas.py                # Pydantic схемы
│   │   ├── database.py               # Настройка БД
│   │   └── routers/                  # API роутеры
│   └── requirements.txt
├── BESKONEJNII_OTSKOK_ADMIN/        # Админ-панель
│   ├── src/
│   │   ├── components/               # React компоненты
│   │   ├── pages/                    # Страницы приложения
│   │   └── services/                 # API сервисы
│   └── package.json
├── TODO.md                           # Задачи проекта
└── README.md                         # Этот файл
```

## Технологии

### Backend
- **FastAPI** - веб-фреймворк
- **SQLAlchemy** - ORM для работы с БД
- **SQLite** - база данных
- **Pydantic** - валидация данных

### Frontend
- **React** - библиотека для создания UI
- **Axios** - HTTP клиент
- **CSS** - стилизация

### Android
- **Android SDK** - разработка под Android
- **USB Serial for Android** - работа с USB устройствами
- **NanoHTTPD** - встроенный HTTP сервер

## Безопасность

- Kiosk-режим блокирует Android устройство
- Защитный режим при потере связи с сервером
- Валидация всех входящих данных
- CORS настройка для безопасного доступа

## Разработка

### Добавление новых функций
1. Создайте ветку для новой функции
2. Реализуйте изменения
3. Напишите тесты (если применимо)
4. Создайте pull request

### Сборка Android приложения
```bash
cd androidotskok
./gradlew assembleDebug
```

### Запуск backend в продакшене
```bash
cd BESKONEJNII_OTSKOK
gunicorn app.main:app -w 4 -k uvicorn.workers.UvicornWorker
```
