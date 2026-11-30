// ============================================================================
// QUARKILANDIA: EL PARQUE MÁGICO DE LAS ANOTACIONES EX378
// Contenido extraído 100% de ex378-simulacro-1, ex378-simulacro-2 y
// lab-smart-parks-guided-en (Smart Parks)
// ============================================================================

const WORLDS = [
  {
    id: 'rest-panache',
    name: 'Castillo REST & Panache',
    emoji: '🏰',
    color: '#38BDF8',
    colorDark: '#0284C7',
    bgLight: '#E0F2FE',
    subtitle: 'Rutas HTTP, Entidades, Consultas y Transacciones',
    story: 'Aquí viven los Reyes del JSON y los Cofres de la Base de Datos. ¡Cuidado con los bucles infinitos!'
  },
  {
    id: 'jwt-security',
    name: 'Fortaleza Secreta JWT',
    emoji: '🛡️',
    color: '#FB7185',
    colorDark: '#E11D48',
    bgLight: '#FFE4E6',
    subtitle: 'Pasaportes Mágicos, Roles, Llaves y Claims',
    story: 'Solo pasas si muestras tu pasaporte firmado. ¡401 si olvidaste el pase y 403 si no tienes el rol!'
  },
  {
    id: 'resilience-client',
    name: 'Puente de los Rayos',
    emoji: '⚡',
    color: '#FBBF24',
    colorDark: '#D97706',
    bgLight: '#FEF3C7',
    subtitle: 'REST Client, Mutiny, Timeout, Retry y Fallback',
    story: 'Cruza el puente hacia otros microservicios con paracaídas (@Fallback) y sin atascar el Event Loop.'
  },
  {
    id: 'kafka-messaging',
    name: 'Estación del Tren Kafka',
    emoji: '🚂',
    color: '#4ADE80',
    colorDark: '#16A34A',
    bgLight: '#DCFCE7',
    subtitle: 'Canales @Incoming, @Outgoing, Emitter e InMemory',
    story: 'Los vagones traen alertas del clima y pedidos. ¡Recuerda poner @Blocking + @Transactional al tocar la BD!'
  },
  {
    id: 'observability',
    name: 'Hospital y Faro Mágico',
    emoji: '🩺',
    color: '#A78BFA',
    colorDark: '#7C3AED',
    bgLight: '#EDE9FE',
    subtitle: 'Health Checks, Micrometer, OpenTelemetry y OpenAPI',
    story: 'Toma el pulso con /q/health, cuenta visitas con /q/metrics y sigue huellas con traceId y spanId.'
  },
  {
    id: 'config-extensions',
    name: 'Mochila de Extensiones',
    emoji: '🎒',
    color: '#FB923C',
    colorDark: '#EA580C',
    bgLight: '#FFEDD5',
    subtitle: '@ConfigProperty, pom.xml, Perfiles y @QuarkusTest',
    story: 'Todo explorador necesita su mochila llena de propiedades, perfiles %test y extensiones de Maven.'
  }
];

