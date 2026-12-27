package service;

import dao.ProductDao;
import exception.CustomerNotFoundException;
import exception.DuplicateIdException;
import exception.ProductNotFoundException;
import model.Customer;
import model.Product;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class CustomerService implements CustomerServiceImpl{
    private final ProductDao productDao;

    public CustomerService(ProductDao productDao) {
        this.productDao = productDao;
    }
    private static final Path DATA_DIR = Paths.get("data");

    private static final Path CUSTOMER_FILE = DATA_DIR.resolve("customers.csv");

    private void initializeCustomerFile() throws IOException {

        Files.createDirectories(DATA_DIR);

        if (Files.notExists(CUSTOMER_FILE)) {
            Files.createFile(CUSTOMER_FILE);

            try (FileWriter writer = new FileWriter(CUSTOMER_FILE.toFile(),true)) {

                writer.write("id,name,phone\n");
            }
        }
    }
    @Override
    public Customer[] ShowAllCustomers() {
        try {
            initializeCustomerFile();
        try (
                    Reader reader = new FileReader(CUSTOMER_FILE.toFile());

                    CSVParser parser = CSVFormat.DEFAULT.builder()
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .get()
                            .parse(reader)
            ) {
                CSVRecord[] records = parser.getRecords().toArray(new CSVRecord[0]);
                Customer[] cusArray = new Customer[records.length];
                int index = 0;
                for (int i = 0; i < records.length; i++) {
                    CSVRecord record = records[i];
                    int id = Integer.parseInt(record.get("id"));
                    String name = record.get("name");
                    String phone = record.get("phone");
                    Customer cr = new Customer(id, name, phone);
                    cusArray[index] = cr;
                    index++;

                }
                return cusArray;

            }
        }catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Customer FindCustomerById(int id) {
        try {
            initializeCustomerFile();
            try (
                    Reader reader = new FileReader(CUSTOMER_FILE.toFile());
                    CSVParser parser = CSVFormat.DEFAULT.builder()
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .get()
                            .parse(reader)
            ) {
                CSVRecord[] records = parser.getRecords().toArray(new CSVRecord[0]);
                Customer cr = null;
                for (int i = 0; i < records.length; i++) {
                    CSVRecord record = records[i];
                    int ID = Integer.parseInt(record.get("id"));
                    if (ID == id) {
                        String name = record.get("name");
                        String phone = record.get("phone");
                        cr = new Customer(id, name, phone);
                        break;
                    }

                }
                if (cr == null) {
                    throw new CustomerNotFoundException("هیچ مشتری ای با این ایدی پیدا نشد");
                }
                return cr;

            }
        }catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public void addCustomer(Customer cr) {
        try {
            initializeCustomerFile();
            try (Writer writer = new FileWriter(CUSTOMER_FILE.toFile(), true);
                 CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)) {
                int id = cr.getId();
                String name = cr.getName();
                String phone = cr.getPhoneNumber();
                try {
                    FindCustomerById(id);
                    throw new DuplicateIdException("این ایدی قبلا در فایل ذخیره شده است");

                } catch (ProductNotFoundException e) {
                }
                printer.printRecord(id, name, phone);

            }
        }catch(IOException e){
            System.out.println("خطا در خواندن و نوشتن در فایل");

        }

    }

    @Override
    public void removeCustomer(Customer cr) {
        int index = 0;
        CSVRecord[] records;
        CSVRecord[] records2;

        try {
            FindCustomerById(cr.getId());
        } catch (CustomerNotFoundException csn) {
            System.out.println(csn.getMessage());
            return;
        }

        try {
            initializeCustomerFile();

            try (
                    Reader reader = new FileReader(CUSTOMER_FILE.toFile());
                    CSVParser parser = CSVFormat.DEFAULT.builder()
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .get()
                            .parse(reader)
            ) {
                records = parser.getRecords().toArray(new CSVRecord[0]);
                records2 = new CSVRecord[records.length];

                for (int i = 0; i < records.length; i++) {
                    CSVRecord record = records[i];
                    int id = Integer.parseInt(record.get("id"));

                    if (id != cr.getId()) {
                        records2[index] = record;
                        index++;
                    }
                }

            } catch (IOException e) {
                throw new RuntimeException("خطا در خواندن فایل", e);
            }

            try (
                    FileWriter writer = new FileWriter(CUSTOMER_FILE.toFile());
                    CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)
            ) {
                printer.printRecord("id", "name", "phone");

                for (int j = 0; j < index; j++) {
                    CSVRecord record2 = records2[j];

                    printer.printRecord(
                            record2.get("id"),
                            record2.get("name"),
                            record2.get("phone")
                    );
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("خطا در ذخیره فایل", e);
        }
    }
    @Override

    public void editCustomer( Customer cr) {
        try {
            FindCustomerById(cr.getId());
        }
        catch (CustomerNotFoundException csn){
            System.out.println(csn.getMessage());
        }
        CSVRecord[] records;
        try {
            initializeCustomerFile();
            try (
                    Reader reader = new FileReader("src/data/customers.csv");
                    CSVParser parser = CSVFormat.DEFAULT.builder()
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .get()
                            .parse(reader)
            ) {
                records = parser.getRecords().toArray(new CSVRecord[0]);

            }
        }catch (IOException e) {
            throw new RuntimeException("خطا در خواندن فایل", e);
        }
        try {
            initializeCustomerFile();
            try (
                    FileWriter writer = new FileWriter("src/data/customers.csv");
                    CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)
            ) {
                printer.printRecord("id", "name", "phone");

                for (int i = 0; i < records.length; i++) {
                    CSVRecord record = records[i];

                    int forid = Integer.parseInt(record.get("id"));
                    String name = record.get("name");
                    String phone = record.get("phone");

                    if (forid == cr.getId()) {
                        name = cr.getName();
                        phone = cr.getPhoneNumber();
                    }

                    printer.printRecord(forid, name, phone);
                }

            }
        } catch (IOException e) {
            throw new RuntimeException("خطا در ذخیره فایل", e);
        }
    }

}
