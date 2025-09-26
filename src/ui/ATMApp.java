package ui;

import classes.*;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;

public class ATMApp extends JFrame{
	// Accounts
	private final Map<Integer, BankAccount> accounts = new HashMap<>();
	
	// Current account
	private BankAccount current;
	
	// Login fields
	private final JTextField txtAccount = new JTextField(10);
	private final JButton btnLogin = new JButton("Login");
	private final JButton btnQuit = new JButton("Exit");
	
	// Account fields
	private final JLabel lblAcct = new JLabel("-");
	private final JLabel lblName = new JLabel("-");
	private final JLabel lblOpened = new JLabel("-");
	private final JLabel lblBalance = new JLabel("$0.00");
	private final JLabel lblRate = new JLabel("N/A");
	private final JLabel lblOverDraft = new JLabel("N/A");
	private final JTextField txtAmount = new JTextField(10);
	private final JButton btnDeposit = new JButton("Deposit");
	private final JButton btnWithdraw = new JButton("Withdraw");
	private final JButton btnLogout =  new JButton("Logout");
	
	// Card container
	private final CardLayout cards = new CardLayout();
	private final JPanel center = new JPanel(cards);
	
	// Main panels 
	JPanel pnlLogin = new JPanel(new GridBagLayout());
	JPanel pnlAccount = new JPanel(new GridBagLayout());
	
	// Clock label
	private JLabel lblClock = new JLabel("--:--");
	
	private static final DateTimeFormatter CLOCK_FMT =
	        DateTimeFormatter.ofPattern("HH:mm:ss");

	public ATMApp() {
		super("Bank of Vanscoy ATM");
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		setSize(500, 400);
		setLocationByPlatform(true);
		setLocationRelativeTo(null);
		
		seedAccounts();
		
		// Login panel
		GridBagConstraints gc = new GridBagConstraints();
		gc.insets = new Insets(8,8,8,8);
		gc.gridx = 0;
		gc.gridy = 0;
		pnlLogin.add(new JLabel("Account number:"), gc);
		gc.gridx = 1;
		pnlLogin.add(txtAccount, gc);
		gc.gridx = 2;
		pnlLogin.add(btnLogin, gc);
		gc.gridx = 1;
		gc.gridy = 1;
		pnlLogin.add(btnQuit, gc);
		
		// Account panel
		pnlAccount.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
		int row = 0;
		gc.weightx = 1;
		gc.anchor = GridBagConstraints.WEST;
		
		gc.gridx = 1;
		gc.gridy = row;
		gc.anchor = GridBagConstraints.CENTER;
		pnlAccount.add(lblClock, gc);
		
		// Logout button
		gc.gridx = 2;
		gc.gridy = row;
		gc.anchor = GridBagConstraints.EAST;
		pnlAccount.add(btnLogout, gc);
		
		// Account section
		gc.gridwidth = 1;
		gc.gridx = 0;
		gc.gridy = ++row;
		pnlAccount.add(new JLabel("Account #:"), gc);
		gc.gridx = 1;
		pnlAccount.add(lblAcct, gc);
		
		gc.gridx = 0;
		gc.gridy = ++row;
		pnlAccount.add(new JLabel("Name:"), gc);
		gc.gridx = 1; 
		pnlAccount.add(lblName, gc);
		
		gc.gridx = 0;
		gc.gridy = ++row;
		pnlAccount.add(new JLabel("Opened:"), gc);
		gc.gridx = 1;
		pnlAccount.add(lblOpened, gc);
		
		gc.gridx = 0;
		gc.gridy = ++row;
		pnlAccount.add(new JLabel("Balance:"), gc);
		gc.gridx = 1;
		pnlAccount.add(lblBalance, gc);
		
		// Rate section (savings account only)
		gc.gridx = 0;
		gc.gridy = ++row;
		pnlAccount.add(new JLabel("Rate:"), gc);
		gc.gridx = 1;
		pnlAccount.add(lblRate, gc);
		
		// Overdraft section (super chequing accounts)
		gc.gridx = 0;
		gc.gridy = ++row;
		pnlAccount.add(new JLabel("Overdraft:"), gc);
		gc.gridx = 1;
		pnlAccount.add(lblOverDraft, gc);
		
		// Amount and actions
		gc.gridx = 0;
		gc.gridy = ++row;
		pnlAccount.add(new JLabel("Denomination:"), gc);
		gc.gridx = 1; 
		pnlAccount.add(txtAmount, gc);
		
		gc.gridx = 0;
		gc.gridy =++row;
		pnlAccount.add(btnDeposit, gc);
		gc.gridx = 1;
		pnlAccount.add(btnWithdraw, gc);
		
		// Add panels to layout
		center.add(pnlLogin, "login");
		center.add(pnlAccount, "acct");
		add(center, BorderLayout.CENTER);
		
		// Start clock thread		
		// Note: Used AI to help understand how to update swing labels safely from a thread & to format time
		Thread clockThread = new Thread(() -> {
		    while (true) {
		        try {
		            String time = LocalTime.now().format(CLOCK_FMT);
		            SwingUtilities.invokeLater(() -> lblClock.setText(time));
		            Thread.sleep(1000);
		        } catch (InterruptedException e) { break; }
		    }
		});		
		clockThread.setDaemon(true);
		clockThread.start();
		
		// Actions
		btnDeposit.addActionListener(e -> handleDeposit());
		btnWithdraw.addActionListener(e -> handleWithdraw());
		btnLogin.addActionListener(e -> handleLogin());
		btnQuit.addActionListener(e -> dispose());
		btnLogout.addActionListener(e -> handleLogout());
	}
	
