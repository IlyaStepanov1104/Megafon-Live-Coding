import java.time.*;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class Validator {
    public boolean isAllowedNow(List<String> rules, Instant now) {
        if (rules == null || rules.isEmpty()) {
            return false;
        }

        ZonedDateTime utcDateTime = now.atZone(ZoneOffset.UTC);
        DayOfWeek currentDay = utcDateTime.getDayOfWeek();
        LocalTime currentTime = utcDateTime.toLocalTime();

        for (String rule : rules) {
            if (isRuleMatch(rule, currentDay, currentTime)) {
                return true;
            }
        }

        return false;
    }

    private boolean isRuleMatch(String rule, DayOfWeek currentDay, LocalTime currentTime) {
        String[] ruleParts = rule.split(" +");
        if (ruleParts.length != 2) {
            return false;
        }

        String dayPart = ruleParts[0];
        String timePart = ruleParts[1];

        try {
            Set<DayOfWeek> allowedDays = parseDays(dayPart);
            if (!allowedDays.contains(currentDay)) return false;

            TimeRange timeRange = parseTime(timePart);
            return timeRange.contains(currentTime);
        } catch (Exception e) {
            return false;
        }
    }

    private TimeRange parseTime(String time) throws Exception {
        String[] parts = time.split("-");
        if (parts.length != 2) throw new Exception();

        LocalTime start = LocalTime.parse(parts[0]);
        LocalTime end = LocalTime.parse(parts[1]);

        return new TimeRange(start, end);
    }

    private Set<DayOfWeek> parseDays(String days) throws Exception {
        Set<DayOfWeek> result = EnumSet.noneOf(DayOfWeek.class);

        if (days.contains(",")) {
            for (String day : days.split(",")) {
                result.add(parseDayWeek(day));
            }
            return result;
        }

        if (days.contains("-")) {
            String[] range = days.split("-");

            if (range.length != 2) throw new Exception();

            DayOfWeek start = parseDayWeek(range[0]);
            DayOfWeek end = parseDayWeek(range[1]);

            DayOfWeek current = start;
            while (current != end) {
                result.add(current);
                current = current.plus(1);
            }
            result.add(end);

            return result;
        }

        result.add(parseDayWeek(days));

        return result;
    }

    private DayOfWeek parseDayWeek(String dayString) throws Exception {
        return switch (dayString) {
            case "MON" -> DayOfWeek.MONDAY;
            case "TUE" -> DayOfWeek.TUESDAY;
            case "WED" -> DayOfWeek.WEDNESDAY;
            case "THU" -> DayOfWeek.THURSDAY;
            case "FRI" -> DayOfWeek.FRIDAY;
            case "SAT" -> DayOfWeek.SATURDAY;
            case "SUN" -> DayOfWeek.SUNDAY;
            default -> throw new Exception();
        };
    }

    private record TimeRange(LocalTime start, LocalTime end) {

        boolean contains(LocalTime time) {
            return !time.isBefore(start) && time.isBefore(end);
        }
    }
}
