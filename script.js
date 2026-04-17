const API_BASE_URL = "http://localhost:8080";

const registerForm = document.getElementById("registerForm");
const loginForm = document.getElementById("loginForm");
const menuFilterForm = document.getElementById("menuFilterForm");
const menuForm = document.getElementById("menuForm");
const orderForm = document.getElementById("orderForm");
const paymentForm = document.getElementById("paymentForm");
const trackForm = document.getElementById("trackForm");
const statusForm = document.getElementById("statusForm");
const cancelForm = document.getElementById("cancelForm");
const historyForm = document.getElementById("historyForm");
const reviewForm = document.getElementById("reviewForm");
const assignedOrdersForm = document.getElementById("assignedOrdersForm");
const customerReviewsForm = document.getElementById("customerReviewsForm");
const loadMenuButton = document.getElementById("loadMenuButton");
const loadOrdersButton = document.getElementById("loadOrdersButton");
const loadCustomersButton = document.getElementById("loadCustomersButton");
const outputBox = document.getElementById("outputBox");
const messageBox = document.getElementById("messageBox");
const toast = document.getElementById("toast");
const currentSessionLabel = document.getElementById("currentSessionLabel");
const logoutButton = document.getElementById("logoutButton");
let toastTimer;

initializeSession();
enforceNumberInputBounds();

if (registerForm) {
    registerForm.addEventListener("submit", registerCustomer);
}
if (loginForm) {
    loginForm.addEventListener("submit", loginUser);
}
if (menuFilterForm) {
    menuFilterForm.addEventListener("submit", loadRestaurantMenu);
}
if (menuForm) {
    menuForm.addEventListener("submit", createMenuItem);
}
if (orderForm) {
    orderForm.addEventListener("submit", placeOrder);
}
if (paymentForm) {
    paymentForm.addEventListener("submit", processPayment);
}
if (trackForm) {
    trackForm.addEventListener("submit", trackOrder);
}
if (statusForm) {
    statusForm.addEventListener("submit", updateStatus);
}
if (cancelForm) {
    cancelForm.addEventListener("submit", cancelOrder);
}
if (historyForm) {
    historyForm.addEventListener("submit", loadCustomerHistory);
}
if (reviewForm) {
    reviewForm.addEventListener("submit", submitReview);
}
if (assignedOrdersForm) {
    assignedOrdersForm.addEventListener("submit", loadAssignedOrders);
}
if (customerReviewsForm) {
    customerReviewsForm.addEventListener("submit", loadCustomerReviews);
}
if (loadMenuButton) {
    loadMenuButton.addEventListener("click", loadMenu);
}
if (loadOrdersButton) {
    loadOrdersButton.addEventListener("click", loadOrders);
}
if (loadCustomersButton) {
    loadCustomersButton.addEventListener("click", loadCustomers);
}
if (logoutButton) {
    logoutButton.addEventListener("click", logoutUser);
}

async function registerCustomer(event) {
    event.preventDefault();

    const body = {
        name: document.getElementById("customerName").value,
        phone: document.getElementById("customerPhone").value,
        address: document.getElementById("customerAddress").value,
        username: document.getElementById("customerUsername").value,
        password: document.getElementById("customerPassword").value
    };

    const data = await callApi("/api/customers/register", "POST", body, "Customer registered");
    if (data && window.location.pathname.endsWith("/register.html")) {
        sessionStorage.setItem("pendingNotice", "Account created successfully. Please log in with your new credentials.");
        window.setTimeout(() => {
            window.location.href = "index.html";
        }, 800);
    }
}

async function loginUser(event) {
    event.preventDefault();

    const username = document.getElementById("loginUsername").value;
    const password = document.getElementById("loginPassword").value;
    const loginRoleField = document.getElementById("loginRole");

    let role;
    if (loginRoleField) {
        role = loginRoleField.value;
    } else {
        role = inferHomePageRole(username, password);
    }

    const body = {
        username: username,
        password: password,
        role: role
    };

    const data = await callApi("/api/auth/login", "POST", body, "Login successful");
    if (data) {
        persistSession(data.user);
    }
    if (data && window.location.pathname.endsWith("/index.html")) {
        const targetPage = getPortalPageForRole(role);
        showToast(`Redirecting to ${formatRole(role).toLowerCase()} portal...`, "success");
        window.setTimeout(() => {
            window.location.href = targetPage;
        }, 700);
    } else if (data) {
        reflectAuthenticatedState();
    }
}

