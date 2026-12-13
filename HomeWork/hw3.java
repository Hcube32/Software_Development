import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
class hw3{
interface Identifiable<ID> {ID getId();}

interface Repository<T extends Identifiable<ID>, ID> {
    T findById(ID id);
    List<T> findAll();
    void save(T entity);
}

static class InMemoryRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID> {
    private final Map<ID, T> storage = new HashMap<>();

    @Override
    public T findById(ID id) {
        return storage.get(id);
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void save(T entity) {
        storage.put(entity.getId(), entity);
    }
}

static class Cache<K, V> {
    private final Map<K, V> map = new HashMap<>();

    public V get(K key, Function<K, V> loader) {return map.computeIfAbsent(key, loader);}
    public void put(K key, V value) {map.put(key, value);}
}
static class Result<T> {
    private final T value;
    private final String errorMessage;
    private final boolean success;

    private Result(T value, String errorMessage, boolean success) {
        this.value = value;
        this.errorMessage = errorMessage;
        this.success = success;
    }

    public static <T> Result<T> ok(T value) {return new Result<>(value, null, true);}

    public static <T> Result<T> error(String message) {return new Result<>(null, message, false);}

    public boolean isSuccess() {return success;}

    public T getOrDefault(T fallback) {return success ? value : fallback;}

    public String getErrorMessage() {return errorMessage;}
}

static class Product implements Identifiable<Long> {
    private final Long id;
    private final String name;

    public Product(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public Long getId() {return id;}

    public String getName() {return name;}
}

    public static void main(String[] args) {
        Repository<Product, Long> repo = new InMemoryRepository<>();
        repo.save(new Product(1L, "Ноутбук"));
        repo.save(new Product(2L, "Мышка"));

        Cache<Long, Product> cache = new Cache<>();
        AtomicInteger loads = new AtomicInteger(0);

        Function<Long, Product> loader = id -> {
            loads.incrementAndGet();
            return repo.findById(id);
        };

        System.out.println("Первый запрос: " + cache.get(1L, loader).getName());
        System.out.println("Второй запрос: " + cache.get(1L, loader).getName());
        System.out.println("Загрузок: " + loads.get());

        Result<Product> ok = Result.ok(repo.findById(2L));
        System.out.println("ok.isSuccess(): " + ok.isSuccess() + ", name: " + ok.getOrDefault(new Product(0L, "")).getName());

        Result<Product> err = Result.error("Товар не найден: 99");
        System.out.println("err.isSuccess(): " + err.isSuccess() + ", fallback: " + err.getOrDefault(new Product(0L, "")).getName() + ", message: " + err.getErrorMessage());
    }
}