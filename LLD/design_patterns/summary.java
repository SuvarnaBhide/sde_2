## Strategy
```java
// ============
// Strategy interface
// ============
public interface PremiumCalculationStrategy {
    double calculatePremium(double baseAmount, int riskFactor);
}

// ============
// Concrete strategies
// ============

// Health insurance premium strategy
public class HealthPremiumStrategy implements PremiumCalculationStrategy {
    @Override
    public double calculatePremium(double baseAmount, int riskFactor) {
        return baseAmount + (riskFactor * 200); // higher risk = higher premium
    }
}

// Auto insurance premium strategy
public class AutoPremiumStrategy implements PremiumCalculationStrategy {
    @Override
    public double calculatePremium(double baseAmount, int riskFactor) {
        return baseAmount + (riskFactor * 150) + 500; // extra fixed vehicle charge
    }
}

// Life insurance premium strategy
public class LifePremiumStrategy implements PremiumCalculationStrategy {
    @Override
    public double calculatePremium(double baseAmount, int riskFactor) {
        return baseAmount * (1 + (riskFactor * 0.05)); // 5% per risk factor
    }
}

// ============
// Context (uses strategies)
// ============
public class InsurancePolicy {
    private PremiumCalculationStrategy strategy;

    // Inject strategy dynamically (constructor/setter)
    public InsurancePolicy(PremiumCalculationStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(PremiumCalculationStrategy strategy) {
        this.strategy = strategy;
    }

    public double getPremium(double baseAmount, int riskFactor) {
        return strategy.calculatePremium(baseAmount, riskFactor);
    }
}

// ============
// Client code
// ============
public class StrategyPatternDemo {
    public static void main(String[] args) {
        double baseAmount = 1000;
        int riskFactor = 3;

        InsurancePolicy policy = new InsurancePolicy(new HealthPremiumStrategy());
        System.out.println("Health Premium: " + policy.getPremium(baseAmount, riskFactor));

        // Switch strategy at runtime
        policy.setStrategy(new AutoPremiumStrategy());
        System.out.println("Auto Premium: " + policy.getPremium(baseAmount, riskFactor));

        policy.setStrategy(new LifePremiumStrategy());
        System.out.println("Life Premium: " + policy.getPremium(baseAmount, riskFactor));
    }
}

```

## Observer
```java
// ============
// Subject interface
// ============
import java.util.*;

public interface ClaimSubject {
    void registerObserver(ClaimObserver observer);
    void removeObserver(ClaimObserver observer);
    void notifyObservers();
}

// ============
// Observer interface
// ============
public interface ClaimObserver {
    void update(String claimId, String status);
}

// ============
// Concrete Subject (Claim)
// ============
public class InsuranceClaim implements ClaimSubject {
    private final List<ClaimObserver> observers = new ArrayList<>();
    private String claimId;
    private String status;

    public InsuranceClaim(String claimId) {
        this.claimId = claimId;
        this.status = "Submitted";
    }

    @Override
    public void registerObserver(ClaimObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(ClaimObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (ClaimObserver observer : observers) {
            observer.update(claimId, status);
        }
    }

    // Business logic that changes state
    public void setStatus(String status) {
        this.status = status;
        notifyObservers(); // notify all listeners
    }
}

// ============
// Concrete Observers
// ============

public class Customer implements ClaimObserver {
    private String name;

    public Customer(String name) {
        this.name = name;
    }

    @Override
    public void update(String claimId, String status) {
        System.out.println("Customer " + name + " notified: Claim " + claimId + " is now " + status);
    }
}

public class InsuranceAgent implements ClaimObserver {
    private String agentName;

    public InsuranceAgent(String agentName) {
        this.agentName = agentName;
    }

    @Override
    public void update(String claimId, String status) {
        System.out.println("Agent " + agentName + " notified: Claim " + claimId + " is now " + status);
    }
}

public class AuditDepartment implements ClaimObserver {
    @Override
    public void update(String claimId, String status) {
        System.out.println("Audit Dept: Tracking status change for Claim " + claimId + " → " + status);
    }
}

// ============
// Client code (Demo)
// ============
public class ObserverPatternDemo {
    public static void main(String[] args) {
        InsuranceClaim claim = new InsuranceClaim("C12345");

        ClaimObserver customer = new Customer("Alice");
        ClaimObserver agent = new InsuranceAgent("Bob");
        ClaimObserver audit = new AuditDepartment();

        // Register observers
        claim.registerObserver(customer);
        claim.registerObserver(agent);
        claim.registerObserver(audit);

        // Simulate claim processing
        claim.setStatus("Under Review");
        claim.setStatus("Approved");
        claim.setStatus("Closed");
    }
}

```
output
```yaml
Customer Alice notified: Claim C12345 is now Under Review
Agent Bob notified: Claim C12345 is now Under Review
Audit Dept: Tracking status change for Claim C12345 → Under Review

Customer Alice notified: Claim C12345 is now Approved
Agent Bob notified: Claim C12345 is now Approved
Audit Dept: Tracking status change for Claim C12345 → Approved

Customer Alice notified: Claim C12345 is now Closed
Agent Bob notified: Claim C12345 is now Closed
Audit Dept: Tracking status change for Claim C12345 → Closed
```

