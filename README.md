# АвтоСтекло

Лабораторная работа №6 по инженерии программного обеспечения. Сценарий «Редактировать каталог» из ЛР4.2 с отчётом из ЛР5. Веб-приложение поддерживает поиск по наименованию и еврокоду, просмотр, создание и редактирование карточек, публикацию, скрытие и удаление с подтверждением. Данные каталога хранятся в PostgreSQL.

## Запуск

Нужны JDK 17 или новее, Maven и запущенный PostgreSQL. Создайте базу `autoglass` и назначьте пользователю `catalog` права на создание объектов в её схеме. Например, в терминале с утилитами PostgreSQL:

```powershell
createuser -U postgres --pwprompt catalog
createdb -U postgres --owner=catalog autoglass
```

В PowerShell из корня проекта задайте параметры подключения и пароли двух учётных записей приложения:

```powershell
$env:DB_URL = 'jdbc:postgresql://127.0.0.1:5432/autoglass'
$env:DB_USER = 'catalog'
$env:DB_PASSWORD = Read-Host 'Пароль пользователя PostgreSQL'
$env:CATALOG_ADMIN_PASSWORD = Read-Host 'Пароль администратора каталога'
$env:CATALOG_VIEWER_PASSWORD = Read-Host 'Пароль пользователя просмотра'
mvn spring-boot:run
```

Flyway применяет миграции из `src/main/resources/db/migration/` при первом запуске. `V1__catalog_schema.sql` создаёт схему, `V2__catalog_demo.sql` добавляет демонстрационные данные. Откройте [каталог](http://127.0.0.1:8055/catalog) и войдите как `admin`, используя заданный пароль администратора. Кнопка «Скачать Excel» формирует перечень карточек с колонками «Еврокод», «Наименование», «Цена, руб.» и «Статус». При поиске книга содержит найденные карточки.

## Ветки

`master` хранит проверенную версию приложения. Изменения коммитятся в `dev`. Дополнительную ветку для задачи создают от `dev` и возвращают в неё после проверки. Проверенные изменения из `dev` сливают в `master`.

Репозиторий для совместной работы размещён на [GitHub](https://github.com/aywory/AutoGlass). Клонировать его можно из аккаунта с доступом:

```powershell
git clone https://github.com/aywory/AutoGlass.git
Set-Location AutoGlass
git switch dev
git pull --ff-only
```

Соседняя папка `AutoGlass-origin.git` служит локальной копией истории на компьютере, где выполнялась ЛР6.
