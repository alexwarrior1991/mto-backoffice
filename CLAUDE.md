# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Proyecto

`mto-backoffice`: backoffice web del dominio `MTO` (infraestructura ferroviaria de catenaria).
Aplicación **Spring Boot 4.2 / Java 25 + Vaadin Flow 25** que consume las APIs del dominio a través
de `mto-gateway` con el token de la persona, servidor a servidor. Es un **cliente**: sin base de
datos, sin broker, sin lógica de negocio. Lo que una pantalla necesita y la API no da bien se
arregla en el servicio (`mto-configuration`, `mto-users`, `mto-stock`, `mto-maintenance`, `mto-notification`,
`mto-resources` o `mto-production`), no aquí. `README.md` es la referencia funcional y
operativa; `keycloak/README.md`, la del cliente OIDC en el realm.

⚠️ **Convive con `mto-frontend`**, la SPA en React del dominio: las dos aplicaciones se usan
indistintamente, con las mismas pantallas, las mismas rutas y las mismas reglas, y entran por el
mismo SSO. Se mantienen a la par: un cambio de comportamiento en una (una regla, un fallo arreglado,
una llamada distinta, lo que se ofrece, cómo se dice un error) se lleva a la otra en el mismo
cambio; los textos no tienen que coincidir (aquí siguen sin tildes). «Abrir en mto-frontend», en la
barra, lleva a la misma pantalla allí, y la SPA tiene el enlace de vuelta.

⚠️ `mto-configuration`, `mto-stock`, `mto-maintenance`, `mto-users`, `mto-notification`, `mto-resources` y `mto-gateway` son **repos
hermanos independientes**. La infraestructura local (Keycloak, el gateway, los servicios) la levanta
`mto-platform`, cuyo `keycloak/apply-partials.sh` aplica `keycloak/mto-backoffice-partial-import.json`
y `keycloak/mto-backoffice-dev.json` de este repositorio. `compose.yaml` aquí trae **solo la aplicación**.

⚠️ Solo Vaadin **core** (Apache 2.0). Charts, Maps, Dashboard, CRUD, GridPro y TestBench son de pago
y no entran; `MtoBackofficeApplicationTests` falla si aparecen en el classpath. Nada de React/Hilla
ni de offline.

## Comandos

```bash
./mvnw compile
./mvnw test                                        # todo en JVM: ni Docker, ni Keycloak, ni gateway
./mvnw test -Dtest=ClientLayerTest                 # una clase
./mvnw test -Dtest='ViewLayerTest#theCatalogueOfTheRouteIsListedAndTheFilterIsLocal'
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev   # http://localhost:8085, abre el navegador
./mvnw -B verify                                   # incluye el build de producción del frontend
../mto-platform/scripts/e2e.sh                     # el e2e de mto-frontend contra la plataforma entera, como el job e2e
```

Entorno local: `cd ../mto-platform && docker compose --profile all up -d && ./keycloak/apply-partials.sh`
(con `127.0.0.1 auth.mto.local otel.mto.local` en `/etc/hosts`; levanta también `mto-frontend`, en el 4200). Perfiles `dev`, `test`, `prod`.
Hilos virtuales activos (`SPRING_THREADS_VIRTUAL_ENABLED`): Tomcat, las tareas de Vaadin (el executor de
tareas de Spring) y cada pasada de `SharedPolling`; con `false`, todo vuelve a hilos de plataforma.
Puerto **8085** (`dev`); el contenedor escucha en 8080 y se publica en 8085. Usuarios de desarrollo:
`config.responsable` (todo), `config.lector` (solo lectura), contraseña `local`.

Vaadin 25: `mvn package`/`verify` **es** el build de producción (`build-frontend` va ligado a
`prepare-package` y `vaadin-dev` es `optional`); no hay perfil `production`. El plugin usa un Node
global compatible o descarga el suyo en `~/.vaadin`. Lo que genera (`src/main/frontend/generated`,
`package.json`, `vite.generated.ts`...) está en `.gitignore`.

## Arquitectura

Paquetes bajo `com.alejandro.mtobackoffice`:

- `configuration/security` — `SecurityConfiguration` (cadena con `VaadinSecurityConfigurer` y
  `oauth2LoginPage("/oauth2/authorization/keycloak")`; sondas de salud abiertas),
  `KeycloakClientRegistrations` (el registro OIDC **construido a mano** desde `app.keycloak.*`),
  `BackofficeOidcUserService` (los roles se leen del **access token**), `AccessTokenReader` (verifica un
  access token y dice lo que concede, `AccessTokenGrants`: lo usan el login y cada renovación),
  `LiveAuthorities` (lo que concede el último token de cada persona, y `sync()`, que pone al día la
  sesión del hilo), `LiveAuthoritiesFilter` (ese `sync()` al empezar cada petición),
  `RefreshedTokenHandler` (lo que hace el manager al renovar: guardar el cliente y avisar), `KeycloakRoleMapper`
  (claims → `ROLE_*` para los clientes de `app.keycloak.roles-client-ids`, más el sinónimo
  `ROLE_CLIENT_<CLIENTE>_*`), `BackofficeUser` (el usuario con las audiencias del access token, las del último),
  `CurrentPrincipal` (nombre del principal desde cualquier hilo, y el `sub` de la sesión: `subject()`), `PrincipalSessionRecorder`,
  `SecurityRoles`, `UserRoles`, `StockRoles`, `MaintenanceRoles`, `NotificationRoles`,
  `ResourcesRoles` y `ProductionRoles` (los permisos de `mto-configuration-api`, `mto-users-api`, `mto-stock-api`,
  `mto-maintenance-api`, `mto-notification-api`, `mto-resources-api` y `mto-production-api`), `SecurityAuthorityPrefixes`,
  `JwtClaimNames`, `KeycloakProperties`, `KeycloakHttpProperties` (`app.keycloak.http.*`, los plazos de las
  llamadas a Keycloak, las mismas properties que los servicios) y `KeycloakHttpClients` (el endpoint de token
  y el JWK Set con esos plazos: el proveedor de `refresh_token`, el cliente que canjea el código del login y
  la fábrica del decodificador del ID token).
- `configuration/client` — `GatewayClientConfiguration` (un `RestClient` hacia el gateway con tres
  interceptores, `BearerTokenInterceptor`, `CorrelationIdInterceptor` y `TransportFailureInterceptor`, y `ApiErrorDecoder` como
  manejador de estado; `HttpServiceProxyFactory` para las interfaces `@HttpExchange`),
  `UserTokenProvider` (`AuthorizedClientServiceOAuth2AuthorizedClientManager` con `refreshToken()` y
  `RefreshedTokenHandler` como manejador de cada renovación),
  `GatewayProperties`, `CorrelationProperties`.
- `client` — las interfaces `@HttpExchange` por servicio: `client/configuration/LovClient` (los
  ocho endpoints de `AbstractLovController` parametrizados por recurso; `LovResource`, los 17
  catálogos con su ruta y su título), `MasterClient<D>` (lo que comparten los maestros de
  `CRUDController`: `POST /filter` paginado, `GET/POST/PUT/DELETE`) con siete subinterfaces vacías (salvo `TrackClient`, que añade `schematic`: el esquema de la vía en una llamada, y `map`: el mapa cartográfico de una selección, `GET /tracks/map` con cada vía como `trackId` repetido, `TracksMapDto`, un record tolerante)
  que solo ponen la ruta y el tipo (`StationClient`, `TrackClient`, `TrackAccessPointClient`...; Spring
  resuelve el genérico contra la subinterfaz; y `revisions`, el historial de una fila, como el de `LovClient` para una entrada), `BusinessEntityClient` (solo lectura), `MasterFilters` (cuerpo y orden
  del `/filter`) y `JobsClient` (los trabajos en segundo plano: importaciones multipart con
  `@RequestPart Resource`, exportación, republicado, la lista de todas las familias (`GET /jobs`,
  paginada y filtrable por tipo y estado), estado y fichero por familia, `JobFamily`; la plantilla de
  cada importación, `importTemplate`, y lo que contiene cada formato de exportación, `exportFormats`,
  `ExportFormatDto`, tolerante: sin `defaultFormat` no es el de por defecto, sin `headerRow` lleva cabecera);
  `client/users/UsersClient` (toda la API de `mto-users` bajo `/api/users`: búsqueda paginada
  `first`/`max`, alta, modificación parcial, activar, borrado, contraseña temporal, correo de
  acciones, sesiones normales y offline, credenciales, roles de cliente —quitar es un `DELETE`
  con cuerpo—, perfiles y sus miembros; sus DTO son records en `client/dto/users`, con
  `UsersPage` para `{content, first, max, total}`); `client/stock` (la API de `mto-stock` bajo
  `/api/stock`: `StockCatalogueClient<D, C, U>`, lo que comparten los cinco catálogos —lista con
  `search`/`active` y `Pageable`, lectura, alta, modificación con `active`, historial— con
  `WarehouseClient`, `SupplierClient`, `ProjectClient`, `MaterialClient` (además existencias,
  bajo mínimo y libro por material) y `AssemblyClient` (además disponibilidad) resolviendo el
  genérico contra la subinterfaz; `MovementClient` (entradas, salidas, ajustes, transferencias y
  el libro) y `ReservationClient` (alta, modificación, cancelar con un `DELETE` que devuelve
  cuerpo, liberar, consumir; los dos se filtran ademas por `originCode`, el codigo del origen); DTO como records en `client/dto/stock` (tambien `OriginDto` y `OriginType`, de que orden o de que parte viene una reserva o un movimiento), con enumerados con etiqueta
  y tolerantes —ver las reglas—;
  el historial usa `RevisionDto<T>`, `RevisionMetadataDto`, `RevisionOperation` y `AuditDto`, que
  viven en `client/dto` porque mantenimiento los comparte); `client/maintenance` (la API de
  `mto-maintenance` bajo `/api/maintenance`: `OrderClient` —órdenes, sus transiciones, su historial
  de estados, sus tareas, que solo existen dentro de una orden o de un turno, y sus líneas de
  material—, `AssetClient`, `MaintenanceCatalogClient` —equipos, tipos de tarea (con el equipo que
  exigen, que se cambia con un `PATCH` merge-patch por su código), plantillas de inspección (la lista entera, la versión siguiente de un tipo con un `POST` y el `PATCH` merge-patch de una versión con su `lockVersion`)—, `ShiftClient` —turnos, sus tareas y perfiles, asignar una tarea y sacarla—, `InspectionClient`,
  `DefectClient` y `ReportClient` —cada informe en JSON y como fichero `ResponseEntity<byte[]>`—,
  todos con `revisions` salvo los catálogos y los informes, y `OperationClient`, las operaciones de
  fondo (`GET /operations/{id}`) que deja un `Prefer: respond-async`; DTO como records en
  `client/dto/maintenance`: filtros (`OrderFilter`, `AssetFilter`...), peticiones `*Request`, las
  modificaciones como `MergePatch<*UpdateRequest>` (en `client/dto`, porque `mto-resources` modifica
  igual: lo cambiado, lo vaciado y la versión leída) y
  enumerados tolerantes —ver las reglas—); `client/notification/NotificationClient` (la API de
  `mto-notification` bajo `/api/notifications`: mi bandeja paginada con sus filtros, el contador
  acotado, marcar una o todas, el registro con sus filtros y el detalle de una línea, y los
  accesos; y la administración, `/admin/**`: las reglas, el estado de las fuentes, las entregas
  paginadas con sus filtros y su reintento, las colas de mensajes muertos —contarlas, mirar y
  reprocesar con `max`—, el correo de prueba y el aviso general; DTO como records en
  `client/dto/notification`, con `payload` como `Map` y los enumerados tolerantes `ActivityCategory`,
  `ActivitySeverity`, `ActorKind` y `AccessOutcome`, y los de la administración: `DeliveryStatus` (con
  `canRetry`), `DeliveryScope`, `InboxMessageStatus`, `SourceCursorKind`, `ReprocessOutcome` y
  `ReprocessStop`; `AudienceKind` y `BroadcastChannel` solo viajan en peticiones);
  `client/resources` (la API de `mto-resources` bajo `/api/resources`: `PersonClient` —con sus
  cualificaciones, `/people/{id}/qualifications`, y sus ausencias, `/people/{id}/absences`, cada una la
  lista entera, alta, `PATCH` y `DELETE`—,
  `OrganizationClient` —el árbol, las unidades, sus hijas y los linemen de un equipo, con `PUT` de la
  lista entera, `POST` para añadir uno y `leave` para que salga—, `VehicleTypeClient`,
  `ParkingSiteClient` y `VehicleClient` —con sus ubicaciones y el tablero, `positions`, ordenado por vía
  y kp con el vehículo para desempatar, sus documentos, `/vehicles/{id}/documents`, y su taller,
  `/vehicles/{id}/repairs`, con `open`, `close` y `cancel` como `POST` sin cuerpo—,
  `QualificationTypeClient` —el catálogo de tipos de cualificación—, `InstrumentClient` —los
  instrumentos con su calibración, filtrables por `calibrationExpiresBefore`, y su historial— y
  `AccessPointClient` —los puntos de acceso a la vía que `mto-resources` ha recibido de
  `mto-configuration`, una lista entera sin paginar, que `AccessPointListDto` lee también como página
  (`enabledOnTrack`: los activos de una vía)— y `ResourcesReportClient` —el informe de puestos y perfiles,
  `GET /reports/position-discrepancies`—; DTO como
  records en `client/dto/resources`, con los resúmenes —`PersonSummaryDto`, `UnitSummaryDto`,
  `VehicleSummaryDto`, `QualificationTypeSummaryDto`, `InstrumentSummaryDto`...— iguales por id para que
  un desplegable reconozca lo leído, y las reglas copiadas del servicio en sus enumerados: `OrganizationUnitKind`
  con sus niveles, a qué puede colgar y qué categorías lo dirigen, `VehicleCategory` con su movilidad,
  `VehicleLocationKind.recordable` con lo que admite cada movilidad; `QualificationKind`,
  `VehicleDocumentKind`, `InstrumentKind` y `AccessPointKind`, tolerantes; `AccessPointDto`, igual por
  id, y en una ubicación `trackAccessPoint` (`AccessPointSummaryDto {id, name, kind}`) junto al texto
  libre de siempre, `accessPoint`).
  `client/production` (la API de `mto-production` bajo `/api/production`: `ProgressClient` —el resumen por
  actividad, las vías, la tira de una vía, su mapa (`map`, `TrackMapDto`) y los rendimientos—, `ProgressMarkingClient` —el avance puesto a
  mano: cómo está en unas vías, marcar, desmarcar, lo marcado y deshacerlo; `MarkingRequest`, con sus tres formas—, `DailyReportClient` —los partes, sus personas
  enteras, sus líneas, enviar, aprobar y rechazar, y su historial—, `WireRunClient` —los cantones y su
  propuesta desde los anclajes— y `ProductionCatalogClient` —las actividades por su código, los objetivos por
  paquete y actividad, y los equipos y los elementos, de lectura—; DTO como records en
  `client/dto/production`, con sus enumerados tolerantes: `ReportStatus`, `WorkShift`, `WorkScope`,
  `WorkElementType`, `WorkUnit`, `WorkApplicability`, `ReportPersonRole`, `CellState` y `ProgressStatus`).
  Los DTO
  (`client/dto`): `LovDto` es un record con solo las claves que usa la UI (con `versionNumber`,
  que vuelve como se leyó) y `@JsonInclude(NON_NULL)`; los maestros (`client/dto/master`) son
  **clases mutables** que heredan de `MasterDto` (ver la regla de abajo), con `LovRef` para las referencias a catálogo y los hijos
  tipados que los editores gestionan (`CantileverDto` con su `SteadyArmDto` 1:1,
  `SectionInsulatorSwitchDto`; `DisconnectorDto` trae además `profileCode`/`profileKp`, solo de
  salida, `kp`, el suyo, solo sin poste, `trackId`, el suyo sin poste y, con poste, la vía que
  maniobra cuando no es la del poste (un haz de vías, en talleres y cocheras), `connectedTrackId`,
  la otra vía de uno que pone dos en paralelo, con poste o sin él, y `stationId`, opcional: uno en
  plena vía no es de ninguna; `TrackAccessPointDto`, el punto de acceso a la vía del `V28`, con la vía
  obligatoria, la estación opcional, sus decimales —KP, toneladas, coordenadas— como números y sin
  hijos, y su clase y su lado como la cadena leída, con las etiquetas de `TrackAccessPointKind` y
  `TrackAccessPointSide`); `PageResponse<T>` con la forma `{content, page}`; los trabajos (`client/dto/jobs`:
  `JobDto`, la unión de las tres respuestas del servicio, `JobStatus`, `JobType`, `UploadedFile`);
  `ClientEnums`, lo que comparten los enumerados tolerantes (`parse` y `selectable`). Los
  errores en `client/error` (`ApiProblem`, `ApiErrorDecoder` y la jerarquía
  `BackofficeApiException`, con `TooManyRequestsApiException` llevando el cuerpo del 429 y
  `UnreachableApiException`, la llamada que no llegó a salir, y `UnansweredApiException`, la que salió y se
  quedó sin respuesta).
- `ui` — `MainLayout` (AppLayout, con «Abrir en mto-frontend» en la barra; el menú lo dan las vistas anotadas con `@Menu`, filtradas por
  `AccessAnnotationChecker`; las rutas con prefijo conocido (`infraestructura/*`, `usuarios/*`,
  `almacen/*`, `mantenimiento/*`, `recursos/*`, `produccion/*`, `notificaciones/*`, `actividad/*`) se agrupan por prefijo (`MainLayout.GROUPS`), una entrada cuya ruta es el propio prefijo es el
  nodo del grupo, y los catálogos se listan a mano porque su vista lleva el recurso en la ruta),
  `ui/views/HomeView`,
  `ui/lov` (`LovCrudView` en `catalogos/:resource`, `LovEditorDialog` con `Binder` sobre el modelo
  mutable `LovForm`, `LovBulkCreateDialog` con su parser de líneas), `ui/master` (`MasterView<D>`,
  la lista paginada en el servidor con `LazyPages` (una petición por página) sobre `POST /filter`;
  `MasterEditorDialog<D>`, el `Binder` sobre el DTO leído; una vista y un editor por maestro, también
  `TrackAccessPointsView` en `infraestructura/accesos` con `TrackAccessPointEditor`;
  `MasterHistory`, la línea de cada maestro en el historial de una fila;
  `ReferenceCatalog` y `LovCatalog`, los nombres y las entradas de catálogo cargados una vez por
  pantalla (una vía o una estación, con su paquete detrás en su etiqueta, o a secas, `MasterName`, con `trackNamed` y `stationNamed`); `Pickers`, desplegables y conversores; `EnabledFilter`, el filtro de tres estados;
  `ChildrenEditor<C>`, la tabla de hijos dentro del editor del padre, con `CantileverDialog` y
  `SwitchDialog`; `TrackSchematicDialog`, la ventana con el esquema en planta de una vía y su escala, y
  `SchematicDrawing`, el SVG que la dibuja en Java puro; `ProfileSheetDialog`, la ficha de un perfil con sus flechas a
  los vecinos de su vía, y `ProfileDrawing`, el SVG de su sección a escala con sus cotas, en Java puro;
  `MasterView.addRowActions` y `rowButton`, el gancho de acciones de fila con el que `TracksView` pone el botón
  «Esquema» y `ProfilesView`, «Ficha»; `GeoMapView` en `infraestructura/mapa`, el mapa cartográfico de la catenaria,
  con `GeoMap`, el componente del elemento `<mto-geo-map>`, que dibuja en el navegador con el núcleo copiado de
  mto-frontend, `src/main/frontend/geomap`), `ui/jobs` (`JobsView` en `trabajos`: los lanzadores y la lista del servicio,
  paginada y filtrada; `JobLog`, lo que solo sabe la sesión de sus trabajos —la etiqueta y el
  último estado— en la `VaadinSession`; `JobErrorsDialog`; `ExportFormatPopover`, lo que contiene el
  formato elegido), `ui/users` (`UsersView` en `usuarios`:
  la lista paginada en el servidor con `LazyPages` sobre `GET /api/users` y
  `first`/`max`; `UserEditorDialog`, el `Binder` sobre el modelo mutable `UserForm`, cuyas
  propiedades se llaman como los campos del servicio para `ServerValidation`; `UserAttributes`,
  los atributos como texto `clave=valor` por línea; `UserDetailView` en `usuarios/:userId`, la
  ficha con su cabecera, su botonera por permiso y un `TabSheet` de paneles `LazyPanel` (en
  `ui/support`), que piden sus datos la primera vez que se abren: `UserProfilesPanel`, `UserRolesPanel`,
  `UserSessionsPanel` (normales y offline) y `UserCredentialsPanel`; `ResetPasswordDialog` y
  `ExecuteActionsEmailDialog`, cada uno con su `Binder` sobre un `Form` con los nombres del
  servicio; `TakeOut`, las tres llamadas de «sacar a la persona» en su orden, parando en el
  primer fallo; `UserProfilesView` en `usuarios/perfiles` y `ClientRolesView` en `usuarios/roles`,
  los dos catálogos de solo lectura con filtro local, y `MembersPanel`, los miembros de un perfil
  o de un rol paseados sin total), `ui/stock` (`StockRoutes`, las rutas del módulo de almacén bajo
  `almacen`; `StockCatalogueView<D>`, la lista paginada en el servidor sobre
  `StockCatalogueClient.search` con búsqueda, estado y orden de columna, con `MaterialsView`,
  `WarehousesView`, `SuppliersView` y `ProjectsView` poniendo columnas y editor;
  `CatalogueEditorDialog` con `Binder` sobre `CatalogueForm` para almacenes, proveedores y
  proyectos, y `MaterialEditorDialog` sobre `MaterialForm`; `StockView` en `almacen`, la entrada
  «Almacén» del menú y a la vez el nodo del grupo: las cifras de un material en un almacén
  (`GET /materials/{id}/stock`), su libro y los materiales bajo mínimo; `MovementsView` en
  `almacen/movimientos`, el libro entero con filtros; `MovementDialog` (un `Kind` por operación:
  entrada, salida, transferencia, ajuste) con `Binder` sobre `MovementForm`, cuyas propiedades se
  llaman como los campos de la petición aunque guarden el resumen elegido; `StockOperations`, los
  botones por permiso; `StockPickers`, los desplegables que buscan en el servidor; `MovementGrid`,
  las columnas del libro; `StockOrigins`, la celda «Origen» de una reserva o de un movimiento, con su enlace por permiso; `ReservationsView` en `almacen/reservas`, la lista paginada con sus
  filtros y, en cada fila activa, modificar, salida con la reserva, consumir, liberar y cancelar;
  `ReservationDialog` con `Binder` sobre `ReservationForm`; `AssembliesView` en
  `almacen/conjuntos`, un catálogo más cuyo editor (`AssemblyEditorDialog`) lleva la lista de
  materiales entera en `BomEditor` y cuya fila ofrece, también a quien solo lee,
  `AssemblyAvailabilityDialog`, la disponibilidad por almacén que calcula el servicio;
  el historial de cada fila, en `RevisionsDialog`, abierto desde el botón de historial que cada
  catálogo y cada reserva ofrecen a quien puede leer; `StockClients` y `StockFormats`),
  `ui/maintenance` (`MaintenanceRoutes`, las rutas bajo `mantenimiento`; `MaintenanceClients`, los
  clientes de sus pantallas, de mantenimiento y de los otros dos servicios; `MaintenanceNames`, los
  nombres de lo que el servicio solo guarda como id —vías, estaciones y paquetes de
  `mto-configuration`, almacenes y proyectos de `mto-stock`—; `OrdersView` en `mantenimiento`, la
  entrada «Mantenimiento» del menú y el nodo del grupo, y `OrderDetailView` en
  `mantenimiento/ordenes/:orderId`, la ficha con los botones que su estado admite
  (`OrderTransitionDialog`, un `Kind` por transición; `ReasonDialog` para cancelar) y pestañas
  `LazyPanel`: `OrderTasksPanel` (con `TaskEditorDialog` y `GenerateTasksDialog`),
  `OrderMaterialsPanel` (`MaterialUsageDialog`), `OrderDefectsPanel`, `OrderInspectionsPanel` y
  `StatusHistoryPanel`; `AssetsView` en `mantenimiento/activos` (con `AssetOrdersDialog`);
  `ShiftsView` y `ShiftDetailView` en `mantenimiento/turnos` (`ShiftTransitionDialog`,
  `AssignTasksDialog`, `ShiftTasksPanel`, `ShiftProfilesPanel` y `ShiftReportPanel`, el parte);
  `CompleteTaskDialog`, completar una tarea con sus defectos en línea y el material gastado, y
  `CheckItemsDialog`, el checklist de una tarea o de una inspección; `InspectionsView` e
  `InspectionDetailView` (`InspectionOutcomeDialogs`: el defecto y la orden correctiva que genera),
  `DefectsView` y `DefectDetailView` (`DefectTransitionDialogs`); `ReportsView` en
  `mantenimiento/informes`; `TeamsView`, `TaskTypesView` (con `TaskTypeEquipmentDialog`, el equipo que
  exige un tipo) e `InspectionTemplatesView` (con `InspectionTemplateVersionDialog`, la versión siguiente de un tipo, e `InspectionTemplateRenameDialog`), los catálogos; un `*EditorDialog` con `Binder` sobre un `*Form` mutable por recurso, cuyas
  propiedades se llaman como los campos de la petición para `ServerValidation`;
  `MaintenanceHistory`, el botón «Historial» y la línea de cada recurso en `RevisionsDialog`;
  `MaintenancePickers`, `MaintenanceCatalogs` y `MaintenanceFormats`, lo compartido; y `ui/maintenance/overview`, el panel y el
  mapa: `MaintenanceDashboardView` con `DashboardCharts`, sobre `ui/dashboard`;
  `MaintenanceMapView` con `MapScopeBar`, `MapFilterBar`, `MapTracksPanel` (las cintas, `TrackRibbon`, y el trozo dibujado,
  `TrackStretchCard`, con `StretchSchematic`, `StretchOverlay` y `AssetDetails`) y `MaintenanceGeoPanel`, el cartográfico; lo
  que el mapa lleva en la URL, `MapSelection` y `MapFilters`; los nombres que le falten a la
  respuesta, `OverviewNames`; y los colores, `OverviewColors`), `ui/dashboard` (**lo que comparten los dos paneles**, el de
  mantenimiento y el de la obra, y no es de ningún módulo: `DashboardScopeBar`, de qué se mira y en qué periodo, con
  `PeriodPicker` y `ToggleGroup`; lo que viaja en la URL, `DashboardSelection` y `DashboardPeriod`, con los periodos que ofrece
  cada uno, `PeriodOptions`: `YEARLY`, o `WORKS`, que empieza por toda la obra; `PlaceNames`, cómo se nombran un paquete y una
  vía; `DashboardTexts`, sus cifras y sus fechas; `ReportDownloads`, su PDF y su Excel; y las gráficas, `ui/dashboard/chart`:
  `ChartCard`, `StatTile`, `BarList` y `ScaledBarList`, la que va a una escala de 0 a 100 con la marca de lo previsto, sobre
  `BarRows`, `DonutChart`, `ColumnChart`, `CurveChart`, `ChartLegend` y `Hint`, con sus cuentas puras, `ChartMath` y
  `CurveLayout`), `ui/notification` (`NotificationRoutes`: `notificaciones`, `notificaciones/administracion`, `actividad` y
  `actividad/accesos`; `InboxBell`, la campana de la barra, que `MainLayout` pone solo con
  `notification-inbox` y que pide el contador al entrar y cada 30 s desde `SharedPolling` con
  `CurrentPrincipal.callAs` + `UI.access()`; `NotificationsView`, la bandeja paginada en el
  servidor, que abre con las no leídas, marca al abrir y sigue el enlace con `NotificationLinks`
  (una ruta de esta aplicación con sus parámetros, o una pestaña nueva si es absoluto);
  `ActivityView`, el registro con los filtros del servicio y los de la URL (`BeforeEnterObserver`);
  `AccessView`, los accesos con su permiso aparte; `EventDetailDialog`, una línea entera con su
  `payload` clave a clave; `NotificationAdminView`, la administración del servicio, con sus cinco
  pestañas `LazyPanel`: `AdminSourcesPanel`, `AdminDeadLettersPanel` (con `DeadLetterPeekDialog` y
  `DeadLetterReprocessDialog`), `AdminDeliveriesPanel`, `AdminRulesPanel` y `AdminBroadcastsPanel` (con
  `TestEmailDialog` sobre `TestEmailForm` y `BroadcastDialog` sobre `BroadcastForm`)), `ui/resources` (`ResourcesRoutes`, las rutas bajo `recursos`;
  `ResourcesClients`; `ResourcesNames`, los nombres de `mto-configuration` como en mantenimiento;
  `ResourcesPickers`, las personas, los vehículos y los instrumentos buscados en el servidor, que usan
  también los turnos de mantenimiento; `PeopleView` con `PersonEditorDialog`, y `PersonDetailView` en
  `recursos/personal/:personId`, la ficha de una persona con sus pestañas `PersonQualificationsPanel`
  (`PersonQualificationDialog` sobre `PersonQualificationForm`) y `PersonAbsencesPanel`
  (`PersonAbsenceDialog` sobre `PersonAbsenceForm`); `QualificationTypesView` en
  `recursos/cualificaciones`, el catálogo de tipos, con `QualificationTypeEditorDialog`; `InstrumentsView`
  en `recursos/instrumentos` con `InstrumentEditorDialog`; `Expiry`, cómo se dice una caducidad;
  `OrganizationView`, el árbol en un
  `TreeGrid`, y `UnitDetailView` con `UnitEditorDialog`, `TeamMembersPanel`, `TeamMembersDialog`,
  `MemberDialogs` y `ChildUnitsPanel`; `VehiclesView`, `VehicleDetailView` con `VehicleLocationsPanel`,
  `VehicleLocationDialog` (con el punto de acceso de la vía elegida), `VehicleDocumentsPanel`
  (`VehicleDocumentDialog`), `VehicleRepairsPanel` (`VehicleRepairDialog` sobre `VehicleRepairForm`) y
  `VehicleEditorDialog`; `PositionDiscrepanciesView` en `recursos/discrepancias`, puestos y perfiles;
  `FleetBoardView`, el tablero; `VehicleTypesView` y
  `ParkingSitesView` con sus editores; `ResourcesFormats` y `ResourcesHistory`; en `ui/maintenance`,
  `TaskGeneration`, la generación con `Prefer` y su seguimiento, y `ParkingRows`, dónde queda cada
  vehículo al cerrar un turno), `ui/production` (`ProductionRoutes`, las rutas bajo `produccion`;
  `ProductionClients`; `ProductionNames`, los nombres de `mto-configuration`; `ProductionFormats`;
  `ProgressView` en `produccion`, la entrada «Produccion» del menú y el nodo del grupo: el panel de avance;
  `ui/production/dashboard`, el panel de la obra en `produccion/panel`: `ProductionDashboardView` con `DashboardTiles`, las
  cifras, `DashboardCards`, las gráficas, y `DoneByMonthCard`, la que elige una actividad; `ActivityOrder`, cuáles van primero;
  `ReportLinks`, los enlaces a los partes, y `DashboardSeries`, sus nombres y sus colores;
  `ProductionMapView` en `produccion/mapa` con `ProductionMapDrawing`, el mapa de una vía en SVG y en Java puro;
  `MarkProgressView` en `produccion/marcar`, marcar avance a mano, con sus tres apartados, `MarkByActivityPanel`,
  `MarkOneByOnePanel` y `MarkingHistoryPanel`, lo que comparten, `MarkingScope`, y sus cuentas puras, `Marks`;
  `TrackProgressView` en `produccion/vias/:trackId` con `ProgressStripDrawing`, la tira de una vía en SVG y en
  Java puro; `PerformanceView`; `DailyReportsView` con `ReportEditorDialog` sobre `ReportForm`, y
  `DailyReportDetailView` en `produccion/partes/:reportId` con `AddEntriesDialog`, `AddMaterialDialog`,
  `ReportPeopleDialog` y `RejectReportDialog`; `WireRunsView` con `WireRunEditorDialog` sobre `WireRunForm` y `WireRunProposalsDialog`;
  `TargetsView`, la planificación; `ActivitiesView`, el catálogo), `ui/support` (`UiErrors`: excepción →
  `Notification`; `Screens`: los botones de fila, las confirmaciones, los avisos y la ficha que no se
  puede leer, que comparten mantenimiento y recursos; `Changes`: lo que cambió en un editor frente a
  lo leído, para un `MergePatch`, con los conjuntos comparados sin orden; `ServerValidation`: `errors[]` del servicio → campos del `Binder`;
  `OffsetPager`: anteriores/siguientes para una lista `first`/`max` sin total, donde una página
  llena es la única señal de que hay más; `RevisionsDialog<D>`, el historial de cualquier fila
  (paginado, la más reciente primero; el 404 es «sin historial»); `LazyPanel`, la pestaña que
  pide sus datos al abrirse; `Downloads`, el fichero de un servicio servido a través de esta
  aplicación con `DownloadHandler`, que notifica en la pantalla un fallo; `Formats`, cantidades y
  fechas, en la zona del navegador (`ClientTimeZone`); `SharedPolling`, el reloj compartido que vuelve a preguntar al servicio mientras hay una
  pantalla abierta: los trabajos en curso y el contador de la campana (un hilo lleva el reloj y, con
  los hilos virtuales, cada pasada corre en el suyo: una llamada lenta solo retrasa su pantalla, y la
  pasada de una pantalla nunca se pisa consigo misma); `PageVisibility`, si la
  pestaña del navegador se ve, para no preguntar con ella oculta; `TextMatching`, el orden natural
  y la comparación sin mayúsculas ni tildes de una lista que ya está entera en pantalla;
  `Required`, lo obligatorio que no admite solo espacios; `LazyPages`, la lista paginada en el
  servidor con una sola petición por página; `RowActions`, cómo se abre una fila: doble clic o su
  botón; `Numbers`, las comprobaciones de un número antes de llamar, con y sin `Binder`; `DateTimeFields`,
  el campo de fecha y hora con lo que dice cuando le falta el día o la hora; `LimitedExecutor`, un executor que
  corre como mucho N tareas a la vez sobre otro: los mapas de producción del mapa cartográfico, de cuatro en cuatro; una
  tarea que el otro executor rechaza devuelve su turno y no se pierde: el rechazo le llega a quien llamó o, al pasar el
  turno, lo que espera sigue en la cola).
