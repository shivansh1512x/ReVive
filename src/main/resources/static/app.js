const API_BASE = window.REVIVE_API_BASE || "";
const TOKEN_KEY = "revive_access_token";
const USER_KEY = "revive_user";

const state = {
  token: localStorage.getItem(TOKEN_KEY),
  user: JSON.parse(localStorage.getItem(USER_KEY) || "null"),
  filter: "ALL",
  category: "All",
  search: "",
  page: 0,
  size: 12,
  listings: [],
  view: "discover",
  loading: false,
  hasMore: false
};

const $ = (s, root = document) => root.querySelector(s);
const $$ = (s, root = document) => [...root.querySelectorAll(s)];

const escapeHtml = (value = "") =>
  String(value).replace(/[&<>"']/g, c => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;"
  }[c]));

const pretty = value =>
  String(value || "")
    .replaceAll("_", " ")
    .toLowerCase()
    .replace(/\b\w/g, c => c.toUpperCase());

const categoryClass = value => ({
  Furniture: "furniture",
  Electronics: "electronics",
  Books: "books",
  Home: "home"
})[value] || "other";

const categoryEmoji = value => ({
  Furniture: "🪑",
  Electronics: "⌁",
  Books: "▤",
  Home: "⌂"
})[value] || "✳";

const imageUrl = path =>
  path ? (path.startsWith("http") ? path : `${API_BASE}${path}`) : "";

const mapsSearchUrl = item =>
  item.latitude != null && item.longitude != null
    ? `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(`${item.latitude},${item.longitude}`)}`
    : item.approximateLocation
      ? `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(item.approximateLocation)}`
      : "";

const mapsDirectionsUrl = item =>
  item.latitude != null && item.longitude != null
    ? `https://www.google.com/maps/dir/?api=1&destination=${encodeURIComponent(`${item.latitude},${item.longitude}`)}`
    : item.approximateLocation
      ? `https://www.google.com/maps/dir/?api=1&destination=${encodeURIComponent(item.approximateLocation)}`
      : "";

/* ==============================
   API
================================ */

async function api(path, options = {}) {
  const headers = new Headers(options.headers || {});

  if (state.token) {
    headers.set("Authorization", `Bearer ${state.token}`);
  }

  if (options.body && !(options.body instanceof FormData)) {
    headers.set("Content-Type", "application/json");
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers
  });

  if (response.status === 401) {
    logout(false);
  }

  if (response.status === 204) return null;

  const raw = await response.text();
  let data = null;

  try {
    data = raw ? JSON.parse(raw) : null;
  } catch {
    data = raw;
  }

  if (!response.ok) {
    throw new Error(
      data?.message ||
      data?.error ||
      `Request failed (${response.status})`
    );
  }

  return data;
}

/* ==============================
   COMMON UI
================================ */

function toast(message) {
  const el = $("#toast");
  el.textContent = message;
  el.classList.add("show");

  clearTimeout(toast.timer);

  toast.timer = setTimeout(
    () => el.classList.remove("show"),
    2800
  );
}

function openModal(html) {
  $("#modalContent").innerHTML = html;
  $("#modalBackdrop").classList.remove("hidden");
  document.body.style.overflow = "hidden";
}

function closeModal() {
  $("#modalBackdrop").classList.add("hidden");
  document.body.style.overflow = "";
}

function updateAccountUI() {
  $("#avatarInitial").textContent =
    state.user?.name?.trim()?.[0]?.toUpperCase() || "G";
}

function logout(show = true) {
  state.token = null;
  state.user = null;

  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);

  updateAccountUI();

  if (show) toast("You have been signed out.");

  if (state.view !== "discover") {
    showView("discover");
  }
}

/* ==============================
   AUTHENTICATION
================================ */