// ============================================================================
// 1. TARJETAS DE CUENTOS Y MNEMOTECNIA (Estudio + Juego de Parejas)
// ============================================================================
const FLASHCARDS = [
  // --- CASTILLO REST & PANACHE ---
  {
    id: 'c-path',
    world: 'rest-panache',
    term: '@Path("/parks")',
    kind: 'Anotación REST',
    pkg: 'jakarta.ws.rs.Path',
    shortDesc: 'Dirección de la casa del endpoint o REST Client',
    mnemonic: '🏠 Es el número de la casa en la calle. Sin @Path, el cartero HTTP no sabe dónde tocar la puerta.',
    code: '@Path("/parks")\n@Produces(MediaType.APPLICATION_JSON)\npublic class ParkResource { ... }',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-pathparam',
    world: 'rest-panache',
    term: '@PathParam("id")',
    kind: 'Anotación REST',
    pkg: 'jakarta.ws.rs.PathParam',
    shortDesc: 'Atrapa variables dentro de la URL como /{id}',
    mnemonic: '🎣 Pescas el numerito que viene metido entre llaves {id} en el camino de la URL.',
    code: '@GET @Path("/{id}/inspect")\npublic Uni<Park> inspect(@PathParam("id") Long id)',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-queryparam',
    world: 'rest-panache',
    term: '@QueryParam + @DefaultValue',
    kind: 'Anotación REST',
    pkg: 'jakarta.ws.rs.{QueryParam, DefaultValue}',
    shortDesc: 'Lee ?clave=valor y pone valor de respaldo si falta',
    mnemonic: '❓ Son las preguntas después del "?". @DefaultValue es el plan B si el usuario no responde.',
    code: '@QueryParam("page") @DefaultValue("0") int page,\n@QueryParam("size") @DefaultValue("2") int size',
    project: 'Sim1 / Sim2'
  },
  {
    id: 'c-entity-panache',
    world: 'rest-panache',
    term: '@Entity + extends PanacheEntity',
    kind: 'Persistencia Panache',
    pkg: 'jakarta.persistence.Entity / io.quarkus.hibernate.orm.panache.PanacheEntity',
    shortDesc: 'Convierte tu clase en tabla con id automático y métodos mágicos',
    mnemonic: '🪄 Con PanacheEntity tus atributos públicos son mágicos: ya tienes id, persist(), listAll() y find() gratis.',
    code: '@Entity\npublic class Shipment extends PanacheEntity {\n  public String trackingCode;\n  public double weight;\n}',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-transactional',
    world: 'rest-panache',
    term: '@Transactional',
    kind: 'Transacción JTA',
    pkg: 'jakarta.transaction.Transactional',
    shortDesc: 'Obligatorio para persist(), actualizar entidades o consultar en Health/Messaging',
    mnemonic: '🔒 Es el sobre sellado del banco: o se guarda todo completo en la BD, o no se guarda nada. ¡Sin él, persist() explota!',
    code: '@POST @Transactional\npublic Response create(Park park) {\n  park.persist();\n  return Response.status(201).entity(park).build();\n}',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-jsonignore',
    world: 'rest-panache',
    term: '@JsonIgnore en @OneToMany',
    kind: 'Trampa JSON + JPA',
    pkg: 'com.fasterxml.jackson.annotation.JsonIgnore',
    shortDesc: 'Detiene el bucle infinito al convertir relaciones bidireccionales a JSON',
    mnemonic: '🛑 Región apunta a Parque y Parque apunta a Región… ¡como dos espejos! @JsonIgnore tapa un espejo para no marearse.',
    code: '@OneToMany(mappedBy = "region")\n@JsonIgnore\npublic List<Park> parks;',
    project: 'Sim1 (Region.java)'
  },
  {
    id: 'c-panache-sort-page',
    world: 'rest-panache',
    term: 'Sort.by(...) & .page(Page.of(p, s))',
    kind: 'Consulta Panache',
    pkg: 'io.quarkus.panache.common.{Sort, Page}',
    shortDesc: 'Filtra, ordena y pagina resultados en una sola línea',
    mnemonic: '📚 Como ordenar figuritas del álbum por peso y abrir justo la página 0 con 2 cromos.',
    code: 'Shipment.find("warehouse.country = ?1 and weight >= ?2",\n  Sort.by("weight").descending(), country, minWeight).list();\nShipment.find("status", Sort.by("id"), status)\n  .page(Page.of(page, size)).list();',
    project: 'Sim2 (Shipment.java)'
  },
  {
    id: 'c-import-seq',
    world: 'rest-panache',
    term: 'ALTER SEQUENCE ... RESTART WITH 10;',
    kind: 'Trampa SQL (import.sql)',
    pkg: 'src/main/resources/import.sql',
    shortDesc: 'Evita choque de IDs al hacer persist() después de inserts manuales',
    mnemonic: '🎟️ Si ya repartiste los boletos 1, 2 y 3 a mano, dile a la máquina que empiece desde el 10 para no repetir boletos.',
    code: 'INSERT INTO Park(id, name, status) VALUES (1, \'Central\', \'OPEN\');\nALTER SEQUENCE Park_SEQ RESTART WITH 10;',
    project: 'Sim1 / Sim2 / SmartParks'
  },

  // --- FORTALEZA SECRETA JWT ---
  {
    id: 'c-requestscoped',
    world: 'jwt-security',
    term: '@RequestScoped (con JsonWebToken)',
    kind: 'CDI + Seguridad',
    pkg: 'jakarta.enterprise.context.RequestScoped',
    shortDesc: 'Crea una instancia nueva por petición: OBLIGATORIO al inyectar JsonWebToken',
    mnemonic: '🪪 Cada visitante trae su propio gafete. Si la sala fuera compartida (@ApplicationScoped), ¡todos usarían el mismo gafete!',
    code: '@Path("/shipments")\n@RequestScoped\npublic class ShipmentResource {\n  @Inject JsonWebToken jwt;\n}',
    project: 'Sim1 / Sim2'
  },
  {
    id: 'c-appscoped-vs-reqscoped',
    world: 'jwt-security',
    term: '@ApplicationScoped vs @RequestScoped',
    kind: 'CDI Scopes (¡Regla de Oro!)',
    pkg: 'jakarta.enterprise.context.{ApplicationScoped, RequestScoped}',
    shortDesc: '@ApplicationScoped = 1 instancia compartida (servicios, Kafka, Health, Gauges). @RequestScoped = 1 por petición HTTP (recursos con JsonWebToken/@Claim).',
    mnemonic: '🏢 @ApplicationScoped es un edificio único para todos (servicios sin estado o Gauges). 🪪 @RequestScoped es un pase temporal por cada visita HTTP (obligatorio si inyectas JsonWebToken o @Claim).',
    code: '// Servicio compartido, Kafka o HealthCheck -> @ApplicationScoped\n@ApplicationScoped\npublic class ParkGuard { ... }\n\n// Recurso REST con JWT / @Claim -> @RequestScoped\n@Path("/parks")\n@RequestScoped\npublic class ParkResource { @Inject JsonWebToken jwt; }',
    project: 'Todos los proyectos EX378'
  },
  {
    id: 'c-rolesallowed',
    world: 'jwt-security',
    term: '@RolesAllowed({"Admin", "Ranger"})',
    kind: 'Seguridad RBAC',
    pkg: 'jakarta.annotation.security.RolesAllowed',
    shortDesc: 'Solo deja entrar a JWT cuyo claim "groups" tenga uno de esos roles',
    mnemonic: '🚪 El portero VIP revisa tu pulsera ("groups"). Sin pulsera = 401; pulsera equivocada = 403.',
    code: '@POST\n@RolesAllowed({"Dispatcher", "Supervisor"})\n@Transactional\npublic Response create(Shipment s) { ... }',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-denyall-permitall',
    world: 'jwt-security',
    term: '@DenyAll + @PermitAll',
    kind: 'Seguridad RBAC',
    pkg: 'jakarta.annotation.security.{DenyAll, PermitAll}',
    shortDesc: 'Cierra toda la clase por defecto y abre solo los métodos públicos',
    mnemonic: '🏰 Cierra todas las puertas del castillo con @DenyAll arriba, y abre solo el puente público con @PermitAll.',
    code: '@Path("/shipments")\n@DenyAll\npublic class ShipmentResource {\n  @GET @PermitAll\n  public List<Shipment> listAll() { ... }\n}',
    project: 'Sim2 (ShipmentResource.java)'
  },
  {
    id: 'c-context-sec',
    world: 'jwt-security',
    term: '@Context SecurityContext ctx',
    kind: 'Seguridad JAX-RS',
    pkg: 'jakarta.ws.rs.core.{Context, SecurityContext}',
    shortDesc: 'Lee el usuario (upn) y verifica roles con ctx.isUserInRole(...)',
    mnemonic: '🔎 Es la lupa mágica del guardia para preguntar: "¿Cómo te llamas?" (getUserPrincipal().getName()) y "¿Eres Admin?".',
    code: '@GET @Path("/me")\npublic Map<String, Object> me(@Context SecurityContext ctx) {\n  String user = ctx.getUserPrincipal().getName();\n  boolean isSup = ctx.isUserInRole("Supervisor");\n}',
    project: 'Sim1 / Sim2'
  },
  {
    id: 'c-jwt-builder',
    world: 'jwt-security',
    term: 'Jwt.issuer(...).upn(...).groups(...).sign()',
    kind: 'SmallRye JWT Build',
    pkg: 'io.smallrye.jwt.build.Jwt',
    shortDesc: 'Fabrica y firma un token JWT con roles, claims y tiempo de expiración',
    mnemonic: '🖨️ La impresora de pasaportes mágicos: pones quién firma (issuer), nombre (upn), roles (groups), sellos (claim) y ¡firmas!',
    code: 'Jwt.issuer("https://exam.redhat.com/issuer")\n  .upn(username).groups(Set.of(role))\n  .claim("profile", Map.of("zone", "North"))\n  .expiresIn(Duration.ofMinutes(15)).sign();',
    project: 'Sim1 / Sim2'
  },
  {
    id: 'c-jwt-jsonobject',
    world: 'jwt-security',
    term: 'JsonObject claim = jwt.getClaim("...")',
    kind: 'Trampa JWT Claims',
    pkg: 'jakarta.json.JsonObject',
    shortDesc: 'Los claims anidados (Map) llegan como jakarta.json.JsonObject, NO Map',
    mnemonic: '🎁 Una cajita dentro del pasaporte se abre con JsonObject (getBoolean, getInt, getString), ¡no con un Map normal!',
    code: 'JsonObject perms = jwt.getClaim("permissions");\nboolean canApprove = perms.getBoolean("canApprove");\nint maxLimit = perms.getInt("maxLimit");',
    project: 'Sim1 / Sim2'
  },
  {
    id: 'c-jwt-props',
    world: 'jwt-security',
    term: 'mp.jwt.verify.* vs smallrye.jwt.sign.*',
    kind: 'Configuración JWT',
    pkg: 'application.properties',
    shortDesc: 'Verificar usa mp.jwt.verify.* (pública) y firmar usa smallrye.jwt.sign.* (privada)',
    mnemonic: '🔑 ¡Ojo al prefijo! "Mirar Pasaporte" = mp.jwt.verify.publickey.location. "Sellar" = smallrye.jwt.sign.key.location.',
    code: 'mp.jwt.verify.issuer=https://exam.redhat.com/issuer\nmp.jwt.verify.publickey.location=publicKey.pem\nsmallrye.jwt.sign.key.location=privateKey.pem',
    project: 'Sim1 / Sim2 / SmartParks'
  },

  // --- PUENTE DE LOS RAYOS (REST CLIENT & RESILIENCIA) ---
  {
    id: 'c-register-rest-client',
    world: 'resilience-client',
    term: '@RegisterRestClient(configKey = "...")',
    kind: 'REST Client',
    pkg: 'org.eclipse.microprofile.rest.client.inject.RegisterRestClient',
    shortDesc: 'Declara una interfaz como cliente HTTP conectado a application.properties',
    mnemonic: '📞 Es un walkie-talkie con etiqueta (configKey). La frecuencia se guarda en quarkus.rest-client.<configKey>.url.',
    code: '@Path("/status")\n@RegisterRestClient(configKey = "weather-api")\npublic interface WeatherClient {\n  @GET @Path("/{city}")\n  Uni<String> getWeatherStatus(@PathParam("city") String city);\n}',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-register-client-headers',
    world: 'resilience-client',
    term: '@RegisterClientHeaders(CustomHeadersFactory.class)',
    kind: 'REST Client + Headers',
    pkg: 'org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders',
    shortDesc: 'Propaga cabeceras entrantes (como Authorization JWT) o inyecta headers propios en llamadas salientes',
    mnemonic: '📨 Si tu microservicio A recibe un JWT y llama al microservicio B, @RegisterClientHeaders le pasa el sobre con el pase VIP (o usa CustomHeadersFactory para añadir headers extra).',
    code: '@Path("/analyze")\n@RegisterRestClient(configKey = "lab-api")\n@RegisterClientHeaders(CustomHeadersFactory.class)\npublic interface LabClient { ... }\n\n// CustomHeadersFactory implements ClientHeadersFactory {\n//   public MultivaluedMap<String, String> update(incoming, outgoing) { ... }\n// }',
    project: 'Sim3 / REST Client'
  },
  {
    id: 'c-restclient-inject',
    world: 'resilience-client',
    term: '@Inject @RestClient',
    kind: 'REST Client',
    pkg: 'org.eclipse.microprofile.rest.client.inject.RestClient',
    shortDesc: 'Calificador obligatorio junto a @Inject para usar tu REST Client',
    mnemonic: '🔌 Sin @RestClient, Quarkus no sabe que quieres enchufar tu walkie-talkie HTTP y falla al arrancar.',
    code: '@Inject\n@RestClient\nCustomsClient customsClient;',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-restclient-url',
    world: 'resilience-client',
    term: 'quarkus.rest-client.<key>.url (puerto 8081)',
    kind: 'Config REST Client',
    pkg: 'application.properties',
    shortDesc: 'Define la URL base del cliente; en tests Quarkus escucha en el puerto 8081',
    mnemonic: '📮 En casa normal el buzón es 8080, pero en la escuela de pruebas (@QuarkusTest) ¡el buzón siempre es 8081!',
    code: 'quarkus.rest-client.weather-api.url=http://${WEATHER_HOST:localhost}:${WEATHER_PORT:8081}/mock-weather',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-timeout-retry-fallback',
    world: 'resilience-client',
    term: '@Timeout + @Retry + @Fallback',
    kind: 'Fault Tolerance',
    pkg: 'org.eclipse.microprofile.faulttolerance.*',
    shortDesc: 'Reloj de arena, reintentos y paracaídas con la MISMA firma y tipo de retorno',
    mnemonic: '⏱️ Si tarda más de 500ms (@Timeout), vuelve a intentarlo 2 veces (@Retry), y si cae, ¡abre el paracaídas (@Fallback)!',
    code: '@Retry(maxRetries = 2, delay = 100)\n@Timeout(500)\n@Fallback(fallbackMethod = "customsFallback")\npublic Uni<String> clearShipment(String code) { ... }',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-blocking-emiton',
    world: 'resilience-client',
    term: '@Blocking & .emitOn(workerPool)',
    kind: 'Trampa Event Loop',
    pkg: 'io.smallrye.common.annotation.Blocking / io.smallrye.mutiny.infrastructure.Infrastructure',
    shortDesc: 'Saca el trabajo pesado de Hibernate ORM fuera del Event Loop de Vert.x',
    mnemonic: '🚚 El Event Loop es una patineta veloz: si subes la base de datos ahí se rompe. Pásala al camión (worker pool) con @Blocking o .emitOn(...).',
    code: 'return weatherClient.getWeatherStatus(city)\n  .emitOn(Infrastructure.getDefaultWorkerPool())\n  .onItem().transform(status -> saveToDb(park, status));',
    project: 'Sim1 / SmartParks'
  },

  // --- ESTACIÓN DEL TREN KAFKA (REACTIVE MESSAGING) ---
  {
    id: 'c-incoming-outgoing',
    world: 'kafka-messaging',
    term: '@Incoming + @Outgoing',
    kind: 'Reactive Messaging',
    pkg: 'org.eclipse.microprofile.reactive.messaging.{Incoming, Outgoing}',
    shortDesc: 'Recibe un mensaje de un canal, lo transforma y lo envía al siguiente canal',
    mnemonic: '🚂 Entra un vagón por la vía @Incoming, le pintamos una estrella y sale disparado por la vía @Outgoing.',
    code: '@Incoming("raw-alerts")\n@Outgoing("processed-alerts")\npublic String enrichAlert(String alert) {\n  return "PROCESSED:" + alert;\n}',
    project: 'Sim1 / Sim2'
  },
  {
    id: 'c-thermostat-null-filter',
    world: 'kafka-messaging',
    term: 'Patrón Termostato: @Incoming + @Outgoing + return null',
    kind: 'Reactive Messaging (Examen Real)',
    pkg: 'org.eclipse.microprofile.reactive.messaging.{Incoming, Outgoing}',
    shortDesc: 'Si el método ya hace return de un objeto en sus if/else, usa @Incoming + @Outgoing (NO Emitter). Retornar null descarta el evento. ¡Usa el nombre del CANAL, no del topic, para evitar has no downstream!',
    mnemonic: '🌡️ Si el termostato está normal, devuelve null y el vagón se evapora sin salir. Y ojo: pon el nombre del CANAL de application.properties, nunca el del topic Kafka, o explotará con "has no downstream".',
    code: '@ApplicationScoped\npublic class ThermostatProcessor {\n  @Incoming("temperature-readings")\n  @Outgoing("thermostat-alerts")\n  public Alert evaluate(TemperatureReading r) {\n    if (r.celsius >= 30) return new Alert(r.room, "COOLING_HIGH");\n    return null; // filtra sin emitir\n  }\n}',
    project: 'Refuerzo Termostato / DO378 Cap. 4'
  },
  {
    id: 'c-message-manual-ack',
    world: 'kafka-messaging',
    term: 'Message<T> + CompletionStage<Void> + message.ack()',
    kind: 'Reactive Messaging (Manual Ack)',
    pkg: 'org.eclipse.microprofile.reactive.messaging.Message',
    shortDesc: 'Al recibir Message<T> en @Incoming, el ack no es automático: debes retornar CompletionStage<Void> y cerrar con return message.ack()',
    mnemonic: '✍️ Si recibes el sobre cerrado (Message<T>), tienes que firmar el recibo a mano con return message.ack()!',
    code: '@Incoming("user-events")\npublic CompletionStage<Void> consume(Message<String> msg) {\n  Log.info(msg.getPayload());\n  return msg.ack();\n}',
    project: 'Refuerzo Termostato / DO378 Cap. 4'
  },
  {
    id: 'c-channel-emitter',
    world: 'kafka-messaging',
    term: '@Channel("...") Emitter<T>',
    kind: 'Reactive Messaging',
    pkg: 'org.eclipse.microprofile.reactive.messaging.{Channel, Emitter}',
    shortDesc: 'Envía mensajes de forma imperativa cuando tú decidas con emitter.send(...)',
    mnemonic: '📢 Es un megáfono conectado a una vía de tren: cuando pasa algo importante, gritas auditEmitter.send("CLOSED:Park")!',
    code: '@Inject @Channel("audit-events")\nEmitter<String> auditEmitter;\n// ...\nauditEmitter.send("CLOSED:" + parkName);',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-incoming-blocking-tx',
    world: 'kafka-messaging',
    term: '@Incoming + @Blocking + @Transactional',
    kind: 'Trampa Messaging + BD',
    pkg: 'SmallRye + JTA',
    shortDesc: 'El trío inseparable cuando un consumidor de mensajes modifica la BD con Panache',
    mnemonic: '🦸‍♂️ Los 3 Mosqueteros del Tren: @Incoming escucha, @Blocking trae el camión y @Transactional abre la bóveda de la BD.',
    code: '@Incoming("shipment-updates")\n@Blocking\n@Transactional\npublic void processShipmentUpdate(String msg) { ... }',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-inmemory-test',
    world: 'kafka-messaging',
    term: '%test.mp.messaging.*.connector=smallrye-in-memory',
    kind: 'Config Test Messaging',
    pkg: 'application.properties + @Inject @Any InMemoryConnector',
    shortDesc: 'Cambia Kafka por vías de juguete en memoria para tests súper rápidos',
    mnemonic: '🧸 En el examen no necesitas un tren gigante real para probar: apagas devservices y usas el trencito smallrye-in-memory.',
    code: '%test.quarkus.kafka.devservices.enabled=false\n%test.mp.messaging.incoming.raw-alerts.connector=smallrye-in-memory\n%test.mp.messaging.outgoing.processed-alerts.connector=smallrye-in-memory',
    project: 'Sim1 / Sim2 / SmartParks'
  },

  // --- HOSPITAL Y FARO MÁGICO (OBSERVABILIDAD) ---
  {
    id: 'c-liveness-readiness',
    world: 'observability',
    term: '@Liveness & @Readiness',
    kind: 'MicroProfile Health',
    pkg: 'org.eclipse.microprofile.health.{Liveness, Readiness, HealthCheck, HealthCheckResponse}',
    shortDesc: '/q/health/live dice si sigue vivo; /q/health/ready dice si la BD está lista',
    mnemonic: '💓 Liveness pregunta "¿Estás despierto?" (/q/health/live). Readiness pregunta "¿Ya tienes la mochila lista para trabajar?" (/q/health/ready).',
    code: '@ApplicationScoped @Readiness\npublic class LogisticsReadinessCheck implements HealthCheck {\n  @Transactional public HealthCheckResponse call() {\n    return HealthCheckResponse.named("Logistics DB Ready")\n      .up().withData("pendingUrgent", count).build();\n  }\n}',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-micrometer-counter-gauge',
    world: 'observability',
    term: 'MeterRegistry (counter & gauge en @PostConstruct)',
    kind: 'Micrometer Métricas',
    pkg: 'io.micrometer.core.instrument.MeterRegistry',
    shortDesc: 'counter("a.b") sale en Prometheus como a_b_total; gauge como a_b',
    mnemonic: '🔢 El contador es una alcancía que siempre suma (_total). El gauge es un termómetro que sube y baja y se registra en @PostConstruct.',
    code: 'registry.counter("inspections.count").increment();\n// En /q/metrics -> inspections_count_total\n@PostConstruct void initMeters() {\n  registry.gauge("customs.cleared.gauge", Tags.empty(), this, S::getTotal);\n}',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-counter-builder-tags',
    world: 'observability',
    term: 'Counter.builder(...).description(...).tags(...) vs Tags.of',
    kind: 'Micrometer (Examen Real)',
    pkg: 'io.micrometer.core.instrument.{Counter, Tags}',
    shortDesc: 'Counter.builder().description() crea el # HELP real en Prometheus. Tags.of() exige: Mayúscula, paquete io.micrometer..., solo Strings y número par.',
    mnemonic: '🏷️ Descripción real (# HELP) = Counter.builder().description().tags().register(registry). Para 2 tags con registry.counter: pasa 4 Strings seguidos o Tags.of("k1","v1","k2","v2") sin fallar en el import ni en el número par.',
    code: 'Counter.builder("thermostat.alerts.count")\n  .description("Total thermostat alerts fired")\n  .tags("room", room, "action", action)\n  .register(registry).increment();\n// O sin Tags.of:\nregistry.counter("my.count", "k1", "v1", "k2", "v2").increment();',
    project: 'Refuerzo Termostato / Examen Real'
  },
  {
    id: 'c-timed',
    world: 'observability',
    term: '@Timed("customs.clearance.timer")',
    kind: 'Micrometer Timer',
    pkg: 'io.micrometer.core.annotation.Timed',
    shortDesc: 'Mide cuánto tarda un método y lo expone como ..._seconds_count / _sum / _max',
    mnemonic: '⏱️ Es el cronómetro del entrenador: cambia puntos por guiones bajos y le agrega _seconds_count en /q/metrics.',
    code: '@Timed("customs.clearance.timer")\npublic Uni<String> clearShipment(String code) { ... }\n// En /q/metrics -> customs_clearance_timer_seconds_count',
    project: 'Sim2 (CustomsService.java)'
  },
  {
    id: 'c-withspan',
    world: 'observability',
    term: '@WithSpan & @SpanAttribute',
    kind: 'OpenTelemetry',
    pkg: 'io.opentelemetry.instrumentation.annotations.{WithSpan, SpanAttribute}',
    shortDesc: 'Crea un tramo de rastreo distribuido y pega etiquetas con los parámetros',
    mnemonic: '🐾 Deja huellas brillantes (@WithSpan) por donde pasa la petición y escribe el nombre del paquete en la huella (@SpanAttribute).',
    code: '@WithSpan("customs-clearance-span")\npublic Uni<String> clearShipment(\n  @SpanAttribute("tracking.code") String code) { ... }',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-otel-log-props',
    world: 'observability',
    term: 'quarkus.otel.service.name + %X{traceId}, %X{spanId}',
    kind: 'Config OpenTelemetry',
    pkg: 'application.properties',
    shortDesc: 'Nombra el servicio en OTel e imprime traceId y spanId (camelCase) en el log',
    mnemonic: '🔦 El faro de logs necesita mayúscula justa: traceId y spanId con "I" mayúscula dentro de %X{...}.',
    code: 'quarkus.otel.service.name=${OTEL_SERVICE_NAME:logistics-core}\nquarkus.log.console.format=%d{HH:mm:ss} %-5p traceId=%X{traceId}, spanId=%X{spanId} [%c{2.}] (%t) %s%e%n',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-openapi',
    world: 'observability',
    term: '@Operation + @APIResponse + info-title',
    kind: 'SmallRye OpenAPI',
    pkg: 'org.eclipse.microprofile.openapi.annotations.*',
    shortDesc: 'Documenta tus rutas y códigos HTTP en /q/openapi',
    mnemonic: '📖 Es el mapa turístico de tu API en /q/openapi. El título se configura con quarkus.smallrye-openapi.info-title.',
    code: '@Operation(summary = "Create shipment")\n@APIResponse(responseCode = "201", description = "Shipment created")\n// application.properties:\nquarkus.smallrye-openapi.info-title=EX378 Logistics Exam API',
    project: 'Sim1 / Sim2 / SmartParks'
  },

  // --- MOCHILA DE EXTENSIONES Y CONFIGS ---
  {
    id: 'c-configproperty',
    world: 'config-extensions',
    term: '@ConfigProperty(name="...", defaultValue="...")',
    kind: 'MicroProfile Config',
    pkg: 'org.eclipse.microprofile.config.inject.ConfigProperty',
    shortDesc: 'Inyecta propiedades de application.properties o variables de entorno',
    mnemonic: '🎒 Saca un valor de tu mochila de configuración; si no lo empacaste, usa el defaultValue de emergencia.',
    code: '@ConfigProperty(name = "logistics.max-weight", defaultValue = "500.0")\ndouble maxWeight;',
    project: 'Sim1 / Sim2'
  },
  {
    id: 'c-env-fallback',
    world: 'config-extensions',
    term: '${ENV_VAR:valor-defecto}',
    kind: 'Configuración Dinámica',
    pkg: 'application.properties',
    shortDesc: 'Lee una variable de entorno si existe, o cae en el valor tras los dos puntos',
    mnemonic: '🌦️ Si hay variable de entorno en la nube, úsala; si no (:), usa el valor seguro de respaldo.',
    code: 'exam.environment=${EXAM_ENV:dev}\nlogistics.region=${LOGISTICS_REGION:LATAM}',
    project: 'Sim1 / Sim2'
  },
  {
    id: 'c-quarkus-test',
    world: 'config-extensions',
    term: '@QuarkusTest + @TestMethodOrder + @Order',
    kind: 'Testing JUnit 5',
    pkg: 'io.quarkus.test.junit.QuarkusTest / org.junit.jupiter.api.*',
    shortDesc: 'Arranca Quarkus con Dev Services y corre las pruebas en orden exacto',
    mnemonic: '🧪 El laboratorio de pruebas: @QuarkusTest enciende el cohete y @Order(1), @Order(2)... marcan la cuenta regresiva.',
    code: '@QuarkusTest\n@TestMethodOrder(MethodOrderer.OrderAnnotation.class)\npublic class Exam2GraderTest {\n  @Test @Order(1) void testAuth() { ... }\n}',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-hibernate-props',
    world: 'config-extensions',
    term: 'database.generation & sql-load-script',
    kind: 'Config Hibernate ORM',
    pkg: 'application.properties',
    shortDesc: 'Recrea tablas al iniciar (drop-and-create) y carga datos de import.sql',
    mnemonic: '🧱 Limpia la mesa de Lego (drop-and-create) y arma las piezas iniciales desde import.sql.',
    code: 'quarkus.hibernate-orm.database.generation=drop-and-create\nquarkus.hibernate-orm.sql-load-script=import.sql',
    project: 'Sim1 / Sim2 / SmartParks'
  },
  {
    id: 'c-maven-extensions',
    world: 'config-extensions',
    term: 'Extensiones Estrella del pom.xml',
    kind: 'Maven / Quarkus 3.8',
    pkg: 'io.quarkus:*',
    shortDesc: 'Las 13 extensiones clave usadas en los 3 simulacros del examen EX378',
    mnemonic: '🧰 Sin la extensión en pom.xml, ¡la anotación ni existe! Memoriza: panache, smallrye-jwt (+ build), fault-tolerance, micrometer-registry-prometheus, opentelemetry.',
    code: 'quarkus-hibernate-orm-panache | quarkus-jdbc-postgresql\nquarkus-resteasy-reactive-jackson | quarkus-smallrye-openapi\nquarkus-smallrye-health | quarkus-smallrye-jwt & jwt-build\nquarkus-rest-client-reactive-jackson | quarkus-smallrye-fault-tolerance\nquarkus-smallrye-reactive-messaging-kafka\nquarkus-micrometer-registry-prometheus | quarkus-opentelemetry',
    project: 'Sim1 / Sim2 / SmartParks'
  }
];

