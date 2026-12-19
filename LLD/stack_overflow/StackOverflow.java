import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

/**
 * Stack Overflow - Low Level Design (in-memory).
 * Run:  java StackOverflow.java
 *
 * Patterns: Inheritance (Post), Strategy (search), Observer (reputation), Facade.
 */
public class StackOverflow {

    // ------------------------------------------------------------------ demo
    public static void main(String[] args) throws Exception {
        StackOverflowFacade so = new StackOverflowFacade();

        User alice = so.registerUser("alice");
        User bob = so.registerUser("bob");
        User carol = so.registerUser("carol");

        // Flow 1: post a question
        Question q = so.postQuestion(alice, "How does HashMap work?",
                "Explain put() internals", Set.of("java", "collections"));

        // Flow 2: post answers
        Answer a1 = so.postAnswer(bob, q, "It uses hashCode() and equals() on buckets.");
        Answer a2 = so.postAnswer(carol, q, "Buckets treeify at 8 nodes in Java 8+.");

        // Flow 3: voting
        so.vote(carol, a1, VoteType.UP);                       // bob +10
        check(bob.getReputation() == 10, "bob should have 10 after upvote");
        so.vote(carol, a1, VoteType.DOWN);                     // flip: undo +10, apply -2, carol -1
        check(bob.getReputation() == -2, "bob should have -2 after flip to downvote");
        check(carol.getReputation() == -1, "carol pays 1 for downvote");
        check(a1.getVoteCount() == -1, "vote count -1 after flip");
        so.vote(carol, a1, VoteType.DOWN);                     // same vote again = retract
        check(a1.getVoteCount() == 0 && bob.getReputation() == 0 && carol.getReputation() == 0,
                "retract restores everything");

        expectFailure(() -> so.vote(bob, a1, VoteType.UP), "self vote");

        // Flow 4: accept
        so.vote(alice, a1, VoteType.UP);                       // bob +10
        so.acceptAnswer(alice, a1);                            // bob +15
        check(bob.getReputation() == 25, "bob 10 + 15");
        so.acceptAnswer(alice, a2);                            // a1 loses 15, a2 gains 15
        check(bob.getReputation() == 10 && carol.getReputation() == 15, "accept moved");
        expectFailure(() -> so.acceptAnswer(bob, a1), "non-owner accept");

        // Flow 5: search (Strategy + Composite)
        List<Question> byTag = so.search(new TagSearchStrategy("java"));
        check(byTag.size() == 1, "tag search");
        List<Question> combo = so.search(new CompositeSearchStrategy(
                new KeywordSearchStrategy("hashmap"), new UserSearchStrategy("alice")));
        check(combo.size() == 1, "composite search");
        check(so.search(new TagSearchStrategy("python")).isEmpty(), "no python questions");

        // Concurrency: 1000 users upvote the same answer at once
        Answer hot = so.postAnswer(bob, q, "hot answer");
        int before = bob.getReputation();
        int n = 1000;
        List<User> voters = new ArrayList<>();
        for (int i = 0; i < n; i++) voters.add(so.registerUser("voter" + i));
        ExecutorService pool = Executors.newFixedThreadPool(16);
        CountDownLatch done = new CountDownLatch(n);
        for (User v : voters) {
            pool.submit(() -> {
                try { so.vote(v, hot, VoteType.UP); } finally { done.countDown(); }
            });
        }
        done.await();
        check(hot.getVoteCount() == n, "vote count = " + hot.getVoteCount());
        check(bob.getReputation() == before + 10 * n, "reputation consistent under concurrency");

        // Concurrency: same user flipping votes from many threads still ends in a valid state
        Answer flip = so.postAnswer(bob, q, "flip target");
        CountDownLatch done2 = new CountDownLatch(200);
        for (int i = 0; i < 200; i++) {
            final VoteType t = (i % 2 == 0) ? VoteType.UP : VoteType.DOWN;
            pool.submit(() -> {
                try { so.vote(alice, flip, t); } finally { done2.countDown(); }
            });
        }
        done2.await();
        pool.shutdown();
        int c = flip.getVoteCount();
        check(c >= -1 && c <= 1, "single voter can only contribute -1, 0 or +1, got " + c);

        System.out.println("All checks passed.");
    }

    private static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError(msg);
    }

    private static void expectFailure(Runnable r, String what) {
        try { r.run(); } catch (RuntimeException expected) { return; }
        throw new AssertionError("expected failure: " + what);
    }
}

// ====================================================================== enums
enum VoteType { UP, DOWN }

enum PostStatus { ACTIVE, DELETED }

