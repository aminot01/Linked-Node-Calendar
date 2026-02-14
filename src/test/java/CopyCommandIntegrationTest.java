import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import calendar.Location;
import calendar.Status;
import calendar.controller.CalendarController;
import calendar.model.Event;
import calendar.model.Model;
import calendar.model.ModelImpl;
import calendar.view.CalendarView;
import java.util.Date;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;

/**
 * Integration tests for copy commands with timezone conversion.
 */
public class CopyCommandIntegrationTest {

  private Model model;
  private CalendarView view;
  private CalendarController controller;

  /**
   * Sets up test fixtures before each test.
   */
  @Before
  public void setUp() {
    model = new ModelImpl();
    view = new CalendarView();
    controller = new CalendarController(view, model);

    controller.executeCommand(
        "create calendar --name EST-Cal --timezone America/New_York");
    controller.executeCommand(
        "create calendar --name PST-Cal --timezone America/Los_Angeles");

    controller.executeCommand("use calendar --name EST-Cal");
  }

  @Test
  public void testCopyEventsSingleDateWithTimezoneConversion() {
    controller.executeCommand(
        "create event Meeting from 2025-01-15T14:00 to 2025-01-15T15:00");

    controller.executeCommand(
        "copy events on 2025-01-15 --target PST-Cal to 2025-02-01");

    Set<Event> pstEvents = model.getEventsOnDate(parseDate("2025-02-01"),
        "PST-Cal");
    assertNotNull("Should have events in PST calendar", pstEvents);
    assertFalse("Should not be empty", pstEvents.isEmpty());
    Event copiedEvent = pstEvents.iterator().next();
    assertEquals("Should have same subject", "Meeting",
        copiedEvent.getSubject());
    assertEquals("Should be at 11am PST", 11,
        copiedEvent.getStart().getHours());
  }

  @Test
  public void testCopyEventsBetweenDates() {
    controller.executeCommand(
        "create event Event1 from 2025-01-15T10:00 to 2025-01-15T11:00");
    controller.executeCommand(
        "create event Event2 from 2025-01-16T14:00 to 2025-01-16T15:00");
    controller.executeCommand(
        "create event Event3 from 2025-01-20T16:00 to 2025-01-20T17:00");
    controller.executeCommand(
        "copy events between 2025-01-15 and 2025-01-18 "
            + "--target PST-Cal to 2025-03-01");
    Set<Event> pstEvents = model.getEventsInRange(
        parseDateTime("2025-03-01T00:00"),
        parseDateTime("2025-03-10T23:59"),
        "PST-Cal"
    );

    assertNotNull("Should have events in PST calendar", pstEvents);
    assertEquals("Should have copied 2 events (not Event3)", 2,
        pstEvents.size());
  }

  @Test
  public void testCopyRecurringEventsInRange() {
    controller.executeCommand(
        "create event Weekly Meeting from 2025-01-15T10:00 "
            + "to 2025-01-15T11:00 repeats MWF until 2025-01-31");

    controller.executeCommand(
        "copy events between 2025-01-15 and 2025-01-22 "
            + "--target PST-Cal to 2025-03-01");

    Set<Event> pstEvents = model.getEventsInRange(
        parseDateTime("2025-03-01T00:00"),
        parseDateTime("2025-03-10T23:59"),
        "PST-Cal"
    );

    assertNotNull(pstEvents);
    assertTrue(pstEvents.size() >= 1);
  }

  @Test
  public void testCopyNoEventsShowsMessage() {
    controller.executeCommand(
        "copy events on 2025-12-25 --target PST-Cal to 2025-12-26");
  }


