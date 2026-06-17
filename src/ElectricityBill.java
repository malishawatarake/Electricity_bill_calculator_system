class ElectricityBill {
    private Customer customer;
    private BillingType billingType;
    private int units;
    private double taxRate = 0.05;

    public ElectricityBill(Customer customer, BillingType billingType, int units) {
        this.customer = customer;
        this.billingType = billingType;
        this.units = units;
    }

    public double calculateBaseCharge() {
        return billingType.calculateCharge(units);
    }

    public double calculateTax() {
        return calculateBaseCharge() * taxRate;
    }

    public double calculateTotal() {
        return calculateBaseCharge() + calculateTax();
    }

    public Customer getCustomer() { return customer; }
    public int getUnits() { return units; }
    public void setUnits(int units) { this.units = units; }
    public void setBillingType(BillingType type) { this.billingType = type; }

    public String getBillingTypeName() {
        return (billingType instanceof DomesticBilling) ? "Domestic" : "Commercial";
    }

    @Override
    public String toString() {
        return "Customer          : " + customer.getName() +
                "\nAddress           : " + customer.getAddress() +
                "\nUnits Consumed    : " + units +
                "\nType              : " + getBillingTypeName() +
                "\nBase Charge       : Rs " + String.format("%.2f", calculateBaseCharge()) +
                "\nTax (5%)          : Rs " + String.format("%.2f", calculateTax()) +
                "\n──────────────────────────────" +
                "\nTotal Amount      : Rs " + String.format("%.2f", calculateTotal());
    }
}
