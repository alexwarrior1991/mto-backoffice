package com.alejandro.mtobackoffice.client.dto.master;

/**
 * La ficha de un perfil ({@code GET /profiles/{id}/sheet} de mto-configuration, README_API.md §4 bis): el perfil con
 * la forma de su detalle, su puesto en el orden fisico de su via ({@code position} de {@code count}, desde 1) y su
 * anterior y su siguiente en ese orden, {@code null} en el primero y en el ultimo. Un perfil sin via es el 1 de 1 y
 * no tiene vecinos. Es lectura: el perfil de una ficha no es un cuerpo para un {@code PUT}.
 */
public record ProfileSheetDto(ProfileDto profile, int position, int count, Neighbour previous, Neighbour next) {

    /** Un vecino en la via: lo justo para nombrarlo y pedir su ficha. {@code kp} es texto, como el del perfil. */
    public record Neighbour(Long id, String profileId, String kp) {

        /** «17-1.19 (kp 17+473.5)». */
        public String label() {
            return profileId == null ? "#" + id : KpFormat.profileLabel(profileId, kp);
        }
    }
}