enum ReputationEvent {
    QUESTION_UPVOTED(5),
    ANSWER_UPVOTED(10),
    DOWNVOTE_RECEIVED(-2),
    DOWNVOTE_CAST(-1),
    ANSWER_ACCEPTED(15);

    private final int points;
    ReputationEvent(int points) { this.points = points; }
    int getPoints() { return points; }
}

// ================================================================= interfaces
interface Voteable {
    VoteChange vote(User voter, VoteType type);
    int getVoteCount();
}

interface Commentable {
    void addComment(Comment comment);
    List<Comment> getComments();
}

/** Strategy: each implementation holds its own criterion. */
interface SearchStrategy {
    List<Question> search(Collection<Question> questions);
}

/** Observer. 'reversed' = undo an earlier effect (vote retract / flip, accept change). */
interface EventListener {
    void onEvent(ReputationEvent event, User user, boolean reversed);
}

/** What a vote call changed: previous / current are null when there was no vote. */
record VoteChange(VoteType previous, VoteType current) { }

// ====================================================================== domain
class User {
    private final long id;
    private final String name;
    private final AtomicInteger reputation = new AtomicInteger(0);

    User(long id, String name) { this.id = id; this.name = name; }

    long getId() { return id; }
    String getName() { return name; }
    int getReputation() { return reputation.get(); }
    void updateReputation(int delta) { reputation.addAndGet(delta); }

    @Override public boolean equals(Object o) { return o instanceof User u && u.id == id; }
    @Override public int hashCode() { return Long.hashCode(id); }
}

class Tag {
    private final String name;
    Tag(String name) { this.name = name.toLowerCase(); }
    String getName() { return name; }

    @Override public boolean equals(Object o) { return o instanceof Tag t && t.name.equals(name); }
    @Override public int hashCode() { return name.hashCode(); }
}

class Comment {
    private final long id;
    private final User author;
    private final String body;
    private final Instant createdAt = Instant.now();

    Comment(long id, User author, String body) {
        this.id = id; this.author = author; this.body = body;
    }
    long getId() { return id; }
    User getAuthor() { return author; }
    String getBody() { return body; }
    Instant getCreatedAt() { return createdAt; }
}

abstract class Post implements Voteable, Commentable {
    private final long id;
    private final User author;
    private final Instant createdAt = Instant.now();

    private String body;
    private PostStatus status = PostStatus.ACTIVE;

    private final Map<User, VoteType> votes = new HashMap<>();
    private final List<Comment> comments = new ArrayList<>();
    private int voteCount;

    // One lock per post: votes on different posts never contend.
    private final ReentrantLock lock = new ReentrantLock();

    Post(long id, User author, String body) {
        this.id = id; this.author = author; this.body = body;
    }

    /** Which reputation event an upvote on this kind of post earns. */
    abstract ReputationEvent upvoteEvent();

