package classes;

import java.text.NumberFormat;
import java.time.LocalDate;

public class SavingsAccount extends BankAccount {
	private double rate;
	
	private static double defaultRate = 0.04;
	
	private double charge = 0.50;
	
	public SavingsAccount(int number, LocalDate dateOpen) {
		super(number, dateOpen);
		this.rate = defaultRate;
	}
	
	public SavingsAccount(int number, LocalDate dateOpen, String first, String last, double rate) {
		super(number, dateOpen, first, last);
		setRate(rate);
	}
	
	public double getRate() {
		return rate;
	}
	
	public void setRate(double rate) {
		this.rate = (rate > 0) ? rate : defaultRate;
	}
	
	public double getCharge() {
		return charge;
	}
	
	public void setCharge(double value) {
		this.charge = (value > 0) ? value: charge;
	}
	
	public double applyInterest() {
		double interest = super.balance * this.rate;
		super.balance += interest;
		return interest;
	}
	
	@Override
	public String toString() {
		NumberFormat nf = NumberFormat.getCurrencyInstance();
		return super.toString() + String.format("%n\tRate: %s", nf.format(this.rate));
	}
	
	@Override
	public double withdraw(double amount) {
		if (amount > 0 && super.balance >= (amount + charge)) {
			super.balance -= (amount += charge);
			return amount;
		}
		else return 0;
	}
}
