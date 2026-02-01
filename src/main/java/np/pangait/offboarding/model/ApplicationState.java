package np.pangait.offboarding.model;

public class ApplicationState {

    private int increment;
    private long money;
    public ApplicationState(int increment, long money) {
        this.increment = increment;
        this.money = money;
    }

    public int getIncrement() {
        return increment;
    }

    public long getMoney() {
        return money;
    }

    public void setIncrement(int increment) {
        this.increment = increment;
    }

    public void setMoney(long money) {
        this.money = money;
    }
}
