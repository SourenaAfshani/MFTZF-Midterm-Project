package service;
import config.DatabaseConnection;
import dao.ProductDao;
import exception.DuplicateIdException;
import exception.InsufficientStockException;
import exception.ProductNotFoundException;
import model.OrderItem;
import model.Product;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.Reader;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import model.Product;

public class ProductService implements ProductServiceImpl{
   private final ProductDao productDao;

    public ProductService(ProductDao productDao) {
        this.productDao = productDao;
    }
    private static final Path DATA_DIR = Paths.get("data");

    private static final Path PRODUCT_FILE = DATA_DIR.resolve("products.csv");

    private void initializeProductFile() throws IOException {

        Files.createDirectories(DATA_DIR);

        if (Files.notExists(PRODUCT_FILE)) {
            Files.createFile(PRODUCT_FILE);

            try (FileWriter writer = new FileWriter(PRODUCT_FILE.toFile(),true)) {

                writer.write("id,name,category,price,quantity\n");
            }
        }
    }
    @Override
    public List<Product> ShowAllProducts() {

        List<Product> prdArray = new ArrayList<>();

        try {
            initializeProductFile();

            try (
                    Reader reader = new FileReader(PRODUCT_FILE.toFile());
                    CSVParser parser = CSVFormat.DEFAULT.builder()
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .get()
                            .parse(reader)
            ) {

                for (CSVRecord record : parser) {

                    int id = Integer.parseInt(record.get("id"));
                    String name = record.get("name");
                    String category = record.get("category");
                    double price = Double.parseDouble(record.get("price"));
                    int quantity = Integer.parseInt(record.get("quantity"));

                    Product prc = new Product(id, name, category, price, quantity);

                    prdArray.add(prc);
                }

                return prdArray;
            }

        } catch (IOException | IllegalArgumentException e) {

            try {
                prdArray = productDao.ShowAllProducts();

                if (prdArray != null) {
                    return prdArray;
                }

            } catch (SQLException ex) {
                throw new RuntimeException("خطا در دریافت محصولات از دیتابیس", ex);
            }
        }

        throw new ProductNotFoundException("هنوز کالایی ثبت نشده است.");
    }

    @Override

    public Product FindProductById(int id) throws ProductNotFoundException {

        try {
            initializeProductFile();

            try (
                    Reader reader = new FileReader(PRODUCT_FILE.toFile());
                    CSVParser parser = CSVFormat.DEFAULT.builder()
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .get()
                            .parse(reader)
            ) {

                for (CSVRecord record : parser) {

                    int ID = Integer.parseInt(record.get("id"));

                    if (ID == id) {

                        String name = record.get("name");
                        String category = record.get("category");
                        double price = Double.parseDouble(record.get("price"));
                        int quantity = Integer.parseInt(record.get("quantity"));

                        return new Product(id, name, category, price, quantity);
                    }
                }

                throw new ProductNotFoundException("هیچ کالایی با این آیدی پیدا نشد");
            }
        } catch (IOException | IllegalArgumentException e) {
            try {
                Product product = productDao.FindProductById(id);
                if (product != null) {
                    return product;
                }
            } catch (SQLException s) {
                throw new RuntimeException("خطا در دریافت محصول از دیتابیس", s);
            }
        }

        throw new ProductNotFoundException("هیچ کالایی با این آیدی پیدا نشد");
    }


