import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import calendar.CalendarProperty;
import calendar.Location;
import calendar.Property;
import calendar.Status;
import calendar.model.Event;
import calendar.model.Model;
import calendar.model.ModelImpl;
import calendar.model.ReoccurringEvent;
import calendar.model.SingleEvent;
import java.util.Date;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;
import org.junit.Assert;
import org.junit.Test;

/**
 * Class to test the model.
 */
public class ModelTest {


  @Test (timeout = 100)
  public void testCreateCalendar() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");
    assertEquals(TimeZone.getTimeZone("America/New_York"), model.getTimeZone());
  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testCreateCalendarInvalidDuplicate() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testCreateCalendarInvalidNullName() {
    Model model = new ModelImpl();
    model.createCalendar(null, TimeZone.getTimeZone("America/New_York"));
  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testCreateCalendarInvalidNullTimezone() {
    Model model = new ModelImpl();
    model.createCalendar("test", null);
  }

  @Test (timeout = 500)
  public void testEditCalendarName() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.editCalendar(CalendarProperty.NAME, "test", "test_edited");
    model.useCalendar("test_edited");
    assertEquals(TimeZone.getTimeZone("America/New_York"), model.getTimeZone());
  }

  @Test (timeout = 500)
  public void testEditCalendarTimezone() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.editCalendar(CalendarProperty.TIMEZONE, "test",
        TimeZone.getTimeZone("America/Los_Angeles"));
    model.useCalendar("test");
    assertEquals(TimeZone.getTimeZone("America/Los_Angeles"), model.getTimeZone());
  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testEditCalendarNameInvalidDuplicate() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.createCalendar("test2", TimeZone.getTimeZone("America/New_York"));
    model.editCalendar(CalendarProperty.NAME, "test", "test2");
  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testEditCalendarNameInvalidWrongDataType() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.editCalendar(CalendarProperty.NAME, "test", 2);
  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testEditCalendarTimezoneInvalidWrongDataType() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.editCalendar(CalendarProperty.TIMEZONE, "test", 2);
  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testEditCalendarInvalidNullName() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.editCalendar(CalendarProperty.NAME, null, "new_name");
  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testEditCalendarInvalidNullProperty() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.editCalendar(null, "test", "new_name");
  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testEditCalendarInvalidNullNewProperty() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.editCalendar(CalendarProperty.NAME, "test", null);
  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testEditCalendarInvalidCalendarDoesntExist() {
    Model model = new ModelImpl();
    model.editCalendar(CalendarProperty.NAME, "test", "test_edited");
  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testUseCalendarInvalidCalendarDoesntExist() {
    Model model = new ModelImpl();
    model.useCalendar("test");
  }


  @Test (timeout = 100, expected = IllegalStateException.class)
  public void testGetTimezoneInvalidCalendarDoesntExist() {
    Model model = new ModelImpl();
    model.getTimeZone();
  }

  @Test (timeout = 500)
  public void testGetTimezoneWithName() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    assertEquals(TimeZone.getTimeZone("America/New_York"), model.getTimeZone("test"));
  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testGetTimezoneWithNameInvalidCalendarDoesntExist() {
    Model model = new ModelImpl();
    model.getTimeZone("test");
  }

  @Test (timeout = 500)
  public void testCreateEvent() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 11, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 11, 11, 8, 0);
    model.createEvent("test_subject", startDate, endDate);
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test_subject")
        .addstart(startDate)
        .addEnd(endDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
  }

