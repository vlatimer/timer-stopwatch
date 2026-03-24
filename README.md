# Timer & Stopwatch — Kotlin Multiplatform

## 📱 Описание задания

Разработать экран с **таймером обратного отсчёта** и **секундомером** (переключение табами) с использованием **Kotlin Multiplatform (KMP)** и **MVVM архитектуры**.

### Основной функционал:

**Таймер:**
- TimePicker для установки времени (часы, минуты, секунды)
- Большой дисплей с отсчётом (MM:SS)
- Кнопки: Старт / Пауза / Сброс
- Прогресс-индикатор (CircularProgressIndicator)

**Секундомер:**
- Дисплей с временем (MM:SS:СС)
- Кнопки: Старт / Пауза / Круг / Сброс
- Список кругов (Lap times)

---

## 🖼 Скриншоты

| Таймер | Секундомер |
|--------|------------|
| ![Таймер](screenshots/timer.) | ![Секундомер](screenshots/stopwatch.png) |

---

## 🎥 Видео работы приложения

[Смотреть видео](https://youtu.be/ВАША_ССЫЛКА)

---

## 📦 Скачать APK

[Скачать APK (GitHub Releases)](https://github.com/ВАШ_АККАУНТ/intern-assignment-04/releases/download/v1.0/app-debug.apk)

---

## 🚀 Инструкция по запуску

### 1. Клонировать репозиторий
```bash
git clone https://github.com/ВАШ_АККАУНТ/intern-assignment-04.git
cd intern-assignment-04
```

### 2. Открыть проект в Android Studio
- Открыть проект через **Open**  
- Дождаться синхронизации Gradle

### 3. Запустить на Android
- Подключить устройство или запустить эмулятор  
- Выбрать конфигурацию **composeApp**  
- Нажать **Run** (или **Shift + F10**)

### 4. Собрать APK
- Выполнить:
  ```bash
  ./gradlew :composeApp:assembleDebug
  ``` 
- APK будет находиться в: composeApp/build/outputs/apk/debug/composeApp-debug.apk