function authModal(mode = "login") {
  openModal(`
    <div class="modal-kicker">WELCOME TO REVIVE</div>

    <h2 id="modalTitle">
      ${mode === "login" ? "Good to see you." : "Join the community."}
    </h2>

    <p class="modal-intro">
      A simple place to pass useful things forward.
    </p>

    <div class="auth-tabs">
      <button data-auth-mode="login" class="${mode === "login" ? "active" : ""}">
        Log in
      </button>

      <button data-auth-mode="register" class="${mode === "register" ? "active" : ""}">
        Create account
      </button>
    </div>

    <form id="authForm">

      ${mode === "register" ? `
        <div class="form-field">
          <label>Your name</label>
          <input name="name" minlength="2" maxlength="80"
            placeholder="How should we call you?" required>
        </div>
      ` : ""}

      <div class="form-field">
        <label>Email address</label>
        <input name="email" type="email"
          placeholder="you@example.com" required>
      </div>

      <div class="form-field">
        <label>Password</label>
        <input name="password" type="password"
          minlength="${mode === "register" ? 8 : 1}"
          placeholder="${mode === "register" ? "At least 8 characters" : "Your password"}"
          required>
      </div>

      <button class="primary-btn form-submit" type="submit">
        ${mode === "login" ? "Log in" : "Create account"} <span>↗</span>
      </button>

    </form>

    <div class="form-switch">
      ${mode === "login" ? "New to ReVive?" : "Already have an account?"}
      <button data-auth-mode="${mode === "login" ? "register" : "login"}">
        ${mode === "login" ? "Create an account" : "Log in"}
      </button>
    </div>
  `);

  $$("[data-auth-mode]").forEach(b =>
    b.addEventListener("click", () => authModal(b.dataset.authMode))
  );

  $("#authForm").addEventListener("submit", submitAuth);
}

async function submitAuth(event) {
  event.preventDefault();

  const form = new FormData(event.currentTarget);
  const isRegister = !!form.get("name");

  const payload = isRegister
    ? {
        name: form.get("name").trim(),
        email: form.get("email").trim(),
        password: form.get("password")
      }
    : {
        email: form.get("email").trim(),
        password: form.get("password")
      };

  const btn = $(".form-submit");

  btn.disabled = true;
  btn.textContent = "Please wait…";

  try {
    const result = await api(
      `/api/auth/${isRegister ? "register" : "login"}`,
      {
        method: "POST",
        body: JSON.stringify(payload)
      }
    );

    state.token = result.token;

    state.user = {
      id: result.userId,
      name: result.name,
      email: result.email
    };

    localStorage.setItem(TOKEN_KEY, state.token);
    localStorage.setItem(USER_KEY, JSON.stringify(state.user));

    updateAccountUI();
    closeModal();

    toast(isRegister ? "Your account is ready." : "Welcome back.");

    await loadListings();

  } catch (e) {
    toast(e.message);
    btn.disabled = false;

    btn.innerHTML = `
      ${isRegister ? "Create account" : "Log in"}
      <span>↗</span>
    `;
  }
}

function requireAuth() {
  if (!state.token) {
    authModal("login");
    return false;
  }

  return true;
}

function openAccount() {
  if (state.user) {
    openModal(`
      <div class="modal-kicker">YOUR ACCOUNT</div>
      <h2>${escapeHtml(state.user.name)}</h2>
      <p class="modal-intro">${escapeHtml(state.user.email)}</p>
      <button class="primary-btn form-submit" id="signOutBtn">
        Sign out
      </button>
    `);

    $("#signOutBtn").onclick = () => {
      closeModal();
      logout();
    };

  } else {
    authModal("login");
  }
}

/* ==============================
   SHARE LISTING
================================ */

function shareModal() {
  if (!requireAuth()) return;

  openModal(`
    <div class="modal-kicker">PASS IT FORWARD</div>

    <h2 id="modalTitle">Share something useful.</h2>

    <p class="modal-intro">
      A few details are all someone needs to give it a new home.
    </p>

    <form id="listingForm">

      <div class="form-field">
        <label>What are you sharing?</label>
        <input name="title" maxlength="120"
          placeholder="e.g. Study table, story books…" required>
      </div>

      <div class="form-field">
        <label>A short description</label>
        <textarea name="description" maxlength="2000"
          placeholder="Tell people a little about it…" required></textarea>
      </div>

      <div class="form-grid">
        <div class="form-field">
          <label>Category</label>
          <select name="category">
            <option>Furniture</option>
            <option>Electronics</option>
            <option>Books</option>
            <option>Home</option>
            <option>Other</option>
          </select>
        </div>

        <div class="form-field">
          <label>Condition</label>
          <select name="condition">
            <option value="GOOD">Good</option>
            <option value="NEW">New</option>
            <option value="LIKE_NEW">Like new</option>
            <option value="FAIR">Fair</option>
            <option value="FOR_PARTS">For parts</option>
          </select>
        </div>
      </div>

      <div class="form-field">
        <label>Photo <span style="font-weight:600;color:#596456">(optional · up to 5 MB)</span></label>
        <input name="photo" type="file" accept="image/*">
      </div>

      <div class="form-grid">
        <div class="form-field">
          <label>Listing type</label>
          <select name="listingType">
            <option value="OFFER">Available to share</option>
            <option value="NEED">I need this</option>
          </select>
        </div>

        <div class="form-field">
          <label>Area / pickup point</label>
          <input name="approximateLocation" maxlength="160"
            placeholder="e.g. Gomti Nagar, Lucknow">
        </div>
      </div>

      <div class="form-field">
        <label>Pickup location on map</label>

        <div class="location-tools">
          <button class="location-btn" type="button" id="useCurrentLocation">
            ◎ Use my current location
          </button>

          <span class="location-status" id="locationStatus">
            Location not set yet.
          </span>
        </div>

        <p class="location-note">
          Choose a safe public pickup point. Avoid sharing your home address.
        </p>

        <input type="hidden" name="latitude">
        <input type="hidden" name="longitude">
      </div>

      <div class="form-field">
        <label>Contact phone number</label>
        <input name="contactPhone" type="tel"
          inputmode="tel" maxlength="20"
          placeholder="e.g. +91 98765 43210" required>
      </div>

      <button class="primary-btn form-submit" type="submit">
        Publish listing <span>↗</span>
      </button>

    </form>
  `);

  const form = $("#listingForm");

  $("#useCurrentLocation").addEventListener(
    "click",
    () => setCurrentLocation(form)
  );

  form.addEventListener("submit", submitListing);
}

