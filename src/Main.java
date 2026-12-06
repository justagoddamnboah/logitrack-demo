import ActiveRecord.DriverFactory;
import ActiveRecord.DriverRepository;
import ActiveRecord.ShiftSession;
import DomainModel.Attachment;
import DomainModel.DeliveryRoute;
import DomainModel.FraudDetectionService;
import DomainModel.InMemoryTransportationOrderRepository;
import DomainModel.Message;
import DomainModel.Order;
import DomainModel.OrderLifecycleService;
import DomainModel.OrderParty;
import DomainModel.Shift;
import DomainModel.ShiftManagementService;
import DomainModel.TransportationOrder;
import TransactionScript.ScheduleTransactionScript;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        DriverRepository repository = new DriverRepository();

        var driver = DriverFactory.createDriver("John Doe", true);
        var driver1 = DriverFactory.createDriver("Dohn Joe", false);
        var driver2 = DriverFactory.createDriver("Gohn Doe", true);

        repository.save(driver);
        repository.save(driver1);
        repository.save(driver2);

        ScheduleTransactionScript transactionScript = new ScheduleTransactionScript(repository);

        System.out.println("СМЕНЫ ПЕРЕСЕКАЮТСЯ");
        transactionScript.addShiftToDriver(
                driver.getId(),
                LocalDateTime.of(2023, 12, 14, 10, 0),
                LocalDateTime.of(2023, 12, 14, 12, 0)
        );
        transactionScript.addShiftToDriver(
                driver.getId(),
                LocalDateTime.of(2023, 12, 14, 11, 0),
                LocalDateTime.of(2023, 12, 14, 13, 0)
        );
        Shift shift = new Shift(1, "Night shift: 2023-12-15");
        Order order = new Order("Paper: Moscow - Krasnodar", 26);

        System.out.println("НЕАКТИВНЫЙ ВОДИТЕЛЬ");
        transactionScript.addShiftToDriver(
                driver1.getId(),
                LocalDateTime.of(2028, 12, 14, 11, 0),
                LocalDateTime.of(2028, 12, 14, 16, 0)
        );
        Shift shift1 = new Shift(2, "Night shift: 2028-12-14");
        Order order1 = new Order("Paper: Krasnodar - Moscow", 16);

        System.out.println("НАЧАЛО СМЕНЫ ПЕРЕД КОНЦОМ");
        transactionScript.addShiftToDriver(
                driver2.getId(),
                LocalDateTime.of(2021, 12, 14, 11, 0),
                LocalDateTime.of(2020, 12, 14, 16, 0)
        );
        Shift shift2 = new Shift(3, "Night shift: 2026-12-14");
        Order order2 = new Order("Wood: Krasnodar - Moscow", 20);
        List<ShiftSession> sessions =
                transactionScript.getShiftsForDriverOnDate(
                        driver.getId(),
                        LocalDateTime.of(2023, 12, 14, 0, 0)
                );
        System.out.println("Смены на 2023-12-14: " + sessions);
        boolean isAvailable =
                transactionScript.checkDriverAvailability(
                        driver.getId(),
                        LocalDateTime.of(2023, 12, 14, 11, 0)
                );
        System.out.println("Доступность на 2023-12-14 11:00: " + isAvailable);

        ShiftManagementService shiftService = new ShiftManagementService();

        shiftService.enrollDriverToShift(driver, shift);
        shiftService.assignOrderToShift(order, shift);

        shiftService.enrollDriverToShift(driver1, shift1);
        shiftService.assignOrderToShift(order1, shift1);

        shiftService.enrollDriverToShift(driver2, shift2);
        shiftService.assignOrderToShift(order2, shift2);

        System.out.println("Смена: " + shift);
        demonstrateTransportationOrders();
    }

    private static void demonstrateTransportationOrders() {
        System.out.println("\nПрактическая работа 3");

        LocalDateTime createdAt = LocalDateTime.of(2026, 11, 20, 9, 0);

        InMemoryTransportationOrderRepository repository = new InMemoryTransportationOrderRepository();

        // 1. Создание заявки на перевозку
        TransportationOrder activeOrder = new TransportationOrder(
                1,
                1,
                new DeliveryRoute("Москва", "Казань"),
                createdAt
        );
        repository.save(activeOrder);

        // 2. Создание сообщения с вложением
        List<Attachment> attachments = new ArrayList<>();
        attachments.add(
                new Attachment(
                        "накладная.pdf",
                        "attachments/накладная.pdf"
                )
        );

        Message withAttachment = activeOrder.addMessage(
                OrderParty.CLIENT,
                "Груз готов к отправке",
                attachments,
                createdAt.plusMinutes(10)
        );

        activeOrder.addMessage(
                OrderParty.DRIVER,
                "Принял заявку",
                null,
                createdAt.plusMinutes(20)
        );

        // 3. Попытка подтвердить собственное сообщение
        try {
            activeOrder.acknowledgeMessage(
                    withAttachment.getId(),
                    OrderParty.CLIENT,
                    createdAt.plusMinutes(25)
            );
        } catch (RuntimeException exception) {
            System.out.println(exception.getMessage());
        }

        // 4. Подтверждение сообщения противоположной стороной
        activeOrder.acknowledgeMessage(
                withAttachment.getId(),
                OrderParty.DRIVER,
                createdAt.plusMinutes(25)
        );
        System.out.println("Подтверждение противоположной стороной прошло успешно.");

        // 5. Проверка автоматического закрытия заявки
        OrderLifecycleService lifecycle = new OrderLifecycleService(Duration.ofDays(30));

        TransportationOrder inactiveOrder = new TransportationOrder(
                2,
                2,
                new DeliveryRoute("Тула", "Рязань"),
                createdAt
        );
        repository.save(inactiveOrder);
        System.out.println(
                "Закрытие заявки со сроком менее 30 дней: " + 
                        lifecycle.closeIfInactive(inactiveOrder, createdAt.plusDays(29))
        );
        System.out.println(
                "Закрытие по достижении 30 дней: " +
                        lifecycle.closeIfInactive(inactiveOrder, createdAt.plusDays(30))
        );

        // 6. Попытка отправить сообщение в закрытую заявку
        try {
            inactiveOrder.addMessage(
                    OrderParty.CLIENT,
                    "Новое сообщение",
                    null,
                    createdAt.plusDays(31)
            );
        } catch (RuntimeException exception) {
            System.out.println(exception.getMessage());
        }

        // 7. Проверка подозрительной активности
        FraudDetectionService fraudDetection = new FraudDetectionService(2);

        TransportationOrder manyMessagesOrder =
                new TransportationOrder(
                        3,
                        3,
                        new DeliveryRoute("Самара", "Уфа"),
                        createdAt
                );

        manyMessagesOrder.addMessage(
                OrderParty.CLIENT,
                "1",
                null,
                createdAt.plusMinutes(1)
        );

        manyMessagesOrder.addMessage(
                OrderParty.DRIVER,
                "2",
                null,
                createdAt.plusMinutes(2)
        );

        manyMessagesOrder.addMessage(
                OrderParty.CLIENT,
                "3",
                null,
                createdAt.plusMinutes(3)
        );
        System.out.println("Подозрительная заявка: " + 
                fraudDetection.hasSuspiciousActivity(manyMessagesOrder));
    }
}