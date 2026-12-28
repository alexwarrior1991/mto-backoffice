package com.alejandro.mtobackoffice.ui.support;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Los permisos que hacen falta, todos, para abrir una vista: {@code @RolesAllowed} abre con uno cualquiera de los suyos.
 * El menu no la ofrece sin ellos ({@code MainLayout}), y la vista lo comprueba al entrar. Va ademas de
 * {@code @RolesAllowed}, con uno de los mismos.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresAllRoles {

    String[] value();
}
