# Kata 6 - Persistencia con SQLite

El objetivo de esta entrega es incorporar persistencia relacional con **SQLite** mediante **JDBC** respetando una **Arquitectura Hexagonal (Puertos y Adaptadores)**, demostrando que es posible sustituir el almacenamiento (SQLite, almacenamiento en memoria o MySQL en Docker) sin modificar el dominio ni los casos de uso.

---

## Enlace al vídeo explicativo

- **Vídeo demostrativo (máximo 7 minutos):** [Vídeo Kata 6](https://youtu.be/cFUN34UA6jE?si=tbmcgbN6FrvpJJ5k)

---

## Entorno y Dependencias

- **Lenguaje:** Java 26 (OpenJDK 26)
- **Gestor de construcción y dependencias:** Maven
- **Motor de base de datos principal:** SQLite (`org.xerial:sqlite-jdbc:3.54.1.0`)
- **Motor relacional secundario (opcional vía Docker):** MySQL 8.4 (`com.mysql:mysql-connector-j:26.10.0`) + Adminer (`http://localhost:8080`)
- **Control de versiones:** Git & GitHub (rama principal evaluable: `master`)

---

## Estructura de la Entrega (Arquitectura Hexagonal)

El proyecto aísla completamente el núcleo de negocio (`architecture`, libre de `java.sql` y `System.out`) de los detalles técnicos de persistencia y presentación (`infrastructure`):

```text
kata6/
├── db/
│   ├── schema.sql                  # Script DDL y datos iniciales de prueba para la tabla people
│   └── sqlite/
│       └── people.db               # Base de datos SQLite precargada para ejecución inmediata
├── docker-compose.yaml             # Despliegue opcional de MySQL 8.4 y Adminer (puerto 8080)
├── pom.xml                         # Dependencias Maven (sqlite-jdbc y mysql-connector-j)
└── src/main/java/software/ulpgc/katas/
    ├── architecture/
    │   ├── domain/
    │   │   ├── Person.java             # Record inmutable de dominio (id, name, birthday)
    │   │   └── StoreException.java     # Excepción propia para traducir fallos técnicos de persistencia
    │   ├── ports/
    │   │   ├── PersonStore.java        # Puerto de persistencia (loadAll, load, store, Closeable)
    │   │   └── PersonDisplay.java      # Puerto de salida/presentación (showAll, showPerson, showError)
    │   └── usecases/
    │       └── ConsultPeopleUseCase.java # Caso de uso puro desacoplado de la tecnología de almacenamiento
    ├── infrastructure/
    │   ├── persistence/
    │   │   ├── sql/
    │   │   │   ├── SqlDialect.java         # Contrato para abstraer diferencias de sintaxis SQL
    │   │   │   ├── SqlPersonStore.java     # Adaptador JDBC transaccional con PreparedStatement
    │   │   │   └── dialects/
    │   │   │       ├── SqliteDialect.java  # Dialecto SQLite (ON CONFLICT)
    │   │   │       └── MySqlDialect.java   # Dialecto MySQL (ON DUPLICATE KEY UPDATE)
    │   │   └── memory/
    │   │       └── InMemoryPersonStore.java # Segundo adaptador sencillo en memoria (Map)
    │   └── presentation/
    │       └── ConsolePersonDisplay.java   # Adaptador de salida formateada por consola
    └── Main.java                           # Ensamblador (Inyección de Dependencias) y escenarios de prueba
```

---

## Cómo Compilar y Ejecutar

En Intellij > File > New > Project from Version Control > Pegar https://github.com/PedroCristo05/kata6.git > Ejecutar

---

## Repetición Deliberada y Flujo Git

Siguiendo la dinámica de repetición deliberada de la asignatura, la kata se desarrolló en tres ramas independientes con alcance equivalente y commits atómicos:

1. **`develop1`:** Primera implementación completa de la arquitectura hexagonal, configuración de `docker-compose.yaml`, creación de `db/sqlite/people.db` y verificación de los escenarios normal y de error.
2. **`develop2`:** Segunda iteración reconstruyendo la capa de infraestructura desde el caso de uso para consolidar atajos del IDE, el control transaccional en `SqlPersonStore` y la prueba de migración con MySQL + Adminer.
3. **`develop3`:** Sesión final grabada en vídeo e integrada en la rama principal `master` mediante `git merge`, verificada posteriormente mediante clonado en limpio.