// ============================================================================
// 2. ARMA EL CÓDIGO (Rompecabezas de Stickers reales de los 3 simulacros)
// ============================================================================
const BUILDER_PUZZLES = [
  {
    id: 'b-customs-service',
    world: 'resilience-client',
    title: 'Aduanas Súper Resiliente (Simulacro 2)',
    character: '⚡ CustomsService.java',
    story: '¡El servicio de aduanas falla a veces! Pega los 5 stickers mágicos para reintentar, poner reloj, paracaídas, cronómetro y huella OTel.',
    lines: [
      { slot: 0, indent: 0 },
      { slot: 1, indent: 0 },
      { slot: 2, indent: 0 },
      { slot: 3, indent: 0 },
      { slot: 4, indent: 0 },
      { text: 'public Uni<String> clearShipment(@SpanAttribute("tracking.code") String code) {' },
      { text: '    return customsClient.clear(code);' },
      { text: '}' }
    ],
    answers: [
      '@Retry(maxRetries = 2, delay = 100)',
      '@Timeout(500)',
      '@Fallback(fallbackMethod = "customsFallback")',
      '@Timed("customs.clearance.timer")',
      '@WithSpan("customs-clearance-span")'
    ],
    distractors: ['@Blocking', '@Counted("customs")'],
    explanation: '¡Bravo! Así proteges un REST Client en EX378: @Retry reintenta, @Timeout corta esperas, @Fallback salva el día, @Timed mide en Prometheus y @WithSpan crea el tramo en OpenTelemetry.'
  },
  {
    id: 'b-jwt-resource',
    world: 'jwt-security',
    title: 'Guardia de la Fortaleza (Simulacro 2)',
    character: '🛡️ ShipmentResource.java',
    story: 'Este recurso usa JsonWebToken y cierra todo por defecto. ¡Coloca los 4 stickers para que solo entren los usuarios correctos!',
    lines: [
      { text: '@Path("/shipments")' },
      { slot: 0, indent: 0 },
      { slot: 1, indent: 0 },
      { text: 'public class ShipmentResource {' },
      { text: '    @Inject JsonWebToken jwt;' },
      { text: '' },
      { text: '    @GET @Path("/me")' },
      { slot: 2, indent: 4 },
      { text: '    public Map<String, Object> me(', inlineSlot: 3, suffix: ' SecurityContext ctx) {' },
      { text: '        return Map.of("user", ctx.getUserPrincipal().getName());' },
      { text: '    }' },
      { text: '}' }
    ],
    answers: [
      '@RequestScoped',
      '@DenyAll',
      '@RolesAllowed({"Dispatcher", "Supervisor"})',
      '@Context'
    ],
    distractors: ['@ApplicationScoped', '@PermitAll'],
    explanation: '¡Genial! Siempre usa @RequestScoped cuando inyectas JsonWebToken, @DenyAll arriba para cerrar por defecto, @RolesAllowed para dar paso a roles y @Context para inyectar SecurityContext.'
  },
  {
    id: 'b-kafka-consumer',
    world: 'kafka-messaging',
    title: 'El Tren que Actualiza la Base de Datos (Simulacro 1)',
    character: '🚂 AlertProcessor.java',
    story: 'Cuando llega un mensaje de cierre de parque, actualizamos Panache y avisamos por otro canal. ¡Pega los 4 stickers!',
    lines: [
      { text: '@ApplicationScoped' },
      { text: 'public class AlertProcessor {' },
      { text: '    @Inject ', inlineSlot: 0, suffix: ' Emitter<String> auditEmitter;' },
      { text: '' },
      { slot: 1, indent: 4 },
      { slot: 2, indent: 4 },
      { slot: 3, indent: 4 },
      { text: '    public void handleClosure(String parkName) {' },
      { text: '        Park park = Park.find("name", parkName).firstResult();' },
      { text: '        park.status = "CLOSED";' },
      { text: '        auditEmitter.send("CLOSED:" + parkName);' },
      { text: '    }' },
      { text: '}' }
    ],
    answers: [
      '@Channel("audit-events")',
      '@Incoming("park-closures")',
      '@Transactional',
      '@Blocking'
    ],
    distractors: ['@Outgoing("audit-events")', '@Readiness'],
    explanation: '¡Excelente! Para enviar manualmente usas @Channel + Emitter, y el consumidor que toca Panache SIEMPRE lleva el trío @Incoming + @Transactional + @Blocking.'
  },
  {
    id: 'b-health-ready',
    world: 'observability',
    title: 'Chequeo Médico de la BD (Simulacro 2)',
    character: '🩺 LogisticsReadinessCheck.java',
    story: 'Construye el Readiness HealthCheck que cuenta envíos urgentes en la base de datos y responde en /q/health/ready.',
    lines: [
      { slot: 0, indent: 0 },
      { slot: 1, indent: 0 },
      { text: 'public class LogisticsReadinessCheck implements HealthCheck {' },
      { text: '    @Override' },
      { slot: 2, indent: 4 },
      { text: '    public HealthCheckResponse call() {' },
      { text: '        return HealthCheckResponse.named("Logistics DB Ready")' },
      { text: '            .up().withData("pendingUrgent", Shipment.countUrgentPending()).build();' },
      { text: '    }' },
      { text: '}' }
    ],
    answers: [
      '@ApplicationScoped',
      '@Readiness',
      '@Transactional'
    ],
    distractors: ['@Liveness', '@Blocking', '@RequestScoped'],
    explanation: '¡Perfecto! Un HealthCheck de BD usa @ApplicationScoped + @Readiness + @Transactional. Recuerda: NO necesita @Blocking porque HealthCheck.call() ya corre en un worker thread.'
  },
  {
    id: 'b-rest-client-config',
    world: 'config-extensions',
    title: 'Propiedades Secretas del Examen (application.properties)',
    character: '🎒 application.properties',
    story: 'Completa las 4 llaves exactas de configuración que más caen en el examen EX378.',
    lines: [
      { inlineSlot: 0, suffix: '=privateKey.pem' },
      { inlineSlot: 1, suffix: '=publicKey.pem' },
      { inlineSlot: 2, suffix: '=http://localhost:8081/mock-weather' },
      { inlineSlot: 3, suffix: '=smallrye-in-memory' }
    ],
    answers: [
      'smallrye.jwt.sign.key.location',
      'mp.jwt.verify.publickey.location',
      'quarkus.rest-client.weather-api.url',
      '%test.mp.messaging.incoming.raw-alerts.connector'
    ],
    distractors: [
      'mp.jwt.sign.key.location',
      'quarkus.openapi.title'
    ],
    explanation: '¡Crack total! Firmar JWT empieza con smallrye.jwt.sign.*, verificar con mp.jwt.verify.*, el cliente REST con quarkus.rest-client.<configKey>.url y el conector de test con %test.mp.messaging.*.'
  },
  {
    id: 'b-entity-region',
    world: 'rest-panache',
    title: 'El Castillo sin Bucles Infinitos (Simulacro 1)',
    character: '🏰 Region.java',
    story: 'Region tiene muchos Park. Coloca los 3 stickers para que JPA lo guarde bien y Jackson no explote en un bucle infinito.',
    lines: [
      { slot: 0, indent: 0 },
      { text: 'public class Region extends PanacheEntity {' },
      { text: '    public String name;' },
      { slot: 1, indent: 4 },
      { slot: 2, indent: 4 },
      { text: '    public List<Park> parks;' },
      { text: '}' }
    ],
    answers: [
      '@Entity',
      '@OneToMany(mappedBy = "region")',
      '@JsonIgnore'
    ],
    distractors: ['@ManyToOne', '@Transactional'],
    explanation: '¡Atrapaste el truco! @Entity marca la tabla, @OneToMany(mappedBy = "region") conecta la lista y @JsonIgnore frena la recursión infinita al devolver JSON.'
  }
];

