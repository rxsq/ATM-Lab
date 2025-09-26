package classes;

import java.text.NumberFormat;
import java.time.LocalDate;

public final class SuperChequingAccount extends ChequingAccount
{
	private double overDraft;

	public SuperChequingAccount(int number, LocalDate dateOpen)
	{
		super(number, dateOpen);
		this.overDraft = 0;
	}
	
	public SuperChequingAccount(int number, LocalDate dateOpen, String first, String last)
	{
		super(number, dateOpen, first, last);
		this.overDraft = 0;
	}
	
	public SuperChequingAccount(int number, LocalDate dateOpen, String first, String last, double fee)
	{
		super(number, dateOpen, first, last, fee);
		this.overDraft = 0;
	}
	
	public SuperChequingAccount(int number, LocalDate dateOpen, String first, String last, double fee, double overDraft)
	{
		super(number, dateOpen, first, last, fee);
		setOverDraft(overDraft);
	}

	public double getOverDraft() {
		return overDraft;
	}
	
	public void setOverDraft(double value) {
		this.overDraft = ( value >= 0) ? value : 0;
	}

	@Override
	public String toString()
	{
		NumberFormat nf = NumberFormat.getCurrencyInstance();
		return super.toString() + String.format("%n\tDraft: %s", nf.format(this.overDraft));
	}

	@Override
	public double withdraw(double amount)
	{
		if(amount > 0 && (super.balance + this.overDraft) >= amount)
		{
			super.balance -= amount;
			return amount;
		}
		else
			return 0;
	}
}
