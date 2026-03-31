package lk.jiat.assignment.ejb.bean;

import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.EJB;
import jakarta.ejb.MessageDriven;
import jakarta.jms.MapMessage;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;

@MessageDriven(name = "BidMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationType",propertyValue = "jakarta.jms.Topic"),
        @ActivationConfigProperty(propertyName = "destinationLookup",propertyValue = "activeMqTopic"),
        @ActivationConfigProperty(propertyName = "destination",propertyValue = "activeMqTopic"),
        @ActivationConfigProperty(propertyName = "resourceAdapter",propertyValue = "activemq-rar-6.1.6"),
})
public class BidMDB implements MessageListener {

    @EJB
    private AuctionManager auctionManager;

    @Override
    public void onMessage(Message message) {
        try {
            if (message instanceof MapMessage) {
                MapMessage mapMessage = (MapMessage) message;
                double amount = mapMessage.getDouble("amount");
                String user = mapMessage.getString("user");

                System.out.println("MDB Received Bid: " + amount + " from " + user);

                // Process the bid using the Singleton bean
                boolean success = auctionManager.processBid(amount, user);

                if(success) {
                    System.out.println("Bid processed successfully by MDB.");
                } else {
                    System.out.println("Bid was not successful (e.g., another higher bid came first).");
                }
            }
        } catch (Exception e) {
            System.err.println("Error in MDB: " + e.getMessage());
        }
    }
}
