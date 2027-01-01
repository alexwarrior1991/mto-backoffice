# mto-backoffice

Backoffice web del dominio `MTO` (gestión de infraestructura ferroviaria de catenaria). Es la
primera línea de frontend del dominio: una aplicación **Spring Boot 4.2 / Java 25 + Vaadin Flow 25**
para el trabajo de gestión (catálogos, maestros de infraestructura, importaciones, usuarios, almacén
y mantenimiento), pensada para un equipo con perfil Java y solo con licencias libres (Vaadin core,
Apache 2.0).

```
Navegador  ⇄  mto-backoffice (Vaadin, :8085)  ⇄  mto-gateway (:8090)  ⇄  mto-configuration (:8081)
           protocolo Vaadin                    REST + Bearer de la persona
           sesión en servidor                  servidor a servidor
```

El navegador **nunca llama a la API**: el token de la persona vive en la sesión de servidor y sale
solo hacia el gateway, que lo reenvía tal cual al servicio (cada servicio audita a la persona, no
a la aplicación). CORS no interviene.

Séptimo repositorio del dominio, hermano e independiente de
[`mto-configuration`](../mto-configuration), [`mto-stock`](../mto-stock),
[`mto-maintenance`](../mto-maintenance), [`mto-users`](../mto-users) y
[`mto-gateway`](../mto-gateway); la infraestructura local es de [`mto-platform`](../mto-platform).

## Convivencia con mto-frontend

El dominio tiene **dos aplicaciones web que se usan indistintamente**: este backoffice (Vaadin, en el
8085) y [`mto-frontend`](../mto-frontend), la SPA en React (en el 4200). Tienen las mismas
pantallas, las mismas rutas y las mismas reglas, y las dos entran por el mismo SSO de Keycloak:
quien ya entró en una no vuelve a escribir la contraseña en la otra. `--profile all` de
`mto-platform` levanta las dos.

- **«Abrir en mto-frontend»**, en la barra, abre la pantalla en la que se está (la ruta con su
  query) en la SPA, en otra pestaña. Lo configura `app.frontend.url` (`MTO_FRONTEND_URL`); vacío, o
  sin `http(s)://`, la barra no lo ofrece. La SPA tiene el enlace de vuelta, «Abrir en el
  backoffice».
- **Se mantienen a la par.** Un cambio de comportamiento en una (una regla, un fallo arreglado, una
  llamada distinta, lo que se ofrece o cómo se dice un error) se lleva a la otra en el mismo
  cambio; los textos no tienen que coincidir (aquí siguen sin tildes). Con la fase 8 de la SPA el
  backoffice recogió lo que ella había mejorado al portar cada módulo, entre otras cosas:
  - los catálogos devuelven lo que no conocen y el tipo de los tres que lo tienen;
  - las listas desempatan su orden;
  - una referencia vaciada viaja como `{}`;
  - los trabajos no se consultan con la pestaña oculta;
  - una modificación de usuario sin cambios no llama;
  - una ficha de mantenimiento que no se puede leer ofrece reintentar;
  - el enlace de una notificación sigue la misma regla en las dos.

  Con la fase 9 se cerraron las cinco diferencias que quedaban:
  - cada página de una lista es una sola petición, con su total, y un fallo se avisa una vez;
  - el catálogo de roles de un cliente se pide una vez por pantalla;
  - una fila se abre con doble clic o con su botón, y un clic no abre nada;
  - los números se comprueban igual antes de llamar, con los límites de la columna de cada servicio;
  - una línea del registro que ya no existe se dice dentro de su diálogo.
- **Se prueban juntas en el CI.** El job `e2e` de este repositorio (y los de `mto-frontend` y
  `mto-platform`) levanta la plataforma entera con `mto-platform/scripts/e2e.sh`, con la imagen de
  este commit construida desde el checkout, y corre el e2e de Playwright de `mto-frontend`, que
  recorre las dos aplicaciones: también «Abrir en el backoffice» y vuelta, con la misma ruta, su
  filtro y sin volver a entrar.
- Los enlaces de los correos de `mto-notification` siguen apuntando al backoffice
  (`APP_NOTIFICATION_LINK_BASE_URL`): las rutas son las mismas en las dos, así que cambiarlo es solo
  esa variable.

## Estado: fase 10

- **Fase 0**: circuito completo con lo mínimo. Cliente `mto-backoffice` en el realm, login OIDC,
  marco con menú filtrado por roles y la pantalla de inicio con el diagnóstico del token.
- **Fase 1**: los 17 catálogos (listas de valores) con **una sola vista**, `LovCrudView`, que recibe
  el recurso en la ruta (`/catalogos/pole-types`, `/catalogos/profile-statuses`...). Los 17
  controladores de `mto-configuration` heredan los mismos ocho endpoints y el mismo DTO, así que
  una pantalla cubre 136 endpoints: listar (con filtro local: el servicio devuelve la lista entera),
  alta y modificación en un diálogo, borrado con confirmación (lógico en el servicio), alta múltiple
  pegando `CODIGO;Descripción` por línea (`POST /bulk`) y activar o desactivar la selección
  (`PUT /bulk`). Los errores del servicio se enseñan en su campo: `errors[{field, code, message}]`
  se vuelca sobre el formulario y lo que no se puede atribuir va a una notificación. Cada
  modificación, también cada entrada del lote, lleva el `versionNumber` de la fila que se leyó, y
  el catálogo se relee al guardar: si otra persona guardó la entrada entre medias, el servicio
  responde 409 `CON-001` sin escribir nada y la notificación pide recargar, en vez de pisar su
  cambio.

- **Fase 2**: los seis maestros de infraestructura (paquetes de ejecución, estaciones, vías,
  perfiles, seccionadores y aisladores de sección) bajo `infraestructura/*`, con **paginación en el
  servidor**: el grid pide cada página a `POST /{recurso}/filter` con la página, el tamaño, el orden
  de la columna y el texto de búsqueda (`searchText`, que el servicio aplica a varias columnas), y
  el recuento sale de `totalElements` de esa misma respuesta: una petición por página. Nunca se trae
  el maestro entero: los perfiles son miles.
  Cada maestro tiene su editor con las referencias resueltas (paquete, estación, vía y empresa en
  desplegables; el perfil de un seccionador se busca en el servidor mientras se escribe, y es
  opcional, porque los de los pórticos de subestación y los de puesta a tierra no están en un poste)
  y las entradas de catálogo como desplegables. Un seccionador lleva además su estado normal
  (normalmente abierto o cerrado) y su accionamiento (motor o manual), los dos opcionales, y, si no
  está en un poste, su propio KP y su vía (con poste, el KP es el del perfil: elegirlo lo vacía). Con
  poste, la vía propia es la que maniobra cuando no es la del poste: en un haz de vías (talleres,
  cocheras) un seccionador cuelga a veces del poste de una vía y aísla otra, o une dos que no son la
  del poste; vacía es la del poste, y la lista la enseña en su columna. Uno
  que pone dos vías en paralelo (los de puente) lleva su **vía conectada**, la otra, con poste o sin
  él, que la lista enseña en su columna; que no sea la suya lo dice el servicio, en ese campo. Su
  **estación es opcional**: uno en plena vía, en una zona neutra o en una subestación no es de
  ninguna. Tiene que estar en algún sitio (con su estación, en un poste o con su vía propia), y si
  no, el servicio responde con un 400 sobre la estación, que el editor enseña en ese campo con el
  diálogo abierto. La edición sigue la regla de `README_API.md` §4 del
  servicio: **se edita sobre la fila leída y se devuelve entera**. Lo que la pantalla no conoce
  vuelve tal cual (`extras`), y las colecciones de hijos que no se editan aquí (vías y estaciones
  de un paquete, perfiles de una vía) van a `null`, que para el servicio es «de esta colección no
  digo nada». Para que eso fuera posible el backend
  cambió con la fase: las listas de paquetes, estaciones y vías van sin hijos, los filtros
  booleanos solo filtran si vienen y las empresas se pueden leer (`GET /business-entities`).

- **Fase 3**: los trabajos en segundo plano de `mto-configuration` (`README_ASYNC_JOBS.md`) en
  `trabajos`: exportar los perfiles de una vía a CSV, importar el maestro de perfiles
  (`profile-master.xlsx`) y el catálogo de LOV (`lov-master.xlsx`) con simulación (`dryRun`), y
  republicar los datos maestros. Lanzar es una llamada que responde 202 con el trabajo, o **429 con
  el trabajo ya rechazado** y un `Retry-After` cuando no hay cupo: se apunta igual, como rechazado,
  y se dice cuándo reintentar. Seguirlos es lo que hace `@Push`: mientras la pantalla está abierta
  y hay algo en curso, un reloj compartido vuelve a pedir la página cada dos segundos y lleva el
  progreso al navegador con `UI.access()`. Con los hilos virtuales, cada pasada corre en su propio
  hilo: una pantalla cuyo gateway tarda no retrasa la de las demás. El fichero de un trabajo (el CSV, o el informe JSON de
  una importación, disponible también cuando terminó con errores) se descarga **a través de esta
  aplicación**, con el token de la persona: el navegador nunca habla con el gateway. La lista es
  la del servicio (`GET /jobs`, añadido en `mto-configuration` para esto): todas las familias, del
  más reciente al más antiguo, paginada y filtrable por tipo y estado, así que se ven también los
  trabajos lanzados desde otra sesión o antes de un reinicio; lo que solo sabe esta sesión (con
  qué etiqueta lanzó cada trabajo) se pinta encima, y los errores por elemento se piden al detalle
  al abrirlos.

- **Fase 4**: lo que los editores no tocaban. Las **ménsulas** de un perfil (hasta tres, cada una
  con su brazo de atirantado 1:1) y las **agujas** de un aislador de sección se editan dentro del
  editor del padre, en su propia tabla con alta, modificación y baja; al guardar, si nadie las
  tocó van a `null` y si alguien las tocó va la lista entera, que para el servicio es el estado
  final (`README_API.md` §4: la que no mandas se borra). Los **seccionadores** de un perfil (un poste
  admite varios desde el `V29` de `mto-configuration`) se enseñan en el editor del perfil, de solo
  lectura: el vínculo es de cada seccionador y se cambia en su editor, porque `mto-configuration`
  ignora los que llegan dentro del perfil. En la lista de seccionadores el perfil se muestra
  por su identificador y su KP, que el servicio manda ahora con cada fila (`profileCode`,
  `profileKp`) para no ir perfil por perfil. Y los mensajes de sistema de Vaadin quedan fijados en
  castellano y sin diálogo de sesión caducada: tras un reinicio la pantalla recarga sola y vuelve
  por el SSO (ver «Límites», más abajo).

