# Coyote Optimization Algorithm (COA)

Метаэвристический алгоритм оптимизации, основанный на социальном поведении койотов.
Реализован для платформы [Orhestra](https://github.com/Jexembayev/Orhestra_Soft).

## Сборка

```bash
mvn clean package
# → target/coa-algorithm-jar-with-dependencies.jar
```

## Запуск

### Локально (CLI args)
```bash
java -jar target/coa-algorithm-jar-with-dependencies.jar <agents> <dim> <iter> <function>

# Пример:
java -jar target/coa-algorithm-jar-with-dependencies.jar 50 30 200 sphere
```

### Через Orhestra SPOT (system properties)
SPOT-агент передаёт параметры через `-D` флаги JVM:
```bash
java -Drun.agents=50 \
     -Drun.dimension=30 \
     -Drun.iterations=200 \
     -Dalgorithm.function=sphere \
     -cp coa-algorithm-jar-with-dependencies.jar algoritm.Optimizer
```

## Параметры

| Параметр              | Описание              | Пример       |
|-----------------------|-----------------------|--------------|
| `run.agents`          | Количество агентов    | `50`         |
| `run.dimension`       | Размерность задачи    | `30`         |
| `run.iterations`      | Число итераций        | `200`        |
| `algorithm.function`  | Тестовая функция      | `sphere`     |

## Тестовые функции

| Функция      | Глобальный минимум | Описание            |
|--------------|-------------------|---------------------|
| `sphere`     | 0                 | Простая, унимодальная |
| `ackley`     | 0                 | Мультимодальная      |
| `rosenbrock` | 0                 | Долина Розенброка    |
| `rastrigin`  | 0                 | Сильно мультимодальная |
| `michalewicz`| зависит от dim   | Крутые пики          |

## Формат вывода

Алгоритм выводит стандартные логи + одну машиночитаемую строку в конце:
```
RESULT_JSON={"iter":199,"fopt":44.8,"bestPos":[1.02,-0.36,...]}
```
Эту строку парсит SPOT-агент и отправляет результат в Coordinator.

## Деплой в Orhestra

1. Загрузи JAR в Yandex Object Storage:
   ```bash
   aws s3 cp target/coa-algorithm-jar-with-dependencies.jar \
     s3://orhestra-algorithms/coa/coa-algorithm-1.0.0.jar \
     --endpoint-url https://storage.yandexcloud.net
   ```
2. Создай Job через Coordinator с параметрами:
   - `artifactKey`: `coa/coa-algorithm-1.0.0.jar`
   - `mainClass`: `algoritm.Optimizer`
   - `algorithm.function`: `sphere` / `ackley` / ...
   - `run.agents`, `run.dimension`, `run.iterations`: диапазоны для grid search
