import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame{
  public static final String LOGIN="LOGIN";
  public static final String REGISTER="REGISTER";
  public static final String HOME="HOME";
  public static final String SEARCH="SEARCH";
  public static final String RESULTS="RESULTS";
  public static final String PASSENGER="PASSENGER";
  public static final String CONFIRMATION="CONFIRMATION";
  public static final String ETICKET="ETICKET";
  public static final String BOOKINGS="BOOKINGS";
  public static final String PROFILE="PROFILE";
  private CardLayout cardLayout;
  private JPanel cardPanel;
  private LoginPanel loginPanel;
  private RegisterPanel registerPanel;
  private HomePanel homePanel;
  private FlightSearchPanel flightSearchPanel;
  private FlightResultsPanel flightResultsPanel;
  private PassengerDetailsPanel passengerDetailsPanel;
  private BookingConfirmationPanel bookingConfirmationPanel;
  private ETicketPanel eTicketPanel;
  private MyBookingsPanel myBookingsPanel;
  private ProfilePanel profilePanel;
  private String loggedInUserEmail;
  public MainFrame(){
    setTitle("SkyBook - Flight Booking System");
    setSize(850,600);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setResizable(false);
    setLocationRelativeTo(null);
    cardLayout=new CardLayout();
    cardPanel=new JPanel(cardLayout);
    loginPanel=new LoginPanel(this);
    registerPanel=new RegisterPanel(this);
    homePanel=new HomePanel(this);
    flightSearchPanel=new FlightSearchPanel(this);
    flightResultsPanel=new FlightResultsPanel(this);
    passengerDetailsPanel=new PassengerDetailsPanel(this);
    bookingConfirmationPanel=new BookingConfirmationPanel(this);
    eTicketPanel=new ETicketPanel(this);
    myBookingsPanel=new MyBookingsPanel(this);
    profilePanel=new ProfilePanel(this);
    cardPanel.add(loginPanel,LOGIN);
    cardPanel.add(registerPanel,REGISTER);
    cardPanel.add(homePanel,HOME);
    cardPanel.add(flightSearchPanel,SEARCH);
    cardPanel.add(flightResultsPanel,RESULTS);
    cardPanel.add(passengerDetailsPanel,PASSENGER);
    cardPanel.add(bookingConfirmationPanel,CONFIRMATION);
    cardPanel.add(eTicketPanel,ETICKET);
    cardPanel.add(myBookingsPanel,BOOKINGS);
    cardPanel.add(profilePanel,PROFILE);
    add(cardPanel);
    showCard(LOGIN);
  }
  public void showCard(String cardName){
    cardLayout.show(cardPanel,cardName);
  }
  public void goToHome(String userEmail){
    loggedInUserEmail=userEmail;
    homePanel.setWelcomeMessage(userEmail);
    showCard(HOME);
  }
  public void goToHomeDashboard(){
    homePanel.showDashboardScreen();
    showCard(HOME);
  }
  public void goToSearch(){
    showCard(SEARCH);
  }
  public void goToResults(){
    flightResultsPanel.loadFlights();
    showCard(RESULTS);
  }
  public void goToResults(List<Flight>searchResults){
    flightResultsPanel.loadSearchResults(searchResults);
    showCard(RESULTS);
  }
  public void goToPassengerDetails(Flight selectedFlight){
    passengerDetailsPanel.setFlight(selectedFlight);
    showCard(PASSENGER);
  }
  public void goToConfirmation(Booking booking){
    bookingConfirmationPanel.setBooking(booking);
    showCard(CONFIRMATION);
  }
  public void goToETicket(Booking booking){
    eTicketPanel.setBooking(booking);
    showCard(ETICKET);
  }
  public void goToETicketFromMyBookings(Booking booking){
    eTicketPanel.setBookingFromMyBookings(booking);
    showCard(ETICKET);
  }
  public void goToBookings(){
    myBookingsPanel.loadBookings(loggedInUserEmail);
    showCard(BOOKINGS);
  }
  public void goToProfile(String userEmail){
    profilePanel.loadProfile(userEmail);
    showCard(PROFILE);
  }
  public void goToLogin(){
    showCard(LOGIN);
  }
  public void goToRegister(){
    showCard(REGISTER);
  }
  public static void main(String[]args){
    SwingUtilities.invokeLater(()->{
      MainFrame frame=new MainFrame();
      frame.setVisible(true);
    }
    );
  }
}

class LoginPanel extends JPanel{
  private MainFrame mainFrame;
  private JTextField emailField;
  private JPasswordField passwordField;
  public LoginPanel(MainFrame mainFrame){
    this.mainFrame=mainFrame;
    setLayout(null);
    JLabel titleLabel=new JLabel("SkyBook",SwingConstants.CENTER);
    titleLabel.setFont(new Font("Serif",Font.BOLD,30));
    titleLabel.setBounds(300,30,250,50);
    add(titleLabel);
    JLabel emailLabel=new JLabel("Email:");
    emailLabel.setBounds(250,140,100,25);
    add(emailLabel);
    emailField=new JTextField();
    emailField.setBounds(360,140,220,25);
    add(emailField);
    JLabel passwordLabel=new JLabel("Password:");
    passwordLabel.setBounds(250,180,100,25);
    add(passwordLabel);
    passwordField=new JPasswordField();
    passwordField.setBounds(360,180,220,25);
    add(passwordField);
    JButton loginButton=new JButton("Login");
    loginButton.setBounds(320,240,100,30);
    add(loginButton);
    JButton registerButton=new JButton("Register");
    registerButton.setBounds(440,240,120,30);
    add(registerButton);
    loginButton.addActionListener(this::handleLogin);
    registerButton.addActionListener(e->mainFrame.goToRegister());
  }
  private void handleLogin(ActionEvent e){
    String email=emailField.getText().trim();
    String password=new String(passwordField.getPassword());
    if(email.isEmpty()||password.isEmpty()){
      JOptionPane.showMessageDialog(this,"Please enter both email and password.","Login Failed",JOptionPane.WARNING_MESSAGE);
      return;
    }
    boolean loginSuccessful=UserDAO.loginUser(email,password);
    if(loginSuccessful){
      passwordField.setText("");
      mainFrame.goToHome(email);
    }
    else{
      JOptionPane.showMessageDialog(this,"Invalid email or password.","Login Failed",JOptionPane.ERROR_MESSAGE);
      passwordField.setText("");
    }
  }
}