- **Fase 5**: el módulo **Usuarios** sobre `mto-users`, que administra usuarios, roles
  de cliente y perfiles del realm por la Admin API de Keycloak. U0 deja la base: los roles de
  `mto-users-api` se leen del access token junto a los de `mto-configuration-api`
  (`KEYCLOAK_ROLES_CLIENT_IDS`), `ApiErrorDecoder` entiende el `problem+json` de `mto-users`,
  `UsersClient` cubre la API entera (`/api/users/**`) y el menú agrupa por prefijo de ruta. U1
  trae la **lista de usuarios** (`usuarios`), paginada en el servidor al estilo de Keycloak (el
  grid pide cada tramo con `first`/`max`, nunca más de 200 por petición, y el recuento es el
  `total` de la búsqueda), con búsqueda por texto, filtro por atributo `clave:valor` y por estado;
  la búsqueda y el atributo se **excluyen** (el servicio los rechaza juntos, `SEARCH-400`): escribir
  en uno deshabilita el otro. El alta pide usuario, datos, contraseña temporal (mínimo ocho) y las
  acciones requeridas al entrar; la modificación enseña el usuario en solo lectura y manda **solo
  lo que cambió** (`null` es «no tocar» para el servicio; vaciar un campo viaja como cadena vacía);
  los atributos se editan como texto, una línea `clave=valor` por valor. Activar y desactivar van
  sin confirmación (son reversibles y no cierran sesiones: eso es de la ficha); borrar confirma. U2
  trae la **ficha** (`usuarios/{id}`): cabecera con estado, email, acciones pendientes y
  atributos, botonera con modificar, activar/desactivar, contraseña temporal, correo de acciones
  y borrar (cada botón con su permiso), y una pestaña por cosa que Keycloak guarda aparte, que
  pide sus datos la primera vez que se abre: **Perfiles** (asignar uno de los que faltan y quitar;
  se pinta la lista que devuelve el servicio) y **Roles de cliente** (elegir cliente, luego los
  roles que aún no tiene; quitar es el `DELETE` con cuerpo). La contraseña temporal lo es por
  defecto (la fija otra persona) y la política del realm cae sobre el campo; el correo de acciones
  necesita SMTP en el realm y, sin él, la notificación enseña el detalle del 502. Cambiar la
  contraseña y configurar el segundo factor solo se ofrecen en él a quien tiene además
  `users-password-reset`, porque `mto-users` los rechaza sin él (403). U3 añade a la
  ficha las pestañas **Sesiones** (las normales y las offline, cada una con su lista y su «cerrar
  todas» confirmado; una sola se cierra sin preguntar, y una que ya no exista o no sea de ese
  usuario, `SES-404`, se avisa y se recarga) y **Credenciales** (tipo, etiqueta y fecha, sin
  secretos; quitar confirma y, si es la contraseña, avisa de que la persona no podrá entrar
  hasta que se le fije una temporal), y el botón **«Sacar a la persona»**: las tres llamadas que
  el README de `mto-users` deja al cliente, en su orden (desactivar, cerrar las sesiones, revocar
  las offline), parando en el primer fallo y diciendo qué paso falló y qué quedó hecho. Pide
  `users-write` y `users-sessions-write` a la vez. U4 cierra el módulo con dos catálogos de solo
  lectura bajo el mismo grupo del menú: **Perfiles de usuario** (`usuarios/perfiles`: la lista con
  filtro local y, para el elegido, lo que concede —roles por cliente y de realm— y sus miembros)
  y **Roles de cliente** (`usuarios/roles`: los roles del cliente elegido, sin los clientes
  protegidos que `mto-users` no lista, y quién tiene cada uno). Los miembros llegan del servicio
  como lista plana y sin total, así que se pasean con «anteriores/siguientes» y una página llena
  es la única señal de que hay más; son asignaciones directas (quien tiene un rol por un perfil
  aparece en el perfil, no en el rol), y una fila abre la ficha. Después, a la par que
  `mto-frontend`, el módulo dejó de ofrecer lo que `mto-users` rechaza por el objetivo (ver
  «Sobre quién no se actúa», más abajo).

- **Fase 6**: el módulo **Almacén** sobre `mto-stock`, el inventario de la nave de
  catenaria: catálogos (almacenes, proveedores, proyectos, materiales), existencias y movimientos
  (entradas, salidas, transferencias, ajustes), reservas, conjuntos con su lista de materiales y su
  disponibilidad, e historial de revisiones. S0 deja la base: los roles de `mto-stock-api` se leen
  del access token junto a los de los otros dos clientes, `ApiErrorDecoder` entiende el JSON de
  error de `mto-stock` (que no es `problem+json`), siete clientes `@HttpExchange` cubren la API
  entera (`/api/stock/**`) y el menú tiene el grupo «Almacén». Antes de las pantallas,
  `mto-stock` ganó lo que la pantalla necesita y la API no daba (su PR previo): `search` por código o
  nombre y `active` en las cinco listas de catálogo, y los proyectos sincronizados desde
  `mto-configuration` expuestos con su origen y rechazados en el `PUT`. S1 trae los **catálogos**
  bajo `almacen/*` (materiales, almacenes, proveedores, proyectos): la lista paginada en el servidor
  con la búsqueda por código o nombre, el estado y el orden de la columna (`search`, `active`,
  `page`, `size`, `sort=campo,asc`; el recuento es `totalElements`), el alta con código y nombre (y
  unidad y stock mínimo en materiales) y la modificación con el estado, que es como se retira uno
  (no hay borrado en `mto-stock`). Un proyecto sincronizado desde `mto-configuration` enseña su
  origen y no se ofrece modificarlo: el servicio lo rechazaría con `PRJ-001`. S2 trae las
  **existencias** (`almacen`, la entrada «Almacén» del menú): se elige un material (buscado en el
  servidor) y, si se quiere, un almacén, y se ven las cifras que calcula `mto-stock` (físico,
  reservado, disponible, mínimo y si está bajo mínimo), el libro de ese material y los materiales
  bajo mínimo; y los **movimientos** (`almacen/movimientos`): el libro entero paginado en el
  servidor con sus filtros (tipo, almacén, material, proyecto, fechas inclusivas, quién lo
  registró, con su nombre de usuario entero y exacto, que compara el servicio) y las cuatro operaciones en un diálogo: entrada (proveedor opcional), salida
  (proyecto opcional), transferencia (dos almacenes distintos; el servicio devuelve dos apuntes) y
  ajuste (positivo o negativo; solo con `stock-adjust`). Nada se calcula aquí: si no hay
  disponible, el servicio responde 409 `STK-001` y la notificación lo dice. S3 trae las
  **reservas** (`almacen/reservas`): la lista paginada en el servidor con sus filtros (estado,
  almacén, material, proyecto; por defecto las activas), el alta (material, almacén, proyecto y
  cantidad; nace activa y reduce el disponible) y la modificación (almacén, proyecto y cantidad;
  el material no cambia) y, solo en las filas activas, liberar (vuelve al disponible sin
  movimiento), consumir (baja el físico), cancelar (con `stock-delete`; el servicio devuelve la
  reserva cancelada) y «salida con esta reserva», que abre la salida de movimientos con el
  material, el almacén y la cantidad fijos porque el servicio exige que coincidan exactamente con
  lo reservado. El proyecto de una reserva, y el proveedor o el proyecto de un movimiento, se
  nombran con su código y su nombre («EP-8 - EP6»), también en el historial, en las confirmaciones
  y en los botones de cada reserva: el código solo (el id interno del paquete) no dice cuál es.
  Reservas, Movimientos y el libro de un material llevan además la columna «Origen»: el código de la
  orden de mantenimiento (MO-000012) o del parte de producción (PR-000003) del que viene cada reserva
  y cada movimiento, tal como lo guarda `mto-stock` (`origin`), con un enlace a su ficha para quien
  puede leerla (`maintenance-read`, `production-read`) y como texto para quien no; lo de antes no
  tiene origen. Reservas y Movimientos se filtran por ese código, entero y exacto (`originCode`).
  Una reserva que ya no está activa no cambia: el servicio responde 422 `RES-001` y
  la notificación lo dice. S4 trae los **conjuntos** (`almacen/conjuntos`): productos virtuales
  definidos por su lista de materiales y sin stock propio; la lista es la de cualquier catálogo,
  el editor lleva la lista de materiales entera (material buscado en el servidor y cantidad por
  conjunto; repetir un material sustituye su cantidad, y no puede ir vacía) y cada fila ofrece,
  también a quien solo lee, la **disponibilidad** por almacén: cuántos se podrían montar ahora y
  qué componente lo limita, tal como lo calcula el servicio
  (`GET /assemblies/{id}/availability?warehouseId`). S5 cierra la fase con el **historial**: cada
  fila de un catálogo (materiales, almacenes, proveedores, proyectos, conjuntos) y de las reservas
  tiene su botón de historial, para quien puede leer: las revisiones que guarda el servicio
  (`GET /{recurso}/{id}/revisions`, paginadas, la más reciente primero) con quién, cuándo, la
  operación, el origen (`HTTP`, `MESSAGING`, `SYSTEM` o `BASELINE`, la foto inicial de lo que ya
  existía), la referencia de correlación y una línea con cómo quedó la fila. Sin revisiones el
  servicio responde 404 y la pantalla dice «sin historial todavía», no un error.

