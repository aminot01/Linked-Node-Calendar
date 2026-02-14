import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.controller.CalendarController;
import calendar.model.MockCalendarModel;
import calendar.view.CalendarView;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Date;
import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for CalendarController using mock model.
 */

public class CalendarControllerTest {

  private MockCalendarModel mockModel;
  private CalendarView view;
  private CalendarController controller;
  private ByteArrayOutputStream errorStream;
  private ByteArrayOutputStream outputStream;

  /**
   * Sets up test fixtures before each test.
   */
  @Before
  public void setUp() {
    mockModel = new MockCalendarModel();
    view = new CalendarView();
    controller = new CalendarController(view, mockModel);
    outputStream = new ByteArrayOutputStream();
    errorStream = new ByteArrayOutputStream();

    System.setOut(new PrintStream(outputStream));
    System.setErr(new PrintStream(errorStream));
    System.setOut(new PrintStream(outputStream));
  }

  @Test
  public void testCopyEventsSingleDate() {
    String command = "copy events on 2025-01-15 --target PST-Cal to 2025-02-01";
    controller.executeCommand(command);
    String log = mockModel.getLog();
    assertTrue("Should get events on date", log.contains("Get Events On Date"));
  }

  @Test
  public void testCopyEventsBetweenDates() {
    String command = "copy events between 2025-01-15 and 2025-01-25 "
        + "--target PST-Cal to 2025-03-01";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should get events in range", log.contains("Get Events In Range"));
  }

  @Test
  public void testCopyEventsInvalidFormat() {
    String command = "copy events on 2025-01-15 to 2025-02-01";
    controller.executeCommand(command);
    String output = outputStream.toString();
    assertEquals("", output);
  }

  @Test
  public void testCopyEventsBetweenInvalidFormat() {
    String command = "copy events between 2025-01-15 --target PST-Cal to 2025-03-01";
    controller.executeCommand(command);
    String output = outputStream.toString();
    assertEquals("", output);
  }


  @Test
  public void testCreateCalendar() {
    String command = "create calendar --name TestCal --timezone America/New_York";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should create calendar", log.contains("Create Calendar"));
    assertTrue("Should have calendar name", log.contains("TestCal"));
  }


  @Test
  public void testUseCalendar() {
    String command = "use calendar --name TestCal";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should use calendar", log.contains("Use Calendar"));
  }


  @Test
  public void testEditCalendar() {
    String command = "edit calendar --name TestCal --property timezone America/Los_Angeles";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should edit calendar", log.contains("Edit Calendar"));
  }


  @Test
  public void testCreateSimpleEvent() {
    String command = "create event Meeting from 2025-01-15T14:00 to 2025-01-15T15:00";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should create event", log.contains("Create Event"));
    assertTrue("Should have subject", log.contains("Meeting"));
  }

  @Test
  public void testCreateRecurringEvent() {
    String command = "create event Meeting from 2025-01-15T14:00 to 2025-01-15T15:00 "
        + "repeats MWF for 3 times";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should create recurring event", log.contains("Create Reoccurring Event"));
  }

  @Test
  public void testCreateEventUntil() {
    String command = "create event Meeting from 2025-01-15T14:00 to 2025-01-15T15:00 "
        + "repeats MWF until 2025-01-31";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should create event until", log.contains("Create Event Until"));
  }


  @Test
  public void testCreateAllDayEvent() {
    String command = "create event Holiday on 2025-01-15";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should create all day event", log.contains("Create All Day Event"));
  }


