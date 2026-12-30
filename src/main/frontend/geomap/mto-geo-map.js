import {createGeoMap} from './geoMapLeaflet.js'
import {maintenanceGeoOptions} from './geoMapMaintenance.js'
import {buildGeoMapModel} from './geoMapModel.js'

/**
 * <mto-geo-map>: el mapa cartografico de la catenaria dentro de Vaadin. Envuelve el nucleo de mto-frontend
 * (geoMapModel.js, geoMapLeaflet.js y geoMapMaintenance.js, copiados tal cual) en un elemento propio y ligero, como hace GeoMap.jsx
 * alli con React. Pinta en el DOM normal (sin shadow DOM), para que apliquen la hoja de Leaflet y geoMap.css, que
 * carga GeoMap.java con @CssImport.
 *
 * Lo que le da el servidor (GeoMap.java), como propiedades:
 * - response: lo que responde GET /tracks/map de mto-configuration, tal cual;
 * - options: {colorBy, fitKey, tiles: {url, attribution}, texts, states, noState, kpTexts, kindLabels,
 *   productionMapPath}. kpTexts dice cada KP de la respuesta en km+m (lo formatea el servidor, con el mismo
 *   KpFormat del resto de la aplicacion), kindLabels, el nombre de cada tipo de acceso, y productionMapPath, la
 *   ruta del mapa de produccion (nula si no se ofrece);
 * - maintenance: el mantenimiento que se pinta encima, o nada: {map, states, severities, kinds, defectPath, texts, dayText,
 *   daysText}. map es lo que responde GET /reports/map de mto-maintenance, tal cual; defectPath, la ruta de la ficha de un
 *   defecto, a la que solo le falta su id; y dayText y daysText, «dia» y «dias». Con el, cada poste va del color de su
 *   revision, y los equipos y los defectos salen en su sitio (geoMapMaintenance.js);
 * - showAccessPoints: si se ven los accesos a via.
 * Y con trackProgress(viaId, {status, map}) y clearProgress(), el mapa de produccion de cada via cuando se
 * colorea por avance, una a una segun llegan (todas juntas en una propiedad viajarian enteras cada vez).
 *
 * El modelo se construye aqui, en el navegador, con buildGeoMapModel, y lo pinta createGeoMap. El mapa se encuadra
 * al llegar el primer modelo con postes y cada vez que cambia options.fitKey (la seleccion); un modelo nuevo con
 * la misma (otro color, un mapa de produccion que llega) no mueve la vista. Mientras nadie la haya movido (ni la
 * persona, con el raton, la rueda, un dedo o el teclado, ni el servidor con fitTrack u openPole), un cambio de
 * tamano del mapa la vuelve a encuadrar: en Vaadin los filtros de encima terminan de pintarse despues que el mapa,
 * y sin esto el encuadre se quedaba hecho para un hueco que ya no era el suyo.
 *
 * Lo que hace el servidor sobre el mapa: fitAll(), fitTrack(viaId) y openPole(posteId). Lo que el mapa le dice,
 * como eventos del DOM: «open-sheet» ({poleId}), «open-production-map» ({trackId, executionPackageId}) y «follow-link»
 * ({href}, la ficha de un defecto).
 *
 * La lista de vias de la pantalla resalta su via en el mapa sin pasar por el servidor: dentro del antepasado
 * [data-geomap-scope] de este elemento, pasar por (o enfocar) algo con data-geomap-track="<id de via>" la resalta,
 * y salir, la deja como estaba.
 */
class MtoGeoMap extends HTMLElement {
    #response = null
    #options = {}
    #maintenance = null
    #showAccessPoints = true
    #progress = {}
    #handle = null
    #container = null
    #observer = null
    #scope = null
    #tilesKey = null
    #fitted = null
    #scheduled = false
    #modelDirty = true
    /** Si la vista sigue siendo la del ultimo encuadre automatico: nadie la ha movido desde entonces. */
    #untouched = false