async function loadRestaurantMenu(event) {
    event.preventDefault();
    const restaurantId = document.getElementById("menuRestaurantId").value;
    await callApi(`/api/menu/restaurant/${restaurantId}`, "GET", null, "Restaurant menu loaded");
}

async function createMenuItem(event) {
    event.preventDefault();

    const body = {
        restaurantId: Number(document.getElementById("menuRestaurantIdCreate").value),
        name: document.getElementById("menuName").value,
        description: document.getElementById("menuDescription").value,
        price: Number(document.getElementById("menuPrice").value),
        available: document.getElementById("menuAvailable").value === "true"
    };

    await callApi("/api/menu", "POST", body, "Menu item created");
}

async function placeOrder(event) {
    event.preventDefault();

    const deliveryAgentValue = document.getElementById("deliveryAgentId").value;

    const body = {
        customerId: Number(document.getElementById("customerId").value),
        restaurantId: Number(document.getElementById("restaurantId").value),
        deliveryAgentId: deliveryAgentValue ? Number(deliveryAgentValue) : null,
        menuItemId: Number(document.getElementById("menuItemId").value),
        quantity: Number(document.getElementById("quantity").value)
    };

    await callApi("/api/orders", "POST", body, "Order placed");
}

async function processPayment(event) {
    event.preventDefault();

    const body = {
        orderId: Number(document.getElementById("paymentOrderId").value),
        paymentType: document.getElementById("paymentType").value,
        paymentDetails: document.getElementById("paymentDetails").value
    };

    await callApi("/api/payments", "POST", body, "Payment processed");
}

async function trackOrder(event) {
    event.preventDefault();
    const id = document.getElementById("trackOrderId").value;
    await callApi(`/api/orders/${id}`, "GET", null, "Order fetched");
}

async function updateStatus(event) {
    event.preventDefault();
    const id = document.getElementById("statusOrderId").value;
    const action = document.getElementById("statusAction").value;
    await callApi(`/api/orders/${id}/${action}`, "PUT", null, "Order status updated");
}

async function cancelOrder(event) {
    event.preventDefault();
    const id = document.getElementById("cancelOrderId").value;
    await callApi(`/api/orders/${id}/cancel`, "PUT", null, "Order cancelled");
}

async function loadCustomerHistory(event) {
    event.preventDefault();
    const customerId = document.getElementById("historyCustomerId").value;
    await callApi(`/api/customers/${customerId}/orders`, "GET", null, "Customer order history loaded");
}

async function submitReview(event) {
    event.preventDefault();

    const body = {
        orderId: Number(document.getElementById("reviewOrderId").value),
        customerId: Number(document.getElementById("reviewCustomerId").value),
        rating: Number(document.getElementById("reviewRating").value),
        comment: document.getElementById("reviewComment").value
    };

    await callApi("/api/reviews", "POST", body, "Review submitted");
}

async function loadAssignedOrders(event) {
    event.preventDefault();
    const deliveryAgentId = document.getElementById("assignedDeliveryAgentId").value;
    await callApi(`/api/delivery/orders?deliveryAgentId=${deliveryAgentId}`, "GET", null, "Assigned orders loaded");
}

async function loadCustomerReviews(event) {
    event.preventDefault();
    const customerId = document.getElementById("reviewCustomerLookupId").value;
    await callApi(`/api/admin/customers/${customerId}/reviews`, "GET", null, "Customer reviews loaded");
}

async function loadMenu() {
    await callApi("/api/menu", "GET", null, "Menu loaded");
}

async function loadOrders() {
    await callApi("/api/orders", "GET", null, "Orders loaded");
}

async function loadCustomers() {
    await callApi("/api/admin/customers", "GET", null, "Customers loaded");
}

async function callApi(path, method, body, successMessage) {
    if (!messageBox || !outputBox) {
        return null;
    }

    messageBox.textContent = "Loading...";
    outputBox.className = "render-surface empty-state";
    outputBox.innerHTML = "Please wait...";
    updateStatusTone("loading");

    const options = {
        method: method,
        headers: {
            "Content-Type": "application/json"
        }
    };

    if (body) {
        options.body = JSON.stringify(body);
    }

    try {
        const response = await fetch(API_BASE_URL + path, options);
        const text = await response.text();
        let data;

        try {
            data = text ? JSON.parse(text) : {};
        } catch (error) {
            data = text;
        }

        if (!response.ok) {
            throw new Error(typeof data === "string" ? data : JSON.stringify(data, null, 2));
        }

        messageBox.textContent = successMessage;
        outputBox.className = "render-surface";
        outputBox.innerHTML = renderResponse(path, data, successMessage);
        updateStatusTone("success");
        showToast(successMessage, "success");
        outputBox.scrollIntoView({behavior: "smooth", block: "nearest"});
        return data;
    } catch (error) {
        messageBox.textContent = "Error";
        outputBox.className = "render-surface";
        outputBox.innerHTML = renderError(error.message);
        updateStatusTone("error");
        showToast(error.message, "error");
        outputBox.scrollIntoView({behavior: "smooth", block: "nearest"});
        return null;
    }
}

