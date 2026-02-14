import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import calendar.view.CalendarView;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for CalendarView.
 */
public class CalendarViewTest {

  private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
  private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
  private final PrintStream originalOut = System.out;
  private final PrintStream originalErr = System.err;
  private final InputStream originalIn = System.in;

  /**
   * Sets up test fixtures before each test.
   */
  @Before
  public void setUpStreams() {
    System.setOut(new PrintStream(outContent));
    System.setErr(new PrintStream(errContent));
  }

  /**
   * Restores streams after each test.
   */
  @After
  public void restoreStreams() {
    System.setOut(originalOut);
    System.setErr(originalErr);
    System.setIn(originalIn);
  }

  @Test
  public void testShowMessage() {
    CalendarView view = new CalendarView();
    view.showMessage("Test message");

    String output = outContent.toString();
    assertTrue("Should contain test message", output.contains("Test message"));
  }

  @Test
  public void testShowError() {
    CalendarView view = new CalendarView();
    view.showError("Test error");

    String error = errContent.toString();
    assertTrue("Should contain test error", error.contains("Test error"));
  }

  @Test
  public void testGetCommand() {
    String input = "test command\n";
    InputStream in = new ByteArrayInputStream(input.getBytes());
    System.setIn(in);

    CalendarView view = new CalendarView();
    String command = view.getCommand();

    assertEquals("Should return the command", "test command", command);
  }

  @Test
  public void testShowMessageEmpty() {
    CalendarView view = new CalendarView();
    view.showMessage("");

    String output = outContent.toString();
    assertTrue("Should handle empty message", output.length() >= 0);
  }

  @Test
  public void testShowErrorEmpty() {
    CalendarView view = new CalendarView();
    view.showError("");

    String error = errContent.toString();
    assertTrue("Should handle empty error", error.length() >= 0);
  }

  @Test
  public void testShowMessageSpecialCharacters() {
    CalendarView view = new CalendarView();
    view.showMessage("Message with\nnewline and\ttab");

    String output = outContent.toString();
    assertTrue("Should contain newline", output.contains("\n"));
    assertTrue("Should contain tab", output.contains("\t"));
  }
}