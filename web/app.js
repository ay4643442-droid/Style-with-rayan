(() => {
  const CATEGORIES = ["Outerwear", "Tailoring", "Dresses", "Knitwear", "Accessories"];
  const STANDARD_SIZES = ["XS", "S", "M", "L", "XL", "XXL", "One Size"];
  const PRESET_COLORS = [
    { name: "Obsidian Black", hex: "#121212" },
    { name: "Ivory", hex: "#F6F2EA" },
    { name: "Soft Beige", hex: "#E5D7C3" },
    { name: "Warm Camel", hex: "#C2A382" },
    { name: "Champagne", hex: "#D9C7AE" },
    { name: "Espresso", hex: "#42362E" },
    { name: "Charcoal", hex: "#3E3F42" },
    { name: "Olive Taupe", hex: "#6B6A58" },
    { name: "Burgundy", hex: "#6E262A" },
  ];

  const SEED_PRODUCTS = [
    {
      id: 1,
      name: "Cashmere Trench Coat",
      description:
        "Double-breasted structured cashmere-wool trench in warm sand with horn buttons, storm lapel, and tailored waist belt. Crafted for effortless layering.",
      price: 680,
      category: "Outerwear",
      images: ["assets/trench.jpg", "assets/hero_atelier.jpg"],
      colors: ["Soft Beige", "Warm Camel", "Obsidian Black"],
      sizes: ["XS", "S", "M", "L"],
      isAvailable: true,
      updatedAt: Date.now() - 4000,
    },
    {
      id: 2,
      name: "Atelier Satin-Lapel Blazer",
      description:
        "Sharp architectural silhouette cut from virgin Italian wool with matte duchesse satin peak lapels and covered buttons.",
      price: 520,
      category: "Tailoring",
      images: ["assets/blazer.jpg"],
      colors: ["Obsidian Black", "Charcoal"],
      sizes: ["XS", "S", "M", "L", "XL"],
      isAvailable: true,
      updatedAt: Date.now() - 3000,
    },
    {
      id: 3,
      name: "Champagne Bias Silk Midi Dress",
      description:
        "Fluid bias-cut 100% mulberry silk evening dress with softly draped cowl neckline and delicate adjustable straps.",
      price: 440,
      category: "Dresses",
      images: ["assets/silk_dress.jpg"],
      colors: ["Ivory", "Champagne", "Obsidian Black"],
      sizes: ["XS", "S", "M", "L"],
      isAvailable: true,
      updatedAt: Date.now() - 2000,
    },
    {
      id: 4,
      name: "Architectural Wool Overcoat",
      description:
        "Relaxed drop-shoulder atelier coat woven in brushed merino blend. Styled for elevated monochrome and neutral wardrobes.",
      price: 590,
      category: "Outerwear",
      images: ["assets/hero_atelier.jpg", "assets/trench.jpg"],
      colors: ["Soft Beige", "Obsidian Black", "Espresso"],
      sizes: ["S", "M", "L", "XL"],
      isAvailable: true,
      updatedAt: Date.now() - 1000,
    },
  ];

  const DB_NAME = "style_with_rayan_db";
  const DB_VERSION = 1;
  let dbPromise = null;

  function openDb() {
    if (dbPromise) return dbPromise;
    dbPromise = new Promise((resolve, reject) => {
      const req = indexedDB.open(DB_NAME, DB_VERSION);
      req.onupgradeneeded = () => {
        const db = req.result;
        if (!db.objectStoreNames.contains("kv")) {
          db.createObjectStore("kv");
        }
      };
      req.onsuccess = () => resolve(req.result);
      req.onerror = () => reject(req.error);
    });
    return dbPromise;
  }

  async function dbGet(key) {
    try {
      const db = await openDb();
      return await new Promise((resolve, reject) => {
        const tx = db.transaction("kv", "readonly");
        const req = tx.objectStore("kv").get(key);
        req.onsuccess = () => resolve(req.result);
        req.onerror = () => reject(req.error);
      });
    } catch {
      const raw = localStorage.getItem(`swr_${key}`);
      return raw ? JSON.parse(raw) : undefined;
    }
  }

  async function dbSet(key, val) {
    try {
      const db = await openDb();
      await new Promise((resolve, reject) => {
        const tx = db.transaction("kv", "readwrite");
        tx.objectStore("kv").put(val, key);
        tx.oncomplete = () => resolve();
        tx.onerror = () => reject(tx.error);
      });
    } catch {
      localStorage.setItem(`swr_${key}`, JSON.stringify(val));
    }
  }

  const state = {
    tab: "store",
    products: [],
    cart: [],
    orders: [],
    searchQuery: "",
    selectedCategory: "All",
    onlyAvailable: false,
    adminSearch: "",
    detailProductId: null,
    detailImageIdx: 0,
    detailColor: "",
    detailSize: "",
    editingId: null,
    editorImages: [],
    editorColors: [],
    editorSizes: [],
  };

  function formatPrice(val) {
    return new Intl.NumberFormat("en-US", {
      style: "currency",
      currency: "USD",
      minimumFractionDigits: val % 1 === 0 ? 0 : 2,
    }).format(val);
  }

  function colorHex(name) {
    const found = PRESET_COLORS.find((c) => c.name.toLowerCase() === name.toLowerCase());
    if (found) return found.hex;
    const lower = name.toLowerCase();
    if (lower.includes("black")) return "#141414";
    if (lower.includes("white") || lower.includes("ivory")) return "#F5F1E9";
    if (lower.includes("beige") || lower.includes("sand")) return "#E2D3BE";
    if (lower.includes("camel") || lower.includes("gold")) return "#C4A17A";
    if (lower.includes("brown") || lower.includes("espresso")) return "#4A3B31";
    return "#B59F84";
  }

  function escapeHtml(str) {
    return String(str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;");
  }

  function showToast(msg) {
    const el = document.getElementById("toast");
    el.textContent = msg;
    el.hidden = false;
    clearTimeout(showToast._timer);
    showToast._timer = setTimeout(() => {
      el.hidden = true;
    }, 2800);
  }

  function compressImageFile(file) {
    return new Promise((resolve) => {
      const reader = new FileReader();
      reader.onload = () => {
        const img = new Image();
        img.onload = () => {
          const maxDim = 1100;
          let { width, height } = img;
          if (width > maxDim || height > maxDim) {
            if (width >= height) {
              height = Math.round((height * maxDim) / width);
              width = maxDim;
            } else {
              width = Math.round((width * maxDim) / height);
              height = maxDim;
            }
          }
          const canvas = document.createElement("canvas");
          canvas.width = width;
          canvas.height = height;
          const ctx = canvas.getContext("2d");
          ctx.drawImage(img, 0, 0, width, height);
          resolve(canvas.toDataURL("image/jpeg", 0.85));
        };
        img.onerror = () => resolve(reader.result);
        img.src = reader.result;
      };
      reader.readAsDataURL(file);
    });
  }

  async function saveState() {
    await dbSet("products", state.products);
    await dbSet("cart", state.cart);
    await dbSet("orders", state.orders);
  }

  async function init() {
    const seeded = await dbGet("seeded_v1");
    if (!seeded) {
      state.products = SEED_PRODUCTS;
      await dbSet("products", state.products);
      await dbSet("seeded_v1", true);
    } else {
      state.products = (await dbGet("products")) || [];
    }
    state.cart = (await dbGet("cart")) || [];
    state.orders = (await dbGet("orders")) || [];

    const catSelect = document.getElementById("editor-category");
    catSelect.innerHTML = CATEGORIES.map((c) => `<option value="${c}">${c}</option>`).join("");

    document.getElementById("store-search").addEventListener("input", (e) => {
      state.searchQuery = e.target.value;
      renderStore();
    });

    document.getElementById("admin-search").addEventListener("input", (e) => {
      state.adminSearch = e.target.value;
      renderAdmin();
    });

    document.getElementById("editor-photo-input").addEventListener("change", async (e) => {
      const files = Array.from(e.target.files || []);
      if (!files.length) return;
      for (const file of files) {
        const dataUrl = await compressImageFile(file);
        state.editorImages.push(dataUrl);
      }
      e.target.value = "";
      renderEditorPhotos();
    });

    document.getElementById("editor-available").addEventListener("change", (e) => {
      updateAvailLabel(e.target.checked);
    });

    document.getElementById("product-editor-form").addEventListener("submit", async (e) => {
      e.preventDefault();
      const name = document.getElementById("editor-name").value.trim();
      const price = parseFloat(document.getElementById("editor-price").value);
      const description = document.getElementById("editor-description").value.trim();
      const category = document.getElementById("editor-category").value;
      const isAvailable = document.getElementById("editor-available").checked;

      if (!name || isNaN(price) || price <= 0) {
        showToast("Please enter a valid product name and price.");
        return;
      }

      const colors = state.editorColors.length ? [...state.editorColors] : ["Obsidian Black"];
      const sizes = state.editorSizes.length ? [...state.editorSizes] : ["One Size"];
      const images = [...state.editorImages];

      if (state.editingId) {
        state.products = state.products.map((p) =>
          p.id === state.editingId
            ? { ...p, name, price, description, category, isAvailable, colors, sizes, images, updatedAt: Date.now() }
            : p
        );
        if (!isAvailable) {
          state.cart = state.cart.filter((c) => c.productId !== state.editingId);
        }
        showToast(`Updated "${name}" in STYLE WITH RAYAN`);
      } else {
        const nextId = state.products.reduce((max, p) => Math.max(max, p.id), 0) + 1;
        state.products.unshift({
          id: nextId,
          name,
          price,
          description,
          category,
          isAvailable,
          colors,
          sizes,
          images,
          updatedAt: Date.now(),
        });
        showToast(`Published "${name}" to STYLE WITH RAYAN`);
      }

      await saveState();
      closeEditor();
      renderAll();
    });

    document.getElementById("checkout-form").addEventListener("submit", async (e) => {
      e.preventDefault();
      const customerName = document.getElementById("checkout-name").value.trim();
      const deliveryAddress = document.getElementById("checkout-address").value.trim();
      if (!customerName || !deliveryAddress) return;

      const enriched = getEnrichedCart();
      if (!enriched.length) return;

      const total = enriched.reduce((sum, item) => sum + item.product.price * item.quantity, 0);
      const summary = enriched
        .map((i) => `${i.quantity}x ${i.product.name} (${i.selectedColor}, ${i.selectedSize})`)
        .join(" • ");

      const order = {
        orderNumber: `SWR-${Math.floor(1000 + Math.random() * 9000)}`,
        customerName,
        deliveryAddress,
        itemsSummary: summary,
        totalAmount: total,
        createdAt: Date.now(),
      };

      state.orders.unshift(order);
      state.cart = [];
      await saveState();
      closeCheckout();
      renderAll();
      showToast(`Order ${order.orderNumber} confirmed!`);
    });

    renderAll();
  }

  function updateAvailLabel(checked) {
    document.getElementById("editor-avail-title").textContent = checked
      ? "Status: Available in Store"
      : "Status: Marked Sold Out";
    document.getElementById("editor-avail-sub").textContent = checked
      ? "Customers can view and add this piece to their bag"
      : "Displayed as Sold Out in the public store";
  }

  function getEnrichedCart() {
    return state.cart
      .map((item) => {
        const product = state.products.find((p) => p.id === item.productId && p.isAvailable);
        return product ? { ...item, product } : null;
      })
      .filter(Boolean);
  }

  function switchTab(tab) {
    state.tab = tab;
    document.querySelectorAll(".view-section").forEach((el) => el.classList.remove("active"));
    document.getElementById(`view-${tab}`).classList.add("active");

    document.querySelectorAll("[data-tab]").forEach((btn) => {
      btn.classList.toggle("active", btn.dataset.tab === tab);
    });

    document.getElementById("header-subtitle").textContent =
      tab === "admin"
        ? "Atelier Owner Studio • Your Style. Your Choice."
        : "Your Style. Your Choice.";

    window.scrollTo({ top: 0, behavior: "smooth" });
    renderAll();
  }

  function renderAll() {
    updateCartBadges();
    renderStore();
    renderBag();
    renderAdmin();
  }

  function updateCartBadges() {
    const count = getEnrichedCart().reduce((sum, i) => sum + i.quantity, 0);
    document.getElementById("desktop-bag-count").textContent = count;
    const hBadge = document.getElementById("header-bag-count");
    const mBadge = document.getElementById("mobile-bag-count");
    hBadge.textContent = count;
    mBadge.textContent = count;
    hBadge.hidden = count === 0;
    mBadge.hidden = count === 0;
  }

  function renderStore() {
    const chipsEl = document.getElementById("store-filter-chips");
    const cats = ["All", ...CATEGORIES];
    chipsEl.innerHTML =
      `<button class="chip ${state.onlyAvailable ? "selected" : ""}" onclick="window.swrApp.toggleOnlyAvailable()">In Stock Only</button>` +
      cats
        .map(
          (cat) =>
            `<button class="chip ${state.selectedCategory === cat ? "soft-selected" : ""}" onclick="window.swrApp.selectCategory('${cat}')">${cat}</button>`
        )
        .join("");

    const q = state.searchQuery.trim().toLowerCase();
    const filtered = state.products.filter((p) => {
      const matchCat = state.selectedCategory === "All" || p.category === state.selectedCategory;
      const matchAvail = !state.onlyAvailable || p.isAvailable;
      const matchQuery =
        !q ||
        p.name.toLowerCase().includes(q) ||
        p.description.toLowerCase().includes(q) ||
        p.category.toLowerCase().includes(q) ||
        p.colors.some((c) => c.toLowerCase().includes(q));
      return matchCat && matchAvail && matchQuery;
    });

    document.getElementById("store-category-title").textContent =
      state.selectedCategory === "All" ? "CURATED COLLECTION" : state.selectedCategory.toUpperCase();
    document.getElementById("store-piece-count").textContent = `${filtered.length} pieces`;

    const grid = document.getElementById("store-product-grid");
    if (!filtered.length) {
      grid.innerHTML = `<div class="empty-card" style="grid-column: 1 / -1;">
        <h3>No Pieces Match</h3>
        <p>Adjust your search or filter, or add new creations from the Admin dashboard.</p>
      </div>`;
      return;
    }

    grid.innerHTML = filtered
      .map((p) => {
        const cover = p.images[0] || "assets/monogram.jpg";
        const swatches = p.colors
          .slice(0, 3)
          .map((c) => `<span class="swatch-dot" style="background:${colorHex(c)}" title="${escapeHtml(c)}"></span>`)
          .join("");
        return `<article class="product-card" onclick="window.swrApp.openDetail(${p.id})">
          <div class="product-media">
            <img src="${escapeHtml(cover)}" alt="${escapeHtml(p.name)}" />
            <span class="avail-badge ${p.isAvailable ? "in-stock" : "sold-out"}">
              ${p.isAvailable ? "Available" : "Sold Out"}
            </span>
            ${p.images.length > 1 ? `<span class="photo-count-badge">1/${p.images.length}</span>` : ""}
          </div>
          <div class="product-info">
            <span class="product-cat">${escapeHtml(p.category)}</span>
            <h3 class="product-name">${escapeHtml(p.name)}</h3>
            <div class="product-bottom">
              <span class="product-price">${formatPrice(p.price)}</span>
              <div class="swatch-row">${swatches}</div>
            </div>
          </div>
        </article>`;
      })
      .join("");
  }

  function openDetail(id) {
    const product = state.products.find((p) => p.id === id);
    if (!product) return;
    state.detailProductId = id;
    state.detailImageIdx = 0;
    state.detailColor = product.colors[0] || "Obsidian Black";
    state.detailSize = product.sizes[0] || "One Size";
    renderDetail();
    document.getElementById("detail-modal").hidden = false;
  }

  function renderDetail() {
    const product = state.products.find((p) => p.id === state.detailProductId);
    if (!product) return;
    const imgs = product.images.length ? product.images : ["assets/monogram.jpg"];
    const currentImg = imgs[state.detailImageIdx % imgs.length];

    document.getElementById("detail-body").innerHTML = `
      <div class="detail-gallery">
        <img src="${escapeHtml(currentImg)}" alt="${escapeHtml(product.name)}" />
        <span class="avail-badge ${product.isAvailable ? "in-stock" : "sold-out"}">
          ${product.isAvailable ? "Available" : "Sold Out"}
        </span>
        ${
          imgs.length > 1
            ? `<button class="gallery-nav gallery-prev" onclick="window.swrApp.stepDetailImage(-1)" aria-label="Previous photo">&lsaquo;</button>
               <button class="gallery-nav gallery-next" onclick="window.swrApp.stepDetailImage(1)" aria-label="Next photo">&rsaquo;</button>`
            : ""
        }
      </div>
      <div class="detail-content">
        <div>
          <span class="brand-micro">STYLE WITH RAYAN &bull; ${escapeHtml(product.category)}</span>
          <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:12px;margin-top:4px;">
            <h2 id="detail-title" class="page-title">${escapeHtml(product.name)}</h2>
            <span class="page-title" style="font-size:1.35rem;">${formatPrice(product.price)}</span>
          </div>
        </div>
        <p style="color:var(--muted);">${escapeHtml(product.description || "Curated luxury garment from STYLE WITH RAYAN.")}</p>

        <div>
          <div class="field-label" style="margin-bottom:8px;">Select Color: ${escapeHtml(state.detailColor)}</div>
          <div class="chip-wrap">
            ${product.colors
              .map(
                (c) => `<button type="button" class="chip ${state.detailColor === c ? "soft-selected" : ""}" onclick="window.swrApp.pickDetailColor('${escapeHtml(c)}')">
                  <span class="swatch-dot" style="background:${colorHex(c)}"></span>
                  ${escapeHtml(c)}
                </button>`
              )
              .join("")}
          </div>
        </div>

        <div>
          <div class="field-label" style="margin-bottom:8px;">Select Size: ${escapeHtml(state.detailSize)}</div>
          <div class="chip-wrap">
            ${product.sizes
              .map(
                (s) => `<button type="button" class="chip ${state.detailSize === s ? "selected" : ""}" onclick="window.swrApp.pickDetailSize('${escapeHtml(s)}')">${escapeHtml(s)}</button>`
              )
              .join("")}
          </div>
        </div>

        <button class="btn-primary full-width" ${!product.isAvailable ? "disabled" : ""} onclick="window.swrApp.addDetailToBag()">
          ${product.isAvailable ? `Add to Bag &bull; ${formatPrice(product.price)}` : "SOLD OUT"}
        </button>
      </div>
    `;
  }

  function renderBag() {
    const items = getEnrichedCart();
    const totalUnits = items.reduce((s, i) => s + i.quantity, 0);
    const subtotal = items.reduce((s, i) => s + i.product.price * i.quantity, 0);

    document.getElementById("bag-reserved-count").textContent = `${totalUnits} item${totalUnits === 1 ? "" : "s"} reserved`;

    const bagContent = document.getElementById("bag-content");
    if (!items.length) {
      bagContent.innerHTML = `<div class="empty-card">
        <h3>Your Bag Is Empty</h3>
        <p>Discover curated pieces from STYLE WITH RAYAN to begin your selection.</p>
        <button class="btn-primary" onclick="window.swrApp.switchTab('store')">Browse Boutique</button>
      </div>`;
    } else {
      bagContent.innerHTML = `
        <div class="bag-list">
          ${items
            .map(
              (item) => `<div class="bag-card">
                <img class="bag-thumb" src="${escapeHtml(item.product.images[0] || "assets/monogram.jpg")}" alt="${escapeHtml(item.product.name)}" />
                <div class="bag-card-body">
                  <div class="bag-card-top">
                    <div>
                      <h3 class="product-name">${escapeHtml(item.product.name)}</h3>
                      <p class="page-subtitle">${escapeHtml(item.selectedColor)} &bull; Size ${escapeHtml(item.selectedSize)}</p>
                    </div>
                    <button class="btn-outline" style="min-height:36px;padding:0 10px;" onclick="window.swrApp.removeCartKey('${escapeHtml(item.key)}')" aria-label="Remove item">&times;</button>
                  </div>
                  <div class="bag-card-controls">
                    <div class="qty-stepper">
                      <button onclick="window.swrApp.updateCartQty('${escapeHtml(item.key)}', ${item.quantity - 1})" aria-label="Decrease quantity">&minus;</button>
                      <span>${item.quantity}</span>
                      <button onclick="window.swrApp.updateCartQty('${escapeHtml(item.key)}', ${item.quantity + 1})" aria-label="Increase quantity">+</button>
                    </div>
                    <strong>${formatPrice(item.product.price * item.quantity)}</strong>
                  </div>
                </div>
              </div>`
            )
            .join("")}
        </div>
        <div class="summary-card">
          <div class="summary-row"><span>Subtotal</span><strong>${formatPrice(subtotal)}</strong></div>
          <div class="summary-row"><span>Atelier Delivery</span><span class="text-emerald"><strong>Complimentary</strong></span></div>
          <div class="summary-divider"></div>
          <div class="summary-row"><strong>Total</strong><strong style="font-size:1.25rem;">${formatPrice(subtotal)}</strong></div>
          <button class="btn-primary full-width" onclick="window.swrApp.openCheckout(${subtotal})">Complete Order</button>
        </div>
      `;
    }

    const ordersSec = document.getElementById("orders-history-section");
    const ordersList = document.getElementById("orders-history-list");
    if (state.orders.length) {
      ordersSec.hidden = false;
      ordersList.innerHTML = state.orders
        .map(
          (o) => `<div class="order-card">
            <div class="summary-row">
              <strong>${escapeHtml(o.orderNumber)}</strong>
              <strong>${formatPrice(o.totalAmount)}</strong>
            </div>
            <p class="page-subtitle">${escapeHtml(o.customerName)} &bull; ${new Date(o.createdAt).toLocaleString()}</p>
            <p style="font-size:0.86rem;margin-top:4px;">${escapeHtml(o.itemsSummary)}</p>
          </div>`
        )
        .join("");
    } else {
      ordersSec.hidden = true;
    }
  }

  function renderAdmin() {
    const all = state.products;
    document.getElementById("metric-total").textContent = all.length;
    document.getElementById("metric-available").textContent = all.filter((p) => p.isAvailable).length;
    document.getElementById("metric-soldout").textContent = all.filter((p) => !p.isAvailable).length;

    const q = state.adminSearch.trim().toLowerCase();
    const list = all.filter(
      (p) => !q || p.name.toLowerCase().includes(q) || p.category.toLowerCase().includes(q)
    );

    const container = document.getElementById("admin-product-list");
    if (!list.length) {
      container.innerHTML = `<div class="empty-card">
        <h3>No Garments Yet</h3>
        <p>Tap + Add Product to publish new pieces directly to STYLE WITH RAYAN.</p>
      </div>`;
      return;
    }

    container.innerHTML = list
      .map(
        (p) => `<div class="admin-card">
          <div class="admin-card-top">
            <img class="admin-thumb" src="${escapeHtml(p.images[0] || "assets/monogram.jpg")}" alt="${escapeHtml(p.name)}" />
            <div style="flex:1;min-width:0;">
              <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
                <span class="product-cat">${escapeHtml(p.category)}</span>
                <span class="avail-badge ${p.isAvailable ? "in-stock" : "sold-out"}" style="position:static;">
                  ${p.isAvailable ? "Available" : "Sold Out"}
                </span>
              </div>
              <h3 class="product-name" style="margin:4px 0;">${escapeHtml(p.name)}</h3>
              <p class="product-price">${formatPrice(p.price)}</p>
              <p class="page-subtitle">${p.images.length} photo(s) &bull; ${escapeHtml(p.sizes.join("/"))}</p>
            </div>
          </div>
          <div class="admin-card-actions">
            <label class="avail-inline">
              <span class="switch">
                <input type="checkbox" ${p.isAvailable ? "checked" : ""} onchange="window.swrApp.toggleAvailability(${p.id})" />
                <span class="slider"></span>
              </span>
              <span>${p.isAvailable ? "Available" : "Sold Out"}</span>
            </label>
            <div style="display:flex;gap:8px;">
              <button class="btn-outline" onclick="window.swrApp.openEditor(${p.id})">Edit</button>
              <button class="btn-outline btn-danger" onclick="window.swrApp.deleteProduct(${p.id})">Delete</button>
            </div>
          </div>
        </div>`
      )
      .join("");
  }

  function openEditor(id = null) {
    const existing = id ? state.products.find((p) => p.id === id) : null;
    state.editingId = existing ? existing.id : null;
    state.editorImages = existing ? [...existing.images] : [];
    state.editorColors = existing ? [...existing.colors] : ["Obsidian Black", "Soft Beige"];
    state.editorSizes = existing ? [...existing.sizes] : ["S", "M", "L"];

    document.getElementById("editor-heading").textContent = existing ? "Edit Product" : "Add Product";
    document.getElementById("editor-submit-btn").textContent = existing ? "Update Product" : "Save to Store";
    document.getElementById("editor-name").value = existing ? existing.name : "";
    document.getElementById("editor-price").value = existing ? existing.price : "";
    document.getElementById("editor-description").value = existing ? existing.description : "";
    document.getElementById("editor-category").value = existing ? existing.category : CATEGORIES[0];
    document.getElementById("editor-available").checked = existing ? existing.isAvailable : true;
    updateAvailLabel(existing ? existing.isAvailable : true);

    renderEditorPhotos();
    renderEditorColors();
    renderEditorSizes();
    document.getElementById("editor-modal").hidden = false;
  }

  function renderEditorPhotos() {
    document.getElementById("editor-photo-count").textContent = state.editorImages.length;
    const strip = document.getElementById("editor-photo-strip");
    strip.innerHTML = state.editorImages
      .map(
        (src, idx) => `<div class="photo-thumb-item">
          <img src="${escapeHtml(src)}" alt="Product photo ${idx + 1}" />
          <button type="button" class="photo-remove-btn" onclick="window.swrApp.removeEditorPhoto(${idx})" aria-label="Remove photo">&times;</button>
          <button type="button" class="photo-cover-btn ${idx === 0 ? "is-cover" : ""}" onclick="window.swrApp.setCoverPhoto(${idx})">
            ${idx === 0 ? "COVER" : "SET COVER"}
          </button>
        </div>`
      )
      .join("");
  }

  function renderEditorColors() {
    const all = Array.from(new Set([...PRESET_COLORS.map((c) => c.name), ...state.editorColors]));
    document.getElementById("editor-colors-chips").innerHTML = all
      .map((name) => {
        const active = state.editorColors.some((c) => c.toLowerCase() === name.toLowerCase());
        return `<button type="button" class="chip ${active ? "soft-selected" : ""}" onclick="window.swrApp.toggleEditorColor('${escapeHtml(name)}')">
          <span class="swatch-dot" style="background:${colorHex(name)}"></span>
          ${escapeHtml(name)}
        </button>`;
      })
      .join("");
  }

  function renderEditorSizes() {
    const all = Array.from(new Set([...STANDARD_SIZES, ...state.editorSizes]));
    document.getElementById("editor-sizes-chips").innerHTML = all
      .map((size) => {
        const active = state.editorSizes.some((s) => s.toLowerCase() === size.toLowerCase());
        return `<button type="button" class="chip ${active ? "selected" : ""}" onclick="window.swrApp.toggleEditorSize('${escapeHtml(size)}')">${escapeHtml(size)}</button>`;
      })
      .join("");
  }

  function closeEditor() {
    document.getElementById("editor-modal").hidden = true;
  }

  function closeDetail() {
    document.getElementById("detail-modal").hidden = true;
  }

  function openCheckout(subtotal) {
    document.getElementById("checkout-total-label").textContent = `STYLE WITH RAYAN • Total ${formatPrice(subtotal)}`;
    document.getElementById("checkout-modal").hidden = false;
  }

  function closeCheckout() {
    document.getElementById("checkout-modal").hidden = true;
  }

  window.swrApp = {
    switchTab,
    selectCategory: (cat) => {
      state.selectedCategory = cat;
      renderStore();
    },
    toggleOnlyAvailable: () => {
      state.onlyAvailable = !state.onlyAvailable;
      renderStore();
    },
    openDetail,
    closeDetail,
    stepDetailImage: (delta) => {
      const p = state.products.find((item) => item.id === state.detailProductId);
      if (!p || !p.images.length) return;
      state.detailImageIdx = (state.detailImageIdx + delta + p.images.length) % p.images.length;
      renderDetail();
    },
    pickDetailColor: (c) => {
      state.detailColor = c;
      renderDetail();
    },
    pickDetailSize: (s) => {
      state.detailSize = s;
      renderDetail();
    },
    addDetailToBag: async () => {
      const p = state.products.find((item) => item.id === state.detailProductId);
      if (!p || !p.isAvailable) return;
      const key = `${p.id}__${state.detailColor}__${state.detailSize}`;
      const existing = state.cart.find((c) => c.key === key);
      if (existing) existing.quantity += 1;
      else state.cart.push({ key, productId: p.id, selectedColor: state.detailColor, selectedSize: state.detailSize, quantity: 1 });
      await saveState();
      closeDetail();
      renderAll();
      showToast(`Added ${p.name} (${state.detailSize}) to your bag`);
    },
    updateCartQty: async (key, qty) => {
      if (qty <= 0) state.cart = state.cart.filter((c) => c.key !== key);
      else state.cart = state.cart.map((c) => (c.key === key ? { ...c, quantity: qty } : c));
      await saveState();
      renderAll();
    },
    removeCartKey: async (key) => {
      state.cart = state.cart.filter((c) => c.key !== key);
      await saveState();
      renderAll();
    },
    openCheckout,
    closeCheckout,
    openEditor,
    closeEditor,
    removeEditorPhoto: (idx) => {
      state.editorImages.splice(idx, 1);
      renderEditorPhotos();
    },
    setCoverPhoto: (idx) => {
      if (idx <= 0) return;
      const [picked] = state.editorImages.splice(idx, 1);
      state.editorImages.unshift(picked);
      renderEditorPhotos();
    },
    toggleEditorColor: (name) => {
      const exists = state.editorColors.some((c) => c.toLowerCase() === name.toLowerCase());
      state.editorColors = exists
        ? state.editorColors.filter((c) => c.toLowerCase() !== name.toLowerCase())
        : [...state.editorColors, name];
      renderEditorColors();
    },
    addCustomColor: () => {
      const input = document.getElementById("custom-color-input");
      const val = input.value.trim();
      if (val && !state.editorColors.some((c) => c.toLowerCase() === val.toLowerCase())) {
        state.editorColors.push(val);
        input.value = "";
        renderEditorColors();
      }
    },
    toggleEditorSize: (size) => {
      const exists = state.editorSizes.some((s) => s.toLowerCase() === size.toLowerCase());
      state.editorSizes = exists
        ? state.editorSizes.filter((s) => s.toLowerCase() !== size.toLowerCase())
        : [...state.editorSizes, size];
      renderEditorSizes();
    },
    addCustomSize: () => {
      const input = document.getElementById("custom-size-input");
      const val = input.value.trim();
      if (val && !state.editorSizes.some((s) => s.toLowerCase() === val.toLowerCase())) {
        state.editorSizes.push(val);
        input.value = "";
        renderEditorSizes();
      }
    },
    toggleAvailability: async (id) => {
      state.products = state.products.map((p) =>
        p.id === id ? { ...p, isAvailable: !p.isAvailable, updatedAt: Date.now() } : p
      );
      const updated = state.products.find((p) => p.id === id);
      if (updated && !updated.isAvailable) {
        state.cart = state.cart.filter((c) => c.productId !== id);
      }
      await saveState();
      renderAll();
      if (updated) {
        showToast(`"${updated.name}" marked ${updated.isAvailable ? "Available" : "Sold Out"}`);
      }
    },
    deleteProduct: async (id) => {
      const target = state.products.find((p) => p.id === id);
      if (!target) return;
      if (!window.confirm(`Remove "${target.name}" from STYLE WITH RAYAN?`)) return;
      state.products = state.products.filter((p) => p.id !== id);
      state.cart = state.cart.filter((c) => c.productId !== id);
      await saveState();
      renderAll();
      showToast(`Removed "${target.name}" from store`);
    },
  };

  init();
})();