## Decorator
- You have a **base insurance policy** (like Health, Auto, or Life).
- Customers can **add extra coverages (riders)** like _Accidental Cover, Critical Illness, Roadside Assistance_.
- Instead of creating endless subclasses (`HealthWithAccidentCoverAndCriticalIllness` etc.), we **decorate** the base policy dynamically with riders.
```java
// ============
// Component interface
// ============
public interface InsurancePolicy {
    String getDescription();
    double getPremium();
}

// ============
// Concrete Components (base policies)
// ============
public class HealthPolicy implements InsurancePolicy {
    @Override
    public String getDescription() {
        return "Health Insurance Policy";
    }

    @Override
    public double getPremium() {
        return 5000; // base premium
    }
}

public class AutoPolicy implements InsurancePolicy {
    @Override
    public String getDescription() {
        return "Auto Insurance Policy";
    }

    @Override
    public double getPremium() {
        return 4000; // base premium
    }
}

// ============
// Abstract Decorator
// ============
public abstract class PolicyDecorator implements InsurancePolicy {
    protected InsurancePolicy policy;

    public PolicyDecorator(InsurancePolicy policy) {
        this.policy = policy;
    }

    @Override
    public String getDescription() {
        return policy.getDescription();
    }

    @Override
    public double getPremium() {
        return policy.getPremium();
    }
}

// ============
// Concrete Decorators (Add-ons/Riders)
// ============
public class AccidentalCover extends PolicyDecorator {
    public AccidentalCover(InsurancePolicy policy) {
        super(policy);
    }

    @Override
    public String getDescription() {
        return policy.getDescription() + ", Accidental Cover";
    }

    @Override
    public double getPremium() {
        return policy.getPremium() + 1000;
    }
}

public class CriticalIllnessCover extends PolicyDecorator {
    public CriticalIllnessCover(InsurancePolicy policy) {
        super(policy);
    }

    @Override
    public String getDescription() {
        return policy.getDescription() + ", Critical Illness Cover";
    }

    @Override
    public double getPremium() {
        return policy.getPremium() + 2000;
    }
}

public class RoadsideAssistance extends PolicyDecorator {
    public RoadsideAssistance(InsurancePolicy policy) {
        super(policy);
    }

    @Override
    public String getDescription() {
        return policy.getDescription() + ", Roadside Assistance";
    }

    @Override
    public double getPremium() {
        return policy.getPremium() + 500;
    }
}

// ============
// Client code (Demo)
// ============
public class DecoratorPatternDemo {
    public static void main(String[] args) {
        // Day 1: Customer buys a Health Policy with Accidental Cover + Critical Illness
        InsurancePolicy policy1 = new HealthPolicy();
        policy1 = new AccidentalCover(policy1);
        policy1 = new CriticalIllnessCover(policy1);

        System.out.println(policy1.getDescription() + " | Premium: " + policy1.getPremium());

        // Day 2: Another customer buys Auto Policy with Roadside Assistance
        InsurancePolicy policy2 = new AutoPolicy();
        policy2 = new RoadsideAssistance(policy2);

        System.out.println(policy2.getDescription() + " | Premium: " + policy2.getPremium());

        // Day 3: Customer buys Health Policy with all add-ons
        InsurancePolicy policy3 = new HealthPolicy();
        policy3 = new AccidentalCover(policy3);
        policy3 = new CriticalIllnessCover(policy3);
        policy3 = new RoadsideAssistance(policy3);

        System.out.println(policy3.getDescription() + " | Premium: " + policy3.getPremium());
    }
}

```
output
```yaml
Health Insurance Policy, Accidental Cover, Critical Illness Cover | Premium: 8000.0
Auto Insurance Policy, Roadside Assistance | Premium: 4500.0
Health Insurance Policy, Accidental Cover, Critical Illness Cover, Roadside Assistance | Premium: 8500.0
```