- **Fase 7**: el **esquema de una vía**, desde el botón «Esquema» de cada fila de *Infraestructura ›
  Vías* (también para quien solo lee): una ventana con la vía **en planta, como el layout**, vista desde
  arriba, con sus dos carriles y el hilo de contacto en zigzag según el descentramiento de cada ménsula
  (en cm; hacia el poste, el negativo); cada poste debajo de la vía (el maestro no dice a qué lado está:
  `railPoleDistance` es el desnivel del carril a la base del soporte, no un lado), con sus ménsulas hasta el hilo, sus
  seccionadores hacia fuera (cada uno con la vía que maniobra o la otra, si pone dos en paralelo) y su
  bloque de datos (código, KP, tipo, ménsulas, seccionamientos, estado), alineado fila a fila con los de su
  lado; el vano entre dos postes, en azul; los aisladores de sección sobre la vía, entre los dos perfiles
  vecinos por KP, con su rótulo al otro lado y su línea de llamada; y cada estación que el servicio sitúa,
  una banda sobre la vía con su código y su nombre. Ningún texto pisa a otro: los postes se separan lo que
  piden sus rótulos. El detalle de cada elemento, al pasar por encima; el dibujo, a su tamaño, de la mitad
  al doble o ajustado al ancho. Es esquemático a propósito: no es el layout CAD. Lo que se dibuja es la
  proyección que `mto-configuration` devuelve en **una llamada** (`GET /tracks/{id}/schematic`, añadido
  allí para esto y **cacheado en Redis**, con solo lo que el dibujo necesita): la pantalla no ordena ni
  calcula nada, reparte lo que llega y escapa el texto antes de convertirlo en SVG.

- **Perfiles por paquete y vía, y la ficha de cada uno**: en *Infraestructura › Perfiles*, arriba se
  elige el paquete y después una de sus vías (cambiar de paquete conserva la vía si el nuevo la tiene),
  todo en el servicio, y sin orden elegido los perfiles salen en el orden físico de su vía. Cada fila dice
  lo principal: identificador, KP como en el layout («17+525», también en el nombre de un perfil en todo
  el backoffice), vía, tipo de poste, ménsulas, seccionamientos, vano y estado. El botón «Ficha» de cada
  fila (también para quien solo lee) abre la ficha del perfil (`GET /profiles/{id}/sheet`, una llamada):
  su sección dibujada a escala, en Java puro, con la vía, el poste o el soporte de túnel y cada ménsula
  con su tubo, su tirante, su tubo de atirantado y su brazo, y sus cotas en las unidades del maestro sin
  que ningún texto pise a otro; sus datos, sus medidas y sus ménsulas. Las flechas, y ← y →, pasan al
  perfil anterior o al siguiente de la vía. Los editores dicen las unidades del maestro: el
  descentramiento en cm y las alturas de la ménsula en m.

- **Fase 8**: el módulo **Mantenimiento** sobre `mto-maintenance`: activos de catenaria, órdenes con
  sus tareas, turnos nocturnos, inspecciones, defectos, las líneas de material que se reservan en
  el almacén, informes con su Excel y su PDF, e historial. Antes de las pantallas, `mto-maintenance`
  ganó lo que la pantalla necesitaba (su PR previo): quitar una línea de material (liberando su
  reserva), 400/405 donde daba 500, y que los perfiles de mantenimiento lean configuración y almacén
  (`config-read` y `stock-read` en sus composites, para los nombres de vías, paquetes, materiales,
  almacenes y proyectos). M0 deja la base: los roles de `mto-maintenance-api` se leen del access
  token junto a los de los otros tres clientes, el JSON de error del servicio (el de `mto-stock`,
  con `path` y `method` de más) se lee por los mismos alias y sus códigos se dicen por lo que
  significan (`TRN-001`, el estado no lo admite; `SHF-001`, el turno no admite ese trabajo;
  `MAT-001`, la línea de material; `AST-001`, un dato que manda `mto-configuration`...), y el menú
  tiene el grupo «Mantenimiento», cuyo nodo es la lista de órdenes (`mantenimiento`). M1 trae los
  **activos** (`mantenimiento/activos`: la lista filtrada en el servidor, por su tipo, su paquete y, entre lo
  de ese paquete, su vía o su estación, que quedan en la dirección de la página; el alta de un tramo de vía
  propio y, en un activo sincronizado desde `mto-configuration`, solo la descripción y el intervalo
  del preventivo; desde que `mto-maintenance` separa lo que dice configuración de lo que decide
  mantenimiento, cualquier activo se desactiva aquí, la decisión sobrevive a los datos maestros y el
  estado dice quién lo desactivó) y los catálogos de **equipos**, **tipos de tarea** y **plantillas de inspección**. M2
  trae las **órdenes** (la lista filtrada y la ficha `mantenimiento/ordenes/{id}` con su cabecera,
  los botones que su estado admite —planificar, asignar, iniciar, completar y cancelar— y sus
  **tareas**, añadidas a mano o generadas: una por perfil del tramo y, añadiendo filas, también
  aisladores (RG-03 y RP-02, y RG-04 y RP-03 los que tienen agujas) y seccionadores (RP-07, y RP-06
  los de motor y RG-06 las autoválvulas) de otro tramo, de una vía, de una estación, de todo el EP o elegidos, siempre del EP de la orden, con «Previsualizar» para ver qué pasará con
  cada activo antes de crear nada). M3 trae los **turnos** (lista,
  ficha, iniciar, cerrar, cancelar, asignarles tareas de una orden de su vía y quitar una abierta,
  que vuelve a su orden) y la **ejecución**:
  iniciar una tarea en un turno, contestar su checklist y completarla con los defectos encontrados y
  el material gastado (la de un aislador que une dos vías, desde un turno de cualquiera de las dos).
  M4 trae las **inspecciones** (con sus puntos, el turno en que se hicieron si se elige, y lo que
  generan: un defecto y una orden correctiva, idempotentes) y los **defectos** (vincular a una orden, resolver, cerrar y
  descartar). M5 trae las **líneas de material** de una orden: se reservan en `mto-stock` al
  planificarla, se sincronizan si el almacén no respondió y se quitan liberando su reserva (desde
  que `mto-maintenance` distingue un almacén caído de uno que dice que no, una línea rechazada
  enseña el motivo y se reintenta igual, y una reservada se comprueba por si Almacén liberó su
  reserva; una línea cuya reserva o salida se quedó sin respuesta lo dice, se reintenta sola cada
  5 minutos y, mientras tanto, no ofrece cambiar sus cantidades, quitarla si es una salida ni el
  proyecto de almacén de la orden). M6 trae
  los **informes** (`mantenimiento/informes`: el avance del preventivo y el resumen de un mes, y el
  parte diario en la ficha del turno, con las inspecciones registradas en él), cada uno en pantalla y como Excel o PDF descargados a través
  de esta aplicación, y con ellos el **panel** (`mantenimiento/panel`: el avance de lo revisado y los defectos de un periodo, de
  toda la obra, de un paquete o de una vía, con sus gráficas) y el **mapa** (`mantenimiento/mapa`: cada vía con el estado de cada
  poste, seccionador y aislador y sus defectos por gravedad, dibujada con sus ménsulas o sobre el mapa cartográfico, con sus
  filtros). M7 cierra con el **historial**: el botón «Historial» de cada ficha y de cada
  fila de activos abre las revisiones que guarda el servicio, como en almacén; un activo que solo ha
  llegado por datos maestros no tiene ninguna (allí es SQL nativo) y se dice «sin historial».
  Todo el módulo sigue una regla: la pantalla solo ofrece lo que el estado de la fila admite (copiado
  de las máquinas de estado del servicio para no ofrecer lo que va a fallar), y quien decide es el
  servicio; si otra persona cambió el estado entre medias, llega su `TRN-001` y se notifica.

- **Fase 9**: las **notificaciones y el registro de actividad** sobre `mto-notification`. La
  **campana** de la barra, para quien tiene `notification-inbox` (todos los perfiles del dominio),
  enseña cuántas notificaciones tiene la persona sin leer (`GET /inbox/unread-count`, acotado:
  «100+»), se refresca cada 30 s desde el hilo compartido con `@Push` y abre la **bandeja**
  (`notificaciones`): la lista paginada y filtrada en el servidor, que abre con las no leídas
  (el estado de lectura es de cada persona y el servicio no ordena por él); abrir una la marca como
  leída y sigue su enlace, que es una ruta de esta aplicación puesta por la regla que la creó
  (`/mantenimiento/ordenes/{id}`, `/actividad?category=SYSTEM`...), y «Marcar todas como leídas»
  va hasta la más reciente visible, como hace el servicio. El **registro** (`actividad`, con
  `notification-activity-read`) lista todo lo que pasa en el dominio salvo los accesos, con los
  filtros del servicio (categoría, tipo, quién, sobre qué, gravedad, origen, fechas, y los eventos
  fundidos solo si se piden) y el detalle de cada línea con lo que la fuente publicó; los
  **accesos** (`actividad/accesos`, con `notification-access-read`, que no viene con el registro
  porque llevan usuario e IP) tienen su pantalla, y los enlaces de las reglas llegan a las dos con
  sus filtros en la URL. Nada se calcula aquí: a quién va cada notificación lo resuelve el servicio
  con el token, y un valor nuevo del servicio (una categoría, una gravedad, un resultado) se lee
  como desconocido en vez de romper la pantalla.

