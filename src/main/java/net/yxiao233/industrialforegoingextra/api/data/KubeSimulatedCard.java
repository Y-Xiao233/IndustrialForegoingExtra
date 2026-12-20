package net.yxiao233.industrialforegoingextra.api.data;



public class KubeSimulatedCard extends SimulatedCard{
    private final int maxFluidDataStorage;
    private final int maxMobDataStorage;
    private final int maxOreDataStorage;
    public KubeSimulatedCard(Properties properties, int maxFluidDataStorage, int maxMobDataStorage, int maxOreDataStorage) {
        super(properties);
        this.maxFluidDataStorage = maxFluidDataStorage;
        this.maxMobDataStorage = maxMobDataStorage;
        this.maxOreDataStorage = maxOreDataStorage;
    }

    @Override
    public int getMaxFluidDataStorage() {
        return maxFluidDataStorage;
    }

    @Override
    public int getMaxMobDataStorage() {
        return maxMobDataStorage;
    }

    @Override
    public int getMaxOreDataStorage() {
        return maxOreDataStorage;
    }

}
