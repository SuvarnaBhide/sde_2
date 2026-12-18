import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

/*
 * Calendar - Low Level Design (Java 17+)
 *
 * Requirements covered
 *  - Create / update / cancel events, with attendees and RSVP
 *  - Recurring events (daily / weekly / monthly) without storing every occurrence
 *  - Conflict detection per user, hard booking constraint for meeting rooms
 *  - Reminders and notifications
 *  - Thread safety on shared resources (rooms, calendars)
 *
 * Patterns: Builder (Event), Strategy (RecurrenceRule), Observer (NotificationListener),
 *           Facade (CalendarService).
 */

// ---------------------------------------------------------------- value types

enum RsvpStatus { PENDING, ACCEPTED, DECLINED, TENTATIVE }

enum NotificationType { INVITED, UPDATED, CANCELLED, RSVP_CHANGED, REMINDER }

/** Half-open interval [start, end). Back-to-back meetings do not overlap. */
record TimeSlot(Instant start, Instant end) {
    TimeSlot {
        if (!end.isAfter(start)) throw new IllegalArgumentException("end must be after start");
    }
    boolean overlaps(TimeSlot o) { return start.isBefore(o.end) && o.start.isBefore(end); }
}

record User(String id, String name, String email) {}

record Room(String id, String name, int capacity) {}

/** One concrete instance of an event (a single event has exactly one; a series has many). */
record Occurrence(Event event, TimeSlot slot) {}

record ReminderDue(User user, Occurrence occurrence, Instant remindAt) {}

// ------------------------------------------------------------ recurrence (Strategy)

/** Decides whether the series occurs on a given local date. Time of day comes from the Event. */
interface RecurrenceRule {
    boolean occursOn(LocalDate seriesStart, LocalDate day);
    Optional<LocalDate> until();

    static RecurrenceRule none() { return new NoRecurrence(); }
}

record NoRecurrence() implements RecurrenceRule {
    public boolean occursOn(LocalDate s, LocalDate d) { return s.equals(d); }
    public Optional<LocalDate> until() { return Optional.empty(); } // window bounds the scan; occursOn matches only the start date
}

record DailyRecurrence(int interval, LocalDate untilDate) implements RecurrenceRule {
    public boolean occursOn(LocalDate s, LocalDate d) {
        long days = java.time.temporal.ChronoUnit.DAYS.between(s, d);
        return days >= 0 && days % interval == 0;
    }
    public Optional<LocalDate> until() { return Optional.ofNullable(untilDate); }
}

record WeeklyRecurrence(int interval, Set<DayOfWeek> days, LocalDate untilDate) implements RecurrenceRule {
    public boolean occursOn(LocalDate s, LocalDate d) {
        if (d.isBefore(s) || !days.contains(d.getDayOfWeek())) return false;
        long weeks = java.time.temporal.ChronoUnit.WEEKS.between(
                s.with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)),
                d.with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
        return weeks % interval == 0;
    }
    public Optional<LocalDate> until() { return Optional.ofNullable(untilDate); }
}

/** Same day-of-month as the series start; months that lack that day are skipped. */
record MonthlyRecurrence(LocalDate untilDate) implements RecurrenceRule {
    public boolean occursOn(LocalDate s, LocalDate d) {
        return !d.isBefore(s) && d.getDayOfMonth() == s.getDayOfMonth();
    }
    public Optional<LocalDate> until() { return Optional.ofNullable(untilDate); }
}

// ----------------------------------------------------------------------- Event

class Event {
    private final String id;
    private volatile String title;
    private final User organizer;
    private final ZonedDateTime start;          // zone-aware so recurring events survive DST
    private final Duration duration;
    private final RecurrenceRule rule;
    private final Room room;                    // nullable
    private final Map<User, RsvpStatus> attendees = new ConcurrentHashMap<>();
    private final List<Duration> reminders;     // "before start" offsets, e.g. 10 min
    private volatile boolean cancelled;

    private Event(Builder b) {
        this.id = UUID.randomUUID().toString();
        this.title = b.title;
        this.organizer = b.organizer;
        this.start = b.start;
        this.duration = b.duration;
        this.rule = b.rule;
        this.room = b.room;
        this.reminders = List.copyOf(b.reminders);
        attendees.put(organizer, RsvpStatus.ACCEPTED);
        for (User u : b.invitees) attendees.putIfAbsent(u, RsvpStatus.PENDING);
    }

