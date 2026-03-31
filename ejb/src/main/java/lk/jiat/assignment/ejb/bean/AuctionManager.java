package lk.jiat.assignment.ejb.bean;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.ejb.Singleton;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;

import java.io.Serializable;
import java.util.*;

@Singleton
@Lock(LockType.WRITE)
public class AuctionManager {

    // --- Auction State ---
    private double currentBid;
    private String lastBidder;
    private long auctionEndTime; // Auction end time in milliseconds

    private final List<Map<String, Serializable>> bidHistory = Collections.synchronizedList(new ArrayList<>());
    private final Map<String, Map<String, String>> users = Collections.synchronizedMap(new HashMap<>());

    @Inject
    private Event<AuctionUpdateEvent> auctionEvent;

    // Constants for the timer
    private static final long AUCTION_DURATION_MS = 5 * 60 * 1000; // 5 minutes

    @PostConstruct
    public void initialize() {
        currentBid = 15000.0;
        lastBidder = "None";
        resetTimer(); // Set the initial timer

        registerUser("isuru", "123", "Isuru Rajapakse");
        registerUser("nimal", "456", "Nimal Silva");
    }

    private void resetTimer() {
        // Sets the auction end time to 5 minutes from now
        this.auctionEndTime = System.currentTimeMillis() + AUCTION_DURATION_MS;
    }

    public boolean processBid(double amount, String user) {
        // Check if the auction is still active
        if (System.currentTimeMillis() > auctionEndTime) {
            System.out.println("Attempted to bid on an expired auction.");
            return false; // Auction has ended
        }

        if (amount > currentBid) {
            this.currentBid = amount;
            this.lastBidder = user;

            Map<String, Serializable> bid = new HashMap<>();
            bid.put("amount", amount);
            bid.put("user", user);
            bidHistory.add(bid);

            resetTimer(); // Reset the timer on each valid bid

            // Fire an event with the complete, updated state
            System.out.println("EJB: Firing AuctionUpdateEvent.");
            auctionEvent.fire(new AuctionUpdateEvent(this.currentBid, this.lastBidder, getBidHistory(), this.auctionEndTime));

            return true;
        }
        return false;
    }

    // This method is called by the WebSocket to get the initial state for a new user
    public void sendInitialState() {
        System.out.println("EJB: Firing initial state event for new client.");
        auctionEvent.fire(new AuctionUpdateEvent(this.currentBid, this.lastBidder, getBidHistory(), this.auctionEndTime));
    }

    // --- Other methods (registerUser, validateUser, getters) remain the same ---

    public boolean registerUser(String username, String password, String fullName) {
        if (users.containsKey(username)) { return false; }
        Map<String, String> userData = new HashMap<>();
        userData.put("password", password);
        userData.put("fullName", fullName);
        users.put(username, userData);
        return true;
    }

    public boolean validateUser(String username, String password) {
        Map<String, String> userData = users.get(username);
        return userData != null && password != null && password.equals(userData.get("password"));
    }

    @Lock(LockType.READ)
    public double getCurrentBid() { return currentBid; }

    @Lock(LockType.READ)
    public String getLastBidder() { return lastBidder; }

    @Lock(LockType.READ)
    public List<Map<String, Serializable>> getBidHistory() { return new ArrayList<>(bidHistory); }

    @Lock(LockType.READ)
    public long getAuctionEndTime() { return auctionEndTime; }
}