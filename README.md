# DataCite · ЛР5 «Платформа» на Compose Multiplatform

Каталог научных записей DOI получает данные из DataCite API. Поддерживаются Android, Desktop JVM и WebAssembly в браузере. Работают поиск на сервере, страницы по 25 записей, отдельный запрос детали и повтор после ошибки.

## ЛР5: хранилище и платформа

[ЛР5](https://effectiveland.notion.site/3c9c8889e4c881f5b4a8f4e60f12e626) · [ПЗ5](https://effectiveland.notion.site/3c9c8889e4c881fc9027ec65bb05e8b3).

Сеть, поиск, пагинация и состояния ЛР4 сохранены. Добавлены настройки и избранное на диске, офлайн-кэш и адаптивная раскладка.

| Путь в shared/src | Назначение |
| --- | --- |
| `commonMain/.../platform/KeyValueStore.kt` | expect-контракт ключ → строка |
| `androidMain/.../platform/KeyValueStore.android.kt` | actual на SharedPreferences; MainActivity передаёт applicationContext |
| `jvmMain/.../platform/KeyValueStore.jvm.kt` | actual на Properties-файле; запись через временный файл |
| `jsMain/.../platform/`, `wasmJsMain/.../platform/` | actual на localStorage браузера |
| `commonMain/.../data/LocalDoiStore.kt` | Страницы с номером и запросом, детали и избранное |
| `commonMain/.../data/dto/StoredDoiRecord.kt` | Сериализация сохранённых записей и маппинг в домен и обратно |
| `commonMain/.../favorites/FavoritesViewModel.kt` | StateFlow избранного; добавление и удаление полных записей |
| `commonMain/.../platform/BrowserAddress.kt` | expect-контракт адреса; браузерные actual связывают hash и history с навигацией |
| `commonMain/.../ui/navigation/AppNavDisplay.kt` | Navigation 3 и адаптив по BoxWithConstraints |
| `commonMain/.../App.kt` | Чтение настроек до построения содержимого, корневые зависимости |

Здесь `...` означает `kotlin/org/cross/cite`. Доменная модель не содержит сериализации. Ключи: `doi.theme`, `doi.language`, `doi.favorites`, `doi.pages`, `doi.details`; объявлены константами у владельца.

Android хранит данные во внутренних SharedPreferences приложения. JVM пишет `~/.datacite-catalog/storage.properties`. Браузер использует localStorage текущего origin: адрес и порт должны оставаться одинаковыми. Для фиксированного порта:

```powershell
.\gradlew.bat :webApp:wasmJsBrowserDevelopmentExecutableDistribution
python -m http.server 8081 --directory webApp/build/dist/wasmJs/developmentExecutable
```

Открыть `http://localhost:8081`. Обычные команды запуска всех трёх таргетов приведены ниже.

Репозиторий сохраняет успешные страницы сразу. Только ошибка соединения или таймаут разрешают читать сохранённое; HTTP-ошибки и ошибки ответа не скрываются кэшем. Без данных остаётся экран ошибки с повтором. Битый JSON считается отсутствующим сохранением. Кэш ограничен 40 страницами и 100 деталями. Сохранённые последовательные страницы одного запроса доступны без сети.

Тема и язык читаются до построения содержимого. Избранное содержит полные записи: без сети доступны названия и атрибуты. При ошибке записи избранного показывается сообщение и сохраняется предыдущее состояние.

Ширина от 840 dp даёт две колонки: список слева, выбранная деталь справа. Ниже одна колонка. Состояние прокрутки вынесено над ветками раскладки, запрос живёт в корневой ViewModel списка. Адрес детали имеет вид `#/doi/<DOI>`; связанная запись добавляется в стек, возврат проходит по одному экрану.

### Проверка ЛР5

1. Загрузить каталог и деталь с сетью, нажать звезду.
2. Сменить тему и язык, перезапустить: настройки и избранное сохраняются.
3. Отключить сеть и обновить: сохранённый каталог с плашкой; избранное показывает полные карточки.
4. Открыть сохранённую деталь без сети, вернуться назад.
5. Изменить ширину через 840 dp: одна или две колонки, список сохраняется.
6. Без сохранённого или с битым JSON приложение показывает ошибку с повтором.

Сборки Android APK, JVM-дистрибутива и wasm проходят; существующие JVM-тесты и проверка ключей ресурсов проходят. В браузере проверены офлайн-каталог, избранное, сохранённая деталь, возврат через историю и восстановление настроек. JVM-приложение запускается. Android APK собран; запуск на устройстве не проверялся.

| Две колонки | Офлайн-каталог |
| --- | --- |
| ![Адаптив](docs/screenshots/lr5/wide.png) | ![Сохранённое](docs/screenshots/lr5/offline-list.png) |

| Избранное без сети | Узкое окно |
| --- | --- |
| ![Избранное](docs/screenshots/lr5/offline-favorites.png) | ![Узкий экран](docs/screenshots/lr5/narrow.png) |

![Приложение JVM](docs/screenshots/lr5/jvm.jpg)

## Требования курса

- [ЛР4 «Данные»](https://effectiveland.notion.site/3c9c8889e4c881428935d432f3f80025).
- [ПЗ4 «Данные и асинхронность»](https://effectiveland.notion.site/3c9c8889e4c881dc9a3beed08c87d5f5).
- [Лекция «Данные и асинхронность»](https://effectiveland.notion.site/3c9c8889e4c8812ea7dafd87d19d2424).
- [DataCite API](https://support.datacite.org/docs/api).

Работа продолжает каркас ЛР1 в том же домене. Состояния экранов представлены StateFlow, сетевые операции выполняются через suspend-функции и viewModelScope.

## Настройка

Нужен JDK 21. Для Android дополнительно нужен Android SDK. В локальном файле `local.properties` укажите адрес сервера и путь к SDK своей машины.

```properties
datacite.baseUrl=https://api.datacite.org
sdk.dir=C:/Users/USER/AppData/Local/Android/Sdk
```

Файл `local.properties` исключён из Git. Адрес попадает в генерируемый `NetworkConfig.kt` при сборке. Его также можно передать Gradle-параметром. В PowerShell аргумент с точкой следует заключать в кавычки.

```powershell
.\gradlew.bat :desktopApp:run "-Pdatacite.baseUrl=https://api.datacite.org"
```

## Запуск

```powershell
.\gradlew.bat :desktopApp:run
.\gradlew.bat :webApp:wasmJsBrowserDevelopmentRun
.\gradlew.bat :androidApp:assembleDebug
```

Android-приложение запускается из Android Studio или устанавливается через ADB на устройство.

## Сетевой слой

| Путь в `shared/src` | Назначение |
| --- | --- |
| `commonMain/.../domain/DoiRepository.kt` | Контракт страницы и одной записи |
| `commonMain/.../domain/DoiPage.kt` | Записи страницы, общее количество и признак продолжения |
| `commonMain/.../data/network/DoiApi.kt` | HTTP-запросы к серверу |
| `commonMain/.../data/network/HttpClientFactory.kt` | Общие таймауты и expect-фабрика движка |
| `androidMain/.../data/network/` | actual-фабрика OkHttp |
| `jvmMain/.../data/network/` | actual-фабрика Java |
| `wasmJsMain/.../data/network/` | actual-фабрика Js для браузерного fetch |
| `jsMain/.../data/network/` | actual-фабрика Js для JS-таргета |
| `commonMain/.../data/dto/DoiDto.kt` | Ответ сервера и сериализуемые DTO |
| `commonMain/.../data/mapper/DoiMapper.kt` | Преобразование DTO в домен |
| `commonMain/.../data/DoiRepositoryImpl.kt` | Получение ответа, разбор и маппинг |

Здесь `...` обозначает `kotlin/org/cross/cite`. DTO используют `kotlinx.serialization`, неизвестные поля игнорируются. Поддержаны строковый и объектный варианты издателя. Доменная модель отделена от DTO и моделей экрана.

JSON разбирается и преобразуется в доменные объекты внутри `withContext(Dispatchers.Default)`. Там же выполняются преобразование карточек и объединение страниц. На Android и JVM это выводит вычисления с UI-диспетчера. В браузерном wasm диспетчер Default работает в рамках браузерного выполнения Kotlin.

## Состояние и отмена

`DoiListViewModel` хранит поисковый запрос, результат и фазу загрузки в StateFlow. При вводе запроса предыдущая работа отменяется, затем выдерживается пауза 350 мс. Номер поколения дополнительно защищает состояние от устаревшего результата.

Кнопка «Загрузить ещё» запрашивает следующую страницу. Повторные запросы во время загрузки блокируются, записи объединяются с удалением повторов по DOI. При ошибке следующей страницы сохраняются уже показанные карточки и доступен повтор той же страницы.

`DoiDetailViewModel` загружает запись отдельным запросом. HTTP 404 отображается как отсутствие записи, другие сетевые ошибки — как ошибка с кнопкой повтора.

CancellationException явно пробрасывается в репозитории и обеих ViewModel. Ошибки браузерного fetch преобразуются в доменную ошибку загрузки. Клиент закрывается при удалении корневого приложения.

## Стабильность Compose

Состояние списка и модели деталей используют неизменяемые коллекции `kotlinx.collections.immutable`. В экраны передаются состояние и обработчик намерений.

Отчёт компилятора подтверждает `restartable skippable` для `DoiListScreen` и `DoiDetailScreen`, все их параметры отмечены `stable`. Копия отчёта сохранена в `docs/compose/datacite_shared-composables.txt`.

```powershell
.\gradlew.bat :shared:compileKotlinJvm
```

Отчёты находятся в `shared/build/compose_compiler/reports`, метрики — в `shared/build/compose_compiler/metrics`. JVM-модулю задано имя без двоеточия, чтобы Windows записывала обычные файлы отчётов.

## Проверка

```powershell
python tools/check-strings.py
.\gradlew.bat :shared:jvmTest
.\gradlew.bat :androidApp:assembleDebug
.\gradlew.bat :desktopApp:createDistributable
.\gradlew.bat :webApp:wasmJsBrowserDevelopmentExecutableDistribution
```

| Действие | Ожидаемый результат |
| --- | --- |
| Открыть список | Индикатор загрузки, затем первые 25 живых записей |
| Открыть карточку | Отдельный запрос детали и полный набор полей |
| Ввести `ocean` | Поисковый запрос уходит на сервер |
| Быстро изменить запрос | Отменённая операция не перезаписывает новый результат |
| Нажать «Загрузить ещё» внизу | Следующая страница добавляется к текущей |
| Отключить сеть и запустить поиск, которого ещё нет в кэше | Сообщение ошибки с «Повторить» |
| Восстановить сеть и повторить | Возобновляется загрузка по тому же запросу |
| Ввести заведомо отсутствующий запрос | Пустое состояние |

## Скриншоты wasm-версии

| Список | Деталь |
| --- | --- |
| ![Список](docs/screenshots/lr4/list.png) | ![Деталь](docs/screenshots/lr4/detail.png) |

| Вторая страница | Ошибка с повтором |
| --- | --- |
| ![Пагинация](docs/screenshots/lr4/pagination.png) | ![Ошибка](docs/screenshots/lr4/error.png) |

## Известные ограничения

Содержимое каталога меняется на стороне DataCite. Общее число результатов отражает серверный каталог, на экране сначала показано 25 записей. При недоступности сервера ошибка может появиться после таймаута до 30 секунд. Для локального HTTP-сервера в браузере нужна подходящая CORS-конфигурация.