function showToast(message, type) {
    if (!toast) {
        return;
    }

    window.clearTimeout(toastTimer);
    toast.textContent = message;
    toast.className = `toast ${type}`;
    toastTimer = window.setTimeout(() => {
        toast.className = "toast hidden";
    }, 2600);
}

function updateStatusTone(state) {
    const statusDot = document.querySelector(".status-dot");
    if (!statusDot) {
        return;
    }

    if (state === "success") {
        statusDot.style.background = "#2f7d63";
        statusDot.style.boxShadow = "0 0 0 6px rgba(47, 125, 99, 0.12)";
    } else if (state === "error") {
        statusDot.style.background = "#9f4314";
        statusDot.style.boxShadow = "0 0 0 6px rgba(159, 67, 20, 0.12)";
    } else {
        statusDot.style.background = "#d8682a";
        statusDot.style.boxShadow = "0 0 0 6px rgba(216, 104, 42, 0.12)";
    }
}

function initializeSession() {
    const requiredRole = document.body.dataset.requiredRole;
    const session = getSession();

    if (requiredRole && (!session || session.role !== requiredRole)) {
        sessionStorage.setItem("pendingNotice", `Please sign in as ${formatRole(requiredRole)} to access that page.`);
        window.location.href = "index.html";
        return;
    }

    reflectAuthenticatedState();

    const pendingNotice = sessionStorage.getItem("pendingNotice");
    if (pendingNotice) {
        showToast(pendingNotice, "error");
        sessionStorage.removeItem("pendingNotice");
    }
}

function reflectAuthenticatedState() {
    const session = getSession();
    const authCard = loginForm ? loginForm.closest(".auth-card") : null;
    const isCustomerPage = document.body.dataset.requiredRole === "CUSTOMER";

    if (currentSessionLabel) {
        currentSessionLabel.textContent = session
            ? `Signed in as ${session.username} (${formatRole(session.role)})`
            : "Not signed in";
    }

    if (logoutButton) {
        logoutButton.classList.toggle("hidden", !session);
    }

    if (authCard) {
        if (session) {
            authCard.classList.add("authenticated");
            authCard.innerHTML = `
                <h2>Session</h2>
                <p class="auth-summary">
                    Signed in as <strong>${escapeHtml(session.username)}</strong><br>
                    Role: <strong>${formatRole(session.role)}</strong>
                </p>
            `;
        } else {
            authCard.classList.remove("authenticated");
        }
    }
}

function persistSession(user) {
    sessionStorage.setItem("foodDeliverySession", JSON.stringify(user));
}

function getSession() {
    const raw = sessionStorage.getItem("foodDeliverySession");
    if (!raw) {
        return null;
    }

    try {
        return JSON.parse(raw);
    } catch (error) {
        sessionStorage.removeItem("foodDeliverySession");
        return null;
    }
}

function logoutUser() {
    sessionStorage.removeItem("foodDeliverySession");
    window.location.href = "index.html";
}

function formatRole(role) {
    return role.replaceAll("_", " ").toLowerCase().replace(/\b\w/g, letter => letter.toUpperCase());
}

function inferHomePageRole(username, password) {
    if (username === "admin" && password === "admin123") {
        return "ADMIN";
    }
    if (username === "restaurant1" && password === "restaurant123") {
        return "RESTAURANT";
    }
    if (username === "agent1" && password === "agent123") {
        return "DELIVERY_AGENT";
    }
    return "CUSTOMER";
}

function getPortalPageForRole(role) {
    if (role === "ADMIN") {
        return "admin.html";
    }
    if (role === "RESTAURANT") {
        return "restaurant.html";
    }
    if (role === "DELIVERY_AGENT") {
        return "delivery.html";
    }
    return "customer.html";
}

function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll("\"", "&quot;")
        .replaceAll("'", "&#39;");
}

