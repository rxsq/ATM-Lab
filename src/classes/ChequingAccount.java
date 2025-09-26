package classes;

import java.text.NumberFormat;
import java.time.LocalDate;

public class ChequingAccount extends BankAccount{
	private double fee;
	
	private static double defaultFee = 5;
	
	public ChequingAccount(int number, LocalDate dateOpen) {
		super(number, dateOpen);
		this.fee = defaultFee;
	}
	
	public ChequingAccount(int number, LocalDate dateOpen, String first, String last) {
		super(number, dateOpen, first, last);
		this.fee = defaultFee;
	}
	
	public ChequingAccount(int number, LocalDate dateOpen, String first, String last, double fee) {
		super(number, dateOpen, first, last);
		setFee(fee);
	}
	
	public double getFee() {
		return fee;
	}
	
	public void setFee(double fee) {
		this.fee = (fee >= 0) ? fee : defaultFee;
	}
	
	public double getDefaultFee() {
		return defaultFee;
	}
	
	public double applyFee() {
		this.balance = this.balance - this.fee;
		return this.balance;
	}
	
	@Override
	public String toString() {
		NumberFormat nf = NumberFormat.getCurrencyInstance();
        return super.toString() + String.format("%n\tFee: %s", nf.format(this.fee));
	}
	
	@Override
	public double withdraw(double amount) {
		if (amount > 0 && this.balance - amount >= 0) {
			this.balance = this.balance - amount;
			return amount;
		}
		return 0;
	}
}
