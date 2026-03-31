<%--
  Created by IntelliJ IDEA.
  User: ADMIN
  Date: 6/8/2025
  Time: 9:21 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Auction Dashboard</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<header class="header">
    <h1>Online Auction</h1>
    <div id="userInfo">Welcome, <span id="usernameDisplay"></span></div>
</header>
<div class="container dashboard">
    <!-- Auction Item -->
    <div class="card auction-item">
        <img src="https://placehold.co/600x400/EEE/31343C?text=Auction+Item" alt="Auction Item Image">
        <h3 id="itemName">Vintage Watch</h3>
        <p><strong>Time Left:</strong> <span id="timeLeft">10:00</span></p>
        <p class="price"><strong>Current Bid:</strong> LKR <span id="currentBid">15000</span></p>
        <p><strong>Last Bidder:</strong> <span id="lastBidder">-</span></p>

        <div class="bid-form">
            <input type="number" id="bidAmount" placeholder="Your Bid Amount" min="15001">
            <button class="btn" onclick="placeBid()">Place Bid</button>
        </div>
        <div id="messageBox" class="message-box"></div>
    </div>

    <!-- Bid History -->
    <div class="card bid-history">
        <h3>Bid History</h3>
        <ul id="bidHistoryList">
            <!-- Bid history will be populated by JS -->
            <li>LKR 15000 - user_isuru</li>
            <li>LKR 14500 - user_nimal</li>
        </ul>
    </div>
</div>
<script src="main.js"></script>
</body>
</html>