class RegisterPanel extends JPanel{
  private MainFrame mainFrame;
  private JTextField nameField;
  private JTextField emailField;
  private JTextField phoneField;
  private JPasswordField passwordField;
  public RegisterPanel(MainFrame mainFrame){
    this.mainFrame=mainFrame;
    setLayout(null);
    JLabel titleLabel=new JLabel("Create an Account",SwingConstants.CENTER);
    titleLabel.setFont(new Font("Serif",Font.BOLD,22));
    titleLabel.setBounds(280,20,300,40);
    add(titleLabel);
    JLabel nameLabel=new JLabel("Full Name:");
    nameLabel.setBounds(200,90,120,25);
    add(nameLabel);
    nameField=new JTextField();
    nameField.setBounds(330,90,250,25);
    add(nameField);
    JLabel emailLabel=new JLabel("Email:");
    emailLabel.setBounds(200,130,120,25);
    add(emailLabel);
    emailField=new JTextField();
    emailField.setBounds(330,130,250,25);
    add(emailField);
    JLabel phoneLabel=new JLabel("Phone:");
    phoneLabel.setBounds(200,170,120,25);
    add(phoneLabel);
    phoneField=new JTextField();
    phoneField.setBounds(330,170,250,25);
    add(phoneField);
    JLabel passwordLabel=new JLabel("Password:");
    passwordLabel.setBounds(200,210,120,25);
    add(passwordLabel);
    passwordField=new JPasswordField();
    passwordField.setBounds(330,210,250,25);
    add(passwordField);
    JButton registerButton=new JButton("Register");
    registerButton.setBounds(300,270,120,30);
    add(registerButton);
    JButton backButton=new JButton("Back to Login");
    backButton.setBounds(440,270,140,30);
    add(backButton);
    registerButton.addActionListener(e->handleRegister());
    backButton.addActionListener(e->{
      clearFields();
      mainFrame.goToLogin();
    }
    );
  }
  private void handleRegister(){
    String name=nameField.getText().trim();
    String email=emailField.getText().trim();
    String phone=phoneField.getText().trim();
    String password=new String(passwordField.getPassword());
    if(name.isEmpty()||email.isEmpty()||phone.isEmpty()||password.isEmpty()){
      JOptionPane.showMessageDialog(this,"Please fill in all fields.","Registration Failed",JOptionPane.WARNING_MESSAGE);
      return;
    }
    boolean registered=UserDAO.registerUser(name,email,phone,password);
    if(registered){
      JOptionPane.showMessageDialog(this,"Registration successful! Please log in.","Success",JOptionPane.INFORMATION_MESSAGE);
      clearFields();
      mainFrame.goToLogin();
    }
    else{
      JOptionPane.showMessageDialog(this,"Registration failed. Email may already exist.","Registration Error",JOptionPane.ERROR_MESSAGE);
    }
  }
  private void clearFields(){
    nameField.setText("");
    emailField.setText("");
    phoneField.setText("");
    passwordField.setText("");
  }
}

class HomePanel extends JPanel{
  private MainFrame mainFrame;
  private JLabel welcomeLabel;
  private JButton searchButton;
  private JButton myBookingsButton;
  private JButton profileButton;
  private JButton logoutButton;
  private String loggedInEmail;
  public HomePanel(MainFrame mainFrame){
    this.mainFrame=mainFrame;
    setLayout(null);
    welcomeLabel=new JLabel("Welcome!",SwingConstants.CENTER);
    welcomeLabel.setFont(new Font("Serif",Font.BOLD,22));
    welcomeLabel.setBounds(225,30,400,40);
    add(welcomeLabel);
    searchButton=new JButton("Search Flights");
    searchButton.setFont(new Font("SansSerif",Font.BOLD,14));
    searchButton.setBounds(300,120,250,40);
    add(searchButton);
    myBookingsButton=new JButton("My Bookings");
    myBookingsButton.setFont(new Font("SansSerif",Font.BOLD,14));
    myBookingsButton.setBounds(230,200,180,40);
    add(myBookingsButton);
    profileButton=new JButton("Profile");
    profileButton.setFont(new Font("SansSerif",Font.BOLD,14));
    profileButton.setBounds(440,200,180,40);
    add(profileButton);
    logoutButton=new JButton("Logout");
    logoutButton.setFont(new Font("SansSerif",Font.BOLD,14));
    logoutButton.setBounds(335,260,180,40);
    add(logoutButton);
    searchButton.addActionListener(e->mainFrame.goToSearch());
    myBookingsButton.addActionListener(e->mainFrame.goToBookings());
    profileButton.addActionListener(e->mainFrame.goToProfile(loggedInEmail));
    logoutButton.addActionListener(e->mainFrame.goToLogin());
  }
  public void setWelcomeMessage(String userEmail){
    loggedInEmail=userEmail;
    String[]user=UserDAO.getUserProfile(userEmail);
    if(user!=null){
      welcomeLabel.setText("Welcome, "+user[0]+"!");
    }
    else{
      welcomeLabel.setText("Welcome!");
    }
  }
  public void showDashboardScreen(){
    String[]user=UserDAO.getUserProfile(loggedInEmail);
    if(user!=null){
      welcomeLabel.setText("Welcome, "+user[0]+"!");
    }
    else{
      welcomeLabel.setText("Welcome!");
    }
  }
}

class FlightSearchPanel extends JPanel{
  private MainFrame mainFrame;
  private JLabel titleLabel;
  private JLabel fromLabel;
  private JComboBox<String>fromCombo;
  private JLabel toLabel;
  private JComboBox<String>toCombo;
  private JLabel dateLabel;
  private JTextField dateField;
  private JButton searchButton;
  private JButton backButton;
  public FlightSearchPanel(MainFrame mainFrame){
    this.mainFrame=mainFrame;
    setLayout(null);
    titleLabel=new JLabel("Search Flights",SwingConstants.CENTER);
    titleLabel.setFont(new Font("Serif",Font.BOLD,24));
    titleLabel.setBounds(225,30,400,40);
    add(titleLabel);
    fromLabel=new JLabel("From:");
    fromLabel.setFont(new Font("SansSerif",Font.BOLD,14));
    fromLabel.setBounds(210,100,100,25);
    add(fromLabel);
    fromCombo=new JComboBox<>(SampleData.CITIES);
    fromCombo.setBounds(350,100,220,30);
    add(fromCombo);
    toLabel=new JLabel("To:");
    toLabel.setFont(new Font("SansSerif",Font.BOLD,14));
    toLabel.setBounds(210,145,100,25);
    add(toLabel);
    toCombo=new JComboBox<>(SampleData.CITIES);
    toCombo.setSelectedIndex(1);
    toCombo.setBounds(350,145,220,30);
    add(toCombo);
    dateLabel=new JLabel("Travel Date:");
    dateLabel.setFont(new Font("SansSerif",Font.BOLD,14));
    dateLabel.setBounds(210,190,100,25);
    add(dateLabel);
    dateField=new JTextField();
    dateField.setBounds(350,190,220,30);
    add(dateField);
    searchButton=new JButton("Search Flights");
    searchButton.setFont(new Font("SansSerif",Font.BOLD,14));
    searchButton.setBounds(300,250,250,40);
    add(searchButton);
    backButton=new JButton("Back");
    backButton.setFont(new Font("SansSerif",Font.BOLD,14));
    backButton.setBounds(350,310,150,40);
    add(backButton);
    searchButton.addActionListener(e->handleSearch());
    backButton.addActionListener(e->mainFrame.goToHomeDashboard());
  }
  private void handleSearch(){
    String from=(String)fromCombo.getSelectedItem();
    String to=(String)toCombo.getSelectedItem();
    String date=dateField.getText().trim();
    if(from.equals(to)){
      JOptionPane.showMessageDialog(this,"Origin and destination cannot be the same.","Invalid Search",JOptionPane.WARNING_MESSAGE);
      return;
    }
    if(date.isEmpty()){
      JOptionPane.showMessageDialog(this,"Please enter the travel date.","Missing Information",JOptionPane.WARNING_MESSAGE);
      return;
    }
    List<Flight>searchResults=FlightDAO.searchFlights(from,to,date);
    if(searchResults.isEmpty()){
      JOptionPane.showMessageDialog(this,"No flights found for the selected search.","No Flights",JOptionPane.INFORMATION_MESSAGE);
      return;
    }
    mainFrame.goToResults(searchResults);
  }
}

