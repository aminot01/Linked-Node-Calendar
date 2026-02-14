import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import calendar.Location;
import calendar.Status;
import calendar.export.CalendarExporter;
import calendar.export.CsvExport;
import calendar.export.ExporterFactory;
import calendar.export.IcalendarExport;
import calendar.model.Event;
import calendar.model.SingleEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.TimeZone;
import org.junit.After;
import org.junit.Test;

/**
 * Tests for exporting functions in calendar application.
 */
public class ExportTest {

  private static final String TEST_CSV_FILE = "test-export.csv";
  private static final String TEST_ICAL_FILE = "test-export.ical";

  /**
   * Cleans up test files after each test.
   */
  @After
  public void cleanup() {
    new File(TEST_CSV_FILE).delete();
    new File(TEST_ICAL_FILE).delete();
  }


  @Test
  public void testCsvExportWithEvents() throws IOException {
    CsvExport exporter = new CsvExport();
    Set<Event> events = createTestEvents();
    TimeZone tz = TimeZone.getTimeZone("America/New_York");

    exporter.export(events, TEST_CSV_FILE, tz);

    File file = new File(TEST_CSV_FILE);
    assertTrue("CSV file should be created", file.exists());

    String content = new String(Files.readAllBytes(file.toPath()));

    assertTrue("Should contain CSV header",
        content.contains("Subject,Start Date,Start Time"));

    assertTrue("Should contain test event",
        content.contains("Test Meeting"));
  }

  @Test
  public void testCsvExportEmpty() throws IOException {
    CsvExport exporter = new CsvExport();
    Set<Event> events = new HashSet<>();
    TimeZone tz = TimeZone.getTimeZone("America/New_York");

    exporter.export(events, TEST_CSV_FILE, tz);

    File file = new File(TEST_CSV_FILE);
    assertTrue("CSV file should be created", file.exists());

    String content = new String(Files.readAllBytes(file.toPath()));

    assertTrue("Should contain header",
        content.contains("Subject,Start Date,Start Time"));
  }

  @Test
  public void testCsvFileExtension() {
    CsvExport exporter = new CsvExport();
    assertTrue("Should return csv extension",
        exporter.getFileExtension().equals("csv"));
  }


  @Test
  public void testIcalExportWithEvents() throws IOException {
    IcalendarExport exporter = new IcalendarExport();
    Set<Event> events = createTestEvents();
    TimeZone tz = TimeZone.getTimeZone("America/New_York");

    exporter.export(events, TEST_ICAL_FILE, tz);

    File file = new File(TEST_ICAL_FILE);
    assertTrue("iCal file should be created", file.exists());

    String content = new String(Files.readAllBytes(file.toPath()));

    assertTrue("Should start with BEGIN:VCALENDAR",
        content.contains("BEGIN:VCALENDAR"));
    assertTrue("Should end with END:VCALENDAR",
        content.contains("END:VCALENDAR"));
    assertTrue("Should contain event",
        content.contains("BEGIN:VEVENT"));
    assertTrue("Should contain event summary",
        content.contains("SUMMARY:Test Meeting"));
  }

  @Test
  public void testIcalExportEmpty() throws IOException {
    IcalendarExport exporter = new IcalendarExport();
    Set<Event> events = new HashSet<>();
    TimeZone tz = TimeZone.getTimeZone("America/New_York");

    exporter.export(events, TEST_ICAL_FILE, tz);

    File file = new File(TEST_ICAL_FILE);
    assertTrue("iCal file should be created", file.exists());

    String content = new String(Files.readAllBytes(file.toPath()));

    assertTrue("Should contain BEGIN:VCALENDAR",
        content.contains("BEGIN:VCALENDAR"));
    assertTrue("Should contain END:VCALENDAR",
        content.contains("END:VCALENDAR"));
  }

  @Test
  public void testIcalFileExtension() {
    IcalendarExport exporter = new IcalendarExport();
    assertTrue("Should return ical extension",
        exporter.getFileExtension().equals("ical"));
  }

  @Test
  public void testExporterFactoryGetCsv() {
    CalendarExporter exporter = ExporterFactory.getExporter("csv");
    assertNotNull("Should return an exporter", exporter);
    assertTrue("Should be CSV exporter", exporter instanceof CsvExport);
  }

  @Test
  public void testExporterFactoryGetIcal() {
    CalendarExporter exporter = ExporterFactory.getExporter("ical");
    assertNotNull("Should return an exporter", exporter);
    assertTrue("Should be iCal exporter",
        exporter instanceof IcalendarExport);
  }


