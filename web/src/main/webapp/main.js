let countdownInterval; // To hold the timer object

// --- Main Event Listener ---
// This runs when the page is fully loaded.
document.addEventListener('DOMContentLoaded', () => {
    // This simple router checks which page is currently active and calls the relevant function.
    if (document.getElementById('loginForm')) {
        handleLoginPage();
    } else if (document.getElementById('registerForm')) {
        handleRegisterPage();
    } else if (document.querySelector('.dashboard')) {
        handleDashboardPage();
    }
});

// --- Page Handler Functions ---

/**
 * Handles all logic for the Login Page (login.html).
 */
function handleLoginPage() {
    const loginForm = document.getElementById('loginForm');
    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault(); // Prevent the form from submitting the traditional way
        const formData = new FormData(loginForm);
        const data = Object.fromEntries(formData.entries());

        try {
            // Send login data to the backend servlet
            const response = await fetch('/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(data)
            });

            const result = await response.json();

            if (response.ok) {
                // If login is successful, store username and redirect to dashboard
                localStorage.setItem('username', data.username);
                window.location.href = 'dashboard.jsp';
            } else {
                // If server sends an error, show it
                alert(`Login Failed: ${result.message}`);
            }
        } catch (error) {
            console.error('Login error:', error);
            alert('An error occurred during login. Please check the console.');
        }
    });
}

/**
 * Handles all logic for the Register Page (register.html).
 */
function handleRegisterPage() {
    const registerForm = document.getElementById('registerForm');
    registerForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const formData = new FormData(registerForm);
        const data = Object.fromEntries(formData.entries());

        try {
            // Send registration data to the backend servlet
            const response = await fetch('/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(data)
            });

            const result = await response.json();

            if (response.ok) {
                alert('Registration successful! Please login.');
                window.location.href = 'login.jsp';
            } else {
                alert(`Registration Failed: ${result.message}`);
            }
        } catch (error) {
            console.error('Registration error:', error);
            alert('An error occurred during registration. Please check the console.');
        }
    });
}

/**
 * Handles all logic for the Dashboard Page (dashboard.html).
 * This includes setting up the WebSocket connection for real-time updates.
 */
function handleDashboardPage() {
    // Ensure the user is logged in by checking localStorage
    const username = localStorage.getItem('username');
    if (!username) {
        window.location.href = 'login.jsp'; // Redirect to login if not authenticated
        return;
    }
    document.getElementById('usernameDisplay').textContent = username;

    // Connect to the WebSocket endpoint on the server
    const wsUrl = `ws://${window.location.host}/auction`;
    const webSocket = new WebSocket(wsUrl);

    // This runs when the WebSocket connection is successfully opened
    webSocket.onopen = () => {
        console.log('WebSocket connection established.');
        // Request the initial state of the auction from the server
        webSocket.send(JSON.stringify({ type: 'GET_STATE' }));
    };

    // This is the most important part: it runs every time the server sends a message
    webSocket.onmessage = (event) => {
        const data = JSON.parse(event.data);
        console.log('WebSocket message received:', data);

        // The server sends messages with a 'type'. We only care about 'UPDATE'.
        if (data.type === 'UPDATE') {
            updateDashboardUI(data); // Call the main UI update function
        }
    };

    webSocket.onclose = () => console.log('WebSocket connection closed.');
    webSocket.onerror = (error) => console.error('WebSocket error:', error);
}

// --- UI Update and Action Functions ---

/**
 * Main function to update all dynamic parts of the dashboard.
 * @param {object} data The data object from the WebSocket message.
 */
function updateDashboardUI(data) {
    // 1. Update Bid Price and Last Bidder
    document.getElementById('currentBid').textContent = data.currentBid.toFixed(2);
    document.getElementById('lastBidder').textContent = data.lastBidder;

    // Update the minimum value for the next bid to prevent lower bids
    const bidAmountInput = document.getElementById('bidAmount');
    if (bidAmountInput) {
        const minBid = parseFloat(data.currentBid) + 1;
        bidAmountInput.min = minBid;
        bidAmountInput.placeholder = `Enter more than ${data.currentBid.toFixed(2)}`;
    }

    // 2. Update Bid History list
    updateBidHistory(data.history);

    // 3. Update and Start the Countdown Timer
    startCountdown(data.auctionEndTime);
}

