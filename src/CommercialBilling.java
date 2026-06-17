// CommercialBilling.java  (new file)
class CommercialBilling extends BillingType {
    @Override
    public double calculateCharge(int units) {
        return units * 15.0;   // or implement slabs later if needed
    }
}