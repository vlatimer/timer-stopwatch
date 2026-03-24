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

| Таймер                           | Секундомер |
|----------------------------------|------------|
| ![Таймер](screenshots/timer.jpg) | ![Секундомер](screenshots/stopwatch.jpg) |

---

## 🎥 Видео работы приложения

[Смотреть видео](
https://youtube.com/shorts/hg2AeTGiS10?feature=share)

---

## 📦 Скачать APK

[Скачать APK (GitHub Releases)](https://github.com/vlatimer/timer-stopwatch/releases/tag/v1.0)

---

## 🚀 Инструкция по запуску

### 1. Клонировать репозиторий
```bash
git https://github.com/vlatimer/timer-stopwatch.git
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
## 🛠 Использованные ИИ-инструменты

- **DeepSeek** — основной помощник в разработке, консультации по KMP, MVVM, тестированию и настройке проекта