/**
 * Updates the bid history list in the UI.
 * @param {Array} history An array of bid objects [{amount: 15000, user: 'nimal'}, ...].
 */
function updateBidHistory(history) {
    const historyList = document.getElementById('bidHistoryList');
    if (!historyList) return;

    historyList.innerHTML = ''; // Clear the list before adding new items

    if (history && history.length > 0) {
        // Reverse the history to show the latest bid on top
        history.slice().reverse().forEach(bid => {
            const li = document.createElement('li');
            li.textContent = `LKR ${bid.amount.toFixed(2)} - by ${bid.user}`;
            historyList.appendChild(li);
        });
    } else {
        // Show a message if no bids have been placed
        historyList.innerHTML = '<li>No bids have been placed yet.</li>';
    }
}

/**
 * Starts or resets the countdown timer on the dashboard.
 * @param {number} endTime The timestamp (in milliseconds) when the auction ends.
 */
function startCountdown(endTime) {
    // Clear any existing timer to prevent multiple timers running at once
    clearInterval(countdownInterval);
    const timeLeftSpan = document.getElementById('timeLeft');

    countdownInterval = setInterval(() => {
        const now = new Date().getTime();
        const distance = endTime - now;

        // If the countdown is finished, display "AUCTION ENDED" and disable bidding
        if (distance < 0) {
            clearInterval(countdownInterval);
            timeLeftSpan.textContent = "AUCTION ENDED";
            timeLeftSpan.style.color = '#dc3545'; // Red color
            document.getElementById('bidAmount').disabled = true;
            document.querySelector('.bid-form .btn').disabled = true;
            return;
        }

        // Calculate minutes and seconds remaining
        const minutes = Math.floor((distance % (1000 * 60 * 60)) / (1000 * 60));
        const seconds = Math.floor((distance % (1000 * 60)) / 1000);

        // Format time to always show two digits (e.g., 05:09) and display it
        timeLeftSpan.textContent = `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`;
        timeLeftSpan.style.color = '#343a40'; // Restore default color
        document.getElementById('bidAmount').disabled = false;
        document.querySelector('.bid-form .btn').disabled = false;

    }, 1000); // This function runs every second
}

/**
 * Called when the 'Place Bid' button is clicked.
 */
async function placeBid() {
    const amountInput = document.getElementById('bidAmount');
    const amount = amountInput.value;

    if (!amount) {
        showMessage('Please enter a bid amount.', 'error');
        return;
    }

    // We only need to send the amount. The server knows who the user is from the session.
    const bidData = { amount: parseFloat(amount) };

    try {
        const response = await fetch('/bid', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(bidData)
        });

        const result = await response.json();

        if (response.ok) {
            showMessage('Bid placed! Waiting for confirmation.', 'success');
            amountInput.value = ''; // Clear the input field
        } else {
            // Show any error message from the server (e.g., "Bid too low")
            showMessage(`Error: ${result.message}`, 'error');
        }

    } catch (error) {
        console.error('Error placing bid:', error);
        showMessage('An error occurred while placing the bid.', 'error');
    }
}

/**
 * A utility function to show temporary messages to the user.
 * @param {string} message The message to display.
 * @param {string} type 'success' or 'error' for styling.
 */
function showMessage(message, type) {
    const messageBox = document.getElementById('messageBox');
    if(messageBox) {
        messageBox.textContent = message;
        messageBox.className = `message-box ${type}`; // Applies .success or .error CSS class
        // Hide the message after 5 seconds
        setTimeout(() => {
            messageBox.className = 'message-box';
        }, 5000);
    }
}