let products = [];
const cart = [];
const currency = new Intl.NumberFormat("en-PH", {
    style: "currency",
    currency: "PHP"
});

const productsEl = document.getElementById("products");
const cartEl = document.getElementById("cart");
const totalEl = document.getElementById("cartTotal");
const statTotalEl = document.getElementById("statCartTotal");
const heroTotalEl = document.getElementById("heroTotal");
const productCountEl = document.getElementById("productCount");
const cartItemCountEl = document.getElementById("cartItemCount");
const messageEl = document.getElementById("message");
const checkoutButton = document.getElementById("checkoutButton");
const productForm = document.getElementById("productForm");
const searchProducts = document.getElementById("searchProducts");

productForm.addEventListener("submit", addProduct);
document.getElementById("refreshProducts").addEventListener("click", loadProducts);
document.getElementById("showProductForm").addEventListener("click", toggleProductForm);
document.getElementById("clearCart").addEventListener("click", clearCart);
searchProducts.addEventListener("input", renderProducts);
checkoutButton.addEventListener("click", checkout);

async function loadProducts() {
    productsEl.innerHTML = "<p class=\"empty\">Loading products...</p>";
    const response = await fetch("/api/products");
    products = await response.json();
    productCountEl.textContent = products.length;
    renderProducts();
}

function renderProducts() {
    const query = searchProducts.value.trim().toLowerCase();
    const visibleProducts = products.filter((product) => product.name.toLowerCase().includes(query));

    productsEl.innerHTML = "";
    if (visibleProducts.length === 0) {
        productsEl.innerHTML = "<p class=\"empty\">No matching products.</p>";
        return;
    }

    visibleProducts.forEach((product) => {
        const row = document.createElement("div");
        row.className = "item-row";

        const details = document.createElement("div");
        details.innerHTML = `
            <p class="item-name"></p>
            <p class="item-meta">${currency.format(product.price)}</p>
            <span class="stock-pill">Stock: ${product.stock}</span>
        `;
        details.querySelector(".item-name").textContent = product.name;

        const button = document.createElement("button");
        button.type = "button";
        button.textContent = product.stock <= 0 ? "Sold Out" : "Add";
        button.disabled = product.stock <= 0;
        button.addEventListener("click", () => addToCart(product));

        row.append(details, button);
        productsEl.appendChild(row);
    });
}

async function addProduct(event) {
    event.preventDefault();
    messageEl.textContent = "";

    const formData = new FormData(productForm);
    const response = await fetch("/api/products", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            name: formData.get("name"),
            price: Number(formData.get("price")),
            stock: Number(formData.get("stock"))
        })
    });

    if (!response.ok) {
        messageEl.textContent = "Unable to save product.";
        return;
    }

    productForm.reset();
    document.getElementById("stock").value = 100;
    productForm.hidden = true;
    await loadProducts();
}

function toggleProductForm() {
    productForm.hidden = !productForm.hidden;
    if (!productForm.hidden) {
        document.getElementById("name").focus();
    }
}

function addToCart(product) {
    const existing = cart.find((item) => item.productId === product.id);
    const nextQuantity = existing ? existing.quantity + 1 : 1;
    if (nextQuantity > product.stock) {
        messageEl.textContent = `${product.name} only has ${product.stock} in stock.`;
        return;
    }

    if (existing) {
        existing.quantity = nextQuantity;
    } else {
        cart.push({
            productId: product.id,
            name: product.name,
            price: Number(product.price),
            stock: product.stock,
            quantity: 1
        });
    }
    messageEl.textContent = "";
    renderCart();
}

function renderCart() {
    cartEl.innerHTML = "";

    if (cart.length === 0) {
        cartEl.innerHTML = "<p class=\"empty\">Cart is empty.</p>";
    }

    let total = 0;
    let itemCount = 0;
    cart.forEach((item, index) => {
        const subtotal = item.price * item.quantity;
        total += subtotal;
        itemCount += item.quantity;

        const row = document.createElement("div");
        row.className = "item-row";

        const details = document.createElement("div");
        details.innerHTML = `
            <p class="item-name"></p>
            <p class="item-meta">${currency.format(item.price)} each | ${currency.format(subtotal)}</p>
        `;
        details.querySelector(".item-name").textContent = item.name;

        const actions = document.createElement("div");
        actions.className = "qty-controls";

        const minus = document.createElement("button");
        minus.type = "button";
        minus.textContent = "-";
        minus.addEventListener("click", () => changeQuantity(index, -1));

        const count = document.createElement("span");
        count.textContent = item.quantity;

        const plus = document.createElement("button");
        plus.type = "button";
        plus.textContent = "+";
        plus.addEventListener("click", () => changeQuantity(index, 1));

        const remove = document.createElement("button");
        remove.type = "button";
        remove.className = "remove-button";
        remove.textContent = "Remove";
        remove.addEventListener("click", () => removeItem(index));

        actions.append(minus, count, plus, remove);
        row.append(details, actions);
        cartEl.appendChild(row);
    });

    updateTotals(total, itemCount);
    checkoutButton.disabled = cart.length === 0;
}

function updateTotals(total, itemCount) {
    totalEl.textContent = currency.format(total);
    statTotalEl.textContent = currency.format(total);
    heroTotalEl.textContent = currency.format(total);
    cartItemCountEl.textContent = itemCount;
}

function changeQuantity(index, delta) {
    const item = cart[index];
    if (!item) {
        return;
    }

    const nextQuantity = item.quantity + delta;
    if (nextQuantity <= 0) {
        removeItem(index);
        return;
    }

    if (nextQuantity > item.stock) {
        messageEl.textContent = `${item.name} only has ${item.stock} in stock.`;
        return;
    }

    item.quantity = nextQuantity;
    messageEl.textContent = "";
    renderCart();
}

function removeItem(index) {
    cart.splice(index, 1);
    renderCart();
}

function clearCart() {
    cart.splice(0, cart.length);
    messageEl.textContent = "";
    renderCart();
}

async function checkout() {
    messageEl.textContent = "";
    checkoutButton.disabled = true;

    try {
        const response = await fetch("/api/orders", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(cart.map(({ productId, quantity }) => ({ productId, quantity })))
        });

        if (!response.ok) {
            throw new Error("Checkout failed. Please review stock and cart quantities.");
        }

        const order = await response.json();
        clearCart();
        await loadProducts();
        messageEl.textContent = `Order completed. ID: ${order.id}`;
    } catch (error) {
        messageEl.textContent = error.message;
        checkoutButton.disabled = false;
    }
}

renderCart();
loadProducts();
