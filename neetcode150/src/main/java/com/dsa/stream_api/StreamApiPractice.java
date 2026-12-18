import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class StreamApiPractice {

    public static void main(String[] args) {
//        ten();
//        twenty();
//        thirty();
//        fourty();
//        fifty();

        List<String> words = List.of("Hello", "How are you?", "OMG this website is awesome!");
        for (String word : words) {
            StringBuilder newWord = new StringBuilder();
            for (int i = 0; i < word.length(); i++) {
                String newChar = String.valueOf(word.charAt(i));
                if (i % 2 == 0) {
                    newWord.append(newChar.toUpperCase());
                }
                else newWord.append(newChar);
            }
            print("new word: " + newWord);
        }
    }

    private static void all50QuestionsWithoutAnswers() {
        // 1. Given a list of employee names, return names that start with “S” in uppercase.
    }

    private static void ten() {
        List<String> names = Arrays.asList("sam", "ananya", "Sneha", "rohit", "sara");
        List<String> sNames = names.stream()
                .map(String::toUpperCase)
                .filter(name -> name.startsWith("S"))
                .toList();
        print("1. return names that start with “S” in uppercase: " + sNames);

        record Product(String name, String category) {
        }
        List<Product> products = List.of(
                new Product("Shirt", "Clothes"),
                new Product("Trousers", "Clothes"),
                new Product("TV", "Electronics"),
                new Product("Laptop", "Electronics"),
                new Product("Socks", "Clothes")
        );
        Map<String, Long> res = products.stream().collect(Collectors
                .groupingBy(Product::category, Collectors.counting()));
        print("2. Group products by category and count how many in each: " + res);


        List<Integer> marks = List.of(50, 70, 80, 60, 90);
        Integer sum = marks.stream().reduce(0, Integer::sum);
        print("3. Total marks scored: " + sum);

        //4
        record Student(String name, int score) {
        }
        List<Student> list = List.of(
                new Student("A", 85),
                new Student("B", 92),
                new Student("C", 75)
        );
        Student topper = list.stream().max(Comparator.comparingInt(Student::score)).orElse(null);
        print("4. Student with highest score: " + topper);

        //5
        List<List<String>> emails = List.of(
                List.of("a@x.com", "b@x.com"),
                List.of("c@x.com"),
                List.of("d@x.com", "e@x.com")
        );

        List<String> emailsFlat = emails.stream()
                .flatMap(List::stream).toList();
        print("5. Flattened list: " + emailsFlat);

        //6
        List<Integer> nums = List.of(5, 2, 9, 2, 5, 7);
        List<Integer> sorted = nums.stream()
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();

        print("6. Remove duplicates and sort in descending order: " + sorted);

        //7
        List<String> abc = List.of("A", "B", "C");
        String sevenRes = String.join(", ", abc);
        print("7. Convert list of names into a comma-separated string: " + sevenRes);

        //8
        record EmpAge(String name, int age) {
        }
        List<EmpAge> emps = List.of(
                new EmpAge("Ram", 28),
                new EmpAge("Shyam", 35),
                new EmpAge("Maya", 31),
                new EmpAge("Ana", 24)
        );
        Map<Boolean, List<EmpAge>> eightRes = emps.stream()
                .collect(Collectors.partitioningBy(e -> e.age() >= 30));
        print("8. Partition employees into age >= 30 and age < 30: " + eightRes);

        // 9
        record Item(String product, double price) {
        }
        List<Item> items = List.of(
                new Item("Pen", 10),
                new Item("Pencil", 5),
                new Item("Pen", 12)
        );

        Map<String, Double> details = items.stream().collect(
                Collectors.toMap(
                        Item::product,
                        Item::price,
                        (oldVal, newVal) -> newVal
                )
        );
        print("9. Create a map of product -> price, remove duplicates: " + details);

        // 10
        record EmpSalary(String name, int salary) {
        }

        List<EmpSalary> emps10 = List.of(
                new EmpSalary("A", 30_000),
                new EmpSalary("B", 50_000),
                new EmpSalary("C", 45_000),
                new EmpSalary("D", 55_000)
        );

        List<EmpSalary> top2 = emps10.stream()
                .sorted(Comparator.comparingInt(EmpSalary::salary).reversed())
                .limit(2)
                .toList();
        print("10. Top highest paid employees: " + top2);
    }

    private static void twenty() {
        // 11
        record Customer(String name, String email) {
        }
        List<Customer> custList = List.of(
                new Customer("A", "a@mail.com"),
                new Customer("B", null),
                new Customer("C", " "),
                new Customer("D", "d@mail.com")
        );
        List<String> emails = custList.stream()
                .map(Customer::email)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        print("11. " + emails);

        // 12
        record Txn(int id, double amount) {
        }
        List<Txn> txns = List.of(
                new Txn(1, 200.5),
                new Txn(2, 150.0),
                new Txn(3, 99.5)
        );
        double sum = txns.stream().mapToDouble(Txn::amount).sum();
        print("12. " + sum);

        // 13
        record User(String name, String dept) {
        }
        List<User> users = List.of(
                new User("Ram", "IT"),
                new User("Shyam", "IT"),
                new User("Maya", "HR"),
                new User("Ana", "HR")
        );
        Map<String, List<String>> res = users.stream().collect(Collectors.groupingBy(User::dept,
                Collectors.mapping(User::name, Collectors.toList())));
        print("13. " + res);


        // 14
        List<Integer> prices = List.of(200, 550, 300, 1200, 700);
        boolean anyMatch = prices.stream().anyMatch(price -> price > 1000);
        print("14. " + anyMatch);

        // 15
        List<String> names = List.of("Ram", "Krishna", "Om", "Anu");
        List<String> namesSort = names.stream()
                .sorted(Comparator.comparingInt(String::length).thenComparing(String::compareTo))
                .toList();
        print("15. " + namesSort);

        // 16
        List<Integer> nums = List.of(1, 2, 3, 2, 4, 5, 1);
        Set<Integer> seen = new HashSet<>();
        List<Integer> duplicates = nums.stream()
                .filter(n -> !seen.add(n))
                .toList();
        print("16. " + duplicates);


        // 17
        List<String> items = List.of("A", "B", "C");
        List<String> newItems = items.stream().toList();
//        newItems.add("new"); - Unsupported
        print("17. " + newItems);


        // 18
        record E(String name, int salary) {
        }
        List<E> emps = List.of(
                new E("Ram", 30000),
                new E("Shyam", 45000),
                new E("Ana", 35000)
        );
        Map<String, Integer> result = emps.stream()
                .sorted(Comparator.comparing(E::name))
                .collect(Collectors.toMap(
                        E::name,
                        E::salary,
                        (oldV, newV) -> newV,
                        LinkedHashMap::new
                ));

        print("18. " + result);


        // 19
        List<Optional<String>> data = List.of(
                Optional.of("A"),
                Optional.empty(),
                Optional.of("B")
        );
        List<String> nonNull = data.stream().flatMap(Optional::stream).toList();
        print("19. " + nonNull);

        // 20
        List<String> list = List.of("Ram", "Anu", "Sam");
        String pipe = list.stream().map(String::toLowerCase).collect(Collectors.joining("|"));
        print("20. " + pipe);

    }

    private static void thirty() {
        record Movie(String name, double rating) {
        }
        List<Movie> movies = List.of(
                new Movie("A", 7.5),
                new Movie("B", 9.0),
                new Movie("C", 8.2),
                new Movie("D", 9.5)
        );
        List<String> topMovies = movies.stream()
                .sorted(Comparator.comparingDouble(Movie::rating).reversed())
                .limit(3)
                .map(Movie::name).toList();
        print("21. " + topMovies);

        record Emp(String name, int age) {
        }
        List<Emp> emps = List.of(
                new Emp("A", 30),
                new Emp("B", 25),
                new Emp("C", 28)
        );
        String joinedNames = emps.stream().map(Emp::name).collect(Collectors.joining(","));
        print("22. " + joinedNames);

        record Order(int id, double amount) {
        }
        List<Order> orders = List.of(
                new Order(1, 500),
                new Order(2, 1200),
                new Order(3, 800),
                new Order(4, 2200)
        );
        Map<Boolean, List<Order>> map = orders.stream().collect(Collectors.partitioningBy(e -> e.amount > 1000));
        print("23. " + map);

        List<Integer> nums = List.of(10, 40, 20, 50, 30);
        Integer secondHighest = nums.stream().sorted(Comparator.reverseOrder()).limit(2)
                .collect(Collectors.toCollection(ArrayList::new)).removeLast();

        secondHighest = nums.stream().sorted(Comparator.reverseOrder()).skip(1).findFirst().orElse(-1);
        print("24. " + secondHighest);

        record oof(String name, String dept) {
        }
        List<oof> data = List.of(
                new oof("A", "IT"),
                new oof("B", "Admin"),
                new oof("C", "IT"),
                new oof("D", "Finance")
        );
        List<String> uniqueDepts = data.stream().map(oof::dept).distinct().toList();

        Set<String> unqiue = data.stream().map(oof::dept).collect(Collectors.toSet());
        print("25. " + uniqueDepts);

        record Book(String title) {
        }
        List<Book> list = List.of(
                new Book("ABC"),
                new Book("Java Programming"),
                new Book("AI")
        );
        String longestTitle = list.stream().map(Book::title).sorted(Comparator.comparing(String::length).reversed()).limit(1).collect(Collectors.joining());
        Book longest = list.stream().max(Comparator.comparingInt(b -> b.title.length())).orElse(null);
        print("26. " + longest);

        List<String> names = List.of("apple", "ball", "ice", "orange", "tree");
        List<Character> vowel = List.of('a', 'e', 'i', 'o', 'u');
        long wordsWithVowelInitial = names.stream().filter(name -> vowel.contains(name.charAt(0))).count();
        wordsWithVowelInitial = names.stream().filter(s -> s.matches("(?i)^[aeiou].*")).count();
        print("27. " + wordsWithVowelInitial);

        List<List<Integer>> n = List.of(
                List.of(5, 12),
                List.of(7, 14),
                List.of(9, 2, 20)
        );
        List<Integer> greaterThan10 = n.stream().flatMap(List::stream).filter(num -> num > 10).toList();
        print("28. " + greaterThan10);

        List<String> items = List.of("A", "B", "C");
        Map m = IntStream.range(0, items.size()).boxed().collect(Collectors.toMap(i -> i, items::get));
        print("29. " + m);

        List<Integer> numbers = List.of(3, 4, 6, 7, 10);
        Integer evenSum = numbers.stream().filter(no -> no % 2 == 0).reduce(0, Integer::sum);
        print("30. " + evenSum);
    }

    private static void fourty() {

        record Emp(String name, String dept, int salary) {
        }
        List<Emp> emps = List.of(
                new Emp("A", "IT", 30000),
                new Emp("B", "IT", 40000),
                new Emp("C", "HR", 35000)
        );
        Map totalSalaryPerDept = emps.stream().collect(Collectors.groupingBy(Emp::dept,
                Collectors.summingInt(Emp::salary)));
        print("31. " + totalSalaryPerDept);

        String s = "swiss";
        char firstNonRepeatingChar = s.chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(
                        c -> c, LinkedHashMap::new, Collectors.counting()))
                .entrySet()
                .stream()
                .filter(e -> e.getValue() == 1)
                .map(Map.Entry::getKey)
                .findFirst().orElse(null);

        print("32. " + firstNonRepeatingChar);

        List<String> words = List.of("java", "go", "spring", "api");
        Map lengthToWordsMap = words.stream().collect(Collectors.groupingBy(String::length));
        print("33. " + lengthToWordsMap);

        Map<String, Integer> map = Map.of(
                "A", 3,
                "B", 1,
                "C", 2
        );
        Object sortedMap = map.entrySet().stream().sorted(Comparator.comparingInt(Map.Entry::getValue)).toList();
        print("34. " + sortedMap);

        List<String> strings = List.of("java", "stream", "api", "springboot");
        String longestWord = strings.stream().max(Comparator.comparingInt(String::length)).get();
        print("35. " + longestWord);

        List<Integer> nums = List.of(1, 2, 3, 4, 5);
        Map evenOddPartition = nums.stream().collect(Collectors.groupingBy(num -> num % 2 == 0));
        print("36. " + evenOddPartition);

        Map<String, List<Integer>> data = Map.of(
                "A", List.of(1, 2),
                "B", List.of(3),
                "C", List.of(4, 5)
        );
        List<Integer> finalData = data.values().stream().flatMap(List::stream).sorted().toList();
        print("37. " + finalData);

        String word = "programming";
        String res = word.chars().distinct().mapToObj(c -> String.valueOf((char) c)).collect(Collectors.joining());
        print("38. " + res);

        List<String> wordss = List.of("java", "spring", "java", "api", "spring");
        Map wordsFreq = words.stream().collect(Collectors.groupingBy(w -> w, Collectors.counting()));
        print("39. " + wordsFreq);

        List<Integer> numss = List.of(4, 10, 2, 8);
        boolean areAllNumsPositive = numss.stream().allMatch(n -> n % 2 == 0);
        print("40. " + areAllNumsPositive);
    }

    private static void fifty() {
        // 41.
        record Emp(String name, String dept, int salary) {
        }
        List<Emp> emps = List.of(
                new Emp("A", "IT", 40000),
                new Emp("B", "IT", 55000),
                new Emp("C", "HR", 45000)
        );
        Map map = emps.stream().collect(Collectors.groupingBy(Emp::dept,
                Collectors.collectingAndThen(
                        Collectors.maxBy(Comparator.comparingInt(Emp::salary)),
                        Optional::get
                )
        ));
        print("41. " + map);


        // 42
        List<Integer> a = List.of(1, 2, 3, 4);
        List<Integer> b = List.of(3, 4, 5, 6);
        List<Integer> common = a.stream().filter(
                new HashSet<>(b)::contains).toList();

        // 43
        List<String> names = List.of("Java", "java", "Spring", "SPRING", "API");
        Set<String> seen = new HashSet<>();
        List<String> res = names.stream().filter(
                s -> seen.add(s.toLowerCase())
        ).toList();
        print("43. " + res);

        // 44
        record E(String name, String dept, int salary) {
        }
        List<E> ems = List.of(
                new E("A", "IT", 40000),
                new E("B", "IT", 55000),
                new E("C", "HR", 45000),
                new E("D", "HR", 60000)
        );
        Map<String, Emp> result = emps.stream()
                .collect(Collectors.groupingBy(
                        Emp::dept,
                        Collectors.collectingAndThen(
                                Collectors.minBy(Comparator.comparingInt(Emp::salary)),
                                Optional::get
                        )
                ));
        print("44. " + result);

        // 45
        record User(int id, String name) {
        }
        List<User> users = List.of(
                new User(1, "A"),
                new User(2, "B")
        );
        Map userMap = users.stream()
                .collect(Collectors.toMap(User::id, User::name));
        print("45. " + userMap);

        // 46
        List<String> data = List.of("cat", "dog", "elephant", "fox");
        String firstDataWith3Chars = data.stream().filter(word -> word.length() > 3).findFirst().orElse(null);
        print("46. " + firstDataWith3Chars);

        // 47
        record Em(String name, String dept, int salary) {
        }
        List<Em> emp = List.of(
                new Em("A", "IT", 45000),
                new Em("B", "IT", 50000),
                new Em("C", "HR", 40000),
                new Em("D", "HR", 50000)
        );
        Map empMap = emp.stream().collect(Collectors.groupingBy(Em::dept, Collectors.averagingInt(Em::salary)));
        print("47. " + empMap);


        // 48
        String s = "java stream api";
        String ress = Arrays.stream(s.split(" "))
                .map(str -> new StringBuilder(str).reverse().toString())
                .collect(Collectors.joining(" "));
        print("48. " + ress);

        // 49
        List<Integer> nums = List.of(1, 1, 1, 2, 2, 3, 3, 3, 3, 4);
        List<Integer> top3FreqNums = nums.stream()
                .collect(Collectors.groupingBy(i -> i, Collectors.counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .limit(3)
                .toList();
        print("49. " + top3FreqNums);

        // 50
        String s1 = "madam";
        boolean isPalindrome = s.equals(
                s.chars().mapToObj(c -> String.valueOf((char) c))
                        .reduce("", (aa, bb) -> bb + aa));
        print("50. " + isPalindrome);

    }

    private static void print(String res) {
        System.out.println(res);
    }
}
