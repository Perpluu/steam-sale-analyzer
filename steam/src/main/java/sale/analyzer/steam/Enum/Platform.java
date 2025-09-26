package sale.analyzer.steam.Enum;

public enum Platform {
    WINDOWS("Windows"),
    LINUX("Linux"),
    MAC("MacOs");

    private final String platformName;

    Platform(String platformName){
        this.platformName = platformName;
    }

    public String getPlatformName(){
        return platformName;
    }
}