    @Override
    public VoteChange vote(User voter, VoteType type) {
        if (voter.equals(author)) throw new IllegalArgumentException("Cannot vote on your own post");
        lock.lock();
        try {
            ensureActive();
            VoteType previous = votes.get(voter);
            VoteType current;
            if (previous == type) {            // same vote again -> retract
                votes.remove(voter);
                current = null;
            } else {                           // new vote, or flip
                votes.put(voter, type);
                current = type;
            }
            voteCount += score(current) - score(previous);
            return new VoteChange(previous, current);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int getVoteCount() {
        lock.lock();
        try { return voteCount; } finally { lock.unlock(); }
    }

    @Override
    public void addComment(Comment comment) {
        lock.lock();
        try { ensureActive(); comments.add(comment); } finally { lock.unlock(); }
    }

    @Override
    public List<Comment> getComments() {
        lock.lock();
        try { return List.copyOf(comments); } finally { lock.unlock(); }
    }

    void edit(User requester, String newBody) {
        requireAuthor(requester);
        lock.lock();
        try { ensureActive(); this.body = newBody; } finally { lock.unlock(); }
    }

    /** Soft delete: hidden but kept. */
    void delete(User requester) {
        requireAuthor(requester);
        lock.lock();
        try { status = PostStatus.DELETED; } finally { lock.unlock(); }
    }

    boolean isActive() {
        lock.lock();
        try { return status == PostStatus.ACTIVE; } finally { lock.unlock(); }
    }

    long getId() { return id; }
    User getAuthor() { return author; }
    String getBody() { lock.lock(); try { return body; } finally { lock.unlock(); } }
    Instant getCreatedAt() { return createdAt; }

    protected void requireAuthor(User requester) {
        if (!author.equals(requester)) throw new IllegalStateException("Only the author can do this");
    }

    private void ensureActive() {
        if (status != PostStatus.ACTIVE) throw new IllegalStateException("Post is deleted");
    }

    private static int score(VoteType t) {
        return t == null ? 0 : (t == VoteType.UP ? 1 : -1);
    }
}

class Question extends Post {
    private String title;
    private final Set<Tag> tags;
    private final List<Answer> answers = new CopyOnWriteArrayList<>();
    private Answer acceptedAnswer;

    Question(long id, User author, String title, String body, Set<Tag> tags) {
        super(id, author, body);
        this.title = title;
        this.tags = Set.copyOf(tags);
    }

    @Override ReputationEvent upvoteEvent() { return ReputationEvent.QUESTION_UPVOTED; }

    void addAnswer(Answer answer) {
        if (!isActive()) throw new IllegalStateException("Question is deleted");
        answers.add(answer);
    }

    /**
     * Marks 'answer' as the accepted one. Returns the previously accepted answer (or null).
     * If it returns 'answer' itself, nothing changed (no-op).
     */
    synchronized Answer acceptAnswer(User requester, Answer answer) {
        requireAuthor(requester);
        if (answer.getQuestion() != this) throw new IllegalArgumentException("Answer belongs to another question");
        Answer previous = acceptedAnswer;
        if (previous == answer) return previous;
        if (previous != null) previous.setAccepted(false);
        answer.setAccepted(true);
        acceptedAnswer = answer;
        return previous;
    }

    void editTitle(User requester, String newTitle) {
        requireAuthor(requester);
        this.title = newTitle;
    }

    String getTitle() { return title; }
    Set<Tag> getTags() { return tags; }
    List<Answer> getAnswers() { return List.copyOf(answers); }
    synchronized Answer getAcceptedAnswer() { return acceptedAnswer; }
}

class Answer extends Post {
    private final Question question;
    private volatile boolean accepted;

    Answer(long id, User author, Question question, String body) {
        super(id, author, body);
        this.question = question;
    }

    @Override ReputationEvent upvoteEvent() { return ReputationEvent.ANSWER_UPVOTED; }

    Question getQuestion() { return question; }
    boolean isAccepted() { return accepted; }
    void setAccepted(boolean accepted) { this.accepted = accepted; }
}

// ================================================================= observer
class EventPublisher {
    private final List<EventListener> listeners = new CopyOnWriteArrayList<>();

    void subscribe(EventListener l) { listeners.add(l); }

    void publish(ReputationEvent event, User user, boolean reversed) {
        for (EventListener l : listeners) l.onEvent(event, user, reversed);
    }
}

class ReputationService implements EventListener {
    @Override
    public void onEvent(ReputationEvent event, User user, boolean reversed) {
        int delta = reversed ? -event.getPoints() : event.getPoints();
        user.updateReputation(delta);   // atomic; deltas commute, so ordering doesn't matter
    }
}

// ================================================================== strategies
class KeywordSearchStrategy implements SearchStrategy {
    private final String keyword;
    KeywordSearchStrategy(String keyword) { this.keyword = keyword.toLowerCase(); }

    @Override
    public List<Question> search(Collection<Question> questions) {
        return questions.stream()
                .filter(q -> q.getTitle().toLowerCase().contains(keyword)
                        || q.getBody().toLowerCase().contains(keyword))
                .collect(Collectors.toList());
    }
}

class TagSearchStrategy implements SearchStrategy {
    private final Tag tag;
    TagSearchStrategy(String tagName) { this.tag = new Tag(tagName); }

    @Override
    public List<Question> search(Collection<Question> questions) {
        return questions.stream().filter(q -> q.getTags().contains(tag)).collect(Collectors.toList());
    }
}

class UserSearchStrategy implements SearchStrategy {
    private final String userName;
    UserSearchStrategy(String userName) { this.userName = userName; }

    @Override
    public List<Question> search(Collection<Question> questions) {
        return questions.stream()
                .filter(q -> q.getAuthor().getName().equalsIgnoreCase(userName))
                .collect(Collectors.toList());
    }
}

/** AND of several strategies: each one narrows the previous result. */
class CompositeSearchStrategy implements SearchStrategy {
    private final List<SearchStrategy> strategies;
    CompositeSearchStrategy(SearchStrategy... strategies) { this.strategies = List.of(strategies); }

    @Override
    public List<Question> search(Collection<Question> questions) {
        Collection<Question> result = questions;
        for (SearchStrategy s : strategies) result = s.search(result);
        return new ArrayList<>(result);
    }
}

// =================================================================== services
class QuestionRepository {
    private final Map<Long, Question> store = new ConcurrentHashMap<>();
    void save(Question q) { store.put(q.getId(), q); }
    Collection<Question> findAllActive() {
        return store.values().stream().filter(Post::isActive).collect(Collectors.toList());
    }
}

class QuestionService {
    private final AtomicLong ids;
    private final QuestionRepository repository;

    QuestionService(AtomicLong ids, QuestionRepository repository) {
        this.ids = ids; this.repository = repository;
    }

    Question postQuestion(User author, String title, String body, Set<String> tagNames) {
        if (title == null || title.isBlank() || body == null || body.isBlank())
            throw new IllegalArgumentException("Title and body are required");
        if (tagNames == null || tagNames.isEmpty())
            throw new IllegalArgumentException("At least one tag is required");
        Set<Tag> tags = tagNames.stream().map(Tag::new).collect(Collectors.toSet());
        Question q = new Question(ids.incrementAndGet(), author, title, body, tags);
        repository.save(q);
        return q;
    }
}

class AnswerService {
    private final AtomicLong ids;
    private final EventPublisher publisher;

    AnswerService(AtomicLong ids, EventPublisher publisher) {
        this.ids = ids; this.publisher = publisher;
    }

    Answer postAnswer(User author, Question question, String body) {
        if (body == null || body.isBlank()) throw new IllegalArgumentException("Body is required");
        Answer a = new Answer(ids.incrementAndGet(), author, question, body);
        question.addAnswer(a);
        return a;
    }

    void acceptAnswer(User requester, Answer answer) {
        Question q = answer.getQuestion();
        Answer previous = q.acceptAnswer(requester, answer);   // validates owner + membership
        if (previous == answer) return;                        // already accepted: no-op
        // Accepting your own answer earns no reputation.
        if (previous != null && !previous.getAuthor().equals(requester))
            publisher.publish(ReputationEvent.ANSWER_ACCEPTED, previous.getAuthor(), true);
        if (!answer.getAuthor().equals(requester))
            publisher.publish(ReputationEvent.ANSWER_ACCEPTED, answer.getAuthor(), false);
    }
}

class VoteService {
    private final EventPublisher publisher;
    VoteService(EventPublisher publisher) { this.publisher = publisher; }

    void vote(User voter, Post post, VoteType type) {
        VoteChange change = post.vote(voter, type);    // atomic per post
        applyEffects(change.previous(), post, voter, true);    // undo old vote's effects
        applyEffects(change.current(), post, voter, false);    // apply new vote's effects
    }

    private void applyEffects(VoteType type, Post post, User voter, boolean reversed) {
        if (type == null) return;
        if (type == VoteType.UP) {
            publisher.publish(post.upvoteEvent(), post.getAuthor(), reversed);
        } else {
            publisher.publish(ReputationEvent.DOWNVOTE_RECEIVED, post.getAuthor(), reversed);
            publisher.publish(ReputationEvent.DOWNVOTE_CAST, voter, reversed);
        }
    }
}

class SearchService {
    private final QuestionRepository repository;
    SearchService(QuestionRepository repository) { this.repository = repository; }

    List<Question> search(SearchStrategy strategy) {
        return strategy.search(repository.findAllActive());
    }
}

// ==================================================================== facade
class StackOverflowFacade {
    private final AtomicLong ids = new AtomicLong();
    private final Map<Long, User> users = new ConcurrentHashMap<>();

    private final QuestionRepository repository = new QuestionRepository();
    private final EventPublisher publisher = new EventPublisher();

    private final QuestionService questionService = new QuestionService(ids, repository);
    private final AnswerService answerService = new AnswerService(ids, publisher);
    private final VoteService voteService = new VoteService(publisher);
    private final SearchService searchService = new SearchService(repository);

    StackOverflowFacade() {
        publisher.subscribe(new ReputationService());
    }

    User registerUser(String name) {
        User u = new User(ids.incrementAndGet(), name);
        users.put(u.getId(), u);
        return u;
    }

    Question postQuestion(User author, String title, String body, Set<String> tags) {
        return questionService.postQuestion(author, title, body, tags);
    }

    Answer postAnswer(User author, Question question, String body) {
        return answerService.postAnswer(author, question, body);
    }

    void comment(User author, Post post, String body) {
        post.addComment(new Comment(ids.incrementAndGet(), author, body));
    }

    void vote(User voter, Post post, VoteType type) { voteService.vote(voter, post, type); }

    void acceptAnswer(User requester, Answer answer) { answerService.acceptAnswer(requester, answer); }

    List<Question> search(SearchStrategy strategy) { return searchService.search(strategy); }
}
