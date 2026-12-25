public class RemoteAssistRental extends Rental {
    private static final int BASE_PRICE = 10;

    public RemoteAssistRental(boolean addOn) {
        super("Remote Assist", "Encouraging words", addOn);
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
