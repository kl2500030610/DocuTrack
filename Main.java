// Compile: find . -name "*.java" | xargs javac -d out
// Run:     java -cp out Main

import server.DocuTrackServer;

public class Main {
    public static void main(String[] args) throws Exception {
        DocuTrackServer server = new DocuTrackServer(8080);
        server.start();
    }
}
