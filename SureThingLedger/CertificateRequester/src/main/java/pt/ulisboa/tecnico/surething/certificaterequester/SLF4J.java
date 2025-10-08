package pt.ulisboa.tecnico.surething.certificaterequester;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SLF4J {
    public static Logger logger = LoggerFactory.getLogger(SLF4J.class);

    public static void main(String[] args) {
        logger.debug("Debug log message");
        logger.info("Info log message");
        logger.error("Error log message");
    }
}
