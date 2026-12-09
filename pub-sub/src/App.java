public class App {
    public static void main(String[] args) throws Exception {
        System.out.println("Hello, World!");
    }
}

/*
1. The Pub-Sub system should allow publishers to publish messages to specific topics.
2. Subscribers should be able to subscribe to topics of interest and receive messages published to those topics.
3. The system should support multiple publishers and subscribers.
4. Messages should be delivered to all subscribers of a topic in real-time.
5. The system should handle concurrent access and ensure thread safety.
6. The Pub-Sub system should be scalable and efficient in terms of message delivery.
questions
1. ephemeral topics?
2. synchronous or asynchronous?
3. failure scenarios: if a subscriber fails to receive a message, should the system retry or drop the message or block delivery
4. (lil advanced) does each subscriber recieve the message independently or do we want consumer groups?
*/