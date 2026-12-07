package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.MergePatch;
import com.alejandro.mtobackoffice.client.dto.production.WireRunDto;
import com.alejandro.mtobackoffice.client.dto.production.WireRunRequest;
import com.alejandro.mtobackoffice.client.dto.production.WireRunUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.production.WireSystem;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.Changes;

import java.math.BigDecimal;

/** Modelo mutable del editor de un canton; sus propiedades se llaman como los campos de la peticion. */
public class WireRunForm {

    private String code = "";
    private RefItem trackId;
    private BigDecimal startKp;
    private BigDecimal endKp;
    private BigDecimal lengthM;
    private String notes = "";
    private boolean enabled = true;
    private WireSystem system = WireSystem.FLEXIBLE;

    public static WireRunForm of(WireRunDto run, RefItem track) {
        WireRunForm form = new WireRunForm();
        form.trackId = track;
        if (run != null) {
            form.code = run.code();
            form.startKp = run.startKp();
            form.endKp = run.endKp();
            form.lengthM = run.lengthM();
            form.notes = run.notes() == null ? "" : run.notes();
            form.enabled = run.isEnabled();
            form.system = run.systemOrDefault();
        }
        return form;
    }

    /** El alta; lo vacio no viaja, y sin longitud el servicio pone la distancia entre los dos kp. */
    public WireRunRequest toRequest() {
        // El sistema viaja si no es el de siempre (catenaria flexible), que es el que pone el servicio.
        return new WireRunRequest(code.trim(), trackId == null ? null : trackId.id(), startKp, endKp, lengthM,
                notes == null || notes.isBlank() ? null : notes.trim(), system == null || system == WireSystem.FLEXIBLE ? null : system);
    }

    /** Lo que cambio respecto a lo leido, lo vaciado y la version. Su via no cambia. */
    public MergePatch<WireRunUpdateRequest> toPatch(WireRunDto original) {
        Changes changes = new Changes();
        WireRunUpdateRequest values = new WireRunUpdateRequest(
                changes.text("code", code, original.code()),
                changes.number("startKp", startKp, original.startKp()),
                changes.number("endKp", endKp, original.endKp()),
                changes.number("lengthM", lengthM, original.lengthM()),
                changes.text("notes", notes, original.notes()),
                changes.value("enabled", enabled, original.isEnabled()),
                // Solo si es otro que el leido; uno que no se conoce vuelve sin tocar.
                changes.value("system", system, original.systemOrDefault()));
        return changes.patch(values, original.version());
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public RefItem getTrackId() {
        return trackId;
    }

    public void setTrackId(RefItem trackId) {
        this.trackId = trackId;
    }

    public BigDecimal getStartKp() {
        return startKp;
    }

    public void setStartKp(BigDecimal startKp) {
        this.startKp = startKp;
    }

    public BigDecimal getEndKp() {
        return endKp;
    }

    public void setEndKp(BigDecimal endKp) {
        this.endKp = endKp;
    }

    public BigDecimal getLengthM() {
        return lengthM;
    }

    public void setLengthM(BigDecimal lengthM) {
        this.lengthM = lengthM;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public WireSystem getSystem() {
        return system;
    }

    public void setSystem(WireSystem system) {
        this.system = system;
    }
}