// ============================================================================
// 3. ¡ATRAPA AL BICHO TRAMPA! (Escenarios con bugs reales del examen EX378)
// ============================================================================
const BUG_HUNT_CASES = [
  {
    id: 'bug-1',
    world: 'jwt-security',
    title: 'El Bicho del Pasaporte Compartido',
    scenario: 'ParkResource inyecta JsonWebToken, pero al correr las pruebas con distintos usuarios falla o mezcla tokens.',
    buggyCode: '@Path("/parks")\n@ApplicationScoped\npublic class ParkResource {\n    @Inject JsonWebToken jwt;\n}',
    options: [
      { text: 'Cambiar @ApplicationScoped por @RequestScoped', correct: true },
      { text: 'Agregar @Transactional arriba de JsonWebToken', correct: false },
      { text: 'Cambiar @Inject por @RestClient', correct: false }
    ],
    explanation: '¡Bicho aplastado! JsonWebToken cambia en cada petición HTTP, así que el recurso DEBE ser @RequestScoped.'
  },
  {
    id: 'bug-2',
    world: 'jwt-security',
    title: 'El Bicho de la Llave Privada Perdida',
    scenario: 'AuthResource llama a Jwt.issuer(...).sign() y lanza error diciendo que no encuentra la clave de firma.',
    buggyCode: 'mp.jwt.verify.issuer=https://exam.redhat.com/issuer\nmp.jwt.verify.publickey.location=publicKey.pem\nmp.jwt.sign.key.location=privateKey.pem',
    options: [
      { text: 'Cambiar mp.jwt.sign.key.location por smallrye.jwt.sign.key.location', correct: true },
      { text: 'Cambiar privateKey.pem por publicKey.pem', correct: false },
      { text: 'Agregar el prefijo %test. a todas las líneas', correct: false }
    ],
    explanation: '¡Ojo de águila! La propiedad para firmar NO empieza por mp.jwt, empieza por smallrye.jwt.sign.key.location.'
  },
  {
    id: 'bug-3',
    world: 'rest-panache',
    title: 'El Bicho del Boleto Repetido (Duplicate Key)',
    scenario: 'import.sql inserta 3 parques con IDs 1, 2 y 3. Al hacer POST /parks para crear uno nuevo, PostgreSQL lanza error de clave primaria duplicada.',
    buggyCode: 'INSERT INTO Park(id, name) VALUES (1, \'Yellowstone\');\nINSERT INTO Park(id, name) VALUES (2, \'Yosemite\');\n-- ¡Falta algo aquí!',
    options: [
      { text: 'Agregar ALTER SEQUENCE Park_SEQ RESTART WITH 10; al final de import.sql', correct: true },
      { text: 'Borrar @Entity de Park.java', correct: false },
      { text: 'Poner @JsonIgnore en el campo id', correct: false }
    ],
    explanation: '¡Súper! PanacheEntity usa una secuencia que empieza en 1. Si insertas IDs a mano en import.sql, debes reiniciar la secuencia con ALTER SEQUENCE ... RESTART WITH 10.'
  },
  {
    id: 'bug-4',
    world: 'resilience-client',
    title: 'El Bicho del Paracaídas Roto',
    scenario: 'CustomsService tiene @Fallback(fallbackMethod = "customsFallback"), pero Quarkus falla al arrancar con FallbackDefinitionException.',
    buggyCode: '@Timeout(500)\n@Fallback(fallbackMethod = "customsFallback")\npublic Uni<String> clearShipment(String code) { ... }\n\npublic String customsFallback(String code) {\n    return code + ":MANUAL_REVIEW";\n}',
    options: [
      { text: 'El método customsFallback debe devolver Uni<String> (misma firma y retorno)', correct: true },
      { text: 'Falta poner @GET encima de customsFallback', correct: false },
      { text: 'Hay que cambiar @Timeout(500) a @Timeout(5000)', correct: false }
    ],
    explanation: '¡Exacto! El método de @Fallback debe tener EXACTAMENTE los mismos parámetros y el mismo tipo de retorno: Uni<String>.'
  },
  {
    id: 'bug-5',
    world: 'resilience-client',
    title: 'El Bicho de la Patineta Atascada (Event Loop)',
    scenario: 'ParkResource.inspect devuelve Uni<Park> tras llamar a WeatherClient y luego guarda el estado en Panache, pero lanza "You have attempted to perform a blocking operation on an IO thread".',
    buggyCode: 'return weatherClient.getWeatherStatus(city)\n    .onItem().transform(status -> {\n        park.status = status;\n        park.persist();\n        return park;\n    });',
    options: [
      { text: 'Agregar .emitOn(Infrastructure.getDefaultWorkerPool()) antes de .onItem() y @Blocking + @Transactional', correct: true },
      { text: 'Quitar @RegisterRestClient de WeatherClient', correct: false },
      { text: 'Cambiar Uni<Park> por Emitter<Park>', correct: false }
    ],
    explanation: '¡Piloto experto! Hibernate ORM es bloqueante y nunca puede correr en el Event Loop de Vert.x. Usa .emitOn(Infrastructure.getDefaultWorkerPool()) y @Blocking.'
  },
  {
    id: 'bug-6',
    world: 'kafka-messaging',
    title: 'El Bicho del Tren sin Transacción',
    scenario: 'El consumidor @Incoming("shipment-updates") actualiza shipment.status = "DELIVERED" en Panache, pero falla en runtime por hilo bloqueante y falta de transacción.',
    buggyCode: '@Incoming("shipment-updates")\npublic void processShipmentUpdate(String msg) {\n    Shipment s = Shipment.find("trackingCode", msg).firstResult();\n    s.status = "DELIVERED";\n}',
    options: [
      { text: 'Agregar @Blocking y @Transactional al método @Incoming', correct: true },
      { text: 'Agregar @Outgoing("shipment-updates")', correct: false },
      { text: 'Cambiar @ApplicationScoped por @RequestScoped', correct: false }
    ],
    explanation: '¡Aplastado! Todo consumidor @Incoming que lee o escribe con Panache clásico necesita @Blocking + @Transactional.'
  },
  {
    id: 'bug-7',
    world: 'observability',
    title: 'El Bicho del Nombre de Prometheus',
    scenario: 'El código incrementa registry.counter("inspections.count").increment(), pero el test que busca "inspections.count" en /q/metrics falla.',
    buggyCode: 'registry.counter("inspections.count").increment();\n// Test busca: body.contains("inspections.count") -> FALSE!',
    options: [
      { text: 'En Prometheus los puntos pasan a "_" y los counters terminan en "_total": inspections_count_total', correct: true },
      { text: 'Los counters solo aparecen en /q/health/metrics', correct: false },
      { text: 'Hay que usar @Liveness para activar Micrometer', correct: false }
    ],
    explanation: '¡Regla de oro de Prometheus! Punto -> guión bajo, Counter -> + "_total", Timer -> + "_seconds_count".'
  },
  {
    id: 'bug-8',
    world: 'jwt-security',
    title: 'El Bicho del Claim Anidado (ClassCastException)',
    scenario: 'El token se creó con .claim("permissions", Map.of("canApprove", true)), pero al leerlo en el recurso falla al hacer cast a Map.',
    buggyCode: 'Map<String, Object> perms = jwt.getClaim("permissions");\nboolean ok = (Boolean) perms.get("canApprove");',
    options: [
      { text: 'Leerlo como jakarta.json.JsonObject y usar perms.getBoolean("canApprove")', correct: true },
      { text: 'Leerlo con @ConfigProperty("permissions")', correct: false },
      { text: 'Usar ctx.isUserInRole("canApprove")', correct: false }
    ],
    explanation: '¡Bicho atrapado! SmallRye JWT devuelve los objetos JSON anidados como jakarta.json.JsonObject.'
  },
  {
    id: 'bug-9',
    world: 'resilience-client',
    title: 'El Bicho del Puerto Fantasma en Tests',
    scenario: 'MockWeatherEndpoint corre dentro de @QuarkusTest, pero WeatherClient devuelve Connection Refused al apuntar a localhost:8080.',
    buggyCode: 'quarkus.rest-client.weather-api.url=http://localhost:8080/mock-weather',
    options: [
      { text: 'Cambiar el puerto por defecto en pruebas a 8081: http://${WEATHER_HOST:localhost}:${WEATHER_PORT:8081}/mock-weather', correct: true },
      { text: 'Cambiar http por kafka://', correct: false },
      { text: 'Borrar configKey del @RegisterRestClient', correct: false }
    ],
    explanation: '¡Clásico de Quarkus! En modo test (@QuarkusTest), el servidor HTTP escucha en el puerto 8081, no en el 8080.'
  },
  {
    id: 'bug-10',
    world: 'observability',
    title: 'El Bicho de las Mayúsculas en el Log OTel',
    scenario: 'El formato de consola fue configurado pero traceId y spanId siempre salen vacíos en el log.',
    buggyCode: 'quarkus.log.console.format=%d{HH:mm:ss} %-5p traceId=%X{traceid}, spanId=%X{spanid} %s%n',
    options: [
      { text: 'Respetar camelCase exacto en MDC: %X{traceId} y %X{spanId}', correct: true },
      { text: 'Usar @WithSpan en application.properties', correct: false },
      { text: 'Cambiar %X por %Z', correct: false }
    ],
    explanation: '¡Faro reparado! Las llaves MDC de OpenTelemetry en Quarkus son estrictamente camelCase: %X{traceId} y %X{spanId}.'
  }
];