## Factory
### Factory Method
- You want to **create different types of insurance policies** (Health, Auto, Life) without exposing the client to the concrete classes.
- The **factory method** encapsulates the creation logic, allowing you to **add new policy types easily**.
```java
// ============
// Product interface
// ============
interface InsurancePolicy {
    void showDetails();
}

// ============
// Concrete Products
// ============
class HealthPolicy implements InsurancePolicy {
    @Override
    public void showDetails() {
        System.out.println("Health Insurance Policy");
    }
}

class AutoPolicy implements InsurancePolicy {
    @Override
    public void showDetails() {
        System.out.println("Auto Insurance Policy");
    }
}

class LifePolicy implements InsurancePolicy {
    @Override
    public void showDetails() {
        System.out.println("Life Insurance Policy");
    }
}

// ============
// Creator (Factory Method)
// ============
abstract class PolicyFactory {
    public abstract InsurancePolicy createPolicy();
}

// ============
// Concrete Creators
// ============
class HealthPolicyFactory extends PolicyFactory {
    @Override
    public InsurancePolicy createPolicy() {
        return new HealthPolicy();
    }
}

class AutoPolicyFactory extends PolicyFactory {
    @Override
    public InsurancePolicy createPolicy() {
        return new AutoPolicy();
    }
}

class LifePolicyFactory extends PolicyFactory {
    @Override
    public InsurancePolicy createPolicy() {
        return new LifePolicy();
    }
}

// ============
// Client code (Demo)
// ============
public class FactoryMethodDemo {
    public static void main(String[] args) {
        PolicyFactory factory;

        // Create Health Policy
        factory = new HealthPolicyFactory();
        InsurancePolicy health = factory.createPolicy();
        health.showDetails();

        // Create Auto Policy
        factory = new AutoPolicyFactory();
        InsurancePolicy auto = factory.createPolicy();
        auto.showDetails();

        // Create Life Policy
        factory = new LifePolicyFactory();
        InsurancePolicy life = factory.createPolicy();
        life.showDetails();
    }
}
```
### Abstract Factory
- You want to **create different types of insurance policies** (Health, Auto, Life) at runtime.
- Instead of `new` everywhere, use a **Factory** to encapsulate creation logic.
- This also makes it easy to **add new policy types** later.
```java
// ============
// Product interface
// ============
public interface InsurancePolicy {
    String getDescription();
    double getPremium();
}

// ============
// Concrete Products
// ============
public class HealthPolicy implements InsurancePolicy {
    @Override
    public String getDescription() {
        return "Health Insurance Policy";
    }

    @Override
    public double getPremium() {
        return 5000;
    }
}

public class AutoPolicy implements InsurancePolicy {
    @Override
    public String getDescription() {
        return "Auto Insurance Policy";
    }

    @Override
    public double getPremium() {
        return 4000;
    }
}

public class LifePolicy implements InsurancePolicy {
    @Override
    public String getDescription() {
        return "Life Insurance Policy";
    }

    @Override
    public double getPremium() {
        return 6000;
    }
}

// ============
// Factory class
// ============
public class InsurancePolicyFactory {
    public static InsurancePolicy createPolicy(String type) {
        return switch (type.toLowerCase()) {
            case "health" -> new HealthPolicy();
            case "auto" -> new AutoPolicy();
            case "life" -> new LifePolicy();
            default -> throw new IllegalArgumentException("Unknown policy type: " + type);
        };
    }
}

// ============
// Client code (Demo)
// ============
public class FactoryPatternDemo {
    public static void main(String[] args) {
        InsurancePolicy policy1 = InsurancePolicyFactory.createPolicy("health");
        System.out.println(policy1.getDescription() + " | Premium: " + policy1.getPremium());

        InsurancePolicy policy2 = InsurancePolicyFactory.createPolicy("auto");
        System.out.println(policy2.getDescription() + " | Premium: " + policy2.getPremium());

        InsurancePolicy policy3 = InsurancePolicyFactory.createPolicy("life");
        System.out.println(policy3.getDescription() + " | Premium: " + policy3.getPremium());
    }
}
```
output
```yaml
Health Insurance Policy | Premium: 5000.0
Auto Insurance Policy | Premium: 4000.0
Life Insurance Policy | Premium: 6000.0
```

## Singleton
- You want **only one instance** of a central `InsuranceCompany` object that manages all policies or claims.
- All parts of the system (controllers, services) should use the **same instance**.
```java
// ============
// Singleton class
// ============
public class InsuranceCompany {
    // private static instance
    private static InsuranceCompany instance;

    // private constructor prevents instantiation from outside
    private InsuranceCompany() {
        System.out.println("Insurance Company Initialized");
    }

    // public static method to provide access to the instance
    public static InsuranceCompany getInstance() {
        if (instance == null) {
            instance = new InsuranceCompany();
        }
        return instance;
    }

    // Example method: manage policies
    public void addPolicy(String policyName) {
        System.out.println("Policy added: " + policyName);
    }

    public void listPolicies() {
        System.out.println("Listing policies... (dummy example)");
    }
}

// ============
// Client code (Demo)
// ============
public class SingletonPatternDemo {
    public static void main(String[] args) {
        // Multiple references, same instance
        InsuranceCompany company1 = InsuranceCompany.getInstance();
        InsuranceCompany company2 = InsuranceCompany.getInstance();

        System.out.println("Are both references same? " + (company1 == company2));

        company1.addPolicy("Health Insurance Policy");
        company2.addPolicy("Auto Insurance Policy");

        company1.listPolicies();
        company2.listPolicies();
    }
}
```
output
```yaml
Insurance Company Initialized
Are both references same? true
Policy added: Health Insurance Policy
Policy added: Auto Insurance Policy
Listing policies... (dummy example)
Listing policies... (dummy example)
```

