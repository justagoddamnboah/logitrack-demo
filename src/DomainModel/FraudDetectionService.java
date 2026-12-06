package DomainModel;

import java.time.Duration;

public final class FraudDetectionService {
    private final int maximumMessages;

    public FraudDetectionService(int maximumMessages) {
        if (maximumMessages <= 0) {
            throw new IllegalArgumentException("Порог сообщений должен быть положительным");
        }
        this.maximumMessages = maximumMessages;
    }

    public boolean hasSuspiciousActivity(TransportationOrder order) {
        if (order == null) {
            throw new IllegalArgumentException("Заявка не задана.");
        }
        if (order.getMessages().size() > maximumMessages) {
            return true;
        }
        for (int i = 1; i < order.getMessages().size(); i++) {
            Duration gap = Duration.between(order.getMessages().get(i - 1).getCreatedAt(), order.getMessages().get(i).getCreatedAt());
            if (gap.isNegative() || gap.isZero()) {
                return true;
            }
        }
        return false;
    }
}