// ============================================================================
// 4. CARRERA RELÁMPAGO (Quiz de velocidad con 24 preguntas de los 3 simulacros)
// ============================================================================
const QUIZ_QUESTIONS = [
  {
    world: 'rest-panache',
    q: '¿Qué anotación evita un bucle infinito (StackOverflowError) al serializar a JSON un @OneToMany bidireccional?',
    options: ['@JsonIgnore', '@Transactional', '@Blocking', '@DefaultValue'],
    answer: 0,
    tip: '@JsonIgnore en el lado @OneToMany corta la referencia circular en Jackson.'
  },
  {
    world: 'rest-panache',
    q: 'En Panache Active Record, ¿cómo ordenas descendente por "weight" en Shipment.find(...)?',
    options: ['Sort.by("weight").descending()', 'Order.desc("weight")', 'Page.desc("weight")', '@Order("weight")'],
    answer: 0,
    tip: 'io.quarkus.panache.common.Sort.by("weight").descending().'
  },
  {
    world: 'rest-panache',
    q: '¿Qué anotación es OBLIGATORIA en un método REST que ejecuta park.persist()?',
    options: ['@Transactional', '@ApplicationScoped', '@PermitAll', '@WithSpan'],
    answer: 0,
    tip: 'Sin @Transactional, Hibernate lanza TransactionRequiredException.'
  },
  {
    world: 'rest-panache',
    q: '¿Cómo paginas una consulta Panache usando página 0 y tamaño 2?',
    options: ['.page(Page.of(0, 2)).list()', '.limit(0, 2).all()', '.slice(0, 2)', '.chunk(Page.create(0, 2))'],
    answer: 0,
    tip: 'Shipment.find(...).page(Page.of(pageIndex, pageSize)).list().'
  },
  {
    world: 'jwt-security',
    q: '¿Qué código HTTP devuelve Quarkus cuando un endpoint con @RolesAllowed("Supervisor") recibe un JWT válido pero con rol "Dispatcher"?',
    options: ['403 Forbidden', '401 Unauthorized', '404 Not Found', '500 Internal Server Error'],
    answer: 0,
    tip: 'Sin token o token inválido = 401. Token válido pero sin permiso/rol = 403.'
  },
  {
    world: 'jwt-security',
    q: '¿Qué código HTTP devuelve Quarkus cuando llamas a un endpoint con @RolesAllowed sin enviar el header Authorization?',
    options: ['401 Unauthorized', '403 Forbidden', '400 Bad Request', '204 No Content'],
    answer: 0,
    tip: 'Sin autenticación siempre es 401 Unauthorized.'
  },
  {
    world: 'jwt-security',
    q: '¿Cuál es la propiedad EXACTA para configurar la llave privada que firma los tokens con Jwt.issuer(...).sign()?',
    options: ['smallrye.jwt.sign.key.location', 'mp.jwt.sign.key.location', 'quarkus.jwt.private.key', 'mp.jwt.verify.privatekey.location'],
    answer: 0,
    tip: 'Verificar = mp.jwt.verify.*; Firmar = smallrye.jwt.sign.key.location.'
  },
  {
    world: 'jwt-security',
    q: 'Si pones @DenyAll a nivel de clase en ShipmentResource, ¿qué anotación abre un método GET para acceso público?',
    options: ['@PermitAll', '@AllowAll', '@Public', '@OpenAccess'],
    answer: 0,
    tip: '@PermitAll sobrescribe @DenyAll para permitir acceso sin autenticación.'
  },
  {
    world: 'jwt-security',
    q: '¿Qué anotación CDI necesita un recurso JAX-RS cuando inyecta JsonWebToken?',
    options: ['@RequestScoped', '@ApplicationScoped', '@Singleton', '@Dependent'],
    answer: 0,
    tip: 'JsonWebToken es por petición; el recurso debe ser @RequestScoped.'
  },
  {
    world: 'resilience-client',
    q: 'Para inyectar una interfaz marcada con @RegisterRestClient(configKey = "weather-api"), ¿qué par de anotaciones usas?',
    options: ['@Inject @RestClient', '@Inject @Channel', '@Inject @ConfigProperty', '@Context @RestClient'],
    answer: 0,
    tip: '@RestClient es el calificador CDI de MicroProfile REST Client.'
  },
  {
    world: 'resilience-client',
    q: 'Si tu REST Client tiene configKey = "customs-api", ¿qué propiedad define su URL base?',
    options: ['quarkus.rest-client.customs-api.url', 'mp.rest.customs-api.url', 'quarkus.http.client.customs-api', 'rest.client.url.customs-api'],
    answer: 0,
    tip: 'El formato exacto es quarkus.rest-client.<configKey>.url.'
  },
  {
    world: 'resilience-client',
    q: '¿Qué método de Mutiny mueve la continuación de un Uni<T> fuera del Event Loop hacia un hilo worker para poder usar Panache?',
    options: ['.emitOn(Infrastructure.getDefaultWorkerPool())', '.runOn(Thread.worker())', '.blockingOn(EventLoop.pool())', '.switchTo(Panache.pool())'],
    answer: 0,
    tip: '.emitOn(Infrastructure.getDefaultWorkerPool()) evita bloquear el Event Loop de Vert.x.'
  },
  {
    world: 'resilience-client',
    q: 'Con @Retry(maxRetries = 2, delay = 100), ¿cuántos intentos TOTALES ocurren como máximo antes de caer al @Fallback?',
    options: ['3 intentos (1 inicial + 2 reintentos)', '2 intentos en total', '100 intentos', '4 intentos'],
    answer: 0,
    tip: '1 intento original + maxRetries (2) = 3 intentos en total.'
  },
  {
    world: 'kafka-messaging',
    q: '¿Qué par de anotaciones usas en un mismo método para leer un mensaje, transformarlo y enviarlo a otro canal?',
    options: ['@Incoming + @Outgoing', '@Channel + @Incoming', '@Emitter + @Outgoing', '@RestClient + @Outgoing'],
    answer: 0,
    tip: '@Incoming consume el canal de entrada y @Outgoing publica el valor retornado.'
  },
  {
    world: 'kafka-messaging',
    q: 'En un @QuarkusTest con InMemoryConnector, ¿qué dos anotaciones llevan el campo connector?',
    options: ['@Inject @Any', '@Inject @Channel', '@Inject @RestClient', '@Context @Any'],
    answer: 0,
    tip: '@Inject @Any InMemoryConnector connector; es el patrón estándar de pruebas.'
  },
  {
    world: 'kafka-messaging',
    q: '¿Qué propiedad desactiva Kafka Dev Services únicamente cuando corres pruebas?',
    options: ['%test.quarkus.kafka.devservices.enabled=false', 'quarkus.kafka.test.off=true', '%dev.quarkus.kafka.enabled=false', '%test.mp.messaging.kafka.off=true'],
    answer: 0,
    tip: 'El perfil %test. solo aplica durante mvn test.'
  },
  {
    world: 'observability',
    q: '¿En qué URL expone Quarkus la sonda de Readiness (@Readiness)?',
    options: ['/q/health/ready', '/q/ready', '/health/readiness', '/q/metrics/ready'],
    answer: 0,
    tip: 'Liveness está en /q/health/live y Readiness en /q/health/ready.'
  },
  {
    world: 'observability',
    q: 'Si anotas un método con @Timed("customs.clearance.timer"), ¿cómo aparece el conteo en /q/metrics?',
    options: ['customs_clearance_timer_seconds_count', 'customs.clearance.timer.total', 'customs_clearance_timer_total', 'timer_customs_clearance'],
    answer: 0,
    tip: 'Micrometer + Prometheus convierte @Timed en _seconds_count, _seconds_sum y _seconds_max.'
  },
  {
    world: 'observability',
    q: '¿En qué método del ciclo de vida CDI es ideal registrar un Gauge de Micrometer con registry.gauge(...)?',
    options: ['@PostConstruct', '@PreDestroy', '@Transactional', '@QuarkusTest'],
    answer: 0,
    tip: '@PostConstruct se ejecuta una sola vez justo después de inyectar MeterRegistry.'
  },
  {
    world: 'observability',
    q: '¿Qué anotación de OpenTelemetry adjunta el valor de un parámetro del método como atributo del span?',
    options: ['@SpanAttribute("tracking.code")', '@WithSpan("tracking.code")', '@Timed("tracking.code")', '@ConfigProperty(name="tracking.code")'],
    answer: 0,
    tip: '@WithSpan va en el método y @SpanAttribute va en el parámetro.'
  },
  {
    world: 'observability',
    q: '¿Qué propiedad configura el título de tu API en /q/openapi?',
    options: ['quarkus.smallrye-openapi.info-title', 'mp.openapi.title', 'quarkus.openapi.name', 'smallrye.openapi.app-title'],
    answer: 0,
    tip: 'quarkus.smallrye-openapi.info-title y quarkus.smallrye-openapi.info-version.'
  },
  {
    world: 'config-extensions',
    q: '¿Qué extensión de Maven necesitas ADEMÁS de quarkus-smallrye-jwt para poder crear y firmar tokens con Jwt.issuer(...).sign()?',
    options: ['quarkus-smallrye-jwt-build', 'quarkus-smallrye-jwt-sign', 'quarkus-jwt-generator', 'quarkus-security-jpa'],
    answer: 0,
    tip: 'quarkus-smallrye-jwt verifica tokens; quarkus-smallrye-jwt-build los crea y firma.'
  },
  {
    world: 'config-extensions',
    q: '¿Cómo lees la variable de entorno MAX_WEIGHT con valor de respaldo 500.0 en application.properties?',
    options: ['logistics.max-weight=${MAX_WEIGHT:500.0}', 'logistics.max-weight=$ENV(MAX_WEIGHT, 500.0)', 'logistics.max-weight=#{MAX_WEIGHT ?? 500.0}', 'logistics.max-weight=@MAX_WEIGHT:500.0'],
    answer: 0,
    tip: 'MicroProfile Config resuelve automáticamente ${ENV_VAR:default}.'
  },
  {
    world: 'config-extensions',
    q: '¿Qué extensión expone las métricas de Micrometer en formato Prometheus en /q/metrics?',
    options: ['quarkus-micrometer-registry-prometheus', 'quarkus-prometheus-metrics', 'quarkus-smallrye-metrics', 'quarkus-opentelemetry-metrics'],
    answer: 0,
    tip: 'quarkus-micrometer-registry-prometheus.'
  }
];

