# MediCart – Online Pharmacy Management System

**Final evaluation project | Java 21 | MySQL 8 | JDBC | Maven | JUnit 5**

MediCart is a menu-driven console application for managing customers, medicines, warehouses, stock, prescriptions and orders. It implements the four sprints in the MediCart case study. It is intentionally a console project; a web UI or REST API is not part of the case-study requirement.

## 1. What is included

| Sprint | Included modules |
|---|---|
| Sprint 1 – Database | Six-table MySQL schema, ER diagram, primary/foreign keys, UNIQUE/CHECK/DEFAULT constraints, seed data, 200 stock rows and verification scripts. |
| Sprint 2 – OOP | Entity classes, abstract `Medicine`, OTC/Rx subclasses, encapsulation, composition, polymorphism and pharmacy business rules. |
| Sprint 3 – Advanced Java | Six service interfaces (30 CRUD contracts), seven custom exceptions, collection-based business logic, six reports and four concurrency scenarios. |
| Sprint 4 – Integration | `PropertyUtil`, `DBConnection`, `DatabaseContext`, six JDBC services, parameterised SQL, menu-driven `MainModule`, input/error handling and JUnit 5 tests. |

## 2. Project structure

```text
MediCart_Final_Evaluation_Project/
├── .vscode/
│   ├── launch.json
│   └── settings.json
├── docs/
│   ├── medicart_er_diagram.png
│   ├── CASE_STUDY_TASK_MAPPING.md
│   ├── PROJECT_WORKFLOW.md
│   ├── PRESENTATION_AND_DEMO.md
│   └── sprints/
│       ├── SPRINT_1_DATABASE.md
│       ├── SPRINT_2_OOP.md
│       ├── SPRINT_3_ADVANCED_JAVA.md
│       └── SPRINT_4_JDBC_TESTING.md
├── sql/
│   ├── sprint1_schema_and_seed.sql
│   ├── verify_database.sql
│   └── constraint_validation_tests.sql
├── src/
│   ├── main/
│   │   ├── java/com/medicart/
│   │   │   ├── entity/       # Customer, Medicine, Order, Prescription, etc.
│   │   │   ├── dao/          # Six interfaces, JDBC services, repositories
│   │   │   ├── exception/    # Seven business exceptions
│   │   │   ├── util/         # DB config, reports, concurrency
│   │   │   └── main/         # MainModule console menu
│   │   └── resources/
│   │       └── db.properties.example
│   └── test/java/com/medicart/
│       └── MediCartTests.java
├── pom.xml
├── run.bat
├── run.sh
├── VALIDATION_STATUS.txt
└── README.md
```

## 3. Software required

1. JDK 21 or later.
2. MySQL Server 8.0 or later and MySQL Workbench (or MySQL command line).
3. Apache Maven 3.8 or later.
4. VS Code with **Extension Pack for Java** and Maven for Java extensions.

## 4. Open in VS Code

1. Download and extract this ZIP.
2. In VS Code choose **File → Open Folder**.
3. Select the extracted `MediCart_Final_Evaluation_Project` folder (the folder containing `pom.xml`).
4. Allow the Java extension to import the Maven project.
5. Confirm that VS Code is using JDK 21 or later.

## 5. Set up MySQL

1. Open MySQL Workbench.
2. Open `sql/sprint1_schema_and_seed.sql`.
3. Execute the complete script.
4. Open `sql/verify_database.sql` and execute it to check all six tables and sample counts.

**Warning:** The setup script contains `DROP DATABASE IF EXISTS medicartdb`. It deletes and recreates that database. Back up any existing `medicartdb` data before running it.

The sample data contains 10 customers, 20 medicines, 10 warehouses, 200 stock rows, 10 prescriptions and 10 orders. The stock rows are generated from 20 medicines × 10 warehouses.

## 6. Configure Java database access

1. Open `src/main/resources/`.
2. Copy `db.properties.example` and rename the copy to `db.properties`.
3. Enter your local MySQL username and password.

Example:

```properties
db.host=localhost
db.port=3306
db.name=medicartdb
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```

Do not commit your real password. `db.properties` is excluded by `.gitignore`.

## 7. Run from VS Code or terminal

Open the integrated terminal at the project root (the folder containing `pom.xml`) and run:

```bash
mvn clean test
mvn package
java -jar target/medicart-final-1.0.0.jar
```

Windows shortcut: run `run.bat` after Maven, JDK and MySQL are configured. Linux/macOS: run `./run.sh`.

You can also open `MainModule.java` and use **Run Java** in VS Code after the Maven project has been imported.

## 8. Main menu

```text
1. Customer operations
2. Medicine operations
3. Warehouse operations
4. Stock operations
5. Prescription management / pharmacist verification
6. Order operations / shipment validation
7. Domain rules demonstration
8. Reports
9. Concurrency demonstration
0. Exit
```

Each CRUD module provides Get by ID, Get all, Add, Update and Delete. Prescription management additionally provides a pending queue and pharmacist Approve/Reject actions. Order management includes shipment validation against its linked prescription.

## 9. Prescription verification demo

1. Choose **5 – Prescription management**.
2. Choose **3 – Upload / add prescription**. Enter an existing Customer ID and a document path/reference. New prescriptions are created as `Pending`.
3. Choose **6 – View pending verification queue**.
4. Choose **7 – Approve** or **8 – Reject**. Enter the prescription ID and pharmacist ID.
5. View all prescriptions to see the saved status, reviewer and verification date.
6. Try to verify the same prescription again. The service rejects the second decision.
7. In Order operations, try to ship an order with a pending/rejected linked prescription. It is changed to `On Hold` and shipment is blocked.

The console stores a document path/reference; it does not provide a binary file-upload UI or pharmacist login/identity management.

## 10. Unit tests

The JUnit 5 suite includes more than 20 test methods and covers TC01–TC10, valid and invalid business paths, reports, boundaries, composition, prescription decisions and a mocked `IOrderService` test. Service-layer mock tests do not need a live database.

Run:

```bash
mvn clean test
```

The current preparation environment did not include Maven or a configured MySQL server, so the actual Maven/JUnit run and live database integration must be executed on the evaluation computer. See `VALIDATION_STATUS.txt` for the checks completed here.

## 11. Case-study schema boundaries

The six-table schema from Sprint 1 is retained. The case study's reporting and domain requirements mention order items, prescription upload dates and warehouse-level order fulfilment, but the six-table database definition does not persist an `OrderItem` table, an order warehouse ID or a prescription upload-date column. `OrderItem`, order item collections and upload-date values are therefore domain/in-memory data; those fields cannot be reconstructed from the unchanged database after restart. The top-selling and warehouse/month reports need those additional values supplied in memory to return meaningful results. This limitation is documented rather than silently changing the required ER model.

## 12. Evaluation order

1. Show the ER diagram and execute the SQL setup/verification scripts.
2. Demonstrate Medicine inheritance, polymorphism, encapsulation and validation.
3. Show the six interfaces, seven exceptions, six reports and four concurrency scenarios.
4. Configure JDBC and demonstrate CRUD menus and pharmacist prescription verification.
5. Demonstrate order shipment hold for a pending/rejected prescription.
6. Run `mvn clean test` and show the test summary.

See `docs/CASE_STUDY_TASK_MAPPING.md` for the sprint-by-sprint task checklist and `docs/PRESENTATION_AND_DEMO.md` for a suggested presentation sequence.