- **Fase 10**: el módulo **Recursos** sobre `mto-resources` (`recursos/*`) y mantenimiento adaptado a
  él. **Personal** (`recursos/personal`): las personas con su categoría, buscadas, filtradas y
  ordenadas en el servidor, también por unidad desde la URL (`?unitId=`), con alta, modificación
  (merge-patch con la versión leída), desactivar, reactivar e historial. **Organigrama**
  (`recursos/organigrama`): el árbol entero desplegado (`GET /units/tree`), con el jefe o «Vacante», los
  linemen de cada equipo y sus EP con nombre, y la **ficha de una unidad** con sus hijas o, en un equipo,
  sus linemen: un equipo nace con su jefe y de **2 a 6 linemen**, «Añadir lineman» se apaga con 6,
  «Sale del equipo» con 2, y cambiar varios a la vez es la lista entera (`PUT /members`); el padre solo
  se elige de un nivel superior y de la misma disciplina, y el jefe, de las categorías que admite el
  nivel. **Flota**: los **modelos** por secciones según su movilidad (solo vía, bivial con su equipo
  ferroviario 9A/9B/9C, solo carretera) y sus capacidades con sus cifras; los **sitios de
  aparcamiento**; los **vehículos**, con lo que exige su modelo (matrícula si va por carretera, número
  ferroviario si circula por vía abierta), su ficha con dónde está y su histórico de ubicaciones, y
  «Registrar ubicación» con solo lo que admite su movilidad; y el **tablero** (`recursos/flota/tablero`),
  una tabla por vía y kp, con el vehículo para desempatar, donde un remolcado está donde su portador y
  «Actualizar» vuelve a pedirla, sin sondeo. Todas esas reglas (la de 2 a 6, los niveles, las
  categorías, la movilidad) están copiadas del servicio solo para no ofrecer lo que va a fallar: quien
  decide es `mto-resources` (409 `UNI-001`, `VEH-001`). En **mantenimiento**, los equipos se leen (se crean y se
  cambian en Recursos > Organigrama: su jefe, su supervisor, sus linemen y sus vehículos, con el principal
  marcado, y botones a su unidad y a su vehículo principal; uno local de antes, «Local (ya no se usa)»), y una
  orden o un turno nuevos solo ofrecen los activos de `mto-resources` (lo demás sería 409 `TEA-001`); el **turno** elige su jefe, su supervisor, sus linemen y sus
  vehículos en `mto-resources` (con `resources-read`; vacíos en el alta, los copia el servicio del
  equipo), y **cerrarlo dice dónde queda cada vehículo** (un sitio que alcanza por su movilidad, una vía
  y su kp, o un texto), que es lo que `mto-resources` lee para moverlo; y **generar tareas** de un EP
  grande va con `Prefer: respond-async, wait=5`: si el servicio no termina en esos segundos contesta
  202 con la operación, y el diálogo la sigue cada 2 s hasta su resultado (cerrarlo deja de seguirla y
  avisa de que continúa en el servicio).

- **Cualificaciones y caducidades** de `mto-resources`, a la par con mto-frontend. La lista de
  **Personal** abre la **ficha de una persona** (`recursos/personal/:personId`, con doble clic o con
  «Abrir»), con su cabecera y la pestaña **Cualificaciones**: una de cada tipo, con su referencia, cuándo
  se expidió, cuándo caduca y su estado («Caducada» si el servicio lo dice, «Caduca en N días» cuando
  faltan 30 o menos, «Vigente»); el alta ofrece los tipos activos que no tiene, renovar es cambiar la
  caducidad y quitar pide confirmación. El **catálogo de tipos de cualificación**
  (`recursos/cualificaciones`) pide el permiso de conducir solo en uno de esa clase. Los
  **instrumentos** (`recursos/instrumentos`: pértigas, detectores de tensión, equipos de medida) se
  filtran también por «calibración caduca antes de», con el estado de su calibración y su historial. La
  ficha de un vehículo gana la pestaña **Documentos** (la ITV, el seguro, los certificados de la grúa y
  de la plataforma), uno de cada tipo, y el editor de modelos, la **habilitación del conductor**. En
  **mantenimiento**, el turno elige sus **instrumentos** de `mto-resources` (los activos, con hasta cuándo
  están calibrados), y su ficha y su parte los enseñan. Lo caducado a la fecha del turno no entra en él:
  lo dice `mto-maintenance` (409 `SHF-001`), no esta pantalla. Esas fichas son también los enlaces de
  los avisos de caducidad de `mto-notification`.

- **Mapa cartográfico de la catenaria**, a la par con mto-frontend (`infraestructura/mapa`, «Mapa», en
  Infraestructura detrás de «Accesos a via», con `config-read`). Dibuja las vías de un paquete (o de toda
  la obra, o las que se elijan) por las **coordenadas de sus postes**, que se ponen en el editor de cada
  perfil («Latitud» y «Longitud», en grados decimales, con las comprobaciones de un punto de acceso: su
  rango, seis decimales y las dos o ninguna) o al importar el maestro, y que su ficha dice en
  «Coordenadas»: la línea de cada vía, sus postes y los accesos a vía, con un color por vía o, con
  `production-read`, con el estado de la obra de cada poste y de cada vano («Avance», que pide a
  `mto-production` el mapa de cada vía, cuatro a la vez, y pinta cada una cuando llega; la que falla se
  queda «Sin datos de obra», sin aviso). La lista de la derecha dice cuántos postes de cada vía están
  situados, encuadra y resalta cada una, enlaza su mapa de producción y busca un poste; el popup de un
  poste abre su ficha y su mapa de producción. La selección viaja en la URL
  (`?executionPackageId=4&trackId=7,8&color=progress`), como en la SPA, así que «Abrir en mto-frontend»
  lleva al mismo mapa. Lo dibuja en el navegador el mismo núcleo que en la SPA (`src/main/frontend/geomap`,
  copiado de allí, sobre Leaflet 1.9.4, BSD-2), dentro de un elemento propio, `<mto-geo-map>`: no es
  Vaadin Maps. Necesita `mto-configuration` con `GET /tracks/map`. El fondo (unas teselas) es opcional y de
  cada entorno: `MTO_MAP_TILES_URL` y `MTO_MAP_TILES_ATTRIBUTION`; sin ellas, un fondo liso. Esta aplicación
  no manda ninguna cabecera CSP, así que las teselas no necesitan nada más.

- **Puntos de acceso a la vía**, a la par con mto-frontend: por dónde un vehículo bivial sale de la
  carretera y se encarrila. Son un **maestro más de Infraestructura** (`infraestructura/accesos`,
  «Accesos a via», el maestro `V28` de `mto-configuration`): la lista paginada en el servidor con el
  nombre de su vía y de su estación, su KP en metros, su tipo (acceso preparado, paso a nivel, base o
  cochera), su lado, si admite biviales y sus cargas máximas, filtrada por texto, vía, tipo y estado; el
  editor sobre la fila leída, devuelta entera con su versión (el tipo y el lado vuelven como se leyeron,
  también uno que esta versión no conoce, que se enseña crudo), y el borrado (lógico) con confirmación.
  Antes de llamar se comprueba lo que dice la columna: el KP y las toneladas no negativos y con sus
  cifras, la latitud entre -90 y 90 y la longitud entre -180 y 180 con 6 decimales, y las dos juntas (se
  marca la que falta); un nombre repetido en la vía es el 409 `BUS-002` del servicio. Los **trabajos**
  republican también los puntos de acceso (`entity=track-access-point`), acotados por vía como los
  perfiles. Y en **Recursos**, «Registrar ubicación» ofrece, en cuanto se elige la vía, el **punto de
  acceso** por el que encarriló: los activos de esa vía, tal como los tiene `mto-resources`
  (`GET /api/resources/track-access-points?trackId=&enabled=true`), que se vuelven a pedir y se vacían al
  cambiar de vía, con «sin biviales» en los que no sirven para encarrilarlos, y viajan como
  `accessPointId`. Si le vale al vehículo (biviales, acceso preparado, pesos) lo decide `mto-resources`
  (409 `VEH-001`); uno que ya no existe o aún no ha llegado a Recursos es su 404 `TAP-404`, que vuelve a
  pedir la lista y se dice en el campo; los dos con el diálogo abierto. La ficha del vehículo y su
  histórico enseñan el nombre del punto de acceso (`trackAccessPoint`) y, sin él, el texto libre de
  siempre (`accessPoint`, «Acceso (texto)» en el diálogo de una bivial en vía o por carretera).

- **Ausencias, taller, GPS, equipo de las tareas y puestos y perfiles** (fase 5), a la par con
  mto-frontend. La ficha de una persona gana la pestaña **Ausencias** (vacaciones, baja, formación,
  asuntos propios u otra, con sus dos fechas incluidas y los días que dura): el fin no es anterior al
  inicio, lo que se solapa con otra suya es el 409 `ABS-001` del servicio con el diálogo abierto, la
  clase solo se ve aquí (a mantenimiento le llegan las fechas, que dejan a la persona fuera de los turnos
  de esos días) y quitarla pide confirmación. La ficha de un vehículo gana la pestaña **Taller**: sus
  reparaciones (avería, revisión, inspección, modificación u otra) con su estado, si inmovilizan el
  vehículo, sus fechas previstas, cuándo se abrieron y se cerraron, el taller y el coste; el alta elige
  si nace **planificada** (con su inicio) o **abierta ahora**, y cada fila ofrece lo que admite su estado
  (planificada: abrir, modificar y cancelar; abierta: cerrar, modificar y cancelar; cerrada o cancelada:
  modificar), confirmando el efecto sobre el vehículo, que se relee después (una que inmoviliza, abierta,
  lo pone «En reparación»; cerrar o cancelar la última lo devuelve a «Operativo»). El editor de vehículos
  gana el **dispositivo GPS** (comprobado antes de llamar; vaciarlo lo quita), la ficha lo dice, y una
  posición que llega por él tiene el origen «GPS». En **mantenimiento**, los tipos de tarea enseñan el
  **equipo que exigen** (plataforma aislada, puesta a tierra) y, con `maintenance-supervise` y
  `maintenance-write`, se cambia en su fila (merge-patch con la versión leída; uno que esta versión no
  conoce se conserva). Y **Puestos y perfiles** (`recursos/discrepancias`) enseña el informe de
  `mto-resources` que cruza la categoría de cada persona con el perfil de puesto de su usuario: con otro
  perfil, con varios, sin ninguno y con perfil y sin ficha, cada persona enlazada a su ficha; con Keycloak
  caído (503 `KCK-503`) lo dice en su sitio, con «Reintentar». Escribir en mantenimiento algo de un EP
  fuera del ámbito de la persona es el 403 `SCP-403`, que se dice con el detalle del servicio («Queda
  fuera de tu ámbito»), no como «no tienes permiso».

- **Historial de los maestros y de los catálogos** (fase 6). Cada fila de cada maestro de
  Infraestructura y de cada catálogo ofrece, a quien tiene `config-audit` **y** `config-read` (los
  perfiles `mto-auditor` y `mto-admin`), el botón **Historial**: las revisiones que guarda
  `mto-configuration` (`GET /api/configuration/{recurso}/{id}/revisions`), en el mismo diálogo que
  almacén y mantenimiento, paginadas en el servicio y la más reciente primero, con quién, cuándo, la
  operación, el origen (`HTTP`, o `SYSTEM` para un trabajo o una importación), la correlación y una
  línea que dice cómo quedó la fila, con los nombres de su vía, su estación, su paquete y sus
  catálogos (los de hoy: cada revisión guarda a qué apuntaba, no cómo se llamaba). Una fila sembrada
  por una migración no tiene revisiones: el servicio responde 404 y se dice «sin historial todavía».
  El borrado de una entrada de catálogo es físico y su revisión solo guarda el id: se dice «Borrada
  del catálogo», y sus datos están en la revisión anterior.