class FlightResultsPanel extends JPanel{
  private MainFrame mainFrame;
  private JTable flightTable;
  private DefaultTableModel tableModel;
  private List<Flight>flights=new ArrayList<>();
  private JScrollPane scrollPane;
  private JButton selectButton;
  private JButton backButton;
  private final String[]columns={
    "Airline","Flight No.","Origin","Destination","Departure","Arrival","Base Fare","Class"
  }
  ;
  public FlightResultsPanel(MainFrame mainFrame){
    this.mainFrame=mainFrame;
    setLayout(null);
    setBackground(Color.WHITE);
    JLabel titleLabel=new JLabel("Available Flights",SwingConstants.CENTER);
    titleLabel.setFont(new Font("Serif",Font.BOLD,24));
    titleLabel.setBounds(200,20,450,40);
    add(titleLabel);
    tableModel=new DefaultTableModel(columns,0){
      @Override public boolean isCellEditable(int row,int column){
        return false;
      }
    }
    ;
    flightTable=new JTable(tableModel);
    flightTable.setFont(new Font("SansSerif",Font.PLAIN,12));
    flightTable.setRowHeight(25);
    flightTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    flightTable.setShowGrid(false);
    flightTable.setIntercellSpacing(new Dimension(0,0));
    flightTable.setGridColor(new Color(230,230,230));
    flightTable.setSelectionBackground(new Color(210,228,255));
    flightTable.setSelectionForeground(Color.BLACK);
    flightTable.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,12));
    flightTable.getTableHeader().setReorderingAllowed(false);
    flightTable.getTableHeader().setBackground(new Color(245,245,245));
    flightTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,new Color(210,210,210)));
    DefaultTableCellRenderer centerRenderer=new DefaultTableCellRenderer();
    centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
    for(int i=0;
    i<columns.length;
    i++){
      flightTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
    }
    ((DefaultTableCellRenderer)flightTable.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
    flightTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    flightTable.getColumnModel().getColumn(0).setPreferredWidth(100);
    flightTable.getColumnModel().getColumn(1).setPreferredWidth(100);
    flightTable.getColumnModel().getColumn(2).setPreferredWidth(100);
    flightTable.getColumnModel().getColumn(3).setPreferredWidth(110);
    flightTable.getColumnModel().getColumn(4).setPreferredWidth(95);
    flightTable.getColumnModel().getColumn(5).setPreferredWidth(90);
    flightTable.getColumnModel().getColumn(6).setPreferredWidth(105);
    flightTable.getColumnModel().getColumn(7).setPreferredWidth(85);
    scrollPane=new JScrollPane(flightTable);
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220,220,220)));
    scrollPane.getViewport().setBackground(Color.WHITE);
    scrollPane.setOpaque(true);
    styleScrollBar(scrollPane.getVerticalScrollBar());
    styleScrollBar(scrollPane.getHorizontalScrollBar());
    add(scrollPane);
    selectButton=new JButton("Select Flight");
    selectButton.setFont(new Font("SansSerif",Font.BOLD,14));
    add(selectButton);
    backButton=new JButton("Back");
    backButton.setFont(new Font("SansSerif",Font.BOLD,14));
    add(backButton);
    selectButton.addActionListener(e->selectFlight());
    backButton.addActionListener(e->mainFrame.showCard(MainFrame.HOME));
    updateTableLayout();
  }
  private void styleScrollBar(JScrollBar scrollBar){
    scrollBar.setPreferredSize(new Dimension(8,8));
    scrollBar.setUI(new BasicScrollBarUI(){
      @Override protected void configureScrollBarColors(){
        this.thumbColor=new Color(190,190,190);
        this.trackColor=Color.WHITE;
      }
      @Override protected JButton createDecreaseButton(int orientation){
        return createZeroButton();
      }
      @Override protected JButton createIncreaseButton(int orientation){
        return createZeroButton();
      }
      private JButton createZeroButton(){
        JButton button=new JButton();
        button.setPreferredSize(new Dimension(0,0));
        button.setMinimumSize(new Dimension(0,0));
        button.setMaximumSize(new Dimension(0,0));
        return button;
      }
    }
    );
  }
  private void updateTableLayout(){
    int rowCount=flights.size();
    int rowHeight=flightTable.getRowHeight();
    int headerHeight=flightTable.getTableHeader().getPreferredSize().height;
    int tableHeight=headerHeight+(rowCount*rowHeight)+2;
    if(rowCount==0){
      tableHeight=headerHeight+2;
    }
    if(tableHeight>250){
      tableHeight=250;
    }
    scrollPane.setBounds(25,85,785,tableHeight);
    int buttonY=85+tableHeight+25;
    selectButton.setBounds(285,buttonY,180,40);
    backButton.setBounds(485,buttonY,120,40);
    revalidate();
    repaint();
  }
  private void addFlightToTable(Flight flight){
    tableModel.addRow(new Object[]{
      flight.getAirline(),flight.getFlightNumber(),flight.getOrigin(),flight.getDestination(),flight.getDepartureTime(),flight.getArrivalTime(),String.format("%.2f",flight.getBaseFare()),flight.getFlightClass()
    }
    );
  }
  public void loadFlights(){
    tableModel.setRowCount(0);
    flights=FlightDAO.getAllFlights();
    for(Flight flight:flights){
      addFlightToTable(flight);
    }
    updateTableLayout();
  }
  public void loadSearchResults(List<Flight>searchResults){
    tableModel.setRowCount(0);
    flights=searchResults;
    for(Flight flight:flights){
      addFlightToTable(flight);
    }
    updateTableLayout();
  }
  private void selectFlight(){
    int selectedRow=flightTable.getSelectedRow();
    if(selectedRow==-1){
      JOptionPane.showMessageDialog(this,"Please select a flight.","No Flight Selected",JOptionPane.WARNING_MESSAGE);
      return;
    }
    Flight selectedFlight=flights.get(selectedRow);
    mainFrame.goToPassengerDetails(selectedFlight);
  }
}

