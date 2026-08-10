import com.sentinelnet.logging.EventLogger;

public class TestLog {

    public static void main(String[] args) {

        EventLogger.log("192.168.1.50", "BLOCKED", "SYN flood");

        EventLogger.log("192.168.1.50", "UNBLOCKED", "Ban expired");
    }
}