## Adapter
- You have an **existing legacy system** that provides policy details in a different format.
- Your new system expects a standard interface (`InsurancePolicy`), so you use an **Adapter** to convert the legacy data to the expected format.
```java
// ============
// Target interface (new system expects this)
// ============
public interface InsurancePolicy {
    String getDescription();
    double getPremium();
}

// ============
// Adaptee (legacy system, incompatible interface)
// ============
class LegacyPolicy {
    private String type;
    private double cost;

    public LegacyPolicy(String type, double cost) {
        this.type = type;
        this.cost = cost;
    }

    public String policyType() {
        return type;
    }

    public double policyCost() {
        return cost;
    }
}

// ============
// Adapter (makes LegacyPolicy compatible with InsurancePolicy)
// ============
public class PolicyAdapter implements InsurancePolicy {
    private final LegacyPolicy legacyPolicy;

    public PolicyAdapter(LegacyPolicy legacyPolicy) {
        this.legacyPolicy = legacyPolicy;
    }

    @Override
    public String getDescription() {
        return "Adapted " + legacyPolicy.policyType();
    }

    @Override
    public double getPremium() {
        return legacyPolicy.policyCost();
    }
}

// ============
// Client code (Demo)
// ============
public class AdapterPatternDemo {
    public static void main(String[] args) {
        // Legacy policy
        LegacyPolicy oldPolicy = new LegacyPolicy("Health Plan (Legacy)", 5000);

        // Adapter wraps legacy policy
        InsurancePolicy adaptedPolicy = new PolicyAdapter(oldPolicy);

        System.out.println(adaptedPolicy.getDescription() + " | Premium: " + adaptedPolicy.getPremium());

        // You can also use new policies directly
        InsurancePolicy newPolicy = new InsurancePolicy() {
            @Override
            public String getDescription() {
                return "Auto Insurance Policy";
            }
            @Override
            public double getPremium() {
                return 4000;
            }
        };
        System.out.println(newPolicy.getDescription() + " | Premium: " + newPolicy.getPremium());
    }
}
```
output
```yaml
Adapted Health Plan (Legacy) | Premium: 5000.0
Auto Insurance Policy | Premium: 4000.0
```

## Facade
- You have a complex subsystem with multiple classes: **PolicyService, ClaimService, PaymentService**.
- You want to provide a **simple interface** to clients (like a web controller or UI) so they don’t have to deal with all the details.
- The **Facade** hides the complexity and provides a unified interface.
```java
// ============
// Subsystem classes
// ============
class PolicyService {
    public void createPolicy(String type) {
        System.out.println("Policy created: " + type);
    }

    public void cancelPolicy(String type) {
        System.out.println("Policy canceled: " + type);
    }
}

class ClaimService {
    public void fileClaim(String claimId) {
        System.out.println("Claim filed: " + claimId);
    }

    public void processClaim(String claimId) {
        System.out.println("Claim processed: " + claimId);
    }
}

class PaymentService {
    public void makePayment(String policyType, double amount) {
        System.out.println("Payment of " + amount + " made for " + policyType);
    }

    public void refundPayment(String policyType, double amount) {
        System.out.println("Refund of " + amount + " issued for " + policyType);
    }
}

// ============
// Facade class
// ============
public class InsuranceFacade {
    private final PolicyService policyService;
    private final ClaimService claimService;
    private final PaymentService paymentService;

    public InsuranceFacade() {
        policyService = new PolicyService();
        claimService = new ClaimService();
        paymentService = new PaymentService();
    }

    // Simplified operations for clients
    public void buyPolicy(String type, double premium) {
        policyService.createPolicy(type);
        paymentService.makePayment(type, premium);
        System.out.println("Policy purchase complete for " + type);
    }

    public void fileAndProcessClaim(String claimId) {
        claimService.fileClaim(claimId);
        claimService.processClaim(claimId);
        System.out.println("Claim handling complete for " + claimId);
    }

    public void cancelPolicy(String type, double refundAmount) {
        policyService.cancelPolicy(type);
        paymentService.refundPayment(type, refundAmount);
        System.out.println("Policy cancellation complete for " + type);
    }
}

// ============
// Client code (Demo)
// ============
public class FacadePatternDemo {
    public static void main(String[] args) {
        InsuranceFacade facade = new InsuranceFacade();

        // Client can perform high-level operations without knowing the subsystems
        facade.buyPolicy("Health Insurance", 5000);
        System.out.println();

        facade.fileAndProcessClaim("C12345");
        System.out.println();

        facade.cancelPolicy("Auto Insurance", 2000);
    }
}
```
output
```yaml
Policy created: Health Insurance
Payment of 5000.0 made for Health Insurance
Policy purchase complete for Health Insurance

Claim filed: C12345
Claim processed: C12345
Claim handling complete for C12345

Policy canceled: Auto Insurance
Refund of 2000.0 issued for Auto Insurance
Policy cancellation complete for Auto Insurance
```

