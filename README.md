# Utility Hub — лабораторна робота № 1

Навчальний Android-застосунок для демонстрації перемикання теми інтерфейсу та вибору фонового зображення через системний засіб Android DocumentsUI.

## Реалізовано

- стандартна світла тема та альтернативна зелена тема;
- окремий екран налаштувань зовнішнього вигляду;
- перемикання тем із збереженням вибору в `SharedPreferences`;
- вибір файла зображення через `ActivityResultContracts.OpenDocument`;
- довготривалий дозвіл читання вибраного URI;
- завантаження зображення на головний екран зі зменшенням роздільності під час декодування;
- скидання фонового URI та повернення до тла активної теми.

## Вимоги

- Android Studio з Android SDK 36;
- JDK 11 або сумісний JDK, що входить до Android Studio;
- Gradle Wrapper із репозиторію.

## Збірка

У Windows PowerShell:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
```

APK буде створено в `app/build/outputs/apk/debug/app-debug.apk`.

## Запуск на емуляторі/пристрої

Відкрийте каталог проєкту в Android Studio та запустіть конфігурацію `app`. Для вибору фону натисніть «Налаштування вигляду» → «Вибрати фон з галереї». Дозвіл на читання документа зберігається для подальших запусків. Кнопка «Скинути фон» видаляє збережене посилання.

## Основні файли

```text
app/src/main/AndroidManifest.xml
app/src/main/java/com/example/utilityhub/MainActivity.java
app/src/main/java/com/example/utilityhub/SettingsActivity.java
app/src/main/res/layout/activity_settings.xml
app/src/main/res/values/themes.xml
app/src/main/res/values/colors.xml
```

Демонстраційні скриншоти та звіт збережено окремо від вихідного коду; локальні SDK-шляхи, APK і каталоги збірки не включено до репозиторію.
