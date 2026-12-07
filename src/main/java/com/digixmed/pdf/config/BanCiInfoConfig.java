package com.digixmed.pdf.config;

/**
 * 班次配置（MongoDB initSystemConfig.banCiInfoList 元素）。
 */
public class BanCiInfoConfig {
    private String name;
    private int banCiStartHour;
    private int banCiEndHour;
    private int obsStartHour;
    private int obsEndHour;
    private int balanceStartHour;
    private int balanceEndHour;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getBanCiStartHour() {
        return banCiStartHour;
    }

    public void setBanCiStartHour(int banCiStartHour) {
        this.banCiStartHour = banCiStartHour;
    }

    public int getBanCiEndHour() {
        return banCiEndHour;
    }

    public void setBanCiEndHour(int banCiEndHour) {
        this.banCiEndHour = banCiEndHour;
    }

    public int getObsStartHour() {
        return obsStartHour;
    }

    public void setObsStartHour(int obsStartHour) {
        this.obsStartHour = obsStartHour;
    }

    public int getObsEndHour() {
        return obsEndHour;
    }

    public void setObsEndHour(int obsEndHour) {
        this.obsEndHour = obsEndHour;
    }

    public int getBalanceStartHour() {
        return balanceStartHour;
    }

    public void setBalanceStartHour(int balanceStartHour) {
        this.balanceStartHour = balanceStartHour;
    }

    public int getBalanceEndHour() {
        return balanceEndHour;
    }

    public void setBalanceEndHour(int balanceEndHour) {
        this.balanceEndHour = balanceEndHour;
    }

    @Override
    public String toString() {
        return "BanCiInfoConfig(name=" + name + ", banCiStartHour=" + banCiStartHour
                + ", banCiEndHour=" + banCiEndHour + ", obsStartHour=" + obsStartHour
                + ", obsEndHour=" + obsEndHour + ", balanceStartHour=" + balanceStartHour
                + ", balanceEndHour=" + balanceEndHour + ")";
    }
}