## Command
- You want to **perform actions on policies** (like approve, cancel, or renew) in a way that they can be **queued, logged, or undone**.
- Each action is encapsulated as a **command object**, separating the **request** from the **executor**.
```java
// ============
// Command interface
// ============
public interface Command {
    void execute();
}

// ============
// Receiver (actual business logic)
// ============
class InsurancePolicyReceiver {
    public void approvePolicy(String policyId) {
        System.out.println("Policy " + policyId + " approved.");
    }

    public void cancelPolicy(String policyId) {
        System.out.println("Policy " + policyId + " canceled.");
    }

    public void renewPolicy(String policyId) {
        System.out.println("Policy " + policyId + " renewed.");
    }
}

// ============
// Concrete Commands
// ============
public class ApprovePolicyCommand implements Command {
    private final InsurancePolicyReceiver receiver;
    private final String policyId;

    public ApprovePolicyCommand(InsurancePolicyReceiver receiver, String policyId) {
        this.receiver = receiver;
        this.policyId = policyId;
    }

    @Override
    public void execute() {
        receiver.approvePolicy(policyId);
    }
}

public class CancelPolicyCommand implements Command {
    private final InsurancePolicyReceiver receiver;
    private final String policyId;

    public CancelPolicyCommand(InsurancePolicyReceiver receiver, String policyId) {
        this.receiver = receiver;
        this.policyId = policyId;
    }

    @Override
    public void execute() {
        receiver.cancelPolicy(policyId);
    }
}

public class RenewPolicyCommand implements Command {
    private final InsurancePolicyReceiver receiver;
    private final String policyId;

    public RenewPolicyCommand(InsurancePolicyReceiver receiver, String policyId) {
        this.receiver = receiver;
        this.policyId = policyId;
    }

    @Override
    public void execute() {
        receiver.renewPolicy(policyId);
    }
}

// ============
// Invoker (manages commands)
// ============
import java.util.*;

public class PolicyInvoker {
    private final Queue<Command> commandQueue = new LinkedList<>();

    public void takeCommand(Command command) {
        commandQueue.add(command);
    }

    public void executeCommands() {
        while (!commandQueue.isEmpty()) {
            Command command = commandQueue.poll();
            command.execute();
        }
    }
}

// ============
// Client code (Demo)
// ============
public class CommandPatternDemo {
    public static void main(String[] args) {
        InsurancePolicyReceiver receiver = new InsurancePolicyReceiver();
        PolicyInvoker invoker = new PolicyInvoker();

        // Create commands
        Command approve = new ApprovePolicyCommand(receiver, "P123");
        Command cancel = new CancelPolicyCommand(receiver, "P124");
        Command renew = new RenewPolicyCommand(receiver, "P125");

        // Queue commands in invoker
        invoker.takeCommand(approve);
        invoker.takeCommand(cancel);
        invoker.takeCommand(renew);

        // Execute all commands
        invoker.executeCommands();
    }
}
```
output
```yaml
Policy P123 approved.
Policy P124 canceled.
Policy P125 renewed.
```

## Template Method
- You have a **common workflow** for processing insurance claims:
    1. Validate claim
    2. Calculate payout
    3. Notify customer
- Different types of claims (Health, Auto, Life) have **slightly different rules**.
- Template Method lets you define the **skeleton of the algorithm** in a base class and let subclasses override specific steps.
```java
// ============
// Abstract Class (Template)
// ============
public abstract class ClaimProcessor {
    // Template method (final so workflow cannot be changed)
    public final void processClaim(String claimId) {
        validateClaim(claimId);
        double payout = calculatePayout(claimId);
        notifyCustomer(claimId, payout);
    }

    protected abstract void validateClaim(String claimId);
    protected abstract double calculatePayout(String claimId);

    protected void notifyCustomer(String claimId, double payout) {
        System.out.println("Customer notified: Claim " + claimId + " approved with payout $" + payout);
    }
}

// ============
// Concrete Classes
// ============
public class HealthClaimProcessor extends ClaimProcessor {
    @Override
    protected void validateClaim(String claimId) {
        System.out.println("Health claim " + claimId + " validation completed.");
    }

    @Override
    protected double calculatePayout(String claimId) {
        System.out.println("Calculating health claim payout for " + claimId);
        return 5000; // example payout
    }
}

public class AutoClaimProcessor extends ClaimProcessor {
    @Override
    protected void validateClaim(String claimId) {
        System.out.println("Auto claim " + claimId + " validation completed.");
    }

    @Override
    protected double calculatePayout(String claimId) {
        System.out.println("Calculating auto claim payout for " + claimId);
        return 3000; // example payout
    }
}

public class LifeClaimProcessor extends ClaimProcessor {
    @Override
    protected void validateClaim(String claimId) {
        System.out.println("Life claim " + claimId + " validation completed.");
    }

    @Override
    protected double calculatePayout(String claimId) {
        System.out.println("Calculating life claim payout for " + claimId);
        return 10000; // example payout
    }
}

// ============
// Client code (Demo)
// ============
public class TemplateMethodDemo {
    public static void main(String[] args) {
        ClaimProcessor healthClaim = new HealthClaimProcessor();
        healthClaim.processClaim("H123");

        System.out.println();

        ClaimProcessor autoClaim = new AutoClaimProcessor();
        autoClaim.processClaim("A456");

        System.out.println();

        ClaimProcessor lifeClaim = new LifeClaimProcessor();
        lifeClaim.processClaim("L789");
    }
}
```
output
```yaml
Health claim H123 validation completed.
Calculating health claim payout for H123
Customer notified: Claim H123 approved with payout $5000.0

Auto claim A456 validation completed.
Calculating auto claim payout for A456
Customer notified: Claim A456 approved with payout $3000.0

Life claim L789 validation completed.
Calculating life claim payout for L789
Customer notified: Claim L789 approved with payout $10000.0
```