    /** Expands the (possibly infinite) series lazily, only inside the requested window. */
    List<Occurrence> occurrencesIn(TimeSlot window) {
        if (cancelled) return List.of();
        ZoneId zone = start.getZone();
        LocalDate seriesStart = start.toLocalDate();
        LocalDate from = window.start().atZone(zone).toLocalDate().minusDays(1); // overnight events
        LocalDate to = window.end().atZone(zone).toLocalDate();
        if (from.isBefore(seriesStart)) from = seriesStart;
        LocalDate until = rule.until().orElse(to);
        if (until.isBefore(to)) to = until;

        List<Occurrence> out = new ArrayList<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            if (!rule.occursOn(seriesStart, d)) continue;
            Instant s = ZonedDateTime.of(d, start.toLocalTime(), zone).toInstant();
            TimeSlot slot = new TimeSlot(s, s.plus(duration));
            if (slot.overlaps(window)) out.add(new Occurrence(this, slot));
        }
        return out;
    }

    void rsvp(User u, RsvpStatus s) {
        if (attendees.replace(u, s) == null) throw new IllegalArgumentException("not invited: " + u.name());
    }
    void cancel() { cancelled = true; }
    void rename(String t) { this.title = t; }

    String id() { return id; }
    String title() { return title; }
    User organizer() { return organizer; }
    Room room() { return room; }
    List<Duration> reminders() { return reminders; }
    boolean isCancelled() { return cancelled; }
    Map<User, RsvpStatus> attendees() { return Collections.unmodifiableMap(attendees); }

    static Builder builder(String title, User organizer, ZonedDateTime start, Duration duration) {
        return new Builder(title, organizer, start, duration);
    }

    static final class Builder {
        private final String title; private final User organizer;
        private final ZonedDateTime start; private final Duration duration;
        private RecurrenceRule rule = RecurrenceRule.none();
        private Room room;
        private final Set<User> invitees = new LinkedHashSet<>();
        private final List<Duration> reminders = new ArrayList<>();

        private Builder(String t, User o, ZonedDateTime s, Duration d) {
            if (d.isZero() || d.isNegative()) throw new IllegalArgumentException("duration must be positive");
            title = Objects.requireNonNull(t); organizer = Objects.requireNonNull(o);
            start = Objects.requireNonNull(s); duration = d;
        }
        Builder recurrence(RecurrenceRule r) { this.rule = r; return this; }
        Builder room(Room r) { this.room = r; return this; }
        Builder invite(User... us) { invitees.addAll(Arrays.asList(us)); return this; }
        Builder reminder(Duration before) { reminders.add(before); return this; }
        Event build() { return new Event(this); }
    }
}

// -------------------------------------------------------------------- Calendar

/** A user's calendar. Holds events they organize or were invited to. */
class Calendar {
    private final User owner;
    private final Map<String, Event> events = new ConcurrentHashMap<>();

    Calendar(User owner) { this.owner = owner; }

    void add(Event e) { events.put(e.id(), e); }
    void remove(String eventId) { events.remove(eventId); }

    /** Declined events are hidden from the owner's view and never conflict. */
    List<Occurrence> occurrencesIn(TimeSlot window) {
        return events.values().stream()
                .filter(e -> e.attendees().get(owner) != RsvpStatus.DECLINED)
                .flatMap(e -> e.occurrencesIn(window).stream())
                .sorted(Comparator.comparing(o -> o.slot().start()))
                .collect(Collectors.toList());
    }

    User owner() { return owner; }
}

// ----------------------------------------------------------- Observer: notifications

interface NotificationListener {
    void notify(NotificationType type, Event event, User recipient);
}

class ConsoleNotifier implements NotificationListener {
    public void notify(NotificationType type, Event e, User to) {
        System.out.printf("  [notify] %-12s -> %-6s : %s%n", type, to.name(), e.title());
    }
}

// ----------------------------------------------------------------- Room booking

/**
 * Rooms are the one shared resource with a hard constraint, so check-and-book must be atomic.
 * A lock per room keeps unrelated rooms from blocking each other.
 */
class RoomBookingService {
    private final Map<String, List<Event>> bookings = new ConcurrentHashMap<>();
    private final Map<String, ReentrantLock> locks = new ConcurrentHashMap<>();
    private static final Duration HORIZON = Duration.ofDays(365); // how far ahead a series is checked

