import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeApiDemo
{
    public static void main(String[] args)
    {
        LocalDate startDate = LocalDate.of(2026, 12, 21);
        LocalDate nextWeek = startDate.plusDays(7);
        Period calendarGap = Period.between(startDate, nextWeek);

        Instant eventTime = Instant.parse("2026-12-21T18:30:00Z");
        ZonedDateTime newYorkTime = eventTime.atZone(ZoneId.of("America/New_York"));
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("uuuu-MM-dd");

        System.out.println("next week = " + nextWeek.format(dateFormat));
        System.out.println("calendar gap in days = " + calendarGap.getDays());
        System.out.println("UTC instant = " + eventTime);
        System.out.println("New York time = " + newYorkTime);
        System.out.println("elapsed time = " + Duration.between(eventTime, eventTime.plusSeconds(90)));
    }
}