// ============================================================================
// 5. ÁLBUM DE STICKERS DESBLOQUEABLES (Recompensas infantiles)
// ============================================================================
const STICKERS = [
  { id: 's-first-step', name: 'Explorador Novato', emoji: '🧭', desc: 'Gana tus primeros 30 XP en Quarkilandia', reqXp: 30 },
  { id: 's-memory', name: 'Memoria de Elefante', emoji: '🐘', desc: 'Completa una partida de Parejas Mágicas', reqAction: 'memory_win' },
  { id: 's-builder', name: 'Arquitecto de Stickers', emoji: '🧩', desc: 'Arma un código completo en Arma el Código', reqAction: 'builder_win' },
  { id: 's-bughunter', name: 'Cazador de Bichos', emoji: '🐞', desc: 'Aplasta 3 bichos trampa en Atrapa al Bicho', reqAction: 'bugs_3' },
  { id: 's-rocket', name: 'Piloto Supersónico', emoji: '🚀', desc: 'Logra una racha de 5 aciertos en Carrera Relámpago', reqAction: 'streak_5' },
  { id: 's-panache', name: 'Domador de Panache', emoji: '🏰', desc: 'Domina 4 tarjetas del Castillo REST & Panache', reqWorld: 'rest-panache', reqCount: 4 },
  { id: 's-jwt', name: 'Guardián del JWT', emoji: '🛡️', desc: 'Domina 4 tarjetas de la Fortaleza Secreta JWT', reqWorld: 'jwt-security', reqCount: 4 },
  { id: 's-kafka', name: 'Maquinista de Kafka', emoji: '🚂', desc: 'Domina 3 tarjetas de la Estación del Tren Kafka', reqWorld: 'kafka-messaging', reqCount: 3 },
  { id: 's-doctor', name: 'Doctor Observabilidad', emoji: '🩺', desc: 'Domina 4 tarjetas del Hospital y Faro Mágico', reqWorld: 'observability', reqCount: 4 },
  { id: 's-master', name: 'Leyenda EX378', emoji: '👑', desc: 'Alcanza 300 XP totales en Quarkilandia', reqXp: 300 }
];

