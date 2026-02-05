import java.time.*;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Техническое задание: Валидатор расписания регистрации SIP-устройств
 * 🎯 Цель
 * Реализовать компонент, определяющий, разрешена ли регистрация устройства в заданный момент времени на основе списка строковых правил расписания.
 *
 * 📥 Входные данные
 * List<String> rules — правила вида:
 * "MON-FRI 09:00-18:00"
 * "SAT,SUN 10:00-14:00"
 * "WED 14:30-15:30"
 * Instant now — момент времени в UTC (для воспроизводимости)
 * 📤 Выходные данные
 * boolean — true, если хотя бы одно правило разрешает регистрацию в now.
 *
 * ✅ Формат правила (гибридный)
 * Дни:
 * Одиночный: MON, TUE, ..., SUN
 * Диапазон: MON-FRI, SAT-SUN (включительно, по порядку недели)
 * Перечисление: MON,WED,FRI
 * Время: HH:mm-HH:mm, 24-часовой формат, всегда 2 цифры в часах/минутах.
 * Пример: 09:00-18:30, 00:00-24:00 — некорректно (максимум 23:59).
 * 🛑 Обработка ошибок
 * Некорректные правила (неверный день, время, формат) — игнорируются, не прерывают выполнение.
 * Пустой список правил → false.
 * ⚙️ Требования к реализации
 * Использовать только java.time.*.
 * Без внешних зависимостей — можно запустить в одном .java-файле.
 * Реализовать в классе RegistrationScheduleValidator с методом:
 * java
 * public boolean isAllowedNow(List<String> rules, Instant now)
 * 🧪 Примеры
 * java
 * isAllowedNow(List.of("MON-FRI 09:00-18:00"), Instant.parse("2024-12-10T12:30:00Z")) // → true (Tue)
 * isAllowedNow(List.of("MON-FRI 09:00-18:00"), Instant.parse("2024-12-10T20:00:00Z")) // → false
 * isAllowedNow(List.of("SAT,SUN 10:00-14:00"), Instant.parse("2024-12-15T11:00:00Z")) // → true (Sun)
 * isAllowedNow(List.of("XYZ 10:00-11:00"), Instant.parse("2024-12-15T10:30:00Z")) // → false (правило отброшено)
 */

public class Main {
    public static void main(String[] args) {
        Validator validator = new Validator();
        System.out.print(validator.isAllowedNow(List.of("FRI-MON 09:00-10:00"), Instant.parse("2026-01-20T09:00:00Z")));
        System.out.println(" - true");
        System.out.print(validator.isAllowedNow(List.of("MON-FRI 09:00-10:00"), Instant.parse("2026-01-23T09:00:00Z")));
        System.out.println(" - true");
    }
}