function renderResponse(path, data, successMessage) {
    if (path === "/api/admin/customers" && Array.isArray(data)) {
        return renderCustomers(data);
    }
    if (path === "/api/orders" && Array.isArray(data)) {
        return renderOrders(data, "All Orders");
    }
    if (path.startsWith("/api/customers/") && path.endsWith("/orders") && Array.isArray(data)) {
        return renderOrders(data, "Customer Order History");
    }
    if (path === "/api/menu" && Array.isArray(data)) {
        return renderMenuItems(data, "All Menu Items");
    }
    if (path.startsWith("/api/menu/restaurant/") && Array.isArray(data)) {
        return renderMenuItems(data, "Restaurant Menu");
    }
    if (path.startsWith("/api/admin/customers/") && path.endsWith("/reviews") && Array.isArray(data)) {
        return renderReviews(data, "Customer Reviews");
    }
    if (path === "/api/reviews/customer/" && Array.isArray(data)) {
        return renderReviews(data, "Customer Reviews");
    }
    if (path.startsWith("/api/delivery/orders") && Array.isArray(data)) {
        return renderOrders(data, "Assigned Orders");
    }
    if (path === "/api/auth/login" && data && data.user) {
        return renderSessionCard(data.user);
    }
    if (path.startsWith("/api/orders/") && data && data.order) {
        return renderTrackedOrder(data);
    }
    if (Array.isArray(data)) {
        return renderArrayGeneric(data, successMessage);
    }
    if (data && typeof data === "object") {
        return renderObjectGeneric(data, successMessage);
    }
    return renderMessageCard(successMessage, typeof data === "string" ? data : "Action completed successfully.");
}

function renderCustomers(customers) {
    if (customers.length === 0) {
        return renderMessageCard("No Customers", "No customer records are available yet.");
    }

    return `
        <div class="result-hero">
            <h3>Customers</h3>
            <p>${customers.length} customer record(s) available.</p>
        </div>
        <div class="result-grid">
            ${customers.map(customer => `
                <article class="result-card">
                    <h3>${escapeHtml(customer.name || "Unnamed Customer")}</h3>
                    <div class="result-meta">
                        <span class="chip">ID ${escapeHtml(customer.id)}</span>
                        <span class="chip neutral">${escapeHtml(customer.phone || "No phone")}</span>
                    </div>
                    <p>${escapeHtml(customer.address || "No address provided")}</p>
                </article>
            `).join("")}
        </div>
    `;
}

function renderOrders(orders, title) {
    if (orders.length === 0) {
        return renderMessageCard(title, "No orders are available for this view yet.");
    }

    return `
        <div class="result-hero">
            <h3>${escapeHtml(title)}</h3>
            <p>${orders.length} order(s) found.</p>
        </div>
        <div class="result-grid">
            ${orders.map(order => `
                <article class="result-card">
                    <h3>${escapeHtml(order.item || "Order")} x ${escapeHtml(order.quantity)}</h3>
                    <div class="result-meta">
                        <span class="chip">Order #${escapeHtml(order.id)}</span>
                        <span class="chip secondary">${escapeHtml(formatRole(order.status || "UNKNOWN"))}</span>
                    </div>
                    <p>Customer ID: ${escapeHtml(order.customerId)} | Restaurant ID: ${escapeHtml(order.restaurantId)}</p>
                    <p>Delivery Agent: ${escapeHtml(order.deliveryAgentId ?? "Unassigned")}</p>
                    <p>Total Amount: Rs. ${escapeHtml(order.totalAmount ?? "0")}</p>
                </article>
            `).join("")}
        </div>
    `;
}

function renderMenuItems(items, title) {
    if (items.length === 0) {
        return renderMessageCard(title, "No menu items are available.");
    }

    return `
        <div class="result-hero">
            <h3>${escapeHtml(title)}</h3>
            <p>${items.length} item(s) available.</p>
        </div>
        <div class="result-grid">
            ${items.map(item => `
                <article class="result-card">
                    <h3>${escapeHtml(item.name || "Menu Item")}</h3>
                    <div class="result-meta">
                        <span class="chip">Item #${escapeHtml(item.id)}</span>
                        <span class="chip secondary">Rs. ${escapeHtml(item.price ?? "0")}</span>
                        <span class="chip neutral">${item.available ? "Available" : "Unavailable"}</span>
                    </div>
                    <p>${escapeHtml(item.description || "No description provided")}</p>
                    <p>Restaurant ID: ${escapeHtml(item.restaurantId)}</p>
                </article>
            `).join("")}
        </div>
    `;
}

