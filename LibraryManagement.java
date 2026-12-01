import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LibraryManagement extends JFrame {

    JTextField id = new JTextField();
    JTextField title = new JTextField();
    JTextField author = new JTextField();
    JTextField quantity = new JTextField();
    JTextArea output = new JTextArea();

    Connection con;

    public LibraryManagement() throws Exception {

        String password = JOptionPane.showInputDialog(
            "Enter MySQL Password");

        con = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/library",
            "root", password);

        setTitle("Library Management System");
        setSize(750, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));

        form.add(new JLabel("Book ID:"));
        form.add(id);
        form.add(new JLabel("Book Title:"));
        form.add(title);
        form.add(new JLabel("Author:"));
        form.add(author);
        form.add(new JLabel("Quantity:"));
        form.add(quantity);

        JPanel buttons = new JPanel();

        String[] names = {
            "Add Book", "View Books",
            "Search Book", "Update Book",
            "Delete Book"
        };

        for (String name : names) {
            JButton b = new JButton(name);
            buttons.add(b);
            b.addActionListener(e -> action(name));
        }

        output.setEditable(false);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);

        setVisible(true);
    }

    void action(String name) {
        try {
            if (name.equals("Add Book")) {
                PreparedStatement p = con.prepareStatement(
                    "INSERT INTO books(title,author,quantity) VALUES(?,?,?)");

                p.setString(1, title.getText());
                p.setString(2, author.getText());
                p.setInt(3, Integer.parseInt(quantity.getText()));
                p.executeUpdate();
                p.close();

                JOptionPane.showMessageDialog(this, "Book Added!");
            }

            else if (name.equals("Update Book")) {
                PreparedStatement p = con.prepareStatement(
                    "UPDATE books SET title=?,author=?,quantity=? WHERE id=?");

                p.setString(1, title.getText());
                p.setString(2, author.getText());
                p.setInt(3, Integer.parseInt(quantity.getText()));
                p.setInt(4, Integer.parseInt(id.getText()));

                int n = p.executeUpdate();
                p.close();
                JOptionPane.showMessageDialog(this,
                    n > 0 ? "Book Updated!" : "Book Not Found");
            }

            else if (name.equals("Delete Book")) {
                PreparedStatement p = con.prepareStatement(
                    "DELETE FROM books WHERE id=?");

                p.setInt(1, Integer.parseInt(id.getText()));

                int n = p.executeUpdate();
                p.close();
                JOptionPane.showMessageDialog(this,
                    n > 0 ? "Book Deleted!" : "Book Not Found");
            }

            else {
                String sql = "SELECT * FROM books";

                if (name.equals("Search Book")) {
                    sql += " WHERE title LIKE ?";
                }

                PreparedStatement p = con.prepareStatement(sql);

                if (name.equals("Search Book")) {
                    p.setString(1, "%" + title.getText() + "%");
                }

                ResultSet r = p.executeQuery();

                output.setText("ID | Title | Author | Quantity\n\n");

                while (r.next()) {
                    output.append(
                        r.getInt("id") + " | " +
                        r.getString("title") + " | " +
                        r.getString("author") + " | " +
                        r.getInt("quantity") + "\n");
                }

                r.close();
                p.close();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            new LibraryManagement();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }
}