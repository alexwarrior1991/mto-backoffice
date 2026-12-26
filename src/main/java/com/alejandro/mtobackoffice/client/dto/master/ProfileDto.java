package com.alejandro.mtobackoffice.client.dto.master;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigDecimal;
import java.util.List;

/**
 * Perfil (poste). Las referencias a catalogo van como {@link LovRef}; las tres relaciones N:M
 * ({@code sectionings}, {@code anchorages}, {@code sectioningFeedings}) son listas que reemplazan
 * el conjunto entero. {@code disconnectors} son los seccionadores que cuelgan del poste (un poste
 * admite varios, V29 de mto-configuration), por nombre, y {@code disconnector}, el primero de ellos,
 * que el servicio sigue mandando para quien lea uno solo. Los dos son solo de salida: el servicio
 * los ignora al escribir un perfil (mto-configuration#31), el vinculo se cambia desde el editor del
 * seccionador y aqui vuelven tal cual llegaron. Las mensulas no se editan aqui: van a {@code null}
 * al guardar. {@code kp} es texto en el servicio ({@code \d+(\.\d+)?}). {@code latitude} y
 * {@code longitude} son donde esta el poste (WGS 84, grados decimales, {@code numeric(9,6)}, las dos o
 * ninguna): viajan como numeros JSON, como las de un punto de acceso a la via, y con ellas el poste sale
 * en el mapa ({@code infraestructura/mapa}).
 */
public class ProfileDto extends MasterDto {

    private String profileId;
    private String kp;
    private Integer orderInTrack;
    private BigDecimal span;
    private BigDecimal heightCantileverSupport;
    private BigDecimal poleGaugeLocation;
    private BigDecimal railPoleDistance;
    private Long trackId;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private DisconnectorDto disconnector;
    private List<DisconnectorDto> disconnectors;
    private List<CantileverDto> cantilevers;
    private LovRef profileStatus;
    private LovRef poleType;
    private LovRef foundation;
    private LovRef anchorageFoundation;
    private LovRef portal;
    private LovRef returnSupport;
    private LovRef supportType;
    private LovRef assemblyConfiguration;
    private List<LovRef> sectionings;
    private List<LovRef> anchorages;
    private List<LovRef> sectioningFeedings;

    public String getProfileId() {
        return profileId;
    }

    public void setProfileId(String profileId) {
        this.profileId = profileId;
    }

    public String getKp() {
        return kp;
    }

    public void setKp(String kp) {
        this.kp = kp;
    }

    public Integer getOrderInTrack() {
        return orderInTrack;
    }

    public void setOrderInTrack(Integer orderInTrack) {
        this.orderInTrack = orderInTrack;
    }

    public BigDecimal getSpan() {
        return span;
    }

    public void setSpan(BigDecimal span) {
        this.span = span;
    }

    public BigDecimal getHeightCantileverSupport() {
        return heightCantileverSupport;
    }

    public void setHeightCantileverSupport(BigDecimal heightCantileverSupport) {
        this.heightCantileverSupport = heightCantileverSupport;
    }

    public BigDecimal getPoleGaugeLocation() {
        return poleGaugeLocation;
    }

    public void setPoleGaugeLocation(BigDecimal poleGaugeLocation) {
        this.poleGaugeLocation = poleGaugeLocation;
    }

    public BigDecimal getRailPoleDistance() {
        return railPoleDistance;
    }

    public void setRailPoleDistance(BigDecimal railPoleDistance) {
        this.railPoleDistance = railPoleDistance;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public Long getTrackId() {
        return trackId;
    }

    public void setTrackId(Long trackId) {
        this.trackId = trackId;
    }

    public DisconnectorDto getDisconnector() {
        return disconnector;
    }

    public void setDisconnector(DisconnectorDto disconnector) {
        this.disconnector = disconnector;
    }

    public List<DisconnectorDto> getDisconnectors() {
        return disconnectors;
    }

    public void setDisconnectors(List<DisconnectorDto> disconnectors) {
        this.disconnectors = disconnectors;
    }

    /**
     * Los seccionadores del poste para ensenarlos: {@code disconnectors} y, si el servicio no lo
     * manda (uno anterior al V29), {@code disconnector} como lista de uno. No viaja.
     */
    @JsonIgnore
    public List<DisconnectorDto> disconnectorsOnThePole() {
        if (disconnectors != null) {
            return disconnectors;
        }
        return disconnector == null ? List.of() : List.of(disconnector);
    }

    public List<CantileverDto> getCantilevers() {
        return cantilevers;
    }

    public void setCantilevers(List<CantileverDto> cantilevers) {
        this.cantilevers = cantilevers;
    }

    public LovRef getProfileStatus() {
        return profileStatus;
    }

    public void setProfileStatus(LovRef profileStatus) {
        this.profileStatus = profileStatus;
    }

    public LovRef getPoleType() {
        return poleType;
    }

    public void setPoleType(LovRef poleType) {
        this.poleType = poleType;
    }

    public LovRef getFoundation() {
        return foundation;
    }

    public void setFoundation(LovRef foundation) {
        this.foundation = foundation;
    }

    public LovRef getAnchorageFoundation() {
        return anchorageFoundation;
    }

    public void setAnchorageFoundation(LovRef anchorageFoundation) {
        this.anchorageFoundation = anchorageFoundation;
    }

    public LovRef getPortal() {
        return portal;
    }

    public void setPortal(LovRef portal) {
        this.portal = portal;
    }

    public LovRef getReturnSupport() {
        return returnSupport;
    }

    public void setReturnSupport(LovRef returnSupport) {
        this.returnSupport = returnSupport;
    }

    public LovRef getSupportType() {
        return supportType;
    }

    public void setSupportType(LovRef supportType) {
        this.supportType = supportType;
    }

    public LovRef getAssemblyConfiguration() {
        return assemblyConfiguration;
    }

    public void setAssemblyConfiguration(LovRef assemblyConfiguration) {
        this.assemblyConfiguration = assemblyConfiguration;
    }

    public List<LovRef> getSectionings() {
        return sectionings;
    }

    public void setSectionings(List<LovRef> sectionings) {
        this.sectionings = sectionings;
    }

    public List<LovRef> getAnchorages() {
        return anchorages;
    }

    public void setAnchorages(List<LovRef> anchorages) {
        this.anchorages = anchorages;
    }

    public List<LovRef> getSectioningFeedings() {
        return sectioningFeedings;
    }

    public void setSectioningFeedings(List<LovRef> sectioningFeedings) {
        this.sectioningFeedings = sectioningFeedings;
    }

    @Override
    public void forgetChildren() {
        this.cantilevers = null;
    }
}