- `configuration/vaadin` — `BackofficeSystemMessages`, los mensajes de sistema de Vaadin en
  castellano y con el aviso de sesión caducada apagado (recarga → login → SSO); `UnexpectedErrorHandler`,
  el manejador de errores de cada sesión, que dice en la pantalla lo que nadie trató; `FrontendProperties`
  (`app.frontend.url`, la SPA: `linkTo(ruta)` da el enlace de «Abrir en mto-frontend», o nada si no
  es una dirección `http(s)`) y `FrontendConfiguration`, que la registra con `MapProperties` (`app.map.tiles-url` y
  `app.map.tiles-attribution`, las teselas de fondo del mapa cartográfico: `tiles()` las da solo si son una
  plantilla `http(s)` de un solo host con solo `{z}`, `{x}` e `{y}`, sin usuario en la URL). El tema no vive
  aquí sino en `MtoBackofficeApplication`, el `AppShellConfigurator`: `@StyleSheet(Lumo.STYLESHEET)`
  y `@StyleSheet(Lumo.UTILITY_STYLESHEET)`. En Vaadin 25 un shell sin ellos deja la aplicación con
  la letra y los colores del navegador, y las clases de `LumoUtility` sin efecto. Detrás va
  `@StyleSheet(THEME_STYLESHEET)`, `styles.css` (en `META-INF/resources`), el estilo de la aplicación sobre
  Lumo, y `configurePage` pone el favicon (`assets/icons/favicon.svg`).

### Reglas que no se rompen

- **El token nunca llega al navegador.** El navegador habla el protocolo de Vaadin con esta
  aplicación; el access token vive en el `OAuth2AuthorizedClientService` del servidor y solo sale
  hacia el gateway. CORS no interviene y no hay que tocar los orígenes del gateway.
- **Los roles se leen del access token, no del ID token.** Keycloak pone `resource_access` solo en el
  access token (todos los audience mapper del realm son `id.token.claim=false`), y `oauth2Login`
  construye las autoridades desde el ID token. `BackofficeOidcUserService` verifica el access token
  (firma y emisor) y aplica `KeycloakRoleMapper`, las dos cosas en `AccessTokenReader`. Un
  `GrantedAuthoritiesMapper` no sirve: no ve el access token.
- **Los permisos siguen al access token renovado, no al del login**, como en mto-frontend, que rehace
  su sesión con cada token. Se retira un permiso en Keycloak: el siguiente token (duran cinco minutos)
  ya no lo trae, y el menú, `@RolesAllowed` y `hasAllRoles` dejan de tenerlo sin volver a entrar; el
  concedido aparece.
  - Cada token renovado pasa por `RefreshedTokenHandler` (el `OAuth2AuthorizationSuccessHandler` del
    manager: solo se llama cuando de verdad se renueva), que lo guarda y se lo da a `LiveAuthorities`.
    Se verifica y se mapea con el mismo `AccessTokenReader` del login: nada se duplica, y un rol de
    realm sigue siendo solo `ROLE_REALM_*`. Uno que no se puede verificar no concede ni retira nada.
  - `LiveAuthorities` guarda **por persona** lo que concede su último token (también el del login). Es
    por persona porque el token lo es: el cliente autorizado se guarda por nombre de principal, así
    que dos navegadores de la misma persona comparten token y, por tanto, permisos.
  - La `Authentication` de una sesión solo se sustituye **desde un hilo de esa sesión** (`sync()`, sobre
    el contexto que da el `SecurityContextHolder`): al empezar cada petición (`LiveAuthoritiesFilter`,
    detrás de `SecurityContextHolderFilter`) y, si el token se renueva en una petición o dentro de
    `UI.access()`, en ese momento. Un hilo de fondo (`SharedPolling`) no tiene sesión: solo deja
    apuntado lo que concede el token, y cada sesión lo recoge en su siguiente petición. Nunca se
    escribe la sesión de otro hilo, y no hay registro de sesiones.
  - Solo se sustituye si cambió el conjunto de `ROLE_*`; la persona es la misma (nombre, ID token para
    el logout federado, detalles), con `OIDC_USER` y los scopes como estaban y las audiencias del
    token nuevo.
  - En pantalla: lo que comprueba un rol lo ve desde la siguiente ida y vuelta al servidor (la
    navegación y su `@RolesAllowed`, un diálogo o una vista que se construyen); `MainLayout` repinta el
    menú y la barra (la campana) en la siguiente navegación si las autoridades cambiaron. Lo ya pintado
    (los botones de la vista abierta) no se repinta solo: sigue hasta que la vista se vuelve a
    construir, y pulsarlo es el 403 del servicio, que se notifica. No hay repintado por push.
- **Los roles de realm se emiten solo como `ROLE_REALM_*`, nunca como `ROLE_*`.** Los permisos que
  comprueban las vistas (`@RolesAllowed("CONFIG_READ")`, `@RolesAllowed("USERS_READ")`) son roles
  de **cliente** de `mto-configuration-api`, `mto-users-api`, `mto-stock-api`,
  `mto-maintenance-api`, `mto-notification-api`, `mto-resources-api` y `mto-production-api`
  (`app.keycloak.roles-client-ids`).
  Si un rol de realm se emitiera con `ROLE_`, quien administre el realm podría crear un rol llamado
  como un permiso y concederlo a cualquiera (`SecurityLayerTest`). El mapeo emite `ROLE_X` para
  los siete clientes, así que sus nombres de rol no pueden solaparse (`config-*` y `lov-manage`,
  `users-*`, `stock-*`, `maintenance-*`, `notification-*`, `resources-*` y `production-*`; `SecurityLayerTest` lo
  comprueba), y además
  `ROLE_CLIENT_<CLIENTE>_X`.
- **Sin descubrimiento OIDC en el arranque.** `KeycloakClientRegistrations` deriva los endpoints del
  issuer y añade `end_session_endpoint` a los metadatos; con `issuer-uri` en YAML la aplicación no
  arrancaría sin Keycloak, y con él tampoco arrancarían los tests de contexto. El JWK Set se pide al
  primer login.
- **El token se pide por nombre de principal desde cualquier hilo.** Boot guarda el cliente
  autorizado por principal (`AuthenticatedPrincipalOAuth2AuthorizedClientRepository` sobre
  `InMemoryOAuth2AuthorizedClientService`); `UserTokenProvider` lo refresca sin petición HTTP. En un
  hilo de fondo el principal se fija con `CurrentPrincipal.runAs(nombre, tarea)`; en una petición o
  dentro de `UI.access()` lo da el `SecurityContextHolder` (estrategia Vaadin-aware). Sin principal,
  ninguna llamada sale (`SessionExpiredApiException`).
- **Nada espera a Keycloak sin plazo, y Keycloak que no contesta no es una sesión caducada.**
  - El endpoint de token (canjear el código al entrar y renovar) va con `app.keycloak.http.token-*` (2 s /
    5 s) y el JWK Set del ID token y del access token con `jwk-set-*` (2 s / 3 s): `KeycloakHttpClients`,
    con las mismas properties que los servicios. Los clientes por defecto de Spring Security no tienen
    plazo (el de token) o tienen 30 s + 30 s (el JWK Set). El userinfo no se pide.
  - `setRestClient` sustituye el cliente de token entero: `tokenRestClient` lleva los dos conversores y
    el manejador de errores de OAuth2 del de por defecto. `OidcIdTokenDecoderFactory` no deja cambiar su
    cliente HTTP, así que `idTokenDecoderFactory` repite lo que hace (RS256, sus validadores, su conversor
    de claims) y solo añade el plazo. `oauth2Login` recoge **por su tipo** los beans
    `authorizationCodeTokenClient` e `idTokenDecoderFactory` de `SecurityConfiguration`
    (`MtoBackofficeApplicationTests` comprueba que son los que usa el login).
  - Al renovar (`UserTokenProvider`), si el endpoint de token no responde en su plazo, rechaza la
    conexión, contesta algo ilegible (`invalid_token_response`) o un 5xx (`server_error`,
    `temporarily_unavailable`), es `UnreachableApiException`: «No se ha podido contactar con el
    servidor…», sin «Volver a entrar». Keycloak no ha dicho que no, el refresh token sigue guardado, la
    llamada al gateway no salió (reintentar es seguro) y mandar a la persona a un login que tampoco
    contesta le haría perder lo que tuviera escrito. `SessionExpiredApiException` queda para cuando
    Keycloak dice que no (`invalid_grant`: el refresh caducado o la sesión SSO cerrada) o no hay token.
    Como en mto-frontend, donde renovar sin respuesta es un `NetworkError`.
- **Cada llamada saliente lleva un `X-Correlation-Id` nuevo** (UUID). El gateway lo acepta y lo
  propaga al servicio; es la referencia que enseñan las notificaciones de error.
- **Los DTO son un subconjunto**: solo las claves que la UI usa. Un campo nuevo en el servicio no
  rompe nada aquí; lo desconocido se ignora.
- **Los errores se tipan en la capa de cliente**, no en las vistas. `ApiErrorDecoder` tolera los
  cinco formatos que llegan (el `problem+json` de `mto-configuration` con `code`/`traceId`/`errors`,
  el de `mto-users` con `errorCode`/`validationErrors[{field,message}]` —alias en `ApiProblem`, sin
  código por campo—, el JSON de `mto-stock`, que no es `problem+json` y trae `error` y `message`
  —alias en `title` y `detail`— y que `mto-maintenance` manda igual, con `path` y `method` de más,
  el 401/403 del gateway solo con `correlationId`, y el 503 del
  fallback del gateway con `Retry-After` y `service`, o su 504, con el mismo cuerpo y sin `Retry-After`) y las vistas solo conocen
  `BackofficeApiException` y sus subclases. Un cuerpo que no es JSON va, acotado, al detalle, salvo que sea
  HTML (lo diga el `Content-Type` o el propio cuerpo: la página de error de un proxy), que no se enseña
  nunca, como en mto-frontend: queda el estado y la referencia. Un fallo de transporte tampoco sale crudo:
  `TransportFailureInterceptor`, el último de la cadena, lo tipa con el `X-Correlation-Id` que se mandó, en
  dos casos que no se dicen igual, como en mto-frontend. **La petición no llegó a salir** es
  `UnreachableApiException` (el `NetworkError` de la SPA): «No se ha podido contactar con el servidor.
  Comprueba la conexion y vuelve a intentarlo.». **Salió y no hubo respuesta** (el `read-timeout`, 20 s: por
  encima de los 15 s del gateway hacia los servicios, para que su 503/504 llegue antes) es
  `UnansweredApiException` (el `UnansweredError` de la SPA): el servicio pudo hacerla, y se dice como el 504
  del gateway (`UiErrors.OUTCOME_UNKNOWN`), con su referencia y sin invitar a reintentar. Se distinguen por
  lo que lanza el cliente de la JDK (`JdkClientHttpRequestFactory`, el que Boot elige con este classpath):
  no salió con `ConnectException` (conexión rechazada, nombre sin resolver), `HttpConnectTimeoutException` (el
  `connect-timeout`), `UnknownHostException`, `NoRouteToHostException` o `UnresolvedAddressException` en la
  cadena de causas; el plazo de lectura es `HttpTimeoutException` a secas, y eso, un gateway que cierra sin
  contestar y **cualquier otra cosa** caen del lado de «no se sabe si se hizo». Keycloak mudo al renovar
  sigue siendo `UnreachableApiException`: la llamada al gateway ni salió. **Un 504 no es un 503**: el 503 del gateway es
  transitorio (la petición no llegó a salir: «El servicio no esta disponible ahora mismo. Intentalo en N s.»),
  y el 504 es que salió y el servicio no contestó en sus 15 s, así que pudo hacerla: se dice «El servicio no
  ha contestado a tiempo. No se sabe si la operacion se hizo: compruebalo antes de repetirla.»
  (`UiErrors.OUTCOME_UNKNOWN`), con su referencia y sin invitar a reintentar, como en mto-frontend. Un 502 no es transitorio y su notificación lleva el
  detalle; un 409 `STK-001` es falta de stock y un 422 sin errores por campo es una regla de negocio
  (`UiErrors` los dice así, no como «conflicto» ni «petición no válida»). Los dos 409 de
  `mto-configuration` tampoco se dicen igual: `CON-001` es una versión vieja («recarga y vuelve a
  intentarlo») y `BUS-002`, un valor único repetido o una entrada en uso, que recargar no arregla.
  Un `BUS-002` con `dependents` (`ApiProblem.hasDependents`, `[{type, count}]`) es otra cosa: un maestro
  (o un hijo quitado de su padre) del que cuelga algo vivo y que el servicio no borra; se dice con el
  detalle del servicio, tal cual, que dice qué cuelga y cuánto, y tampoco pide recargar.
  Los de estado de `mto-maintenance` no piden recargar: `TRN-001` (el estado no admite la transición), `SHF-001` (el
  turno no admite ese trabajo), `MAT-001` (la línea de material), `AST-001` (activo desactivado, o
  un dato que manda `mto-configuration`) y `AST-409`/`TEA-409` (código repetido); `INS-001` es un
  422 de la inspección y su checklist, y el 503 `STK-503`, el almacén caído al sincronizar o quitar
  una línea, que se queda como estaba. Al sincronizar, el almacén también puede decir que no: 409
  `STK-001` sin existencias, que se dice como en almacén, o 422 `STK-422` por otro motivo («el
  almacén ha rechazado la operación», con el motivo de stock). Los de las caducidades de
  `mto-resources` tampoco piden recargar: `QUA-001` (la persona ya tiene ese tipo, o el tipo está
  retirado: renovar es cambiar la caducidad), `VDO-409` (el vehículo ya tiene un documento de ese tipo) y
  `QTY-409`/`INT-409` (código repetido); `QUA-404`, `VDO-404`, `INT-404` y `QTY-404` dicen qué ya no existe,
  y el 404 `MSI-404` de mantenimiento, que el instrumento aún no ha llegado allí desde `mto-resources`. El
  404 `TAP-404` es un punto de acceso a la vía que ya no existe o aún no ha llegado a `mto-resources`.
  Tampoco piden recargar `ABS-001` (la persona ya está ausente en esas fechas) ni `REP-001` (la reparación
  no admite ese cambio en su estado); `ABS-404` y `REP-404` dicen que ya no existen. El 403 `SCP-403` de
  mantenimiento no es «no tienes permiso»: el permiso está, pero lo que se escribe es de un EP fuera del
  ámbito de la persona, y se dice con el detalle del servicio («Queda fuera de tu ambito»). El 503
  `KCK-503` de `mto-resources` es Keycloak caído para el informe de puestos y perfiles: transitorio.
  De `mto-users`, además: `SES-404` y `CRED-404` (esa sesión o esa credencial ya no existe o no es de ese
  usuario, sin el detalle del servicio) y `KC-400` sin errores por campo («Keycloak ha rechazado la
  peticion», con su detalle, que es el texto de Keycloak: la política de contraseñas, un atributo obligatorio).
- **La paginación es la forma DTO** `{content, page:{size,number,totalElements,totalPages}}`, fijada
  en `mto-configuration` con `spring.data.web.pageable.serialization-mode: via_dto` y pinada allí
  por test. `PageResponse<T>` la lee (y tolera `first`/`last` de stock y maintenance). La API de
  usuarios pagina al estilo de Keycloak (`first`/`max` con `max` ≤ 200, `UsersPage<T>`), y las
  listas de miembros de un perfil o de un rol no traen total. La de almacén es el `Pageable` de
  Spring por parámetros (`page`, `size`, `sort=campo,asc`; solo atributos de la entidad, o el
  servicio responde 500) con la misma página anidada, que `PageResponse<T>` ya lee. La de
  mantenimiento es la misma (un `sort` desconocido allí es 400 `REQ-400`), y lo que el servicio
  calcula (el próximo preventivo, el avance de una orden) no se ordena. Sus listas anidadas (tareas
  de una orden o de un turno, líneas de material, equipos, tipos de tarea) llegan enteras. Como en
  mto-frontend, toda lista de almacén y de mantenimiento lleva el id para desempatar al final de su
  orden (`MasterFilters.withTieBreak` con `BY_ID`; en mantenimiento, dentro de los `default search`
  de cada cliente), y las de `mto-notification` lo que el servicio deja ordenar: la bandeja
  `createdAt,desc` (no admite el id), el registro y los accesos `seq,desc`. Sin desempate, dos filas
  iguales en la columna (los dos apuntes de una transferencia) podrían salir en dos páginas o en
  ninguna.
- **Un usuario se modifica con lo que cambió, y la lista se pide como la pide Keycloak.** El
  `PUT /api/users/{id}` de `mto-users` es parcial: `null` es «no tocar» y la cadena vacía, «vaciar»,
  así que `UserForm.toUpdateRequest(original)` compara con lo leído y solo manda lo distinto, y sin
  cambios no se llama (`UpdateUserRequest.changesNothing()`); el nombre de usuario no viaja nunca y
  la contraseña temporal del alta viaja tal como se escribió. La lista pide cada tramo con `first`/`max` en trozos de como
  mucho 200 (`UsersView.MAX_PAGE`, el tope del servicio) y no ordena porque la API no ordena. La
  búsqueda por texto y el filtro por atributo se excluyen en la pantalla porque el servicio los
  rechaza juntos (`SEARCH-400`): lo deshabilitado no viaja, y un atributo mal formado no pide nada
  (la lista sigue con el último filtro bien formado, también al recargar). Nada de esto se arregla aquí con
  lógica propia: si la lista necesita orden u otro filtro, se pide en `mto-users`. En la ficha,
  asignar y quitar perfiles o roles y modificar **pintan lo que devuelve el servicio** (que lo relee
  de Keycloak antes de contestar), sin releer; cambiar un perfil relee los roles de la persona
  en su pestaña si se abrió, pero no el catálogo (los roles de cada cliente se piden una vez por
  pantalla, también en `usuarios/roles`), fijar una contraseña relee la cabecera y las credenciales, y las sesiones normales y las
  offline se piden por separado; y las rutas estáticas del módulo (`usuarios/perfiles`, `usuarios/roles`) ganan a
  `usuarios/:userId` porque Vaadin resuelve antes los segmentos literales.
