package com.alejandro.mtobackoffice.ui.master;

/**
 * Como se llama un maestro a secas, sin el paquete que lleva detras en su etiqueta ({@link RefItem}): para donde el paquete ya
 * va al lado. {@code fullName}, el nombre completo, solo lo tiene una estacion, y no todas.
 */
public record MasterName(String name, String fullName) {
}