class PassengerDetailsPanel extends JPanel{
  private MainFrame mainFrame;
  private Flight selectedFlight;
  private JTextField nameField;
  private JTextField emailField;
  private JTextField dobField;
  private JComboBox<String>genderCombo;
  private JComboBox<String>seatCombo;
  private JLabel totalFareLabel;
  public PassengerDetailsPanel(MainFrame mainFrame){
    this.mainFrame=mainFrame;
    setLayout(null);
    JLabel titleLabel=new JLabel("Passenger Details",SwingConstants.CENTER);
    titleLabel.setFont(new Font("Serif",Font.BOLD,20));
    titleLabel.setBounds(280,10,300,40);
    add(titleLabel);
    JLabel nameLabel=new JLabel("Passenger Name:");
    nameLabel.setBounds(150,70,220,25);
    add(nameLabel);
    nameField=new JTextField();
    nameField.setBounds(380,70,250,25);
    add(nameField);
    JLabel emailLabel=new JLabel("Passenger Email:");
    emailLabel.setBounds(150,110,220,25);
    add(emailLabel);
    emailField=new JTextField();
    emailField.setBounds(380,110,250,25);
    add(emailField);
    JLabel dobLabel=new JLabel("Date of Birth (dd-MM-yyyy):");
    dobLabel.setBounds(150,150,220,25);
    add(dobLabel);
    dobField=new JTextField();
    dobField.setBounds(380,150,250,25);
    add(dobField);
    JLabel genderLabel=new JLabel("Gender:");
    genderLabel.setBounds(150,190,220,25);
    add(genderLabel);
    genderCombo=new JComboBox<>(SampleData.GENDERS);
    genderCombo.setBounds(380,190,150,25);
    add(genderCombo);
    JLabel seatLabel=new JLabel("Seat:");
    seatLabel.setBounds(150,230,220,25);
    add(seatLabel);
    seatCombo=new JComboBox<>(SampleData.SEATS);
    seatCombo.setBounds(380,230,150,25);
    add(seatCombo);
    JLabel totalFareCaption=new JLabel("Total Fare:");
    totalFareCaption.setBounds(150,270,220,25);
    add(totalFareCaption);
    totalFareLabel=new JLabel("0.00");
    totalFareLabel.setFont(new Font("SansSerif",Font.BOLD,14));
    totalFareLabel.setBounds(380,270,150,25);
    add(totalFareLabel);
    JButton confirmButton=new JButton("Confirm Booking");
    confirmButton.setBounds(300,330,160,35);
    add(confirmButton);
    JButton backButton=new JButton("Back");
    backButton.setBounds(480,330,120,35);
    add(backButton);
    confirmButton.addActionListener(e->handleConfirm());
    backButton.addActionListener(e->mainFrame.showCard(MainFrame.RESULTS));
  }
  public void setFlight(Flight flight){
    this.selectedFlight=flight;
    totalFareLabel.setText(String.format("%.2f",flight.getBaseFare()));
    nameField.setText("");
    emailField.setText("");
    dobField.setText("");
    genderCombo.setSelectedIndex(0);
    seatCombo.setSelectedIndex(0);
  }
  private void handleConfirm(){
    String name=nameField.getText().trim();
    String email=emailField.getText().trim();
    String dob=dobField.getText().trim();
    if(name.isEmpty()||email.isEmpty()||dob.isEmpty()){
      JOptionPane.showMessageDialog(this,"Please fill in all passenger details.","Missing Information",JOptionPane.WARNING_MESSAGE);
      return;
    }
    String seat=(String)seatCombo.getSelectedItem();
    String pnr=SampleData.generatePNR();
    String travelDate=selectedFlight.getTravelDate();
    String bookingDate="27-08-2026";
    Booking booking=new Booking(pnr,selectedFlight.getFlightNumber(),selectedFlight.getAirline(),selectedFlight.getOrigin(),selectedFlight.getDestination(),name,email,travelDate,seat,selectedFlight.getBaseFare(),"CONFIRMED",bookingDate);
    boolean bookingSaved=BookingDAO.addBooking(booking);
    if(!bookingSaved){
      JOptionPane.showMessageDialog(this,"Booking could not be saved.","Booking Failed",JOptionPane.ERROR_MESSAGE);
      return;
    }
    JOptionPane.showMessageDialog(this,"Booking confirmed successfully!","Booking Successful",JOptionPane.INFORMATION_MESSAGE);
    mainFrame.goToConfirmation(booking);
  }
}

class BookingConfirmationPanel extends JPanel{
  private MainFrame mainFrame;
  private Booking currentBooking;
  public BookingConfirmationPanel(MainFrame mainFrame){
    this.mainFrame=mainFrame;
    setLayout(null);
    JLabel titleLabel=new JLabel("Booking Confirmed!",SwingConstants.CENTER);
    titleLabel.setFont(new Font("Serif",Font.BOLD,30));
    titleLabel.setForeground(new Color(0,128,0));
    titleLabel.setBounds(120,30,610,45);
    add(titleLabel);
    JLabel messageLabel=new JLabel("Your flight has been successfully booked.",SwingConstants.CENTER);
    messageLabel.setFont(new Font("SansSerif",Font.PLAIN,18));
    messageLabel.setBounds(100,90,650,35);
    add(messageLabel);
    JButton ticketButton=new JButton("View E-Ticket");
    ticketButton.setFont(new Font("SansSerif",Font.BOLD,14));
    ticketButton.setBounds(240,150,370,55);
    add(ticketButton);
    JButton backHomeButton=new JButton("Back to Home");
    backHomeButton.setFont(new Font("SansSerif",Font.BOLD,14));
    backHomeButton.setBounds(240,230,370,55);
    add(backHomeButton);
    ticketButton.addActionListener(e->{
      if(currentBooking!=null){
        mainFrame.goToETicket(currentBooking);
      }
      else{
        JOptionPane.showMessageDialog(this,"Booking information is not available.","Error",JOptionPane.ERROR_MESSAGE);
      }
    }
    );
    backHomeButton.addActionListener(e->mainFrame.showCard(MainFrame.HOME));
  }
  public void setBooking(Booking booking){
    this.currentBooking=booking;
  }
}