## Composite with Iterator
- You have **policies and groups of policies** (like a corporate insurance package).
- You want to treat **individual policies** and **policy groups** uniformly.
- You also want to **iterate** over all policies in a group.
```java
import java.util.*;

// ============
// Component interface
// ============
interface InsuranceComponent {
    void showDetails();
    default void add(InsuranceComponent component) {
        throw new UnsupportedOperationException();
    }
    default void remove(InsuranceComponent component) {
        throw new UnsupportedOperationException();
    }
    default Iterator<InsuranceComponent> iterator() {
        return Collections.emptyIterator();
    }
}

// ============
// Leaf (individual policy)
// ============
class InsurancePolicy implements InsuranceComponent {
    private String policyName;
    private double premium;

    public InsurancePolicy(String policyName, double premium) {
        this.policyName = policyName;
        this.premium = premium;
    }

    @Override
    public void showDetails() {
        System.out.println("Policy: " + policyName + " | Premium: " + premium);
    }
}

// ============
// Composite (group of policies)
// ============
class PolicyGroup implements InsuranceComponent {
    private String groupName;
    private List<InsuranceComponent> policies = new ArrayList<>();

    public PolicyGroup(String groupName) {
        this.groupName = groupName;
    }

    @Override
    public void add(InsuranceComponent component) {
        policies.add(component);
    }

    @Override
    public void remove(InsuranceComponent component) {
        policies.remove(component);
    }

    @Override
    public void showDetails() {
        System.out.println("Policy Group: " + groupName);
        for (InsuranceComponent component : policies) {
            component.showDetails();
        }
    }

    @Override
    public Iterator<InsuranceComponent> iterator() {
        return policies.iterator();
    }
}

// ============
// Client code (Demo)
// ============
public class CompositePatternDemo {
    public static void main(String[] args) {
        // Individual policies
        InsuranceComponent healthPolicy = new InsurancePolicy("Health Insurance", 5000);
        InsuranceComponent autoPolicy = new InsurancePolicy("Auto Insurance", 4000);
        InsuranceComponent lifePolicy = new InsurancePolicy("Life Insurance", 6000);

        // Corporate policy group
        PolicyGroup corporatePackage = new PolicyGroup("Corporate Package");
        corporatePackage.add(healthPolicy);
        corporatePackage.add(autoPolicy);

        // Another group containing corporate + individual life policy
        PolicyGroup masterPackage = new PolicyGroup("Master Package");
        masterPackage.add(corporatePackage);
        masterPackage.add(lifePolicy);

        // Show details using composite structure
        masterPackage.showDetails();

        System.out.println("\nIterating over master package:");
        Iterator<InsuranceComponent> iterator = masterPackage.iterator();
        while (iterator.hasNext()) {
            iterator.next().showDetails();
        }
    }
}

```
output
```yaml
Policy Group: Master Package
Policy Group: Corporate Package
Policy: Health Insurance | Premium: 5000.0
Policy: Auto Insurance | Premium: 4000.0
Policy: Life Insurance | Premium: 6000.0

Iterating over master package:
Policy Group: Corporate Package
Policy: Health Insurance | Premium: 5000.0
Policy: Auto Insurance | Premium: 4000.0
Policy: Life Insurance | Premium: 6000.0
```

