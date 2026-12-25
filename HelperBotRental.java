public class HelperBotRental extends Rental {
    private static final int BASE_PRICE = 25;
    private String dock;

    public HelperBotRental(boolean addOn, String dock) {
        super("Helper Bot", "Second chore per day", addOn);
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
