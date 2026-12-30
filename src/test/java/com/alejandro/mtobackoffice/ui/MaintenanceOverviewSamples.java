package com.alejandro.mtobackoffice.ui;

import com.alejandro.mtobackoffice.client.dto.maintenance.CatenaryAssetType;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectSeverity;
import com.alejandro.mtobackoffice.client.dto.maintenance.DefectStatus;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.CheckState;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.AgeFigures;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.DefectFigures;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.GroupProgress;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.MonthFigures;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.OldestDefect;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.Progress;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.SeverityFigures;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.TrackDefects;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DashboardDto.TypeProgress;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.DefectAge;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Defect;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Equipment;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Figures;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Pole;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Station;
import com.alejandro.mtobackoffice.client.dto.maintenance.overview.MaintenanceMapDto.Track;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.CantileverArm;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.DisconnectorMark;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.InsulatorMark;
import com.alejandro.mtobackoffice.client.dto.master.TrackSchematicDto.ProfileNode;
import com.alejandro.mtobackoffice.client.dto.master.TracksMapDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

/** El panel y el mapa de mantenimiento como los calcula mto-maintenance: los mismos datos que en los tests de mto-frontend. */
final class MaintenanceOverviewSamples {

    static final UUID OPEN_DEFECT = id(1);
    static final UUID RESOLVED_DEFECT = id(2);
    static final UUID SECTION_DEFECT = id(3);
    static final UUID REPAIR_ORDER = id(4);
    static final UUID DISCONNECTOR = id(5);
    static final UUID UNPLACED_DISCONNECTOR = id(6);
    static final UUID INSULATOR = id(7);
    static final UUID SECTION = id(8);

    private static final LocalDate FROM = LocalDate.of(2026, 1, 1);
    private static final LocalDate TO = LocalDate.of(2026, 12, 29);

    private MaintenanceOverviewSamples() {
    }

    private static UUID id(int number) {
        return new UUID(0x3c3c3c3c00004000L, 0x8000000000000000L + number);
    }

    /** El poste {@code index} de una via, contando desde cero. */
    static UUID pole(long trackId, int index) {
        return id((int) trackId * 1000 + index);
    }

    // --- El panel -----------------------------------------------------------------------------------------

    private static Progress progress(long total, long checked, long inProgress, String ratio) {
        return new Progress(total, checked, inProgress, total - checked - inProgress, new BigDecimal(ratio), new BigDecimal("24.750"), new BigDecimal("51.200"));
    }

    static DashboardDto dashboard() {
        return new DashboardDto(FROM, TO, progress(200, 96, 14, "0.48"),
                List.of(new GroupProgress(3L, "PAQ NORTE", null, null, progress(150, 90, 10, "0.6")),
                        new GroupProgress(5L, null, null, null, progress(50, 6, 4, "0.12"))),
                List.of(new GroupProgress(3L, "PAQ NORTE", 12L, "VIA 1", progress(100, 80, 5, "0.8")),
                        new GroupProgress(3L, "PAQ NORTE", 14L, "VIA 2", progress(50, 10, 5, "0.2"))),
                List.of(new TypeProgress(CatenaryAssetType.PROFILE, progress(180, 90, 12, "0.5")),
                        new TypeProgress(CatenaryAssetType.UNKNOWN, progress(20, 6, 2, "0.3"))),
                new DefectFigures(4, 10, 7, 7, 3, new BigDecimal("0.5"), new BigDecimal("24.75"), null, new OldestDefect(OPEN_DEFECT, "DEF-000012", 41)),
                List.of(new SeverityFigures(DefectSeverity.CRITICAL, 2, 1, 1), new SeverityFigures(DefectSeverity.HIGH, 3, 1, 2),
                        new SeverityFigures(DefectSeverity.MEDIUM, 3, 3, 4), new SeverityFigures(DefectSeverity.LOW, 2, 2, 0)),
                List.of(new MonthFigures(YearMonth.of(2026, 1), 4, 0), new MonthFigures(YearMonth.of(2026, 2), 6, 7)),
                List.of(new AgeFigures(DefectAge.UNDER_ONE_WEEK, 0), new AgeFigures(DefectAge.OVER_THREE_MONTHS, 1)),
                List.of(new TrackDefects(3L, "PAQ NORTE", 12L, "VIA 1", 5, 0, 3, 1, 1), new TrackDefects(3L, "PAQ NORTE", null, null, 2, 0, 1, 1, 0)));
    }

    /** El mismo panel sin los nombres de mto-configuration: a mantenimiento no le han llegado todavia. */
    static DashboardDto dashboardWithoutNames() {
        DashboardDto known = dashboard();
        return known.withGroups(withoutNames(known.byPackage()), withoutNames(known.byTrack()),
                known.openTracks().stream().map(track -> track.named(null, null)).toList());
    }

    private static List<GroupProgress> withoutNames(List<GroupProgress> groups) {
        return groups.stream().map(group -> group.named(null, null)).toList();
    }

    // --- El mapa ------------------------------------------------------------------------------------------

    private static Pole poleOf(long trackId, int index) {
        boolean checked = index < 10;
        return new Pole(pole(trackId, index), String.valueOf(trackId * 100 + index), trackId + "-" + (index + 1), BigDecimal.valueOf(17000 + index * 50L), 1,
                null, checked ? CheckState.CHECKED : CheckState.PENDING, checked ? LocalDate.of(2026, 5, 12) : null,
                checked ? LocalDate.of(2027, 5, 12) : null, true);
    }

    private static List<Pole> poles(long trackId, int count) {
        return IntStream.range(0, count).mapToObj(index -> poleOf(trackId, index)).toList();
    }