    // Handle deposit and withdraw event handler
	private void handleDeposit() {
        if (!ensureLoggedIn()) return;
        Double amt = parseDouble(txtAmount.getText().trim());
        if (amt == null || amt <= 0) 
        { 
        	info("Enter a positive amount."); 
        	return; 
        }
        current.deposit(amt);
        lblBalance.setText(current.getBalance());
        txtAmount.selectAll();
	}
	
	private void handleWithdraw() {
	    if (!ensureLoggedIn()) return;
	    Double amtToWithdraw = parseDouble(txtAmount.getText().trim());
	    if (amtToWithdraw == null || amtToWithdraw <= 0) {
	        info("Enter a positive amount.");
	        return;
	    }

	    double withdrawAmt = current.withdraw(amtToWithdraw);
	    if (withdrawAmt == 0) {
	        info("Withdrawal denied (insufficient funds / limits).");
	    }

	    lblBalance.setText(current.getBalance()); 
	    txtAmount.selectAll();
	}
	
	// Safety check to see if any user is logged in, 
	// so actions are not made on a null object, unlikely to ever trigger
	private boolean ensureLoggedIn() {
		if (current == null) {
			info("Log in first."); 
			return false;
		}
		return true;
	}
	
	// Handle login and logout event handlers
	private void handleLogin() {
        Integer id = parseInt(txtAccount.getText().trim());
        if (id == null) {
            info("Enter a valid account number.");
            return;
        }
        BankAccount acct = accounts.get(id);
        if (acct == null) {
            info("Account not found.");
            return;
        }
        current = acct;
        lblAcct.setText(String.valueOf(acct.getNumber()));
        lblName.setText(acct.getFirst() + " " + acct.getLast());
        lblOpened.setText(acct.getDateOpen().toString());
        lblBalance.setText(acct.getBalance());
        lblRate.setText("N/A");
        lblOverDraft.setText("N/A");
           
        if (acct instanceof SavingsAccount sa) {
        	lblRate.setText(NumberFormat.getPercentInstance().format(sa.getRate()));
        }
        
        if (acct instanceof SuperChequingAccount acc) {
        	lblOverDraft.setText(NumberFormat.getCurrencyInstance().format(acc.getOverDraft()));
        }
        
        txtAmount.setText("");
        cards.show(center, "acct");
        txtAmount.requestFocusInWindow();
	}
	
	private void handleLogout() {
		current = null;
		txtAccount.setText("");
        cards.show(center, "login");
        txtAccount.requestFocusInWindow();
	}
	
	// Seed data
	private void seedAccounts() {
		// Chequing accounts
		 accounts.put(101, new ChequingAccount(101, LocalDate.now().minusYears(3), "Charles", "Burns", 1.00));
		 accounts.put(102, new ChequingAccount(102, LocalDate.now().minusYears(1), "John", "Doe", 2.00));
		 accounts.put(103, new ChequingAccount(103, LocalDate.now().minusYears(10), "Bri", "Lane", 1.75));
		 
		 // Savings accounts
	     accounts.put(201, new SavingsAccount(201, LocalDate.now().minusYears(2), "Marge", "Simpson", 0.02));
	     accounts.put(202, new SavingsAccount(202, LocalDate.now().minusYears(6), "Evan", "King", 0.03));
	     accounts.put(203, new SavingsAccount(203, LocalDate.now().minusDays(90), "Alex", "Johnson", 0.05));
	     
	     // Super chequing accounts
	     accounts.put(301, new SuperChequingAccount(301, LocalDate.now().minusYears(1), "Homer", "Simpson", 1.00, 200.00));
	     accounts.put(302, new SuperChequingAccount(302, LocalDate.now().minusYears(7), "Bob", "Bown", 1.50, 500.00));
	     accounts.put(303, new SuperChequingAccount(303, LocalDate.now().minusYears(1), "Andy", "Park", 1.25, 1000.00));	     
	}
	
	// Parse double helper 
	private static Double parseDouble(String amount) {
		try {
			return Double.parseDouble(amount);
		} catch (Exception e) {
			return null;
		}
	}
	
	// Parse integer helper
	private static Integer parseInt(String amount) {
		try {
			return Integer.parseInt(amount);
		} catch (Exception e) {
			return null;
		}
	}
	
	// Info helper which displays specified message to user
    private static void info(String msg) {
        JOptionPane.showMessageDialog(null, msg, "ATM", JOptionPane.INFORMATION_MESSAGE);
    }
	
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Splash::new); // Note: used AI to help understand how to invoke splash screen before main application runs
    }
	
}