  @Test
  public void testExporterFactoryForFile() {
    CalendarExporter csvExporter =
        ExporterFactory.getExporterForFile("test.csv");
    assertTrue("Should be CSV exporter", csvExporter instanceof CsvExport);

    CalendarExporter icalExporter =
        ExporterFactory.getExporterForFile("test.ical");
    assertTrue("Should be iCal exporter",
        icalExporter instanceof IcalendarExport);
  }


  @Test(expected = IllegalArgumentException.class)
  public void testExporterFactoryInvalidExtension() {
    ExporterFactory.getExporter("txt");
  }


  @Test(expected = IllegalArgumentException.class)
  public void testExporterFactoryNoExtension() {
    ExporterFactory.getExporterForFile("testfile");
  }

  @Test
  public void testCsvExportWithSpecialCharacters() throws IOException {
    CsvExport exporter = new CsvExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Meeting, with \"quotes\"")
        .addstart(start)
        .addEnd(end)
        .addDescription("Line1\nLine2")
        .build();

    events.add(event);

    exporter.export(events, TEST_CSV_FILE,
        TimeZone.getTimeZone("America/New_York"));

    File file = new File(TEST_CSV_FILE);
    assertTrue("CSV file should be created", file.exists());

    String content = new String(Files.readAllBytes(file.toPath()));

