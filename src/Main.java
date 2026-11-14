import ActiveRecord.DriverFactory;
import ActiveRecord.DriverRepository;
import ActiveRecord.ShiftSession;
import DomainModel.Order;
import DomainModel.Shift;
import DomainModel.ShiftManagementService;
import TransactionScript.ScheduleTransactionScript;
import java.time.LocalDateTime;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        DriverRepository repository = new DriverRepository();
        var driver = DriverFactory.createDriver("John Doe", true);
        repository.save(driver);

        ScheduleTransactionScript transactionScript = new ScheduleTransactionScript(repository);

        transactionScript.addShiftToDriver(driver.getId(), LocalDateTime.of(2023, 12, 14, 10, 0), LocalDateTime.of(2023, 12, 14, 12, 0));
        transactionScript.addShiftToDriver(driver.getId(), LocalDateTime.of(2023, 12, 15, 14, 0), LocalDateTime.of(2023, 12, 15, 16, 0));

        List<ShiftSession> sessions = transactionScript.getShiftsForDriverOnDate(driver.getId(), LocalDateTime.of(2023, 12, 14, 0, 0));
        System.out.println("Смены на 2023-12-14: " + sessions);

        boolean isAvailable = transactionScript.checkDriverAvailability(driver.getId(), LocalDateTime.of(2023, 12, 14, 11, 0));
        System.out.println("Доступность на 2023-12-14 11:00: " + isAvailable);

        Shift shift = new Shift(1, "Night shift: 2023-12-15");
        Order order = new Order("Paper: Moscow - Krasnodar", 26);
        ShiftManagementService shiftService = new ShiftManagementService();
        shiftService.enrollDriverToShift(driver, shift);
        shiftService.assignOrderToShift(order, shift);

        System.out.println("Смена: " + shift);
    }
}