class ETicketPanel extends JPanel{
  private MainFrame mainFrame;
  private JLabel pnrLabel;
  private JLabel nameLabel;
  private JLabel emailLabel;
  private JLabel flightNumberLabel;
  private JLabel airlineLabel;
  private JLabel originLabel;
  private JLabel destinationLabel;
  private JLabel travelDateLabel;
  private JLabel seatLabel;
  private JLabel totalPaidLabel;
  private JLabel statusLabel;
  private String previousPage;
  public ETicketPanel(MainFrame mainFrame){
    this.mainFrame=mainFrame;
    setLayout(null);
    JLabel titleLabel=new JLabel("E-Ticket",SwingConstants.CENTER);
    titleLabel.setFont(new Font("Serif",Font.BOLD,28));
    titleLabel.setBounds(0,30,850,45);
    add(titleLabel);
    pnrLabel=createValueLabel();
    nameLabel=createValueLabel();
    emailLabel=createValueLabel();
    flightNumberLabel=createValueLabel();
    airlineLabel=createValueLabel();
    originLabel=createValueLabel();
    destinationLabel=createValueLabel();
    travelDateLabel=createValueLabel();
    seatLabel=createValueLabel();
    totalPaidLabel=createValueLabel();
    statusLabel=createValueLabel();
    int y=95;
    y=addRow(y,"PNR",pnrLabel);
    y=addRow(y,"Passenger Name",nameLabel);
    y=addRow(y,"Passenger Email",emailLabel);
    y=addRow(y,"Flight Number",flightNumberLabel);
    y=addRow(y,"Airline",airlineLabel);
    y=addRow(y,"Origin",originLabel);
    y=addRow(y,"Destination",destinationLabel);
    y=addRow(y,"Travel Date",travelDateLabel);
    y=addRow(y,"Seat",seatLabel);
    y=addRow(y,"Total Paid",totalPaidLabel);
    y=addRow(y,"Status",statusLabel);
    JButton backButton=new JButton("Back");
    backButton.setFont(new Font("SansSerif",Font.BOLD,14));
    backButton.setBounds(365,y+20,120,40);
    add(backButton);
    backButton.addActionListener(e->{
      if(MainFrame.BOOKINGS.equals(previousPage)){
        mainFrame.showCard(MainFrame.BOOKINGS);
      }
      else{
        mainFrame.showCard(MainFrame.CONFIRMATION);
      }
    }
    );
  }
  private JLabel createValueLabel(){
    JLabel label=new JLabel();
    label.setFont(new Font("SansSerif",Font.BOLD,14));
    return label;
  }
  private int addRow(int y,String labelText,JLabel valueLabel){
    JLabel captionLabel=new JLabel(labelText);
    captionLabel.setFont(new Font("SansSerif",Font.BOLD,14));
    captionLabel.setHorizontalAlignment(SwingConstants.LEFT);
    captionLabel.setBounds(295,y,150,25);
    add(captionLabel);
    JLabel colonLabel=new JLabel(":");
    colonLabel.setFont(new Font("SansSerif",Font.BOLD,14));
    colonLabel.setHorizontalAlignment(SwingConstants.CENTER);
    colonLabel.setBounds(445,y,20,25);
    add(colonLabel);
    valueLabel.setBounds(480,y,300,25);
    add(valueLabel);
    return y+30;
  }
  public void setBooking(Booking booking){
    previousPage=MainFrame.CONFIRMATION;
    setBookingDetails(booking);
  }
  public void setBookingFromMyBookings(Booking booking){
    previousPage=MainFrame.BOOKINGS;
    setBookingDetails(booking);
  }
  private void setBookingDetails(Booking booking){
    pnrLabel.setText(booking.getPnr());
    nameLabel.setText(booking.getPassengerName());
    emailLabel.setText(booking.getPassengerEmail());
    flightNumberLabel.setText(booking.getFlightNumber());
    airlineLabel.setText(booking.getAirline());
    originLabel.setText(booking.getOrigin());
    destinationLabel.setText(booking.getDestination());
    travelDateLabel.setText(booking.getTravelDate());
    seatLabel.setText(booking.getSeat());
    totalPaidLabel.setText(String.format("%.2f",booking.getTotalPaid()));
    statusLabel.setText(booking.getStatus());
  }
}