function setCurrentLocation(form) {
  const status = $("#locationStatus");
  const button = $("#useCurrentLocation");

  if (!navigator.geolocation) {
    status.textContent = "Location is not supported by this browser.";
    return;
  }

  button.disabled = true;
  button.textContent = "Getting location…";

  status.textContent =
    "Please allow location access in your browser.";

  navigator.geolocation.getCurrentPosition(
    position => {
      form.elements.latitude.value =
        position.coords.latitude.toFixed(7);

      form.elements.longitude.value =
        position.coords.longitude.toFixed(7);

      status.textContent =
        `Location saved (${position.coords.latitude.toFixed(4)}, ${position.coords.longitude.toFixed(4)}).`;

      button.disabled = false;
      button.textContent = "✓ Location selected";
    },

    error => {
      const messages = {
        1: "Location permission was denied. Allow it in browser settings.",
        2: "Your location could not be determined. Try again.",
        3: "Location request timed out. Try again."
      };

      status.textContent =
        messages[error.code] || "Could not get your location.";

      button.disabled = false;
      button.textContent = "◎ Try again";
    },

    {
      enableHighAccuracy: true,
      timeout: 15000,
      maximumAge: 60000
    }
  );
}

async function submitListing(e) {
  e.preventDefault();

  const f = new FormData(e.currentTarget);
  const photo = f.get("photo");

  const latitude =
    f.get("latitude") === "" ? null : Number(f.get("latitude"));

  const longitude =
    f.get("longitude") === "" ? null : Number(f.get("longitude"));

  if ((latitude === null) !== (longitude === null)) {
    toast("Please select your pickup location again.");
    return;
  }

  const body = {
    title: f.get("title"),
    description: f.get("description"),
    category: f.get("category"),
    condition: f.get("condition"),
    listingType: f.get("listingType"),
    approximateLocation: f.get("approximateLocation"),
    contactPhone: f.get("contactPhone").trim(),
    latitude,
    longitude
  };

  const btn = $(".form-submit");

  btn.disabled = true;
  btn.textContent = "Publishing…";

  try {
    const created = await api("/api/listings", {
      method: "POST",
      body: JSON.stringify(body)
    });

    if (photo && photo.size) {
      const imageData = new FormData();
      imageData.append("file", photo);

      await api(`/api/listings/${created.id}/image`, {
        method: "POST",
        body: imageData
      });
    }

    closeModal();
    toast("Your listing is live.");

    state.page = 0;

    await loadListings();

  } catch (err) {
    toast(err.message);
    btn.disabled = false;

    btn.innerHTML = 'Publish listing <span>↗</span>';
  }
}

/* ==============================
   AI REUSE ASSISTANT
================================ */

const AI_MAX_SIZE = 5 * 1024 * 1024;

const AI_ALLOWED_TYPES = [
  "image/jpeg",
  "image/png"
];

let aiSelectedImage = null;
let aiPreviewUrl = null;

