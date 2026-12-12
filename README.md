# DataCite · ЛР4 «Данные» на Compose Multiplatform

Каталог научных записей DOI получает данные из DataCite API. Поддерживаются Android, Desktop JVM и WebAssembly в браузере. Работают поиск на сервере, страницы по 25 записей, отдельный запрос детали и повтор после ошибки.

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
| Отключить сеть и запустить поиск | Сообщение ошибки с «Повторить» |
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