## State
- Insurance policies have **different states**: `Draft`, `Active`, `Expired`, `Canceled`.
- Each state has **different behavior** for actions like `payPremium`, `cancelPolicy`, `renewPolicy`.
- **State Pattern** allows a policy to **change behavior dynamically** based on its current state.
```java
// ============
// State interface
// ============
interface PolicyState {
    void payPremium(InsurancePolicyContext context);
    void cancelPolicy(InsurancePolicyContext context);
    void renewPolicy(InsurancePolicyContext context);
    String getStateName();
}

// ============
// Concrete States
// ============
class DraftState implements PolicyState {
    @Override
    public void payPremium(InsurancePolicyContext context) {
        System.out.println("Premium paid. Policy is now Active.");
        context.setState(new ActiveState());
    }

    @Override
    public void cancelPolicy(InsurancePolicyContext context) {
        System.out.println("Policy canceled while in Draft state.");
        context.setState(new CanceledState());
    }

    @Override
    public void renewPolicy(InsurancePolicyContext context) {
        System.out.println("Cannot renew a Draft policy.");
    }

    @Override
    public String getStateName() {
        return "Draft";
    }
}

class ActiveState implements PolicyState {
    @Override
    public void payPremium(InsurancePolicyContext context) {
        System.out.println("Premium already paid. Policy remains Active.");
    }

    @Override
    public void cancelPolicy(InsurancePolicyContext context) {
        System.out.println("Policy canceled. Transitioning to Canceled state.");
        context.setState(new CanceledState());
    }

    @Override
    public void renewPolicy(InsurancePolicyContext context) {
        System.out.println("Policy renewed. Staying in Active state.");
    }

    @Override
    public String getStateName() {
        return "Active";
    }
}

class ExpiredState implements PolicyState {
    @Override
    public void payPremium(InsurancePolicyContext context) {
        System.out.println("Policy expired. Paying premium will reactivate it.");
        context.setState(new ActiveState());
    }

    @Override
    public void cancelPolicy(InsurancePolicyContext context) {
        System.out.println("Policy already expired. Moving to Canceled state.");
        context.setState(new CanceledState());
    }

    @Override
    public void renewPolicy(InsurancePolicyContext context) {
        System.out.println("Policy renewed. Policy is now Active.");
        context.setState(new ActiveState());
    }

    @Override
    public String getStateName() {
        return "Expired";
    }
}

class CanceledState implements PolicyState {
    @Override
    public void payPremium(InsurancePolicyContext context) {
        System.out.println("Cannot pay premium. Policy is canceled.");
    }

    @Override
    public void cancelPolicy(InsurancePolicyContext context) {
        System.out.println("Policy already canceled.");
    }

    @Override
    public void renewPolicy(InsurancePolicyContext context) {
        System.out.println("Cannot renew a canceled policy.");
    }

    @Override
    public String getStateName() {
        return "Canceled";
    }
}

// ============
// Context class
// ============
class InsurancePolicyContext {
    private PolicyState currentState;

    public InsurancePolicyContext() {
        this.currentState = new DraftState(); // initial state
    }

    public void setState(PolicyState state) {
        this.currentState = state;
    }

    public PolicyState getState() {
        return currentState;
    }

    public void payPremium() {
        currentState.payPremium(this);
    }

    public void cancelPolicy() {
        currentState.cancelPolicy(this);
    }

    public void renewPolicy() {
        currentState.renewPolicy(this);
    }

    public void showState() {
        System.out.println("Current Policy State: " + currentState.getStateName());
    }
}

// ============
// Client code (Demo)
// ============
public class StatePatternDemo {
    public static void main(String[] args) {
        InsurancePolicyContext policy = new InsurancePolicyContext();
        policy.showState();

        policy.payPremium();
        policy.showState();

        policy.renewPolicy();
        policy.showState();

        policy.cancelPolicy();
        policy.showState();

        policy.payPremium();
        policy.showState();
    }
}
```
output
```yaml
Current Policy State: Draft
Premium paid. Policy is now Active.
Current Policy State: Active
Policy renewed. Staying in Active state.
Current Policy State: Active
Policy canceled. Transitioning to Canceled state.
Current Policy State: Canceled
Cannot pay premium. Policy is canceled.
Current Policy State: Canceled
```
## Proxy
- **Virtual Proxy** – Load **large policy documents** on-demand.
- **Remote Proxy** – Access policy service running on a **remote server**.
- **Security Proxy** – Restrict access based on **user roles**.
```java
import java.util.*;

// ============
// Subject interface
// ============
interface InsurancePolicyService {
    void viewPolicy(String policyId);
}

// ============
// Real Subject
// ============
class RealPolicyService implements InsurancePolicyService {
    private Map<String, String> policies;

    public RealPolicyService() {
        policies = new HashMap<>();
        policies.put("P123", "Health Insurance Policy Details...");
        policies.put("P124", "Auto Insurance Policy Details...");
        policies.put("P125", "Life Insurance Policy Details...");
    }

    @Override
    public void viewPolicy(String policyId) {
        System.out.println("Accessing policy: " + policyId);
        System.out.println("Policy Details: " + policies.get(policyId));
    }
}

// ============
// Virtual Proxy (loads heavy object on demand)
// ============
class VirtualPolicyProxy implements InsurancePolicyService {
    private String policyId;
    private RealPolicyService realService;

    public VirtualPolicyProxy(String policyId) {
        this.policyId = policyId;
    }

    @Override
    public void viewPolicy(String policyId) {
        if (realService == null) {
            System.out.println("Loading RealPolicyService for policy " + policyId + "...");
            realService = new RealPolicyService();
        }
        realService.viewPolicy(policyId);
    }
}

// ============
// Remote Proxy (simulate remote access)
// ============
class RemotePolicyProxy implements InsurancePolicyService {
    private RealPolicyService remoteService;

    public RemotePolicyProxy() {
        // simulate connection to remote server
        System.out.println("Connecting to remote insurance server...");
        remoteService = new RealPolicyService();
    }

    @Override
    public void viewPolicy(String policyId) {
        System.out.println("Forwarding request to remote server for policy " + policyId);
        remoteService.viewPolicy(policyId);
    }
}

// ============
// Security Proxy (control access)
// ============
class SecurityPolicyProxy implements InsurancePolicyService {
    private RealPolicyService realService;
    private String userRole;

    public SecurityPolicyProxy(String userRole) {
        this.userRole = userRole;
        this.realService = new RealPolicyService();
    }

    @Override
    public void viewPolicy(String policyId) {
        if ("ADMIN".equals(userRole) || "AGENT".equals(userRole)) {
            System.out.println("Access granted to " + userRole);
            realService.viewPolicy(policyId);
        } else {
            System.out.println("Access denied for role: " + userRole);
        }
    }
}

// ============
// Client code (Demo)
// ============
public class ProxyPatternDemo {
    public static void main(String[] args) {
        System.out.println("=== Virtual Proxy Demo ===");
        InsurancePolicyService virtualProxy = new VirtualPolicyProxy("P123");
        virtualProxy.viewPolicy("P123");

        System.out.println("\n=== Remote Proxy Demo ===");
        InsurancePolicyService remoteProxy = new RemotePolicyProxy();
        remoteProxy.viewPolicy("P124");

        System.out.println("\n=== Security Proxy Demo ===");
        InsurancePolicyService adminProxy = new SecurityPolicyProxy("ADMIN");
        adminProxy.viewPolicy("P125");

        InsurancePolicyService customerProxy = new SecurityPolicyProxy("CUSTOMER");
        customerProxy.viewPolicy("P123");
    }
}
```
output
```yaml
=== Virtual Proxy Demo ===
Loading RealPolicyService for policy P123...
Accessing policy: P123
Policy Details: Health Insurance Policy Details...

=== Remote Proxy Demo ===
Connecting to remote insurance server...
Forwarding request to remote server for policy P124
Accessing policy: P124
Policy Details: Auto Insurance Policy Details...

=== Security Proxy Demo ===
Access granted to ADMIN
Accessing policy: P125
Policy Details: Life Insurance Policy Details...
Access denied for role: CUSTOMER
```