function aiAssistantModal() {
  if (!requireAuth()) return;

  aiSelectedImage = null;

  if (aiPreviewUrl) {
    URL.revokeObjectURL(aiPreviewUrl);
    aiPreviewUrl = null;
  }

  openModal(`
    <div class="modal-kicker">REVIVE INTELLIGENCE</div>

    <h2>AI Reuse Assistant</h2>

    <p class="modal-intro">
      Discover new possibilities for your unused items.
      Describe an item or upload its photo to get practical reuse ideas.
    </p>

    <form id="aiForm" class="ai-form">

      <div class="form-field">
        <label>Tell us about your item</label>

        <textarea
          id="aiDescription"
          name="description"
          maxlength="1000"
          placeholder="Example: I have an old wooden study table with a few scratches..."
          rows="4"
        ></textarea>
      </div>

      <div class="form-field">
        <label>Upload an item photo (optional)</label>

        <label class="ai-upload-area" for="aiImage">

          <span style="font-size:25px;color:#176b50">↥</span>

          <strong>Choose an image</strong>

          <small>
            JPG or PNG · Maximum 5 MB
            <br>
            You can also continue without an image.
          </small>

          <input
            id="aiImage"
            type="file"
            accept="image/jpeg,image/png"
          >

        </label>

        <img
          id="aiImagePreview"
          class="ai-image-preview"
          alt="Selected item preview"
        >

        <button
          type="button"
          id="aiRemoveImage"
          class="small-action hidden"
        >
          Remove image
        </button>
      </div>

      <button
        class="primary-btn form-submit"
        type="submit"
        id="aiSubmitBtn"
      >
        ✦ Analyse my item
      </button>

    </form>

    <div id="aiResult" class="ai-result hidden">

      <div class="ai-result-heading">
        <span>✦</span>
        <span>AI Suggestions</span>
      </div>

      <div id="aiResultContent" class="ai-result-content"></div>

      <p class="ai-disclaimer">
        AI-generated suggestions are informational.
        Please verify the item's actual condition before reuse or repair.
      </p>

    </div>
  `);

  setupAIEvents();
}

function setupAIEvents() {
  const form = $("#aiForm");
  const imageInput = $("#aiImage");
  const preview = $("#aiImagePreview");
  const removeButton = $("#aiRemoveImage");

  imageInput.addEventListener("change", () => {
    const file = imageInput.files[0];

    if (!file) return;

    if (!AI_ALLOWED_TYPES.includes(file.type)) {
      toast("Only JPG and PNG images are supported.");
      imageInput.value = "";
      return;
    }

    if (file.size > AI_MAX_SIZE) {
      toast("Image size must be 5 MB or less.");
      imageInput.value = "";
      return;
    }

    aiSelectedImage = file;

    if (aiPreviewUrl) {
      URL.revokeObjectURL(aiPreviewUrl);
    }

    aiPreviewUrl = URL.createObjectURL(file);

    preview.src = aiPreviewUrl;
    preview.classList.add("visible");

    removeButton.classList.remove("hidden");
  });

  removeButton.addEventListener("click", () => {
    removeAIImage();
  });

  form.addEventListener("submit", submitAIAnalysis);
}

function removeAIImage() {
  aiSelectedImage = null;

  if (aiPreviewUrl) {
    URL.revokeObjectURL(aiPreviewUrl);
    aiPreviewUrl = null;
  }

  const input = $("#aiImage");
  const preview = $("#aiImagePreview");
  const removeButton = $("#aiRemoveImage");

  if (input) input.value = "";

  if (preview) {
    preview.src = "";
    preview.classList.remove("visible");
  }

  if (removeButton) {
    removeButton.classList.add("hidden");
  }
}

async function submitAIAnalysis(event) {
  event.preventDefault();

  const description = $("#aiDescription").value.trim();

  if (!description && !aiSelectedImage) {
    toast("Please describe your item or upload an image.");
    return;
  }

  if (description.length > 1000) {
    toast("Description cannot exceed 1000 characters.");
    return;
  }

  if (!state.token) {
    authModal("login");
    return;
  }

  const button = $("#aiSubmitBtn");
  const result = $("#aiResult");
  const resultContent = $("#aiResultContent");

  button.disabled = true;
  button.textContent = "Analysing your item…";

  result.classList.remove("hidden");

  resultContent.textContent =
    "Please wait while AI analyses your item and prepares suggestions.";

  try {
    let response;

    if (aiSelectedImage) {
      const formData = new FormData();

      if (description) {
        formData.append("description", description);
      }

      formData.append("image", aiSelectedImage);

      response = await api("/api/ai/reuse-assistant", {
        method: "POST",
        body: formData
      });

    } else {
      response = await api("/api/ai/reuse-assistant", {
        method: "POST",
        body: JSON.stringify({
          description
        })
      });
    }

    if (!response || !response.suggestion) {
      throw new Error("AI returned an empty response.");
    }

    resultContent.innerHTML = formatAIResponse(
      response.suggestion
    );

    result.scrollIntoView({
      behavior: "smooth",
      block: "nearest"
    });

  } catch (error) {
    resultContent.textContent =
      error.message || "Unable to analyse your item. Please try again.";

    toast(error.message || "AI analysis failed.");

  } finally {
    button.disabled = false;
    button.innerHTML = "✦ Analyse my item";
  }
}

