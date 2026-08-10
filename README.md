# SentinelNet 
Java-Based Host Intrusion Prevention System (IPS) 
## Features 
- Real-time SYN flood detection
- Automatic IP blocking with iptables
- Temporary bans with auto-unblock
- SQLite forensic logging
-Packet capture using Pcap4J
## Tech Stack 
- Java 
- Maven
- Pcap4J
- SQLite
- iptables
## Run on Kali Linux
### Clone the repository git clone 
https://github.com/loginharsh/SentinelNet.git 
cd SentinelNet
### Build the project 
mvn clean compile
### Run SentinelNet 
sudo mvn exec:java -Dexec.mainClass="com.sentinelnet.Main"
### View SQLite logs 
sqlite3 sentinelnet.db "SELECT * FROM events;"
### Remove a blocked IP manually 
sudo iptables -D INPUT -s <IP_ADDRESS> -j DROP
### List firewall rules 
sudo iptables -L INPUT -n --line-numbers
