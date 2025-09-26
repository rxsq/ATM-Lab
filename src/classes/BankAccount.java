package classes;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

public abstract class BankAccount {
	private final int number; // customer's account number
	private String first; // customer's first name
	private String last; // customer's last name
	protected double balance; // account balance 
	
	private final LocalDate dateOpen; // date account was opened
	
	private static int count = 0; // number of accounts in memory
	private static final String BANKNAME = "Bank of Vanscoy";
	
	public BankAccount(int number, LocalDate dateOpen) {
		setAccount();
		this.number = (number > 0) ? number : 0;
		LocalDate today = LocalDate.now();
		this.dateOpen = (dateOpen != null && !dateOpen.isAfter(today)) ? dateOpen : today;
	}
	
	public BankAccount(int number, LocalDate dateOpen, String first, String last) {
		setAccount();
		this.number = (number > 0) ? number : 0;
		LocalDate today = LocalDate.now();
		this.dateOpen = (dateOpen != null && !dateOpen.isAfter(today)) ? dateOpen : today;
		setFirst(first);
		setLast(last);
	}
	
	private void setAccount() {
		this.first = "Unknown";
		this.last = "Unknown";
		this.balance = 0;
		count++;
	}
	
	public String getFirst() {
		return this.first;
	}
	
	public void setFirst(String first) {
		if (first != null && !first.isEmpty()) {
			this.first = first;
		}
	}
	
	public String getLast() {
		return this.last;
	}
	
	public void setLast(String last) {
		if (last != null && !last.isEmpty()) {
			this.last = last;
		}
	}
	
	public int getNumber() {
		return this.number;
	}
	
	public String getDateOpen() {
		return this.dateOpen.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG));
	}
	
	public String getBalance() {
		NumberFormat nf = NumberFormat.getCurrencyInstance();
		return nf.format(this.balance);
	}
	
	public double getBalanceValue() {
	    return this.balance;
	}
	
	public static String getbankName() {
		return BANKNAME;
	}
	
	public static int getCount() {
		return count;
	}
	
	public double deposit(double amount) {
		if (amount > 0) {
			this.balance += amount;
			return this.balance;
		}
		return 0;
	}
	
	@Override
    public String toString() {
        NumberFormat nf = NumberFormat.getCurrencyInstance();
        return String.format(
            "%n\tAccount: %d%n\tName: %s%n\tBalance: %s%n\tOpened: %s%n",
            getNumber(),
            getFirst() + " " + getLast(),
            nf.format(this.balance),
            getDateOpen()
        );
    }
	
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof BankAccount)) return false;
        BankAccount other = (BankAccount) obj;
        return this.number == other.number;
    }
    
    public abstract double withdraw(double amount);
}
