package grant.umnik.soap.service.models;

import java.time.DateTimeException;

public enum DaysOfWeek {
    Понедельник,
    Вторник,
    Среда,
    Четверг,
    Пятница,
    Суббота,
    Воскресенье;

    private static final DaysOfWeek[] ENUMS = DaysOfWeek.values();

    public static DaysOfWeek of(int dayOfWeek) {
        if (dayOfWeek < 1 || dayOfWeek > 7) {
            throw new DateTimeException("Invalid value for DayOfWeek: " + dayOfWeek);
        }
        return ENUMS[dayOfWeek - 1];
    }
}