    @Override
    public void addProduct(Product pr) {

        try {

            initializeProductFile();

            try (FileWriter writer = new FileWriter(PRODUCT_FILE.toFile(), true);

                    CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)) {

                try {
                    FindProductById(pr.getId());

                    throw new DuplicateIdException("این آیدی قبلاً در فایل ذخیره شده است");

                } catch (ProductNotFoundException e) {
                }

                printer.printRecord(
                        pr.getId(),
                        pr.getName(),
                        pr.getCategory(),
                        pr.getPrice(),
                        pr.getQuantity()
                );
            }

            productDao.addProduct(pr);

        } catch (IOException | SQLException e) {

            throw new RuntimeException("خطا در ذخیره محصول", e);
        }
    }

    @Override
    public void removeProduct(Product pr) {
        CSVRecord[] records;
        CSVRecord[] records2;
        int index=0;
        FindProductById(pr.getId());

        try {
            initializeProductFile();

            try (
                    Reader reader = new FileReader(PRODUCT_FILE.toFile());
                    CSVParser parser = CSVFormat.DEFAULT.builder()
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .get()
                            .parse(reader);

            ) {
                records = parser.getRecords().toArray(new CSVRecord[0]);
                records2 = new CSVRecord[records.length];
                for (int i = 0; i < records.length; i++) {
                    CSVRecord record = records[i];
                    int id = Integer.parseInt(record.get("id"));
                    if (id != pr.getId()) {
                        records2[index] = record;
                        index++;

                    }
                }

            }
        }catch(IOException e){
            throw new RuntimeException("خطا در خواندن",e);

        }
        try {
            initializeProductFile();
            try (FileWriter writer = new FileWriter(PRODUCT_FILE.toFile(),true);
                 CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)) {
                printer.printRecord("id", "name", "category", "price", "quantity");
                for (int j = 0; j < index; j++) {
                    CSVRecord record2 = records2[j];
                    printer.printRecord(
                            record2.get("id"), record2.get("name"), record2.get("category"),
                            record2.get("price"), record2.get("quantity")
                    );
                }
            }
        }catch(IOException e){
            throw new RuntimeException("خطا در ذخیره فایل", e);
        }
        try {
            productDao.removeProduct(pr.getId());
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    @Override

    public void editProduct(Product pr) {
        FindProductById(pr.getId());

        CSVRecord[] records;
        try {
            initializeProductFile();

            try (
                    Reader reader = new FileReader(PRODUCT_FILE.toFile());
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

        try (
                FileWriter writer = new FileWriter(PRODUCT_FILE.toFile(),true);
                CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)
        ) {
            printer.printRecord("id", "name", "category", "price", "quantity");

            for (int i = 0; i < records.length; i++) {
                CSVRecord record = records[i];

                int id = Integer.parseInt(record.get("id"));
                String name = record.get("name");
                String category = record.get("category");
                double price = Double.parseDouble(record.get("price"));
                int quantity = Integer.parseInt(record.get("quantity"));

                if (id == pr.getId()) {
                    name = pr.getName();
                    category = pr.getCategory();
                    price = pr.getPrice();
                    quantity = pr.getQuantity();
                }

                printer.printRecord(id, name, category, price, quantity);
            }

        } catch (IOException e) {
            throw new RuntimeException("خطا در ذخیره فایل", e);
        }
    }

    public void QuantityReducer(Product pr, int quantity) {
        FindProductById(pr.getId());
        if (quantity <= 0) {
            throw new IllegalArgumentException("تعداد باید بیشتر از صفر باشد.");
        }
        if (pr.getQuantity() < quantity) {
            throw new InsufficientStockException("موجودی کالا کافی نیست.");
        }
        int newQuantity = pr.getQuantity() - quantity;
        Product newProduct = new Product(
                pr.getId(),
                pr.getName(),
                pr.getCategory(),
                pr.getPrice(),
                newQuantity
        );
        editProduct(newProduct);
        try {
            productDao.editProduct(newProduct);
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    public Product[] ShowLowStockProducts(){
        List<Product> products=ShowAllProducts();
        Product[] LowStockProducts=new Product[products.size()];
        int index=0;
        for(int i=0;i<products.size();i++){
            Product prc=products.get(i);
            if(prc.getQuantity()<5){
                LowStockProducts[index]=prc;
                index++;

            }
        }
        return LowStockProducts;

    }
    public Product[] ShowOutOfStockProducts(){
        List<Product> products=ShowAllProducts();
        Product[] OutOfStockProducts=new Product[products.size()];
        int index=0;
        for(int i=0;i<products.size();i++){
            Product prc=products.get(i);
            if(prc.getQuantity()==0){
                OutOfStockProducts[index]=prc;
                index++;

            }
        }
        return OutOfStockProducts;

    }

}
