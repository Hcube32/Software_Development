class hw4{
    
static class PaymentException extends Exception {
    public PaymentException(String message) {
        super(message);
    }
}

static class RetryablePaymentException extends PaymentException {
    public RetryablePaymentException(String message) {
        super(message);
    }
}

static class NonRetryablePaymentException extends PaymentException {
    public NonRetryablePaymentException(String message) {
        super(message);
    }
}

interface PaymentGateway {void charge(String cardId, double amount) throws PaymentException;}

static class PaymentResult {
    private final boolean success;
    private final int attempts;
    private final String message;
    private final int retries;

    public PaymentResult(boolean success, int attempts, String message) {
        this.success = success;
        this.attempts = attempts;
        this.message = message;
        this.retries = attempts - 1; 
    }

    public boolean isSuccess() { return success; }
    public int getAttempts() { return attempts; }
    public String getMessage() { return message; }
    public int getRetries() { return retries; }
}

static class PaymentProcessor {
    private final int maxAttempts;

    public PaymentProcessor(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public PaymentResult process(String cardId, double amount, PaymentGateway gateway) {
        try {
            for (int attempt = 1; attempt <= maxAttempts; attempt++) {
                try {
                    gateway.charge(cardId, amount);
                    return new PaymentResult(true, attempt, "OK");
                } catch (RetryablePaymentException e) {
                    System.out.println("Retryable: " + e.getMessage());
                } catch (NonRetryablePaymentException e) {
                    System.out.println("Non-retryable: " + e.getMessage());
                    return new PaymentResult(false, attempt, e.getMessage());
                } catch (PaymentException e) {return new PaymentResult(false, attempt, e.getMessage());}
            }
            return new PaymentResult(false, maxAttempts, "Превышено количество попыток");
        } finally {System.out.println("Соединение закрыто");}
    }
}

    public static void main(String[] args) {
        PaymentProcessor processor = new PaymentProcessor(3);

        PaymentGateway alwaysOk = (card, amount) -> { /* успех */ };
        System.out.println("--- Сценарий 1 ---");
        print(processor.process("CARD-1", 100.0, alwaysOk));

        java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger(0);
        PaymentGateway flaky = (card, amount) -> {
            int n = calls.incrementAndGet();
            if (n <= 2) {
                throw new RetryablePaymentException("Таймаут, попытка " + n);
            }
        };
        System.out.println("--- Сценарий 2 ---");
        print(processor.process("CARD-2", 200.0, flaky));

        PaymentGateway declined = (card, amount) -> {
            throw new NonRetryablePaymentException("Недостаточно средств");
        };
        System.out.println("--- Сценарий 3 ---");
        print(processor.process("CARD-3", 300.0, declined));
    }

    private static void print(PaymentResult r) {
        System.out.printf("success=%s, attempts=%d, message=%s%n",
                r.isSuccess(), r.getAttempts(), r.getMessage());
    }
}