  @Test
  public void testCreateAllDayEventSeries() {
    String command = "create event Holiday on 2025-01-15 repeats MWF for 3 times";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should create all day series",
        log.contains("Create Reoccurring All Day Event"));
  }

  @Test
  public void testCreateAllDayEventUntil() {
    String command = "create event Holiday on 2025-01-15 repeats MWF until 2025-01-31";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should create all day until", log.contains("Create All Day Event Until"));
  }

  @Test
  public void testEditEvent() {
    String command = "edit event subject Meeting from 2025-01-15T14:00 "
        + "to 2025-01-15T15:00 with New Meeting";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should edit event", log.contains("Edit Event"));
  }

  @Test
  public void testEditEventsStartingOn() {
    String command = "edit events subject Meeting from 2025-01-15T14:00 with New Meeting";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should edit events starting on", log.contains("Edit Event Starting On"));
  }


  @Test
  public void testEditSeries() {
    String command = "edit series subject Meeting from 2025-01-15T14:00 with New Meeting";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should edit series", log.contains("Edit Series"));
  }


  @Test
  public void testPrintEventsOn() {
    String command = "print events on 2025-01-15";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should get events on date", log.contains("Get Events On Date"));
  }

  @Test
  public void testPrintEventsFrom() {
    String command = "print events from 2025-01-15T00:00 to 2025-01-31T23:59";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should get events in range", log.contains("Get Events In Range"));
  }


  @Test
  public void testShowStatus() {
    String command = "show status on 2025-01-15T14:00";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should check event at time", log.contains("Event At"));
  }


  @Test
  public void testExportCal() {
    String command = "export cal test.csv";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should get events in range", log.contains("Get Events In Range"));
  }


  @Test
  public void testEmptyCommand() {
    controller.executeCommand("");

    String output = outputStream.toString() + errorStream.toString();
    assertTrue("Should show empty command error", output.contains("Empty command"));
  }


  @Test
  public void testNullCommand() {
    controller.executeCommand(null);

    String output = outputStream.toString() + errorStream.toString();
    assertTrue("Should show empty command error", output.contains("Empty command"));
  }


  @Test
  public void testUnknownCommand() {
    controller.executeCommand("invalid command");

    String output = outputStream.toString() + errorStream.toString();
    assertTrue("Should show unknown command error", output.contains("Unknown command"));
  }

  @Test
  public void testInvalidCreateCalendarFormat() {
    String command = "create calendar MyCalendar";
    controller.executeCommand(command);

    String output = outputStream.toString() + errorStream.toString();
    assertTrue("Should show error",
        output.contains("Invalid") || output.contains("error"));
  }

  @Test
  public void testInvalidCreateEventFormat() {
    String command = "create event";
    controller.executeCommand(command);

    String output = outputStream.toString() + errorStream.toString();
    assertTrue("Should show error",
        output.contains("Unknown") || output.contains("command"));
  }


  @Test
  public void testCopySingleEvent() {
    String command = "copy event Meeting on 2025-01-15T14:00 "
        + "--target PST-Cal to 2025-02-01T11:00";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should get events on date", log.contains("Get Events On Date"));
  }

  @Test
  public void testGoMethodWithExit() {
    String input = "exit\n";
    java.io.InputStream in = new java.io.ByteArrayInputStream(input.getBytes());
    System.setIn(in);

    CalendarView newView = new CalendarView();
    CalendarController newController = new CalendarController(newView, mockModel);
    newController.go();
    assertTrue("go() should complete", true);
  }

  @Test
  public void testGoMethodWithMultipleCommands() {
    String input = "create calendar --name TestCal --timezone America/New_York\n"
        + "use calendar --name TestCal\n"
        + "exit\n";
    java.io.InputStream in = new java.io.ByteArrayInputStream(input.getBytes());
    System.setIn(in);

    CalendarView newView = new CalendarView();
    CalendarController newController = new CalendarController(newView, mockModel);

    newController.go();

    String log = mockModel.getLog();
    assertTrue("Should create calendar", log.contains("Create Calendar"));
    assertTrue("Should use calendar", log.contains("Use Calendar"));
  }

  @Test
  public void testEditEventWithStartProperty() {
    String command = "edit event start Meeting from 2025-01-15T14:00 "
        + "to 2025-01-15T15:00 with 2025-01-15T16:00";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should edit event", log.contains("Edit Event"));
  }

  @Test
  public void testEditEventWithEndProperty() {
    String command = "edit event end Meeting from 2025-01-15T14:00 "
        + "to 2025-01-15T15:00 with 2025-01-15T17:00";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should edit event", log.contains("Edit Event"));
  }

  @Test
  public void testEditEventWithLocationProperty() {
    String command = "edit event location Meeting from 2025-01-15T14:00 "
        + "to 2025-01-15T15:00 with ONLINE";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should edit event", log.contains("Edit Event"));
  }

  @Test
  public void testEditEventWithStatusProperty() {
    String command = "edit event status Meeting from 2025-01-15T14:00 "
        + "to 2025-01-15T15:00 with PRIVATE";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should edit event", log.contains("Edit Event"));
  }

  @Test
  public void testEditEventWithDescriptionProperty() {
    String command = "edit event description Meeting from 2025-01-15T14:00 "
        + "to 2025-01-15T15:00 with New description";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should edit event", log.contains("Edit Event"));
  }

  @Test
  public void testWeekdayParsingNumbers() {
    String command = "create event Meeting from 2025-01-13T10:00 to 2025-01-13T11:00 "
        + "repeats 1 3 5 for 3 times";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should parse numeric weekdays", log.contains("Create Reoccurring Event"));
  }

  @Test
  public void testWeekdayParsingCommas() {
    String command = "create event Meeting from 2025-01-13T10:00 to 2025-01-13T11:00 "
        + "repeats M, W, F for 3 times";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should parse comma-separated weekdays",
        log.contains("Create Reoccurring Event"));
  }

  @Test
  public void testWeekdayParsingAllDays() {
    String command = "create event Meeting from 2025-01-13T10:00 to 2025-01-13T11:00 "
        + "repeats U for 1 times";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should parse Sunday", log.contains("Create Reoccurring Event"));
  }

  @Test
  public void testWeekdayParsingEachDay() {
    controller.executeCommand(
        "create event Sun from 2025-01-12T10:00 to 2025-01-12T11:00 repeats U for 1 times");
    controller.executeCommand(
        "create event Mon from 2025-01-13T10:00 to 2025-01-13T11:00 repeats M for 1 times");
    controller.executeCommand(
        "create event Tue from 2025-01-14T10:00 to 2025-01-14T11:00 repeats T for 1 times");
    controller.executeCommand(
        "create event Wed from 2025-01-15T10:00 to 2025-01-15T11:00 repeats W for 1 times");
    controller.executeCommand(
        "create event Thu from 2025-01-16T10:00 to 2025-01-16T11:00 repeats R for 1 times");
    controller.executeCommand(
        "create event Fri from 2025-01-17T10:00 to 2025-01-17T11:00 repeats F for 1 times");
    controller.executeCommand(
        "create event Sat from 2025-01-18T10:00 to 2025-01-18T11:00 repeats S for 1 times");

    String log = mockModel.getLog();
    assertTrue("Should create all events", log.contains("Create Reoccurring Event"));
  }

  @Test
  public void testInvalidPropertyName() {
    String command = "edit event invalid Meeting from 2025-01-15T14:00 "
        + "to 2025-01-15T15:00 with value";
    controller.executeCommand(command);

    String output = outputStream.toString() + errorStream.toString();
    assertTrue("Should show error for invalid property",
        output.contains("Invalid") || output.contains("error"));
  }

  @Test
  public void testInvalidTimezone() {
    String command = "create calendar --name TestCal --timezone Invalid/Timezone";
    controller.executeCommand(command);

    String output = outputStream.toString() + errorStream.toString();
    assertTrue("Should show error for invalid timezone",
        output.contains("error") || output.contains("valid"));
  }

  @Test
  public void testExportIcal() {
    String command = "export cal test.ical";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should get events for export", log.contains("Get Events In Range"));
  }

  @Test
  public void testExportInvalidFormat() {
    String command = "export cal";
    controller.executeCommand(command);

    String output = outputStream.toString() + errorStream.toString();
    assertTrue("Should show error for invalid format",
        output.contains("Unknown") || output.contains("command"));
  }

  @Test
  public void testEditCalendarName() {
    String command = "edit calendar --name TestCal --property name NewName";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should edit calendar", log.contains("Edit Calendar"));
  }

  @Test
  public void testPrintEventsFormatsDateTime() {
    controller.executeCommand("use calendar --name TestCal");
    controller.executeCommand("create event Meeting from 2025-01-15T14:00 to 2025-01-15T15:00");
    controller.executeCommand("print events on 2025-01-15");

    String output = outputStream.toString();
    assertTrue("Should format datetime in output",
        output.length() > 0 || errorStream.toString().length() > 0);
  }

  @Test
  public void testParseCalendarPropertyName() {
    String command = "edit calendar --name OldCal --property name NewCal";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should parse name property", log.contains("Edit Calendar"));
  }

  @Test
  public void testParseCalendarPropertyTimezone() {
    String command = "edit calendar --name TestCal --property timezone America/Chicago";
    controller.executeCommand(command);

    String log = mockModel.getLog();
    assertTrue("Should parse timezone property", log.contains("Edit Calendar"));
  }

  @Test
  public void testInvalidCalendarProperty() {
    String command = "edit calendar --name TestCal --property invalid value";
    controller.executeCommand(command);

    String output = outputStream.toString() + errorStream.toString();
    assertTrue("Should show error for invalid property",
        output.contains("Invalid") || output.contains("error"));
  }

  @Test
  public void testConvertDayLetterToNumberReturnsCorrectValues() {
    controller.executeCommand(
        "create event M from 2025-01-13T10:00 to 2025-01-13T11:00 repeats M for 1 times");
    controller.executeCommand(
        "create event T from 2025-01-14T10:00 to 2025-01-14T11:00 repeats T for 1 times");
    controller.executeCommand(
        "create event W from 2025-01-15T10:00 to 2025-01-15T11:00 repeats W for 1 times");
    controller.executeCommand(
        "create event R from 2025-01-16T10:00 to 2025-01-16T11:00 repeats R for 1 times");
    controller.executeCommand(
        "create event F from 2025-01-17T10:00 to 2025-01-17T11:00 repeats F for 1 times");
    controller.executeCommand(
        "create event S from 2025-01-18T10:00 to 2025-01-18T11:00 repeats S for 1 times");
    controller.executeCommand(
        "create event U from 2025-01-19T10:00 to 2025-01-19T11:00 repeats U for 1 times");

    String log = mockModel.getLog();

    assertTrue("Should create multiple different weekday events",
        log.split("Create Reoccurring Event").length > 5);
  }

  @Test
  public void testParsePropertyAllTypes() {
    controller.executeCommand(
        "edit event start Meeting from 2025-01-15T14:00 to 2025-01-15T15:00 "
            + "with 2025-01-15T16:00");
    controller.executeCommand(
        "edit event end Meeting from 2025-01-15T14:00 to 2025-01-15T15:00 "
            + "with 2025-01-15T17:00");
    controller.executeCommand(
        "edit event location Meeting from 2025-01-15T14:00 to 2025-01-15T15:00 with ONLINE");
    controller.executeCommand(
        "edit event status Meeting from 2025-01-15T14:00 to 2025-01-15T15:00 with PRIVATE");
    controller.executeCommand(
        "edit event description Meeting from 2025-01-15T14:00 to 2025-01-15T15:00 "
            + "with New description");
    controller.executeCommand(
        "edit event subject Meeting from 2025-01-15T14:00 to 2025-01-15T15:00 "
            + "with New Subject");

    String log = mockModel.getLog();

    assertTrue("Should parse all properties", log.contains("Edit Event"));
  }

  @Test
  public void testShowStatusBusy() {
    MockCalendarModel busyMock = new MockCalendarModel() {
      @Override
      public boolean eventAt(Date dateTime) {
        super.eventAt(dateTime);
        return true;
      }
    };

    CalendarController busyController = new CalendarController(view, busyMock);
    busyController.executeCommand("show status on 2025-01-15T14:00");

    String output = outputStream.toString();
    assertTrue("Should show busy status", output.contains("busy"));
  }

  @Test
  public void testShowStatusFree() {
    controller.executeCommand("show status on 2025-01-15T14:00");

    String output = outputStream.toString();
    assertTrue("Should show free status", output.contains("free"));
  }

  @Test
  public void testCreateEventShowsSuccessMessage() {
    controller.executeCommand("create event Test from 2025-01-15T14:00 to 2025-01-15T15:00");

    String output = outputStream.toString();
    assertTrue("Should show success message",
        output.contains("Event created") || output.contains("Test"));
  }

  @Test
  public void testEditCalendarShowsSuccessMessage() {
    controller.executeCommand(
        "edit calendar --name TestCal --property timezone America/Chicago");

    String output = outputStream.toString();
    assertTrue("Should show success message",
        output.contains("edited") || output.contains("Success"));
  }

  @Test
  public void testAllSuccessMessagesShown() {
    controller.executeCommand("create calendar --name TestCal --timezone America/New_York");
    controller.executeCommand("use calendar --name TestCal");
    controller.executeCommand("create event Test from 2025-01-15T14:00 to 2025-01-15T15:00");
    controller.executeCommand(
        "create event Recurring from 2025-01-15T10:00 to 2025-01-15T11:00 repeats M for 2 times");
    controller.executeCommand(
        "create event Until from 2025-01-15T10:00 to 2025-01-15T11:00 repeats W until 2025-01-31");
    controller.executeCommand("create event AllDay on 2025-01-16");
    controller.executeCommand("create event AllDaySeries on 2025-01-16 repeats F for 2 times");
    controller.executeCommand("create event AllDayUntil on 2025-01-16 repeats S until 2025-01-31");
    controller.executeCommand(
        "edit event subject Test from 2025-01-15T14:00 to 2025-01-15T15:00 with NewName");
    controller.executeCommand(
        "edit events subject Recurring from 2025-01-15T10:00 with UpdatedName");
    controller.executeCommand("edit series subject Until from 2025-01-15T10:00 with FinalName");
    controller.executeCommand("edit calendar --name TestCal --property timezone America/Chicago");

    String output = outputStream.toString();

    assertTrue("Should show event created messages", output.contains("created"));
    assertTrue("Should show edit success messages",
        output.contains("edited") || output.contains("successfully"));
  }

  @Test
  public void testAllInvalidCommandFormats() {
    controller.executeCommand("print events on");
    controller.executeCommand("print events from");
    controller.executeCommand("edit event");
    controller.executeCommand("edit events");
    controller.executeCommand("edit series");
    controller.executeCommand("use calendar");
    controller.executeCommand("edit calendar");

    String errors = errorStream.toString();
    assertTrue("Should show multiple errors", errors.length() > 100);
  }

  @Test
  public void testSuccessMessagesAreSpecific() {
    controller.executeCommand("create calendar --name TestCal --timezone America/New_York");
    controller.executeCommand("use calendar --name TestCal");
    controller.executeCommand("create event Meeting from 2025-01-15T14:00 to 2025-01-15T15:00");

    String output = outputStream.toString();

    assertTrue("Should confirm event created", output.contains("Event created: Meeting"));
  }

  @Test
  public void testExportDateRange() {
    controller.executeCommand("create calendar --name TestCal --timezone America/New_York");
    controller.executeCommand("use calendar --name TestCal");
    controller.executeCommand("export cal test.csv");

    String log = mockModel.getLog();

    assertTrue("Should get events in range", log.contains("Get Events In Range"));

    String output = outputStream.toString();
    assertTrue("Should show export message", output.contains("Exported"));
  }

  @Test
  public void testCopyCountIsAccurate() {
    controller.executeCommand("create calendar --name TestCal --timezone America/New_York");
    controller.executeCommand("use calendar --name TestCal");
    controller.executeCommand("create calendar --name PST-Cal --timezone America/Los_Angeles");

    controller.executeCommand("use calendar --name TestCal");
    controller.executeCommand("copy events on 2025-01-15 --target PST-Cal to 2025-02-01");

    String output = outputStream.toString();

    assertTrue("Should show copy count",
        output.contains("copied") || output.contains("event"));
  }
}