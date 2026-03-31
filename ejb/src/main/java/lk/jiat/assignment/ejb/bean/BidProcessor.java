package lk.jiat.assignment.ejb.bean;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

import java.util.HashMap;
import java.util.Map;

@Stateless
public class BidProcessor {

    @EJB
    private AuctionManager auctionManager;

    @EJB
    private JmsService jmsService;

    public Map<String, String> placeBid(double amount, String user) {
        Map<String, String> response = new HashMap<>();

        // Validation logic
        if (user == null || user.isEmpty()) {
            response.put("status", "error");
            response.put("message", "User not identified.");
            return response;
        }
        if (amount <= auctionManager.getCurrentBid()) {
            response.put("status", "error");
            response.put("message", "Your bid must be higher than the current bid.");
            return response;
        }

        // If validation passes, send to JMS for processing
        Map<String, Object> bidData = new HashMap<>();
        bidData.put("amount", amount);
        bidData.put("user", user);

        jmsService.sendBidMessage(bidData);

        response.put("status", "success");
        response.put("message", "Bid received and is being processed.");
        return response;
    }
}
