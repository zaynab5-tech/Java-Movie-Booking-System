package oracle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;

public class MovieTicketSystemA extends JFrame {

    private Connection conn;

    private CardLayout cardLayout = new CardLayout();
    private JPanel cards = new JPanel(cardLayout);

    private JTextField loginEmailField;
    private JPasswordField loginPasswordField;
    private JLabel loginStatusLabel;

    private JTextField signupNameField, signupEmailField, signupPhoneField;
    private JPasswordField signupPasswordField;
    private JLabel signupStatusLabel;

    private JLabel dashboardWelcomeLabel;

    private JComboBox<String> bookingMovieComboBox;
    private JComboBox<String> bookingShowtimeComboBox;
    private JComboBox<String> bookingRangeComboBox;
    private JComboBox<Integer> bookingTicketCountComboBox;
    private JPanel seatPanel;
    private Set<String> selectedSeats = new HashSet<>();
    private JTextArea bookingConfirmationArea;

    private int currentUserId = -1;
    private String currentUserName = "";

    public MovieTicketSystemA() {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            conn = DriverManager.getConnection(
                    "jdbc:oracle:thin:@//10.11.0.22:1521/xe",
                    "FA24cs094", "oracle");

            initializeDatabase();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "DB Connection failed: " + e.getMessage());
            System.exit(1);
        }

        setTitle("Movie Ticket Booking System (DB)");
        setSize(950, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        cards.add(createMainMenuPanel(), "MainMenu");
        cards.add(createLoginPanel(), "Login");
        cards.add(createSignupPanel(), "Signup");
        cards.add(createDashboardPanel(), "Dashboard");
        cards.add(createBookingPanel(), "Booking");

        add(cards);
        showMainMenu();
        setVisible(true);
    }

    private void initializeDatabase() throws SQLException {
        try {
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE SEQUENCE user_seq START WITH 1 INCREMENT BY 1");
        } catch (SQLException ignored) {}

        try {
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE users (user_id NUMBER PRIMARY KEY, name VARCHAR2(100) NOT NULL, email VARCHAR2(100) UNIQUE NOT NULL, password VARCHAR2(100) NOT NULL, phone VARCHAR2(20))");
        } catch (SQLException ignored) {}

        try {
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE movies (movie_id NUMBER PRIMARY KEY, title VARCHAR2(100) NOT NULL, available_seats NUMBER NOT NULL)");
        } catch (SQLException ignored) {}

        try {
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE showtimes (show_id NUMBER PRIMARY KEY, movie_id NUMBER REFERENCES movies(movie_id), show_time VARCHAR2(20) NOT NULL)");
        } catch (SQLException ignored) {}

        try {
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE bookings (booking_id NUMBER PRIMARY KEY, user_id NUMBER REFERENCES users(user_id), movie_id NUMBER REFERENCES movies(movie_id), show_id NUMBER REFERENCES showtimes(show_id), tickets NUMBER NOT NULL, seats VARCHAR2(200) NOT NULL, range_type VARCHAR2(50) NOT NULL, total_price NUMBER NOT NULL, booking_date DATE DEFAULT SYSDATE)");
        } catch (SQLException ignored) {}
    }

    private JPanel createMainMenuPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(230, 240, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);

        JLabel welcomeLabel = new JLabel("Welcome to Movie Ticket Booking System", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 28));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(welcomeLabel, gbc);

        JButton loginBtn = new JButton("Login");
        JButton signupBtn = new JButton("Sign Up");

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(loginBtn, gbc);

        gbc.gridx = 1;
        panel.add(signupBtn, gbc);

        loginBtn.addActionListener(e -> showLogin());
        signupBtn.addActionListener(e -> showSignup());

        return panel;
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;

        panel.add(new JLabel("Email:"), gbc);
        loginEmailField = new JTextField(25);
        gbc.gridx = 1;
        panel.add(loginEmailField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);
        loginPasswordField = new JPasswordField(25);
        gbc.gridx = 1;
        panel.add(loginPasswordField, gbc);

        gbc.gridy++;
        JButton loginBtn = new JButton("Login");
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(loginBtn, gbc);

        gbc.gridy++;
        loginStatusLabel = new JLabel("", SwingConstants.CENTER);
        panel.add(loginStatusLabel, gbc);

        gbc.gridy++;
        JButton backBtn = new JButton("Back");
        panel.add(backBtn, gbc);

        loginBtn.addActionListener(e -> loginUser());
        backBtn.addActionListener(e -> showMainMenu());

        return panel;
    }

    private JPanel createSignupPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Sign Up", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;

        panel.add(new JLabel("Name:"), gbc);
        signupNameField = new JTextField(25);
        gbc.gridx = 1;
        panel.add(signupNameField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Email:"), gbc);
        signupEmailField = new JTextField(25);
        gbc.gridx = 1;
        panel.add(signupEmailField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);
        signupPasswordField = new JPasswordField(25);
        gbc.gridx = 1;
        panel.add(signupPasswordField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Phone:"), gbc);
        signupPhoneField = new JTextField(25);
        gbc.gridx = 1;
        panel.add(signupPhoneField, gbc);

        gbc.gridy++;
        JButton signupBtn = new JButton("Sign Up");
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(signupBtn, gbc);

        gbc.gridy++;
        signupStatusLabel = new JLabel("", SwingConstants.CENTER);
        panel.add(signupStatusLabel, gbc);

        gbc.gridy++;
        JButton backBtn = new JButton("Back");
        panel.add(backBtn, gbc);

        signupBtn.addActionListener(e -> signupUser());
        backBtn.addActionListener(e -> showMainMenu());

        return panel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 1, 20, 20));

        dashboardWelcomeLabel = new JLabel("", SwingConstants.CENTER);
        panel.add(dashboardWelcomeLabel);

        JButton movieListBtn = new JButton("Movie List");
        JButton bookTicketBtn = new JButton("Book Ticket");
        JButton showTimesBtn = new JButton("Show Times");
        JButton myBookingsBtn = new JButton("My Bookings");
        JButton logoutBtn = new JButton("Logout");

        panel.add(movieListBtn);
        panel.add(bookTicketBtn);
        panel.add(showTimesBtn);
        panel.add(myBookingsBtn);
        panel.add(logoutBtn);

        movieListBtn.addActionListener(e -> showMovieList());
        bookTicketBtn.addActionListener(e -> showBookingPanel());
        showTimesBtn.addActionListener(e -> showShowTimes());
        myBookingsBtn.addActionListener(e -> showMyBookings());
        logoutBtn.addActionListener(e -> logout());

        return panel;
    }

    private JPanel createBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel topPanel = new JPanel();

        bookingMovieComboBox = new JComboBox<>();
        bookingShowtimeComboBox = new JComboBox<>();
        bookingRangeComboBox = new JComboBox<>(new String[]{"Front Row", "Middle Row", "Back Row"});

        bookingTicketCountComboBox = new JComboBox<>();
        for (int i = 1; i <= 10; i++) bookingTicketCountComboBox.addItem(i);

        topPanel.add(new JLabel("Movie"));
        topPanel.add(bookingMovieComboBox);
        topPanel.add(new JLabel("Show Time"));
        topPanel.add(bookingShowtimeComboBox);
        topPanel.add(new JLabel("Range"));
        topPanel.add(bookingRangeComboBox);
        topPanel.add(new JLabel("Tickets"));
        topPanel.add(bookingTicketCountComboBox);

        panel.add(topPanel, BorderLayout.NORTH);

        seatPanel = new JPanel(new GridLayout(5, 10));
        panel.add(seatPanel, BorderLayout.CENTER);

        JButton confirmBtn = new JButton("Confirm Booking");
        JButton backBtn = new JButton("Back");

        JPanel bottom = new JPanel();
        bottom.add(backBtn);
        bottom.add(confirmBtn);

        bookingConfirmationArea = new JTextArea(6, 40);
        panel.add(new JScrollPane(bookingConfirmationArea), BorderLayout.SOUTH);
        panel.add(bottom, BorderLayout.SOUTH);

        confirmBtn.addActionListener(e -> processBooking());
        backBtn.addActionListener(e -> cardLayout.show(cards, "Dashboard"));

        loadMoviesForBooking();
        return panel;
    }

    private void showMainMenu() { cardLayout.show(cards, "MainMenu"); }
    private void showLogin() { cardLayout.show(cards, "Login"); }
    private void showSignup() { cardLayout.show(cards, "Signup"); }
    private void showDashboard() { cardLayout.show(cards, "Dashboard"); }
    private void showBookingPanel() { cardLayout.show(cards, "Booking"); }

    private void loginUser() {}
    private void signupUser() {}
    private void logout() { currentUserId = -1; currentUserName = ""; showMainMenu(); }

    private void loadMoviesForBooking() {}
    private void showMovieList() {}
    private void showShowTimes() {}
    private void showMyBookings() {}
    private void processBooking() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MovieTicketSystemA::new);
    }
}