# Office Inventory Demo

Proyecto demostrativo independiente. Inventario de papel y material de oficina ficticio; no representa software de un empleador ni un sistema desplegado.

## Arquitectura y alcance
- Java 17, Spring Boot 3.4.5.
- Dominio: entradas/salidas, cantidades no negativas, SKU obligatorio.
- Aplicacion: StockService y puerto StockRepository; concurrencia limitada a una instancia.
- HTTP: POST /stock, GET /stock/{sku}, POST /stock/{sku}/add y /remove.
  JSON alta: {"sku":"PAPER-A4","quantity":12}; incremento/decremento: {"amount":2}.
- PostgreSQL: adaptador JdbcTemplate y migracion Flyway, almacenamiento parametrizado.
- Kafka: POST /stock/{sku}/publish publica una instantanea explicita al topic office-stock-changed. 204 significa ACK del broker, no procesamiento por consumidores; 503 no garantiza ausencia de entrega. No hay publicacion automatica, outbox ni garantia transaccional entre DB y Kafka.
- Pruebas: JUnit, MockMvc en memoria, dobles JDBC y Kafka. Sin exclusiones de cobertura.
- Quality gate: 90% minimo de lineas y ramas mediante JaCoCo.

## Ejecutar
mvn -o clean verify

Para reproducir la validacion local con servicios reales:
docker compose -p office-inventory-demo up -d
java -jar target/office-inventory-demo-1.0-SNAPSHOT.jar

Solo escucha en loopback, datos ficticios, credenciales exclusivamente locales. No es apto para produccion ni esta configurado para acceso externo.

## Evidencia
Fase inicial: 32/32 pruebas, 58/58 lineas y 32/32 ramas.
Fase Spring: 64/64 pruebas, 136/142 lineas y 42/42 ramas (95,8% y 100%), build PASS. Validacion con dobles. Integracion real nominal PASS a las 02:12 CET: API 12 -> 17 -> 14, lectura SQL 14, HTTP 204 y evento consumido en Kafka 4.4.0. Ver docs/e2e-evidence.json. Sin garantia de exactly-once ni despliegue.



