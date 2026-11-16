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
        var driver1 = DriverFactory.createDriver("Dohn Joe", false);
        var driver2 = DriverFactory.createDriver("Gohn Doe", true);
        
        repository.save(driver);
        repository.save(driver1);
        repository.save(driver2);

        ScheduleTransactionScript transactionScript = new ScheduleTransactionScript(repository);

        System.out.println("СМЕНЫ ПЕРЕСЕКАЮТСЯ");
        transactionScript.addShiftToDriver(driver.getId(), LocalDateTime.of(2023, 12, 14, 10, 0), LocalDateTime.of(2023, 12, 14, 12, 0));
        transactionScript.addShiftToDriver(driver.getId(), LocalDateTime.of(2023, 12, 14, 11, 0), LocalDateTime.of(2023, 12, 14, 13, 0));
        Shift shift = new Shift(1, "Night shift: 2023-12-15");
        Order order = new Order("Paper: Moscow - Krasnodar", 26);

        System.out.println("НЕАКТИВНЫЙ ВОДИТЕЛЬ");
        transactionScript.addShiftToDriver(driver1.getId(), LocalDateTime.of(2028, 12, 14, 11, 0), LocalDateTime.of(2028, 12, 14, 16, 0));
        Shift shift1 = new Shift(2, "Night shift: 2028-12-14");
        Order order1 = new Order("Paper: Krasnodar - Moscow", 16);

        System.out.println("НАЧАЛО СМЕНЫ ПЕРЕД КОНЦОМ");
        transactionScript.addShiftToDriver(driver2.getId(), LocalDateTime.of(2021, 12, 14, 11, 0), LocalDateTime.of(2020, 12, 14, 16, 0));
        Shift shift2 = new Shift(3, "Night shift: 2026-12-14");
        Order order2 = new Order("Wood: Krasnodar - Moscow", 20);

        List<ShiftSession> sessions = transactionScript.getShiftsForDriverOnDate(driver.getId(), LocalDateTime.of(2023, 12, 14, 0, 0));
        System.out.println("Смены на 2023-12-14: " + sessions);

        boolean isAvailable = transactionScript.checkDriverAvailability(driver.getId(), LocalDateTime.of(2023, 12, 14, 11, 0));
        System.out.println("Доступность на 2023-12-14 11:00: " + isAvailable);

        ShiftManagementService shiftService = new ShiftManagementService();
        shiftService.enrollDriverToShift(driver, shift);
        shiftService.assignOrderToShift(order, shift);

        shiftService.enrollDriverToShift(driver1, shift1);
        shiftService.assignOrderToShift(order1, shift1);

        shiftService.enrollDriverToShift(driver2, shift2);
        shiftService.assignOrderToShift(order2, shift2);

        System.out.println("Смена: " + shift);
    }
}