class MyBookingsPanel extends JPanel{
  private MainFrame mainFrame;
  private JTable bookingTable;
  private DefaultTableModel tableModel;
  private JScrollPane scrollPane;
  private JButton viewTicketButton;
  private JButton cancelButton;
  private JButton backButton;
  private String currentUserEmail;
  private List<Booking>currentBookings;
  private final String[]columns={
    "PNR","Flight No.","Passenger Name","Travel Date","Seat","Total Paid","Status","Booking Date"
  }
  ;
  public MyBookingsPanel(MainFrame mainFrame){
    this.mainFrame=mainFrame;
    setLayout(null);
    setBackground(Color.WHITE);
    JLabel titleLabel=new JLabel("My Bookings",SwingConstants.CENTER);
    titleLabel.setFont(new Font("Serif",Font.BOLD,24));
    titleLabel.setBounds(0,15,850,35);
    add(titleLabel);
    tableModel=new DefaultTableModel(columns,0){
      @Override public boolean isCellEditable(int row,int column){
        return false;
      }
    }
    ;
    bookingTable=new JTable(tableModel);
    bookingTable.setFont(new Font("SansSerif",Font.PLAIN,12));
    bookingTable.setRowHeight(25);
    bookingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    bookingTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    bookingTable.setFillsViewportHeight(false);
    bookingTable.setShowGrid(false);
    bookingTable.setIntercellSpacing(new Dimension(0,0));
    bookingTable.setGridColor(new Color(230,230,230));
    bookingTable.setSelectionBackground(new Color(210,228,255));
    bookingTable.setSelectionForeground(Color.BLACK);
    bookingTable.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,12));
    bookingTable.getTableHeader().setReorderingAllowed(false);
    bookingTable.getTableHeader().setBackground(new Color(245,245,245));
    bookingTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,new Color(210,210,210)));
    DefaultTableCellRenderer centerRenderer=new DefaultTableCellRenderer();
    centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
    for(int i=0;
    i<columns.length;
    i++){
      bookingTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
    }
    ((DefaultTableCellRenderer)bookingTable.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
    bookingTable.getColumnModel().getColumn(0).setPreferredWidth(90);
    bookingTable.getColumnModel().getColumn(1).setPreferredWidth(90);
    bookingTable.getColumnModel().getColumn(2).setPreferredWidth(125);
    bookingTable.getColumnModel().getColumn(3).setPreferredWidth(105);
    bookingTable.getColumnModel().getColumn(4).setPreferredWidth(65);
    bookingTable.getColumnModel().getColumn(5).setPreferredWidth(95);
    bookingTable.getColumnModel().getColumn(6).setPreferredWidth(100);
    bookingTable.getColumnModel().getColumn(7).setPreferredWidth(105);
    scrollPane=new JScrollPane(bookingTable);
    scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220,220,220)));
    scrollPane.getViewport().setBackground(Color.WHITE);
    scrollPane.setOpaque(true);
    styleScrollBar(scrollPane.getVerticalScrollBar());
    styleScrollBar(scrollPane.getHorizontalScrollBar());
    add(scrollPane);
    viewTicketButton=new JButton("View E-Ticket");
    viewTicketButton.setFont(new Font("SansSerif",Font.BOLD,14));
    add(viewTicketButton);
    cancelButton=new JButton("Cancel Booking");
    cancelButton.setFont(new Font("SansSerif",Font.BOLD,14));
    add(cancelButton);
    backButton=new JButton("Back to Home");
    backButton.setFont(new Font("SansSerif",Font.BOLD,14));
    add(backButton);
    viewTicketButton.addActionListener(e->handleViewTicket());
    cancelButton.addActionListener(e->handleCancel());
    backButton.addActionListener(e->mainFrame.showCard(MainFrame.HOME));
    updateTableLayout();
  }
  private void styleScrollBar(JScrollBar scrollBar){
    scrollBar.setPreferredSize(new Dimension(8,8));
    scrollBar.setUI(new BasicScrollBarUI(){
      @Override protected void configureScrollBarColors(){
        this.thumbColor=new Color(190,190,190);
        this.trackColor=Color.WHITE;
      }
      @Override protected JButton createDecreaseButton(int orientation){
        return createZeroButton();
      }
      @Override protected JButton createIncreaseButton(int orientation){
        return createZeroButton();
      }
      private JButton createZeroButton(){
        JButton button=new JButton();
        button.setPreferredSize(new Dimension(0,0));
        button.setMinimumSize(new Dimension(0,0));
        button.setMaximumSize(new Dimension(0,0));
        return button;
      }
    }
    );
  }
  public void loadBookings(String userEmail){
    currentUserEmail=userEmail;
    tableModel.setRowCount(0);
    currentBookings=BookingDAO.getBookingsByEmail(currentUserEmail);
    for(Booking b:currentBookings){
      tableModel.addRow(new Object[]{
        b.getPnr(),b.getFlightNumber(),b.getPassengerName(),b.getTravelDate(),b.getSeat(),String.format("%.2f",b.getTotalPaid()),b.getStatus(),b.getBookingDate()
      }
      );
    }
    updateTableLayout();
  }
  private void handleViewTicket(){
    int selectedRow=bookingTable.getSelectedRow();
    if(selectedRow==-1){
      JOptionPane.showMessageDialog(this,"Please select a booking to view the E-Ticket.","No Selection",JOptionPane.WARNING_MESSAGE);
      return;
    }
    Booking selectedBooking=currentBookings.get(selectedRow);
    mainFrame.goToETicketFromMyBookings(selectedBooking);
  }
  private void updateTableLayout(){
    int rowCount=bookingTable.getRowCount();
    int rowHeight=bookingTable.getRowHeight();
    int headerHeight=bookingTable.getTableHeader().getPreferredSize().height;
    int horizontalScrollBarHeight=scrollPane.getHorizontalScrollBar().getPreferredSize().height;
    int visibleRows=Math.min(rowCount,5);
    int tableHeight;
    if(rowCount==0){
      tableHeight=headerHeight+2;
    }
    else{
      tableHeight=headerHeight+(visibleRows*rowHeight)+horizontalScrollBarHeight+2;
    }
    scrollPane.setBounds(30,55,775,tableHeight);
    int buttonY=55+tableHeight+20;
    viewTicketButton.setBounds(245,buttonY,180,40);
    cancelButton.setBounds(435,buttonY,180,40);
    backButton.setBounds(625,buttonY,180,40);
    revalidate();
    repaint();
  }
  private void handleCancel(){
    int selectedRow=bookingTable.getSelectedRow();
    if(selectedRow==-1){
      JOptionPane.showMessageDialog(this,"Please select a booking to cancel.","No Selection",JOptionPane.WARNING_MESSAGE);
      return;
    }
    String pnr=(String)tableModel.getValueAt(selectedRow,0);
    String status=(String)tableModel.getValueAt(selectedRow,6);
    if(status.equals("CANCELLED")){
      JOptionPane.showMessageDialog(this,"This booking is already cancelled.","Already Cancelled",JOptionPane.INFORMATION_MESSAGE);
      return;
    }
    int confirm=JOptionPane.showConfirmDialog(this,"Cancel booking "+pnr+"?","Confirm Cancellation",JOptionPane.YES_NO_OPTION);
    if(confirm==JOptionPane.YES_OPTION){
      boolean cancelled=BookingDAO.cancelBooking(pnr);
      if(cancelled){
        loadBookings(currentUserEmail);
        JOptionPane.showMessageDialog(this,"Booking "+pnr+" has been cancelled.","Cancelled",JOptionPane.INFORMATION_MESSAGE);
      }
      else{
        JOptionPane.showMessageDialog(this,"Booking could not be cancelled.","Cancellation Failed",JOptionPane.ERROR_MESSAGE);
      }
    }
  }
}