    void book(Event e) {
        Room room = e.room();
        if (room == null) return;
        ReentrantLock lock = locks.computeIfAbsent(room.id(), k -> new ReentrantLock());
        lock.lock();
        try {
            List<Event> existing = bookings.computeIfAbsent(room.id(), k -> new CopyOnWriteArrayList<>());
            Instant now = Instant.now();
            TimeSlot horizon = new TimeSlot(now.minus(Duration.ofDays(1)), now.plus(HORIZON));
            List<Occurrence> mine = e.occurrencesIn(horizon);
            for (Event other : existing) {
                for (Occurrence o : other.occurrencesIn(horizon)) {
                    for (Occurrence m : mine) {
                        if (o.slot().overlaps(m.slot()))
                            throw new IllegalStateException(room.name() + " already booked by '" + other.title() + "'");
                    }
                }
            }
            existing.add(e);
        } finally {
            lock.unlock();
        }
    }

    void release(Event e) {
        if (e.room() != null) bookings.getOrDefault(e.room().id(), new CopyOnWriteArrayList<>()).remove(e);
    }
}

// ------------------------------------------------------------------- Reminders

/**
 * Poll-based: a scheduler thread calls dueBetween(lastTick, now) every minute.
 * Pull-based design is restart-safe and easy to test; at scale you would shard by user
 * or use a delay queue / timing wheel.
 */
class ReminderService {
    private final CalendarService svc;
    ReminderService(CalendarService svc) { this.svc = svc; }

    List<ReminderDue> dueBetween(Instant from, Instant to) {
        List<ReminderDue> due = new ArrayList<>();
        Instant lookAheadEnd = to.plus(Duration.ofDays(1)); // covers reminders set up to 1 day before
        for (Calendar cal : svc.allCalendars()) {
            for (Occurrence o : cal.occurrencesIn(new TimeSlot(from, lookAheadEnd))) {
                RsvpStatus st = o.event().attendees().get(cal.owner());
                if (st == RsvpStatus.DECLINED) continue;
                for (Duration before : o.event().reminders()) {
                    Instant at = o.slot().start().minus(before);
                    if (!at.isBefore(from) && at.isBefore(to)) due.add(new ReminderDue(cal.owner(), o, at));
                }
            }
        }
        due.sort(Comparator.comparing(ReminderDue::remindAt));
        return due;
    }
}

// ------------------------------------------------------------ Facade: the API

class CalendarService {
    private final Map<String, Calendar> calendars = new ConcurrentHashMap<>();
    private final Map<String, Event> eventsById = new ConcurrentHashMap<>();
    private final RoomBookingService rooms = new RoomBookingService();
    private final List<NotificationListener> listeners = new CopyOnWriteArrayList<>();

    void addListener(NotificationListener l) { listeners.add(l); }
    Collection<Calendar> allCalendars() { return calendars.values(); }

    Calendar calendarOf(User u) { return calendars.computeIfAbsent(u.id(), k -> new Calendar(u)); }

    Event createEvent(Event e) {
        rooms.book(e);                                   // throws if the room is taken
        eventsById.put(e.id(), e);
        for (User u : e.attendees().keySet()) {
            calendarOf(u).add(e);
            if (!u.equals(e.organizer())) fire(NotificationType.INVITED, e, u);
        }
        return e;
    }

    void respond(String eventId, User user, RsvpStatus status) {
        Event e = get(eventId);
        e.rsvp(user, status);
        fire(NotificationType.RSVP_CHANGED, e, e.organizer());
    }

    void rename(String eventId, String title) {
        Event e = get(eventId);
        e.rename(title);
        e.attendees().keySet().forEach(u -> fire(NotificationType.UPDATED, e, u));
    }

    void cancel(String eventId, User by) {
        Event e = get(eventId);
        if (!e.organizer().equals(by)) throw new SecurityException("only the organizer can cancel");
        e.cancel();
        rooms.release(e);
        e.attendees().keySet().forEach(u -> { calendarOf(u).remove(eventId); fire(NotificationType.CANCELLED, e, u); });
        eventsById.remove(eventId);
    }

    List<Occurrence> view(User u, TimeSlot window) { return calendarOf(u).occurrencesIn(window); }

    /** Soft check for the UI: existing occurrences of this user that overlap the proposed slot. */
    List<Occurrence> findConflicts(User u, TimeSlot proposed) { return view(u, proposed); }