- **Un catálogo de almacén no se borra: se retira.** `mto-stock` no tiene `DELETE` de maestros
  (`stock_movement` y `reservation` los referencian); el editor de modificación lleva `active` y
  desmarcarlo es retirar. El alta no lleva `active` (el servicio lo crea activo). Un proyecto con
  `synchronizedFromMasterData` es de `mto-configuration`: la vista enseña su origen y no ofrece
  modificarlo, porque el servicio lo rechaza con 422 `PRJ-001`; no se reimplementa esa regla aquí,
  solo se evita ofrecer lo que va a fallar.
- **Las cifras del almacén son del servicio.** Físico, reservado, disponible y «bajo mínimo» vienen
  de `GET /materials/{id}/stock`; la pantalla no suma movimientos ni resta reservas. Un movimiento
  se registra y el servicio decide: sin disponible es 409 `STK-001`, un material o almacén
  retirado es 400/422, y la notificación lo dice. Lo único que el diálogo exige es lo evidente
  (material, almacén, cantidad positiva, destino distinto del origen).
- **Un proyecto y un proveedor se nombran con su codigo y su nombre, tambien en Reservas y en el libro**, como en
  mto-frontend y con el formato de todo el almacen (`StockLabels.codeAndName`, «EP-8 - EP6»; `StockFormats.reference`):
  el codigo de un proyecto sincronizado es el id interno de su paquete (EP-8 es el paquete «EP6»), y solo confunde. Sin
  nombre, el codigo; sin proyecto, nada. Lo llevan la columna «Proyecto» de Reservas, «Proveedor / proyecto» del libro
  (`MovementGrid.counterpart`: el proveedor si lo hay, y si no el proyecto) y lo que nombra una reserva
  (`ReservationsView.label`, «la reserva de MAT-001 para EP-8 - EP6»: el titulo de su historial y de su editor, el
  tooltip de cada boton de su fila y el principio de cada confirmacion; `describe`, su linea en el historial; y el aviso
  al guardarla). El codigo no cambia: `mto-maintenance` busca el proyecto por el. Hay nombres largos («EP RUBI Casa da
  Musica - Santo Ovidio»): esas dos columnas no llevan ancho automatico (`StockFormats.REFERENCE_WIDTH`, crecen con el
  sitio que sobra y cortan el texto, que el tooltip de la celda dice entero), y la columna de acciones de Reservas va
  fija a la derecha (`setFrozenToEnd`), para que ningun boton quede fuera en una pantalla estrecha.
- **El origen de una reserva y de un movimiento es de `mto-stock`, y aqui solo se ensena y se enlaza**, como en
  mto-frontend. `origin {type, id, code}` (`OriginDto`, en la reserva, tambien en su historial, y en el movimiento) dice
  de que orden de mantenimiento (MO-000012) o de que parte de produccion (PR-000003) viene; la salida que consume una
  reserva hereda el suyo, y eso lo hace el servicio. Es tolerante: el tipo es un enumerado con `UNKNOWN` (`OriginType`),
  el `id` se guarda como la cadena leida (el de un tipo nuevo puede no ser un UUID, y no debe romper la pagina), y sin
  la clave (un `mto-stock` anterior) o con `null` no hay origen; nada se inventa para lo de antes, que sigue con su
  `externalReference`.
  - La columna «Origen» (`StockOrigins`) esta en Reservas, en Movimientos y en el libro de un material (`MovementGrid`).
    Con un tipo conocido y el permiso de leer su ficha es un enlace a ella con su codigo: `MAINTENANCE_ORDER` →
    `mantenimiento/ordenes/{id}` con `maintenance-read`, `PRODUCTION_REPORT` → `produccion/partes/{id}` con
    `production-read` (los mismos `@RolesAllowed` de esas fichas). Sin ese permiso, el codigo como texto: la ficha no se
    abriria. Sin origen, la celda vacia. Un tipo desconocido, o un id que no sirve, el codigo como texto, sin enlace,
    y la lista entera se pinta.
  - El filtro «Origen» (`reservations-origin`, `movements-origin`; el libro de un material no lo ofrece) es el parametro
    `originCode` de `mto-stock`: el codigo entero y exacto, que compara el servicio distinguiendo mayusculas. Viaja
    recortado (en blanco no viaja) tras la pausa al escribir (`ValueChangeMode.LAZY`), como «Registrado por», y su ayuda
    lo dice (`StockOrigins.FILTER_HELP`). Un trozo da una pagina vacia, no un error.
    Los filtros de las dos pantallas se parten en varias lineas (`setWrap`): con uno mas no caben en una, y el filtro
    nuevo, o «Nueva reserva», quedaba fuera de la pantalla a 1280 px.
  - La linea de una reserva en su historial lleva su codigo detras («… · Consumida · Origen MO-000012»).
  - Aqui no se manda ningun origen: lo ponen `mto-maintenance` y `mto-production` al reservar y al sacar el material.
- **El usuario del libro se escribe entero y exacto, y se compara en el servicio.** «Registrado por»
  (`MovementsView`; el libro de un material en `StockView` no lo ofrece) es el parámetro `user` de
  `mto-stock`: el nombre de usuario de `audit.createdBy` (`almacen.operario`,
  `service-account-mto-maintenance-svc`, `system`), comparado entero y distinguiendo mayúsculas. Un
  trozo u otras mayúsculas dan una página vacía, no un error, y la ayuda del campo lo dice
  (`MovementsView.USER_HELP`). Aquí no se comprueba contra nada: viaja recortado (en blanco no viaja)
  tras la pausa al escribir (`ValueChangeMode.LAZY`), como en mto-frontend.
- **Solo una reserva activa cambia, y lo decide el servicio.** Modificar (`PUT`, sin el material),
  liberar y consumir (`POST` sin cuerpo) y cancelar (`DELETE`, que devuelve la reserva cancelada y
  pide `stock-delete`) son llamadas distintas y no se funden: la pantalla solo las ofrece en las
  filas activas porque en las demás el servicio responde 422 `RES-001`, y si aun así llega, la
  notificación lo dice. «Salida con esta reserva» es la salida de movimientos con `reservationId`:
  material, almacén y cantidad van fijos porque el servicio exige que coincidan exactamente con lo
  reservado; referencia y notas son lo que el consumo directo no lleva.
- **Un conjunto no tiene stock: su disponibilidad la calcula el servicio.** La lista de materiales
  va entera en el alta y en la modificación (la que llega sustituye a la anterior) y no puede ir
  vacía; `BomEditor` no permite dos líneas del mismo material porque añadir uno que ya está
  sustituye su cantidad. Cuántos se pueden montar en un almacén y qué componente limita es
  `GET /assemblies/{id}/availability?warehouseId` (el almacén es obligatorio porque el stock es
  por almacén): aquí no se divide nada. La disponibilidad es una consulta, así que la fila la
  ofrece con `stock-read`.
- **El historial de almacén es el de Envers en `mto-stock`, y el de mantenimiento, el de
  `mto-maintenance`, con la misma forma.** `GET /{recurso}/{id}/revisions` (materiales, almacenes,
  proveedores, proyectos, conjuntos y reservas; activos, órdenes, turnos, inspecciones y defectos),
  paginado y la más reciente primero, con `source` (`HTTP`, `MESSAGING`, `SYSTEM` o `BASELINE`, la foto inicial) y
  `correlationId` tal cual; `entity.audit` viene vacío a propósito y no se enseña. Sin revisiones
  el servicio responde 404 y `RevisionsDialog` lo dice como «sin historial todavía», no como error.
  Que un proyecto cambiado por un evento de datos maestros no deje revisión es del servicio (allí
  es SQL nativo), y se enseña lo que hay; lo mismo un activo de mantenimiento que solo ha llegado
  por datos maestros, que no tiene ninguna y da 404. La columna de acciones existe siempre: el
  historial es lectura, como la lista. En mantenimiento lo abre el botón «Historial» de cada ficha
  (y de cada fila de activos), y `MaintenanceHistory` pone la línea de cada recurso. No es la
  pestaña «Estados» de una orden o un defecto: esa es `/history`, las transiciones con su
  comentario, que el servicio guarda aparte.
- **El historial de un maestro y de un catálogo es el de `mto-configuration`, y pide dos permisos.**
  `GET /{recurso}/{id}/revisions` (los siete maestros y los 17 catálogos; `MasterClient.revisions`,
  `LovClient.revisions`), en el mismo `RevisionsDialog`, paginado en el servicio y la más reciente
  primero. El botón «Historial» de cada fila (`history-<id>`, entre las acciones propias y borrar) se
  ofrece solo con `config-audit` **y** `config-read` (`hasAllRoles`): con uno solo el servicio responde
  403. En un catálogo, la columna de acciones existe si hay algo que ofrecer (escribir, borrar o
  auditar). La línea «Como quedo» la pone `MasterHistory` por maestro (y `LovCrudView.describe` para
  una entrada): sus campos principales y los nombres de sus referencias como en su lista
  (`ReferenceCatalog`; `#id` lo que ya no está), sin separadores sueltos por lo que falta. Los nombres
  son los de hoy, también para el servicio. Una fila sin revisiones (sembrada por una migración) es el
  404 `NOT-001`: «sin historial todavía», sin aviso. Una revisión sin fila (`entity: null`) dice «Sin
  datos de la fila en esta revision», y el borrado de una entrada de catálogo, que es físico y solo
  guarda el id, «Borrada del catalogo: sus datos estan en la revision anterior». `source` es la cadena
  leída (`HTTP` o `SYSTEM`); `userId`, `requestMethod` y `requestUri` no se leen. La `entity` de una
  revisión no es un cuerpo para un `PUT` (`versionNumber` llega a `null`): desde el historial no se
  edita nada.
- **En mantenimiento, una transición solo se ofrece en su estado de origen, y la decide el
  servicio.** Los estados de cada recurso (`MaintenanceOrderStatus.canPlan`/`canAssign`/`canStart`/
  `canComplete`, `ShiftStatus.canStart`/`canClose`, `DefectStatus.isPending`...) están copiados de
  las máquinas de estado del servicio solo para no ofrecer lo que va a fallar; no se reimplementa
  ninguna otra regla. Si el estado cambió entre medias, llega su 409 `TRN-001` y se notifica con el
  diálogo abierto. Cada transición es su llamada, con su cuerpo, y no se funden. `maintenance-supervise`
  va siempre **junto con** `maintenance-write` (`hasAllRoles`): cancelar una orden, completarla con
  `force` y resolver, cerrar o descartar un defecto; `force` ni se ve sin él. Tras guardar, la ficha
  pinta lo que devuelve el servicio o relee. Asignar (y el editor de la orden) sin persona deja que el
  servicio ponga al jefe de un equipo de Recursos: aquí solo se dice en el campo
  (`OrderEditorDialog.LEADER_HINT`). Una ficha (orden, turno, inspección, defecto) que no se
  puede leer por algo que no es un 404 se queda con el motivo, «Volver a la lista» y «Reintentar»
  (`Screens.showLoadFailure`); un 404 dice que no existe y vuelve a la lista.
- **Una modificación de mantenimiento es un `PATCH` merge-patch con la versión leída.** Cada
  `*Form.toPatch(original)` compara con lo leído (`Changes`) y arma un `MergePatch`
  (`application/merge-patch+json`, RFC 7396): lo que cambió viaja con su valor, lo que se vació
  viaja a `null` y lo demás no viaja. La `version` leída va siempre: si otra persona guardó antes,
  el servicio responde 409 `CON-001` sin escribir nada, el diálogo sigue abierto con lo escrito y la
  notificación pide recargar. Qué se puede vaciar lo decide el servicio (400 `VAL-001` si no); aquí
  lo obligatorio lleva `asRequired` y nunca sale vacío. Un formulario nunca lee como vacía una
  referencia que no sabe nombrar, porque la mandaría a vaciar: `MaintenanceNames.trackRef`,
  `packageRef`, `stationRef` y `projectRef` devuelven `#id` sin nombre, nunca `null`. `MergePatch`
  rechaza antes de llamar un campo a vaciar que su record no tiene. Los equipos no se
  escriben aquí (ver más abajo). Un record de petición no lleva métodos `isX()`/`getX()`: Jackson los serializa como
  propiedades (`isEmpty()` salió como `"empty":false`); por eso se llaman `changesNothing()`. Como
  en mto-frontend, los tipos de una tarea (al modificarla y al completarla) y los seccionadores de
  un turno se comparan como conjunto, los tipos que el catálogo no trae se conservan, y quitarlos
  todos viaja como `null` (el servicio los deja vaciar), no como lista vacía.
- **Un activo sincronizado es de `mto-configuration`, pero su desactivación también es de
  mantenimiento.** Perfiles, seccionadores y aisladores llegan por datos maestros
  (`sourceService`); de ellos solo se ofrecen la descripción y el intervalo del preventivo, porque
  cualquier otro campo es 409 `AST-001`. `enabled` lo deciden dos voces que el servicio guarda por
  separado: `enabledAtSource` (lo que dice `mto-configuration`, `null` en un tramo propio) y
  `disabledLocally` (lo que decidió mantenimiento, que ningún evento deshace); el estado dice quién
  lo desactivó (`MaintenanceFormats.assetState`). Cualquier activo se desactiva aquí (`DELETE`, con
  `maintenance-delete` y confirmación; la de un sincronizado avisa de que sobrevive a los datos
  maestros), también uno que el origen ya tenía desactivado, para que siga así cuando lo reactive.
  Se reactiva (un `PUT` con `enabled=true`, con `maintenance-write`) solo lo que se desactivó aquí
  y el origen tiene activo: si no, el servicio responde 409 `AST-001` y no se ofrece.
- **Un activo se busca por su tipo, su paquete y su vía, en ese orden** (`AssetsView`), como en mto-frontend, todo en el
  servicio. Arriba, el tipo en pestañas (`assets-kinds`: todos, perfiles, aisladores de sección, seccionadores y tramos de
  vía; un tipo de activo nuevo se añade a `AssetsView.Kind`); después «Paquete» (`assets-package`) y, entre lo de ese
  paquete, «Via» y «Estacion», que hasta elegirlo no se pueden usar («Elige antes el paquete»: «TRACK 1» existe en casi
  todos). Cambiar de paquete las conserva si el nuevo las tiene y las vacía si no. Un perfil no lleva estación en
  `mto-maintenance`, así que con ellos ese filtro no sale ni viaja. Las cuatro cosas viajan en la URL
  (`?type=PROFILE&executionPackageId=4&trackId=7`); lo demás (nombre, estado, preventivo) no. «Quitar filtros»
  (`assets-clear`) sale solo si hay alguno. Una vía trae también lo que la une con otra (un aislador entre dos vías sale en
  las dos): lo decide el servicio (`trackId` de `GET /assets`).
- **Los nombres de otros servicios se piden a su servicio.** `mto-maintenance` solo guarda ids de
  vías, estaciones y paquetes (`mto-configuration`) y de materiales, almacenes y proyectos
  (`mto-stock`); `MaintenanceNames` los nombra con el token de la persona (vías, estaciones y
  paquetes una vez por pantalla, almacenes y proyectos por id y recordados mientras vive). Sin
  `config-read` o sin `stock-read` no llama a ese servicio (respondería 403): pinta `#id` y deja
  vacíos sus desplegables. Los tres perfiles de mantenimiento del realm llevan `config-read` y
  `stock-read` para esto (lo declara `mto-maintenance`), así que sus personas ven también
  Infraestructura, Catálogos, Trabajos y Almacén, en lectura.
- **Una línea de material se quita, no se cancela.** `DELETE /orders/{id}/materials/{lineId}`
  (`maintenance-delete`) libera antes su reserva en `mto-stock`; no se ofrece en una línea
  consumida ni en una orden terminada (`MAT-001`), la confirmación avisa de la liberación, y con el
  almacén caído (503 `STK-503`) la línea se queda como estaba. «Sincronizar» reintenta una línea
  `FAILED` (el almacén no respondió) o `REJECTED` (dijo que no; el motivo, en el tooltip del estado),
  o sin pedir fuera de borrador, también con la orden terminada, porque el servicio la liquida al
  reintentar; con la orden abierta, además, comprueba una `RESERVED` («Comprobar la reserva en el
  almacén»): si Almacén liberó su reserva, el servicio pide otra. Lo previsto de una línea reservada no se ofrece: el
  servicio no lo cambia. Al modificar una línea, «Previsto» y «Consumido» (los que se pueden cambiar) no se
  dejan vacíos: es un error en su campo, sin llamar y sin decir que se guardó, como en mto-frontend. Un `MAT-001` al completar la orden sugiere sincronizar o, con
  `maintenance-supervise`, completar con `force`.
- **Una línea con una petición al almacén sin respuesta no cambia lo que viaja en ella.**
  `stockRequestInDoubt` (`RESERVATION` u `OUTPUT`, enumerado tolerante) es la reserva o la salida
  que la línea mandó a `mto-stock` y se quedó sin respuesta; el servicio la repite antes de hacer
  nada más con la línea, la reintenta solo cada 5 minutos y, mientras tanto, rechaza con 409
  `MAT-001` cambiar lo previsto o lo consumido de la línea, quitarla con una salida en duda (el
  material quizá ya salió) y cambiar el proyecto de almacén de la orden. Aquí no se ofrece nada de
  eso: el estado lo dice («Fallida · Reserva sin respuesta», con el motivo y el reintento en el
  tooltip), el diálogo de la línea deja solo «admite consumir de más», la fila no ofrece «Quitar»
  con una salida (ni con una petición desconocida), y el editor de la orden, fuera de borrador,
  lee las líneas y deja el proyecto de solo lectura si alguna está en duda (si no puede leerlas,
  decide el servicio). Una reserva en duda sí se quita: el servicio la confirma para liberarla, así
  que la confirmación avisa de que pasa por el almacén aunque la línea no tenga reserva todavía.
- **Los enumerados que se leen de un servicio toleran lo desconocido.** Son los de
  mantenimiento, los de almacén (`MovementType`, `ReservationStatus`, `OriginType`), el del historial
  (`RevisionOperation`), los de los trabajos (`JobStatus`, `JobType`), los de notificaciones
  (`ActivityCategory`, `ActivitySeverity`, `ActorKind`, `AccessOutcome`) y los de recursos (también
  `QualificationKind`, `VehicleDocumentKind`, `InstrumentKind` y `AccessPointKind`, la clase de un punto de
  acceso tal como la cuenta `mto-resources`, y `AbsenceKind`, `RepairKind` y `RepairStatus`), y
  `TaskEquipment`, que solo nombra: el tipo de tarea guarda el equipo como las cadenas leídas, para que
  uno desconocido vuelva tal cual. Cada uno lleva `UNKNOWN`
  («Desconocido»), un `@JsonCreator(mode = DELEGATING) of(String)` que delega en
  `ClientEnums.parse` y `selectable()` sin `UNKNOWN` para los desplegables: un valor nuevo en el
  servicio se lee como desconocido en vez de romper la página entera, que además fallaría sin
  aviso, porque ese fallo de lectura no es un `BackofficeApiException`. Lo desconocido no abre
  nada: una reserva `UNKNOWN` no es activa; una línea de material `UNKNOWN` no ofrece ni modificar,
  ni sincronizar, ni quitar (`StockSyncStatus.isChangeable`); un trabajo en un estado `UNKNOWN` se da por terminado,
  para no consultarlo sin fin; uno de un tipo `UNKNOWN` no tiene familia, así que ni se consulta
  por separado ni se descarga; un documento de un vehículo de un tipo `UNKNOWN` se ve, pero ni se
  modifica ni se quita, y lo mismo una ausencia de una clase `UNKNOWN` y una reparación en un estado
  `UNKNOWN`. No se toca el mapper global. Quedan fuera, a propósito, los que solo
  viajan en peticiones (`AdjustmentDirection`, `RequiredAction`, `ReportFormat`) y el de los
  maestros de `mto-configuration` (`SectionInsulatorInstallationType`): el maestro se devuelve
  entero, y un `UNKNOWN` volvería al servicio como un valor que no existe; tolerarlo exigiría
  guardar la cadena original. Es lo que hace el punto de acceso a la vía: su clase y su lado son la
  cadena leída (`TrackAccessPointDto.kind`/`side`), que vuelve tal cual y se enseña cruda si no se
  conoce (`TrackAccessPointKind.labelOf`, `TrackAccessPointSide.labelOf`); el editor la ofrece además de
  las conocidas.
- **Un `LocalDate` en un `@HttpExchange` lleva `@DateTimeFormat(iso = DATE)`** (y un `YearMonth`,
  `pattern = "yyyy-MM"`): sin él sale con el formato corto de la máquina y el servicio responde 400.
  Los `Instant` viajan en ISO sin nada, con `:` codificado.
- **Un informe se ve en pantalla y su fichero se descarga a través de esta aplicación.**
  `ReportClient` pide cada informe por su ruta en JSON (lo que se pinta, con los nombres) o con
  `format=xlsx|pdf` como fichero, que `Downloads` sirve con `DownloadHandler` (primera regla). Los
  enlaces aparecen tras consultar y descargan esa consulta, fijada en un record, aunque luego
  cambien los filtros: exportan lo que se ve. Las cifras son del servicio: el avance llega como
  fracción (`0.4500`) y solo se pinta como porcentaje; aquí no se suma nada. El parte de un turno
  trae debajo de las tareas las inspecciones registradas en él (`ShiftReportPanel`, con su botón para
  abrir cada una) y su recuento del servicio; `inspectionsRecorded` es un `Integer` para que un
  servicio anterior se lea igual.
- **El panel de mantenimiento pinta las cifras de `mto-maintenance`, y aquí no se suma nada** (`mantenimiento/panel`, «Panel»,
  con `maintenance-read`; `OverviewClient.dashboard`, `GET /reports/dashboard`), como en mto-frontend.
  - Se mira toda la obra, un paquete o una vía («Global», «Por paquete», «Por via»: pasar a uno elige el primero) en un
    periodo: por defecto este año, uno de los de siempre o dos días a medida. Lo elegido viaja en la URL
    (`?executionPackageId=4&trackId=7&period=LAST_YEAR`, o `from` y `to`), igual en las dos aplicaciones: uno con nombre viaja por
    su nombre, para que el enlace de «este mes» siga siendo el de este mes, y sus días se calculan en la zona del navegador.
  - Seis cifras y siete gráficas; un paquete lleva a sus vías y una vía, a su mapa, con el mismo periodo. Las gráficas son
    componentes HTML y un SVG, sin Charts ni ninguna librería: cada cifra va escrita al lado de su marca, y los colores
    (`OverviewColors`, los de los informes de `mto-maintenance` y los de mto-frontend) **nunca van solos ni son el color de un
    texto**. Todo texto que entra en un SVG va escapado.
  - El estilo de los dos paneles, `src/main/frontend/dashboard/dashboard.css`, y el del mapa, `overview/overview.css`, son **una
    copia** de los de mto-frontend, tal cual: no se editan aquí. Lo que solo es de esta aplicación (los botones que se quedan
    pulsados, las descargas) va en el `controls.css` de cada carpeta.
- **El mapa de mantenimiento dibuja cada vía con lo que tiene revisado y sus defectos** (`mantenimiento/mapa`, «Mapa»;
  `OverviewClient.map`, `GET /reports/map`), como en mto-frontend. Dónde va cada cosa (`position`, sobre los postes de su vía en
  su orden) lo dice el servicio.
  - Arriba, una cinta por vía, un trozo por poste del color de su estado y encima sus defectos: llenos los abiertos y huecos los
    resueltos, del color de su gravedad. Pulsar una lleva allí el dibujo de abajo.
  - Abajo, un trozo de doce postes **con el dibujo del esquema de vía**: el mismo `SchematicDrawing`, con un `SchematicOverlay`
    que dice de qué color va cada cosa, si se atenúa, si es la elegida y su marca (`SchematicMarks` las pinta). El esquema se
    pide a `mto-configuration` (con `config-read`); sin él, o si falla, el dibujo sale igual con lo que sabe mantenimiento, sin
    aviso. Se abre por el defecto abierto más grave de los que casan. Pulsar algo cuenta debajo cómo va, cuándo se revisó, cuándo
    toca y sus defectos con sus enlaces. Lo que no se sabe dónde va se dice aparte.
  - Lo que se pulsa dentro del SVG llega al servidor por **un** oyente del DOM en su componente (`SchematicOverlay.PICKED`, la
    clave de `data-pick`), nunca con uno por elemento; las marcas son botones, y con Enter o Espacio el foco vuelve a la misma.
  - **Los filtros no quitan nada**: estación, tipo de activo, estado, defectos, gravedad y KP viajan al servicio y en la URL, y lo
    que no casa (`matches: false`) se atenúa. Sin paquete en la URL se abre por el primero; «Todos los paquetes» se elige
    (`executionPackageId=all`). Un KP viaja en metros y sin exponente (`QueryValues`).
  - «Cartografico» (`view=geo`) pinta lo mismo sobre el mapa de Infraestructura: el elemento recibe la respuesta de mantenimiento
    (`GeoMap.setMaintenance`, `GeoMapMaintenance`) y la reparte `geoMapMaintenance.js`, que es parte del núcleo copiado.
  - Los dos se descargan en PDF, para imprimir, y en Excel, con sus gráficas, tal como se ven (la misma consulta con `format`,
    `ReportDownloads`); el fichero lo hace `mto-maintenance` y va en inglés, como los demás informes.
  - **Un paquete, una vía y una estación se dicen siempre por su nombre** (`OverviewNames.complete`). Los da mantenimiento, que los
    guarda de `mto-configuration`; el que no tenga (nulo), se completa al leer la respuesta con el de `mto-configuration`
    (`ReferenceCatalog.packageNamed`, `trackNamed` y `stationNamed`: el nombre a secas, sin el paquete detrás), que solo se consulta
    si falta alguno, y solo lo que tampoco se sabe así (sin `config-read`, o un maestro borrado) se dice con su id. Nada de lo que
    se dibuja lo pregunta. Los ficheros solo llevan los nombres que guarda mantenimiento: una instalación de antes los recibe, con
    el orden de los postes, republicando «Todo» una vez.
