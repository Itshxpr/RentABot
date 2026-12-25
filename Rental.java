public abstract class Rental {
    private static final int INSURANCE_FEE = 1000;
    private static final int ADD_ON_FEE = 100;

    private String optionName;
    private String addOnName;
    private boolean addOn;

    protected Rental(String optionName, String addOnName, boolean addOn) {
        this.optionName = optionName;
        this.addOnName = addOnName;
        this.addOn = addOn;
    }

    public String getOptionName() {
        return optionName;
    }

    public String getAddOnName() {
        return addOnName;
    }

    public boolean hasAddOn() {
        return addOn;
    }

    public int getAddOnCharge() {
        return addOn ? ADD_ON_FEE : 0;
    }

    public int getInsuranceFee() {
        return INSURANCE_FEE;
    }

    public abstract int getBasePrice();

    public abstract int calculatePrice();
}
