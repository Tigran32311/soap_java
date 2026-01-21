package grant.umnik.soap.service.models;

public enum Permission {
    VIDEO_UPLOAD("video:upload"),
    VIDEO_DOWNLOAD("video:download"),
    REPORT_GENERATE("report:generate"),
    USER_CRUD("user:crud"),
    DIRECTOR_CRUD("director:crud"),
    ORGANIZATION_CRUD("organization:crud"),
    ;

    private final String permission;

    Permission(String permission) {
        this.permission = permission;
    }

    public String getPermission() { return permission; }
}