// ============================================================================
// 6. RADIO QUARKILANDIA — PODCAST EX378 (Dos voces: Sofía y Mateo)
// ============================================================================
const PODCAST_EPISODE = {
  title: 'Episodio 1: Sobrevive al Examen EX378 sin Morir en el Event Loop',
  hosts: 'Sofía & Mateo (Gemini 3.8 Multi-Speaker)',
  durationLabel: '10:13',
  audioSrc: 'podcast-quarkilandia-ex378.mp3',
  downloadName: 'Radio-Quarkilandia-EX378.mp3',
  videoSrc: 'radio-quarkilandia-ex378.mp4',
  videoDownloadName: 'Radio-Quarkilandia-EX378.mp4',
  chapters: [
    { title: 'Intro — Bienvenida a Radio Quarkilandia', emoji: '🎢', startSec: 2, label: '0:02' },
    { title: '1. Castillo REST y Panache (y las 3 trampas SQL/JSON)', emoji: '🏰', startSec: 38, label: '0:38' },
    { title: '2. Fortaleza Secreta JWT (@RequestScoped, 401 vs 403, JsonObject)', emoji: '🛡️', startSec: 166, label: '2:46' },
    { title: '3. Puente de los Rayos (REST Client 8081, Retry/Fallback y Event Loop)', emoji: '⚡', startSec: 289, label: '4:49' },
    { title: '4. Estación del Tren Kafka (3 Mosqueteros e InMemoryConnector)', emoji: '🚂', startSec: 379, label: '6:19' },
    { title: '5. Hospital y Faro Mágico (Health, Prometheus, OTel y OpenAPI)', emoji: '🩺', startSec: 446, label: '7:26' },
    { title: '6. Mochila de Extensiones y Cierre Rápido', emoji: '🎒', startSec: 552, label: '9:12' }
  ]
};