    #onOver = (event) => this.#highlightFrom(event.target, true)
    #onOut = (event) => this.#highlightFrom(event.target, false)
    #onTouched = () => {
        this.#untouched = false
    }

    get response() {
        return this.#response
    }

    set response(value) {
        this.#response = value ?? null
        this.#invalidate(true)
    }

    get options() {
        return this.#options
    }

    set options(value) {
        this.#options = value ?? {}
        this.#invalidate(true)
    }

    get maintenance() {
        return this.#maintenance
    }

    set maintenance(value) {
        this.#maintenance = value ?? null
        this.#invalidate(true)
    }

    get showAccessPoints() {
        return this.#showAccessPoints
    }

    set showAccessPoints(value) {
        this.#showAccessPoints = value !== false
        this.#invalidate(false)
    }

    connectedCallback() {
        // Lo que Flow puso antes de que el elemento estuviera definido quedo como propiedad suelta: pasa por su setter.
        for (const name of ['response', 'options', 'maintenance', 'showAccessPoints']) {
            if (Object.prototype.hasOwnProperty.call(this, name)) {
                const value = this[name]
                delete this[name]
                this[name] = value
            }
        }
        if (!this.#container) {
            this.#container = document.createElement('div')
            this.#container.dataset.testid = 'geo-map'
            for (const gesture of ['pointerdown', 'wheel', 'keydown', 'touchstart']) {
                this.#container.addEventListener(gesture, this.#onTouched, {capture: true, passive: true})
            }
            this.append(this.#container)
        }
        this.#scope = this.closest('[data-geomap-scope]')
        this.#scope?.addEventListener('mouseover', this.#onOver)
        this.#scope?.addEventListener('mouseout', this.#onOut)
        this.#scope?.addEventListener('focusin', this.#onOver)
        this.#scope?.addEventListener('focusout', this.#onOut)
        this.#invalidate(true)
    }

    disconnectedCallback() {
        this.#scope?.removeEventListener('mouseover', this.#onOver)
        this.#scope?.removeEventListener('mouseout', this.#onOut)
        this.#scope?.removeEventListener('focusin', this.#onOver)
        this.#scope?.removeEventListener('focusout', this.#onOut)
        this.#scope = null
        this.#destroy()
    }

    /** El mapa de produccion de una via: {status: 'loading'|'ready'|'error', map}; sin entrada, cargando. */
    trackProgress(trackId, entry) {
        this.#progress = {...this.#progress, [String(trackId)]: entry ?? {status: 'loading'}}
        this.#invalidate(true)
    }

    /** Olvida los mapas de produccion: todas las vias vuelven a «cargando». */
    clearProgress() {
        this.#progress = {}
        this.#invalidate(true)
    }

    fitAll() {
        this.#render()
        const fitted = this.#handle?.fitAll() ?? false
        this.#untouched = fitted
        return fitted
    }

    fitTrack(trackId) {
        this.#render()
        this.#untouched = false
        return this.#handle?.fitTrack(Number(trackId)) ?? false
    }

    openPole(poleId) {
        this.#render()
        this.#untouched = false
        return this.#handle?.openPole(Number(poleId)) ?? false
    }

    highlightTrack(trackId) {
        this.#handle?.highlightTrack(trackId === null || trackId === undefined || trackId === '' ? null : Number(trackId))
    }

    #highlightFrom(target, on) {
        const row = target instanceof Element ? target.closest('[data-geomap-track]') : null
        if (row) {
            this.highlightTrack(on ? row.dataset.geomapTrack : null)
        }
    }

    /** Varias propiedades llegan seguidas en la misma respuesta del servidor: se pinta una vez, detras de todas. */
    #invalidate(model) {
        this.#modelDirty = this.#modelDirty || model
        if (this.#scheduled) {
            return
        }
        this.#scheduled = true
        queueMicrotask(() => {
            this.#scheduled = false
            this.#render()
        })
    }

    #render() {
        if (!this.isConnected || !this.#container) {
            return
        }
        const options = this.#options ?? {}
        const tiles = options.tiles ?? {}
        const tilesKey = `${tiles.url ?? ''}\n${tiles.attribution ?? ''}`
        if (!this.#handle || tilesKey !== this.#tilesKey) {
            this.#destroy()
            this.#tilesKey = tilesKey
            this.#fitted = null
            this.#modelDirty = true
            this.#handle = createGeoMap(this.#container, {
                tiles: {url: tiles.url ?? null, attribution: tiles.attribution ?? null},
                texts: options.texts ?? {},
                onOpenSheet: (pole) => this.#tell('open-sheet', {poleId: String(pole.id)}),
                onOpenProductionMap: (pole) => this.#tell('open-production-map', {
                    trackId: String(pole.trackId),
                    executionPackageId: pole.executionPackageId === null || pole.executionPackageId === undefined ? '' : String(pole.executionPackageId),
                }),
                onFollowLink: (href) => this.#tell('follow-link', {href}),
            })
            this.#observer = new ResizeObserver(() => {
                this.#handle?.resize()
                if (this.#untouched) {
                    this.#handle?.fitAll()
                }
            })
            this.#observer.observe(this.#container)
        }
        if (this.#modelDirty) {
            this.#modelDirty = false
            const model = this.#response ? buildGeoMapModel(this.#response, this.#modelOptions(options)) : null
            const fitKey = options.fitKey ?? ''
            const fit = Boolean(model?.bounds) && this.#fitted !== fitKey
            this.#handle.setModel(model, {fit})
            if (fit) {
                this.#fitted = fitKey
                this.#untouched = true
            }
        }
        this.#handle.setAccessPointsVisible(this.#showAccessPoints)
    }

    #modelOptions(options) {
        const kpTexts = options.kpTexts ?? {}
        const kindLabels = options.kindLabels ?? {}
        const path = options.productionMapPath
        return {
            colorBy: options.colorBy,
            progress: this.#progress,
            states: options.states ?? {},
            ...(options.noState ? {noState: options.noState} : {}),
            formatKp: (kp) => (kp === null || kp === undefined ? '' : kpTexts[String(kp)] ?? String(kp)),
            accessPointKindLabel: (kind) => (kind === null || kind === undefined ? '' : kindLabels[String(kind)] ?? String(kind)),
            productionMapHref: path ? (trackId, executionPackageId) => productionMapHref(path, trackId, executionPackageId) : () => null,
            texts: options.texts ?? {},
            ...this.#maintenanceOptions(options),
        }
    }

    /** Lo que el mantenimiento cambia del mapa: los colores, el popup de cada poste, las marcas y la leyenda. */
    #maintenanceOptions(options) {
        if (!this.#maintenance) {
            return {}
        }
        const {map, states, severities, kinds, defectPath, texts, dayText, daysText} = this.#maintenance
        const own = maintenanceGeoOptions(map, this.#response, {
            states, severities, kinds,
            defectHref: (id) => `${defectPath}/${encodeURIComponent(id)}`,
            texts: {...texts, days: (days) => `${days} ${days === 1 ? dayText : daysText}`},
        })
        return {...own, texts: {...options.texts, ...own.texts}}
    }

    #tell(name, detail) {
        this.dispatchEvent(new CustomEvent(name, {detail}))
    }

    #destroy() {
        this.#observer?.disconnect()
        this.#observer = null
        this.#handle?.destroy()
        this.#handle = null
    }
}

/** El mapa de produccion de una via, con su paquete: la misma query que ProductionMapView.query. */
function productionMapHref(path, trackId, executionPackageId) {
    const query = new URLSearchParams()
    if (executionPackageId !== null && executionPackageId !== undefined && executionPackageId !== '') {
        query.set('executionPackageId', String(executionPackageId))
    }
    if (trackId !== null && trackId !== undefined && trackId !== '') {
        query.set('trackId', String(trackId))
    }
    const search = query.toString()
    return search ? `${path}?${search}` : path
}

if (!customElements.get('mto-geo-map')) {
    customElements.define('mto-geo-map', MtoGeoMap)
}
