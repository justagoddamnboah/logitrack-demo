package DomainModel;

import ActiveRecord.Driver;

public class ShiftManagementService {
    public void enrollDriverToShift(Driver driver, Shift shift) {
        try {
            if (!driver.isActive()) {
                throw new IllegalStateException("Нельзя записать неактивного водителя.");
            }
            System.out.println("Водитель " + driver.getFullName() + " записан на смену " + shift);
        } catch (IllegalStateException e) {
            System.err.println("Ошибка при записи водителя на смену: " + e.getMessage());
        }
    }

    public void assignOrderToShift(Order order, Shift shift) {
        shift.addOrder(order);
        System.out.println("Заказ добавлен в смену: " + order);
    }
}