- **Una tarea abierta se quita del turno y vuelve a su orden**, como en mto-frontend
  (`ShiftTasksPanel`, «Quitar del turno»: `POST /shifts/{id}/tasks/{taskId}/unassign`, con
  `maintenance-write` como asignar). Se ofrece con el turno planificado o en curso
  (`ShiftStatus.isOpen`), sin confirmación porque se deshace asignándola otra vez; una terminada o
  cancelada se queda, porque es lo que se hizo en el turno. Es lo que pide el 409 `SHF-001` de quitarle
  una vía o pasarlo a parcial con una tarea que dejaría de caber. La pestaña «Perfiles» del turno
  filtra siempre por un estado (un `Select` que no se vacía, empezando en «Completada»): sin él, el
  servicio da los completados, y un «todas» vacío habría enseñado solo esos.
- **Un activo que une dos vías se trabaja desde un turno de cualquiera**, como en mto-frontend.
  `AssetSummaryDto` trae `connectedTrackId`, y `tracks(respaldo)` da sus vías: completar desde la
  orden busca los turnos en curso de las dos en una sola llamada (`ShiftFilter.trackIds`, que viaja
  como `trackId` repetido), y el alta de una inspección ofrece los trabajados (en curso o cerrados,
  `ShiftStatus.recordsInspections`) de las dos; otro activo vacía el turno elegido. Que el turno le
  vale lo dice el servicio (409 `SHF-001`).
- **Una orden preventiva es de un solo EP y genera en varias de sus vías**, como en mto-frontend
  (`GenerateTasksDialog`). Cada fila es un tipo de activo (perfiles, aisladores, seccionadores) en un
  sitio: el tramo de la orden, otro tramo, una vía con KP opcionales, una estación, todo el EP o
  activos elegidos, con sus propios tipos si se quiere. Los desplegables solo ofrecen lo del EP de la
  orden (`MaintenanceNames.tracksIn`/`stationsIn`, que salen de `ReferenceCatalog`, y los activos con
  `MaintenancePickers.asset/assets` filtrados por EP), porque lo de otro EP va en otra orden; sin EP
  solo cabe el tramo de la orden. Si todo es el tramo de la orden sin tipos propios viaja la petición
  de siempre (`GenerateTasksRequest.ofSection`, `{}` o `assetTypes`); si no, una `GenerationSelection`
  por fila. «Previsualizar» manda `dryRun` y pinta lo que diría el servicio de cada activo
  (`GenerationOutcome`, tolerante); cualquier cambio la borra. Qué se salta (ya en la orden, en otra
  orden abierta, de otro EP, sin tipo de tarea) y los tipos por defecto (RG-03 y RP-02 en un aislador,
  y RG-04 y RP-03 si tiene agujas; RP-07 en un seccionador, y RP-06 con motor, `DisconnectorDrive`, y
  RG-06 en una autoválvula) los decide el servicio. Los recuentos nuevos de
  `GenerateTasksResultDto` son `Integer` y listas, para que un servicio anterior se lea igual. Se ofrece
  en una orden en borrador o planificada sobre un tramo o con EP: una sobre un aislador o un
  seccionador también genera.
- **«Sacar a la persona» son tres llamadas en ese orden, y no se funden en una.** Desactivar
  solo bloquea el siguiente login; cerrar las sesiones no cierra las offline, y de sus tokens solo deja
  sin renovar los emitidos antes de ese segundo (fija el `notBefore` del usuario); únicamente cerrar la
  sesión offline lo revoca se emitiera cuando se emitiera: es lo que el README de `mto-users` deja
  explícitamente en manos del cliente. `TakeOut.run` hace `PATCH /enabled {false}`,
  `DELETE /sessions` y `DELETE /offline-sessions`, para en el primer `BackofficeApiException` y
  devuelve lo hecho y el paso que falló; el botón pide `users-write` **y** `users-sessions-write`
  (`hasAllRoles`). No es una regla nueva de negocio: es la orquestación documentada allí.
- **El correo de acciones ofrece lo que el servicio va a aceptar.** `mto-users` pide `users-write`
  para mandarlo y, si lleva una acción que pone una credencial (`UPDATE_PASSWORD` o `CONFIGURE_TOTP`,
  `RequiredAction.touchesCredentials()`), además `users-password-reset` (403 `AUTH-403`): un enlace así
  es restablecer la credencial por correo. El botón sigue pidiendo `users-write`;
  `ExecuteActionsEmailDialog` ofrece esas dos solo con los dos permisos (`hasAllRoles`,
  `RequiredAction.forActionsEmail`), lo dice en la ayuda del campo a quien no los tiene, y no marca
  nada de partida. Si aun así llega el 403, se dice como cualquier otro, con el diálogo abierto. El
  alta de un usuario no cambia: sus acciones al entrar no mandan correo.
- **Sobre una cuenta de servicio y sobre uno mismo no se ofrece lo que `mto-users` rechaza.** Tener el
  permiso no basta: el servicio no admite dos objetivos, y lo dice con un 403 propio, distinto de
  `AUTH-403` (README de `mto-users`, «Sobre quién no se actúa»). Como en mto-frontend:
  - **Una cuenta de servicio solo se lee** (`USR-SVC-403`). Lo dice el usuario leído, `serviceAccount`
    (`UserDto.isServiceAccount()`; un `Boolean`, porque un servicio anterior no lo manda: sin la clave no
    lo es, y aquí no se adivina por el nombre). Su fila dice «Cuenta de servicio» en la columna «Nombre»
    y solo abre la ficha; la ficha lo dice bajo el título («Cuenta de servicio: solo lectura…») y no
    ofrece modificar, activar o desactivar, contraseña, correo de acciones, «sacar a la persona» ni
    borrar; sus cuatro pestañas se leen (sin asignar ni quitar perfiles o roles, sin cerrar sesiones,
    sin quitar credenciales, y sin pedir los catálogos).
  - **Nadie cambia sus propios permisos ni se saca a sí mismo** (`USR-SELF-403`). «Uno mismo» es el
    `sub` de la sesión (`CurrentPrincipal.subject()`/`isSubject(id)`: el del ID token, que es el del
    access token y el `id` con el que `mto-users` lista a la persona; nunca el nombre). Su fila no
    ofrece desactivar ni borrar; su ficha, tampoco, ni «sacar a la persona» (su primer paso es
    desactivar), y sus pestañas de perfiles y de roles se leen con una línea que lo explica
    (`UserDetailView.OWN_PERMISSIONS_HINT`). Lo demás sigue: modificar sus datos, activarse (el botón
    solo sale si está desactivado), la contraseña, el correo de acciones, cerrar sus sesiones y quitar
    una credencial.
  - **El prefijo `service-account-` está reservado en el alta** (`UserDto.isReservedUsername`, sin
    distinguir mayúsculas): el formulario lo dice en el campo y no llama.
  - Si aun así llega el 403 (una fila leída antes, un servicio anterior), `UiErrors` no lo dice como
    «no tienes permiso»: «Una cuenta de servicio no se modifica desde aqui: se administra con el
    realm.» y «Nadie cambia sus propios permisos ni se saca a si mismo: tiene que hacerlo otra
    persona.», cada uno con el detalle del servicio, y con el diálogo abierto. Ninguno pide recargar.
    No es una regla nueva de negocio: es no ofrecer lo que va a fallar.
- **La campana y la bandeja son de la persona, y a quién va cada aviso lo decide el servicio con el
  token.** `mto-notification` resuelve al leer, por usuario, perfil y rol de cliente, qué
  notificaciones son mías; aquí no se filtra por nadie ni se cuenta nada: el contador es el de
  `GET /inbox/unread-count`, acotado (`capped` → «100+»), pedido al entrar y cada 30 s desde
  `SharedPolling` (`InboxBell.REFRESH_PERIOD`) con `CurrentPrincipal.callAs` + `UI.access()` (con
  la pestaña oculta no se pide: `PageVisibility`), y
  un fallo al pedirlo deja el número como estaba sin notificar nada (cada 30 s y por cada
  pantalla abierta, un aviso sería ruido; la bandeja lo dirá al abrirse). La campana existe solo
  con `notification-inbox`, que llevan todos los perfiles del dominio. La bandeja abre con las no
  leídas (`unread=true`), porque el estado de lectura es de cada persona y el servicio no ordena
  por él; abrir una notificación (la fila o su flecha) la marca como leída **antes** de seguir su
  enlace, y si el servicio dice 404 `NTF-404` (ya no es mía) se notifica y no se abre nada;
  «Marcar todas como leídas» es `POST /inbox/read-all`, que va hasta la más reciente visible, no
  hasta ahora. El enlace es una ruta de esta aplicación que ponen las reglas del servicio
  (`/mantenimiento/ordenes/{id}`, `/actividad?category=SYSTEM`, `/actividad/accesos?username=`):
  `NotificationLinks` la navega con sus parámetros. Qué es un destino lo dice
  `NotificationLinks.target`, con la regla de mto-frontend: una ruta empieza por una sola barra, un
  `http(s)` se abre en otra pestaña con `noopener`, y cualquier otra cosa no lleva flecha.
  `ActivityView` y `AccessView` ponen a cero sus filtros al entrar (la pantalla puede estar ya
  abierta con otros) y aplican los que llegan en la URL.
- **Los accesos tienen su permiso aparte, y el registro nunca los enseña.** `actividad/accesos`
  pide `notification-access-read`, que no viene con `notification-activity-read` ni al revés (un
  permiso nunca implica otro, como en el servicio), porque un acceso lleva usuario e IP. El
  registro no ofrece `ACCESS` como categoría (`ActivityCategory.selectableForActivity`): el
  servicio lo rechaza con 400, y una notificación de un acceso no ofrece su línea del registro
  (sería un 404 `ACT-404`). Una IP se busca entera (`AccessView.isIpLiteral`, la regla de
  mto-frontend): a medio escribir no se pide nada. El registro pide la línea a su id para enseñar
  su `payload`, que la lista no trae; si ya no existe (`ACT-404`), su diálogo lo dice dentro, con su
  referencia y sin aviso (`EventDetailDialog.openActivityEvent`), como en mto-frontend. Los tipos, los orígenes y los sujetos se escriben enteros y se
  comparan en el servicio: el catálogo de tipos es suyo y aquí no se copia. Lo fundido (el evento
  de administración de Keycloak que ya cuenta el de `mto-users` del mismo cambio) solo viaja como
  `includeSuperseded=true` cuando se pide. Una línea se enseña entera en `EventDetailDialog`, con
  su `payload` tal cual lo dejó la lista blanca del servicio: aquí no se interpreta nada.
- **La administración de notificaciones es la de `mto-notification`, y lo que admite cada cosa lo dice
  el servicio.** `NotificationAdminView` (`notificaciones/administracion`, con `notification-admin`, que
  llevan `mto-notification-admin` y `mto-ops`; en el menú cuelga de la bandeja, el nodo del grupo
  «Notificaciones») tiene cinco pestañas `LazyPanel`: cada una pide sus datos la primera vez que se abre
  y con su «Actualizar», sin sondeo.
  - **Fuentes** (`GET /admin/sources`): el inbox por fuente y estado, el lector de Keycloak (hasta dónde
    leyó, quién lo tiene arrendado, su último error), las ráfagas abiertas y las entregas por estado. Las
    cifras son del servicio; un estado de entrega nuevo se enseña con su clave.
  - **Mensajes muertos (DLQ)** (`GET /admin/dead-letters`): `messages: null` es «Sin cola en el broker»,
    y `enabled: false`, RabbitMQ apagado en el despliegue, que se dice sin tabla ni acciones. «Mirar» y
    «Reprocesar» se ofrecen solo donde hay mensajes (`QueueDto.hasMessages`): sin cola sería el 409
    `SRC-409`. «Mirar» pide los primeros 20 (`GET /dead-letters/{source}?max=20`) y enseña lo que hay,
    nunca el cuerpo; si falla, se avisa y no se abre nada. «Reprocesar»
    (`POST /dead-letters/{source}/reprocess?max=`) dice en su diálogo qué va a pasar, pide de 1 a 100 (20
    de partida; fuera de rango no se llama), enseña en el mismo diálogo el resultado (pedidos, sacados,
    procesados, duplicados, fallidos, cuántos quedan, por qué paró y qué fue de cada mensaje) y relee las
    colas; un error se dice con el diálogo abierto. Nada lo repite solo.
  - **Entregas** (`GET /admin/deliveries`): paginadas, filtradas (estado, canal escrito entero y
    notificación por su id, que a medias no pide nada) y ordenadas en el servicio, con `createdAt,desc`
    de partida y de desempate (el servicio no ordena por el id). «Reintentar» solo en una fallida o una
    omitida (`DeliveryStatus.canRetry`, copiado del servicio; lo demás sería su 409 `DLV-409`), sin
    confirmación, y la lista se relee salga bien o no.
  - **Reglas** (`GET /admin/rules`): de solo lectura (se cambian en el YAML del servicio), enteras, con
    filtro local sin mayúsculas ni tildes.
  - **Avisos manuales**: el correo de prueba (`POST /admin/test-email {to}`, 202) exige una dirección
    con forma de email; el aviso general (`POST /admin/broadcasts`, 201) ofrece solo lo que el servicio
    acepta (las cuatro clases de audiencia de `AudienceKind`, una por línea como `CLASE:clave`; los dos
    canales de `BroadcastChannel`; las tres gravedades), comprueba lo evidente antes de llamar (título,
    al menos una audiencia bien formada, al menos un canal, un enlace que la bandeja sepa seguir) y **se
    confirma antes de enviarse**, diciendo a quién va y por dónde: llega a personas de verdad. Lo vacío
    no viaja. Los errores del servicio van a su campo (`ServerValidation`), con el diálogo abierto; tras
    enviar, las entregas se releen si su pestaña ya se abrió.
  - Sus códigos se dicen por lo que son, sin pedir recargar: `DLV-404`, `DLV-409`, `SRC-404`, `SRC-409`
    (con el detalle del servicio), `SRC-503` y `NTF-422` (con su detalle).
- **Una lista paginada en el servidor pide una vez cada página** (`LazyPages`). Vaadin pide por
  separado el recuento y la página (`setItems(fetch, count)`), y los servicios devuelven las dos
  cosas en la misma respuesta: el recuento pide la primera página con el tamaño y el orden del Grid
  (su consulta no trae el orden: se lee de `getBackEndSorting()`) y la guarda hasta el final de esa
  ida y vuelta (`beforeClientResponse`), para la petición de página que la sigue. Un fallo se
  notifica una vez y deja la lista vacía hasta que se vuelva a pedir, y nunca se pinta una página
  vieja. La usan todas las listas perezosas, y `RevisionsDialog` lee su 404 como una página vacía.
- **Una fila se abre con doble clic o con su botón; un clic no abre nada** (`RowActions`), como en
  mto-frontend: el clic sirve para seleccionar o copiar, y el botón, con el nombre de la fila en su
  tooltip («Abrir MO-000012»), es lo que llega con el teclado. Las pestañas Defectos e Inspecciones
  de una orden solo llevan el botón, y los miembros de un perfil o de un rol, el usuario como enlace.
  Lo que es elegir y no abrir (los catálogos de perfiles y de roles, las plantillas, los bajo mínimo)
  sigue con su clic.
- **Los números se comprueban antes de llamar como en mto-frontend, con la columna del servicio**
  (`Numbers`). Una cantidad de almacén o de mantenimiento es `numeric(19,6)`: 13 enteros y 6
  decimales, mayor que cero en un movimiento, una reserva, una línea de conjunto o el material de una
  tarea, y cero o más en el stock mínimo y en las líneas de material, también al modificarlas. Un KP
  de mantenimiento y una medida de checklist llevan signo y son `numeric(12,3)`; el KP final de un
  defecto puede ser el inicial, nunca menor. En infraestructura, el vano, las alturas, el viento y
  los KP de agujas y aisladores no son negativos; lo que va en mm del perfil y el descentramiento son
  enteros, la longitud de un paquete son solo cifras y el KP del perfil, y el propio de un seccionador
  sin poste, viajan recortados y con signo (un poste de antes del origen de la kilometración va en
  negativo, como admite `mto-configuration`; 14 caracteres como mucho, contados después de recortar: el campo no
  lleva máximo, porque el navegador cortaría lo escrito en silencio y se guardaría otro KP; lo que no cabe
  es un error en el campo, «Como mucho 14 caracteres», como en mto-frontend). Un punto de acceso a la vía lleva su KP sin signo con 9 enteros y 3
  decimales (`Numbers.infrastructureKp`), sus toneladas sin signo con 5 y 3 (`tonnes`) y sus coordenadas
  en su rango con 6 decimales (`coordinate(90)`, `coordinate(180)`, las mismas que una ubicación de
  `mto-resources`), y las dos juntas o ninguna: se marca la que falta («Con la latitud va tambien la
  longitud», y al revés), como el 400 del servicio. Lo demás (un
  rango, una regla de negocio) lo decide el servicio. El `Binder` aplica antes que nada la
  comprobación propia del campo (su mínimo y lo que no sabe leer), así que un `IntegerField` con
  mínimo lleva su mensaje (`Numbers.atLeast`); en un diálogo sin `Binder`, `Numbers.check` hace lo
  mismo, porque lo que el campo no sabe leer lo da por vacío y viajaría como «vaciar»: borraría la
  medida guardada.
- **El menú no es una guarda.** `MainLayout` esconde lo que la persona no puede abrir; quien manda
  es `@RolesAllowed` en la vista y el 403 del servicio. Dentro de una vista pasa lo mismo: los
  botones de `LovCrudView` siguen los permisos del servicio (`config-write`+`lov-manage` para crear
  y modificar, `config-delete`+`lov-manage` para borrar, `config-import`+`lov-manage` para los
  lotes) con `AuthenticationContext.hasAllRoles`, y un 403 igualmente se traduce a notificación.
- **«Abrir en mto-frontend» lleva a la misma pantalla allí** (`MainLayout`): la ruta en la que se
  está, con su query (`afterNavigation`), sobre `app.frontend.url`, en otra pestaña con
  `noopener noreferrer`. La query va sin el `continue` con el que Spring Security vuelve del login
  a la URL pedida (`MainLayout.SAVED_REQUEST_PARAMETER`): es suyo, no de la pantalla. Sin
  dirección, o sin `http(s)://`, la barra no lo ofrece (`FrontendProperties.linkTo`). Las dos
  aplicaciones entran por el mismo SSO de Keycloak, y la SPA tiene el enlace de vuelta.
- **Una vista por familia de endpoints, no por recurso.** Los 17 catálogos comparten controlador
  base y DTO en `mto-configuration`; aquí son una `LovCrudView` con el recurso en la ruta. Un
  catálogo nuevo allí es una constante más en `LovResource`, nada más.
- **Una entrada de catálogo se modifica con el `versionNumber` que se leyó.** Es el bloqueo
  optimista de `mto-configuration`: `LovForm.toDto(existing)` y el lote de activar o desactivar
  parten de la fila leída, así que la versión viaja sin que nadie la toque, y el alta no la lleva.
  Tras guardar, la vista relee el catálogo, y la siguiente modificación lleva la versión nueva. Si
  otra persona guardó antes, el servicio responde 409 `CON-001` sin escribir nada (en un lote, una
  sola entrada vieja rechaza el lote entero); el diálogo sigue abierto con lo escrito y la
  notificación pide recargar. La pantalla no compara versiones: eso lo decide el servicio. El
  `PUT` sustituye la entrada, así que viaja entera: lo que `LovDto` no modela (`drawingNumber`, el
  tipo de los tres catálogos que lo tienen) cae en `extras` y vuelve tal cual. En esos tres
  (`LovResource.Parent`: cimentaciones, cimentaciones de anclaje y pórticos) el tipo se elige en el
  editor y en el alta múltiple y viaja por su id. El catálogo se ordena en orden natural y se
  filtra sin mayúsculas ni tildes (`TextMatching`), como en mto-frontend.
- **La validación de negocio vive en el servicio.** El formulario solo exige lo evidente (código y
  descripción obligatorios, longitud de columna) y vuelca `errors[{field, code, message}]` campo a
  campo con `ServerValidation`. Un `code` repetido llega como 409 `BUS-002` y un cuerpo sin `code`
  como 400 desde que `RestExceptionHandler` los mapea (antes eran 500).
- **El error de un maestro llega con la ruta de su campo, y ninguno se pierde.** `mto-configuration`
  dice el `field` de cada error de un 400 `VAL-000` como ruta desde la raíz del cuerpo (también el
  `BUS-001` de una referencia a catálogo informada que no existe), y
  `ServerValidation.applyWithPaths`, que usa `MasterEditorDialog`, lo lleva al primer sitio que case,
  igual que `applyServerErrors` de mto-frontend: el campo del `Binder` (`poleType` marca su
  desplegable); el campo de la lista, si es un elemento de una lista de valores (`sectionings[1]`; esto
  vale para cualquier `ServerValidation.apply`); la tabla de hijos del editor (`childErrors()` del
  editor → `ChildrenEditor.showErrors`: las ménsulas de un perfil, las agujas de un aislador), debajo
  de ella, con su fila y el campo **tal como lo nombra el servicio**, sin traducir la ruta («Fila 2 ·
  cantileverType: …», «Fila 1 · steadyArm.steadyArmType: …»), que se borra al tocar la lista o al
  volver a guardar; y lo demás, la notificación con su ruta delante
  (`disconnectors[0].connectedTrackId: …`), con el diálogo abierto. Un lote rechazado (`[1].code` en
  el alta múltiple de un catálogo) se notifica igual: «Datos no validos: [1].code …» (`UiErrors`).
