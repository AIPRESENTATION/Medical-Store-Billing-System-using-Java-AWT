import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

class MedicalStoreApp extends JFrame {
    private JTextField nameField, priceField, quantityField,clearfiled;
    private JTextArea billArea;
    private ArrayList<Product> products = new ArrayList<>();

    MedicalStoreApp() {
        // Frame settings
        setTitle("KANNA MEDICAL STORE BILL");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(8, 2,2,2));
	JLabel panelHeader = new JLabel("<html><u>KANNA</u> <u>MEDICAL</u> <u>STORE BILL</u>	</html>", SwingConstants.CENTER);
	panelHeader.setFont(new Font("Arial", Font.BOLD, 16));  // Set font size and style
	inputPanel.add(panelHeader);

	inputPanel.add(new JLabel("\t\t\t\t"));
        inputPanel.add(new JLabel("Product Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Price:"));
        priceField = new JTextField();
        inputPanel.add(priceField);

        inputPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        inputPanel.add(quantityField);

        JButton addButton = new JButton("Add Product");
        inputPanel.add(addButton);

        JButton newBillButton = new JButton("New Bill");
        inputPanel.add(newBillButton);

        JButton saveBillButton = new JButton("Save Bill");
        inputPanel.add(saveBillButton);

        JButton exitButton = new JButton("Exit");
        inputPanel.add(exitButton);

        billArea = new JTextArea();
        JScrollPane scrollPane = new JScrollPane(billArea);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

   
        addButton.addActionListener(new ActionListener() {
       
            public void actionPerformed(ActionEvent e) {
                addProduct();
            }
        });

        newBillButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                startNewBill();
            }
        });

        saveBillButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveCurrentBill();
            }
        });

        exitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                exitApplication();
            }
        });

        setVisible(true);
    }

    private void addProduct() {
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Product name cannot be empty", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double price = Double.parseDouble(priceField.getText());
            int quantity = Integer.parseInt(quantityField.getText());

            if (price < 0 || quantity < 0) {
                JOptionPane.showMessageDialog(this, "Price and quantity must be positive", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Product product = new Product(name, price, quantity);
            products.add(product);
            displayBill();
            clearFields();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid data ", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void displayBill() {
        billArea.setText("  KANNA MEDICAL STORE BILL \n");
        double total = 0;

        for (Product p : products) {
            double lineTotal = p.getPrice() * p.getQuantity();
            String line = p.getName() + " - " + p.getQuantity() + " x $" + String.format("%.2f", p.getPrice()) + " = $" + String.format("%.2f", lineTotal) + "\n";
            billArea.append(line);
            total += lineTotal;
        }

        // Adding total amount at the end of the bill in the same note.
        String totalLine = "\nTotal: $" + String.format("%.2f", total);
        billArea.append(totalLine);
    }

    private void saveCurrentBill() {
        if (products.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No products to save in the bill!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        StringBuilder billContent = new StringBuilder("KANNA MEDICAL STORE BILL:\n");
        double total = 0;

        for (Product p : products) {
            double lineTotal = p.getPrice() * p.getQuantity();
            String line = p.getName() + " - " + p.getQuantity() + " x $" + String.format("%.2f", p.getPrice()) + " = $" + String.format("%.2f", lineTotal) + "\n";
            billContent.append(line);
            total += lineTotal;
        }

        String totalLine = "\nTotal: $" + String.format("%.2f", total);
        billContent.append(totalLine);
        saveBillToFile(billContent.toString());
    }

    private void saveBillToFile(String content) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy MM dd HH mm ss"));
        String fileName = "MedicalStoreBill_" + timestamp + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write(content);
            JOptionPane.showMessageDialog(this, "Bill saved successfully as " + fileName, "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving bill to file.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void startNewBill() {
        products.clear();  // Clear the list of products
        billArea.setText("");  // Clear the bill area
        clearFields();  // Clear input fields
    }

    private void clearFields() {
        nameField.setText("");
        priceField.setText("");
        quantityField.setText("");
    }

    private void exitApplication() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to exit?", "Exit Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);  // Exit the application
        }
    }

    public static void main(String[] args) {
        new MedicalStoreApp();
    }
}
class Product {
    private String name;
    private double price;
    private int quantity;

    public Product(String name, double price, int quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }
}
