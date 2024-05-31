package es.futurespace.intranet.utils.annotations;

import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * En esta clase se definen una serie de anotaciones que agrupan roles de usuario, los nombre de los roles
 * estan definidos en la clase AuthoritiesConstants
 */
public class RoleAnnotations {

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') ")
    public @interface IsAdmin {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasRole('" + AuthoritiesConstants.USER + "') ")
    public @interface IsUser {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RESPONSABLE_COMERCIAL + "') ")
    public @interface IsResponsibleComercial {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasRole('" + AuthoritiesConstants.MANAGER + "') ")
    public @interface IsManager {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasRole('" + AuthoritiesConstants.DIRECTOR + "') ")
    public @interface IsDirector {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasRole('" + AuthoritiesConstants.PROJECT_LEADER + "') ")
    public @interface IsProjectLeader {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasRole('" + AuthoritiesConstants.VALIDADOR + "') ")
    public @interface IsValidator {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') OR hasRole('" + AuthoritiesConstants.MANAGER + "')")
    public @interface IsAdminOrManager {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasRole('" + AuthoritiesConstants.RRHH_ADMIN + "') OR hasRole('" + AuthoritiesConstants.USER + "')")
    public @interface IsAdminOrUser {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasAnyRole('"
            + AuthoritiesConstants.RRHH_ADMIN + "','"
            + AuthoritiesConstants.VALIDADOR + "','"
            + AuthoritiesConstants.PROJECT_LEADER + "')")
    public @interface IsAdminOrValidatorOrPL {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasAnyRole('"
            + AuthoritiesConstants.RRHH_ADMIN + "','"
            + AuthoritiesConstants.RESPONSABLE_COMERCIAL + "','"
            + AuthoritiesConstants.PROJECT_LEADER + "','"
            + AuthoritiesConstants.MANAGER + "','"
            + AuthoritiesConstants.DIRECTOR + "','"
            + AuthoritiesConstants.VALIDADOR + "')")
    public @interface HasManagementRole {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasAnyRole('"
            + AuthoritiesConstants.RRHH_ADMIN + "','"
            + AuthoritiesConstants.RESPONSABLE_COMERCIAL + "','"
            + AuthoritiesConstants.PROJECT_LEADER + "','"
            + AuthoritiesConstants.MANAGER + "','"
            + AuthoritiesConstants.DIRECTOR + "')")
    public @interface HasManagementRoleLessValidator {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasAnyRole('"
            + AuthoritiesConstants.PROJECT_LEADER + "','"
            + AuthoritiesConstants.MANAGER + "','"
            + AuthoritiesConstants.VALIDADOR + "')")
    public @interface HasSupervisoryRole {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasAnyRole('"
            + AuthoritiesConstants.RRHH_ADMIN + "','"
            + AuthoritiesConstants.DIRECTOR + "','"
            + AuthoritiesConstants.PROJECT_LEADER
            + AuthoritiesConstants.MANAGER + "')")
    public @interface HasAdminOrLeadershipRole  {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @PreAuthorize("hasAnyRole('"
            + AuthoritiesConstants.RRHH_ADMIN + "','"
            + AuthoritiesConstants.RESPONSABLE_COMERCIAL + "','"
            + AuthoritiesConstants.PROJECT_LEADER
            + AuthoritiesConstants.DIRECTOR + "')")
    public @interface HasAdminOrExecutiveRole  {
    }
}