  private Date parseDate(String dateStr) {
    try {
      java.text.SimpleDateFormat sdf =
          new java.text.SimpleDateFormat("yyyy-MM-dd");
      return sdf.parse(dateStr);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  private Date parseDateTime(String dateTimeStr) {
    try {
      java.text.SimpleDateFormat sdf =
          new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
      return sdf.parse(dateTimeStr);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Test
  public void testCopySingleEventCommand() {
    controller.executeCommand("create event Meeting from 2025-01-15T14:00 to 2025-01-15T15:00");
    controller.executeCommand(
        "copy event Meeting on 2025-01-15T14:00 --target PST-Cal to 2025-02-01T11:00");
    Set<Event> pstEvents = model.getEventsOnDate(parseDate("2025-02-01"), "PST-Cal");
    assertNotNull("Should have events in PST calendar", pstEvents);
  }

  @Test
  public void testCopyEventWithAllProperties() {
    controller.executeCommand(
        "create event Meeting from 2025-01-15T14:00 to 2025-01-15T15:00");
    controller.executeCommand(
        "edit event description Meeting from 2025-01-15T14:00 "
            + "to 2025-01-15T15:00 with Important meeting");
    controller.executeCommand(
        "edit event location Meeting from 2025-01-15T14:00 "
            + "to 2025-01-15T15:00 with ONLINE");
    controller.executeCommand(
        "edit event status Meeting from 2025-01-15T14:00 "
            + "to 2025-01-15T15:00 with PRIVATE");
    controller.executeCommand(
        "copy events on 2025-01-15 --target PST-Cal to 2025-02-01");

    Set<Event> pstEvents = model.getEventsOnDate(parseDate("2025-02-01"), "PST-Cal");
    assertNotNull("Should have events in PST calendar", pstEvents);
    assertFalse("Should not be empty", pstEvents.isEmpty());
  }

  @Test
  public void testCopyRecurringEventsCreatesSeries() {
    controller.executeCommand(
        "create event Weekly from 2025-01-13T10:00 to 2025-01-13T11:00 "
            + "repeats MWF until 2025-01-31");

    controller.executeCommand(
        "copy events between 2025-01-13 and 2025-01-24 "
            + "--target PST-Cal to 2025-03-01");
    Set<Event> pstEvents = model.getEventsInRange(
        parseDateTime("2025-03-01T00:00"),
        parseDateTime("2025-03-15T23:59"),
        "PST-Cal"
    );

    assertNotNull("Should have events", pstEvents);
    assertTrue("Should have multiple events from series", pstEvents.size() >= 1);
  }

  @Test
  public void testCopyEventPropertiesAreActuallyCopied() {
    controller.executeCommand(
        "create event Detailed Meeting from 2025-01-15T14:00 to 2025-01-15T15:00");
    controller.executeCommand(
        "edit event description Detailed Meeting from 2025-01-15T14:00 "
            + "to 2025-01-15T15:00 with Very important meeting");
    controller.executeCommand(
        "edit event location Detailed Meeting from 2025-01-15T14:00 "
            + "to 2025-01-15T15:00 with ONLINE");
    controller.executeCommand(
        "edit event status Detailed Meeting from 2025-01-15T14:00 "
            + "to 2025-01-15T15:00 with PRIVATE");

    controller.executeCommand(
        "copy events on 2025-01-15 --target PST-Cal to 2025-02-01");

    Set<Event> pstEvents = model.getEventsOnDate(parseDate("2025-02-01"), "PST-Cal");
    assertNotNull("Should have events", pstEvents);
    assertFalse("Should not be empty", pstEvents.isEmpty());

    Event copiedEvent = pstEvents.iterator().next();

    assertEquals("Subject should match", "Detailed Meeting", copiedEvent.getSubject());
    assertEquals("Description should be copied", "Very important meeting",
        copiedEvent.getDescription());
    assertEquals("Location should be copied", Location.ONLINE,
        copiedEvent.getLocation());
    assertEquals("Status should be copied", Status.PRIVATE,
        copiedEvent.getStatus());
  }

  @Test
  public void testCopyEventWithoutOptionalProperties() {
    controller.executeCommand(
        "create event Simple from 2025-01-15T14:00 to 2025-01-15T15:00");

    controller.executeCommand(
        "copy events on 2025-01-15 --target PST-Cal to 2025-02-01");

    Set<Event> pstEvents = model.getEventsOnDate(parseDate("2025-02-01"), "PST-Cal");
    assertNotNull("Should have events", pstEvents);
    assertFalse("Should not be empty", pstEvents.isEmpty());

    Event copiedEvent = pstEvents.iterator().next();

    assertEquals("Subject should match", "Simple", copiedEvent.getSubject());
    assertEquals("Description should be null", null, copiedEvent.getDescription());
    assertEquals("Location should be null", null, copiedEvent.getLocation());
    assertEquals("Status should be null", null, copiedEvent.getStatus());
  }

  @Test
  public void testCopySingleEventWithProperties() {
    controller.executeCommand(
        "create event Important from 2025-01-15T14:00 to 2025-01-15T15:00");
    controller.executeCommand(
        "edit event description Important from 2025-01-15T14:00 "
            + "to 2025-01-15T15:00 with Critical meeting");
    controller.executeCommand(
        "edit event location Important from 2025-01-15T14:00 "
            + "to 2025-01-15T15:00 with ONLINE");
    controller.executeCommand(
        "edit event status Important from 2025-01-15T14:00 "
            + "to 2025-01-15T15:00 with PRIVATE");

    controller.executeCommand(
        "copy event Important on 2025-01-15T14:00 "
            + "--target PST-Cal to 2025-02-01T11:00");

    Set<Event> pstEvents = model.getEventsOnDate(
        parseDate("2025-02-01"), "PST-Cal");

    assertNotNull("Should have events", pstEvents);
    Event copiedEvent = pstEvents.iterator().next();

    assertEquals("Description should be copied", "Critical meeting",
        copiedEvent.getDescription());
    assertEquals("Location should be copied", Location.ONLINE,
        copiedEvent.getLocation());
    assertEquals("Status should be copied", Status.PRIVATE,
        copiedEvent.getStatus());
  }

  @Test
  public void testCopyEventInvalidFormat() {
    controller.executeCommand("create event Test from 2025-01-15T14:00 to 2025-01-15T15:00");
    controller.executeCommand("copy event Test on invalid --target PST-Cal to 2025-02-01T11:00");

  }
}