public class DeluxeBotRental extends Rental {
    private static final int BASE_PRICE = 40;
    private String dock;

    public DeluxeBotRental(boolean addOn, String dock) {
        super("Deluxe Bot", "Extra battery pack", addOn);
        this.dock = dock;
    }

    public String getDock() {
        return dock;
    }

    @Override
    public int getBasePrice() {
        return BASE_PRICE;
    }

    @Override
    public int calculatePrice() {
        return BASE_PRICE + getAddOnCharge() + getInsuranceFee();
    }
}
