package lk.jiat.assignment.ejb.bean;

import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.jms.JMSContext;
import jakarta.jms.Queue;
import jakarta.jms.Topic;

import java.util.Map;

@Stateless
public class JmsService {

    @Inject
    private JMSContext context; // Use CDI to inject the JMSContext

    @Resource(lookup = "activeMqTopic")
    private Topic auctionUpdatesTopic;

    public void sendBidMessage(Map<String, Object> bidData) {
        try {
            // Send a map message to the queue
            context.createProducer().send(auctionUpdatesTopic, bidData);
            System.out.println("JMS Message Sent: " + bidData);
        } catch (Exception e) {
            System.err.println("Error sending JMS message: " + e.getMessage());
        }
    }
}