    /** Free/busy lookup: first start time where everyone is free for `length`. Simple linear scan. */
    Optional<Instant> findCommonFreeSlot(List<User> users, Instant from, Instant to, Duration length) {
        List<TimeSlot> busy = users.stream()
                .flatMap(u -> view(u, new TimeSlot(from, to)).stream())
                .map(Occurrence::slot)
                .sorted(Comparator.comparing(TimeSlot::start))
                .toList();
        Instant cursor = from;
        for (TimeSlot b : busy) {
            if (b.start().isAfter(cursor) && !b.start().isBefore(cursor.plus(length))) return Optional.of(cursor);
            if (b.end().isAfter(cursor)) cursor = b.end();
        }
        return cursor.plus(length).isAfter(to) ? Optional.empty() : Optional.of(cursor);
    }

    private Event get(String id) {
        Event e = eventsById.get(id);
        if (e == null) throw new NoSuchElementException("event " + id);
        return e;
    }

    private void fire(NotificationType t, Event e, User u) { listeners.forEach(l -> l.notify(t, e, u)); }
}

// ------------------------------------------------------------------------ demo

public class CalendarApp {
    public static void main(String[] args) {
        ZoneId ist = ZoneId.of("Asia/Kolkata");
        User suvi = new User("u1", "Suvi", "suvi@x.com");
        User asha = new User("u2", "Asha", "asha@x.com");
        User ravi = new User("u3", "Ravi", "ravi@x.com");
        Room r1 = new Room("r1", "Everest", 8);

        CalendarService svc = new CalendarService();
        svc.addListener(new ConsoleNotifier());

        ZonedDateTime monday10 = ZonedDateTime.of(LocalDate.now(ist).with(
                java.time.temporal.TemporalAdjusters.next(DayOfWeek.MONDAY)), LocalTime.of(10, 0), ist);

        System.out.println("1) Weekly standup (Mon/Wed/Fri, 15 min) in Everest");
        Event standup = svc.createEvent(Event.builder("Standup", suvi, monday10, Duration.ofMinutes(15))
                .recurrence(new WeeklyRecurrence(1, EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY), null))
                .room(r1).invite(asha, ravi).reminder(Duration.ofMinutes(10)).build());

        System.out.println("\n2) Room conflict: another team books Everest at the same time");
        try {
            svc.createEvent(Event.builder("Design review", ravi, monday10.plusMinutes(5), Duration.ofHours(1))
                    .room(r1).build());
        } catch (IllegalStateException ex) {
            System.out.println("  rejected: " + ex.getMessage());
        }

        System.out.println("\n3) Back-to-back is NOT a conflict (half-open intervals)");
        svc.createEvent(Event.builder("1:1", ravi, monday10.plusMinutes(15), Duration.ofMinutes(30)).room(r1).build());
        System.out.println("  booked 10:15-10:45 in Everest");

        System.out.println("\n4) Asha declines the standup; it disappears from her view, still on Suvi's");
        svc.respond(standup.id(), asha, RsvpStatus.DECLINED);
        TimeSlot twoWeeks = new TimeSlot(monday10.toInstant().minusSeconds(60), monday10.plusDays(14).toInstant());
        System.out.println("  Suvi sees " + svc.view(suvi, twoWeeks).size() + " occurrences, Asha sees "
                + svc.view(asha, twoWeeks).size());

        System.out.println("\n5) Soft conflict check for Ravi proposing 10:00-10:30");
        var c = svc.findConflicts(ravi, new TimeSlot(monday10.toInstant(), monday10.plusMinutes(30).toInstant()));
        c.forEach(o -> System.out.println("  conflicts with: " + o.event().title()));

        System.out.println("\n6) Reminders due in the 10 min before first standup");
        new ReminderService(svc).dueBetween(monday10.minusMinutes(11).toInstant(), monday10.toInstant())
                .forEach(r -> System.out.println("  remind " + r.user().name() + " about " + r.occurrence().event().title()));

        System.out.println("\n7) Common free slot for Suvi + Ravi on that Monday, 30 min, from 10:00");
        svc.findCommonFreeSlot(List.of(suvi, ravi), monday10.toInstant(), monday10.plusHours(4).toInstant(), Duration.ofMinutes(30))
                .ifPresent(t -> System.out.println("  first free: " + t.atZone(ist).toLocalTime()));

        System.out.println("\n8) Only organizer can cancel");
        try { svc.cancel(standup.id(), ravi); } catch (SecurityException ex) { System.out.println("  rejected: " + ex.getMessage()); }
        svc.cancel(standup.id(), suvi);
    }
}