// Cart is kept client-side (localStorage) until checkout, when it's sent
// to the backend which validates stock and creates the Order/OrderItem rows.

function getCart() {
    const raw = localStorage.getItem("cart");
    return raw ? JSON.parse(raw) : []; // [{ productId, name, price, imageUrl, quantity }]
}

function saveCart(cart) {
    localStorage.setItem("cart", JSON.stringify(cart));
    updateCartBadge();
}

function addToCart(product, quantity = 1) {
    const cart = getCart();
    const existing = cart.find(item => item.productId === product.id);
    if (existing) {
        existing.quantity += quantity;
    } else {
        cart.push({
            productId: product.id,
            name: product.name,
            price: product.price,
            imageUrl: product.imageUrl,
            quantity
        });
    }
    saveCart(cart);
}

function removeFromCart(productId) {
    saveCart(getCart().filter(item => item.productId !== productId));
}

function setQuantity(productId, quantity) {
    const cart = getCart();
    const item = cart.find(i => i.productId === productId);
    if (item) {
        item.quantity = Math.max(1, quantity);
        saveCart(cart);
    }
}

function clearCart() { saveCart([]); }

function cartTotal() {
    return getCart().reduce((sum, item) => sum + item.price * item.quantity, 0);
}

function updateCartBadge() {
    const badge = document.getElementById("cart-count");
    if (!badge) return;
    const count = getCart().reduce((sum, item) => sum + item.quantity, 0);
    badge.textContent = count;
}

document.addEventListener("DOMContentLoaded", updateCartBadge);
