package lk.jiat.assignment.ejb.bean;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AuctionUpdateEvent implements Serializable {

    private final double currentBid;
    private final String lastBidder;
    private final List<Map<String, Serializable>> history;
    private final long auctionEndTime; // Added field for timer

    public AuctionUpdateEvent(double currentBid, String lastBidder, List<Map<String, Serializable>> history, long auctionEndTime) {
        this.currentBid = currentBid;
        this.lastBidder = lastBidder;
        this.history = history;
        this.auctionEndTime = auctionEndTime; // Added to constructor
    }

    // Getters for all fields
    public double getCurrentBid() { return currentBid; }
    public String getLastBidder() { return lastBidder; }
    public List<Map<String, Serializable>> getHistory() { return history; }
    public long getAuctionEndTime() { return auctionEndTime; }

    public Map<String, Serializable> toMap() {
        Map<String, Serializable> map = new HashMap<>();
        map.put("type", "UPDATE");
        map.put("currentBid", this.currentBid);
        map.put("lastBidder", this.lastBidder);
        map.put("history", (Serializable) this.history);
        map.put("auctionEndTime", this.auctionEndTime); // Add end time to map
        return map;
    }
}
