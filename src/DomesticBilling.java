class DomesticBilling extends BillingType {
    @Override
    public double calculateCharge(int units) {
        if (units <= 100) return units * 5;
        if (units <= 200) return 100 * 5 + (units - 100) * 8;
        return 100 * 5 + 100 * 8 + (units - 200) * 10;
    }
}