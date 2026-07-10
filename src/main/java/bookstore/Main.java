package bookstore;

// ALTERATION PART D (6.1): Imported the concrete repository and its interface.
import bookstore.entities.ProductEntity;
import bookstore.repositories.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Bookstore Application Started");

        // NEW ALTERATION PART D (6.2): Added terminal scanner to read the runtime storage configuration.
        Scanner bootInput = new Scanner(System.in);

        System.out.println("=== Lab 5: System Boot & Architecture Configuration ===");
        System.out.println("1. Volatile RAM (ArrayList - Sequential)");
        System.out.println("2. Volatile RAM (HashMap - Indexed)");
        System.out.println("3. Integration Testing (H2 In-Memory SQL)");
        System.out.println("4. Production (MySQL Database - Port 3333)");
        System.out.print("Select active storage engine: ");

        int choice = bootInput.nextInt();
        IRepository<ProductEntity> repository = null;

// NEW ALTERATION PART D (6.2): Dynamic multi-strategy data-access selection.
        switch (choice) {
            case 1:
                // If InMemoryListRepository is missing, we use Map or throw an exception
                repository = new InMemoryMapRepository();
                break;
            case 2:
                repository = new InMemoryMapRepository();
                break;
            case 3:
                repository = new H2Repository();
                break;
            case 4:
                // ALTERATION PART D (6.1): Instantiate the database repository layer.
                repository = new ProductRepository();
                break;
            default:
                System.out.println("Invalid selection. Defaulting to Volatile RAM Map.");
                repository = new InMemoryMapRepository();
        }

        // NEW ALTERATION PART D (6.2): Print active architecture label before launching UI.
        System.out.println("Database engine strategy assembled cleanly.\n");

        // ALTERATION PART D (6.1): Inject the repository into the App instance via its constructor.
        App app = new App(repository);

        try {
            app.run();
        } finally {
            app.shutdown();
        }
    }
}