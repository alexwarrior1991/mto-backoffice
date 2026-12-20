package com.alejandro.mtobackoffice.client.configuration;

import com.alejandro.mtobackoffice.client.dto.master.ProfileDto;
import com.alejandro.mtobackoffice.client.dto.master.ProfileSheetDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

/**
 * Los perfiles (postes): los endpoints de {@link MasterClient} y, ademas, la ficha de uno. Sin orden elegido, el
 * {@code /filter} los devuelve en el orden fisico de su via ({@code orderInTrack}, {@code kp}, {@code id}), y filtra
 * tambien por el paquete de su via ({@code executionPackageId}).
 */
@HttpExchange("/api/configuration/profiles")
public interface ProfileClient extends MasterClient<ProfileDto> {

    /**
     * La ficha de un perfil en una llamada: el perfil entero, su puesto en su via y sus dos vecinos en el orden fisico
     * (README_API.md §4 bis de mto-configuration). Con {@code config-read}, como la lista. Un 404 {@code NOT-001} es
     * un perfil que no existe o esta borrado.
     */
    @GetExchange("/{id}/sheet")
    ProfileSheetDto sheet(@PathVariable("id") Long id);
}
