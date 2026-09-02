# Coyote Optimization Algorithm (COA)

Метаэвристический алгоритм оптимизации, основанный на социальном поведении койотов.
Реализован для платформы [Orhestra](https://github.com/Jexembayev/Orhestra_Soft).

## Сборка

```bash
mvn clean package
# → target/coa-algorithm-jar-with-dependencies.jar
```

## Запуск

Нужен хотя бы один из `run.budget` / `run.iterations`. Если заданы оба — бюджет главный,
итерации только верхняя граница.

### Локально (CLI args)
```bash
java -jar target/coa-algorithm-jar-with-dependencies.jar <agents> <dim> <iter> <function> [budget]

# Пример (итерации):
java -jar target/coa-algorithm-jar-with-dependencies.jar 50 30 200 sphere

# Пример (бюджет BBOB: 50 агентов × 200 итераций + init = 10050):
java -Drun.seed=1 -jar target/coa-algorithm-jar-with-dependencies.jar 50 5 0 f1 10050
```

### Через Orhestra SPOT (system properties)
SPOT-агент передаёт параметры через `-D` флаги JVM:
```bash
java -Drun.agents=50 \
     -Drun.dimension=5 \
     -Drun.budget=10050 \
     -Dalgorithm.function=f1 \
     -Drun.seed=1 \
     -cp coa-algorithm-jar-with-dependencies.jar algoritm.Optimizer
```

## Параметры

| Параметр              | Описание                                      | Пример       |
|-----------------------|-----------------------------------------------|--------------|
| `run.agents`          | Количество агентов                            | `50`         |
| `run.dimension`       | Размерность задачи                            | `30`         |
| `run.iterations`      | Верхняя граница итераций                      | `200`        |
| `run.budget`          | Бюджет вызовов целевой функции (NFE)          | `10050`      |
| `run.seed`            | Seed RNG (без него — несеянный генератор)     | `1`          |
| `run.lowerBound`      | Нижняя граница (по умолчанию: BBOB −5 / classic −10) | `-5` |
| `run.upperBound`      | Верхняя граница (по умолчанию: BBOB +5 / classic +10) | `5` |
| `algorithm.function`  | Тестовая функция (безусловная оптимизация)    | `f1`         |
| `algorithm.problem`   | Инженерная задача с ограничениями             | `HP`         |
| `algorithm.penaltyFactor` | Множитель штрафа (по умолчанию из задачи) | `10000`      |

`algorithm.problem` имеет приоритет над `algorithm.function`. У инженерных задач
размерность и границы берутся из самой задачи, `run.dimension` игнорируется.

## Тестовые функции

### Классические

| Функция      | Глобальный минимум | Описание            |
|--------------|-------------------|---------------------|
| `sphere`     | 0                 | Простая, унимодальная |
| `ackley`     | 0                 | Мультимодальная      |
| `rosenbrock` | 0                 | Долина Розенброка    |
| `rastrigin`  | 0                 | Сильно мультимодальная |
| `michalewicz`| зависит от dim   | Крутые пики          |

### BBOB/COCO noiseless suite (`f1`–`f24`)

Канонический инстанс (`fopt = 0`). Область интереса: `[-5, 5]^D`.

| ID | Имя | Группа |
|----|-----|--------|
| `f1` | Sphere | Separable |
| `f2` | Ellipsoidal | Separable |
| `f3` | Rastrigin | Separable |
| `f4` | Büche-Rastrigin | Separable |
| `f5` | Linear Slope | Separable |
| `f6` | Attractive Sector | Low/moderate conditioning |
| `f7` | Step Ellipsoidal | Low/moderate conditioning |
| `f8` | Rosenbrock (original) | Low/moderate conditioning |
| `f9` | Rosenbrock (rotated) | Low/moderate conditioning |
| `f10` | Ellipsoidal (rotated) | High conditioning |
| `f11` | Discus | High conditioning |
| `f12` | Bent Cigar | High conditioning |
| `f13` | Sharp Ridge | High conditioning |
| `f14` | Different Powers | High conditioning |
| `f15` | Rastrigin (rotated) | Multimodal, global structure |
| `f16` | Weierstrass | Multimodal, global structure |
| `f17` | Schaffers F7 | Multimodal, global structure |
| `f18` | Schaffers F7 (ill-conditioned) | Multimodal, global structure |
| `f19` | Griewank-Rosenbrock F8F2 | Multimodal, global structure |
| `f20` | Schwefel | Multimodal, weak structure |
| `f21` | Gallagher 101-me Peaks | Multimodal, weak structure |
| `f22` | Gallagher 21-hi Peaks | Multimodal, weak structure |
| `f23` | Katsuura | Multimodal, weak structure |
| `f24` | Lunacek bi-Rastrigin | Multimodal, weak structure |

Пример:
```bash
java -jar target/coa-algorithm-jar-with-dependencies.jar 50 10 200 f15
```

## Инженерные задачи с ограничениями

Постановки перенесены из `swarm-prob` (`org.wikience.problems.engineering`),
имена — как в таблицах ManagerCSV. Fitness = `objective + penaltyFactor × penalty`;
`penalty == 0` означает допустимое решение. Допуск для равенств — `1e-4`.

| ID | Задача | dim | Ограничения |
|----|--------|-----|-------------|
| `HP` | Himmelblau | 5 | 6 неравенств |
| `RC05` | Haverly's Pooling Problem | 9 | 2 неравенства + 4 равенства |
| `RC03` | Optimal Operation of Alkylation Unit | 7 | 14 неравенств |
| `RC10` | Process Flow Sheeting Problem | 3 | 3 неравенства |
| `RC12` | Process Synthesis Problem | 2 | 2 неравенства |

```bash
java -Drun.agents=50 -Drun.budget=2500 \
     -Dalgorithm.problem=HP -Drun.seed=1 \
     -cp target/coa-algorithm-jar-with-dependencies.jar algoritm.Optimizer
```

Механические задачи из списка ManagerCSV (WBD, PVD, CBD, CSD, SRD, TBTD,
MDCBD, CSID, SCP, HSTBD) пока не реализованы — их нет в `swarm-prob`.

## Формат вывода

Алгоритм выводит стандартные логи + одну машиночитаемую строку в конце:
```
RESULT_JSON={"iter":42,"completedIterations":200,"nfe":10050,"fopt":44.8,"bestPos":[1.02,-0.36,...]}
```

| Поле | Смысл |
|------|--------|
| `fopt` | лучший найденный fitness |
| `bestPos` | соответствующая позиция |
| `iter` | итерация, на которой появился лучший (не переименовывать) |
| `completedIterations` | сколько итераций цикл реально прокрутил (200, не 199) |
| `nfe` | фактическое число вызовов целевой функции |

Для инженерных задач добавляются ещё четыре поля:

```
RESULT_JSON={"iter":48,"completedIterations":49,"nfe":2500,"fopt":2.00003,"objective":2.00003,"penalty":0.0,"penaltyFactor":10000.0,"violatedConstraints":0,"bestPos":[0.5,0.76]}
```

| Поле | Смысл |
|------|--------|
| `objective` | сырое значение целевой функции, без штрафа |
| `penalty` | сырой штраф до умножения на factor (0 = допустимое решение) |
| `penaltyFactor` | использованный множитель штрафа |
| `violatedConstraints` | число нарушенных ограничений |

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
   - `algorithm.function`: `f1` / `sphere` / ...
   - `run.agents`, `run.dimension`, `run.budget` (или `run.iterations`): диапазоны для grid search
