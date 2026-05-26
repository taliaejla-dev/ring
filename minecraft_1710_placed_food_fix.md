# Диагностика и фикс: TESR не вызывается для placedFood (MC 1.7.10)

## Почему у тебя «пустой блок»

Главный симптом: `PlacedFoodTESR.renderTileEntityAt(...)` вообще не вызывается (чат не спамится `TESR RENDER CALLED`).

В 1.7.10 это обычно означает, что у блока **не создаётся TileEntity на клиенте** (или создаётся нестабильно), и поэтому TESR привязан, но рисовать нечего.

В твоём `BlockPlacedFood` класс наследуется от `Block`, а не `BlockContainer`, при этом ты используешь `hasTileEntity/createTileEntity`.
Для 1.7.10 самый надёжный путь для TE-блока — наследоваться от `BlockContainer` и реализовать `createNewTileEntity(...)`.

---

## Что исправить

### 1) BlockPlacedFood: наследование и фабрика TE

Сделай так:

```java
public class BlockPlacedFood extends BlockContainer {

    public BlockPlacedFood() {
        super(Material.circuits);
        setBlockName("placedFood");
        setHardness(0.0F);
        setLightOpacity(0);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityPlacedFood();
    }

    @Override
    public boolean renderAsNormalBlock() { return false; }

    @Override
    public boolean isOpaqueCube() { return false; }

    @Override
    public int getRenderType() { return -1; }
}
```

И **убери** `hasTileEntity/createTileEntity` (они не нужны в таком варианте).

---

### 2) Синхронизация TE после setStoredFood

У тебя уже почти правильно. Добавь клиентский перерисовочный пинок в `TileEntityPlacedFood.setStoredFood(...)`:

```java
if (worldObj != null) {
    worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    worldObj.func_147479_m(xCoord, yCoord, zCoord); // markBlockRangeForRenderUpdate
}
```

Это гарантирует, что после прихода S35 пакетика чанк перерисуется.

---

### 3) Регистрация клиента

Твой текущий способ с `if (event.getSide().isClient()) { registerClient(); }` — рабочий.
Но убедись, что он вызывается именно из **модового класса**, а не «дублируется/пропускается».

Минимальный порядок:

- `preInit`: `PlacedFoodRegistry.registerCommon();`
- `init` (client only): `PlacedFoodClientRegistry.registerClient();`
- `init` (оба сайда): `MinecraftForge.EVENT_BUS.register(new FoodPlacementHandler());`

---

### 4) Быстрая проверка (очень полезно)

В `FoodPlacementHandler` сразу после `setBlock(...)`:

```java
TileEntity te = world.getTileEntity(x, y + 1, z);
System.out.println("SERVER TE AFTER PLACE = " + te);
```

В `PlacedFoodTESR.renderTileEntityAt(...)` временно оставь только `System.out.println("TESR CALLED")` (без чата), чтобы исключить NPE по `thePlayer` в меню/ранней фазе.

---

## Почему это похоже именно на проблему TE/клиента, а не логики placement

- ПКМ-логика placement у тебя срабатывает (по логам `canPlaceFood: true`, блок ставится).
- Отрисовка не срабатывает вообще (TESR молчит).
- Значит проблема **до рендера**: нет/не тот TE у блока на клиенте либо нет корректного клиентского обновления TE.

---

## Дополнительно (необязательно, но правильно)

- `event.setCanceled(true)` достаточно вызвать один раз (не критично, просто чище).
- В `BlockPlacedFood.onBlockActivated` удалять TE вручную перед `setBlockToAir` не обязательно.

