package com.alejandro.mtobackoffice.client.dto.production;

/** El motivo, obligatorio, con el que un parte enviado vuelve a borrador. */
public record RejectRequest(String reason) {
}