  @Test (timeout = 500)
  public void testCreateEventOnSameStart() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 11, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 11, 11, 8, 0);
    model.createEvent("test_subject", startDate, endDate);
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test_subject")
        .addstart(startDate)
        .addEnd(endDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    endDate = new Date(2025 - 1900, 11, 11, 9, 0);
    model.createEvent("test_subject", startDate, endDate);
    expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test_subject")
        .addstart(startDate)
        .addEnd(endDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
  }

  @Test (timeout = 500)
  public void testCreateEventMultipleOnSameStart() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 11, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 11, 11, 8, 0);
    model.createEvent("test_subject", startDate, endDate);
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test_subject")
        .addstart(startDate)
        .addEnd(endDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    endDate = new Date(2025 - 1900, 11, 11, 9, 0);
    model.createEvent("test_subject", startDate, endDate);
    expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test_subject")
        .addstart(startDate)
        .addEnd(endDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    endDate = new Date(2025 - 1900, 11, 11, 10, 0);
    model.createEvent("test_subject", startDate, endDate);
    expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test_subject")
        .addstart(startDate)
        .addEnd(endDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
  }

  private boolean checkEventPresent(Event expectedEvent, Set<Event> eventsInRange) {
    boolean present = false;
    for (Event event : eventsInRange) {
      if (event.getStart().equals(expectedEvent.getStart())
          && event.getEnd().equals(expectedEvent.getEnd())
          && Objects.equals(event.getSubject(), expectedEvent.getSubject())
          && event.getLocation() == expectedEvent.getLocation()
          && event.getStatus() == expectedEvent.getStatus()
          && Objects.equals(event.getDescription(), expectedEvent.getDescription())
          && event.getClass() == expectedEvent.getClass()) {
        present = true;
      }
    }
    return present;
  }

  @Test (timeout = 500)
  public void testCreateMultiDayEvent() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 11, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 11, 12, 8, 0);
    model.createEvent("test_subject", startDate, endDate);
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test_subject")
        .addstart(startDate)
        .addEnd(endDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
  }

  @Test (timeout = 500)
  public void testCreateEventWithNameReferenceForCalendar() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.createCalendar("test2", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 11, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 11, 12, 8, 0);
    model.createEvent("test_subject", startDate, endDate, "test2");
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test_subject")
        .addstart(startDate)
        .addEnd(endDate)
        .build();
    model.useCalendar("test2");
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testCreateEventInvalidDuplicate() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 11, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 11, 11, 8, 0);
    model.createEvent("test_subject", startDate, endDate);
    model.createEvent("test_subject", startDate, endDate);
  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testCreateEventInvalidStartAfterEnd() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 11, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 11, 11, 8, 0);
    model.createEvent("test_subject", endDate, startDate);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateEventInvalidZeroTime() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 11, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 11, 11, 8, 0);
    model.createEvent("test_subject", startDate, startDate);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateEventInvalidNullName() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 11, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 11, 11, 8, 0);
    model.createEvent(null, startDate, endDate);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateEventInvalidNullStart() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date endDate = new Date(2025 - 1900, 11, 11, 8, 0);
    model.createEvent("test_subject", null, endDate);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateEventInvalidNullEnd() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 11, 11, 7, 0);
    model.createEvent("test_subject", startDate, null);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateEventWithNameReferenceForCalendarInvalidNoCalendarExists() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 11, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 11, 12, 8, 0);
    model.createEvent("test_subject", startDate, endDate, "test2");
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test_subject")
        .addstart(startDate)
        .addEnd(endDate)
        .build();
    model.useCalendar("test2");
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateEventInvalidNoActiveCalendar() {
    Model model = new ModelImpl();

    Date startDate = new Date(2025 - 1900, 11, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 11, 11, 8, 0);
    model.createEvent("test_subject", startDate, endDate);
  }

  @Test (timeout = 500)
  public void createReoccurringEventStartIncluded() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void createReoccurringEventExistingEventAtStart() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    model.createEvent("test_head_subject", startDate, endDate);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(4, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void createReoccurringEventMultipleExistingEventAtStart() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    model.createEvent("test_head_subject", startDate, endDate);
    model.createEvent("test_second_head_subject", startDate, endDate);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(5, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void createReoccurringEventStartNotIncluded() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {3};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 12, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 12, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 19, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 19, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 26, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 26, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void createReoccurringEventOnlyOneDay() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {3};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 1);
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(1, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 12, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 12, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
  }

  @Test (timeout = 500)
  public void createReoccurringEventWithNameReferenceForCalendar() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.createCalendar("test2", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3,
        "test2");
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(0, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    model.useCalendar("test2");
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }


  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventInvalidZeroRepeat() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 0);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventInvalidWeekdayOutOfRangeMax() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {7};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 1);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventInvalidWeekdayOutOfRangeMin() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {-1};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 1);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventInvalidWeekdayEmpty() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 1);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventInvalidWeekdayNotUnique() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2, 2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 1);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventInvalidEventOverlap() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 18, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 18, 8, 0);
    model.createEvent("test_subject", startDate, endDate);

    startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 2);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventInvalidCalendarNameReferenceNoneExist() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 2,
        "test2");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventInvalidNullName() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent(null, startDate, endDate, weekdays, 2);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventInvalidNullStart() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", null, endDate, weekdays,
        2);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventInvalidNullEnd() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, null, weekdays,
        2);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventInvalidNullWeekdays() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    model.createReoccurringEvent("test_subject", startDate, endDate, null,
        2);
  }

  @Test (timeout = 500)
  public void createReoccurringEventUntilStartAndEndIncluded() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 25, 0, 0);
    model.createEventUntil("test_subject", startDate, endDate, weekdays, until);
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void createReoccurringEventUntilStartAndEndNotIncluded() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {3};
    Date until = new Date(2025 - 1900, 10, 27, 0, 0);
    model.createEventUntil("test_subject", startDate, endDate, weekdays, until);
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 12, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 12, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 19, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 19, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 26, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 26, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void createReoccurringEventUntilOnlyOneDay() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {3};
    Date until = new Date(2025 - 1900, 10, 12, 0, 0);
    model.createEventUntil("test_subject", startDate, endDate, weekdays, until);
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(1, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 12, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 12, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
  }

  @Test (timeout = 500)
  public void createReoccurringEventUntilWithNameReferenceForCalendar() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.createCalendar("test2", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 25, 0, 0);
    model.createEventUntil("test_subject", startDate, endDate, weekdays, until,
        "test2");
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(0, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    model.useCalendar("test2");
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventUntilInvalidWeekdayOutOfRangeMax() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {7};
    Date until = new Date(2025 - 1900, 10, 25, 0, 0);
    model.createEventUntil("test_subject", startDate, endDate, weekdays, until);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventUntilInvalidWeekdayOutOfRangeMin() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {-1};
    Date until = new Date(2025 - 1900, 10, 25, 0, 0);
    model.createEventUntil("test_subject", startDate, endDate, weekdays, until);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventUntilInvalidWeekdayEmpty() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {};
    Date until = new Date(2025 - 1900, 10, 25, 0, 0);
    model.createEventUntil("test_subject", startDate, endDate, weekdays, until);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventUntilInvalidWeekdayNotUnique() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2, 2};
    Date until = new Date(2025 - 1900, 10, 25, 0, 0);
    model.createEventUntil("test_subject", startDate, endDate, weekdays, until);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventUntilInvalidUntilBeforeStart() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 10, 0, 0);
    model.createEventUntil("test_subject", startDate, endDate, weekdays, until);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventUntilInvalidDuplicateEvent() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    model.createEvent("test_subject", startDate, endDate);
    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    model.createEventUntil("test_subject", startDate, endDate, weekdays, until);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventUntilInvalidNameReferenceForCalendar() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    model.createEventUntil("test_subject", startDate, endDate, weekdays,
        until, "test2");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventUntilInvalidNullName() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    model.createEventUntil(null, startDate, endDate, weekdays,
        until);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventUntilInvalidNullStart() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    model.createEventUntil("test_subject", null, endDate, weekdays,
        until);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventUntilInvalidNullEnd() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    model.createEventUntil("test_subject", startDate, null, weekdays,
        until);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventUntilInvalidNullWeekdays() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    model.createEventUntil("test_subject", startDate, endDate, null,
        until);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void createReoccurringEventUntilInvalidNullUntil() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    model.createEventUntil("test_subject", startDate, endDate, weekdays,
        null);
  }

  @Test (timeout = 500)
  public void testCreateAllDayEvent() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    model.createAllDayEvent("test_subject", startDate);
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(1, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 17, 0);
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void testCreateAllDayEventWithCalendarNameReference() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.createCalendar("test2", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    model.createAllDayEvent("test_subject", startDate, "test2");
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(0, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    model.useCalendar("test2");
    assertEquals(1, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 17, 0);
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateAllDayEventInvalidDuplicate() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    model.createAllDayEvent("test_subject", startDate);
    model.createAllDayEvent("test_subject", startDate);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateAllDayEventInvalidCalendarNameReference() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    model.createAllDayEvent("test_subject", startDate, "test2");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateAllDayEventInvalidNullName() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    model.createAllDayEvent(null, startDate);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateAllDayEventInvalidNullStart() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    model.createAllDayEvent("test_subject", null);
  }

  @Test (timeout = 500)
  public void testCreateReoccurringAllDayEvent() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventSeries("test_subject", startDate, weekdays, 3);
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 17, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 17, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void testCreateReoccurringAllDayEventWithCalendarNameRef() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.createCalendar("test2", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventSeries("test_subject", startDate, weekdays,
        3, "test2");
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(0, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    model.useCalendar("test2");
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 17, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 17, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringAllDayEventWithCalendarNameRefInvalid() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventSeries("test_subject", startDate, weekdays,
        3, "test2");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringAllDayEventInvalidNullTitle() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventSeries(null, startDate, weekdays,
        3);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringAllDayEventInvalidNullStart() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventSeries("test_subject", null, weekdays,
        3);
  }

  @Test (timeout = 500)
  public void testCreateReoccurringAllDayEventUntil() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 25, 0, 0);
    model.createAllDayEventUntil("test_subject", startDate, weekdays, until);
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 17, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 17, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void testCreateReoccurringAllDayEventUntilWithCalendarNameRef() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.createCalendar("test2", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 25, 0, 0);
    model.createAllDayEventUntil("test_subject", startDate, weekdays,
        until, "test2");
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(0, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    model.useCalendar("test2");
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 17, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 17, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringAllDayEventUntilWithCalendarNameRefInvalid() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 25, 0, 0);
    model.createAllDayEventUntil("test_subject", startDate, weekdays,
        until, "test2");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringAllDayEventUntilInvalidNullTitle() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 25, 0, 0);
    model.createAllDayEventUntil(null, startDate, weekdays,
        until);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringAllDayEventUntilInvalidNullStart() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    int[] weekdays = {2};
    Date until = new Date(2025 - 1900, 10, 25, 0, 0);
    model.createAllDayEventUntil("test_subject", null, weekdays,
        until);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringAllDayEventUntilInvalidNullUntil() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventUntil("test_subject", startDate, weekdays,
        null);
  }

  @Test (timeout = 500)
  public void testEditEventStart() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    model.createEvent("test", startDate, endDate);
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 9, 0);
    model.editEvent(Property.START, "test", startDate, endDate, expectedStartDate);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 17, 0);
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void testEditEventEnd() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    model.createEvent("test", startDate, endDate);
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 18, 0);
    model.editEvent(Property.END, "test", startDate, endDate, expectedEndDate);
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void testEditEventSubject() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    model.createEvent("test", startDate, endDate);
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 17, 0);
    model.editEvent(Property.SUBJECT, "test", startDate, endDate, "test2");
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test2")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void testEditEventLocation() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    model.createEvent("test", startDate, endDate);
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 17, 0);
    model.editEvent(Property.LOCATION, "test", startDate, endDate, Location.ONLINE);
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .addLocation(Location.ONLINE)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void testEditEventStatus() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    model.createEvent("test", startDate, endDate);
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 17, 0);
    model.editEvent(Property.STATUS, "test", startDate, endDate, Status.PRIVATE);
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .addStatus(Status.PRIVATE)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void testEditEventDescription() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    model.createEvent("test", startDate, endDate);
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 17, 0);
    model.editEvent(Property.DESCRIPTION, "test", startDate, endDate, "test");
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .addDescription("test")
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void testEditReoccurringEventStart() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test", startDate, endDate, weekdays, 3);
    Date targetStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    Date targetEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    Date expectedStartDate = new Date(2025 - 1900, 10, 18, 10, 0);
    model.editEvent(Property.START, "test",
        targetStartDate, targetEndDate, expectedStartDate);
    Date expectedEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    model.editSeries(Property.SUBJECT, "test", startDate, "edited");
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));


  }

  @Test (timeout = 500)
  public void testEditReoccurringEventEnd() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test", startDate, endDate, weekdays, 3);
    Date targetStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    Date targetEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    Date expectedStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 18, 18, 0);
    model.editEvent(Property.END, "test", targetStartDate, targetEndDate, expectedEndDate);
    model.editSeries(Property.SUBJECT, "test", startDate, "edited");
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void testEditReoccurringEventSubject() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test", startDate, endDate, weekdays, 3);
    Date expectedStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    model.editEvent(Property.SUBJECT, "test", expectedStartDate,
        expectedEndDate, "test2");
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test2")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void testEditReoccurringEventLocation() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test", startDate, endDate, weekdays, 3);
    Date expectedStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    model.editEvent(Property.LOCATION, "test", expectedStartDate,
        expectedEndDate, Location.ONLINE);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .addLocation(Location.ONLINE)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void testEditReoccurringEventStatus() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test", startDate, endDate, weekdays, 3);
    Date expectedStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    model.editEvent(Property.STATUS, "test", expectedStartDate,
        expectedEndDate, Status.PRIVATE);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .addStatus(Status.PRIVATE)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void testEditReoccurringEventDescription() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test", startDate, endDate, weekdays, 3);
    Date expectedStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    model.editEvent(Property.DESCRIPTION, "test", expectedStartDate,
        expectedEndDate, "test");
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .addDescription("test")
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 500)
  public void testEditEventWithNameReference() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.createCalendar("test2", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    model.createEvent("test", startDate, endDate, "test2");
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 17, 0);
    model.editEvent(Property.SUBJECT, "test", startDate, endDate,
        "test2", "test2");
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test2")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    model.useCalendar("test2");
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));

  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventInvalidDuplicateCreation() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    model.createEvent("test", startDate, endDate);
    model.createEvent("test2", startDate, endDate);
    model.editEvent(Property.SUBJECT, "test", startDate, endDate,
        "test2");

  }

  @Test (timeout = 100, expected = IllegalArgumentException.class)
  public void testEditReoccurringEventInvalidEndMultiDayReoccurring() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test", startDate, endDate, weekdays, 3);
    Date targetStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    Date targetEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 19, 18, 0);
    model.editEvent(Property.END, "test", targetStartDate, targetEndDate, expectedEndDate);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditReoccurringEventInvalidStartMultiDayReoccurring() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test", startDate, endDate, weekdays, 3);
    Date targetStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    Date targetEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    Date expectedStartDate = new Date(2025 - 1900, 10, 17, 18, 0);
    model.editEvent(Property.START, "test", targetStartDate, targetEndDate,
        expectedStartDate);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditReoccurringEventInvalidNameRefNoneExist() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 17, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test", startDate, endDate, weekdays, 3);
    Date targetStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    Date targetEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    Date expectedStartDate = new Date(2025 - 1900, 10, 17, 18, 0);
    model.editEvent(Property.START, "test", targetStartDate, targetEndDate,
        expectedStartDate, "test2");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditReoccurringEventInvalidNoneExist() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date targetStartDate = new Date(2025 - 1900, 10, 18, 8, 0);
    Date targetEndDate = new Date(2025 - 1900, 10, 18, 17, 0);
    Date expectedStartDate = new Date(2025 - 1900, 10, 17, 18, 0);
    model.editEvent(Property.START, "test", targetStartDate, targetEndDate,
        expectedStartDate);
  }

  @Test (timeout = 500)
  public void testEditEventStartingOn() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date targetStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    model.editEventsStartingOn(Property.SUBJECT, "test_subject", targetStartDate,
        "edited");
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
  }

  @Test (timeout = 500)
  public void testEditEventStartingOnUsingCalendarNameRef() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.createCalendar("test2", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays,
        3, "test2");
    Date targetStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    model.editEventsStartingOn(Property.SUBJECT, "test_subject", targetStartDate,
        "edited", "test2");
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(0, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    model.useCalendar("test2");
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
  }

  @Test (timeout = 500)
  public void testEditEventStartingOnMakesNewSeries() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date targetStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    Date newStart = new Date(2025 - 1900, 10, 18, 6, 0);
    model.editEventsStartingOn(Property.START, "test_subject", targetStartDate, newStart);
    model.editSeries(Property.SUBJECT, "test_subject", newStart,
        "edited");
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 6, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 6, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
  }

  @Test (timeout = 500)
  public void testEditEventStartingOnSingleEvent() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date newStartDate = new Date(2025 - 1900, 10, 11, 6, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    model.createEvent("test_subject", startDate, endDate);
    model.editEventsStartingOn(Property.START, "test_subject", startDate,
        newStartDate);
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(1, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("test_subject")
        .addstart(newStartDate)
        .addEnd(endDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventStartingOnInvalidDuplicate() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date targetStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    Date targetEndDate = new Date(2025 - 1900, 10, 18, 8, 0);
    Date newStart = new Date(2025 - 1900, 10, 18, 6, 0);
    model.createEvent("test_subject", newStart, targetEndDate);
    model.editEventsStartingOn(Property.START, "test_subject", targetStartDate, newStart);

  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventStartingOnInvalidMultiDaySeries() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date newStart = new Date(2025 - 1900, 10, 10, 6, 0);
    model.editEventsStartingOn(Property.START, "test_subject", startDate, newStart);

  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventStartingOnInvalidCalendarNameRef() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date newStart = new Date(2025 - 1900, 10, 10, 6, 0);
    model.editEventsStartingOn(Property.START, "test_subject", startDate,
        newStart, "test2");

  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventStartingOnInvalidNoEvent() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date newStart = new Date(2025 - 1900, 10, 10, 6, 0);
    model.editEventsStartingOn(Property.START, "test_subject", startDate,
        newStart);

  }

  @Test (timeout = 500)
  public void testEditEventSeries() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date targetStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    model.editSeries(Property.SUBJECT, "test_subject", targetStartDate,
        "edited");
    model.editSeries(Property.SUBJECT, "edited", targetStartDate,
        "edited2");
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited2")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited2")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited2")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
  }

  @Test (timeout = 500)
  public void testEditEventSeriesUsingCalendarNameRef() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.createCalendar("test2", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays,
        3, "test2");
    Date targetStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    model.editSeries(Property.SUBJECT, "test_subject", targetStartDate,
        "edited", "test2");
    model.editSeries(Property.SUBJECT, "edited", targetStartDate,
        "edited2", "test2");
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(0, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    model.useCalendar("test2");
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited2")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited2")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited2")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
  }

  @Test (timeout = 500)
  public void testEditEventSeriesMakesNewSeries() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date targetStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    Date newStart = new Date(2025 - 1900, 10, 18, 6, 0);
    model.editSeries(Property.START, "test_subject", targetStartDate, newStart);
    model.editSeries(Property.SUBJECT, "test_subject", newStart,
        "edited");
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 6, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 6, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 6, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 8, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("edited")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
  }

  @Test (timeout = 500)
  public void testEditEventSeriesSingleEvent() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    model.createEvent("test_subject", startDate, endDate);
    model.editSeries(Property.SUBJECT, "test_subject", startDate,
        "edited");
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(1, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Event expectedEvent = new SingleEvent.SingleEventBuilder()
        .addSubject("edited")
        .addstart(startDate)
        .addEnd(endDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventSeriesInvalidDuplicate() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date targetStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    Date targetEndDate = new Date(2025 - 1900, 10, 18, 8, 0);
    Date newStart = new Date(2025 - 1900, 10, 18, 6, 0);
    model.createEvent("test_subject", newStart, targetEndDate);
    model.editSeries(Property.START, "test_subject", targetStartDate, newStart);

  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventSeriesInvalidMultiDaySeries() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date newStart = new Date(2025 - 1900, 10, 10, 6, 0);
    model.editSeries(Property.START, "test_subject", startDate, newStart);

  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventSeriesInvalidCalendarNameRef() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date newStart = new Date(2025 - 1900, 10, 10, 6, 0);
    model.editSeries(Property.START, "test_subject", startDate,
        newStart, "test2");

  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventSeriesInvalidNoEvent() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date newStart = new Date(2025 - 1900, 10, 10, 6, 0);
    model.editSeries(Property.START, "test_subject", startDate,
        newStart);

  }

  @Test (timeout = 500)
  public void testGetEventsOnDateNone() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);

    assertNull(model.getEventsOnDate(startDate));

  }

  @Test (timeout = 500)
  public void testGetEventsOnDateSome() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate1 = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate1 = new Date(2025 - 1900, 10, 11, 1, 0);
    model.createEvent("test1", startDate1, endDate1);
    Date startDate2 = new Date(2025 - 1900, 10, 10, 0, 0);
    Date endDate2 = new Date(2025 - 1900, 10, 12, 0, 0);
    model.createEvent("test2", startDate2, endDate2);
    Event expected1 = new SingleEvent.SingleEventBuilder()
        .addstart(startDate1)
        .addEnd(endDate1)
        .addSubject("test1")
        .build();
    Event expected2 = new SingleEvent.SingleEventBuilder()
        .addstart(startDate2)
        .addEnd(endDate2)
        .addSubject("test2")
        .build();

    assertTrue(checkEventPresent(expected1, model.getEventsOnDate(startDate1)));
    assertTrue(checkEventPresent(expected2, model.getEventsOnDate(startDate1)));
  }

  @Test (timeout = 500)
  public void testGetEventsOnDateWithCalNameRef() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.createCalendar("test2", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate1 = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate1 = new Date(2025 - 1900, 10, 11, 1, 0);
    Date startDate2 = new Date(2025 - 1900, 10, 10, 0, 0);
    Date endDate2 = new Date(2025 - 1900, 10, 12, 0, 0);
    model.createEvent("test2", startDate2, endDate2, "test2");
    model.createEvent("test1", startDate1, endDate1, "test2");
    Event expected1 = new SingleEvent.SingleEventBuilder()
        .addstart(startDate1)
        .addEnd(endDate1)
        .addSubject("test1")
        .build();
    Event expected2 = new SingleEvent.SingleEventBuilder()
        .addstart(startDate2)
        .addEnd(endDate2)
        .addSubject("test2")
        .build();

    assertTrue(checkEventPresent(expected1, model.getEventsOnDate(startDate1, "test2")));
    assertTrue(checkEventPresent(expected2, model.getEventsOnDate(startDate1, "test2")));
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testGetEventsOnDateInvalidCalNameRefNoneExist() {
    Model model = new ModelImpl();

    Date startDate = new Date(2025 - 1900, 10, 10, 0, 0);
    model.getEventsOnDate(startDate, "test2");
  }

  @Test (timeout = 500)
  public void testEventAt() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 1, 0);
    model.createEvent("test1", startDate, endDate);

    assertTrue(model.eventAt(startDate));
  }

  @Test (timeout = 500)
  public void testEventAtFalse() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);

    assertFalse(model.eventAt(startDate));
  }

  @Test (timeout = 500)
  public void testEventAtWithCalNameRef() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 1, 0);
    model.createEvent("test1", startDate, endDate, "test");

    assertTrue(model.eventAt(startDate, "test"));
  }

  @Test (timeout = 500)
  public void testEventAtInvalidCalNameRef() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 1, 0);
    model.createEvent("test1", startDate, endDate, "test");

    assertTrue(model.eventAt(startDate, "test"));
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringEventInvalidNoActiveCal() {
    Model model = new ModelImpl();

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 1, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("TEST", startDate, endDate, weekdays, 1);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateEventUntilInvalidNoActiveCal() {
    Model model = new ModelImpl();

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 1, 0);
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createEventUntil("TEST", startDate, endDate, weekdays, until);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateAllDayEventInvalidNoActiveCal() {
    Model model = new ModelImpl();

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    model.createAllDayEvent("TEST", startDate);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateAllDayEventSeriesInvalidNoActiveCal() {
    Model model = new ModelImpl();

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventSeries("TEST", startDate, weekdays, 1);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateAllDayEventUntilInvalidNoActiveCal() {
    Model model = new ModelImpl();

    Date startDate = new Date(2025 - 1900, 10, 11, 0, 0);
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventUntil("TEST", startDate, weekdays, until);
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditReoccurringEventStartInvalidDatatype() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventUntil("test", startDate, weekdays, until, "test");
    model.editEventsStartingOn(Property.START, "test", startDate,
        "test", "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditReoccurringEventEndInvalidDatatype() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventUntil("test", startDate, weekdays, until, "test");
    model.editEventsStartingOn(Property.END, "test", startDate,
        "test", "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditReoccurringEventSubjectInvalidDatatype() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventUntil("test", startDate, weekdays, until, "test");
    model.editEventsStartingOn(Property.SUBJECT, "test", startDate,
        1, "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditReoccurringEventDescriptionInvalidDatatype() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventUntil("test", startDate, weekdays, until, "test");
    model.editEventsStartingOn(Property.DESCRIPTION, "test", startDate,
        1, "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditReoccurringEventLocationInvalidDatatype() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventUntil("test", startDate, weekdays, until, "test");
    model.editEventsStartingOn(Property.LOCATION, "test", startDate,
        1, "test");
  }


  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditReoccurringEventStatusInvalidDatatype() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date until = new Date(2025 - 1900, 10, 11, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventUntil("test", startDate, weekdays, until, "test");
    model.editEventsStartingOn(Property.STATUS, "test", startDate,
        1, "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditReoccurringEventEndInvalidMultiDay() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date until = new Date(2025 - 1900, 10, 12, 0, 0);
    int[] weekdays = {2};
    model.createAllDayEventUntil("test", startDate, weekdays, until, "test");
    model.editEventsStartingOn(Property.END, "test", startDate,
        until, "test");
  }

  @Test (timeout = 500)
  public void testEditSeriesEndTime() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));
    model.useCalendar("test");

    Date startDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);
    int[] weekdays = {2};
    model.createReoccurringEvent("test_subject", startDate, endDate, weekdays, 3);
    Date targetStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    Date newEndDate = new Date(2025 - 1900, 10, 18, 9, 0);
    model.editEventsStartingOn(Property.END, "test_subject", targetStartDate,
        newEndDate);
    Date bigRangeStart = new Date(2024 - 1900, 0, 0, 0, 0);
    Date bigRangeEnd = new Date(2026 - 1900, 11, 31, 24, 59);
    assertEquals(3, model.getEventsInRange(bigRangeStart, bigRangeEnd).size());
    Date expectedStartDate = new Date(2025 - 1900, 10, 11, 7, 0);
    Date expectedEndDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Event expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent, model.getEventsInRange(startDate, endDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 18, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 18, 9, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
    expectedStartDate = new Date(2025 - 1900, 10, 25, 7, 0);
    expectedEndDate = new Date(2025 - 1900, 10, 25, 9, 0);
    expectedEvent = new ReoccurringEvent.ReoccurringEventBuilder()
        .addSubject("test_subject")
        .addstart(expectedStartDate)
        .addEnd(expectedEndDate)
        .build();
    assertTrue(checkEventPresent(expectedEvent,
        model.getEventsInRange(expectedStartDate, expectedEndDate)));
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventStartInvalidDatatype() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    model.createAllDayEvent("test", startDate, "test");
    model.editEventsStartingOn(Property.START, "test", startDate,
        "test", "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventEndInvalidDatatype() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    model.createAllDayEvent("test", startDate, "test");
    model.editEventsStartingOn(Property.END, "test", startDate,
        "test", "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventSubjectInvalidDatatype() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    model.createAllDayEvent("test", startDate, "test");
    model.editEventsStartingOn(Property.SUBJECT, "test", startDate,
        1, "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventDescriptionInvalidDatatype() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    model.createAllDayEvent("test", startDate, "test");
    model.editEventsStartingOn(Property.DESCRIPTION, "test", startDate,
        1, "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventLocationInvalidDatatype() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    model.createAllDayEvent("test", startDate, "test");
    model.editEventsStartingOn(Property.LOCATION, "test", startDate,
        1, "test");
  }


  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testEditEventStatusInvalidDatatype() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    model.createAllDayEvent("test", startDate, "test");
    model.editEventsStartingOn(Property.STATUS, "test", startDate,
        1, "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringEventInvalidMultipleDays() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 12, 8, 0);

    int[] weekdays = {2};
    model.createReoccurringEvent("test", startDate, endDate, weekdays,
        3, "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringEventInvalidMultipleMonths() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 11, 11, 8, 0);

    int[] weekdays = {2};
    model.createReoccurringEvent("test", startDate, endDate, weekdays,
        3, "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringEventInvalidMultipleYears() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2024 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 8, 0);

    int[] weekdays = {2};
    model.createReoccurringEvent("test", startDate, endDate, weekdays,
        3, "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringEventInvalidStartBeforeEnd() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 10, 8, 0);

    int[] weekdays = {2};
    model.createReoccurringEvent("test", startDate, endDate, weekdays,
        3, "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringEventInvalidNullStart() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 9, 0);

    int[] weekdays = {2};
    model.createReoccurringEvent("test", null, endDate, weekdays,
        3, "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringEventInvalidNullSubject() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 9, 0);

    int[] weekdays = {2};
    model.createReoccurringEvent(null, startDate, endDate, weekdays,
        3, "test");
  }

  @Test (timeout = 100,  expected = IllegalArgumentException.class)
  public void testCreateReoccurringEventInvalidNullEnd() {
    Model model = new ModelImpl();
    model.createCalendar("test", TimeZone.getTimeZone("America/New_York"));

    Date startDate = new Date(2025 - 1900, 10, 11, 8, 0);
    Date endDate = new Date(2025 - 1900, 10, 11, 9, 0);

    int[] weekdays = {2};
    model.createReoccurringEvent("test", startDate, null, weekdays,
        3, "test");
  }





}