function renderReviews(reviews, title) {
    if (reviews.length === 0) {
        return renderMessageCard(title, "No reviews were found for this customer.");
    }

    return `
        <div class="result-hero">
            <h3>${escapeHtml(title)}</h3>
            <p>${reviews.length} review(s) available.</p>
        </div>
        <div class="result-grid">
            ${reviews.map(review => `
                <article class="result-card">
                    <h3>Order #${escapeHtml(review.orderId)}</h3>
                    <div class="result-meta">
                        <span class="chip secondary">${escapeHtml(review.rating)}/5 Rating</span>
                        <span class="chip neutral">Customer ${escapeHtml(review.customerId)}</span>
                    </div>
                    <p>${escapeHtml(review.comment || "No comment provided")}</p>
                </article>
            `).join("")}
        </div>
    `;
}

function renderSessionCard(user) {
    return `
        <div class="result-hero">
            <h3>Login Successful</h3>
            <p>You are signed in and ready to continue.</p>
            <div class="result-meta">
                <span class="chip">${escapeHtml(user.username)}</span>
                <span class="chip secondary">${escapeHtml(formatRole(user.role))}</span>
                <span class="chip neutral">Linked ID ${escapeHtml(user.linkedEntityId)}</span>
            </div>
        </div>
    `;
}

function renderTrackedOrder(data) {
    const order = data.order;
    const payment = data.payment;

    return `
        <div class="result-hero">
            <h3>Tracked Order #${escapeHtml(order.id)}</h3>
            <p>${escapeHtml(order.item)} x ${escapeHtml(order.quantity)}</p>
            <div class="result-meta">
                <span class="chip secondary">${escapeHtml(formatRole(order.status))}</span>
                <span class="chip neutral">Total Rs. ${escapeHtml(order.totalAmount ?? "0")}</span>
            </div>
        </div>
        ${payment ? `
            <article class="result-card">
                <h3>Payment</h3>
                <p>Status: <strong>${escapeHtml(formatRole(payment.paymentStatus))}</strong></p>
                <p>Method: ${escapeHtml(formatRole(payment.paymentType))}</p>
                <p>Reference: ${escapeHtml(payment.referenceId || "-")}</p>
            </article>
        ` : renderMessageCard("Payment", "No payment details are attached to this order yet.")}
    `;
}

function renderArrayGeneric(items, title) {
    return `
        <div class="result-hero">
            <h3>${escapeHtml(title)}</h3>
            <p>${items.length} item(s) returned.</p>
        </div>
        <div class="result-table">
            <table>
                <thead>
                    <tr>${Object.keys(items[0] || {}).map(key => `<th>${escapeHtml(key)}</th>`).join("")}</tr>
                </thead>
                <tbody>
                    ${items.map(item => `
                        <tr>${Object.values(item).map(value => `<td>${escapeHtml(formatValue(value))}</td>`).join("")}</tr>
                    `).join("")}
                </tbody>
            </table>
        </div>
    `;
}

function renderObjectGeneric(data, title) {
    return `
        <div class="result-hero">
            <h3>${escapeHtml(title)}</h3>
            <p class="result-highlight">${escapeHtml(data.name || data.username || data.id || "Completed")}</p>
        </div>
        <div class="result-table">
            <table>
                <tbody>
                    ${Object.entries(data).map(([key, value]) => `
                        <tr>
                            <th>${escapeHtml(key)}</th>
                            <td>${escapeHtml(formatValue(value))}</td>
                        </tr>
                    `).join("")}
                </tbody>
            </table>
        </div>
    `;
}

function renderMessageCard(title, message) {
    return `
        <article class="result-message">
            <h3>${escapeHtml(title)}</h3>
            <p>${escapeHtml(message)}</p>
        </article>
    `;
}

function renderError(message) {
    return `
        <article class="result-message">
            <h3>Something went wrong</h3>
            <p>${escapeHtml(message)}</p>
        </article>
    `;
}

function formatValue(value) {
    if (value === null || value === undefined) {
        return "-";
    }
    if (typeof value === "object") {
        return Array.isArray(value) ? `${value.length} item(s)` : "Details available";
    }
    return value;
}

function enforceNumberInputBounds() {
    const numericInputs = document.querySelectorAll('input[type="number"]');
    numericInputs.forEach(input => {
        input.addEventListener("input", () => {
            if (!input.value) {
                return;
            }

            const min = input.min ? Number(input.min) : null;
            const numericValue = Number(input.value);
            if (min !== null && !Number.isNaN(numericValue) && numericValue < min) {
                input.value = String(min);
            }
        });
    });
}
