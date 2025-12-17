import java.math.BigDecimal;
import java.util.Comparator;

public class Deposit {
    private String accountId;
    private String type; 
    private String name;
    private String country;
    private String depositor;
    private BigDecimal amount;
    private BigDecimal profitability;
    private int timeConstraints;

   
    public String getAccountId() { return accountId; }
    public void setAccountId(String accountId) { this.accountId = accountId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getDepositor() { return depositor; }
    public void setDepositor(String depositor) { this.depositor = depositor; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getProfitability() { return profitability; }
    public void setProfitability(BigDecimal profitability) { this.profitability = profitability; }

    public int getTimeConstraints() { return timeConstraints; }
    public void setTimeConstraints(int timeConstraints) { this.timeConstraints = timeConstraints; }

    @Override
    public String toString() {
        return String.format("Deposit{id='%s', type='%s', depositor='%s', amount=%s}", 
                             accountId, type, depositor, amount);
    }

   
    public static Comparator<Deposit> byAmountComparator = new Comparator<Deposit>() {
        @Override
        public int compare(Deposit d1, Deposit d2) {
            return d1.getAmount().compareTo(d2.getAmount());
        }
    };
}