- **Plantillas de inspección** (fase 6), en `mantenimiento/plantillas`. Una plantilla está versionada por
  tipo de activo y como mucho una versión está activa en cada tipo: es la que copia una inspección al
  crearse. La pantalla enseña los cuatro tipos de activo con su versión activa (también el que no tiene
  ninguna), todas las versiones —la activa y las anteriores, con quién creó cada una y cuándo— y los
  puntos de la elegida. Con `maintenance-supervise` y `maintenance-write` juntos se mantienen desde ahí,
  sobre lo que `mto-maintenance` deja escribir: **«Nueva version»** de un tipo (su nombre y la lista entera
  de puntos en orden, partiendo de la activa, de otra versión o de nada; nace activa y la activa pasa a
  anterior), y de una versión que existe, **renombrarla** y **activarla o desactivarla**, con una
  confirmación que dice el efecto (desactivar la activa deja las inspecciones nuevas de ese tipo sin
  checklist). Los puntos de una versión no se cambian y nada se borra: las inspecciones hechas guardan los
  suyos. Si otra persona escribió antes (409 `CON-001`), el diálogo sigue abierto y se pide recargar. Ante
  un `mto-maintenance` anterior, que no manda `lockVersion`, la pantalla se queda en solo lectura.

- **Administración de notificaciones** (fase 6), en `notificaciones/administracion`, con
  `notification-admin` y colgando de «Notificaciones» en el menú. Son cinco pestañas que piden sus datos
  al abrirse, sobre la API de administración de `mto-notification` (`/api/notifications/admin/**`):
  **Fuentes** (los mensajes del inbox por fuente y estado, hasta dónde ha leído el lector de Keycloak y
  quién lo tiene arrendado, las ráfagas abiertas y las entregas por estado, con «Actualizar»);
  **Mensajes muertos (DLQ)** (lo que guarda la cola de mensajes muertos de cada fuente; donde hay
  mensajes, «Mirar» enseña los primeros 20 sin sacarlos —sus metadatos, por qué los apartó el broker, por
  qué no llegarían al inbox y lo que el inbox guarda de ellos, nunca el cuerpo— y «Reprocesar» los pasa
  otra vez por el consumidor de la fuente, de 1 a 100 de una vez, y dice en el mismo diálogo qué fue de
  cada uno; con RabbitMQ apagado en el despliegue se dice y no hay acciones); **Entregas** (los correos,
  paginados, filtrados por estado, canal y notificación y ordenados en el servicio, con «Reintentar» en
  las fallidas y las omitidas); **Reglas** (las cargadas, de solo lectura, con filtro local) y **Avisos
  manuales**: el **correo de prueba** y el **aviso general**, que se confirma antes de enviarse porque
  llega a personas de verdad. Sus errores se dicen por lo que son (`SRC-404`, `SRC-409`, `SRC-503`,
  `DLV-404`, `DLV-409`, `NTF-422`), con el diálogo abierto.
- **Fase 11**: el módulo **Producción** sobre `mto-production` (`produccion/*`), a la par con mto-frontend:
  el avance de la obra de catenaria. El **avance** (el total ponderado, cada actividad con lo hecho de lo
  aplicable y lo previsto a hoy, y cada vía), el **panel de la obra** (`produccion/panel`: cómo va toda ella, un paquete o una
  vía frente a lo previsto, con sus gráficas, en pantalla, PDF y Excel), el **mapa de producción** (`produccion/mapa`: una vía dibujada con
  lo que lleva hecho, cada poste por partes, cada vano con su tendido y cada cantón con su avance), la **tira de una vía** (cada poste con el estado de cada
  actividad, y sus cantones con sus metros; también desde «Avance» en *Infraestructura › Vías*), **marcar avance** a mano
  para lo que ya estaba hecho antes de usar la aplicación (`produccion/marcar`: una actividad o una fase al 100 %, o postes,
  ménsulas, equipos y cantones uno a uno, para quien aprueba los partes), los
  **partes diarios** de los equipos de construcción (quién trabajó y qué se hizo; enviar, aprobar y
  rechazar con su motivo), los **cantones** con su propuesta desde los anclajes, la **planificación** por
  paquete y actividad, los **rendimientos** por equipo y el **catálogo de actividades**. Las cifras son del
  servicio, que solo cuenta lo de partes enviados o aprobados. Usuarios de desarrollo: `produccion.lector`,
  `produccion.encargado` y `produccion.responsable` (los declara `mto-production`).
- **Equipos con sus vehículos y sus usuarios**, a la par con mto-frontend. En **Recursos**, el usuario de
  una persona se elige entre los de Keycloak (con `users-read`; que exista lo comprueba `mto-resources`, 400
  `PER-001` en el campo), la lista y la ficha dicen «Usuario desactivado» y enlazan a su ficha en Usuarios (y
  la de un usuario, a su persona); un equipo trabaja con sus **vehículos**, uno el principal (uno nuevo
  necesita al menos uno; quien lo dirige necesita un usuario), y Puestos y perfiles gana la sección «Sin
  usuario activo». En **Mantenimiento**, los equipos se leen y una orden o un turno nuevos solo ofrecen los
  activos de `mto-resources`; la persona de una orden se elige entre las personas activas con usuario (con
  `resources-read`), y un turno sin su jefe y dos linemen no ofrece «Iniciar». En **Producción**, un parte
  dice sus vehículos y, en borrador, se cambian enteros entre la flota activa (20 como mucho). Ante un
  servicio anterior, que no manda las claves nuevas, todo sigue como antes.

| Acción sobre un trabajo | Roles de cliente de `mto-configuration-api` |
|---|---|
| Exportar perfiles, consultar, descargar | `config-read` |
| Importar el maestro de perfiles, republicar | `config-import` |
| Importar el catálogo de LOV | `config-import` + `lov-manage` |

| Acción sobre un maestro (también los accesos a vía) | Roles de cliente de `mto-configuration-api` |
|---|---|
| Ver la lista y buscar | `config-read` |
| Nuevo, modificar | `config-write` |
| Borrar (lógico) | `config-delete` |
| Borrar la vía entera (solo en Vías) | `config-delete` |
| Historial de una fila | `config-audit` + `config-read` |

Un maestro del que cuelga algo no se borra: el servicio responde 409 `BUS-002` y la notificación dice
qué cuelga y cuánto. Un perfil se lleva sus ménsulas y sus brazos, y un aislador, sus agujas. «Borrar
la vía entera» se lleva la vía con sus perfiles, seccionadores, aisladores y accesos tras escribir su
nombre para confirmar, y no se deshace.

Los botones siguen los permisos que aplica el servicio a cada catálogo:

| Acción | Roles de cliente de `mto-configuration-api` |
|---|---|
| Ver el catálogo | `config-read` |
| Nuevo, modificar | `config-write` + `lov-manage` |
| Borrar | `config-delete` + `lov-manage` |
| Historial de una entrada | `config-audit` + `config-read` |
| Alta múltiple, activar/desactivar seleccionados | `config-import` + `lov-manage` |

Las pantallas de usuarios (fase 5) siguen los permisos de `mto-users-api`, y ninguno implica otro:

| Acción sobre un usuario | Roles de cliente de `mto-users-api` |
|---|---|
| Ver la lista, la ficha, perfiles, roles, sesiones, credenciales y catálogos | `users-read` |
| Nuevo, modificar, activar/desactivar, enviar acciones por correo | `users-write` |
| Enviar por correo «Cambiar la contraseña» o «Configurar el segundo factor» | `users-write` **y** `users-password-reset` |
| Borrar | `users-delete` |
| Asignar y quitar roles de cliente | `users-roles-write` |
| Asignar y quitar perfiles | `users-profiles-write` |
| Contraseña temporal | `users-password-reset` |
| Cerrar sesiones (normales y offline) | `users-sessions-write` |
| Quitar una credencial | `users-credentials-write` |
| «Sacar a la persona» (desactivar, cerrar sesiones, revocar offline) | `users-write` **y** `users-sessions-write` |

**Sobre quién no se actúa.** Tener el permiso no basta: `mto-users` no admite dos objetivos (403 con
código propio, distinto de `AUTH-403`), y las pantallas no los ofrecen:

| | Una cuenta de servicio (`serviceAccount: true`) | Uno mismo (`id` = `sub` de la sesión) |
|---|---|---|
| Lista | la fila dice «Cuenta de servicio» y solo abre la ficha | sin desactivar ni borrar; modificar sí |
| Cabecera de la ficha | «Cuenta de servicio: solo lectura»; sin modificar, activar/desactivar, contraseña, correo de acciones, «sacar a la persona» ni borrar | sin desactivar, «sacar a la persona» ni borrar; modificar, contraseña y correo sí (y activar, si está desactivado) |
| Perfiles y roles | se leen | se leen, con una línea que dice que nadie cambia sus propios permisos |
| Sesiones y credenciales | se leen: sin cerrar ni quitar | como siempre |
| Si aun así llega el 403 | `USR-SVC-403`: «Una cuenta de servicio no se modifica desde aqui: se administra con el realm.» | `USR-SELF-403`: «Nadie cambia sus propios permisos ni se saca a si mismo: tiene que hacerlo otra persona.» |

En el alta, un nombre de usuario que empiece por `service-account-` (sin distinguir mayúsculas) se
rechaza en su campo sin llamar: el servicio respondería `USR-SVC-403`. Sin `serviceAccount` en la
respuesta (un `mto-users` anterior) nadie es una cuenta de servicio: no se adivina por el nombre.

Las pantallas de almacén (fase 6) siguen los permisos de `mto-stock-api`, que el servicio aplica por
método HTTP (`GET` lee, `POST`/`PUT` escriben, `DELETE` cancela) y ninguno implica otro:

| Acción en el almacén | Roles de cliente de `mto-stock-api` |
|---|---|
| Ver catálogos, existencias, movimientos, reservas, conjuntos e historial | `stock-read` |
| Nuevo y modificar en los catálogos y conjuntos (retirar es modificar con `active=false`) | `stock-write` |
| Entradas, salidas y transferencias; crear, modificar, liberar y consumir reservas | `stock-write` |
| Ajustes de inventario | `stock-write` **y** `stock-adjust` |
| Cancelar una reserva | `stock-delete` |

