# HBM’s Nuclear Tech: Reforged · v0.1.0

## Установка

Используйте Java 21, Minecraft 1.21.1 и NeoForge 21.1.248. В папку `mods` клиента и сервера положите два файла.

- [Golem Core для NeoForge 1.21.1](https://github.com/Warfactory-Official/Golem-Core/releases/download/v1.0.9/golemcore-neoforge-1.0.9%2B1.21.1.jar) версии 1.0.9, без суффикса `-dev`.
- [HBM’s Nuclear Tech: Reforged](https://github.com/qateralong/HBM-Nuclear-Tech-Reforged/releases/tag/v0.1.0).

Порт и Continuum используют один идентификатор `hbm`. В одном профиле оставьте только один из них. Для проверки создайте новый мир. Перенос сохранений из 1.12.2 не реализован.

## Сборка

Для сборки нужны Bash, Git, curl, sha256sum и JDK 21. Запустите команды из пустого каталога. Из соседнего каталога `Golem-Core` Gradle берёт сценарии сборки. Скрипт загружает две официальные библиотеки Golem Core для разработки и проверяет их SHA-256. Вспомогательный модуль 26.1 генерирует общие таблицы рецептов, для него Gradle загрузит JDK 25. Для игры достаточно Java 21. Исходники Extended Edition нужны только для сверки.

```bash
git clone --depth 1 --branch v1.0.9 https://github.com/Warfactory-Official/Golem-Core.git
git clone --depth 1 --branch v0.1.0 https://github.com/qateralong/HBM-Nuclear-Tech-Reforged.git
cd HBM-Nuclear-Tech-Reforged
bash build-1.21.1.sh
```

Готовый JAR находится в `versions/1.21.1-neoforge/build/release/`. Целевая сборка проекта только для NeoForge 1.21.1. Остальные конфигурации унаследованы от Continuum.

## Происхождение кода

- [NTM Continuum v1.0.9](https://github.com/Warfactory-Official/NTM-Continuum/tree/4a4565ddf51b57d5b9b068958aa760b0a15b10aa) от Warfactory и участников проекта. Основа кода и ресурсов. Сохранены [LICENSE](LICENSE) и [LICENSE.LESSER](LICENSE.LESSER).
- [Golem Core v1.0.9](https://github.com/Warfactory-Official/Golem-Core/tree/c635df08c9524820ba23a8db5f953b30b2a28718) служит внешней зависимостью.
- [Extended Edition 3.0.3](https://github.com/Alcatergit/Hbm-s-Nuclear-Tech-GIT/tree/cef4640216b362e3be67fa8be2e63a3cc6903729) от Alcater и участников проекта. Русские названия из `ru_ru.lang` сопоставлены с ключами `item.hbm.ingot_*` для BSCCO, C-4, ферроурана, огнеупорного кирпича, намагниченного вольфрама, осмиридия, кремния и звёздного металла.

В v0.0.1 QaterAlong изменил метаданные мода, ссылки на проект, название артефакта и локализацию. Четыре музыкальные записи из Continuum не включены, соответствующие звуковые события оставлены пустыми.

## Продвинутый сплав

В v0.0.2 предметы зарегистрированы в пространстве имён `hbm` через `ModItems`. Провод, который в 1.12.2 был вариантом общего предмета, получил собственный идентификатор по имени старой модели. Для проверки в творческом режиме используйте следующие команды.

```mcfunction
/give @s hbm:ingot_advanced_alloy
/give @s hbm:powder_advanced_alloy
/give @s hbm:plate_advanced_alloy
/give @s hbm:wire_advancedalloy
/give @s hbm:coil_advanced_alloy
/give @s hbm:coil_advanced_torus
```

## Рецепты v0.0.3

В `DiFurnaceTable` четыре сочетания слитков и порошков из Extended сведены в один рецепт с двумя альтернативами для каждого входа. Для сборочной машины сохранены выход в две пластины из трёх слитков и время в 30 тиков. Расход энергии принят таким же, как у других рецептов пластин в Continuum. На верстаке для кольцевых катушек доступны оба варианта центральной пластины.

Тест `reforged_advanced_alloy` проверяет четыре варианта входа доменной печи, отклонение стальной пластины, оба штампа пресса, выход сборочной машины и переработку в измельчителе.

## v0.0.4

В v0.0.4 добавлены `hbm:block_advanced_alloy` и `hbm:wire_dense_advancedalloy`. Рецепт сварки повторяет параметры Extended Edition (100 тиков при 10 000 HE/тик). Рецепт катушки выдаёт существующий блок `hbm:hadron_coil_alloy`.

## v0.0.5

В v0.0.5 добавлены `hbm:blades_advanced_alloy` с прочностью 256, рецепт изготовления, ремонт и альтернативный рецепт `hbm:upgrade_shredder`. Старый рецепт с титановыми лезвиями сохранён. Лезвия используют механизм износа `ItemBlades` и занимают слоты 27 и 28 измельчителя.

## v0.1.0

Параметры 27 переносных батарей и ячеек взяты из `ModItems` Extended Edition 3.0.3. Используются `ItemBattery` и компонент `hbm:battery_charge` типа long. Рецепты перезаряжаемых батарей явно записывают нулевой заряд. Без компонента предмет считается заряженным, в том числе старые экземпляры `battery_spark` и `battery_trixite`. Оба предмета сохраняют прежние рецепты и получают дополнительные рецепты Extended.

Переносные варианты `battery_lithium_portable` и `battery_schrabidium_portable` отделены от аккумуляторов для разъёма. Провода Extended заменены тонкими проводами соответствующего материала. Mingrade соответствует красной меди. При сборке ячеек заряд ингредиентов не переносится.

Неовелин использует идентификаторы `radspice` из Extended. Для актиния-227 используется существующий `powder_actinium`. Реализованы радиация, нагрев, ослепление и реакция с водой. Токсичность и контактное загрязнение не перенесены. Паровые батареи и стационарный накопитель из неовелина пока не входят в сборку.

### Серверные тесты

В каталоге проекта выполните команды ниже. Сценарий запускает тестовый мир в `versions/1.21.1-neoforge/runs/gametest` и пересоздаёт его при каждом запуске. Для генерации данных и серверных тестов клиентские ресурсы не нужны.

```bash
moddev=versions/1.21.1-neoforge/build/moddev
mkdir -p "$moddev/server-assets"
if [[ ! -e "$moddev/minecraft_assets.properties" ]]; then
    printf 'assets_root=%s/server-assets\nasset_index=headless\n' "$PWD/$moddev" > "$moddev/minecraft_assets.properties"
fi
bash build-1.21.1.sh --no-parallel :1.21.1-neoforge:runGameTestServer \
    -x :1.21.1-neoforge:downloadAssets \
    '-Pgametest.filter=.*(reforged_.*|difurnace_recipes|press_casing|recipe_generic_counts|assembly_factory_.*|chemical_factory_.*|arc_welder_.*|shredder_.*|hooks_battery_socket_sc_discharge|gapsa_battery_sc|hazard_registry_17)'
```

Тесты `reforged_alloy_storage`, `reforged_blade_cycle` и `reforged_shredder_upgrade` проверяют упаковку слитков и крафт катушки, последний цикл лезвий и повторный запуск после ремонта, а также оба рецепта улучшения.
