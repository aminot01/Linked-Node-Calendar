# Calendar Application USEME

## Building the Application

To build the JAR file, click Gradle -> Build Folder -> jar function

## Running the Application

### Interactive Mode

Run the application in interactive mode to enter commands one at a time:
```bash
java -jar build/libs/calendar.jar --mode interactive
```

### Headless Mode

Run the application with a file containing commands:
```bash
java -jar build/libs/calendar.jar --mode headless path/to/commands.txt
```

Example:
```bash
java -jar build/libs/calendar.jar --mode headless res/commands.txt
```

## Command Reference List

### Calendar Management 

**Create a calendar:**
```
create calendar --name <calendarName> --timezone <timezone>
```
Example:
```
create calendar --name WorkCal --timezone America/New_York
```

**Use/switch to a calendar:**
```
use calendar --name <calendarName>
```
Example:
```
use calendar --name WorkCal
```

**Edit calendar properties:**
```
edit calendar --name <calendarName> --property <propertyName> <newValue>
```
Examples:
```
edit calendar --name WorkCal --property timezone America/Los_Angeles
edit calendar --name WorkCal --property name PersonalCal
```

### Creating Events

**Create a simple event:**
```
create event <eventName> from <dateTime> to <dateTime>
```
Example:
```
create event Team Meeting from 2025-11-15T14:00 to 2025-11-15T15:00
```

**Create a recurring event (with repeat count):**
```
create event <eventName> from <dateTime> to <dateTime> repeats <weekdays> for <count> times
```
Example:
```
create event Daily Planning from 2025-11-13T09:00 to 2025-11-13T09:30 repeats MTWRF for 10 times
```

**Create a recurring event (until date):**
```
create event <eventName> from <dateTime> to <dateTime> repeats <weekdays> until <date>
```
Example:
```
create event Weekly Sync from 2025-11-13T14:00 to 2025-11-13T15:00 repeats MWF until 2025-12-31
```

**Create an all-day event:**
```
create event <eventName> on <date>
```
Example:
```
create event Holiday on 2025-12-25
```

**Create recurring all-day events:**
```
create event <eventName> on <date> repeats <weekdays> for <count> times
create event <eventName> on <date> repeats <weekdays> until <date>
```
Examples:
```
create event Gym Day on 2025-11-13 repeats MWF for 12 times
create event Trash Day on 2025-11-14 repeats R until 2025-12-31
```

### Editing Events

**Edit a single event:**
```
edit event <property> <eventName> from <startDateTime> to <endDateTime> with <newValue>
```
Example:
```
edit event description Team Meeting from 2025-11-15T14:00 to 2025-11-15T15:00 with Q4 Planning
```

**Edit events starting from a date (in series):**
```
edit events <property> <eventName> from <startDateTime> with <newValue>
```
Example:
```
edit events location Daily Standup from 2025-11-20T09:00 with ONLINE
```

**Edit entire series:**
```
edit series <property> <eventName> from <startDateTime> with <newValue>
```
Example:
```
edit series status Weekly Sync from 2025-11-13T14:00 with PRIVATE
```

**Available properties:** `subject`, `description`, `start`, `end`, `location`, `status`

**Location values:** `PHYSICAL`, `ONLINE`

**Status values:** `PRIVATE`, `PUBLIC`

### Copying Events

**Copy a single event:**
```
copy event <eventName> on <dateTime> --target <targetCalendar> to <dateTime>
```
Example:
```
copy event Meeting on 2025-11-15T14:00 --target TeamCal to 2025-12-15T14:00
```

**Copy all events on a specific date:**
```
copy events on <date> --target <targetCalendar> to <date>
```
Example:
```
copy events on 2025-11-15 --target BackupCal to 2025-12-15
```
Note: Times are preserved but converted to the target calendar's timezone.

**Copy events in a date range:**
```
copy events between <date> and <date> --target <targetCalendar> to <date>
```
Example:
```
copy events between 2025-11-01 and 2025-11-30 --target ArchiveCal to 2025-12-01
```
Note: Copies all events that overlap with the specified range. Times are converted to target timezone.

### Querying Events

**Print events on a specific date:**
```
print events on <date>
```
Example:
```
print events on 2025-11-15
```

**Print events in a time range:**
```
print events from <dateTime> to <dateTime>
```
Example:
```
print events from 2025-11-01T00:00 to 2025-11-30T23:59
```

**Check status at a specific time:**
```
show status on <dateTime>
```
Example:
```
show status on 2025-11-15T14:00
```

### Exporting Calendar

**Export to CSV:**
```
export cal <filename>.csv
```

**Export to iCalendar:**
```
export cal <filename>.ical
```

Examples:
```
export cal my_calendar.csv
export cal my_calendar.ical
```

The absolute path of the exported file will be displayed. You can import `.ical` files to Google Calendar.

### Exit

To exit the application:
```
exit
```

## Date and Time Formats

- **Date format:** `yyyy-MM-dd` (e.g., `2025-11-15`)
- **DateTime format:** `yyyy-MM-dd'T'HH:mm` (e.g., `2025-11-15T14:00`)
- **Timezone format:** IANA format (e.g., `America/New_York`, `Europe/London`, `Asia/Tokyo`)

## Weekday Specification

Weekdays can be specified in multiple formats:

- **Single letters:** `M` (Monday), `T` (Tuesday), `W` (Wednesday), `R` (Thursday), `F` (Friday),`S` (Saturday), `U` (Sunday)
- **Consecutive letters:** `MWF` (Monday, Wednesday, Friday)
- **Space-separated:** `M W F`
- **Comma-separated:** `M, W, F`
- **Numbers:** `1 3 5` (where 0=Sunday, 1=Monday, ..., 6=Saturday)

## Example Session
```
create calendar --name Work --timezone America/New_York
create calendar --name Personal --timezone America/Los_Angeles
use calendar --name Work
create event Team Meeting from 2025-11-15T14:00 to 2025-11-15T15:00
create event Daily Standup from 2025-11-13T09:00 to 2025-11-13T09:30 repeats MTWRF until 2025-12-31
edit event description Team Meeting from 2025-11-15T14:00 to 2025-11-15T15:00 with Q4 Planning Session
print events on 2025-11-15
copy events on 2025-11-15 --target Personal to 2025-12-15
use calendar --name Personal
print events on 2025-12-15
export cal work_calendar.ical
exit
```

## Timezone Conversion

When copying events between calendars with different timezones, times are automatically converted to preserve the same moment in time:

- Event at 2:00 PM EST copied to PST calendar → becomes 11:00 AM PST
- The absolute time is the same, only the representation changes