    assertTrue("Should contain escaped content",
        content.contains("\"Meeting, with \"\"quotes\"\"\""));
  }

  @Test
  public void testIcalExportWithOptionalProperties() throws IOException {
    IcalendarExport exporter = new IcalendarExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Full Event")
        .addstart(start)
        .addEnd(end)
        .addDescription("Test description")
        .addLocation(Location.ONLINE)
        .addStatus(Status.PRIVATE)
        .build();

    events.add(event);

    exporter.export(events, TEST_ICAL_FILE,
        TimeZone.getTimeZone("America/New_York"));

    String content = new String(
        Files.readAllBytes(new File(TEST_ICAL_FILE).toPath()));

    assertTrue("Should contain description",
        content.contains("DESCRIPTION:"));
    assertTrue("Should contain location",
        content.contains("LOCATION:"));
    assertTrue("Should contain class",
        content.contains("CLASS:"));
  }

  private Set<Event> createTestEvents() {
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Test Meeting")
        .addstart(start)
        .addEnd(end)
        .build();

    events.add(event);
    return events;
  }

  @Test
  public void testIcalExportUsesUtcTimezone() throws IOException {
    IcalendarExport exporter = new IcalendarExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Meeting")
        .addstart(start)
        .addEnd(end)
        .build();

    events.add(event);

    exporter.export(events, TEST_ICAL_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_ICAL_FILE).toPath()));

    assertTrue("Should use UTC format with Z suffix", content.contains("Z\n"));
    assertTrue("DTSTART should be in UTC", content.contains("DTSTART:") && content.contains("Z"));
    assertTrue("DTEND should be in UTC", content.contains("DTEND:") && content.contains("Z"));
  }

  @Test
  public void testIcalExportHasAllHeaders() throws IOException {
    IcalendarExport exporter = new IcalendarExport();
    Set<Event> events = createTestEvents();
    TimeZone tz = TimeZone.getTimeZone("America/New_York");

    exporter.export(events, TEST_ICAL_FILE, tz);

    String content = new String(Files.readAllBytes(new File(TEST_ICAL_FILE).toPath()));

    assertTrue("Should have VERSION", content.contains("VERSION:2.0"));
    assertTrue("Should have PRODID", content.contains("PRODID:-//Calendar Application//EN"));
    assertTrue("Should have CALSCALE", content.contains("CALSCALE:GREGORIAN"));
    assertTrue("Should have METHOD", content.contains("METHOD:PUBLISH"));
    assertTrue("Should have X-WR-TIMEZONE", content.contains("X-WR-TIMEZONE:"));
    assertTrue("Should have timezone ID", content.contains("America/New_York"));
  }

  @Test
  public void testIcalExportHasAllEventFields() throws IOException {
    IcalendarExport exporter = new IcalendarExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Test Meeting")
        .addstart(start)
        .addEnd(end)
        .build();

    events.add(event);

    exporter.export(events, TEST_ICAL_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_ICAL_FILE).toPath()));

    assertTrue("Should have UID", content.contains("UID:"));
    assertTrue("Should have DTSTAMP", content.contains("DTSTAMP:"));
    assertTrue("Should have DTSTART", content.contains("DTSTART:"));
    assertTrue("Should have DTEND", content.contains("DTEND:"));
    assertTrue("Should have SUMMARY", content.contains("SUMMARY:Test Meeting"));
    assertTrue("Should close event", content.contains("END:VEVENT"));
  }

  @Test
  public void testIcalExportGeneratesValidUid() throws IOException {
    IcalendarExport exporter = new IcalendarExport();
    Set<Event> events = new HashSet<>();

    Date start1 = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end1 = new Date(2025 - 1900, 0, 15, 15, 0);
    Event event1 = new SingleEvent.SingleEventBuilder()
        .addSubject("Meeting 1")
        .addstart(start1)
        .addEnd(end1)
        .build();

    Date start2 = new Date(2025 - 1900, 0, 16, 14, 0);
    Date end2 = new Date(2025 - 1900, 0, 16, 15, 0);
    Event event2 = new SingleEvent.SingleEventBuilder()
        .addSubject("Meeting 2")
        .addstart(start2)
        .addEnd(end2)
        .build();

    events.add(event1);
    events.add(event2);

    exporter.export(events, TEST_ICAL_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_ICAL_FILE).toPath()));

    int firstUidIndex = content.indexOf("UID:");
    int secondUidIndex = content.indexOf("UID:", firstUidIndex + 1);

    assertTrue("Should have at least 2 UIDs", secondUidIndex > firstUidIndex);

    assertTrue("UID should contain @ symbol", content.contains("@calendar.app"));
    assertTrue("UID should contain hyphen separator",
        content.substring(firstUidIndex, firstUidIndex + 100).contains("-"));

    String uid1Line = content.substring(firstUidIndex, content.indexOf("\n", firstUidIndex));
    String uid2Line = content.substring(secondUidIndex, content.indexOf("\n", secondUidIndex));

    assertFalse("UIDs should be unique", uid1Line.equals(uid2Line));

    assertTrue("UID should not be empty", uid1Line.length() > "UID:".length());
  }

  @Test
  public void testIcalExportEventCount() throws IOException {
    IcalendarExport exporter = new IcalendarExport();
    Set<Event> events = new HashSet<>();

    for (int i = 0; i < 3; i++) {
      Date start = new Date(2025 - 1900, 0, 15 + i, 14, 0);
      Date end = new Date(2025 - 1900, 0, 15 + i, 15, 0);
      Event event = new SingleEvent.SingleEventBuilder()
          .addSubject("Event " + i)
          .addstart(start)
          .addEnd(end)
          .build();
      events.add(event);
    }

    exporter.export(events, TEST_ICAL_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_ICAL_FILE).toPath()));

    int eventCount = 0;
    int index = 0;
    while ((index = content.indexOf("BEGIN:VEVENT", index)) != -1) {
      eventCount++;
      index++;
    }

    assertEquals("Should have 3 events", 3, eventCount);

    int endEventCount = 0;
    index = 0;
    while ((index = content.indexOf("END:VEVENT", index)) != -1) {
      endEventCount++;
      index++;
    }

    assertEquals("Should have matching END:VEVENT tags", 3, endEventCount);
  }

  @Test
  public void testIcalUidWithSpecialCharacters() throws IOException {
    IcalendarExport exporter = new IcalendarExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Meeting!@#$%^&*()")
        .addstart(start)
        .addEnd(end)
        .build();

    events.add(event);

    exporter.export(events, TEST_ICAL_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_ICAL_FILE).toPath()));

    int uidIndex = content.indexOf("UID:");
    String uidLine = content.substring(uidIndex, content.indexOf("\n", uidIndex));

    assertFalse("UID should not contain !", uidLine.contains("!"));
    assertFalse("UID should not contain @# except in domain",
        uidLine.substring(0, uidLine.indexOf("@")).contains("#"));
    assertTrue("UID should contain timestamp and domain",
        uidLine.contains("-") && uidLine.contains("@calendar.app"));
  }

  @Test
  public void testCsvExportAllDayEvent() throws IOException {
    CsvExport exporter = new CsvExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 8, 0);
    Date end = new Date(2025 - 1900, 0, 15, 17, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("All Day Meeting")
        .addstart(start)
        .addEnd(end)
        .build();

    events.add(event);

    exporter.export(events, TEST_CSV_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_CSV_FILE).toPath()));

    assertTrue("Should mark as all-day event", content.contains(",True,"));
  }

  @Test
  public void testCsvExportNonAllDayEvent() throws IOException {
    CsvExport exporter = new CsvExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Regular Meeting")
        .addstart(start)
        .addEnd(end)
        .build();

    events.add(event);

    exporter.export(events, TEST_CSV_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_CSV_FILE).toPath()));

    assertTrue("Should mark as non-all-day event", content.contains(",False,"));
  }

  @Test
  public void testCsvExportWithDescription() throws IOException {
    CsvExport exporter = new CsvExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Meeting")
        .addstart(start)
        .addEnd(end)
        .addDescription("Important meeting with team")
        .build();

    events.add(event);

    exporter.export(events, TEST_CSV_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_CSV_FILE).toPath()));

    assertTrue("Should contain description",
        content.contains("Important meeting with team"));
  }

  @Test
  public void testCsvExportWithoutDescription() throws IOException {
    CsvExport exporter = new CsvExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Meeting")
        .addstart(start)
        .addEnd(end)
        .build();

    events.add(event);

    exporter.export(events, TEST_CSV_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_CSV_FILE).toPath()));

    String[] lines = content.split("\n");
    assertTrue("Should have at least 2 lines (header + event)", lines.length >= 2);

    String eventLine = lines[1];
    assertTrue("Should have empty description field (consecutive commas)",
        eventLine.contains(",,") || eventLine.contains(",\"\","));
  }


  @Test
  public void testCsvExportWithPrivateStatus() throws IOException {
    CsvExport exporter = new CsvExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Private Meeting")
        .addstart(start)
        .addEnd(end)
        .addStatus(Status.PRIVATE)
        .build();

    events.add(event);

    exporter.export(events, TEST_CSV_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_CSV_FILE).toPath()));

    assertTrue("Should mark as private", content.contains(",True\n"));
  }

  @Test
  public void testCsvExportWithPublicStatus() throws IOException {
    CsvExport exporter = new CsvExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Public Meeting")
        .addstart(start)
        .addEnd(end)
        .addStatus(Status.PUBLIC)
        .build();

    events.add(event);

    exporter.export(events, TEST_CSV_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_CSV_FILE).toPath()));

    assertTrue("Should mark as public (False)", content.contains(",False\n"));
  }

  @Test
  public void testCsvExportWithoutStatus() throws IOException {
    CsvExport exporter = new CsvExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Meeting")
        .addstart(start)
        .addEnd(end)
        .build();

    events.add(event);

    exporter.export(events, TEST_CSV_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_CSV_FILE).toPath()));

    assertTrue("Should mark as False when status is null", content.contains(",False\n"));
  }

  @Test
  public void testCsvEscapeComma() throws IOException {
    CsvExport exporter = new CsvExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Meeting, Part 1")
        .addstart(start)
        .addEnd(end)
        .build();

    events.add(event);

    exporter.export(events, TEST_CSV_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_CSV_FILE).toPath()));

    assertTrue("Should quote text with comma", content.contains("\"Meeting, Part 1\""));
  }

  @Test
  public void testCsvEscapeQuote() throws IOException {
    CsvExport exporter = new CsvExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("The \"Big\" Meeting")
        .addstart(start)
        .addEnd(end)
        .build();

    events.add(event);

    exporter.export(events, TEST_CSV_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_CSV_FILE).toPath()));

    assertTrue("Should escape quotes", content.contains("\"\"Big\"\""));
  }


  @Test
  public void testCsvEscapeNewline() throws IOException {
    CsvExport exporter = new CsvExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Line1\nLine2")
        .addstart(start)
        .addEnd(end)
        .build();

    events.add(event);

    exporter.export(events, TEST_CSV_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_CSV_FILE).toPath()));

    assertTrue("Should quote text with newline", content.contains("\"Line1\nLine2\""));
  }

  @Test
  public void testCsvNoEscaping() throws IOException {
    CsvExport exporter = new CsvExport();
    Set<Event> events = new HashSet<>();

    Date start = new Date(2025 - 1900, 0, 15, 14, 0);
    Date end = new Date(2025 - 1900, 0, 15, 15, 0);

    Event event = new SingleEvent.SingleEventBuilder()
        .addSubject("Simple Meeting")
        .addstart(start)
        .addEnd(end)
        .build();

    events.add(event);

    exporter.export(events, TEST_CSV_FILE, TimeZone.getTimeZone("America/New_York"));

    String content = new String(Files.readAllBytes(new File(TEST_CSV_FILE).toPath()));

    String[] lines = content.split("\n");
    String eventLine = lines[1];

    assertTrue("Should start with subject", eventLine.startsWith("Simple Meeting,"));
  }
}