## Compound
In the **insurance domain**, a **Compound Pattern** typically combines **Composite + Observer** (or other patterns) to handle complex structures and behaviors together. Let’s create an example where:
- **Composite** is used to represent **policy groups**.
- **Observer** is used to notify clients when a policy is updated.
This is a classic **Compound Pattern** scenario.
```java
import java.util.*;

// ============
// Observer (Client)
interface PolicyObserver {
    void update(String message);
}

// Concrete Observer
class Customer implements PolicyObserver {
    private String name;

    public Customer(String name) {
        this.name = name;
    }

    @Override
    public void update(String message) {
        System.out.println("Notification for " + name + ": " + message);
    }
}

// ============
// Component (Composite)
interface InsuranceComponent {
    void showDetails();
    void add(InsuranceComponent component);
    void remove(InsuranceComponent component);
    void notifyObservers(String message);
}

// Leaf
class InsurancePolicy implements InsuranceComponent {
    private String policyName;
    private double premium;
    private List<PolicyObserver> observers = new ArrayList<>();

    public InsurancePolicy(String policyName, double premium) {
        this.policyName = policyName;
        this.premium = premium;
    }

    public void attach(PolicyObserver observer) {
        observers.add(observer);
    }

    @Override
    public void notifyObservers(String message) {
        for (PolicyObserver o : observers) {
            o.update(message);
        }
    }

    @Override
    public void showDetails() {
        System.out.println("Policy: " + policyName + " | Premium: " + premium);
    }

    @Override
    public void add(InsuranceComponent component) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void remove(InsuranceComponent component) {
        throw new UnsupportedOperationException();
    }
}

// Composite
class PolicyGroup implements InsuranceComponent {
    private String groupName;
    private List<InsuranceComponent> components = new ArrayList<>();

    public PolicyGroup(String groupName) {
        this.groupName = groupName;
    }

    @Override
    public void showDetails() {
        System.out.println("Policy Group: " + groupName);
        for (InsuranceComponent c : components) {
            c.showDetails();
        }
    }

    @Override
    public void add(InsuranceComponent component) {
        components.add(component);
    }

    @Override
    public void remove(InsuranceComponent component) {
        components.remove(component);
    }

    @Override
    public void notifyObservers(String message) {
        for (InsuranceComponent c : components) {
            c.notifyObservers(message);
        }
    }
}

// ============
// Client code (Demo)
public class CompoundPatternDemo {
    public static void main(String[] args) {
        // Individual policies
        InsurancePolicy health = new InsurancePolicy("Health Insurance", 5000);
        InsurancePolicy auto = new InsurancePolicy("Auto Insurance", 4000);

        // Customers subscribing to updates
        Customer alice = new Customer("Alice");
        Customer bob = new Customer("Bob");

        health.attach(alice);
        auto.attach(bob);

        // Policy group
        PolicyGroup corporateGroup = new PolicyGroup("Corporate Package");
        corporateGroup.add(health);
        corporateGroup.add(auto);

        // Show details
        corporateGroup.showDetails();

        System.out.println("\n--- Sending notifications ---");
        corporateGroup.notifyObservers("Policy premiums updated!");
    }
}
```
output
```yaml
Policy Group: Corporate Package
Policy: Health Insurance | Premium: 5000.0
Policy: Auto Insurance | Premium: 4000.0

--- Sending notifications ---
Notification for Alice: Policy premiums updated!
Notification for Bob: Policy premiums updated!
```