    /**
     * Dos vias del mismo paquete. La VIA 1 tiene 20 postes: revisados los diez primeros, con un seccionador en el tercero, un
     * aislador entre el quinto y el sexto, uno que no se sabe donde va, y tres defectos (dos en el poste 16, uno de ellos
     * resuelto, y uno de un tramo). La VIA 2, tres postes y nada mas.
     */
    static MaintenanceMapDto map() {
        List<Pole> poles = poles(12, 20);
        List<Equipment> equipment = List.of(
                new Equipment(DISCONNECTOR, "71", CatenaryAssetType.DISCONNECTOR, "HSA-NS1", new BigDecimal("17100"), BigDecimal.TWO, poles.get(2).id(),
                        null, CheckState.IN_PROGRESS, null, LocalDate.of(2026, 12, 31), true),
                new Equipment(INSULATOR, "81", CatenaryAssetType.SECTION_INSULATOR, "SI W31-W41", new BigDecimal("17220"), new BigDecimal("4.4"), null,
                        "IN_TRACK", CheckState.CHECKED, LocalDate.of(2026, 2, 1), null, true),
                new Equipment(UNPLACED_DISCONNECTOR, "72", CatenaryAssetType.DISCONNECTOR, "HSA-SUB1", null, null, null, null, CheckState.PENDING, null,
                        null, true));
        Pole faulty = poles.get(15);
        List<Defect> defects = List.of(
                new Defect(OPEN_DEFECT, "DEF-000012", DefectSeverity.HIGH, DefectStatus.IN_PROGRESS, true, "Pendola <b>rota</b>",
                        Instant.parse("2026-11-18T09:00:00Z"), null, 41, LocalDate.of(2027, 1, 10), faulty.id(), faulty.name(), CatenaryAssetType.PROFILE,
                        faulty.kp(), new BigDecimal("15"), REPAIR_ORDER, "MO-000007", true),
                new Defect(RESOLVED_DEFECT, "DEF-000009", DefectSeverity.CRITICAL, DefectStatus.RESOLVED, false, "Hilo cortado",
                        Instant.parse("2026-03-03T12:00:00Z"), Instant.parse("2026-03-04T12:00:00Z"), 1, null, faulty.id(), faulty.name(),
                        CatenaryAssetType.PROFILE, faulty.kp(), new BigDecimal("15"), null, null, true),
                new Defect(SECTION_DEFECT, "DEF-000015", DefectSeverity.LOW, DefectStatus.OPEN, true, "Maleza", Instant.parse("2026-11-18T09:00:00Z"), null, 41,
                        null, SECTION, "Tramo norte", CatenaryAssetType.TRACK_SECTION, new BigDecimal("17830"), new BigDecimal("16.6"), null, null, false));
        return new MaintenanceMapDto(FROM, TO, new Figures(26, 14, 1, 11, 2, 1), new Figures(26, 14, 1, 11, 2, 1), List.of(
                new Track(12L, "VIA 1", 3L, "PAQ NORTE", new Figures(23, 11, 1, 11, 2, 1), new BigDecimal("0.4783"),
                        List.of(new Station(4L, "SNT", "Sants", new BigDecimal("13"), new BigDecimal("17"))), poles, equipment, defects),
                new Track(14L, "VIA 2", 3L, "PAQ NORTE", new Figures(3, 3, 0, 0, 0, 0), BigDecimal.ONE, List.of(), poles(14, 3), List.of(), List.of())));
    }

    /** El mismo mapa, como {@link #dashboardWithoutNames()}. */
    static MaintenanceMapDto mapWithoutNames() {
        MaintenanceMapDto known = map();
        return known.withTracks(known.tracks().stream()
                .map(track -> track.named(null, null, track.stations().stream().map(station -> station.named(null, null)).toList())).toList());
    }

    /** El esquema de la VIA 1 en mto-configuration: lo que anade al dibujo son las mensulas, el vano y el tipo de cada cosa. */
    static TrackSchematicDto schematic() {
        List<ProfileNode> profiles = IntStream.range(0, 20).mapToObj(index -> new ProfileNode(1200L + index, "12-" + (index + 1), String.valueOf(17000 + index * 50),
                index, "50", "HEB-240", null, "OK", null, List.of(),
                List.of(new CantileverArm(9000L + index, "EMT-1", index % 2 == 0 ? "-20" : "20", "5.250", null, null, null)), null,
                index == 2 ? List.of(new DisconnectorMark(71L, "HSA-NS1", null, null, null, null, null)) : List.of())).toList();
        return new TrackSchematicDto(12L, "VIA 1", true, "PAQ NORTE", List.of(), profiles,
                List.of(new InsulatorMark(81L, "SI W31-W41", "17220", "IN_TRACK", true, null, "VIA 1", null, List.of())), List.of());
    }

    /** Los postes de la VIA 1 con coordenadas, menos el sexto; la VIA 2 no tiene ninguno. */
    static TracksMapDto coordinates() {
        List<TracksMapDto.Pole> poles = IntStream.range(0, 20).filter(index -> index != 5)
                .mapToObj(index -> new TracksMapDto.Pole(1200L + index, "12-" + (index + 1), String.valueOf(17000 + index * 50),
                        new BigDecimal("41.0").add(new BigDecimal(index).movePointLeft(3)), new BigDecimal("2.0"), "HEB-240", true, index,
                        index != 0 && index != 6)).toList();
        return new TracksMapDto(23, 19, List.of(new TracksMapDto.Track(12L, "VIA 1", true, 3L, "PAQ NORTE", 20, 19, poles),
                new TracksMapDto.Track(14L, "VIA 2", true, 3L, "PAQ NORTE", 3, 0, List.of())), List.of());
    }
}
