public class ButlerBotRental extends Rental {
    private static final int BASE_PRICE = 60;

    public ButlerBotRental(boolean addOn) {
        super("Personal Butler Bot", "British accent", addOn);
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