- **Un maestro se edita sobre la fila leída y se devuelve entero** (`README_API.md` §4 de
  `mto-configuration`: lee, modifica sobre lo leído, devuélvelo entero). Por eso los DTO de
  `client/dto/master` son clases mutables y no records, y por eso tienen lo que un DTO «solo con
  las claves que usa la UI» no tendría: `extras` (`@JsonAnySetter`/`@JsonAnyGetter`), que devuelve
  tal cual lo que el servicio mandó y aquí no tiene campo, y `forgetChildren()`, que pone a `null`
  las colecciones de hijos que el editor no toca porque para el servicio `null` es «no digo nada»
  y una lista vacía u omitida borra a los hijos. Esas clases **no** llevan
  `@JsonInclude(NON_NULL)`: el `null` tiene que viajar. `versionNumber` vuelve como se leyó: es el
  bloqueo optimista, y un cambio concurrente llega como 409. Se edita una **copia** de la fila
  (por Jackson, para que lleve los `extras`), para que cancelar o un rechazo del servicio no
  cambien lo que enseña el Grid. Un poste admite varios seccionadores (`V29` de `mto-configuration`):
  `profiles.disconnectors` (por nombre) y `profiles.disconnector` (el primero, que el servicio sigue
  mandando) se enseñan de solo lectura, todos (`ProfileEditor.disconnectorsText`), y vuelven como se
  leyeron: `mto-configuration` los ignora al escribir un perfil (#31), y el vínculo se cambia desde
  Seccionadores, con el `profileId` de cada seccionador. Sin `disconnectors` (un servicio anterior),
  `disconnector` es la lista de uno (`ProfileDto.disconnectorsOnThePole`). Vaciar una referencia opcional a catálogo de un
  perfil viaja como `{}` (`ProfileEditor.CLEARED`), porque `null` es «no la toques»; la que nadie
  tocó vuelve como se leyó.
- **Borrar un maestro dice lo que pasa, y una vía se puede borrar entera.** Borrar es lógico. La
  confirmación de cada maestro (`MasterView.deleteConsequences`, por vista) dice lo que el servicio va
  a hacer: un perfil se lleva sus ménsulas y los brazos de ellas, y un aislador, sus agujas; y un
  maestro del que cuelga algo vivo (un paquete con vías o estaciones, una estación con vías enlazadas,
  seccionadores, aisladores o accesos, una vía con perfiles, seccionadores, aisladores o accesos, un
  perfil con seccionadores en su poste) no se borra: el servicio responde 409 `BUS-002` con
  `dependents` sin escribir nada, y se notifica su detalle (qué cuelga y cuánto), con la lista como
  estaba. Para eso una vía tiene **«Borrar la via entera»** (`TracksView`, `delete-whole-<id>`, detrás
  de «Borrar» y con su mismo permiso, `config-delete`; `MasterView.addDeleteActions`):
  `TrackClient.deleteWhole`, `DELETE /tracks/{id}?cascade=true`, sin cambiar el borrado normal. Su
  confirmación (`TrackWholeDeleteDialog`) dice qué se lleva (la vía, sus perfiles con sus ménsulas y
  sus brazos, sus seccionadores, sus aisladores con sus agujas y sus accesos a vía), que no se deshace
  y que puede tardar, y su botón no se activa hasta escribir el nombre de la vía y se deshabilita al
  pulsarlo. Al acabar bien se avisa («Borrada la via entera …»); si algo de otra vía la usa, el
  servicio no borra nada y su 409 `BUS-002` lo dice con su detalle. Salga bien o no, la confirmación se
  cierra y la lista se relee: de una respuesta que no llegó (el gateway corta a los 15 s) no se sabe si
  el servicio terminó. Como en mto-frontend.
- **Las listas de maestros se paginan en el servidor.** `MasterView` pide cada página a
  `POST /{recurso}/filter` con `page`, `size`, `sort=campo,asc` y `searchText`; sin orden elegido
  `sort` no viaja y ordena el servicio (por eso es opcional en `MasterClient.filter`); el recuento es
  `totalElements`. Nada de `findAll` en memoria como en los catálogos: los perfiles son miles.
  Las filas de paquetes, estaciones y vías llegan sin hijos y los filtros booleanos solo filtran
  si vienen; las dos cosas se arreglaron en `mto-configuration` para esta fase, no aquí.
- **El esquema de una vía es una proyección del servicio, cacheada allí.** `GET /tracks/{id}/schematic`
  de `mto-configuration` devuelve en una llamada lo justo para dibujar (los perfiles en el orden
  físico con sus ménsulas y sus seccionadores, `disconnectors`, cada uno con la vía que maniobra si no
  es la del poste y la otra vía si pone dos en paralelo, los aisladores, las estaciones y, en
  `stationZones`, el tramo de KP de cada estación que sitúa por lo suyo en la vía), y
  `SchematicDrawing` solo reparte lo que llega y **escapa todo texto** antes de meterlo en el SVG
  (`Svg` vuelca la cadena en `innerHTML` tal cual). Nada se ordena, suma ni interpreta aquí; si el
  dibujo necesita otro dato, se añade a la proyección en el servicio. La columna de acciones de
  `MasterView` existe siempre, también para quien solo lee, porque el esquema es lectura
  (`addRowActions`); modificar y borrar siguen tras sus permisos. Va fija a la derecha (`setFrozenToEnd`),
  como en mto-frontend: con muchas columnas (Perfiles) la tabla se desplaza en horizontal, y un botón que
  queda cortado en el borde no se puede pulsar.
- **El esquema de una vía es en planta, como el layout, y no pisa ningún texto**, con las mismas cuentas
  que `schematicLayout.js` de mto-frontend (`SchematicDrawing.layout`). La catenaria vista desde arriba: la
  vía en horizontal con sus dos carriles y el hilo de contacto en zigzag (lo que se aparta en cada ménsula
  sale de su `stagger`, en cm, `staggerOffset`: 3 cm por px, hasta 12, hacia el poste el negativo; la segunda
  ménsula de dos postes seguidos, otro hilo a trazos, como en un solape). Los postes van debajo de la vía
  (`sideOf`): el maestro no dice a qué lado está cada uno, y `railPoleDistance` es un desnivel, no un lado; el
  reparto sabe ponerlos a los dos (`SchematicDrawing.layout(esquema, sideOf)`). Cada poste, con sus ménsulas hasta el hilo y, hacia fuera,
  sus seccionadores (el interruptor de la leyenda, uno tras otro) y su bloque, con el código junto a la vía
  como en el layout y cada dato en su fila (`POLE_ROWS`: código, KP en km+m, `kpLabel`, como `formatKp` de la
  SPA, tipo, ménsulas, la altura del hilo de cada una en m, «Alt. 5.3 / 5.25 m», y su descentramiento en cm con
  signo, «Desc. +20 / -20 cm» (`heightsLabel`, `staggersLabel`), seccionamientos y estado; detrás, una fila por
  seccionador), alineada con la de los
  demás postes de su lado. Dos postes del mismo lado se separan hasta que caben sus bloques fila a fila
  (aunque haya otro del otro lado entre ellos); a los dos lados no se estorban. Entre dos postes, en azul, el
  vano («(52.5)», `spanLabel`), en una fila junto a la vía del lado de los postes. Un KP va a su vano entre sus
  vecinos, y de los que lo contienen, al más corto (`insulatorSlot`): en una vía con la kilometración reiniciada (la
  TRACK 1 del EP11 salta del 17+967 al -0+077.96) el salto lo contiene casi todo y se lo comía. Un tramo de más de
  `JUMP_SPAN` (1.000 m) entre dos postes no es un vano y no contiene nada; lo que no cae en un vano es de la vía a
  `NEAR_END` (500 m) como mucho del primer poste o del último, y si no, `outside`: no es de esta vía. Las mismas cuentas
  que `TrackSchematicService.TrackLine` de `mto-configuration`. Un aislador está en su KP si es de esta vía y, si tiene
  agujas en ella, a `SWITCH_REACH` (300 m) como mucho de una (`insulatorPlace`); si no, el de conexión de vías, en su
  aguja de esta vía; y si tampoco (en una vía de estación con su kilometración propia, su KP y su aguja pueden ser los de
  la vía principal), detrás del último poste, más tenue, con la rama a trazos y «Fuera de esta via · KP …» en su rótulo.
  Lo de antes del primer poste, lo de después del último y lo de fuera se reparte en su sitio, cada uno bajo su rótulo,
  y no se apila (`whatIsNotOfTheKilometrageOfTheTrackGoesToItsSwitchOrFadedBehindTheLastPole`). El aislador en vía
  (`IN_TRACK`, o sin tipo) es una doble barra sobre la vía en su KP; el de conexión de vías (lo que no es `IN_TRACK`,
  `isBranch`) es una rama azul que sale de la vía en su aguja de esta vía y sube en diagonal hacia la otra
  (`insulatorBranch`: de aguja a aguja, `BRANCH_RISE`), con el aislador, dos trazos rojos, cortándola en su KP; los dos
  de una diagonal doble se cruzan sin caer uno encima del otro. Su rótulo va al otro lado (el de menos postes), por
  encima de las ramas, una línea
  por dato, dentro de su vano y lo más cerca de su marca sin pisar al de al lado (`spreadLabels`), con su
  línea de llamada; el vano crece hasta que caben. Cada estación que el servicio sitúa (`stationZones`: de lo primero
  a lo último de lo suyo a lo largo de la vía, solo con lo que cae en su kilometración) es una
  banda rosa sobre la vía, con su nombre («NET · Netanya») arriba, en filas que no se pisan; la que no se
  sitúa, y las de un servicio anterior, solo salen en el resumen. La letra es monoespaciada, así que el ancho
  de un texto sale de sus caracteres (`textWidth`), cada `<text>` lleva su `font-size` y su `text-anchor` como
  atributos y todo texto lleva un halo. Una prueba dibuja una vía apretada, con sus estaciones, y comprueba que no se tocan las cajas de sus textos ni las de los postes y los seccionadores
  (`noTextOfTheDrawingStepsOnAnotherEvenOnACrowdedTrack`). La ventana ocupa casi toda la pantalla
  (`min(96vw, 110rem)`) con desplazamiento en las dos direcciones, y el dibujo se ve a su tamaño real, de la
  mitad al doble («Alejar», «Acercar», «Tamano real», `schematic-zoom-*`) o ajustado al ancho
  (`schematic-fit`, `SchematicDrawing.FIT`).
- **Los perfiles se eligen por paquete y por vía, y cada uno abre su ficha** (`ProfilesView`), como en mto-frontend.
  Arriba, «Paquete» (`profiles-package`, `executionPackageId`), «Via» (`profiles-track`, `trackId`; con un paquete
  elegido, entre las suyas, y cambiar de paquete la conserva si el nuevo la tiene y la vacía si no, con una sola
  petición) y «Estado», todo en el servicio. Sin orden elegido la lista sale en el **orden físico** de cada vía, el del
  servicio (`orderInTrack`, `kp`, `id`). Cada fila dice lo principal: identificador, KP en km+m («17+525»,
  `KpFormat`, el `formatKp` de la SPA; también en el nombre de un perfil en todo el backoffice, `Pickers.profileRef` y
  `DisconnectorDto.profileLabel`), vía, tipo de poste, los tipos de sus ménsulas, sus seccionamientos, el vano y el
  estado, y ofrece «Ficha» (`sheet-<id>`) también a quien solo lee.
- **La ficha de un perfil es la de `GET /profiles/{id}/sheet`** (`ProfileSheetDialog`, `ProfileClient.sheet`): el
  perfil con la forma de su detalle, su puesto en el orden físico de su vía y su anterior y su siguiente. Las flechas
  (`profile-sheet-previous`, `profile-sheet-next`, y ← y → del teclado) piden la ficha del vecino; si no llega, se avisa
  («Ese perfil ya no existe.» con un 404) y se sigue viendo la de antes. En el primero no hay anterior y en el último,
  siguiente. Enseña su sección dibujada (`ProfileDrawing`), sus datos con sus catálogos, sus medidas y una fila por
  ménsula, con una raya lo que no viene. Una que no se puede leer al abrir se avisa y la ventana lo dice. Las dos
  columnas (el dibujo, y los datos) se parten en línea en una pantalla estrecha, y el dibujo no se encoge por debajo de
  lo que se lee (`ProfileDrawing.MIN_SCALE`): se desplaza.
- **La sección de un perfil es a escala y con las unidades del maestro** (`ProfileDrawing`, las mismas cuentas que
  `profileDrawing.js` de la SPA; README_API.md §4 bis de `mto-configuration`): la vía (carriles a 1.435), el poste con
  su cara a `poleGaugeLocation` mm del eje, su base `railPoleDistance` mm por debajo del carril (un mástil, con su
  macizo) o, con el desnivel negativo, por encima (un soporte de túnel o de muro), y la ménsula a
  `heightCantileverSupport` mm de la base; cada ménsula (hasta tres, cada una con su color y su número) con su tubo, su
  tirante, su tubo de atirantado y su brazo hasta el hilo, a `cwHeight` m, con el sustentador `catenaryHeight` m más
  arriba y el descentramiento (`stagger`, **en cm**) respecto al eje: negativo hacia el poste (atirantada) y positivo
  hacia el otro (empujada). Las cotas van en columnas (las del poste a la izquierda, una por ménsula a la derecha) y en
  filas abajo, así que ningún texto pisa a otro (lo comprueba una prueba con tres ménsulas, un túnel, lo que falta y lo
  que se sale). Lo que el perfil no trae se dibuja con un valor típico, a trazos y sin cota; lo que se sale de lo
  razonable, en el tope y con su valor de verdad en la cota. **Todo texto se escapa** antes de ser SVG. El maestro no
  dice a qué lado está el poste: se dibuja a la izquierda. Los editores dicen las mismas unidades (`ProfileEditor`,
  `CantileverDialog`): el descentramiento en cm, con signo, y la altura del hilo, la del sistema, la elevación y el
  viento en m.
- **Que sujeta la catenaria decide que se dibuja en la seccion** (`ProfileDrawing.structure`, `Structure`), con las mismas
  reglas que `supportStructure` de mto-frontend: lo dice el tipo de soporte (`supportType.code`) y, si no, el de poste. Un
  poste (`MAST`) con su macizo; un pendolon de portico (`PORTAL`: `S1`, `S2`, `S3` y sus variantes, `C-272`…`C-275`,
  `SF-2PR`, `Beam Support`, `S-1T-B1`, `CANOPY`), un tubo colgado del dintel, una celosia; un pendolon de tunel (`TUNNEL`:
  `S1T`, `S2T`, `S3T`), el mismo tubo colgado de la boveda (`vaultY`); un soporte de muro (`WALL`: `S-1T-W/H/R/L`,
  `S-2T-…`, o sin codigo y con la base por encima del carril). La catenaria rigida (`RIGID`: `OCR SUPPORT`, o todas sus
  mensulas de tipo `OCR`) no lleva poste, mensula ni sustentador: de la boveda cuelgan dos varillas, el travesano, el
  aislador y el carril conductor con el hilo en su boca (`Arm.rigid`, `rigidSupport`), y sus cotas son solo la altura de
  cada hilo y su descentramiento. Lo que no es un poste y no trae medidas se dibuja con las tipicas de lo suyo, y la
  leyenda de la ficha es la de su estructura (`ProfileDrawing.legend`). Un codigo nuevo de soporte se anade a
  `structureOfCode`, aqui, en mto-frontend y en `mto-mobile`.
- **Un perfil dice dónde está su poste** (`ProfileDto.latitude` y `longitude`, opcionales, en grados decimales WGS 84),
  como en mto-frontend: en su editor, «Latitud» y «Longitud» (`profile-latitude`, `profile-longitude`), con las
  comprobaciones y los mensajes del punto de acceso (`Numbers.coordinate(90)` y `coordinate(180)`: su rango y seis
  decimales; las dos o ninguna, y el error en la que falta, `TrackAccessPointEditor.LATITUDE_MISSING` y
  `LONGITUDE_MISSING`); viajan como números, vaciadas a `null` y, sin tocar, como se leyeron. Su ficha las dice en
  «Coordenadas» («41.160812, -8.628512», `ProfileSheetDialog.coordinates`), o una raya.
- **El mapa cartográfico dibuja lo que da el servicio, y lo dibuja el núcleo de mto-frontend** (`GeoMapView` en
  `infraestructura/mapa`, «Mapa» en Infraestructura detrás de «Accesos a via», con `config-read`).
  - **El núcleo del dibujo es una copia, no un port.** `src/main/frontend/geomap/geoMapModel.js`, `geoMapLeaflet.js`,
    `geoMapMaintenance.js` y `geoMap.css` son los de `src/features/infrastructure/geoMap/` de mto-frontend, tal cual (solo llevan delante la
    nota que lo dice): **no se editan aquí; un cambio se hace en los dos repositorios, con el mismo contenido**. Lo de
    aquí es `mto-geo-map.js`, el elemento `<mto-geo-map>` que los envuelve (sin shadow DOM, para que apliquen la hoja
    de Leaflet y `geoMap.css`), y `GeoMap`, su componente de Flow (`@JsModule`, `@NpmPackage` de Leaflet 1.9.4, BSD-2,
    y `@CssImport` de las dos hojas: todo va en el bundle, nada se pide a una ruta estática nueva). No es Vaadin Maps,
    que es de pago. Los postes son `circleMarker`: ninguna imagen de marcador.
  - **El modelo se construye en el navegador.** `GeoMap` le pasa al elemento, como propiedades, la respuesta del
    servicio tal cual (`response`), si se ven los accesos (`showAccessPoints`) y sus opciones (`options`: el color, la
    clave de encuadre, las teselas, los textos **sin tildes**, los colores y nombres de los estados, cada KP de la
    respuesta ya en km+m, `kpTexts`, con el `KpFormat` de siempre, el nombre de cada tipo de acceso, `kindLabels`, y
    la ruta del mapa de producción si se ofrece); y con una llamada por vía (`trackProgress`), el mapa de producción de
    cada una cuando llega, para no mandarlas todas cada vez. El elemento monta el modelo con `buildGeoMapModel` y lo
    pinta con `createGeoMap`. El servidor le dice `fitAll`, `fitTrack` y `openPole` (`callJsFunction`), y el elemento
    le dice al servidor, con eventos del DOM, «Ficha» (`OpenSheetEvent`, que abre la `ProfileSheetDialog` de siempre
    por su id) y «Mapa de produccion» (`OpenProductionMapEvent`, que navega a `produccion/mapa` con su paquete y su
    vía, solo con `production-read`). Resaltar la vía de una fila al pasar por ella o enfocarla no va al servidor: lo
    hace el elemento, por delegación, con el `data-geomap-track` de la fila dentro de su `[data-geomap-scope]`.
  - `GET /tracks/map` (`TrackClient.map`) da, de la selección, cada vía con sus postes en su orden físico, sus totales
    y los accesos a vía con coordenadas. La selección viaja en la query (`?executionPackageId=4&trackId=7,8&color=progress`,
    `GeoMapView.query`; `color` solo si es el avance), como en la SPA, para que «Abrir en mto-frontend» lleve al mismo
    mapa, y en la llamada; sin paquete es toda la obra, sin vías son todas, y cambiar de paquete olvida las vías.
    Cambiar solo el color no vuelve a pedir el mapa. «Actualizar» lo vuelve a pedir, sin sondeo; si no llega, se avisa
    y se dice en su sitio con «Reintentar». **Nada se calcula aquí**: dónde se corta la línea de una vía
    (`joinsPrevious`) y los recuentos («118 de 120 postes», «12 vias · 873 de 2.400 postes situados», los miles con
    punto) son del servicio.
  - «Por via», un color por vía en el orden de la respuesta (`GeoMapView.TRACK_PALETTE`, los de `TRACK_PALETTE` del
    núcleo, con los que se pinta la muestra de cada fila; una prueba los compara). «Avance» (`geo-map-color`) existe
    solo con `production-read` (sin él, `color=progress` no hace nada): pide el mapa de producción de cada vía con
    algún poste situado (`ProgressClient.map`), en hilos de fondo y cuatro a la vez como mucho (`LimitedExecutor` sobre
    el executor de tareas de Spring, con `CurrentPrincipal.callAs` y `UI.access()`, por `@Push`), y cada vía se pinta
    cuando llega el suyo: su porcentaje en la lista (el `ratio` del servicio) y sus estados en el mapa, con los colores
    del mapa de producción (el trazo de `ProductionMapDrawing.DONE`, `IN_PROGRESS` y `PENDING`). Mientras llega, la fila
    dice «Cargando…»; lo que no casa, y la vía cuyo mapa falla, «Sin datos de obra», en gris a trazos y el poste hueco,
    **sin aviso** (el fallo se apunta en el log); la que falló se vuelve a pedir la siguiente vez, la que llegó no.
    Lo que llega de una lectura anterior, o con la pantalla ya cerrada, no se pinta. El avance de una vía que llega
    solo cambia su fila (`updateRow`): las demás, sus botones y el foco que tengan siguen como estaban; la lista se
    rehace entera solo al leer el mapa o al cambiar de color. Una vía cuyo mapa no se pudo ni pedir (el executor
    rechaza la tarea) también queda «Sin datos de obra».
  - La lista de vías (`geo-map-track-list`) hace con el teclado lo que el ratón hace en el mapa: cada fila
    (`geo-map-fit-<id>`, un botón) encuadra su vía y, enfocada o con el ratón encima, la resalta; con
    `production-read` lleva además el enlace a su mapa de producción (`geo-map-production-<id>`); «Buscar un poste»
    (`geo-map-search`) abre el popup de uno; «Ajustar» encuadra todo. Las vías sin ningún poste situado van al final,
    atenuadas, con «Sin coordenadas». El nombre y el recuento de cada fila van cada uno en su elemento (el e2e de
    mto-frontend los busca por su texto exacto). El mapa es una `region`, «Mapa de la catenaria». Sin ningún poste
    situado no hay mapa sino un aviso que dice dónde se ponen las coordenadas (`GeoMapView.NO_COORDINATES_NOTICE`).
  - El mapa llena lo que queda de pantalla bajo los filtros, y en una pantalla estrecha la lista va debajo
    (`styles.css`, `.mto-geomap-*`). Mientras nadie haya movido la vista, un cambio de tamaño la vuelve a encuadrar
    (`mto-geo-map.js`): en Vaadin los filtros terminan de pintarse después que el mapa.
  - **«Descargar KML» baja el mapa que se ve, para Google Earth** (`geo-map-kml`, junto a «Actualizar»;
    `TrackClient.mapKml`, `GET /tracks/map/kml` con la seleccion leida), servido a traves de esta aplicacion con
    `Downloads.link`, como cualquier fichero (primera regla); el nombre lo pone el servicio, `catenaria-<paquete>.kml`.
    El fichero lo hace `mto-configuration` (una carpeta por via con su linea y un punto por poste con su ficha, y los
    accesos), asi que las dos aplicaciones bajan lo mismo. Solo lleva postes con coordenadas: mientras no hay mapa, o si
    la seleccion no tiene ninguno situado, en su sitio queda el boton deshabilitado, que dice por que
    (`GeoMapView.NO_KML_HINT`). Se pide al pulsar, no al pintar, y un fallo se notifica en la pantalla.
  - **Las teselas de fondo son del entorno, y opcionales** (`MTO_MAP_TILES_URL` y `MTO_MAP_TILES_ATTRIBUTION`, las
    variables de mto-frontend; `MapProperties`): una URL XYZ `http(s)` de un solo host (con `{z}`, `{x}` e `{y}`, sin
    `{s}`). La regla es la de mto-frontend (`isTilesUrl` y la comprobación de su nginx): solo `{z}`, `{x}` e `{y}`, los
    tres y en la ruta (otro hueco, como `{apikey}`, hace fallar a Leaflet), sin usuario en la URL, un host de letras,
    cifras, `.`, `-` y `_` (un servicio de compose, `tile_server`) con su puerto si lo lleva, y sin espacios, comillas,
    barras invertidas ni caracteres de control. Sin ella, o con una que no vale, el mapa se dibuja sobre un fondo liso y el navegador no pide nada fuera
    de esta aplicación. Esta aplicación no manda cabecera CSP: si algún día la manda, su `img-src` admite el origen de
    esa URL y nada más. Cada tesela se pide con `referrerPolicy: 'strict-origin-when-cross-origin'` (solo el origen, sin
    ruta ni query: lo pone el núcleo copiado), porque OpenStreetMap, o un proveedor con la clave restringida por
    dominio, contesta 403 a quien no dice de dónde viene.
- **Un trabajo se lanza y se sigue; no se espera.** Lanzar responde 202 con el trabajo, o 429 con
  el trabajo ya rechazado y un `Retry-After` (`TooManyRequestsApiException` trae ese cuerpo, y
  `JobsView` lo apunta como rechazado en vez de tratarlo como un fallo). El progreso lo trae
  `@Push`: `SharedPolling` consulta desde un hilo propio, con el principal fijado por
  `CurrentPrincipal.callAs`, y `JobsView` lo lleva a la pantalla con `UI.access()`; sin pantalla
  abierta, sin nada en curso o con la pestaña oculta (`PageVisibility`), no se consulta nada. Un
  fallo al leer la lista no se notifica en cada pasada: se enseña fijo encima de ella, con su
  referencia, mientras el último intento falle. La lista es la del servicio (`GET /jobs`):
  `JobLog` solo guarda la etiqueta con la que esta sesión lanzó cada trabajo y su último estado,
  para pintarla encima y avisar cuando uno termina; un trabajo de la sesión que no esté en la
  página se consulta por su familia. Las filas no traen los errores por elemento: `JobErrorsDialog`
  los pide al detalle. El `downloadUrl` del servicio no se usa: es su ruta interna, y la descarga
  se pide por familia e id a través del gateway.
- **El fichero de un trabajo se descarga a través de esta aplicación.** `DownloadHandler` pide el
  fichero al servicio con el token de la persona y lo sirve en la misma respuesta; un `Anchor` al
  gateway no serviría porque el navegador no tiene token (primera regla). Una exportación solo se
  descarga `COMPLETED`; una importación también `COMPLETED_WITH_ERRORS`, porque su fichero es el
  informe de esos errores (`JobDto.isDownloadable`), y solo entonces se dice que el informe los trae
  todos (`JobDto.hasErrorReport`). El navegador solo vería una descarga fallida, así que
  `Downloads.link` notifica el fallo en la pantalla; un 410 pide relanzar el trabajo.
- **Cómo se prepara una importación y qué trae una exportación lo dice el servicio**, como en
  mto-frontend, con la misma definición con la que lee o escribe; aquí no se copia ninguna columna.
  - Cada tarjeta de importación ofrece su plantilla («¿Como se prepara el fichero?», «Plantilla
    (.xlsx)», `template-profiles` y `template-lovs`; `JobsClient.importTemplate`,
    `GET /{familia}/jobs/import/template`, con `config-read`): un libro con una hoja de instrucciones y
    las hojas que lee el importador con su cabecera, servido con `Downloads.link` (primera regla).
  - El formato de exportar se elige por su título (`export-format`, con lo que es en cada opción y en la
    ayuda del campo) y «Que contiene «…»» (`export-format-info`) abre su detalle en un `Popover`
    (`ExportFormatPopover`, `GET /profiles/jobs/export/formats`, una vez al construir la vista): la
    cabecera en el verde de la barra, el fichero en etiquetas, las columnas en orden en una
    `NativeTable` (qué es y un ejemplo), el orden de las filas, cómo empieza el fichero en un `Pre`
    oscuro que se desplaza en horizontal, y sus notas. Todo es texto, nunca HTML.
  - Se abre con los disparadores de Vaadin de pasar el ratón (y se cierra al salir, con
    `HIDE_DELAY_MS` para llegar al recuadro) y de foco; el clic **no** es un disparador de Vaadin a
    propósito, porque cerraría lo que el ratón acaba de abrir y, al tocar en un móvil (que emula el ratón
    antes del clic), se abriría y se cerraría a la vez: lo lleva el servidor, que lo fija al pulsarlo y
    lo cierra al pulsarlo otra vez; pulsar fuera y Escape también lo cierran. Debajo del botón, nunca más
    ancho que la pantalla, con el cuerpo desplazable, y en un recuadro estrecho el ejemplo de cada columna
    va bajo su nombre (una consulta de contenedor en `styles.css`). Si el servicio no dice los formatos,
    se eligen por su nombre de siempre, se dice en la tarjeta (`export-formats-unavailable`) sin
    notificarlo y se exporta igual.
- **Una colección de hijos que el editor gestiona va entera o no va.** `ChildrenEditor` trabaja
  sobre una lista propia y `edited()` solo la devuelve si alguien la tocó; `prepare(dto)` del
  editor la pone entonces en el DTO, ya después de `forgetChildren()`, y si no, se queda el
  `null` que deja al servicio sin decir nada. Media lista no existe: para el servicio la
  colección que llega es el estado final y el hijo que falta se borra (`README_API.md` §4). El 1:1
  `cantilevers.steadyArm` se manda entero para crearlo o mantenerlo y `null` para quitarlo. Los
  seccionadores del perfil no se escriben desde el perfil: `ProfileEditor` los enseña de solo
  lectura, sin `Binder`, y viajan como se leyeron.
- **Un reinicio no deja un diálogo muerto.** Sesión y tokens viven en memoria y se pierden al
  reiniciar; `BackofficeSystemMessages` deja apagado el aviso de sesión caducada para que Vaadin
  recargue en cuanto lo detecte y la cadena de seguridad reentre por el SSO de Keycloak. No se
  persisten las sesiones (serializar una sesión de Vaadin es frágil y el almacén de tokens se
  perdería igual) ni se introduce una base de datos para los tokens: es un cliente. Por lo mismo,
  **con varias réplicas la ruta lleva afinidad de sesión por cookie**: la sesión de Vaadin y los
  tokens viven en la réplica que atendió a la persona, y sin afinidad cada petición que cae en otra
  es una vuelta al SSO (README, «Desplegar con varias réplicas»). La sesión caduca con la
  inactividad de la persona, como la sesión SSO del realm: `server.servlet.session.timeout`
  (`SERVER_SESSION_TIMEOUT`, 30 min; no `spring.session.*`, que es de Spring Session y aquí no
  está) y `vaadin.close-idle-sessions: true`, para que el latido de una pestaña olvidada no la
  mantenga viva.
- **Las fechas se pintan y se escriben en la zona del navegador de cada persona**, como en
  mto-frontend, no en la del servidor (el contenedor corre en UTC). `ClientTimeZone.current()` la lee
  de `ExtendedClientDetails.getTimeZoneId()`, que Vaadin 25 trae ya en la petición de arranque, y
  `Formats` la usa en todo: pintar un `Instant`, pasar lo escrito en un `DateTimePicker` a `Instant`
  y vuelta, los días de un filtro (`startOfDay`/`endOfDay`), «hoy» (`Formats.today()`, también para
  las caducidades) y «ahora». Ningún formateador lleva `ZoneId.systemDefault()`. Sin zona del
  navegador (un hilo sin UI, o una zona que no existe) vale `app.display.time-zone`
  (`APP_DISPLAY_TIME_ZONE`, `Asia/Jerusalem` como los informes de `mto-maintenance`; UTC en los
  tests). Las fechas de auditoría de `mto-configuration` (`createDate`, `versionDate`) son
  `LocalDateTime` del servicio y se pintan tal cual.
- **Una fecha y hora son dos casillas, el día y la hora, y a medias no se guardan.** Los ocho
  `DateTimePicker` de la aplicación salen de `DateTimeFields.picker` (un movimiento y una reserva del
  almacén, un defecto, un turno y su inicio, su fin y su corte de tensión, una ubicación). Vacías las dos, el
  servicio pone ahora; con una sola, el validador del propio campo, que el `Binder` aplica, no lo acepta y el
  campo dice «Falta el dia o la hora» (`DateTimeFields.INCOMPLETE`; antes se quedaba en rojo sin texto y no se
  sabía por qué no se guardaba), y lo que no se lee, «Fecha u hora no validas». En mto-frontend el campo es
  igual, el día con su calendario y la hora con su desplegable, y dice «Falta la hora» o «Falta el día».
- **Ningún fallo deja la pantalla callada.** `UnexpectedErrorHandler` es el `ErrorHandler` de cada sesión de
  Vaadin (lo pone al iniciarse la sesión): lo que lanza un botón o un diálogo y nadie recoge se apunta en el
  log, como antes, y además se dice en la pantalla de la persona. Un fallo de la API que se escapó, como
  cualquier otro de la API (`UiErrors.show`, con su referencia); lo demás, «Error inesperado» con lo que dice
  (`UiErrors.showUnexpected`). El diálogo se queda como estaba. Como el aviso de los fallos sin tratar de
  mto-frontend (`ui/errors/uncaughtErrors.js`).
- **Personal, organigrama y flota son de `mto-resources`, y sus reglas las decide el servicio.** Lo que
  se copia aquí es solo para no ofrecer lo que va a fallar: un equipo nace con su jefe y de 2 a 6
  linemen (comprobado antes de llamar), «Añadir lineman» se apaga con 6 y «Sale del equipo» con 2, y
  cambiar varios a la vez es la lista entera (`PUT /members`, con su fecha); el padre de una unidad es de
  un nivel estrictamente superior y de la misma disciplina, y su jefe, de las categorías que admite el
  nivel (en un equipo se sustituye, nunca se vacía); un modelo enseña solo las secciones de su movilidad
  y sus capacidades con sus cifras (quitar una vacía sus cifras; una desconocida vuelve tal cual); un
  vehículo pide lo que exige su modelo; y «Registrar ubicación» ofrece solo lo que admite su movilidad,
  con los sitios que alcanza. Lo demás es su 409 `UNI-001` o `VEH-001`, con el diálogo abierto. Todo se
  modifica con merge-patch y la versión leída, como en mantenimiento, y nada se borra: `DELETE`
  desactiva o retira (`resources-delete`) y reactivar es un `PATCH active=true`. El tablero es una tabla
  por vía y kp (`effective ?? position`: un remolcado está donde su portador) que se vuelve a pedir con
  «Actualizar», sin sondeo. Las rutas `recursos/*` son las de mto-frontend
  (`theResourcesRoutesAreTheOnesOfTheSpa`).
- **Las cualificaciones, los documentos y las calibraciones caducan, y si han caducado lo dice el
  servicio.** El estado (`Expiry`) es «Caducada» (o «Caducado», un documento) cuando el servicio lo dice
  con `expired` o `calibrationExpired`, «Caduca en N dias» mientras falten 30 o menos, y «Vigente» más
  allá; sin fecha, «No caduca» o «Sin calibracion». Los días que faltan son solo presentación: la fecha
  y la zona son del servicio, y lo que no entra en un turno lo decide mantenimiento a la fecha del turno.
  La lista de Personal abre la **ficha de una persona** (`recursos/personal/:personId`, que es también el
  enlace de los avisos de caducidad) con doble clic o con «Abrir»: su cabecera con los botones de la
  lista y la pestaña «Cualificaciones». Una persona tiene una de cada tipo, así que el alta ofrece solo
  los tipos activos que no tiene (lo demás es el 409 `QUA-001`), dice la vigencia habitual del tipo sin
  calcular nada, y renovar es cambiar la caducidad (merge-patch con la versión; vaciarla es que no
  caduca); quitarla es un `DELETE` con confirmación. Escribir pide `resources-write` y quitar
  `resources-delete`. La ficha de un vehículo lleva la pestaña «Documentos», uno de cada tipo y con la
  caducidad obligatoria (`VDO-409`), con `resources-fleet-write` y `resources-delete`. El catálogo de
  tipos (`recursos/cualificaciones`) pide el permiso de conducir solo en uno de `DRIVING_LICENCE`, y al
  pasar a otra clase lo vacía; se retira con un `DELETE`. Los instrumentos (`recursos/instrumentos`) se
  piden paginados y filtrados en el servicio, también por «calibración caduca antes de»
  (`calibrationExpiresBefore`, una fecha ISO), con su historial; escribirlos pide
  `resources-fleet-write`. El editor de modelos elige la «Habilitacion del conductor» entre los tipos
  activos (y el leído, aunque esté retirado): vacía en el alta no viaja y la pone el servicio según la
  movilidad y el permiso; vaciarla al modificar viaja a `null` (no exige ninguna). Un código repetido
  (`QTY-409`, `INT-409`) y los 409 de una de cada tipo no piden recargar.
- **Los equipos de mantenimiento se leen: se crean y se cambian en Recursos > Organigrama.** `TeamsView` no
  tiene ni «Nuevo equipo» ni «Modificar» (el `POST` y el `PUT` del servicio son siempre 409 `TEA-001`, que se
  dice así, con su detalle; `MaintenanceCatalogClient` solo tiene `teams()`). Cada fila dice su origen, su
  jefe, su supervisor, sus linemen y sus vehículos (`vehicles [{id, code, main}]`, el principal marcado; sin la
  clave, de un servicio anterior, el texto de siempre y `defaultVehicleId`), y lleva a su unidad del
  organigrama y a su vehículo principal (con `resources-read`). Uno local, de antes de `mto-resources`, se
  sigue viendo, «Local (ya no se usa)». **Una orden o un turno nuevos solo ofrecen los equipos activos de
  `mto-resources`** (`TeamDto.assignable`, `MaintenanceCatalogs.assignableTeams`: el editor de la orden y el
  del turno, asignar y la orden correctiva de una inspección); los filtros de las listas ofrecen todos, y el
  equipo leído de una orden o de un turno se ve aunque ya no se ofrezca.
- **La persona de una orden, y la de una tarea, es el usuario de una persona activa de Recursos con el usuario
  sin desactivar.** Con `resources-read`, «Asignada a» (el editor de la orden y el de la tarea,
  `TaskEditorDialog`) y «Persona» (asignar) son un desplegable sobre las personas activas que tienen usuario y
  no lo tienen desactivado en Keycloak (`ResourcesPickers.username`: el valor es el nombre de usuario, y el
  leído se ve aunque no esté entre ellas; `userEnabled: false` no se ofrece, y quien no lo dice, sí); sin él,
  el texto de siempre. El 400 `VAL-001` de una que no vale (no es de una persona activa, o su usuario está
  desactivado) llega sin errores por campo y con `assignedUser:` delante de su mensaje: cae en su campo con lo
  que sigue al prefijo, con el diálogo abierto y sin aviso (`OrderEditorDialog.assignedUserRejected`). La que
  la orden o la tarea ya tenía no se vuelve a comprobar, e iniciar una tarea no cambia. La ayuda del jefe del
  equipo (`LEADER_HINT`) es solo de la orden: una tarea sin persona se queda sin ella.
- **Un turno sin dotación no ofrece «Iniciar».** Sin su jefe o con menos de 2 linemen
  (`ShiftDto.hasCrewToStart`) el botón sale deshabilitado y la ficha dice por qué («El turno necesita su jefe
  y de 2 a 6 linemen», `shift-start-needs-crew`): sería el 409 `SHF-001` del servicio, que si llega se dice
  como siempre.
- **El usuario de una persona se comprueba en Keycloak, y lo hace `mto-resources`.** Con `users-read` el
  editor de una persona elige «Usuario» buscando en `mto-users` (su usuario y su nombre; las cuentas de
  servicio no se ofrecen; el leído se ve aunque no se encuentre); sin él, se escribe. Si no existe o es de una
  cuenta de servicio, 400 `PER-001`: en el campo, con el diálogo abierto; con Keycloak caído, 503 `KCK-503`.
  La lista y la ficha dicen «Usuario desactivado» solo si el servicio lo dice (`userEnabled: false`;
  `PersonDto.isUserDisabled`), y con `users-read` y `keycloakUserId` el usuario enlaza a su ficha en Usuarios.
  A la inversa, la ficha de un usuario enlaza con `resources-read` a su persona («Ficha en Recursos»): la
  búsqueda de personas mira el usuario (`search`) y vale quien lo tiene exacto; un fallo no se avisa.
- **Un equipo trabaja con sus vehículos, uno el principal.** El editor de un equipo elige «Vehiculos» (los
  activos y disponibles) y «Vehiculo principal» entre ellos (`vehicleIds`, `defaultVehicleId`): uno nuevo
  necesita al menos uno (antes de llamar); al modificar, el conjunto solo viaja si cambió, nunca vacío, y el
  principal nunca viaja a `null`. La ficha los lista con el enlace a cada uno y el principal marcado. Un
  equipo leído sin `vehicles` (un servicio anterior) sigue con su «Vehiculo por defecto» de siempre. Que un
  vehículo ya sea de otro equipo, o que el jefe no tenga usuario (lo dice la ayuda del campo), es el 409
  `UNI-001`, con el diálogo abierto.
- **La dotación, los vehículos y los instrumentos de un turno son de `mto-resources`.** Con
  `resources-read` el editor elige el jefe (cualquiera menos un operario), el supervisor (de supervisor
  para arriba), los linemen (operarios o jefes de equipo), los vehículos disponibles y los instrumentos
  activos (cada uno con hasta cuándo está calibrado: `ResourcesPickers.instrumentLabel`); en el alta, lo
  que se deja vacío no viaja y la dotación y los vehículos los copia el servicio del equipo (los
  instrumentos, nadie); al modificar, linemen, vehículos e instrumentos son conjuntos y quitarlos todos
  viaja a `null`. Sin `resources-read` se leen y no viajan. La ficha y el parte (`ShiftReportPanel`, con
  los `instruments` del turno del parte) enseñan los instrumentos con su calibración. Las demás reglas
  (de 2 a 6 linemen para iniciar, las plazas, el remolque, una persona o un vehículo en otro turno del
  día, y lo caducado a la fecha del turno: una cualificación de la dotación, un documento de un
  vehículo, la calibración de un instrumento, o la habilitación de cada conductor al iniciar) son el 409
  `SHF-001` del servicio, y una persona, un vehículo o un instrumento que aún no ha llegado por evento,
  su 404 `CRW-404`/`FLT-404`/`MSI-404`. Cerrar el turno dice dónde queda cada vehículo (`ParkingRows`: un sitio que
  alcanza por su movilidad, una vía y su kp, o un texto); solo viaja lo rellenado, lo evidente se dice
  en su fila antes de llamar, y lo que `mto-resources` lee de ahí es lo que lo mueve.
- **Una estación tiene su código y su nombre completo, y su lista se filtra por paquete en el servicio**,
  como en mto-frontend. `name` es el código (MOM: el que nombran las vías, los seccionadores y el maestro de
  perfiles) y `fullName`, el nombre completo (Modi'n Merkaz, `V34` de `mto-configuration`, opcional: vacío
  viaja a `null`, `StationEditor`). `StationsView` los enseña de izquierda a derecha en «Nombre» y «Codigo», ordenables, y la
  búsqueda del servicio mira los dos. «Paquete» (`stations-package`), junto a «Recargar», viaja como
  `executionPackageId`: las del EP6 y ninguna más (por su nombre sería «contiene», y el EP1 traería las del
  EP11). Los desplegables de las demás pantallas siguen nombrando la estación por su código.
- **Las vías se filtran arriba, todo en el servicio** (`TracksView`), como en mto-frontend: el texto,
  «Paquete» (`tracks-package`, `executionPackageId`), «Estacion» (`tracks-station`, `stationId`: con un paquete
  elegido, entre las suyas, y cambiar de paquete la conserva si el nuevo la tiene y la vacía si no, con una sola
  petición), «Estado» (`enabled`) y «Perfiles» (`tracks-profiles`, `hasProfiles`: con alguno sin borrar, o sin
  ninguno). Lo que no se elige no viaja.
- **Los seccionadores y los aisladores de seccion se eligen por paquete, en el servicio** (`DisconnectorsView`,
  `SectionInsulatorsView`), como en mto-frontend: «Paquete» (`disconnectors-package`, `section-insulators-package`), el
  primer filtro, viaja como `executionPackageId`, y el servicio decide que es del paquete (un seccionador, por su estacion,
  la via de su poste o su via propia; un aislador, por su estacion o su via, no por la conectada). Solo salen los suyos.
- **Un punto de acceso a la vía es un maestro de `mto-configuration`, y lo aplica `mto-resources`.** Es
  un maestro más de Infraestructura (`infraestructura/accesos`, «Accesos a via», `TrackAccessPointsView`):
  la lista paginada en el servidor con el nombre de su vía y de su estación, filtrada por texto, paquete
  (`access-points-package`, `executionPackageId`), vía (`trackId`: con un paquete elegido, entre las suyas, y
  cambiar de paquete la conserva si el nuevo la tiene y la vacía si no, con una sola petición, como en
  Perfiles), tipo (`kind`) y estado (`enabled`) en el cuerpo del `/filter`, sin orden elegido vía a vía y por
  KP (el orden del servicio) y ordenable por nombre, vía, estación, KP (en km+m, «110+176», `KpFormat`), tipo,
  lado, biviales, activo y «Modificado»; el editor sobre una copia de la fila,
  devuelta entera con su `versionNumber` y sus `extras` (un alta empieza admitiendo biviales y activa; la
  estación se puede vaciar); el borrado (lógico) con confirmación, con los permisos de los maestros. Un
  nombre repetido en la vía es el 409 `BUS-002`, con el diálogo abierto. Republicar ofrece también
  «Puntos de acceso a via» (`track-access-point`), antes de «Todo» y acotado por vía como los perfiles
  (`RepublishTarget`, que dice por qué se acota cada tipo; los paquetes, las estaciones y las vías, por nada): pasar de uno a otro conserva la vía elegida. En «Registrar ubicacion»
  de un vehículo, donde se ofrece la vía (en vía, o aparcado si no es de solo carretera, y con
  `config-read`) y en cuanto se elige una, se ofrece el punto de acceso por el que encarriló, para
  cualquier movilidad: los activos de esa vía tal como los tiene `mto-resources`
  (`AccessPointClient.enabledOnTrack`, `GET /track-access-points?trackId=&enabled=true`), pedidos cada vez
  que cambia la vía, que lo vacía (cambiar el EP, que acota las vías ofrecidas, conserva la vía y su punto de
  acceso si la sigue ofreciendo, y la vacía si no: nunca viaja una vía que el desplegable no ofrece); un fallo al pedirlos no se avisa: lo dice la ayuda del campo. Cada uno
  dice su nombre, su tipo y su kp, y «sin biviales» si no sirve para encarrilarlos; no se filtra nada más
  aquí: si le vale al vehículo (biviales, acceso preparado, pesos) lo dice el servicio con su 409
  `VEH-001`, con el diálogo abierto. Es opcional y viaja como `accessPointId`. Uno que ya no existe o aún
  no ha llegado a Recursos es su 404 `TAP-404`: se vuelve a pedir la lista, se dice en el campo y el
  diálogo sigue abierto. El texto libre se sigue ofreciendo, «Acceso (texto)» (`accessPoint` en la
  petición), a una bivial en vía o por carretera. Una ubicación trae el punto de acceso del maestro en
  `trackAccessPoint {id, name, kind}` y el texto, como siempre, en `accessPoint`: la ficha («Acceso: …»)
  y la columna «Acceso» del histórico enseñan `VehicleLocationDto.accessPointLabel()`, el nombre del
  maestro (`#id` si llega sin él) y, sin él, el texto. El tablero no lo enseña.
- **Generar tareas de verdad va con `Prefer: respond-async, wait=5`** (`TaskGeneration`). Si el servicio
  termina en su espera contesta lo de siempre; si no, 202 con la operación, que el diálogo sigue cada
  2 s desde `SharedPolling` con la pestaña a la vista (`GET /operations/{id}`, nunca el `Location`, que
  es la ruta interna del servicio): al terminar bien dice lo mismo que la llamada síncrona y relee las
  tareas; si falla, su error como el de la llamada síncrona (`TaskGeneration.failureOf`; `OPS-410` es una
  abandonada), con el diálogo abierto; cerrarlo deja de seguirla y avisa de que continúa allí. Si la operación ya no existe
  (su `GET` responde 404: se purgó), se deja de preguntar, se dice una vez («La operacion ya no existe en el
  servicio; comprueba las tareas de la orden»), se releen las tareas y el diálogo sigue abierto y utilizable;
  cualquier otro fallo de una pasada sigue callado y la siguiente lo vuelve a intentar. El tope
  de operaciones del despliegue es un 429 `OPS-429` con cuándo reintentar. La previsualización sigue
  siendo síncrona. Un `OperationStatus` desconocido se da por terminado, para no preguntar sin fin.
- **Las ausencias de una persona son de `mto-resources`, y que se solapen lo dice el servicio.** La
  pestaña «Ausencias» de su ficha (`PersonAbsencesPanel`) pide sus datos al abrirse: clase, desde, hasta y
  los días, contando los dos extremos. «Nueva ausencia» pide `resources-write`; el diálogo exige la clase y
  las dos fechas y que el fin no sea anterior al inicio, antes de llamar; que no se solape con otra suya es
  el 409 `ABS-001`, con el diálogo abierto. Modificar manda lo cambiado y la versión leída, y vaciar las
  notas viaja a `null`; quitarla pide `resources-delete` y confirmación. Una de una clase desconocida se
  ve y no abre nada. La clase solo se ve aquí: a mantenimiento le llegan las fechas, que dejan a la persona
  fuera de los turnos de esos días (su 409 `SHF-001`).
- **El taller de un vehículo es de `mto-resources`, y sus transiciones las decide el servicio.** La
  pestaña «Taller» de su ficha (`VehicleRepairsPanel`, todo con `resources-fleet-write`) ofrece en cada
  fila lo que su estado admite, copiado de `RepairRules` solo para no ofrecer lo que va a fallar
  (`RepairStatus.canOpen`/`canClose`/`canCancel`): planificada, abrir, modificar y cancelar; abierta,
  cerrar, modificar y cancelar; cerrada o cancelada, solo modificar (su coste y sus notas); desconocida,
  nada. Abrir, cerrar y cancelar son `POST` sin cuerpo, se confirman diciendo su efecto sobre el vehículo
  (una que inmoviliza, abierta, lo pone «En reparacion»; cerrar o cancelar la última lo devuelve a
  «Operativo»; cancelar una planificada lo deja volver a los turnos de esas fechas) y, como cualquier
  escritura del taller, releen la ficha entera, cuyo estado puede haber cambiado. El alta elige si nace
  planificada (con su inicio, obligatorio; es como abre el dialogo, igual que en mto-frontend) o abierta ahora, y si inmoviliza (marcado por defecto); el fin
  previsto no es anterior al inicio, y los kilómetros, las horas y el coste se comprueban con su columna
  (`Numbers`). Al modificar, el estado no se elige, las fechas previstas solo cambian planificada o
  abierta y si inmoviliza, solo planificada. `REP-001` y `VEH-001` dejan el diálogo abierto.
- **El dispositivo GPS de un vehículo se escribe aquí, y sus posiciones las trae `mto-resources`.**
  `telematicsDeviceId` es opcional en el editor de vehículos: hasta 64 letras sin tildes, cifras, `.`,
  `:`, `-` y `_` (el `@Pattern` del servicio, comprobado antes de llamar), vaciarlo viaja a `null`, y que
  no lo tenga otro vehículo lo dice el servicio. La ficha lo dice («GPS: …») y una posición que llega por
  él tiene el origen `TELEMATICS`, que se llama «GPS». `resources-telematics-write` es el permiso de la
  pasarela que las manda: está en `ResourcesRoles` para que el mapeo lo conozca, y ninguna pantalla lo pide.
- **El equipo que exige un tipo de tarea lo cambia quien supervisa.** `TaskTypesView` enseña en «Equipo
  exigido» los nombres de `TaskEquipment` (uno desconocido, tal cual; ninguno, una raya), y con
  `maintenance-supervise` **y** `maintenance-write` (`hasAllRoles`) la fila ofrece «Equipo», un diálogo
  con una casilla por equipo conocido (`TaskTypeEquipmentDialog`). Viaja como merge-patch por su código
  con la versión leída: el conjunto se compara sin orden, lo desconocido leído se conserva, quitarlos
  todos viaja a `null` y sin cambios no se llama; un 409 `CON-001` deja el diálogo abierto. Qué turno
  lleva ese equipo lo decide mantenimiento (409 `SHF-001`).
- **Las plantillas de inspección las mantiene quien supervisa, y una versión no cambia sus puntos.**
  `InspectionTemplatesView` enseña arriba los cuatro tipos de activo con su versión activa (también el que
  no tiene ninguna: «Sin plantilla activa») y debajo todas las versiones, «Activa» o «Anterior», con quién
  creó cada una y cuándo (`audit`), y los puntos de la elegida. Quien solo lee ve eso. Con
  `maintenance-supervise` **y** `maintenance-write` (`hasAllRoles`), y solo si el servicio las deja
  escribir, se mantienen desde ahí:
  - **«Nueva version»** de un tipo (`InspectionTemplateVersionDialog`, `POST /inspection-templates`): el
    nombre y la lista ENTERA de puntos en orden (añadir, quitar, subir y bajar), partiendo de la activa del
    tipo (sin activa, de la última; sin ninguna, vacía) o, desde la fila de una versión, de esa. Nace
    activa y la activa pasa a anterior, y el diálogo lo dice antes. `replacesVersion` es el número de la
    activa del tipo tal como se leyó, y no viaja si no había. Ni `orderIndex` ni `id` viajan: el orden es
    la posición.
  - De una versión que existe solo cambian **el nombre y si es la activa** (`PATCH` merge-patch): renombrar
    (`InspectionTemplateRenameDialog`; sin cambios no se llama) y activar o desactivar, que se confirman
    diciendo su efecto (la activa de ahora pasa a anterior; desactivar la activa deja las inspecciones
    nuevas del tipo sin checklist). No se ofrece editar los puntos de una versión ni borrarla: el servicio
    no lo hace.
  - **`version` es el número de la versión, no el bloqueo, y no se manda nunca.** El bloqueo optimista es
    `lockVersion`, que viaja dentro de `InspectionTemplateUpdateRequest`, con la `version` del `MergePatch`
    a `null` (el servicio rechaza esa clave en el parche).
  - Lo evidente se comprueba antes de llamar con las reglas del servicio (nombre obligatorio, de 1 a 100
    puntos, el código con su patrón y sin repetir, el texto obligatorio, mínimo y máximo con signo, 9
    enteros y 3 decimales, `Numbers.measure`, y mínimo ≤ máximo). Los errores por campo del servicio caen
    en el nombre, en el campo de su fila (`items[1].code`) o bajo la lista (`items`, `items[1]`); lo demás
    se notifica con su ruta, y un 400 `VAL-001` sin campos, con su detalle. Un 409 `CON-001` deja el
    diálogo abierto y pide recargar; el 404 `TPL-404` se dice por lo que es.
  - Tras cualquier escritura **se relee la lista entera** (cambió otra fila del tipo), y también si activar
    o desactivar falla: un rechazo es que lo leído ya no vale.
  - Un servicio anterior no manda `lockVersion` ni `audit` y no tiene esas rutas: con una sola versión
    leída sin `lockVersion` no se ofrece escribir nada (`InspectionTemplateDto.writable`). Una versión de
    un tipo de activo desconocido se lee y no abre nada.
- **El avance de la obra es de `mto-production`, y aquí no se calcula nada**, como en mto-frontend
  (`produccion/*`, con `production-read`).
  - **El panel** (`ProgressView`) pinta lo que da el servicio: el total ponderado, cada actividad con lo hecho
    de lo aplicable, lo previsto a hoy y si va adelantada, en plazo o atrasada, y cada vía con su enlace. Las
    actividades van **agrupadas por fase** (cimentación, poste, ménsulas, tendido, equipos; `ProgressSummaryDto.byStage`,
    `progress-stage-<FASE>`), en el orden de la obra y cada fase con su avance, su previsto y su estado tal como los da
    el servicio (`stages`); una fase sin nada que hacer lo dice, y una que no se conoce va al final. De un servicio
    anterior, que no dice fases, una sola tabla (`progress-activities-grid`), como antes. El catálogo de actividades
    enseña la fase de cada una (`stage`), que no cambia. Solo
    cuenta lo de partes enviados o aprobados. El paquete elegido viaja como `executionPackageId`; «Actualizar»
    lo vuelve a pedir, sin sondeo.
  - **El panel de la obra** (`ProductionDashboardView` en `produccion/panel`, «Panel» en el menú; `ProgressClient.dashboard`,
    `GET /progress/dashboard`) dice cómo va, para verlo de un vistazo, sobre todo por paquete, como en mto-frontend. La pantalla
    «Produccion», con sus tablas, es otra.
    - Se mira toda la obra, un paquete o una vía, entera (por defecto, y entonces no viaja ningún día) o en un periodo, con las
      piezas y la URL del de mantenimiento (`?executionPackageId=4&trackId=7&period=LAST_3_MONTHS`, o `from` y `to`). «A medida»
      desde «Toda la obra» parte de los días que dice la respuesta (`DashboardScopeBar.showing`).
    - Seis cifras (avance, puntos frente a lo previsto, ritmo, fin previsto y cuándo acabaría a ese ritmo, partes por aprobar y
      horas) y ocho gráficas: la curva de lo real y lo previsto, el avance por fase y por paquete o por vía con la marca de lo
      previsto, las actividades por situación (`ActivitySituation`) y las más atrasadas, lo hecho cada mes de la actividad que se
      elija, los partes y los equipos. Un paquete lleva a sus vías, una vía a su mapa, los partes a su lista
      (`DailyReportsView.query`; mirando una vía no, que la lista no sabe de vías) y un equipo a Rendimientos, ya consultado
      (`PerformanceView.query`): las dos pantallas toman al entrar los filtros de la URL e ignoran lo que no conocen.
    - Todo va a la fecha de `asOf`, que se dice: el último día del periodo, u hoy si acaba después. Aquí no se suma ni se promedia
      nada. Lo marcado a mano no dice qué día se hizo (`undated`): cuenta en el avance y no sale en ningún mes, y la tarjeta lo
      dice. Sin fechas en Planificación no hay previsto, y se enlaza allí.
    - Los nombres que el servicio no tenga se completan con los de `mto-configuration` (`PlaceNames`), y los colores
      (`DashboardSeries`) son los de sus informes (`ReportTone` de `mto-production`) y los de mto-frontend. Se descarga en PDF y en
      Excel, que hace `mto-production` en inglés.
  - **El mapa de producción** (`ProductionMapView` en `produccion/mapa`, «Mapa» en el menú; `ProductionMapDrawing`)
    dibuja una vía con lo que lleva hecho, con el mismo dibujo que mto-frontend y tal como la da
    `GET /tracks/{id}/map`: la vía de lado, un poste por perfil a distancia uniforme y en el orden del servicio, y de
    cada uno su macizo, su mástil y su ménsula con el color de su parte (`parts`, por el nombre de su fase; lo que
    no le aplica no se pinta, y una fase que no se conoce se lee y no se pinta); entre postes, la catenaria con el
    color del tendido de su vano (a trazos y sin péndolas si no lo cubre ningún cantón); encima, cada cantón como
    una banda de `startPosition` a `endPosition` en su `lane`, pintada por donde va lo tendido (sus `segments`, cada trozo con su estado y mas tenue el que nadie dijo donde, `assumed`; de un servicio anterior, que no los da, rellena hasta su `ratio`); y los seccionadores y
    aisladores en su `position`. Toda posición es del servicio: aquí solo se pasa a píxeles, y **todo texto se
    escapa** antes de ser SVG. Un `MapState` desconocido se pinta como «sin nada». El paquete y la vía viajan en la
    query (`?executionPackageId=4&trackId=7,8`, `ProductionMapView.query`), como en la SPA, para que «Abrir en
    mto-frontend» lleve al mismo mapa; sin vía se dibuja la primera de `/progress/tracks`, y cambiar de paquete las
    olvida. **Se dibujan varias vías juntas** (hasta `MAX_TRACKS`, 6; «Vias» es un `MultiSelectComboBox`, y «Todas las
    del paquete» las pone todas), una debajo de otra y a la misma escala, para ver las contiguas de una estación o de
    una doble vía: cada una en su sección (`map-section-<id>`), con su petición, su dibujo (y su propio id de patrón)
    y sus cantones, y una que falla no deja sin dibujo a las demás. **Las ménsulas de un poste se pintan una a una**
    (`cantileverParts`, `TrackMapDto.Pole.arms`): una doble o una triple, una detrás de otra con el color de cada una
    y su «×2» o «×3»; de un servicio anterior, que solo da la suma, una sola. **Con una estación elegida se dibujan todas sus
    vías** (`stationId`, `ProgressClient.byTrackOfStation`; el desplegable solo ofrece las del paquete), y **«Alinear
    por KP»** (`align=kp`) las pone a escala y con el mismo origen: el marco común (`ProductionMapDrawing.Frame.of`)
    sale de los KP de todas las vías leídas, con el vano más habitual a la distancia de siempre, y entonces cada cosa
    va en su KP y un poste demasiado pegado al anterior no lleva su código debajo. Una vía sin postes pero con
    cantones se dibuja siempre así. Es lo único que se calcula aquí: de un KP a un píxel. «Actualizar» lo vuelve a pedir, sin sondeo; un mapa que no llega se avisa y se dice en su sitio con
    «Reintentar». La tira de una vía («Ver en el mapa») y el avance por vía («Ver mapa») lo enlazan.
  - **Lo que ya estaba hecho antes de la aplicación se marca a mano, sin parte** (`MarkProgressView` en
    `produccion/marcar`, «Marcar avance», como en mto-frontend), con `production-supervise` **y** `production-write`
    (también para ver la pantalla: no hay nadie detrás que lo revise). `@RolesAllowed` abre con uno cualquiera, así que
    los demás van en `@RequiresAllRoles`, que `MainLayout` mira para el menú y la vista, en `beforeEnter`: otra pantalla
    que pida varios los pone igual. El paquete, las vías (ninguna es todas las del paquete) y el apartado viajan en la
    URL (`?executionPackageId=4&trackId=7,8&view=elements`; `view=history`, lo marcado). Son `Tabs` con sus paneles
    debajo y no un `TabSheet`, cuyo contenido se desplaza por su cuenta (`overflow` con `!important`) y no dejaría a la
    vista la barra de lo elegido; un apartado abierto que otro deja viejo se relee al volver a él.
    - **Por actividad** (`GET /progress/markings/status`): cada una con lo que lleva, lo puesto a mano y lo de un
      borrador, y «Al 100 %», también de una fase entera o de todo; se confirma diciendo cuánto se marca y qué no se
      toca. Sin selección, el cuerpo no lleva `elementIds` ni `wireRunIds`: es todo lo que falta. Las vías sin cantones
      (`tracksWithoutWireRuns`) se dicen, y ahí mismo se crean los que propone el servicio
      (`WireRunClient.createFromProposals`); los dudosos se quedan por revisar en Cantones.
    - **Uno a uno**, de una vía (`GET /tracks/{id}/progress`): una fila por poste, ménsula, seccionador, aislador o
      cantón y una casilla por actividad que le aplique (`Marks.markOf`, `Marks.runCell`). Tocar una vacía la marca y
      tocar una puesta a mano (`markingId`) la quita, sin confirmación, porque se deshace tocándola; lo de un parte lleva
      a su parte y no se cambia aquí. Después se relee la vía y se repintan solo las filas que han cambiado, en su sitio
      (y el foco vuelve a la casilla). Para varios, se eligen filas (una a una, o «del poste tal al poste cual») y
      actividades en la barra de debajo; un poste vale también para sus ménsulas y sus seccionadores
      (`Marks.bulkActivitiesOf`), y en los cantones se puede decir un tramo entre dos KP sin elegir ninguno. Desmarcar
      varios se confirma.
    - **Lo marcado** (`GET /progress/markings`, sin `sort`: ordena el servicio): quién, cuándo, qué y cuánto sigue
      puesto; «Deshacer» quita lo que siga puesto de esa marca.
    Qué aplica, qué falta y qué cuenta lo dice el servicio, que solo rellena lo que falta y solo quita lo puesto a mano:
    repetir no hace nada. Si no ha cambiado nada se avisa con su porqué (`Marks.Outcome`). La tira de una vía dice
    «marcado a mano» en esas celdas.
  - **La tira de una vía** (`TrackProgressView`, `ProgressStripDrawing`) dibuja los elementos en el orden
    físico del servicio, una tira por tipo y una fila por actividad: hecho, en un borrador o pendiente; sin
    celda, la actividad no le aplica. **Todo texto se escapa** antes de ser SVG, como en el esquema de vía.
    Encima, el avance por actividad; debajo de las tiras, los partes de sus celdas como enlaces (una celda no se
    puede pulsar: es SVG volcado tal cual) y los cantones con sus metros; «Actualizar» lo vuelve a pedir, sin
    sondeo. Infraestructura > Vías ofrece «Avance» (`progress-<id>`) en cada fila a quien tiene `production-read`.
  - **Rendimientos** (`PerformanceView`) se consulta al pulsar «Consultar», no al entrar ni con cada filtro, y
    unas fechas al revés no se piden, como en mto-frontend.
  - **Un parte** es de un equipo de construcción, una fecha y un turno, y de un paquete de los del equipo:
    el alta solo ofrece esos, y con uno solo no hay nada que elegir. Solo un borrador se edita
    (`production-write`): sus datos (merge-patch con la versión), quién trabajó (la lista entera, horas de 0
    a 24, nunca vacía) y sus líneas. Enviar se confirma; uno enviado se aprueba o se rechaza con su motivo, que
    lo devuelve a borrador (`production-supervise` **y** `production-write`, `hasAllRoles`); borrar un
    borrador pide `production-delete`. Una transición pinta lo que devuelve el servicio y, si la rechaza,
    relee. Lo que el estado no admite es el 409 `RPT-001`, y un parte de un equipo ajeno, el 403 `SCP-403`.
  - **Registrar avance** (`AddEntriesDialog`) elige una actividad activa y una vía del paquete del parte, y
    según sobre qué se mide, varios elementos de una vez (una unidad cada uno) o unos metros de un cantón
    (mayores que cero, 9 enteros y 3 decimales). Sobre un cantón se puede decir además **entre qué KP se tendió**
    («Desde KP» y «Hasta KP», `fromKp`/`toKp`, opcionales), como en mto-frontend: los dos o ninguno, con signo y
    distintos, y con el tramo dicho los metros pueden ir vacíos, que los pone el servicio (son su distancia). Que
    caiga dentro del cantón lo dice el servicio. La línea lo enseña («Canton C-01 · KP … a …»), y con ello el mapa
    pinta cada vano con lo que de verdad tiene tendido. Que ya esté hecho, que no le aplique o que pase de la
    longitud lo dice el servicio (409 `PRG-001`), con el diálogo abierto. El orden de montaje avisa y no
    bloquea: la línea se guarda y su `warning` se notifica aparte. Quitar una línea es `production-write`.
  - **Cada tramo de tendido dice su sistema, y cada actividad de tendido, a cuales aplica** (`WireSystem`, tolerante:
    catenaria flexible, tranviaria o rigida, feeder o retorno; `WireRunDto.system` y `ActivityDto.wireSystems`), como
    en mto-frontend. Sirve para una obra de metro, donde la rigida no lleva sustentador ni pendolas y el feeder y el
    retorno van por tramos propios. El editor de un canton lo elige («Sistema»): en el alta viaja si no es el de
    siempre (flexible, que pone el servicio) y al modificar, solo si es otro; con avance registrado el servicio no lo
    cambia (409 `PRG-001`), y uno que no se conoce vuelve sin tocar. «Registrar avance» ofrece solo los tramos del
    sistema de la actividad (`ActivityDto.appliesTo`), y el catalogo dice en «Aplica a» los sistemas de una actividad
    de tendido (`appliesToLabel`). Un tramo o una actividad que no lo dicen (un servicio anterior) son los de siempre:
    flexible, y vale para todos. El mapa dibuja cada vano como es (la rigida, una barra, `rigid-bar`; la tranviaria,
    solo el hilo de contacto) y un soporte de rigida (`Pole.isRigid`) colgado del techo, sin poste ni mensula. Que
    aplica a que lo decide el servicio.
  - **El material gastado** se apunta en el borrador (`AddMaterialDialog`, con `stock-read` para buscar el
    material y el almacén en `mto-stock` con `StockPickers`; la cantidad, `Numbers.positiveQuantity`) y **sale
    del almacén al enviar el parte**. Cada línea dice cómo fue su salida (`MaterialSyncStatus`, tolerante:
    pendiente, en el almacén, sin respuesta o rechazada, con el motivo del almacén detrás). Una que seguro no
    salió (`isRemovable`: pendiente o rechazada; la que se quedó sin respuesta pudo salir, y el servicio no deja
    quitarla) se quita de un borrador, y una que aún no ha salido (`isOutstanding`) se vuelve a pedir en un parte enviado o aprobado
    (`report-material-sync-<id>`), las dos con `production-write`; si sigue sin salir se avisa con su motivo, y
    la ficha se relee. Lo que ya salió, o un estado desconocido, no ofrece nada. El almacén se nombra
    pidiéndolo a `mto-stock` una vez por pantalla (`ProductionNames.warehouseName`); sin `stock-read`, `#id`
    sin llamar. Un parte de un servicio anterior, sin `materials`, es un parte sin material.
  - **Cantones, planificación y actividades** se escriben con `production-supervise` **y**
    `production-write` (borrar un cantón y quitar un objetivo, con `production-delete`). Un cantón no cambia
    de vía; sin longitud el servicio pone la distancia entre sus kp. La propuesta desde los anclajes la calcula
    el servicio con el diseño del OCS (los anclajes de la catenaria, los solapes, el máximo de 1.400 m) y no
    guarda nada: cada uno se da de alta con su botón, y el que trae `warning` se marca «Revisar» con su motivo. Cada propuesto dice su
    sistema (`WireRunProposalDto.system`; sin él, flexible) y se da de alta con él, como en mto-frontend: los tramos de
    rígida los saca el servicio de sus soportes, de solape a solape, y lo que va con poste es del «Sistema» que se
    elija en el diálogo, que viaja como `system` (flexible, el de siempre, no viaja; sin código de anclaje solo se
    ofrecen flexible y tranviaria, que es lo que el servicio admite; con él, todos). Un objetivo es de un paquete y una actividad, con su fin
    no anterior a su inicio. De una actividad solo cambian su nombre, su orden, su peso y si está activa.
- **Los vehículos de un parte son de la flota que `mto-production` guarda de `mto-resources`.** La ficha de
  un parte los dice siempre («V-01 · Dresina», o «#V-01» sin nombre; sin `vehicles`, ninguno), y en un
  borrador con `production-write` «Vehiculos» abre `ReportVehiclesDialog`: se eligen entre la flota activa
  (`ProductionCatalogClient.vehicles(true)`, `GET /vehicles?active=true`, pedida una vez por pantalla; los que
  ya lleva el parte se ven aunque no estén en ella) y viaja la lista entera (`DailyReportClient.replaceVehicles`,
  `PUT /daily-reports/{id}/vehicles`), también vacía, 20 como mucho (antes de llamar). Un rechazo (409
  `RPT-001`, 403 `SCP-403`, un 400) se dice con el diálogo abierto, y la ficha pinta lo que devuelve el
  servicio. Si la flota responde 404 (un servicio anterior), el botón no se ofrece y no se avisa.
- **Puestos y perfiles es un informe de `mto-resources`, y se lee.** Con `withoutActiveUser` trae una quinta
  sección, «Sin usuario activo» (`USER_NOT_FOUND`, «El usuario no existe»; `USER_DISABLED`, «Usuario
  desactivado»; otro motivo, tal cual); sin la clave, la sección no sale. `PositionDiscrepanciesView`
  (`recursos/discrepancias`, con `resources-read`) pide `GET /reports/position-discrepancies` al entrar y
  con «Actualizar»: cuándo se calculó, cuántas personas y cuántos usuarios con perfil de puesto, y cuatro
  secciones (con otro perfil, con varios, sin perfil de puesto, con perfil y sin ficha) con la persona como
  enlace a su ficha (sin ficha, sin enlace), su usuario, su categoría, el perfil esperado y los que tiene;
  una vacía dice «Nada». Arreglarlo es cambiar la categoría en Personal o el perfil en Usuarios: aquí no se
  calcula nada. Con Keycloak caído (503 `KCK-503`) el motivo se dice en el sitio del informe, con
  «Reintentar» y sin notificación; cualquier otro fallo, como siempre.
- **El estilo es uno en las dos aplicaciones: verde y blanco, con JetBrains Mono**, como en mto-frontend.
  `META-INF/resources/styles.css` solo cambia propiedades de Lumo (la letra, un punto menos en cada tamaño,
  el verde como `--lumo-primary-color`, las esquinas, las sombras y el fondo) y pinta la barra
  (`vaadin-app-layout::part(navbar)`, verde oscuro con su raya verde clara; lo de dentro, en blanco por la
  clase `mto-header`), el menú (blanco, de 280 px, lo elegido en verde claro con su raya) y la marca
  (`mto-brand-mark`). La barra va a todo lo ancho, por encima del menú (`Section.NAVBAR`). La letra (OFL-1.1,
  con su `OFL.txt`), la marca y el favicon se sirven desde la aplicación, en `assets/`: **la hoja se llama
  `styles.css` y lo que pide vive en `assets/` porque son las rutas estáticas que la seguridad de Vaadin deja
  pasar** (`HandlerHelper.getPublicResources`); en cualquier otra (`styles/`, `fonts/`) el navegador recibe un
  403 y la aplicación sale con la letra de Lumo sin decir nada. Los dibujos en Java (el esquema de una vía, el
  mapa) nombran la misma letra con `ui/support/Brand.FONT_FAMILY`. Los valores son los de `src/ui/brand.js` y
  `src/styles/app.css` de mto-frontend y los del login de Keycloak, el tema `mto` de `mto-platform`
  (`keycloak/themes/mto/login/resources/css/mto.css`): un cambio aquí se lleva a los dos.
- **La línea de Vaadin va con la de Spring Boot** (25.4 con Boot 4.2): el BOM de Vaadin fija la versión de JUnit
  de su línea de Boot, y con otra los tests no arrancan. Karibu-Testing va con la de Vaadin (2.8.0 con 25.4); su
  lectura de la columna jerárquica de un `TreeGrid` falla con Vaadin 25.4 (busca una clase interna de Flow en
  otro paquete), así que el árbol del organigrama se lee en `ViewLayerTest` con `treeNode`, `treeRow` y
  `treeActions`, sin `_getFormattedRow` ni `_getCellComponent`. Un método propio de una vista no se llama como
  uno de `Component` (`whenAttached` lo trae Vaadin 25.4).
- **Nada de componentes de pago.** `vaadin-spring-boot-starter` trae solo `vaadin-core-internal`.

### Tests

Una clase por capa; se añaden métodos, no clases: `ClientLayerTest` (interfaces `@HttpExchange` y
`RestClient` reales contra `MockRestServiceServer`: prefijo del gateway, Bearer y correlación, forma
de página, `problem+json` de configuration, 401/403 y 503 del gateway, su 504 con el servicio y la referencia y sin `Retry-After`, cuerpo no JSON, un fallo de
transporte tipado con el id de correlación que se mandó, en sus dos casos (no llegó a salir, o salió y no hubo respuesta: qué
excepción es cada uno, y el cliente HTTP de verdad contra sockets locales con su plazo de lectura, un cierre sin respuesta y una
conexión rechazada); los
catálogos: el `versionNumber` leído en el `PUT` y en el lote, y los dos 409 de configuration
(`CON-001` y `BUS-002`) distinguidos por su código; los maestros: resolución del genérico, la vía
borrada entera con `cascade=true` y el 409 de lo que cuelga con su detalle y sus `dependents`,
parámetros de página y orden del `/filter` (sin orden no viaja `sort`, como en el recuento), `extras` e hijos a
`null` en un `PUT`, referencias a catálogo como `{id, code}`, las ménsulas tipadas con su brazo y
los seccionadores del perfil (varios en un poste, y el `disconnector` de siempre) de vuelta en un `PUT`, el seccionador con su estado normal, su accionamiento y sin poste,
con su KP y su vía, y el que pone dos vías en paralelo con su vía conectada, que se quita a `null`,
el esquema de una vía con sus records anidados, varios seccionadores en un poste (y `disconnector` solo, de un servicio anterior, como lista de uno) y sus estaciones situadas (sin `stationZones`, de un servicio anterior, ninguna), la ficha de un perfil con su puesto en la vía y sus vecinos (y su 404 tipado), el KP en km+m, una operación fallida con un código que no es estándar; los trabajos: la importación como parte multipart con `dryRun` en
la query, el 429 con el trabajo rechazado y el `Retry-After`, la lista paginada con sus filtros,
el estado por familia y el fichero con sus cabeceras, qué es descargable, un tipo o un estado
desconocidos leídos como `UNKNOWN`; los usuarios: la
búsqueda `first/max` con su total, atributos repetidos, alta 201 sin la contraseña en el `toString`,
`PUT` parcial y `PATCH` de activo, el `DELETE` con cuerpo de los roles, perfiles, sesiones,
credenciales, contraseña y correo, miembros sin total, catálogos, y el `problem+json` de
`mto-users` por alias; el almacén: `search`/`active`/`Pageable` y la página anidada de los
catálogos, alta y modificación con `active`, el proyecto sincronizado, existencias y libro de un
material, los cuatro movimientos en sus rutas y la transferencia con dos apuntes, la reserva
cancelada con un `DELETE` con cuerpo y liberada o consumida con `POST` sin cuerpo, el conjunto con
su BOM y su disponibilidad, el historial tipado, el JSON de error de `mto-stock` por alias, y un
tipo de apunte, un estado de reserva y una operación del historial desconocidos leídos como
`UNKNOWN`, y el origen de una reserva y de un movimiento (los dos tipos, uno nuevo como `UNKNOWN`, `null` y sin la clave) con `originCode` en las dos búsquedas; el
mantenimiento: la lista de órdenes con sus filtros (enumerado por nombre, fecha ISO, `sort`
repetido) y un valor desconocido leído como `UNKNOWN`, la petición en duda de una línea (reserva,
salida o desconocida, y cuál se puede quitar), su JSON de error por alias, el merge-patch
(lo cambiado, lo vaciado a `null` y la versión; un campo a vaciar que no existe, rechazado antes de
llamar; el 409 `CON-001`), activos (búsqueda, alta, `PATCH` con lo cambiado y lo vaciado,
desactivar), catálogos y equipos, de lectura,
órdenes y sus transiciones con sus cuerpos, tareas (alta, generar, modificar, cancelar), un aislador
que une dos vías (su vía conectada, sus turnos con `trackId` repetido, generar con los aisladores, el
parte con las inspecciones del turno y el alta de una inspección con su turno), generar en varias vías
del EP (una selección por sitio con sus tipos y `dryRun`, la previsualización con lo desconocido),
turnos con
sus conjuntos enteros, sus tareas y perfiles, asignar y sacar una tarea, ejecutar una tarea con su checklist, defectos y
materiales, inspecciones y lo que generan, defectos y sus transiciones, líneas de material
(quitar con 204 y el 503 `STK-503`; la rechazada con su motivo, y el 422 `STK-422` o el 409
`STK-001` al sincronizarla), los informes en JSON y como fichero con su nombre, y el
historial de cada recurso con el 404 de un activo sin revisiones; las notificaciones: la bandeja
con sus filtros y una gravedad desconocida leída como `UNKNOWN`, el contador acotado, las marcas
como `POST` sin cuerpo y el 404 `NTF-404` por alias, el registro con todos sus filtros
(`includeSuperseded` solo cuando es verdadero), una categoría y un actor desconocidos, el detalle
con su `payload`, los accesos por usuario, IP, tipo y resultado, y el 400 `REQ-400` de un `sort`
desconocido),
`SecurityLayerTest` (mapeo de roles de los seis clientes con el sinónimo cualificado, un cliente
no listado no aporta nada, un rol de realm `users-read`, `stock-read`, `maintenance-read`,
`notification-access-read` o `resources-read` nunca abre el módulo, `SecurityRoles`, `UserRoles`,
`StockRoles`, `MaintenanceRoles`, `NotificationRoles` y `ResourcesRoles` coinciden con el realm y son
disjuntos, registro OIDC sin
descubrimiento, roles desde el access token, `CurrentPrincipal`; los permisos que siguen al token
renovado: el retirado y el concedido con la persona intacta, un rol de realm que sigue sin conceder,
los mismos roles sin sustituir nada, el token que no se verifica ignorado, las demás sesiones de la
persona en su siguiente petición tras renovarlo un hilo de fondo, la de otra persona intacta, y el
manejador que guarda el cliente y avisa; y los plazos de Keycloak: un Keycloak mudo al renovar es
«no se ha podido contactar» dentro del plazo y no una sesión caducada, el refresh con plazo sigue hablando
OAuth2 (`invalid_grant` sí es volver a entrar, un 5xx no), el canje del código y el JWK Set del ID token y
del access token cortados en su plazo, la fábrica del ID token que sigue verificando firma, claims y
audiencia, y un plazo a cero que impide arrancar), `ViewLayerTest` (Karibu-Testing 2.8.0 sobre el contexto de Spring: el catálogo
de la ruta y su filtro local, menú por roles, controles de escritura ocultos sin permiso, alta por
diálogo, errores del servicio campo a campo, el gateway inalcanzable dicho por la pantalla y callado
por la campana, el 504 del gateway dicho como «no se sabe si se hizo» y no como el 503, la llamada que salió y se quedó sin respuesta en su plazo dicha igual que ese 504 y no como el gateway caído, la modificación con la versión leída y la siguiente
con la recargada, la versión vieja con su aviso de recargar y el diálogo abierto, los dos 409 de
configuration dichos distinto, borrado con confirmación, lote sobre la selección con la versión
de cada fila, parser del alta múltiple, notificación de error, diagnóstico de audiencias; los
maestros: lista paginada, ordenada y filtrada contra el cliente simulado, nombres de referencias en las columnas,
edición sobre una copia que vuelve con `extras` e hijos a `null`, errores del servicio sobre un
desplegable, borrado confirmado con lo que dice de cada maestro, el maestro con algo colgando que no
se borra y su detalle, la vía borrada entera (solo con `config-delete`, su nombre escrito, la llamada
con cascade, la lista releída, y el 409 de otra vía con su detalle), alta de un perfil con sus referencias, KP no válido, las
ménsulas a `null` sin tocar y enteras al tocarlas, los seccionadores del perfil de solo lectura y de
vuelta como se leyeron (y el `disconnector` solo de un servicio anterior), las agujas en su diálogo y enteras al guardar,
el perfil legible en la lista de seccionadores, el seccionador guardado sin poste y con su estado
normal y su accionamiento, con su KP (comprobado antes de llamar) y su vía, el KP que elegir un
poste vacía y la vía que se queda, la vía que maniobra uno en un poste en la lista y en el editor,
y vaciada de vuelta a la del poste, la vía conectada en la lista y en el editor, también con poste,
con el 400 del servicio en su campo, el seccionador sin estación (de ida y vuelta, y con el 400 del servicio sobre la estación
cuando no queda en ningún sitio), los mensajes de sistema, el esquema de una vía desde
su fila en una llamada con los postes en el orden recibido, el texto escapado, el fallo notificado
sin ventana, la vía sin perfiles, sus estaciones como bandas con su nombre y su escala, un poste con dos
seccionadores (los dos uno tras otro hacia fuera, escapados y contados en el resumen) y el reparto en planta (todos
los postes debajo, y con un lado para cada uno, sus filas alineadas, el paso de siempre entre postes de lados distintos
y el hueco que crece entre dos del mismo lado, el zigzag del hilo con el descentramiento en cm, aisladores entre sus
vecinos por KP con el rótulo en su vano, el KP en km+m y las estaciones en filas que no se pisan), ningún texto que
pise a otro, ni a un poste ni a un seccionador, en una vía apretada con sus estaciones, las vías filtradas por
paquete, estación del paquete, estado y perfiles; los perfiles elegidos por paquete y por una de sus vías con lo
principal de cada fila y el KP en km+m, su ficha desde la fila (el dibujo con sus cotas en sus unidades, sus datos,
sus medidas y sus ménsulas, y las flechas y ← y → por los vecinos de la vía), la que ya no existe y el vecino que
desapareció, y el dibujo de un perfil (a escala, lo que falta a trazos y sin cota, lo que se sale en el tope, un
túnel, ningún texto que pise a otro y el texto escapado); el sondeo compartido (cada pasada en su hilo virtual, en el hilo del reloj sin
ellos, y la que termina con su pantalla ya cerrada sin aviso) y las fechas en la zona del navegador
(pintar, escribir, los días de un filtro y la zona por defecto); los trabajos: subir y
lanzar una importación, el progreso llegando por `pollOnce()` + `UI.access()` hasta el enlace de
descarga y el botón de errores (que pide el detalle), el 429 apuntado como rechazado con su aviso,
un trabajo propio fuera de la página seguido por su familia, la lista paginada y filtrada en el
servicio, los lanzadores según permisos, un tipo o un estado desconocidos sin descarga, sin
detalle pedido y sin consultas, y los filtros sin «Desconocido»; los usuarios: el grupo «Usuarios» del menú y su ausencia
sin `users-read`, un rol de realm que no abre la vista, la lista paginada con `first`/`max` y
filtrada en el servicio, la exclusión entre búsqueda y atributo, los controles según permisos,
alta con contraseña temporal y acciones, errores del servicio campo a campo, modificación con
solo lo cambiado, activar/desactivar sin confirmación, borrado confirmado, el parser de
atributos; la ficha: cabecera y pestañas cargadas al abrirse, usuario desconocido de vuelta a la
lista, cada botón y cada panel tras su permiso, perfiles y roles asignados y quitados pintando la
respuesta, contraseña temporal por defecto y la política del realm sobre el campo, el correo de
acciones con su 502 detallado y sin email, modificar y desactivar repintando la cabecera, borrar
de vuelta a la lista; sesiones normales y offline listadas y cerradas una a una o todas con
confirmación, la sesión ajena avisada y recargada, credenciales quitadas con su aviso, y «sacar
a la persona» con sus tres llamadas en orden y parando en el primer fallo; los catálogos: las
rutas estáticas ganan a `:userId`, el catálogo de perfiles con lo que concede y sus miembros
paseados sin total, el de roles por cliente con quién los tiene, y la fila que abre la ficha; el
almacén: los mensajes de sus errores, el grupo «Almacén» con sus catálogos y su ausencia sin
`stock-read`, un rol de realm que no abre la vista, la lista paginada, buscada, ordenada y filtrada
en el servicio, lectura sin controles, alta y modificación con `active`, errores del servicio campo
a campo, el proyecto sincronizado sin botón de modificar, el editor de materiales; las
existencias: cifras y libro de un material en un almacén, la lista bajo mínimo que sigue al almacén
y cuya fila elige el material, el libro filtrado en el servicio, la entrada con su proveedor, la
salida sin stock con su mensaje, la transferencia que exige otro almacén, el ajuste solo con
`stock-adjust`, un tipo de apunte desconocido pintado pero no ofrecido como filtro; las reservas:
la lista filtrada y ordenada en el servicio con las acciones solo en
las filas activas y cancelar solo con `stock-delete`, lectura sin acciones, el alta con su proyecto
obligatorio, la modificación sin tocar el material, liberar, cancelar y consumir confirmados y el
422 `RES-001` notificado, la salida desde una reserva con material, almacén y cantidad fijos y su
`reservationId`, y una reserva en un estado desconocido con solo el historial, el proyecto de una reserva y el proveedor o el proyecto de un movimiento con su codigo y su nombre (con nombre, largo; sin nombre; sin proyecto), en la columna, en los tooltips, en la confirmacion, en el editor y en el historial, y el origen de una reserva y de un movimiento en las tres tablas (con permiso, el enlace a la orden o al parte; sin el, solo el codigo, y cada tipo con el suyo; sin origen, nada; un tipo desconocido o un id que no sirve, el codigo sin enlace y la lista entera), su filtro que viaja como `originCode` y su codigo en el historial de la reserva; los conjuntos: la lista con sus líneas y la disponibilidad ofrecida a quien solo
lee, la disponibilidad por almacén con el componente que limita, el alta con sus líneas (la lista
vacía rechazada antes de llamar, la línea sin material ni cantidad, el material repetido
sustituido) y la modificación con la lista entera y `active`; el historial: paginado y la más
reciente primero con cómo quedó la fila, el 404 como «sin historial» sin notificación, y el de
una reserva desde cualquier fila; el mantenimiento: el grupo con las órdenes como nodo y lo que el
perfil lee de los otros módulos, un rol de realm que no abre las vistas, los mensajes de sus
códigos, nombres de vías y paquetes (y `#id` sin `config-read`, sin llamar a configuración), la
descarga de un fichero; activos filtrados en el servidor, buscados por tipo, paquete y vía con la selección en la URL, el alta de un tramo con su rango, el
activo sincronizado que solo cambia descripción e intervalo (y vacía el intervalo) y se desactiva aquí con su aviso, el estado
que dice quién desactivó un activo y la reactivación solo de lo desactivado aquí, desactivar y
reactivar un tramo,
equipos y catálogos de lectura; órdenes filtradas, el alta con su activo buscado, vaciar la
fecha y el equipo con el `CON-001` de una versión vieja y el diálogo abierto, el proyecto de almacén
que no se vacía sin `stock-read`, la ficha
con lo que su estado admite, planificar y el `TRN-001` con el diálogo abierto, `force` solo con
supervise, las tareas (añadir, generar, también con los aisladores, modificar, cancelar), generar por
filas en varias vías del EP con su previsualización, una orden sobre un aislador que genera desde su EP con
lo que falta dicho antes de llamar y el 400 con el diálogo abierto, y una orden sin EP que solo genera su
tramo, el historial de estados; turnos
filtrados, el alta con su vía y sus seccionadores, iniciar y cerrar, asignar tareas con las
rechazadas resumidas, quitar una abierta del turno (y no lo terminado ni con el turno cerrado), los
perfiles filtrados siempre por un estado, ejecutar una tarea con su checklist, sus defectos y su material, completar
desde la orden eligiendo un turno en curso de su vía (o de las dos de un aislador que las une); inspecciones con su turno, su defecto (`force` si es
leve) y su orden correctiva, o los enlaces a ellos, y sus puntos contestados; defectos vinculados,
resueltos y descartados con sus motivos, los de una orden; las líneas de material con su almacén y
lo que admite cada una (la reservada se comprueba; la rechazada, con su motivo, se reintenta y dice
por qué el almacén vuelve a decir que no), el alta desde el almacén, quitar una reservada con su aviso y el almacén
caído notificado, el `MAT-001` al completar y el proyecto de almacén de la orden, y una línea con
una petición al almacén sin respuesta (su estado y su tooltip, las cantidades de solo lectura, sin
«Quitar» con una salida y, con una reserva, avisando de que pasa por el almacén, y el proyecto de la
orden de solo lectura mientras dure); los informes (el
avance con sus nombres y porcentaje, el mensual con sus 24 meses, las descargas de punta a punta
con el `_download` de Karibu, y el parte del turno en su pestaña, con sus inspecciones); el historial de cada ficha y el
de un activo sin revisiones; las notificaciones: la campana con su número, solo con
`notification-inbox` (un rol de realm no la da), sin número con nada sin leer, refrescada con
`pollOnce()` + `UI.access()` hasta «100+» y con un fallo que deja el número como estaba, el menú
con la bandeja, el registro como nodo y los accesos cada uno tras su permiso, la bandeja que abre
con las no leídas y filtra y ordena en el servicio, abrir una notificación marcándola y siguiendo
su enlace con sus filtros hasta el registro, la leída que no se vuelve a marcar y la que no tiene
enlace, «marcar todas», el `NTF-404` notificado sin abrir nada, la línea del registro tras una
notificación solo con `notification-activity-read`; el registro filtrado y ordenado en el servicio
sin ofrecer los accesos, una categoría nueva como «Desconocido», la ráfaga con su recuento y la
fundida, el detalle con su `payload`; los accesos desde el enlace de una regla con el usuario en
la URL, filtrados en el servicio, un resultado nuevo como «Desconocido» y su detalle) y
`MtoBackofficeApplicationTests` (contexto completo sin Keycloak ni gateway, con los clientes de
cada servicio y los seis clientes cuyos roles son permisos; redirección al login; sonda de
salud; ausencia de artefactos comerciales; las dos hojas de Lumo en el shell y la del estilo detrás, que
pide solo lo que la aplicación sirve en `assets/`, con la letra y el verde de mto-frontend, y el favicon; la aplicación en hilos
virtuales, también el executor de tareas que usa Vaadin, `theApplicationRunsOnVirtualThreadsAndSoDoesTheTaskExecutorVaadinUses`;
el timeout de sesión del servlet y `vaadin.close-idle-sessions`, que `ViewLayerTest` comprueba además en el servicio de Vaadin;
el manejador de renovación puesto en el manager, el login que canjea el código y verifica el ID token con los
beans con plazo, y la siguiente petición de una sesión, por la cadena
de filtros real, con los roles del último token). Que el menú, la campana, los botones y la vista
cambian en la siguiente navegación tras un token con otros roles es un caso de `ViewLayerTest`
(`aRefreshedTokenWithOtherRolesChangesTheMenuTheButtonsAndTheViewsAtTheNextNavigation`). Lo que trajo la
convivencia con mto-frontend son casos de esas mismas clases: el enlace a la SPA con su query, el
tipo padre y los `extras` de un catálogo, la referencia vaciada, el aviso fijo de la lista de
trabajos, la pestaña oculta, las descargas fallidas, los cambios de usuarios, los desempates, lo
retirado en los filtros del almacén, las fichas de mantenimiento ante un fallo y los enlaces de
las notificaciones. Y las cinco diferencias que cerró la fase 9 de la SPA: una petición por página y
un fallo avisado una vez, el catálogo de roles una vez por pantalla, las filas que se abren con doble
clic o con su botón y no con un clic, el `ACT-404` dentro de su diálogo y los números de cada diálogo
(lo que no cabe en la columna, el mínimo con su mensaje, la medida que el campo no sabe leer). Los
recursos (fase 10) son casos de esas mismas clases: en `ClientLayerTest`, las personas, el organigrama
con sus linemen, los modelos, los sitios, los vehículos con sus ubicaciones y el tablero, el turno con
su dotación, sus vehículos y sus aparcamientos, y el 202 de una generación con su operación; en
`ViewLayerTest`, el menú de recursos y sus permisos, el personal, el árbol y la ficha de una unidad con
la regla de 2 a 6, los modelos por secciones, los vehículos y dónde están, el tablero, el vehículo por
defecto de un equipo, el equipo sincronizado de solo lectura, la dotación del turno y su cierre con
aparcamientos (el error del servicio en la fila de la que salió, aunque las de antes no viajaran), la
generación seguida hasta su resultado, su fallo (también con un código que no es estándar), un estado
terminal desconocido que cierra, avisa y relee, y su 429, la ubicación que solo comprueba lo que se ve y la
de una movilidad desconocida, que parte de «Desconocida», el botón del turno de una ubicación con el nombre
de su fila, un instrumento con la calibración caducada marcado como en mto-frontend, el alta de una
inspección sobre un aislador que une dos vías (los turnos de las dos, y otro activo que vacía el turno), y las rutas de recursos
iguales a las de la SPA. Las cualificaciones y caducidades de `mto-resources` también: en
`ClientLayerTest`, el catálogo de tipos (una clase nueva como `UNKNOWN`), las cualificaciones de una
persona con su `QUA-001`, los documentos de un vehículo con su `VDO-409`, los instrumentos con
«calibración caduca antes de» y su historial, la habilitación del conductor de un modelo (vaciada a
`null`) y los instrumentos de un turno y de su parte, con el `MSI-404`; en `ViewLayerTest`, el estado de
una caducidad, los mensajes de sus códigos, el menú y sus permisos, la ficha de una persona abierta desde
su fila con sus cualificaciones (el alta con los tipos que no tiene, el error del servicio en su campo, el
`QUA-001`, renovar, quitar con confirmación, solo lectura sin `resources-write`), el catálogo de tipos, los
instrumentos, la pestaña de documentos (un tipo desconocido no abre nada), el editor de modelos y los
instrumentos de un turno (un conjunto que se vacía a `null`, el `MSI-404`, la ficha y el parte, de solo
lectura sin `resources-read`). Los puntos de acceso a la vía (fase 4, bloque D) también: en
`ClientLayerTest`, el maestro filtrado por vía, tipo y estado con sus decimales como números, devuelto
entero con su versión y lo desconocido, el 409 `BUS-002` de un nombre repetido y el borrado; el
republicado con `entity=track-access-point` y la vía; una clase y un lado nuevos devueltos como se
leyeron; la lista de `mto-resources` de una vía (una clase nueva como `UNKNOWN`, «sin biviales», y una
página leída por su `content`), la ubicación con `accessPointId`, el 404 `TAP-404` y lo que enseña una
ubicación (`trackAccessPoint` sobre el texto de `accessPoint`, `#id` sin nombre); en `ViewLayerTest`, el
menú, la lista con los nombres de su vía y su estación, un tipo nuevo crudo y sus filtros en el
servicio, lectura sin controles, el editor con lo que se comprueba antes de llamar (KP, toneladas,
coordenadas y la que falta marcada), la copia devuelta entera con su versión, el `BUS-002` con el diálogo
abierto, el borrado confirmado, el republicado acotado por vía que conserva la vía de los perfiles, el
mensaje del `TAP-404`, y el diálogo de ubicación con los puntos de acceso de la vía (solo con una elegida,
pedidos al elegirla, vaciados al cambiarla, el fallo en su ayuda sin aviso, el `TAP-404` que relee la lista
y se dice en su campo, el `VEH-001` con el diálogo abierto) y la ficha y el histórico con su nombre. La fase 5
(ausencias, taller, GPS, equipo de las tareas y puestos y perfiles) también: en `ClientLayerTest`, las
ausencias de una persona (la lista, el alta, el merge-patch con las notas vaciadas y la versión, el
borrado, el `ABS-001` y una clase nueva como `UNKNOWN`), el taller de un vehículo (la lista, el alta, el
merge-patch, abrir, cerrar y cancelar como `POST` sin cuerpo, el `REP-001`, un estado y una clase nuevos
como `UNKNOWN`), el dispositivo GPS vaciado a `null` y el origen «GPS», el informe de puestos y perfiles y
su `KCK-503`, y el equipo de un tipo de tarea (su `PATCH` por código, lo desconocido conservado, `null` al
quitarlos todos y el `CON-001`); en `SecurityLayerTest`, `resources-telematics-write` en el catálogo y en
el mapeo; en `ViewLayerTest`, los mensajes de sus códigos (`SCP-403` sin «no tienes permiso»), la pestaña
Ausencias (los días, lo que se comprueba antes de llamar, el `ABS-001` con el diálogo abierto, modificar,
quitar con confirmación, solo lectura y quitar con `resources-delete`), la pestaña Taller (las acciones de
cada estado, las confirmaciones con su efecto, la ficha releída, el `REP-001`; el alta planificada o
abierta con lo que se comprueba antes de llamar y el `VEH-001`; modificar con las fechas y «Inmoviliza»
según el estado; solo lectura), el campo GPS (su forma, vaciarlo, la ficha y el origen «GPS»), el
diálogo del equipo solo con supervise y write, con lo desconocido y su `CON-001`, y Puestos y perfiles
(sus secciones, el enlace a la persona, el `KCK-503` en su sitio con «Reintentar» y el menú solo con
`resources-read`). El historial de los maestros y de los catálogos (fase 6) también: en
`ClientLayerTest`, el de un perfil y el de una vía tipados contra su subinterfaz (las ménsulas de
entonces, la vía sin hijos, `versionNumber` a `null`, una revisión sin fila, una operación nueva como
`UNKNOWN`) y el de una entrada de catálogo (su tipo, el borrado solo con el id, el 404 `NOT-001` y el
403); en `ViewLayerTest`, el botón solo con `config-audit` y `config-read` (un rol de realm no lo da),
el historial de una vía paginado en el servicio con sus nombres, la línea de cada uno de los siete
maestros, la fila sin revisiones dicha sin aviso y el 403 avisado, y el de una entrada de catálogo con
su tipo, su borrado y la sembrada sin historial. Y la administración de notificaciones: en
`ClientLayerTest`, las reglas y el estado de las fuentes con lo que estrene el servicio, las entregas
con sus filtros, su desempate y su reintento (`DLV-404`, `DLV-409`, y qué estados se reintentan), las
colas de mensajes muertos contadas, miradas y reprocesadas con sus tres errores tipados, el correo de
prueba y el aviso general con sus cuerpos y sus rechazos, y la regla de una audiencia; en
`ViewLayerTest`, los mensajes de sus códigos, el menú (cuelga de la bandeja, solo con el rol de
cliente), cada pestaña pidiendo lo suyo solo al abrirse, las fuentes con «Actualizar» y su fallo, las
colas con sus acciones solo donde hay mensajes y el broker apagado, mirar (y el fallo que no abre
nada), reprocesar (el máximo fuera de rango sin llamar, el resultado en el diálogo, las colas releídas,
el error con el diálogo abierto), las entregas filtradas y ordenadas en el servicio con el reintento
solo donde cabe y la lista releída también si el servicio dice que no, las reglas con su filtro local,
el correo de prueba (lo evidente, el error en su campo, las entregas releídas) y el aviso general (lo
que ofrece, lo que comprueba, la confirmación con a quién va, lo vacío sin viajar, y el rechazo del
servicio con el diálogo abierto). Las cuentas de servicio y uno mismo en Usuarios también: en `ClientLayerTest`, el
usuario con `serviceAccount` y sin la clave (y el prefijo reservado) y los dos 403 tipados con su código;
en `SecurityLayerTest`, el `sub` de la sesión (`CurrentPrincipal.subject`), que no es el nombre y sigue
tras un token renovado; en `ViewLayerTest`, los mensajes de `USR-SVC-403` y `USR-SELF-403`, la fila y la
ficha de una cuenta de servicio (nada que escriba, en la cabecera y en cada pestaña), la fila y la ficha
propias (sin desactivar, borrar ni «sacar a la persona», perfiles y roles leídos con su línea, y lo demás
como siempre; activarse sí, estando desactivado), el alta con el prefijo reservado rechazada en su campo
sin llamar, y un `USR-SVC-403` que aun así llega, dicho con su mensaje y el diálogo abierto. Las plantillas de inspección también: en `ClientLayerTest`, la lista con `lockVersion` y `audit` (una versión de un servicio anterior sin ellas, y un tipo de activo nuevo, que no se escriben), el `POST` con la lista entera sin `version` ni lo vacío y `replacesVersion` solo si había activa, el `PATCH` con `lockVersion` y nunca `version`, y `CON-001`, `TPL-404` y los errores por campo con la ruta de su fila; en `ViewLayerTest`, los cuatro tipos con su activa y las versiones con quién las creó, las acciones solo con supervise y write (ni con uno solo, ni ante un servicio anterior, ni en un tipo desconocido), la versión nueva desde la activa (lo que se comprueba antes de llamar, quitar y bajar puntos, la lista entera con la versión que sustituye, la lista releída con la nueva elegida), desde una anterior y desde nada (los errores del servicio en su campo, en su fila o bajo la lista, el `VAL-001` y el `CON-001` con el diálogo abierto), y renombrar, activar y desactivar con su `lockVersion`, sus confirmaciones y la lista releída, también cuando el servicio dice que no. Todo corre en la JVM sin Docker. En un navegador, contra la plataforma entera, lo prueba el job `e2e` del
CI: `mto-platform/scripts/e2e.sh` construye la imagen de este commit, usa la publicada de cada
hermano y corre el e2e de Playwright de mto-frontend, que recorre las dos aplicaciones. La producción también: en `ClientLayerTest`, el avance por paquete, por vía y por equipo (con lo nuevo como `UNKNOWN`), los partes (la lista con sus filtros y su desempate, el alta, el merge-patch, sus personas, sus líneas y cada transición), sus tres rechazos tipados (`RPT-001`, `PRG-001`, `SCP-403`) y los cantones, las actividades, los objetivos, los equipos y los elementos; en `SecurityLayerTest`, `ProductionRoles` frente al realm y un rol de realm que no abre el módulo; en `ViewLayerTest`, el menú y sus mensajes, el panel con sus cifras y su filtro, la tira de una vía con su texto escapado, la lista de partes, el alta con el paquete de su equipo, lo que ofrece un borrador y a quién, registrar avance sobre elementos y sobre un cantón (lo evidente antes de llamar, el aviso de orden, el rechazo con el diálogo abierto), aprobar y rechazar solo con los dos permisos, quién trabajó, los cantones con su propuesta, un objetivo, una actividad, «Avance» desde una vía y las rutas iguales a las de la SPA. El material de un parte: en `ClientLayerTest`, apuntarlo, quitarlo y sincronizarlo, un estado nuevo como `UNKNOWN` y el parte sin la clave; en `ViewLayerTest`, apuntarlo solo con `stock-read` y con lo evidente comprobado, el almacén por su nombre o por su id, y la línea rechazada que dice por qué y se vuelve a pedir. Los sistemas de tendido (catenaria rígida, tranviaria, feeder y retorno): en `ClientLayerTest`, el sistema de un cantón en su alta y en su parche, uno nuevo como `UNKNOWN` y las actividades con sus sistemas; en `ViewLayerTest`, el editor y la lista de cantones, los tramos que ofrece «Registrar avance», «Aplica a» del catálogo y el dibujo de la rígida y la tranviaria. Marcar avance a mano: en `ClientLayerTest`, el estado de unas vías (con una fase nueva como `UNKNOWN`), marcar y desmarcar sin lo vacío, lo marcado, deshacerlo, los cantones propuestos de una vez y las claves nuevas de la tira; en `ViewLayerTest`, que ni el menú ni la ruta se abren con uno solo de los dos permisos, una actividad y todo al 100 % tras confirmarlo, una casilla que se marca, se quita o lleva a su parte, los cantones enteros y entre dos KP, varios postes de uno a otro, los cantones propuestos, deshacer lo marcado y las cuentas de `Marks`. El mapa de producción: en `ClientLayerTest`, el mapa leído como lo calcula el servicio (una fase y un estado nuevos, el vano sin cantón, las posiciones y el carril); en `ViewLayerTest`, el mapa de la primera vía con cada poste por partes, cada vano y cada cantón (todo escapado), el paquete y la vía de la URL, el fallo dicho en su sitio con «Reintentar», y los enlaces desde la tira y desde el avance por vía. Los equipos con sus vehículos y sus usuarios: en `ClientLayerTest`, el usuario de una persona con sus dos claves y sin ellas, el `PER-001`, un equipo con `vehicles` y sin la clave, el alta con `vehicleIds`, `withoutActiveUser`, los equipos de mantenimiento con sus vehículos y cuál se asigna, el `VAL-001` de `assignedUser`, y los vehículos de un parte, la flota y su 404; en `ViewLayerTest`, el usuario elegido entre los de Keycloak con su `PER-001` en el campo, el estado del usuario y sus enlaces en los dos sentidos, los vehículos de un equipo en su ficha y en su editor, la quinta sección del informe, los equipos de solo lectura, los que ofrece una orden nueva, la persona de una orden elegida o escrita con su rechazo en el campo, el turno sin dotación que no se inicia, y los vehículos de un parte (también ante un servicio anterior). El mapa cartográfico y las coordenadas de un perfil: en `ClientLayerTest`, `GET /tracks/map` con el paquete y cada vía repetida (y sin nada), leído con lo que traiga, y las coordenadas de un perfil de ida y vuelta, vaciadas a `null`; en `ViewLayerTest` (Karibu no ejecuta JavaScript: se comprueba lo que el servidor le pasa al elemento y lo que hace con sus eventos), el menú y el permiso, la selección de la URL en la llamada y en los controles, la respuesta y las opciones que recibe el elemento (los textos sin tildes, cada KP en km+m, sin teselas), la lista con sus recuentos y las vías sin coordenadas al final, las llamadas `fitTrack`, `fitAll` y `openPole`, el aviso sin ningún poste situado, sin vías y el fallo con «Reintentar», «Avance» solo con `production-read` con sus peticiones a producción (una que falla, sin aviso, y vuelta a pedir; «Cargando…» mientras tarda), la ficha y el mapa de producción desde los eventos de un poste, el editor del perfil con sus comprobaciones y su ficha, la paleta igual a la del núcleo copiado, `MapProperties` y las rutas de Infraestructura iguales a las de la SPA; en `MtoBackofficeApplicationTests`, `app.map.*` vacío por defecto. En un navegador lo recorre el e2e de mto-frontend (`infrastructure.spec.js`: una vía con tres perfiles con coordenadas, «3 de 3 postes» en la lista de las dos aplicaciones). El panel y el mapa de mantenimiento: en `ClientLayerTest`, las dos consultas con sus filtros (los días en ISO, una lista con cada valor repetido), en JSON y como fichero, y lo que estrene el servicio como `UNKNOWN`; en `ViewLayerTest`, con los datos de `MaintenanceOverviewSamples` (los de los tests de mto-frontend), el menú y su permiso, las cifras y a dónde lleva cada gráfica, el ámbito y el periodo en la URL, el trozo dibujado con lo que se pulsa en él, los filtros, el cartográfico, lo que se dice cuando falta algo y los nombres que mantenimiento no tiene, dichos por Infraestructura o, sin `config-read`, por su id. El panel de la obra: en `ClientLayerTest`, la consulta con su ámbito y sus días (y sin decirlos), su fichero, y una situación y una fase nuevas como `UNKNOWN`; en `ViewLayerTest`, con los datos de `ProductionDashboardSamples` (los de los tests de mto-frontend), sus cifras y sus gráficas, lo hecho cada mes de la actividad elegida, el ámbito y el periodo en la URL, a dónde lleva cada gráfica y con qué filtros, lo que dice cuando no hay nada hecho, nada previsto o nada que hacer, los nombres que producción no tiene y la curva, con las mismas cuentas que `chartMath.js`.