class ProfilePanel extends JPanel{
  private MainFrame mainFrame;
  private JTextField nameField;
  private JTextField emailField;
  private JTextField phoneField;
  private JPasswordField passwordField;
  private String loggedInEmail;
  public ProfilePanel(MainFrame mainFrame){
    this.mainFrame=mainFrame;
    setLayout(null);
    JLabel titleLabel=new JLabel("My Profile",SwingConstants.CENTER);
    titleLabel.setFont(new Font("Serif",Font.BOLD,22));
    titleLabel.setBounds(280,20,300,40);
    add(titleLabel);
    JLabel nameLabel=new JLabel("Full Name:");
    nameLabel.setBounds(200,90,120,25);
    add(nameLabel);
    nameField=new JTextField();
    nameField.setBounds(330,90,250,25);
    add(nameField);
    JLabel emailLabel=new JLabel("Email:");
    emailLabel.setBounds(200,130,120,25);
    add(emailLabel);
    emailField=new JTextField();
    emailField.setBounds(330,130,250,25);
    emailField.setEditable(false);
    add(emailField);
    JLabel phoneLabel=new JLabel("Phone:");
    phoneLabel.setBounds(200,170,120,25);
    add(phoneLabel);
    phoneField=new JTextField();
    phoneField.setBounds(330,170,250,25);
    add(phoneField);
    JLabel passwordLabel=new JLabel("Password:");
    passwordLabel.setBounds(200,210,120,25);
    add(passwordLabel);
    passwordField=new JPasswordField();
    passwordField.setBounds(330,210,250,25);
    add(passwordField);
    JButton updateButton=new JButton("Update Profile");
    updateButton.setBounds(300,270,150,35);
    add(updateButton);
    JButton backButton=new JButton("Back to Home");
    backButton.setBounds(460,270,150,35);
    add(backButton);
    updateButton.addActionListener(e->handleUpdate());
    backButton.addActionListener(e->mainFrame.showCard(MainFrame.HOME));
  }
  public void loadProfile(String email){
    loggedInEmail=email;
    String[]user=UserDAO.getUserProfile(email);
    if(user!=null){
      nameField.setText(user[0]);
      emailField.setText(user[1]);
      phoneField.setText(user[2]);
      passwordField.setText(user[3]);
    }
    else{
      JOptionPane.showMessageDialog(this,"Unable to load profile.","Profile Error",JOptionPane.ERROR_MESSAGE);
    }
  }
  private void handleUpdate(){
    String name=nameField.getText().trim();
    String phone=phoneField.getText().trim();
    String password=new String(passwordField.getPassword());
    if(name.isEmpty()||phone.isEmpty()||password.isEmpty()){
      JOptionPane.showMessageDialog(this,"Please fill in all fields.","Update Failed",JOptionPane.WARNING_MESSAGE);
      return;
    }
    boolean updated=UserDAO.updateProfile(loggedInEmail,name,phone,password);
    if(updated){
      JOptionPane.showMessageDialog(this,"Profile updated successfully!","Success",JOptionPane.INFORMATION_MESSAGE);
    }
    else{
      JOptionPane.showMessageDialog(this,"Profile update failed.","Update Failed",JOptionPane.ERROR_MESSAGE);
    }
  }
}

class Booking{
  private String pnr;
  private String flightNumber;
  private String airline;
  private String origin;
  private String destination;
  private String passengerName;
  private String passengerEmail;
  private String travelDate;
  private String seat;
  private double totalPaid;
  private String status;
  private String bookingDate;
  public Booking(String pnr,String flightNumber,String airline,String origin,String destination,String passengerName,String passengerEmail,String travelDate,String seat,double totalPaid,String status,String bookingDate){
    this.pnr=pnr;
    this.flightNumber=flightNumber;
    this.airline=airline;
    this.origin=origin;
    this.destination=destination;
    this.passengerName=passengerName;
    this.passengerEmail=passengerEmail;
    this.travelDate=travelDate;
    this.seat=seat;
    this.totalPaid=totalPaid;
    this.status=status;
    this.bookingDate=bookingDate;
  }
  public String getPnr(){
    return pnr;
  }
  public String getFlightNumber(){
    return flightNumber;
  }
  public String getAirline(){
    return airline;
  }
  public String getOrigin(){
    return origin;
  }
  public String getDestination(){
    return destination;
  }
  public String getPassengerName(){
    return passengerName;
  }
  public String getPassengerEmail(){
    return passengerEmail;
  }
  public String getTravelDate(){
    return travelDate;
  }
  public String getSeat(){
    return seat;
  }
  public double getTotalPaid(){
    return totalPaid;
  }
  public String getStatus(){
    return status;
  }
  public void setStatus(String status){
    this.status=status;
  }
  public String getBookingDate(){
    return bookingDate;
  }
}

class Flight{
  private String airline;
  private String flightNumber;
  private String origin;
  private String destination;
  private String departureTime;
  private String arrivalTime;
  private String travelDate;
  private double baseFare;
  private String flightClass;
  public Flight(String airline,String flightNumber,String origin,String destination,String departureTime,String arrivalTime,String travelDate,double baseFare,String flightClass){
    this.airline=airline;
    this.flightNumber=flightNumber;
    this.origin=origin;
    this.destination=destination;
    this.departureTime=departureTime;
    this.arrivalTime=arrivalTime;
    this.travelDate=travelDate;
    this.baseFare=baseFare;
    this.flightClass=flightClass;
  }
  public String getAirline(){
    return airline;
  }
  public String getFlightNumber(){
    return flightNumber;
  }
  public String getOrigin(){
    return origin;
  }
  public String getDestination(){
    return destination;
  }
  public String getDepartureTime(){
    return departureTime;
  }
  public String getArrivalTime(){
    return arrivalTime;
  }
  public String getTravelDate(){
    return travelDate;
  }
  public double getBaseFare(){
    return baseFare;
  }
  public String getFlightClass(){
    return flightClass;
  }
}

class SampleData{
  public static final String[]CITIES={
    "Delhi","Mumbai","Bangalore","Chennai","Kolkata","Hyderabad"
  }
  ;
  public static final String[]GENDERS={
    "Male","Female","Other"
  }
  ;
  public static final String[]SEATS={
    "A1","A2","B1","B2","C1","C2","D1","D2"
  }
  ;
  public static String generatePNR(){
    int number=1000+(int)(Math.random()*9000);
    return"PNR"+number;
  }
}

class DBConnection{
  private static final String URL="jdbc:mysql://localhost:3306/skybook";
  private static final String USER="root";
  private static final String PASSWORD="tiger";
  public static Connection getConnection()throws SQLException{
    return DriverManager.getConnection(URL,USER,PASSWORD);
  }
}

class UserDAO{
  public static boolean registerUser(String name,String email,String phone,String password){
    String sql="INSERT INTO users (name, email, phone, password) VALUES (?, ?, ?, ?)";
    try{
      Connection con=DBConnection.getConnection();
      PreparedStatement ps=con.prepareStatement(sql);
      ps.setString(1,name);
      ps.setString(2,email);
      ps.setString(3,phone);
      ps.setString(4,password);
      ps.executeUpdate();
      ps.close();
      con.close();
      return true;
    }
    catch(Exception e){
      e.printStackTrace();
      return false;
    }
  }
  public static boolean loginUser(String email,String password){
    String sql="SELECT * FROM users WHERE email = ? AND password = ?";
    try{
      Connection con=DBConnection.getConnection();
      PreparedStatement ps=con.prepareStatement(sql);
      ps.setString(1,email);
      ps.setString(2,password);
      ResultSet rs=ps.executeQuery();
      boolean loginSuccessful=rs.next();
      rs.close();
      ps.close();
      con.close();
      return loginSuccessful;
    }
    catch(Exception e){
      e.printStackTrace();
      return false;
    }
  }
  public static String[]getUserProfile(String email){
    String sql="SELECT name, email, phone, password FROM users WHERE email = ?";
    try{
      Connection con=DBConnection.getConnection();
      PreparedStatement ps=con.prepareStatement(sql);
      ps.setString(1,email);
      ResultSet rs=ps.executeQuery();
      if(rs.next()){
        String[]user={
          rs.getString("name"),rs.getString("email"),rs.getString("phone"),rs.getString("password")
        }
        ;
        rs.close();
        ps.close();
        con.close();
        return user;
      }
      rs.close();
      ps.close();
      con.close();
    }
    catch(Exception e){
      e.printStackTrace();
    }
    return null;
  }
  public static boolean updateProfile(String email,String name,String phone,String password){
    String sql="UPDATE users SET name = ?, phone = ?, password = ? WHERE email = ?";
    try{
      Connection con=DBConnection.getConnection();
      PreparedStatement ps=con.prepareStatement(sql);
      ps.setString(1,name);
      ps.setString(2,phone);
      ps.setString(3,password);
      ps.setString(4,email);
      int rows=ps.executeUpdate();
      ps.close();
      con.close();
      return rows>0;
    }
    catch(Exception e){
      e.printStackTrace();
      return false;
    }
  }
}