Las pantallas de mantenimiento (fase 8) siguen los permisos de `mto-maintenance-api`: `GET` lee,
`POST`/`PUT` escriben, `DELETE` borra, y `maintenance-supervise` se exige **además** de
`maintenance-write` para lo que cierra o anula el trabajo de otros:

| Acción en mantenimiento | Roles |
|---|---|
| Ver todo: listas, fichas, informes (y sus ficheros) e historial | `maintenance-read` |
| Nombres y desplegables de vías, estaciones y paquetes | además, `config-read` de `mto-configuration-api` |
| Nombres y desplegables de materiales, almacenes y proyectos; añadir una línea de material | además, `stock-read` de `mto-stock-api` |
| Altas, modificaciones, transiciones ordinarias, ejecutar tareas, reactivar un activo desactivado aquí | `maintenance-write` |
| Desactivar un activo (también uno sincronizado), quitar una línea de material | `maintenance-delete` |
| Cancelar una orden, completarla con `force`; resolver, cerrar o descartar un defecto | `maintenance-write` **y** `maintenance-supervise` |
| Cambiar el equipo que exige un tipo de tarea | `maintenance-write` **y** `maintenance-supervise` |
| Crear una versión de una plantilla de inspección, renombrarla, activarla o desactivarla | `maintenance-write` **y** `maintenance-supervise` |

Los tres perfiles de mantenimiento del realm llevan `config-read`, `stock-read` y `resources-read`,
así que quien los tiene ve también Infraestructura, Catálogos, Trabajos, Almacén y Recursos, en
lectura; con `resources-read` elige además la dotación, los vehículos y los instrumentos de un turno y
nombra los sitios donde se dejaron.

Las pantallas de producción (fase 11) siguen los permisos de `mto-production-api`, y ninguno implica otro:

| Acción en producción | Roles de cliente de `mto-production-api` |
|---|---|
| Ver el avance, el mapa de producción, la tira de una vía, los partes, los cantones, la planificación, los rendimientos, las actividades y los historiales | `production-read` |
| Nombres y desplegables de vías y paquetes | además, `config-read` de `mto-configuration-api` |
| Partes diarios: alta, modificación, quién trabajó, registrar y quitar líneas, enviar | `production-write` |
| Aprobar y rechazar un parte; marcar avance a mano, desmarcarlo y deshacerlo; cantones, objetivos y actividades: alta y modificación | `production-supervise` **y** `production-write` |
| Borrar un parte en borrador o un cantón; quitar un objetivo | `production-delete` |

Las pantallas de recursos (fase 10) siguen los permisos de `mto-resources-api`, y ninguno implica otro:

| Acción en recursos | Roles de cliente de `mto-resources-api` |
|---|---|
| Ver personal, organigrama, flota, tablero, cualificaciones, ausencias, documentos, taller, instrumentos, puestos y perfiles, fichas e historial | `resources-read` |
| Nombres y desplegables de vías, estaciones y paquetes | además, `config-read` de `mto-configuration-api` |
| Personas, unidades, linemen, sitios de aparcamiento, cualificaciones y ausencias de una persona y tipos de cualificación: alta, modificación y reactivar | `resources-write` |
| Modelos, vehículos (con su dispositivo GPS), sus documentos, su taller e instrumentos: alta, modificación, transiciones de una reparación y reactivar | `resources-fleet-write` |
| Registrar dónde está un vehículo (el punto de acceso, entre los de la vía elegida, que se lee con `resources-read`) | `resources-location-write` |
| Desactivar una persona o una unidad, retirar un modelo, un sitio, un vehículo, un tipo de cualificación o un instrumento; quitar una cualificación, una ausencia o un documento | `resources-delete` |
| La pasarela de GPS (`POST /telematics/positions`): ninguna pantalla lo pide | `resources-telematics-write` |

Las pantallas de notificaciones (fase 9) siguen los permisos de `mto-notification-api`, donde el
permiso lo decide el recurso y ninguno implica otro:

| Acción en notificaciones | Roles |
|---|---|
| La campana y la bandeja: ver, abrir y marcar como leídas | `notification-inbox` (lo llevan todos los perfiles del dominio) |
| El registro de actividad y el detalle de cada línea (también desde la bandeja) | `notification-activity-read` |
| Los accesos, con usuario e IP | `notification-access-read` (no viene con el registro) |
| La administración del servicio (`notificaciones/administracion`): fuentes, colas de mensajes muertos (mirar y reprocesar), entregas (y reintentar), reglas, correo de prueba y aviso general | `notification-admin` (los perfiles `mto-notification-admin` y `mto-ops`) |

Esconder un botón es cortesía: la guarda real es `@RolesAllowed` en la vista y el 403 del servicio.
Con los usuarios de desarrollo, `config.responsable` (`mto-admin`) lo ve todo; `config.editor`
(`mto-editor`) ve los catálogos pero no puede tocarlos: le falta `lov-manage`, a propósito.

## Requisitos

- JDK 25. Node lo gestiona el plugin de Vaadin (usa uno global compatible o descarga el suyo).
- `mto-platform` levantado, con la entrada `127.0.0.1 auth.mto.local otel.mto.local` en `/etc/hosts`:
  el `iss` de los tokens es `http://auth.mto.local:8082/realms/mto` y el navegador va a ese mismo
  nombre para entrar.

## Arrancar en local

```bash
cd ../mto-platform && docker compose --profile all up -d && ./keycloak/apply-partials.sh
cd ../mto-backoffice
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

`http://localhost:8085` redirige a Keycloak; entra con un usuario de desarrollo (contraseña `local`).
El módulo de mantenimiento necesita `mto-maintenance` y `mto-stock` levantados además de
`mto-configuration` y el gateway (`--profile all` los trae todos):

| usuario | perfil | lo que ve |
|---|---|---|
| `config.responsable` | `mto-admin` | todo lo de configuración; los `config.*` no llevan `users-*`, así que no ven «Usuarios» |
| `config.editor` | `mto-editor` | lectura; escritura de infraestructura pero no de catálogos (sin `lov-manage`) |
| `config.lector` | `mto-viewer` | solo lectura |
| `almacen.lector` | `mto-warehouse-viewer` | Almacén en solo lectura; nada de configuración ni de usuarios: el menú no ofrece esas pantallas y la URL directa se deniega |
| `almacen.operario` | `mto-warehouse-operator` | Almacén: catálogos, movimientos y reservas, sin ajustes ni cancelaciones |
| `almacen.responsable` | `mto-warehouse-admin` | el módulo Almacén entero (fase 6) |
| `usuarios.responsable` | `mto-users-admin` | el módulo Usuarios entero (fase 5); nada de configuración |
| `usuarios.gestor` | `mto-users-manager` | Usuarios, todo menos borrar |
| `usuarios.lector` | `mto-users-viewer` | Usuarios en solo lectura |
| `mantenimiento.lector` | `mto-maintenance-viewer` | Mantenimiento en solo lectura (con los informes y sus ficheros); configuración, almacén y recursos en lectura |
| `mantenimiento.tecnico` | `mto-maintenance-technician` | Mantenimiento: órdenes, tareas, turnos, inspecciones, defectos y material, sin cancelar, `force`, quitar ni resolver |
| `mantenimiento.responsable` | `mto-maintenance-manager` | el módulo Mantenimiento entero (fase 8) |
| `recursos.lector` | `mto-resources-viewer` | Recursos en solo lectura: personal, organigrama, flota, tablero, cualificaciones e instrumentos |
| `recursos.gestor` | `mto-resources-manager` | Recursos: personas y sus cualificaciones, unidades, linemen, sitios, modelos, vehículos y sus documentos, instrumentos y ubicaciones, sin desactivar, retirar ni quitar |
| `recursos.responsable` | `mto-resources-admin` | el módulo Recursos entero (fase 10) |
| `notificacion.lector` | `mto-notification-viewer` | la bandeja y el registro de actividad; nada más |
| `notificacion.auditor` | `mto-notification-auditor` | además, los accesos |
| `notificacion.responsable` | `mto-notification-admin` | todo lo de notificaciones, también la administración del servicio (`notificaciones/administracion`) |

Todos los perfiles del dominio llevan `notification-inbox`, así que cualquier usuario de desarrollo
ve la campana y su bandeja. El registro lo ven los responsables de cada módulo
(`config.responsable`, `usuarios.responsable`, `almacen.responsable`, `mantenimiento.responsable`),
`config.auditor` (`mto-auditor`) y `config.ops` (`mto-ops`); los accesos, `config.auditor`,
`usuarios.responsable` y `notificacion.auditor`. Qué perfil concede cada rol lo declara cada
servicio en su parcial del realm.

La pantalla **Inicio** muestra el principal, las autoridades y las nueve audiencias del access token
(`mto-configuration-api`, `mto-stock-api`, `mto-maintenance-api`, `mto-users-api`, `mto-notification-api`,
`mto-resources-api`, `mto-production-api`, `mto-field-api`, `mto-gateway-api`):
si falta una, el servicio correspondiente responderá 401 aunque la persona tenga permisos.

Con `dev` el secreto del cliente ya viene puesto (`mto-backoffice-secret`, el que fija
`keycloak/mto-backoffice-dev.json`). El resto de variables:

