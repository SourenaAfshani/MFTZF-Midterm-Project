package service;

import dao.OrderDao;
import dao.OrderItemDao;
import dao.ProductDao;
import exception.CustomerNotFoundException;
import exception.InsufficientStockException;
import exception.OrderNotFoundException;
import exception.ProductNotFoundException;
import model.Order;
import model.OrderItem;
import model.Product;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderService implements OrderServiceImpl{
    CustomerService cs;
    ProductService ps;
    private final OrderDao orderDao;
    private final OrderItemDao orderItemDao;
    private final ProductDao productDao;

    public OrderService(CustomerService cs, ProductService ps, OrderDao orderDao, OrderItemDao orderItemDao, ProductDao productDao) {
        this.cs = cs;
        this.ps = ps;
        this.orderDao = orderDao;
        this.orderItemDao = orderItemDao;
        this.productDao = productDao;
    }
    private static final Path DATA_DIR = Paths.get("data");

    private static final Path ORDER_FILE = DATA_DIR.resolve("orders.csv");
    private static final Path ORDERITEM_FILE = DATA_DIR.resolve("orders_items.csv");


    private void initializeOrderFile() throws IOException {

        Files.createDirectories(DATA_DIR);

        if (Files.notExists(ORDER_FILE)) {
            Files.createFile(ORDER_FILE);

            try (FileWriter writer = new FileWriter(ORDER_FILE.toFile())) {

                writer.write("id,customerId,totalPrice,status\n");
            }
        }
    }
    private void initializeOrderItemFile() throws IOException {

        Files.createDirectories(DATA_DIR);

        if (Files.notExists(ORDERITEM_FILE)) {
            Files.createFile(ORDERITEM_FILE);

            try (FileWriter writer = new FileWriter(ORDERITEM_FILE.toFile())) {

                writer.write("orderId,productId,quantity,unitprice\n");
            }
        }
    }
    @Override
    public Order NewOrder(int OrderId, int CustomerId, OrderItem[] items) {
        try{
        cs.FindCustomerById(CustomerId);
        }catch(CustomerNotFoundException e){
            System.out.println(e.getMessage());
        }

        for (int i = 0; i < items.length; i++) {
            OrderItem item = items[i];

            Product product = ps.FindProductById(item.getProductId());

            if (!QuantityCheck(product,item)) {
                throw new InsufficientStockException("موجودی محصول کافی نیست");
            }
        }

        for (int i = 0; i < items.length; i++) {
            items[i].setOrderId(OrderId);

            Product product = ps.FindProductById(items[i].getProductId());
            items[i].setUnitPrice(product.getPrice());
        }
        double totalPrice = 0;

        for (int i = 0; i < items.length; i++) {
            Product product = ps.FindProductById(items[i].getProductId());
            totalPrice += product.getPrice() * items[i].getQuantity();
        }

        Order order = new Order(OrderId, CustomerId,totalPrice, "Pending");
        SaveOrderItems(items);
        SaveOrder(order);
        for(int i=0;i<items.length;i++){
            Product product=ps.FindProductById(items[i].getProductId());
            ps.QuantityReducer(product,items[i].getQuantity());
        }

        return order;
    }

    @Override
    public boolean QuantityCheck(Product pr,OrderItem Or) {
        Product product=ps.FindProductById(pr.getId());
        if(product==null){
            throw new ProductNotFoundException("محصولی با این آیدی پیدا نشد");
        }
        if(product.getQuantity()>=Or.getQuantity()){
            return true;
        }else{
            return false;
        }
    }

    @Override
    public double OrderTotal(Order or) {
        try {
            initializeOrderItemFile();
            try (Reader reader = new FileReader(ORDERITEM_FILE.toFile());
                 CSVParser parser = CSVFormat.DEFAULT.builder()
                         .setHeader()
                         .setSkipHeaderRecord(true)
                         .get()
                         .parse(reader)
            ) {
                CSVRecord[] records = parser.getRecords().toArray(new CSVRecord[0]);
                double total = 0;
                for (int i = 0; i < records.length; i++) {
                    CSVRecord record = records[i];
                    int ID = Integer.parseInt(record.get("orderId"));
                    if (ID == or.getId()) {
                        double price = Double.parseDouble(record.get("unitprice"));
                        int quantity = Integer.parseInt(record.get("quantity"));
                        total += price * quantity;
                    }
                }
                return total;


            }
        }catch(IOException e){
            throw new RuntimeException("خطا در خواندن",e);
        }
    }
    @Override
    public void SaveOrder(Order or) {
        try {
            initializeOrderFile();

            try (Writer writer = new FileWriter(ORDER_FILE.toFile(), true);
                 CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)) {
                int Id = or.getId();
                int CID = or.getCustomerId();
                double TotalPrice = or.getTotalPrice();
                String Status = or.getStatus();
                printer.printRecord(Id, CID, TotalPrice, Status);
                try {
                    orderDao.addOrder(or);
                }catch(SQLException e){
                    System.out.println("خطا در اتصال به دیتابیس"+e);
                }

            }
        }catch(IOException e){
            throw new RuntimeException("خطا در ثبت سفارش",e);
        }

    }

    @Override
    public Order OrderSearch(int OrderId) {
        try {
            initializeOrderFile();

            try (Reader reader = new FileReader(ORDER_FILE.toFile());
                 CSVParser parser = CSVFormat.DEFAULT.builder()
                         .setHeader()
                         .setSkipHeaderRecord(true)
                         .get()
                         .parse(reader)) {

                for (CSVRecord record : parser) {
                    int id = Integer.parseInt(record.get("id"));

                    if (id == OrderId) {
                        int CustomerId = Integer.parseInt(record.get("customerId"));
                        double totalPrice = Double.parseDouble(record.get("totalPrice"));
                        String Status = record.get("status");

                        return new Order(id, CustomerId, totalPrice, Status);
                    }
                }

                throw new OrderNotFoundException("همچین سفارشی در این سامانه موجود نیست");
            }

        } catch (IOException | IllegalArgumentException e) {

            try {
                Order order = orderDao.searchOrder(OrderId);

                if (order != null) {
                    return order;
                }

            } catch (SQLException s) {
                throw new RuntimeException("خطا در دریافت سفارش از دیتابیس", s);
            }
        }

        throw new OrderNotFoundException("همچین سفارشی در این سامانه موجود نیست");
    }

    @Override
    public List<Order> ShowCustomerOrder(int CustomerId) {
        try {
            initializeOrderFile();

            try (Reader reader = new FileReader(ORDER_FILE.toFile());
                 CSVParser parser = CSVFormat.DEFAULT.builder()
                         .setHeader()
                         .setSkipHeaderRecord(true)
                         .get()
                         .parse(reader)) {

                List<Order> orders = new ArrayList<>();

                for (CSVRecord record : parser) {
                    int customerId = Integer.parseInt(record.get("customerId"));

                    if (customerId == CustomerId) {
                        int id = Integer.parseInt(record.get("id"));
                        double totalPrice = Double.parseDouble(record.get("totalPrice"));
                        String Status = record.get("status");

                        orders.add(new Order(id, customerId, totalPrice, Status));
                    }
                }

                if (orders.isEmpty()) {
                    throw new CustomerNotFoundException("این مشتری هیچ سفارشی در سامانه ندارد");
                }

                return orders;
            }

        } catch (IOException | IllegalArgumentException e) {
            try {
                List<Order> orders = orderDao.showCustomerOrders(CustomerId);

                if (orders != null && !orders.isEmpty()) {
                    return orders;
                }

            } catch (SQLException s) {
                throw new RuntimeException("خطا در دریافت سفارش‌های مشتری از دیتابیس", s);
            }
        }

        throw new CustomerNotFoundException("این مشتری هیچ سفارشی در سامانه ندارد");
    }
    @Override
    public void CancelOrder(int OrderId) {
        CSVRecord[] records;
        String currentStatus = null;

        try {
            initializeOrderFile();

            try (
                    Reader reader = new FileReader(ORDER_FILE.toFile());
                    CSVParser parser = CSVFormat.DEFAULT.builder()
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .get()
                            .parse(reader)
            ) {
                records = parser.getRecords().toArray(new CSVRecord[0]);

                for (int i = 0; i < records.length; i++) {
                    CSVRecord record = records[i];
                    int id = Integer.parseInt(record.get("id"));

                    if (id == OrderId) {
                        currentStatus = record.get("status");
                        break;
                    }
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("خطا در خواندن فایل سفارش‌ها", e);
        }

        if (currentStatus == null) {
            throw new OrderNotFoundException("همچین سفارشی با این آیدی موجود نیست");
        }

        if (currentStatus.equals("Canceled")) {
            throw new IllegalStateException("این سفارش قبلاً لغو شده است");
        }

        if (currentStatus.equals("Completed")) {
            throw new IllegalStateException("سفارش تکمیل‌شده قابل لغو نیست");
        }

        try (
                Writer writer = new FileWriter(ORDER_FILE.toFile());
                CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)
        ) {
            printer.printRecord("id", "customerId", "totalPrice", "status");

            for (int i = 0; i < records.length; i++) {
                CSVRecord record = records[i];
                int id = Integer.parseInt(record.get("id"));
                String status = record.get("status");

                if (id == OrderId) {
                    status = "Canceled";
                }

                printer.printRecord(
                        record.get("id"),
                        record.get("customerId"),
                        record.get("totalPrice"),
                        status
                );
            }

        } catch (IOException e) {
            throw new RuntimeException("خطا در ذخیره سفارش‌ها", e);
        }

        try {
            orderDao.cancelOrder(OrderId);
        } catch (SQLException s) {
            System.out.println("خطا در اتصال به دیتابیس");
        }

        RestoreStock(OrderId);
    }
    @Override
    public void CompleteOrder(int OrderId) {
        CSVRecord[] records;
        boolean OrderFound = false;
        String currentStatus = null;

        try {
            initializeOrderFile();

            try (
                    Reader reader = new FileReader(ORDER_FILE.toFile());
                    CSVParser parser = CSVFormat.DEFAULT.builder()
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .get()
                            .parse(reader)
            ) {
                records = parser.getRecords().toArray(new CSVRecord[0]);

                for (int i = 0; i < records.length; i++) {
                    CSVRecord record = records[i];
                    int id = Integer.parseInt(record.get("id"));

                    if (id == OrderId) {
                        OrderFound = true;
                        currentStatus = record.get("status");
                        break;
                    }
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("خطا در خواندن فایل", e);
        }

        if (!OrderFound) {
            throw new OrderNotFoundException("همچین سفارشی با این آیدی موجود نیست");
        }

        if (currentStatus.equals("Canceled")) {
            throw new IllegalArgumentException("سفارش کنسل‌شده را نمی‌توان تکمیل کرد");
        }

        if (currentStatus.equals("Completed")) {
            throw new IllegalArgumentException("این سفارش قبلاً تکمیل شده است");
        }

        try (
                Writer writer = new FileWriter(ORDER_FILE.toFile());
                CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)
        ) {
            printer.printRecord("id", "customerId", "totalPrice", "status");

            for (int i = 0; i < records.length; i++) {
                CSVRecord record = records[i];
                String status = record.get("status");
                int id = Integer.parseInt(record.get("id"));

                if (id == OrderId) {
                    status = "Completed";
                }

                printer.printRecord(
                        record.get("id"),
                        record.get("customerId"),
                        record.get("totalPrice"),
                        status
                );
            }

        } catch (IOException e) {
            throw new RuntimeException("خطا در ذخیره سفارش‌ها", e);
        }

        try {
            orderDao.completeOrder(OrderId);
        } catch (SQLException s) {
            System.out.println("خطا در اتصال به دیتابیس");
        }
    }
    public Order[] ShowAllOrders(){
        try {
            initializeOrderFile();
            try (
                    Reader reader = new FileReader(ORDER_FILE.toFile());
                    CSVParser parser = CSVFormat.DEFAULT.builder()
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .get()
                            .parse(reader)
            ) {
                CSVRecord[] records = parser.getRecords().toArray(new CSVRecord[0]);
                if (records.length == 0) {
                    throw new OrderNotFoundException("هنوز سفارشی ثبت نشده است.");
                }
                Order[] orders = new Order[records.length];
                int index = 0;
                for (int i = 0; i < records.length; i++) {
                    CSVRecord record = records[i];
                    int id = Integer.parseInt(record.get("id"));
                    int customerid = Integer.parseInt(record.get("customerId"));
                    double totalprice = Double.parseDouble(record.get("totalPrice"));
                    String status = record.get("status");
                    Order or = new Order(id, customerid, totalprice, status);
                    orders[index] = or;
                    index++;

                }
                return orders;


            }
        }
        catch (IOException e) {
            e.printStackTrace();
            return null;
        }

    }
    public double CalculateTotalSale(){
        Order[] orders=ShowAllOrders();
        double TotalSale=0;
        for(int i=0;i< orders.length;i++){
            Order or=orders[i];
            if (or.getStatus().equals("Completed")) {
                TotalSale += OrderTotal(or);
            }
        }
        return TotalSale;

    }
    public void SaveOrderItems(OrderItem[] items) {
        try {
            initializeOrderItemFile();
            try (
                    Writer writer = new FileWriter(ORDERITEM_FILE.toFile(), true);
                    CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT)
            ) {
                for (int i = 0; i < items.length; i++) {
                    OrderItem item = items[i];
                    printer.printRecord(
                            item.getOrderId(),
                            item.getProductId(), item.getQuantity(), item.getUnitPrice());
                }
            }
        }catch (IOException e) {
            System.out.println("خطا در ذخیره جزئیات سفارش");
        }
        try {
            orderItemDao.addOrderItems(items);
        }
        catch(SQLException s){
            System.out.println("خطا در اتصال به دیتابیس");
        }
    }
    public void RestoreStock(int OrderId) {
        try {
            initializeOrderItemFile();

            try (Reader reader = new FileReader(ORDERITEM_FILE.toFile());
                 CSVParser parser = CSVFormat.DEFAULT.builder()
                         .setHeader()
                         .setSkipHeaderRecord(true)
                         .get()
                         .parse(reader)
            ) {
                CSVRecord[] records = parser.getRecords().toArray(new CSVRecord[0]);
                for (int i = 0; i < records.length; i++) {
                    CSVRecord record = records[i];
                    int orderId = Integer.parseInt(record.get("orderId"));
                    if (orderId == OrderId) {
                        int productId = Integer.parseInt(record.get("productId"));
                        int quantity = Integer.parseInt(record.get("quantity"));
                        Product product = ps.FindProductById(productId);
                        Product updatedProduct = new Product(product.getId(), product.getName(),
                                product.getCategory(),
                                product.getPrice(),
                                product.getQuantity() + quantity);
                        ps.editProduct(updatedProduct);
                    }
                }

            }
        }catch (IOException e) {
            throw new RuntimeException("خطا در بازگرداندن موجودی محصولات", e);
        }
    }

}
