public  class constants{
    public static final String MAPPING = "/api/v1";
    public static final String LEDGER = "/ledger";
    public static final String VERIFIER = "/verifier";
    public static final String BASE_ADDRESS = "https://localhost:";

    public static final int LEDGER_PORT_HTTPS = 8443;
    public static final int VERIFIER_PORT_HTTPS = 8444;
    public static final int AUDITOR_PORT_HTTPS = 8445;
    public static final int MONITOR_PORT_HTTPS = 8446;


    public static final String REGISTER = BASE_ADDRESS + VERIFIER_PORT_HTTPS + MAPPING + "/user/register";
    public static final String LOGIN = BASE_ADDRESS + VERIFIER_PORT_HTTPS + MAPPING  + "/user/login";
    public static final String BASE_URL_LEDGER = BASE_ADDRESS + LEDGER_PORT_HTTPS + "/api/v1/ledger";
    public static final String BASE_URL_VERIFIER = BASE_ADDRESS + VERIFIER_PORT_HTTPS + "/api/v1/verifier";
    public static final String BASE_URL_USER = BASE_ADDRESS + VERIFIER_PORT_HTTPS + "/api/v1/user";
    public static final String BASE_URL_REFRESH = BASE_ADDRESS + VERIFIER_PORT_HTTPS + "/api/v1/refresh";
    public static final String BASE_URL_AUDITOR = BASE_ADDRESS + AUDITOR_PORT_HTTPS + "/api/v1/auditor";
    public static final String BASE_URL_MONITOR = BASE_ADDRESS + MONITOR_PORT_HTTPS + "/api/v1/monitor";
}