function formatAIResponse(value) {
  const escaped = escapeHtml(value);

  return escaped
    .replace(/^### (.*)$/gm, "<h3>$1</h3>")
    .replace(/^## (.*)$/gm, "<h2>$1</h2>")
    .replace(/^# (.*)$/gm, "<h2>$1</h2>")
    .replace(/\*\*(.*?)\*\*/g, "<strong>$1</strong>")
    .replace(/^\s*[-*] (.*)$/gm, "<li>$1</li>")
    .replace(/\n{2,}/g, "</p><p>")
    .replace(/\n/g, "<br>")
    .replace(/(<li>.*?<\/li>)/gs, "<ul>$1</ul>")
    .replace(/<\/ul><ul>/g, "")
    .replace(/^/, "<p>")
    .replace(/$/, "</p>");
}

/* ==============================
   LISTING CARDS
================================ */

function cardMarkup(item, showDelete = false) {
  const cls = categoryClass(item.category);
  const img = imageUrl(item.imageUrl);

  const type =
    item.listingType === "NEED" ? "NEEDED" : "AVAILABLE";

  return `
    <article class="listing-card">

      <div class="listing-visual">

        ${
          img
            ? `<img src="${escapeHtml(img)}"
                alt="${escapeHtml(item.title)}"
                loading="lazy"
                onerror="this.remove()">`
            : `<div class="visual-placeholder ${cls}">
                <span class="emoji">${categoryEmoji(item.category)}</span>
              </div>`
        }

        <span class="type-badge">${type}</span>

        <button class="card-save"
          data-open="${item.id}"
          aria-label="View listing">↗</button>

      </div>

      <div class="listing-info">

        <div class="listing-topline">
          <span>${escapeHtml(item.category || "Other")}</span>
          <span class="condition">${escapeHtml(pretty(item.condition))}</span>
        </div>

        <h3 title="${escapeHtml(item.title)}">
          ${escapeHtml(item.title)}
        </h3>

        <p>${escapeHtml(item.description)}</p>

        <div class="card-footer">

          <div class="owner">
            <span class="owner-avatar">
              ${escapeHtml((item.ownerName || "R")[0].toUpperCase())}
            </span>

            <span class="owner-name">
              ${escapeHtml(item.ownerName || "Community member")}
            </span>
          </div>

          ${
            showDelete
              ? `<button class="small-action danger"
                  type="button"
                  data-delete="${item.id}">
                  Delete
                </button>`
              : `<button class="card-action" data-open="${item.id}">
                  ${item.listingType === "NEED" ? "View need" : "View item"} ↗
                </button>`
          }

        </div>

      </div>
    </article>
  `;
}

/* ==============================
   DELETE MY LISTING
================================ */


async function deleteListing(id) {
  const item = state.listings.find(
    x => Number(x.id) === Number(id)
  );

  if (!item) return;

  const confirmed = confirm(
    `Permanently delete "${item.title}"? This action cannot be undone.`
  );

  if (!confirmed) return;

  try {
    await api(`/api/listings/${id}/permanent`, {
      method: "DELETE"
    });

    state.listings = state.listings.filter(
      x => Number(x.id) !== Number(id)
    );

    renderListings(true);

    $("#resultsCount").textContent = "Your listings";

    toast("Listing permanently deleted.");

  } catch (error) {
    toast(error.message || "Could not delete this listing.");
  }
}
ś

function bindListingActions() {
  $$("[data-open]").forEach(b =>
    b.addEventListener("click", () =>
      showListing(Number(b.dataset.open))
    )
  );

  $$("[data-delete]").forEach(b =>
    b.addEventListener("click", event => {
      event.preventDefault();
      event.stopPropagation();

      if (b.disabled) return;

      deleteListing(Number(b.dataset.delete));
    })
  );
}

function renderListings(showDelete = state.view === "my-items") {
  const list = state.listings;

  $("#listingGrid").innerHTML =
    list.map(item => cardMarkup(item, showDelete)).join("");

  $("#resultsCount").textContent =
    `${list.length} ${list.length === 1 ? "listing" : "listings"} to explore`;

  $("#emptyState").classList.toggle("hidden", list.length > 0);
  $("#listingGrid").classList.toggle("hidden", list.length === 0);
  $("#loadMore").classList.toggle("hidden", !state.hasMore);

  bindListingActions();
}

async function loadListings(append = false) {
  if (state.loading) return;

  state.loading = true;

  if (!append) {
    $("#listingGrid").innerHTML = `
      <div class="loading-card">
        <span class="loader"></span>
        <span>Finding good things…</span>
      </div>
    `;
  }

  try {
    const params = new URLSearchParams({
      page: String(state.page),
      size: String(state.size)
    });

    if (state.filter !== "ALL") {
      params.set("type", state.filter);
    }

    const data = await api(`/api/listings?${params}`);

    const rows = data.content || data || [];

    state.listings = append
      ? [...state.listings, ...rows]
      : rows;

    state.hasMore =
      !!data.totalPages && state.page + 1 < data.totalPages;

    applyClientFilters();

  } catch (e) {
    $("#listingGrid").innerHTML = "";
    $("#emptyState").classList.remove("hidden");
    $("#resultsCount").textContent = "Could not load listings";

    toast(e.message);

  } finally {
    state.loading = false;
  }
}

function applyClientFilters(showDelete = state.view === "my-items") {
  const filtered = state.listings.filter(x =>
    (state.category === "All" ||
      x.category?.toLowerCase() === state.category.toLowerCase()) &&
    (
      `${x.title} ${x.description} ${x.category} ${x.approximateLocation}`
        .toLowerCase()
        .includes(state.search.toLowerCase())
    )
  );

  $("#listingGrid").innerHTML =
    filtered.map(item => cardMarkup(item, showDelete)).join("");

  $("#resultsCount").textContent =
    `${filtered.length} ${filtered.length === 1 ? "listing" : "listings"} to explore`;

  $("#emptyState").classList.toggle("hidden", filtered.length > 0);
  $("#listingGrid").classList.toggle("hidden", filtered.length === 0);

  $("#loadMore").classList.toggle(
    "hidden",
    !state.hasMore || !!state.search || state.category !== "All"
  );

  bindListingActions();
}

/* ==============================
   LISTING DETAILS
================================ */

async function showListing(id) {
  const item = state.listings.find(x => Number(x.id) === Number(id));

  if (!item) return;

  const img = imageUrl(item.imageUrl);
  const mapUrl = mapsSearchUrl(item);
  const directionsUrl = mapsDirectionsUrl(item);

  openModal(`
    <div class="detail-image">

      ${
        img
          ? `<img src="${escapeHtml(img)}"
              alt="${escapeHtml(item.title)}"
              onerror="this.style.display='none'">`
          : `<div class="visual-placeholder ${categoryClass(item.category)}">
              <span class="emoji">${categoryEmoji(item.category)}</span>
            </div>`
      }

    </div>

    <div class="modal-kicker">
      ${item.listingType === "NEED" ? "COMMUNITY NEED" : "AVAILABLE TO SHARE"}
      · ${escapeHtml(item.category)}
    </div>

    <h2>${escapeHtml(item.title)}</h2>

    <div class="detail-meta">
      ${escapeHtml(pretty(item.condition))}
      ${item.approximateLocation
        ? ` · ${escapeHtml(item.approximateLocation)}`
        : ""}
    </div>

    <p class="detail-description">
      ${escapeHtml(item.description)}
    </p>

    <div class="detail-owner">
      <span class="owner-avatar">
        ${escapeHtml((item.ownerName || "R")[0].toUpperCase())}
      </span>

      <div>
        <strong>${escapeHtml(item.ownerName || "Community member")}</strong>
        <small>Shared with the ReVive community</small>
      </div>
    </div>

    ${
      mapUrl
        ? `<div class="detail-links">
            <a class="detail-link"
              href="${escapeHtml(mapUrl)}"
              target="_blank" rel="noopener">
              ⌖ View location on Google Maps
            </a>

            <a class="detail-link"
              href="${escapeHtml(directionsUrl)}"
              target="_blank" rel="noopener">
              ➜ Get directions
            </a>
          </div>`
        : item.approximateLocation
          ? `<div class="detail-links">
              <a class="detail-link"
                href="${escapeHtml(mapUrl)}"
                target="_blank" rel="noopener">
                ⌖ Find area on Google Maps
              </a>
            </div>`
          : `<p class="location-note">
              The owner has not added a map location yet.
            </p>`
    }

    <div id="ownerContactPanel" class="contact-panel">
      <p>
        ${state.token
          ? "Loading owner contact…"
          : "Log in to view the owner's contact number."}
      </p>

      ${
        !state.token
          ? '<button class="small-action" id="loginForContact">Log in to view contact</button>'
          : ""
      }
    </div>

    <button class="primary-btn form-submit" id="requestItemBtn">
      ${item.listingType === "NEED"
        ? "I can help with this"
        : "Request this item"}
      <span>↗</span>
    </button>
  `);

  $("#requestItemBtn").onclick = () => sendRequest(item);

  if (!state.token) {
    $("#loginForContact").onclick = () => authModal("login");
  } else {
    loadOwnerContact(item.id);
  }
}

async function loadOwnerContact(id) {
  const panel = $("#ownerContactPanel");

  if (!panel) return;

  try {
    const data = await api(`/api/listings/${id}/contact`);

    const phone = String(data.contactPhone || "");
    const tel = phone.replace(/[^+0-9]/g, "");

    panel.innerHTML = `
      <p>Contact the owner directly:</p>
      <a href="tel:${escapeHtml(tel)}">
        ☎ ${escapeHtml(phone)}
      </a>
    `;

  } catch (error) {
    panel.innerHTML = `
      <p>${escapeHtml(error.message || "Contact details are unavailable.")}</p>
    `;
  }
}

async function sendRequest(item) {
  if (!requireAuth()) return;

  if (item.ownerId === state.user?.id) {
    toast("This is your own listing.");
    return;
  }

  const message = prompt(
    "Add a short message (optional):",
    "Hi, I'm interested in this."
  );

  if (message === null) return;

  try {
    await api(`/api/listings/${item.id}/requests`, {
      method: "POST",
      body: JSON.stringify({ message })
    });

    closeModal();
    toast("Your request has been sent.");

  } catch (e) {
    toast(e.message);
  }
}

/* ==============================
   VIEWS
================================ */

function showView(view) {
  state.view = view;

  const requestPanel = document.getElementById("requestPanel");

  if (requestPanel) {
    requestPanel.classList.add("hidden");
  }

  if (view === "discover") {
    $("#sectionTitle").innerHTML = "Find your next <em>good thing.</em>";
  }

  $$("[data-view]").forEach(b =>
    b.classList.toggle("active", b.dataset.view === view)
  );

  $$(".mobile-nav-item").forEach(b =>
    b.classList.toggle("active", b.dataset.view === view)
  );

  $("#heroSection").classList.toggle("hidden", view !== "discover");
  $("#discoverSection").classList.toggle("hidden", view !== "discover");

  $(".mini-banner").classList.toggle("hidden", view !== "discover");

  if (view === "discover") {
    state.page = 0;
    loadListings();
    return;
  }

  if (!requireAuth()) {
    showView("discover");
    return;
  }

  if (view === "my-items") renderMyItems();
  if (view === "requests") renderRequests();
}

async function renderMyItems() {
  state.view = "my-items";

  $("#sectionTitle").textContent = "My items";

  const main = $("#discoverSection");

  main.classList.remove("hidden");

  $("#heroSection").classList.add("hidden");
  $(".mini-banner").classList.add("hidden");

  $("#listingGrid").innerHTML = `
    <div class="loading-card">
      <span class="loader"></span>
      <span>Loading your items…</span>
    </div>
  `;

  try {
    const data = await api("/api/listings/mine");

    const rows = data.content || [];

    state.listings = rows;
    state.hasMore = false;

    // Explicitly render My Items cards with Delete buttons.
    renderListings(true);

    $("#resultsCount").textContent = "Your listings";

  } catch (e) {
    toast(e.message);
  }
}

async function renderRequests() {
  const main = $("#discoverSection");

  main.classList.add("hidden");
  $("#heroSection").classList.add("hidden");
  $(".mini-banner").classList.add("hidden");

  let host = document.getElementById("requestPanel");

  if (!host) {
    host = document.createElement("section");

    host.id = "requestPanel";
    host.className = "view-panel";

    $(".content-section").after(host);
  }

  host.classList.remove("hidden");

  host.innerHTML = `
    <div class="eyebrow muted">YOUR COMMUNITY ACTIVITY</div>

    <h1>Requests</h1>

    <p class="lead">
      Keep track of the things you have asked for and the people asking you.
    </p>

    <div class="request-list">
      <div class="loading-card">
        <span class="loader"></span>
        <span>Loading requests…</span>
      </div>
    </div>
  `;

  try {
    const [sent, received] = await Promise.all([
      api("/api/requests/mine"),
      api("/api/requests/received")
    ]);

    const rows = [
      ...(received || []).map(x => ({ ...x, direction: "Received" })),
      ...(sent || []).map(x => ({ ...x, direction: "Sent" }))
    ];

    host.querySelector(".request-list").innerHTML =
      rows.length
        ? rows.map(r => `
            <article class="request-row">

              <div>
                <div class="modal-kicker">
                  ${r.direction} · ${escapeHtml(pretty(r.status))}
                </div>

                <strong>${escapeHtml(r.listingTitle || "Listing")}</strong>

                <p>
                  ${r.direction === "Received" ? "From" : "Message"}:
                  ${escapeHtml(r.requesterName || r.message || "Community member")}
                  · ${r.message ? escapeHtml(r.message) : ""}
                </p>
              </div>

              ${
                r.direction === "Received" && r.status === "PENDING"
                  ? `<div class="request-actions">
                      <button class="small-action"
                        data-status="${r.id}"
                        data-value="ACCEPTED">Accept</button>

                      <button class="small-action danger"
                        data-status="${r.id}"
                        data-value="DECLINED">Decline</button>
                    </div>`
                  : ""
              }

            </article>
          `).join("")
        : `
          <div class="empty-state">
            <div class="empty-icon">↗</div>
            <h3>No requests yet.</h3>
            <p>When someone reaches out, you’ll find it here.</p>
          </div>
        `;

    $$("[data-status]", host).forEach(b => {
      b.onclick = async () => {
        try {
          await api(`/api/requests/${b.dataset.status}/status`, {
            method: "PATCH",
            body: JSON.stringify({
              status: b.dataset.value
            })
          });

          toast("Request updated.");

          renderRequests();

        } catch (e) {
          toast(e.message);
        }
      };
    });

  } catch (e) {
    host.querySelector(".request-list").innerHTML =
      `<p class="lead">${escapeHtml(e.message)}</p>`;
  }
}

/* ==============================
   INITIALIZATION
================================ */

function init() {
  updateAccountUI();

  $$("[data-view]").forEach(b =>
    b.addEventListener("click", () => {
      const p = $("#requestPanel");

      if (p) p.classList.add("hidden");

      showView(b.dataset.view);
    })
  );

  [
    "#postTop",
    "#heroShare",
    "#bannerShare",
    "#mobilePost",
    "#emptyShare"
  ].forEach(s =>
    $(s)?.addEventListener("click", shareModal)
  );

  $("#accountBtn").onclick = openAccount;
  $("#mobileAccount").onclick = openAccount;

  $("#modalClose").onclick = closeModal;

  $("#modalBackdrop").addEventListener("click", e => {
    if (e.target === $("#modalBackdrop")) {
      closeModal();
    }
  });

  $("#refreshBtn").onclick = () => {
    state.page = 0;
    loadListings();
  };

  $("#exploreBtn").onclick = () =>
    $("#discoverSection").scrollIntoView({
      behavior: "smooth"
    });

  $("#searchInput").addEventListener("input", e => {
    state.search = e.target.value;
    applyClientFilters();
  });

  $("#mobileSearch").onclick = () => {
    showView("discover");
    $("#searchInput").focus();
  };

  $$(".filter-tab").forEach(b => {
    b.onclick = () => {
      $$(".filter-tab").forEach(x =>
        x.classList.remove("active")
      );

      b.classList.add("active");

      state.filter = b.dataset.filter;
      state.page = 0;

      loadListings();
    };
  });

  $$(".category-pill").forEach(b => {
    b.onclick = () => {
      $$(".category-pill").forEach(x =>
        x.classList.remove("selected")
      );

      b.classList.add("selected");

      state.category = b.dataset.category;

      applyClientFilters();
    };
  });

  $("#loadMore").onclick = () => {
    state.page++;
    loadListings(true);
  };

  $$("[data-ai-assistant]").forEach(button => {
    button.addEventListener("click", aiAssistantModal);
  });

  loadListings();

  if (
    "serviceWorker" in navigator &&
    location.protocol.startsWith("http")
  ) {
   navigator.serviceWorker
  .register("./sw.js", {
    updateViaCache: "none"
  })
  .then(registration => registration.update())
  .catch(() => {});
}
}

document.addEventListener("DOMContentLoaded", init);