| Variable | Qué | Por defecto |
|---|---|---|
| `SERVER_PORT` | Puerto | `8085` |
| `KEYCLOAK_ISSUER_URI` | Realm que emite los tokens | `http://auth.mto.local:8082/realms/mto` |
| `KEYCLOAK_CLIENT_ID` | Cliente confidencial de esta aplicación | `mto-backoffice` |
| `KEYCLOAK_CLIENT_SECRET` | Su secreto | vacío (`dev`: el local; `prod`: obligatorio) |
| `KEYCLOAK_ROLES_CLIENT_IDS` | Clientes cuyos roles del access token son los permisos (lista por comas) | `mto-configuration-api,mto-users-api,mto-stock-api,mto-maintenance-api,mto-notification-api,mto-resources-api,mto-production-api` |
| `KEYCLOAK_TOKEN_CONNECT_TIMEOUT` / `KEYCLOAK_TOKEN_READ_TIMEOUT` | Plazos del endpoint de token de Keycloak: canjear el código al entrar y renovar el token de la persona. Sin ellos no había ninguno | `2s` / `5s` |
| `KEYCLOAK_JWK_SET_CONNECT_TIMEOUT` / `KEYCLOAK_JWK_SET_READ_TIMEOUT` | Plazos de la descarga del JWK Set con el que se verifican el ID token y el access token (antes, 30 s + 30 s) | `2s` / `3s` |
| `MTO_GATEWAY_URL` | El gateway | `http://localhost:8090` |
| `MTO_FRONTEND_URL` | La SPA `mto-frontend`, para «Abrir en mto-frontend» (vacío: la barra no lo ofrece) | vacío (`dev`: `http://localhost:4200`) |
| `MTO_MAP_TILES_URL` | Las teselas de fondo del mapa cartográfico (Infraestructura > Mapa): una URL XYZ `http(s)://host[:puerto]/…{z}/{x}/{y}…`, de **un solo host** (sin `{s}`), la misma variable que en mto-frontend. Opcional: vacía, o si no es así, el mapa se dibuja sobre un fondo liso y el navegador no pide nada fuera de esta aplicación | vacío |
| `MTO_MAP_TILES_ATTRIBUTION` | La atribución que exige el proveedor de esas teselas, como texto («© OpenStreetMap contributors»); se enseña en una esquina del mapa. Opcional, y solo con `MTO_MAP_TILES_URL` | vacío |
| `MTO_GATEWAY_CONNECT_TIMEOUT` / `MTO_GATEWAY_READ_TIMEOUT` | Timeouts del cliente HTTP hacia el gateway. El de lectura va por encima de los 15 s que el gateway da a los servicios, para que su 503 (con `Retry-After`) o su 504 (sin él: no se sabe si la operación se hizo) llegue antes que el corte de aquí | `2s` / `20s` |
| `SERVER_SESSION_TIMEOUT` | Inactividad tras la que caduca la sesión de servidor (`server.servlet.session.timeout`); la misma que el idle de la sesión SSO del realm. El latido de Vaadin no cuenta como actividad (`vaadin.close-idle-sessions`) | `30m` |
| `SPRING_THREADS_VIRTUAL_ENABLED` | Hilos virtuales: Tomcat, las tareas de Vaadin y cada pasada del sondeo compartido | `true` |
| `APP_DISPLAY_TIME_ZONE` | La zona de las fechas si el navegador no dice la suya (con él, siempre la del navegador, como en mto-frontend) | `Asia/Jerusalem` |

`.env.example` las recoge todas. Perfiles: `dev` (8085, abre el navegador, secreto local), `test`
(nadie escucha en Keycloak ni en el gateway) y `prod` (realm, secreto y gateway obligatorios).

## Seguridad

- Cliente **confidencial** `mto-backoffice` (Authorization Code con secreto) declarado en
  `keycloak/mto-backoffice-partial-import.json`, con los mismos seis audience mapper que
  `mto-frontend`, el cliente público de la SPA con la que convive. Detalle en `keycloak/README.md`.
- Los permisos son roles de **cliente** de seis clientes: `mto-configuration-api` (`config-read`,
  `config-write`, `config-delete`, `config-import`, `lov-manage`, `config-audit`) para las
  pantallas de configuración, `mto-users-api` (`users-read`, `users-write`, `users-delete`,
  `users-roles-write`, `users-password-reset`, `users-profiles-write`, `users-sessions-write`,
  `users-credentials-write`) para el módulo de usuarios, `mto-stock-api` (`stock-read`,
  `stock-write`, `stock-delete`, `stock-adjust`) para el de almacén, `mto-maintenance-api`
  (`maintenance-read`, `maintenance-write`, `maintenance-delete`, `maintenance-supervise`) para el
  de mantenimiento, `mto-notification-api` (`notification-inbox`, `notification-activity-read`,
  `notification-access-read`, `notification-admin`) para la campana, la bandeja, el registro, los
  accesos y la administración del servicio, y `mto-resources-api` (`resources-read`, `resources-write`, `resources-fleet-write`,
  `resources-location-write`, `resources-delete`) para el personal, el organigrama y la flota.
  Llegan como `ROLE_CONFIG_READ`, `ROLE_USERS_READ`, `ROLE_STOCK_READ`,
  `ROLE_MAINTENANCE_READ`, `ROLE_NOTIFICATION_INBOX`, `ROLE_RESOURCES_READ`... y se comprueban con `@RolesAllowed` en cada vista; cada
  uno sale además cualificado por su cliente (`ROLE_CLIENT_MTO_USERS_API_USERS_READ`). Que un rol
  de un cliente no se confunda con uno de otro depende de que sus nombres no se solapen, cosa que
  `SecurityLayerTest` comprueba. Los roles de realm (`mto-admin`, `mto-users-manager`...) llegan
  solo como `ROLE_REALM_*`: un perfil nunca se confunde con un permiso.
- Keycloak pone los roles en el **access token**, no en el ID token; por eso `BackofficeOidcUserService`
  verifica el access token y saca de él las autoridades. Sin eso, ninguna vista vería un rol.
- Los access token duran cinco minutos. `UserTokenProvider` los refresca desde cualquier hilo
  (también fuera de una petición HTTP: `UI.access()`, push, el sondeo de trabajos y el de la
  campana), pidiéndolos por el
  nombre del principal. Cuando el refresh ya no vale (la sesión SSO ha caducado), la aplicación lo
  dice y ofrece volver a entrar.
- **Nada espera a Keycloak sin plazo** (`app.keycloak.http.*`, las mismas properties que los servicios;
  `KeycloakHttpProperties`, `KeycloakHttpClients`). El endpoint de token, al canjear el código del login y
  al renovar, tiene 2 s de conexión y 5 s de respuesta (el cliente por defecto de Spring Security no
  tiene ninguno, y un Keycloak que aceptaba la conexión y no contestaba colgaba el hilo de la persona), y
  el JWK Set del ID token y del access token, 2 s y 3 s (antes 30 s + 30 s). No se pide el userinfo.
  **Keycloak que no contesta al renovar no es una sesión caducada**: si el endpoint de token no responde
  en su plazo, rechaza la conexión o contesta un 5xx, se dice «No se ha podido contactar con el
  servidor…» (`UnreachableApiException`), el refresh token sigue guardado y la siguiente llamada lo
  vuelve a intentar; «volver a entrar» queda para cuando Keycloak dice que no (`invalid_grant`). Un plazo
  a cero impide arrancar.
- «Salir» cierra también la sesión de Keycloak (`end_session_endpoint`); volver a entrar pide
  credenciales.
- Un cambio de roles en Keycloak se aplica **sin volver a entrar**, en cuanto se renueva el access
  token (cinco minutos como mucho, y solo si la persona está usando la aplicación: sin llamadas no se
  renueva), como en `mto-frontend`. Cada token renovado se verifica y se lee como el del login
  (`AccessTokenReader`), y los permisos de la persona pasan a ser los suyos (`LiveAuthorities`): el
  menú, las vistas (`@RolesAllowed`) y los botones dejan de ofrecer lo retirado y ofrecen lo concedido.
  - Se ve en la **siguiente ida y vuelta al servidor**: la siguiente navegación comprueba la vista con
    los permisos nuevos y repinta el menú y la campana. Los botones de la pantalla que ya está abierta
    no cambian solos: siguen hasta que la pantalla se vuelve a abrir, y pulsar uno retirado es el 403
    del servicio, que se notifica.
  - Los permisos son por persona, no por sesión: dos navegadores de la misma persona comparten el
    token (se guarda por nombre de principal), y cada uno recoge el cambio en su siguiente petición.
  - Un token renovado que no se puede verificar no cambia nada: se queda lo que había.

### Límites

- **Todo vive en memoria: la sesión y los tokens.** El cliente autorizado (access y refresh token)
  está en un `InMemoryOAuth2AuthorizedClientService` y la sesión de Vaadin en la JVM. Un reinicio
  los pierde. Lo que pasa entonces es lo menos malo posible: Vaadin detecta que la sesión ya no
  está y **recarga la pantalla** (el aviso de «sesión caducada» está apagado a propósito en
  `BackofficeSystemMessages`), la cadena de seguridad manda al login de Keycloak y, con la sesión
  SSO de Keycloak aún viva, la persona vuelve a la misma pantalla sin escribir nada. Lo que era de
  la sesión (las etiquetas de los trabajos lanzados, los catálogos cargados) se vuelve a cargar; el
  historial de trabajos no se pierde porque es del servicio. No se persisten las sesiones: la
  serialización de una sesión de Vaadin es frágil y el almacén de tokens se perdería igual.
- **Un login por persona.** El almacén guarda un cliente autorizado por nombre de principal: entrar
  desde un segundo navegador sustituye los tokens, y las dos pestañas siguen funcionando con los
  nuevos. Salir en una cierra la sesión de Keycloak, y la otra deja de poder renovar el token: en
  su siguiente llamada se le dice que vuelva a entrar.
- **Varias réplicas, con afinidad de sesión.** Sin sesiones compartidas ni almacén de tokens externo,
  cada persona tiene que volver siempre a la réplica que la atendió: detrás de un balanceador, con
  afinidad por cookie (ver «Desplegar con varias réplicas»). Sin ella, cada petición que cae en otra
  réplica es una vuelta al SSO.

## Cómo se habla con la API

- Un `RestClient` hacia el gateway (`/api/configuration/**` → `/api/v1/configuration/**`,
  `/api/users/**` → `/api/v1/users/**`, `/api/stock/**` → `/api/v1/inventory/**`,
  `/api/maintenance/**` → `/api/v1/maintenance/**`) con el Bearer de la persona y un `X-Correlation-Id` nuevo
  por llamada, que el gateway acepta y propaga: el mismo id sale en el log del gateway, en el del
  servicio y en la notificación de error que ve la persona.
- Interfaces declarativas `@HttpExchange` escritas a mano, pantalla a pantalla (`client/`). Nada de
  `openapi-generator`: los `/v3/api-docs` no pasan por el gateway y no se van a hacer pantallas
  para los 300 endpoints.
