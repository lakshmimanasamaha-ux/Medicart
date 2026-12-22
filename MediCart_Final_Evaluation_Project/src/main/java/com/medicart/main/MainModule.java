package com.medicart.main;

import com.medicart.dao.*;
import com.medicart.entity.*;
import com.medicart.exception.*;
import com.medicart.util.ConcurrencyDemo;
import com.medicart.util.DBConnection;
import com.medicart.util.DatabaseContext;
import com.medicart.util.ReportGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class MainModule {
    private static final Scanner INPUT = new Scanner(System.in);
    private static final ICustomerService CUSTOMERS = new CustomerService();
    private static final IMedicineService MEDICINES = new MedicineService();
    private static final IWarehousService WAREHOUSES = new WarehousService();
    private static final IStockService STOCKS = new StockService();
    private static final IPrescriptionService PRESCRIPTIONS = new PrescriptionService();
    private static final IOrderService ORDERS = new OrderService();
    private static final ReportGenerator REPORTS = new ReportGenerator();

    public static void main(String[] args) {
        try {
            new DatabaseContext().testConnection();
            System.out.println("Connected to MediCart MySQL database.");
        } catch (Exception exception) {
            System.out.println("Database connection is not available: " + exception.getMessage());
            System.out.println("Check db.properties and execute sql/sprint1_schema_and_seed.sql.");
            System.out.println("You can still open the menu; database operations need a working connection.");
        }

        boolean running = true;
        while (running) {
            printMainMenu();
            try {
                switch (readInt("Choose an option: ")) {
                    case 1 -> customerMenu();
                    case 2 -> medicineMenu();
                    case 3 -> warehouseMenu();
                    case 4 -> stockMenu();
                    case 5 -> prescriptionMenu();
                    case 6 -> orderMenu();
                    case 7 -> domainDemo();
                    case 8 -> reportMenu();
                    case 9 -> concurrencyDemo();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid menu option.");
                }
            } catch (PrescriptionRequiredException | InsufficientStockException
                     | ExpiredMedicineException | PrescriptionAlreadyVerifiedException
                     | InvalidMedicineDataException | OrderNotFoundException
                     | WarehouseCapacityException exception) {
                System.out.println("Business rule: " + exception.getMessage());
            } catch (Exception exception) {
                System.out.println("Operation failed: " + exception.getMessage());
            }
        }
        DBConnection.close();
        System.out.println("MediCart closed.");
    }

    private static void printMainMenu() {
        System.out.println("\n========== MEDICART ONLINE PHARMACY ==========");
        System.out.println("1. Customer operations");
        System.out.println("2. Medicine operations");
        System.out.println("3. Warehouse operations");
        System.out.println("4. Stock operations");
        System.out.println("5. Prescription management / pharmacist verification");
        System.out.println("6. Order operations / shipment validation");
        System.out.println("7. Domain rules demonstration");
        System.out.println("8. Reports");
        System.out.println("9. Concurrency demonstration");
        System.out.println("0. Exit");
    }

    private static void crudMenu(String label, Runnable getOne, Runnable getAll,
                                 Runnable add, Runnable update, Runnable delete) {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + label + " : 1 Get by ID | 2 Get all | 3 Add | 4 Update | 5 Delete | 0 Back");
            switch (readInt("Choose: ")) {
                case 1 -> getOne.run();
                case 2 -> getAll.run();
                case 3 -> add.run();
                case 4 -> update.run();
                case 5 -> delete.run();
                case 0 -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void customerMenu() {
        crudMenu("CUSTOMER",
                () -> System.out.println(CUSTOMERS.getCustomerById(readInt("Customer ID: ")).orElse(null)),
                () -> CUSTOMERS.getAllCustomers().forEach(System.out::println),
                () -> System.out.println(CUSTOMERS.addCustomer(customerInput(0))),
                () -> {
                    int id = readInt("Customer ID: ");
                    System.out.println(CUSTOMERS.updateCustomer(customerInput(id)));
                },
                () -> CUSTOMERS.deleteCustomer(readInt("Customer ID: ")));
    }

    private static Customer customerInput(int id) {
        return new Customer(id, read("First name: "), read("Last name: "),
                read("Email: "), read("Address: "));
    }

    private static void medicineMenu() {
        crudMenu("MEDICINE",
                () -> System.out.println(MEDICINES.getMedicineById(readInt("Medicine ID: ")).orElse(null)),
                () -> MEDICINES.getAllMedicines().forEach(System.out::println),
                () -> System.out.println(MEDICINES.addMedicine(medicineInput(0))),
                () -> {
                    int id = readInt("Medicine ID: ");
                    System.out.println(MEDICINES.updateMedicine(medicineInput(id)));
                },
                () -> MEDICINES.deleteMedicine(readInt("Medicine ID: ")));
    }

    private static Medicine medicineInput(int id) {
        String name = read("Medicine name: ");
        boolean prescriptionRequired = read("Prescription required? (y/n): ").equalsIgnoreCase("y");
        BigDecimal price = new BigDecimal(read("Price: "));
        LocalDate expiry = LocalDate.parse(read("Expiry date (yyyy-mm-dd): "));
        int warehouseId = readInt("Warehouse ID: ");
        return prescriptionRequired
                ? new PrescriptionMedicine(id, name, price, expiry, warehouseId)
                : new OverTheCounterMedicine(id, name, price, expiry, warehouseId);
    }

    private static void warehouseMenu() {
        crudMenu("WAREHOUSE",
                () -> System.out.println(WAREHOUSES.getWarehousById(readInt("Warehouse ID: ")).orElse(null)),
                () -> WAREHOUSES.getAllWarehouses().forEach(System.out::println),
                () -> System.out.println(WAREHOUSES.addWarehous(warehouseInput(0))),
                () -> {
                    int id = readInt("Warehouse ID: ");
                    System.out.println(WAREHOUSES.updateWarehous(warehouseInput(id)));
                },
                () -> WAREHOUSES.deleteWarehous(readInt("Warehouse ID: ")));
    }

    private static Warehouse warehouseInput(int id) {
        return new Warehouse(id, read("Warehouse name: "), read("City: "));
    }

    private static void stockMenu() {
        crudMenu("STOCK",
                () -> System.out.println(STOCKS.getStockById(readInt("Stock ID: ")).orElse(null)),
                () -> STOCKS.getAllStocks().forEach(System.out::println),
                () -> System.out.println(STOCKS.addStock(stockInput(0))),
                () -> {
                    int id = readInt("Stock ID: ");
                    System.out.println(STOCKS.updateStock(stockInput(id)));
                },
                () -> STOCKS.deleteStock(readInt("Stock ID: ")));
    }

    private static Stock stockInput(int id) {
        return new Stock(id, readInt("Medicine ID: "), readInt("Warehouse ID: "), readInt("Quantity: "));
    }

    /** Dedicated pharmacist workflow in addition to the five CRUD operations. */
    private static void prescriptionMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n========== PRESCRIPTION MANAGEMENT ==========");
            System.out.println("1. Get prescription by ID");
            System.out.println("2. View all prescriptions");
            System.out.println("3. Upload / add prescription (starts Pending)");
            System.out.println("4. Update document reference");
            System.out.println("5. Delete prescription");
            System.out.println("6. View pending verification queue");
            System.out.println("7. Approve prescription");
            System.out.println("8. Reject prescription");
            System.out.println("0. Back");
            try {
                switch (readInt("Choose: ")) {
                    case 1 -> System.out.println(PRESCRIPTIONS.getPrescriptionById(
                            readInt("Prescription ID: ")).orElse(null));
                    case 2 -> PRESCRIPTIONS.getAllPrescriptions().forEach(System.out::println);
                    case 3 -> System.out.println("Created: " + PRESCRIPTIONS.addPrescription(prescriptionInput(0)));
                    case 4 -> updatePrescriptionDocument();
                    case 5 -> PRESCRIPTIONS.deletePrescription(readInt("Prescription ID: "));
                    case 6 -> showPendingPrescriptions();
                    case 7 -> verifyPrescription(true);
                    case 8 -> verifyPrescription(false);
                    case 0 -> back = true;
                    default -> System.out.println("Invalid option.");
                }
            } catch (PrescriptionAlreadyVerifiedException exception) {
                System.out.println("Verification blocked: " + exception.getMessage());
            } catch (Exception exception) {
                System.out.println("Prescription operation failed: " + exception.getMessage());
            }
        }
    }

    private static Prescription prescriptionInput(int id) {
        int customerId = readInt("Customer ID: ");
        String documentPath = read("Document path/reference: ");
        // A newly uploaded prescription must always enter the queue as Pending.
        return new Prescription(id, customerId, documentPath, null, null, LocalDate.now(), "Pending");
    }

    private static void updatePrescriptionDocument() {
        int id = readInt("Prescription ID: ");
        Prescription prescription = PRESCRIPTIONS.getPrescriptionById(id)
                .orElseThrow(() -> new IllegalArgumentException("Prescription not found: " + id));
        if (!"Pending".equalsIgnoreCase(prescription.getStatus())) {
            throw new PrescriptionAlreadyVerifiedException("Only pending prescriptions can be edited.");
        }
        prescription.setDocumentPath(read("New document path/reference: "));
        System.out.println(PRESCRIPTIONS.updatePrescription(prescription));
    }

    private static void showPendingPrescriptions() {
        List<Prescription> pending = PRESCRIPTIONS.getPendingPrescriptions();
        if (pending.isEmpty()) System.out.println("No pending prescriptions.");
        else pending.forEach(System.out::println);
    }

    private static void verifyPrescription(boolean approve) {
        int prescriptionId = readInt("Prescription ID: ");
        int pharmacistId = readInt("Pharmacist ID: ");
        Prescription result = approve
                ? PRESCRIPTIONS.approvePrescription(prescriptionId, pharmacistId)
                : PRESCRIPTIONS.rejectPrescription(prescriptionId, pharmacistId);
        System.out.println("Verification saved: " + result);
    }

    private static void orderMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\nORDER: 1 Get by ID | 2 Get all | 3 Add | 4 Update | 5 Delete | 6 Ship order | 0 Back");
            try {
                switch (readInt("Choose: ")) {
                    case 1 -> System.out.println(ORDERS.getOrderById(readInt("Order ID: ")));
                    case 2 -> ORDERS.getAllOrders().forEach(System.out::println);
                    case 3 -> System.out.println(ORDERS.addOrder(orderInput(0)));
                    case 4 -> {
                        int id = readInt("Order ID: ");
                        System.out.println(ORDERS.updateOrder(orderInput(id)));
                    }
                    case 5 -> ORDERS.deleteOrder(readInt("Order ID: "));
                    case 6 -> System.out.println(ORDERS.shipOrder(readInt("Order ID: ")));
                    case 0 -> back = true;
                    default -> System.out.println("Invalid option.");
                }
            } catch (PrescriptionRequiredException exception) {
                System.out.println("Order placed On Hold: " + exception.getMessage());
            } catch (Exception exception) {
                System.out.println("Order operation failed: " + exception.getMessage());
            }
        }
    }

    private static Order orderInput(int id) {
        int customerId = readInt("Customer ID: ");
        String prescriptionText = read("Prescription ID (0 if not required): ");
        int prescriptionId = prescriptionText.isBlank() ? 0 : Integer.parseInt(prescriptionText);
        String status = read("Status: ");
        BigDecimal total = new BigDecimal(read("Total amount: "));
        return new Order(id, customerId, prescriptionId, 0, LocalDateTime.now(), status, total);
    }

    private static void domainDemo() {
        Medicine otc = new OverTheCounterMedicine(0, "Paracetamol", new BigDecimal("25.00"),
                LocalDate.now().plusDays(15), 1);
        Medicine prescriptionMedicine = new PrescriptionMedicine(0, "Amoxicillin", new BigDecimal("120.00"),
                LocalDate.now().plusYears(1), 1);

        System.out.println("Runtime polymorphism through Medicine references:");
        for (Medicine medicine : List.of(otc, prescriptionMedicine)) {
            System.out.println(medicine + " | type=" + medicine.getMedicineType()
                    + " | nearExpiry=" + medicine.isNearExpiry(30));
        }

        Customer sampleCustomer = new Customer(1, "Demo", "Customer", "demo@example.com", "Chennai");
        Prescription prescription = new Prescription(0, 1, "sample-prescription.pdf",
                null, null, LocalDate.now(), "Pending");
        sampleCustomer.uploadPrescription(prescription);
        prescription.approve(101);
        System.out.println("Approved prescription: " + prescription);
        try {
            prescription.approve(102);
        } catch (PrescriptionAlreadyVerifiedException exception) {
            System.out.println("Expected duplicate-verification protection: " + exception.getMessage());
        }

        Warehouse sampleWarehouse = new Warehouse(1, "Demo Warehouse", "Chennai");
        Stock sampleStock = new Stock(1, otc.getMedicineId(), 1, 10);
        sampleWarehouse.addStock(sampleStock);
        sampleWarehouse.reserveStock(otc, 2);
        sampleWarehouse.releaseStock(otc, 1);
        System.out.println("Stock after reserve/release: " + sampleStock.getQuantityAvailable());

        Order sampleOrder = new Order(0, sampleCustomer.getCustomerId(), 0, 1,
                LocalDateTime.now(), "Placed", BigDecimal.ZERO);
        sampleOrder.addItem(new OrderItem(otc, 2));
        sampleOrder.checkout();
        sampleCustomer.addOrder(sampleOrder);
        System.out.println("Sample OTC checkout: " + sampleOrder);
    }

    private static void reportMenu() {
        List<Medicine> medicines = MEDICINES.getAllMedicines();
        List<Stock> stocks = STOCKS.getAllStocks();
        List<Prescription> prescriptions = PRESCRIPTIONS.getAllPrescriptions();
        List<Order> orders = ORDERS.getAllOrders();

        System.out.println("\n1 Near-expiry medicines | 2 Low stock | 3 Pending prescriptions");
        System.out.println("4 Monthly revenue by warehouse | 5 Frequent customers | 6 Top-selling medicines");
        switch (readInt("Report: ")) {
            case 1 -> REPORTS.getMedicinesNearExpiry(medicines, 30).forEach(System.out::println);
            case 2 -> REPORTS.getLowStockMedicines(stocks, 50).forEach(System.out::println);
            case 3 -> REPORTS.getPendingPrescriptions(prescriptions).forEach(System.out::println);
            case 4 -> System.out.println(REPORTS.getMonthlyRevenueByWarehouse(orders));
            case 5 -> System.out.println(REPORTS.getFrequentCustomers(orders, 1));
            case 6 -> {
                System.out.println("Top-selling report uses in-memory OrderItem records because the supplied schema has no OrderItem table.");
                System.out.println(REPORTS.getTopSellingMedicines(List.of(), 10));
            }
            default -> System.out.println("Invalid report option.");
        }
    }

    private static void concurrencyDemo() {
        List<Warehouse> warehouses = WAREHOUSES.getAllWarehouses();
        List<Medicine> medicines = MEDICINES.getAllMedicines();
        List<Stock> stocks = STOCKS.getAllStocks();
        Map<Integer, List<Stock>> stockByWarehouse = new HashMap<>();
        for (Stock stock : stocks) {
            stockByWarehouse.computeIfAbsent(stock.getWarehouseId(), ignored -> new java.util.ArrayList<>())
                    .add(stock);
        }

        try (ConcurrencyDemo demo = new ConcurrencyDemo()) {
            List<OrderItem> sampleOrderItems = medicines.stream()
                    .limit(3)
                    .map(medicine -> new OrderItem(medicine, 1))
                    .toList();
            if (!sampleOrderItems.isEmpty()) {
                demo.parallelWarehouseStockLookup(warehouses, stockByWarehouse, sampleOrderItems);
            }
            demo.bulkExpirySweep(medicines, 30);
            demo.processPrescriptionQueue(REPORTS.getPendingPrescriptions(
                    PRESCRIPTIONS.getAllPrescriptions()), 101);
            demo.loadDashboard(stocks, medicines, PRESCRIPTIONS.getAllPrescriptions(), ORDERS.getAllOrders());
        }
    }

    private static String read(String prompt) {
        System.out.print(prompt);
        return INPUT.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(read(prompt));
            } catch (NumberFormatException exception) {
                System.out.println("Enter a valid integer.");
            }
        }
    }
}