class FlightDAO{
  public static List<Flight>getAllFlights(){
    List<Flight>flights=new ArrayList<>();
    String sql="SELECT * FROM flights";
    try{
      Connection con=DBConnection.getConnection();
      PreparedStatement ps=con.prepareStatement(sql);
      ResultSet rs=ps.executeQuery();
      while(rs.next()){
        Flight flight=new Flight(rs.getString("airline"),rs.getString("flight_number"),rs.getString("origin"),rs.getString("destination"),rs.getString("departure_time"),rs.getString("arrival_time"),rs.getString("travel_date"),rs.getDouble("base_fare"),rs.getString("flight_class"));
        flights.add(flight);
      }
      rs.close();
      ps.close();
      con.close();
    }
    catch(Exception e){
      e.printStackTrace();
    }
    return flights;
  }
  public static List<Flight>searchFlights(String origin,String destination,String travelDate){
    List<Flight>flights=new ArrayList<>();
    String sql="SELECT * FROM flights "+"WHERE origin = ? "+"AND destination = ? "+"AND travel_date = ?";
    try{
      Connection con=DBConnection.getConnection();
      PreparedStatement ps=con.prepareStatement(sql);
      ps.setString(1,origin);
      ps.setString(2,destination);
      ps.setString(3,travelDate);
      ResultSet rs=ps.executeQuery();
      while(rs.next()){
        Flight flight=new Flight(rs.getString("airline"),rs.getString("flight_number"),rs.getString("origin"),rs.getString("destination"),rs.getString("departure_time"),rs.getString("arrival_time"),rs.getString("travel_date"),rs.getDouble("base_fare"),rs.getString("flight_class"));
        flights.add(flight);
      }
      rs.close();
      ps.close();
      con.close();
    }
    catch(Exception e){
      e.printStackTrace();
    }
    return flights;
  }
}

class BookingDAO{
  public static boolean addBooking(Booking booking){
    String sql="INSERT INTO bookings "+"(pnr, flight_number, airline, origin, destination, "+"passenger_name, passenger_email, travel_date, seat, "+"total_paid, status, booking_date) "+"VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    try{
      Connection con=DBConnection.getConnection();
      PreparedStatement ps=con.prepareStatement(sql);
      ps.setString(1,booking.getPnr());
      ps.setString(2,booking.getFlightNumber());
      ps.setString(3,booking.getAirline());
      ps.setString(4,booking.getOrigin());
      ps.setString(5,booking.getDestination());
      ps.setString(6,booking.getPassengerName());
      ps.setString(7,booking.getPassengerEmail());
      ps.setString(8,booking.getTravelDate());
      ps.setString(9,booking.getSeat());
      ps.setDouble(10,booking.getTotalPaid());
      ps.setString(11,booking.getStatus());
      ps.setString(12,booking.getBookingDate());
      int rows=ps.executeUpdate();
      ps.close();
      con.close();
      return rows>0;
    }
    catch(Exception e){
      System.out.println("ERROR WHILE ADDING BOOKING:");
      e.printStackTrace();
      return false;
    }
  }
  public static List<Booking>getAllBookings(){
    List<Booking>bookings=new ArrayList<>();
    String sql="SELECT * FROM bookings";
    try{
      Connection con=DBConnection.getConnection();
      PreparedStatement ps=con.prepareStatement(sql);
      ResultSet rs=ps.executeQuery();
      while(rs.next()){
        Booking booking=new Booking(rs.getString("pnr"),rs.getString("flight_number"),rs.getString("airline"),rs.getString("origin"),rs.getString("destination"),rs.getString("passenger_name"),rs.getString("passenger_email"),rs.getString("travel_date"),rs.getString("seat"),rs.getDouble("total_paid"),rs.getString("status"),rs.getString("booking_date"));
        bookings.add(booking);
      }
      rs.close();
      ps.close();
      con.close();
    }
    catch(Exception e){
      System.out.println("ERROR WHILE GETTING BOOKINGS:");
      e.printStackTrace();
    }
    return bookings;
  }
  public static List<Booking>getBookingsByEmail(String email){
    List<Booking>bookings=new ArrayList<>();
    String sql="SELECT * FROM bookings "+"WHERE passenger_email = ?";
    try{
      Connection con=DBConnection.getConnection();
      PreparedStatement ps=con.prepareStatement(sql);
      ps.setString(1,email);
      ResultSet rs=ps.executeQuery();
      while(rs.next()){
        Booking booking=new Booking(rs.getString("pnr"),rs.getString("flight_number"),rs.getString("airline"),rs.getString("origin"),rs.getString("destination"),rs.getString("passenger_name"),rs.getString("passenger_email"),rs.getString("travel_date"),rs.getString("seat"),rs.getDouble("total_paid"),rs.getString("status"),rs.getString("booking_date"));
        bookings.add(booking);
      }
      rs.close();
      ps.close();
      con.close();
    }
    catch(Exception e){
      System.out.println("ERROR WHILE GETTING USER BOOKINGS:");
      e.printStackTrace();
    }
    return bookings;
  }
  public static boolean cancelBooking(String pnr){
    String sql="DELETE FROM bookings "+"WHERE pnr = ?";
    try{
      Connection con=DBConnection.getConnection();
      PreparedStatement ps=con.prepareStatement(sql);
      ps.setString(1,"CANCELLED");
      ps.setString(1,pnr);
      int rows=ps.executeUpdate();
      ps.close();
      con.close();
      return rows>0;
    }
    catch(Exception e){
      System.out.println("ERROR WHILE CANCELLING BOOKING:");
      e.printStackTrace();
      return false;
    }
  }
}