- Los DTO son un **subconjunto**: solo las claves que usa la UI. La paginación de
  `mto-configuration` es la forma DTO `{content, page:{size,number,totalElements,totalPages}}`,
  fijada allí con `spring.data.web.pageable.serialization-mode: via_dto`. La de `mto-users` es la
  de Keycloak: `first`/`max` (`max` ≤ 200) y una página `{content, first, max, total}` solo en la
  búsqueda; las listas de miembros de un perfil o de un rol van planas, sin total. La de `mto-stock`
  es el `Pageable` de Spring por parámetros (`page`, `size`, `sort=campo,asc`, solo atributos de la
  entidad) con la misma página anidada que configuración, y la de `mto-maintenance` también (lo
  que el servicio calcula, como el próximo preventivo, no se ordena). Sus modificaciones son un
  **`PATCH` merge-patch** con la versión leída: los formularios mandan lo que cambió, lo que se
  vació viaja a `null`, y si otra persona guardó antes, el servicio responde 409 `CON-001` y la
  notificación pide recargar. Los equipos no se escriben aquí. Los enumerados de mantenimiento toleran valores nuevos: uno que esta versión no conoce
  se lee como «Desconocido» en vez de romper la página. Los de almacén, historial y trabajos
  también (ver `CLAUDE.md`).
- Errores: `ApiErrorDecoder` entiende el `application/problem+json` de `mto-configuration` (`code`,
  `traceId`, `retryable`, `errors[{field,code,message}]`; sus dos 409 son `CON-001`, un
  `versionNumber` que ya no es el guardado y que se arregla recargando, y `BUS-002`, un valor único
  repetido o una entrada en uso, que no; con `dependents`, un maestro del que cuelga algo, que se dice
  con el detalle del servicio), el de `mto-users` (`errorCode`,
  `correlationId`, `validationErrors[{field,message}]`, `Retry-After` en su 503; sus 403 `USR-SVC-403`
  y `USR-SELF-403` no son falta de permiso y se dicen aparte), el JSON de error
  de `mto-stock` (no es `problem+json`: `error`, `message`, `errorCode`, `correlationId`,
  `validationErrors[{field,message}]`; 409 `STK-001` es falta de stock y un 422 sin campos es una
  regla de negocio), el de `mto-maintenance` (el mismo, con `path` y `method` de más; sus 409 son
  de estado, no de concurrencia, y ninguno pide recargar), el 401/403 del gateway (solo `correlationId`) y el 503 de su circuit breaker
  (`Retry-After`, `service`) y su 504 (el mismo cuerpo, sin `Retry-After`: la petición salió y el servicio
  no contestó en 15 s), y los convierte en `NotFoundApiException`, `ValidationApiException`, `ForbiddenApiException`,
  `SessionExpiredApiException`, `ConflictApiException` o `ServiceUnavailableApiException`. Lo que no
  llega a ser una respuesta lo tipa `TransportFailureInterceptor`, con el `X-Correlation-Id` que se mandó
  como referencia, en dos casos. Si la petición no llegó a salir (el gateway no acepta la conexión, su
  nombre no se resuelve o no se conecta en el `connect-timeout`) es `UnreachableApiException`, el
  `NetworkError` de mto-frontend, y se dice igual («No se ha podido contactar con el servidor. Comprueba
  la conexión y vuelve a intentarlo.»). Si salió y no hubo respuesta en el `read-timeout` (o no se sabe
  clasificar el fallo) es `UnansweredApiException`, el `UnansweredError` de mto-frontend: el servicio pudo
  hacerla, y se dice como el 504, sin invitar a reintentar. **Un 504 no se dice como un 503**: el 503 es
  transitorio («El servicio no está disponible ahora mismo. Inténtalo en N s.»: la petición no llegó a
  salir), y el 504, «El servicio no ha contestado a tiempo. No se sabe si la operación se hizo:
  compruébalo antes de repetirla.», con su referencia, porque el servicio pudo recibirla y hacerla. Como
  en mto-frontend.

## Pruebas

```bash
./mvnw test                      # todo en la JVM: sin Docker, sin Keycloak, sin gateway
./mvnw -B verify                 # lo mismo más el build de producción del frontend
```

Una clase por capa: `ClientLayerTest` (`MockRestServiceServer`), `SecurityLayerTest`,
`ViewLayerTest` (Karibu-Testing, Apache 2.0, sin navegador) y `MtoBackofficeApplicationTests`
(contexto completo). TestBench, el equivalente de Vaadin, es de pago y no se usa.

En un navegador de verdad, contra la plataforma entera, lo prueba el job `e2e` del CI, después de
los tests: saca `mto-platform` (en la misma rama si la tiene) y corre su `scripts/e2e.sh`, que
construye la imagen de este commit, usa la publicada de cada hermano, levanta todo y corre el e2e
de Playwright de `mto-frontend` contra las dos aplicaciones. El informe, las trazas y los logs de
compose quedan en el artefacto `e2e-report`. En local, con Docker y Node 22 y la plataforma parada,
`../mto-platform/scripts/e2e.sh` hace lo mismo.

## Build de producción e imagen

En Vaadin 25 no hay perfil `production`: `./mvnw package` compila el frontend de producción
(`build-frontend` en `prepare-package`) y `vaadin-dev`, la herramienta de desarrollo, es `optional`
y no entra en el jar. El tema tampoco se carga solo: `MtoBackofficeApplication` declara Lumo y sus
clases utilitarias con `@StyleSheet(Lumo.STYLESHEET)` y `@StyleSheet(Lumo.UTILITY_STYLESHEET)`, y
sin ellas la aplicación sale con la letra y los colores del navegador. `Dockerfile` construye esa
imagen (la etapa de build no es Alpine porque el Node que descarga el plugin necesita glibc) y
`compose.yaml` la arranca contra `mto-platform`:

```bash
cp .env.example .env
docker compose up -d --build     # http://localhost:8085
```

El CI (`.github/workflows/ci.yml`, calcado del de `mto-gateway`) ejecuta `./mvnw -B verify`, sube
los informes de surefire, construye la imagen en cada push y la publica en GHCR al entrar en
`master`; antes la arranca con un UID cualquiera del grupo 0 (`--user`), como OpenShift con la SCC
`restricted-v2`: la imagen corre con el `USER 1001` numérico y `/app` es del grupo 0. `mto-platform`
la levanta como el servicio `backoffice` de su `compose.yaml` (perfil `backoffice`, puerto 8085).

### Desplegar con varias réplicas (OpenShift)

El código no cambia para tener varias réplicas, pero la ruta de entrada y el despliegue sí tienen que saber esto:

- **Afinidad de sesión por cookie.** La sesión de Vaadin (el árbol de componentes de cada pestaña)
  y los tokens de la persona viven en la memoria de la réplica que la atendió: si la siguiente
  petición cae en otra, esa réplica no conoce la sesión, Vaadin recarga y la persona vuelve a
  entrar por el SSO. La Route lleva una cookie con nombre propio, que el router usa para volver a la
  misma réplica:

  ```yaml
  metadata:
    annotations:
      router.openshift.io/cookie_name: mto-backoffice
      haproxy.router.openshift.io/timeout-tunnel: 1h
  spec:
    tls:
      termination: edge            # o reencrypt; nunca passthrough
      insecureEdgeTerminationPolicy: Redirect
  ```

  La terminación TLS es `edge` o `reencrypt`, **nunca `passthrough`**: con `passthrough` el router no
  ve el HTTP, así que no puede poner ni leer la cookie y reparte por conexión.
- **`@Push` necesita una conexión larga.** La campana y los trabajos en curso llegan por `@Push`
  (WebSocket, con XHR de reserva): una conexión abierta mientras la pantalla lo está. Un WebSocket ya
  establecido lo gobierna `haproxy.router.openshift.io/timeout-tunnel` (una hora por defecto en el
  router; arriba se deja explícito), no `timeout`. `timeout` (30 s por defecto) solo cuenta en el HTTP
  normal, y con él la reserva por XHR (*long polling*): si un entorno no deja pasar el WebSocket y
  hay que alargarlo, que sea lo justo, porque también deja abierta todo ese tiempo una petición
  colgada. Vaadin vuelve a conectar si se corta, pero cada corte es una reconexión. *No comprobado en
  un clúster: es lo que dice la documentación del router de OpenShift.*
- **Un PDB** (`PodDisruptionBudget` con `maxUnavailable: 1`), para que un drenado de nodos no se lleve
  todas las réplicas a la vez. Una réplica que cae solo devuelve al SSO a las personas que atendía;
  lo que tenían a medio escribir en un diálogo se pierde, como al reiniciar.
- **Sin Spring Session ni sesiones en Redis**, a propósito: es un cliente sin base de datos para los
  tokens, serializar una sesión de Vaadin es frágil y el almacén de tokens se perdería igual (ver
  `CLAUDE.md`, «Un reinicio no deja un diálogo muerto»). La afinidad es lo que hace falta.

El cliente `mto-backoffice` del realm necesita además la URL pública como redirect URI
(`https://<host>/login/oauth2/code/keycloak`) y como post-logout redirect URI, y `KEYCLOAK_ISSUER_URI`,
`KEYCLOAK_CLIENT_SECRET`, `MTO_GATEWAY_URL` y `MTO_FRONTEND_URL` las de ese entorno.

Detrás del router, además, `SERVER_FORWARDHEADERSSTRATEGY=native`: el redirect URI del login se construye
con `{baseUrl}`, y sin las `X-Forwarded-*` del router saldría en `http` y con el puerto del pod, y Keycloak lo
rechazaría. Tomcat solo cree esas cabeceras si la petición llega de una dirección de su lista de proxies
internos (`server.tomcat.remoteip.internal-proxies`, por defecto las redes privadas); si el router llega a
los pods desde otra (con red de host, por ejemplo), hay que añadirla ahí, o el redirect URI vuelve a salir
mal. *No comprobado en un clúster.* Todo esto lo ponen los charts de `mto-platform/deploy/`
(`values/base/backoffice.yaml`).

## Puertos

| | |
|---|---|
| `mto-stock` | 8080 |
| `mto-configuration` | 8081 |
| Keycloak | 8082 |
| `mto-maintenance` | 8083 |
| `mto-users` | 8084 |
| **`mto-backoffice`** | **8085** |
| `mto-gateway` | 8090 |
