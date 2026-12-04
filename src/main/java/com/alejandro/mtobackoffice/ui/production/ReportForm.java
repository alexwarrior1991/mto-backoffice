package com.alejandro.mtobackoffice.ui.production;

import com.alejandro.mtobackoffice.client.dto.MergePatch;
import com.alejandro.mtobackoffice.client.dto.production.DailyReportDto;
import com.alejandro.mtobackoffice.client.dto.production.DailyReportRequest;
import com.alejandro.mtobackoffice.client.dto.production.DailyReportUpdateRequest;
import com.alejandro.mtobackoffice.client.dto.production.ProductionTeamDto;
import com.alejandro.mtobackoffice.client.dto.production.WorkShift;
import com.alejandro.mtobackoffice.ui.master.RefItem;
import com.alejandro.mtobackoffice.ui.support.Changes;

import java.time.LocalDate;

/**
 * Modelo mutable del editor de un parte diario. Sus propiedades se llaman como los campos de la peticion
 * ({@code teamId} y {@code executionPackageId} guardan lo elegido) para que un error del servicio caiga en su campo.
 */
public class ReportForm {

    private LocalDate reportDate;
    private WorkShift shift = WorkShift.DAY;
    private ProductionTeamDto teamId;
    private RefItem executionPackageId;
    private String notes = "";
    private String incidents = "";

    public static ReportForm of(DailyReportDto report) {
        ReportForm form = new ReportForm();
        if (report != null) {
            form.reportDate = report.reportDate();
            form.shift = report.shift();
            form.notes = report.notes() == null ? "" : report.notes();
            form.incidents = report.incidents() == null ? "" : report.incidents();
        }
        return form;
    }

    /** El alta; lo vacio no viaja. */
    public DailyReportRequest toRequest() {
        return new DailyReportRequest(reportDate, shift, teamId == null ? null : teamId.id(),
                executionPackageId == null ? null : executionPackageId.id(), blankToNull(notes), blankToNull(incidents));
    }

    /** Lo que cambio respecto a lo leido, lo vaciado y la version. Su equipo y su paquete no cambian. */
    public MergePatch<DailyReportUpdateRequest> toPatch(DailyReportDto original) {
        Changes changes = new Changes();
        DailyReportUpdateRequest values = new DailyReportUpdateRequest(
                changes.value("reportDate", reportDate, original.reportDate()),
                changes.value("shift", shift, original.shift()),
                changes.text("notes", notes, original.notes()),
                changes.text("incidents", incidents, original.incidents()));
        return changes.patch(values, original.version());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }

    public WorkShift getShift() {
        return shift;
    }

    public void setShift(WorkShift shift) {
        this.shift = shift;
    }

    public ProductionTeamDto getTeamId() {
        return teamId;
    }

    public void setTeamId(ProductionTeamDto teamId) {
        this.teamId = teamId;
    }

    public RefItem getExecutionPackageId() {
        return executionPackageId;
    }

    public void setExecutionPackageId(RefItem executionPackageId) {
        this.executionPackageId = executionPackageId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getIncidents() {
        return incidents;
    }

    public void setIncidents(String incidents) {
        this.incidents = incidents;
    }
}
