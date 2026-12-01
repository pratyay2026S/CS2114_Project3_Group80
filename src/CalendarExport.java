
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Exports appointments as an iCalendar (.ics) file. Google Calendar,
 * Outlook and Apple Calendar can all import this file.
 *
 * Google Calendar: Settings, then Import and export, then choose the file.
 * Outlook: File, then Open and Export, then Import/Export, or drag the file
 * onto the calendar.
 *
 * This is a one-way export. Changes made in Google or Outlook do not come
 * back into CareSync. Two-way sync would need OAuth sign-in and API keys
 * for each service.
 */
public final class CalendarExport {

    /** How long each appointment lasts in the exported calendar. */
    public static final int DEFAULT_LENGTH_MINUTES = 60;

    /** Suggested file name for the export. */
    public static final String DEFAULT_FILE_NAME = "caresync-appointments.ics";

    // iCalendar lines end in CRLF
    private static final String NEWLINE = "\r\n";

    // iCalendar lines longer than 75 characters must be folded
    private static final int MAX_LINE = 75;

    // UTC time format, for example 20261205T143000Z
    private static final DateTimeFormatter UTC_FORMAT =
        DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");

    private CalendarExport() {
        // Static helpers only
    }

    /**
     * Builds the .ics text for the given appointments, reading each
     * appointment's time in this computer's time zone.
     */
    public static String toIcs(List<Appointment> appointments) {
        return toIcs(appointments, ZoneId.systemDefault());
    }

    /**
     * Builds the .ics text for the given appointments. Times are converted
     * from the given zone to UTC so every calendar app shows them at the
     * right local time.
     */
    public static String toIcs(List<Appointment> appointments, ZoneId zone) {
        if (appointments == null) {
            throw new IllegalArgumentException(
                "Appointment list cannot be null.");
        }

        if (zone == null) {
            throw new IllegalArgumentException("Time zone cannot be null.");
        }

        String stamp = UTC_FORMAT.format(
            Instant.now().atOffset(ZoneOffset.UTC));

        StringBuilder ics = new StringBuilder();
        addLine(ics, "BEGIN:VCALENDAR");
        addLine(ics, "VERSION:2.0");
        addLine(ics, "PRODID:-//CareSync//CS2114 Group 80//EN");
        addLine(ics, "CALSCALE:GREGORIAN");
        addLine(ics, "METHOD:PUBLISH");
        addLine(ics, "X-WR-CALNAME:CareSync Appointments");

        for (Appointment a : appointments) {
            if (a == null) {
                continue;
            }

            LocalDateTime start = LocalDateTime.of(a.getDate(), a.getTime());
            LocalDateTime end = start.plusMinutes(DEFAULT_LENGTH_MINUTES);

            addLine(ics, "BEGIN:VEVENT");
            addLine(ics, "UID:" + makeUid(a, start));
            addLine(ics, "DTSTAMP:" + stamp);
            addLine(ics, "DTSTART:" + toUtc(start, zone));
            addLine(ics, "DTEND:" + toUtc(end, zone));
            addLine(ics, "SUMMARY:" + escape("Appointment with " + a.getDoctor()));
            addLine(ics, "LOCATION:" + escape(a.getLocation()));
            addLine(ics, "DESCRIPTION:" + escape(
                "Doctor: " + a.getDoctor() + "\nLocation: " + a.getLocation()
                + "\nExported from CareSync"));
            // Reminder one hour before
            addLine(ics, "BEGIN:VALARM");
            addLine(ics, "ACTION:DISPLAY");
            addLine(ics, "DESCRIPTION:" + escape(
                "Appointment with " + a.getDoctor()));
            addLine(ics, "TRIGGER:-PT1H");
            addLine(ics, "END:VALARM");
            addLine(ics, "END:VEVENT");
        }

        addLine(ics, "END:VCALENDAR");
        return ics.toString();
    }

    /**
     * Writes the appointments to a .ics file. Adds ".ics" to the name
     * if it is missing and returns the file that was written.
     */
    public static File exportToFile(List<Appointment> appointments, File file)
        throws IOException {

        if (file == null) {
            throw new IllegalArgumentException("File cannot be null.");
        }

        File target = file;
        if (!file.getName().toLowerCase().endsWith(".ics")) {
            target = new File(file.getParentFile(), file.getName() + ".ics");
        }

        Files.write(target.toPath(),
            toIcs(appointments).getBytes(StandardCharsets.UTF_8));
        return target;
    }

    /**
     * Converts a local date and time to UTC text.
     */
    private static String toUtc(LocalDateTime time, ZoneId zone) {
        return UTC_FORMAT.format(
            time.atZone(zone).withZoneSameInstant(ZoneOffset.UTC));
    }

    /**
     * Makes an ID that stays the same each time the same appointment is
     * exported, so importing again updates the event instead of adding
     * a copy (in apps that support it).
     */
    private static String makeUid(Appointment a, LocalDateTime start) {
        String key = a.getDoctor() + "|" + a.getLocation() + "|" + start;
        return Integer.toHexString(key.hashCode())
            + "-" + start.toString().replaceAll("[^0-9]", "")
            + "@caresync";
    }

    /**
     * Escapes characters that have a special meaning in iCalendar text.
     */
    static String escape(String text) {
        if (text == null) {
            return "";
        }

        return text.replace("\\", "\\\\")
            .replace(";", "\\;")
            .replace(",", "\\,")
            .replace("\r\n", "\\n")
            .replace("\n", "\\n");
    }

    /**
     * Adds a line, folding it onto continuation lines (which start with
     * a space) when it is longer than 75 characters.
     */
    private static void addLine(StringBuilder ics, String line) {
        String rest = line;
        boolean first = true;

        while (rest.length() > (first ? MAX_LINE : MAX_LINE - 1)) {
            int cut = first ? MAX_LINE : MAX_LINE - 1;
            ics.append(first ? "" : " ").append(rest, 0, cut).append(NEWLINE);
            rest = rest.substring(cut);
            first = false;
        }

        ics.append(first ? "" : " ").append(rest).append(NEWLINE);
    }
}
