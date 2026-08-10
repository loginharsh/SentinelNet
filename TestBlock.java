import com.sentinelnet.firewall.BanManager;

public class TestBlock {

    public static void main(String[] args) throws Exception {

        BanManager.ban("1.2.3.4");

        System.out.println("Waiting for automatic unban...");

        Thread.sleep(310000); // 5 min 10 sec
    }
}
