(() => {
  "use strict";

  const STORAGE_KEY = "hemia_web_pwa_v3";
  const ACCOUNTS_KEY = "hemia_accounts_v1";
  const SESSION_KEY = "hemia_session_v1";
  const ACCOUNT_DATA_PREFIX = "hemia_account_data_";
  const CONFIG_KEY = "hemia_config_v1";
  const LAST_TAB_KEY = "hemia_last_tab_v1";
  // Optional: once you create a Google OAuth Web Client ID for https://rsmotion-rs.github.io, paste it here or in Settings.
  const DEFAULT_GOOGLE_CLIENT_ID = "";
  const DISCLAIMER =
    "HEMIA supports users and does not replace doctors or professional medical advice. Always consult a qualified doctor for diagnosis or treatment.";

  const SVG_NS = "http://www.w3.org/2000/svg";
  const ICONS = {
    stethoscope: [
      ["path", { d: "M4.8 2.3A.3.3 0 1 0 5 2H4a2 2 0 0 0-2 2v5a6 6 0 0 0 6 6v0a6 6 0 0 0 6-6V4a2 2 0 0 0-2-2h-1a.2.2 0 1 0 .3.3" }],
      ["path", { d: "M8 15v1a6 6 0 0 0 6 6v0a6 6 0 0 0 6-6v-4" }],
      ["circle", { cx: "20", cy: "10", r: "2" }]
    ],
    pill: [
      ["path", { d: "m10.5 20.5 10-10a4.95 4.95 0 1 0-7-7l-10 10a4.95 4.95 0 1 0 7 7Z" }],
      ["path", { d: "m8.5 8.5 7 7" }]
    ],
    sun: [
      ["circle", { cx: "12", cy: "12", r: "4" }],
      ["path", { d: "M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M6.34 17.66l-1.41 1.41M19.07 4.93l-1.41 1.41" }]
    ],
    moon: [["path", { d: "M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z" }]],
    shield: [
      ["path", { d: "M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" }],
      ["path", { d: "m9 12 2 2 4-4" }]
    ],
    check: [["path", { d: "M20 6 9 17l-5-5" }]],
    edit: [["path", { d: "M17 3a2.85 2.83 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5Z" }]],
    plus: [["path", { d: "M12 5v14M5 12h14" }]],
    back: [["path", { d: "m12 19-7-7 7-7M19 12H5" }]],
    chevronRight: [["path", { d: "m9 18 6-6-6-6" }]],
    mic: [
      ["path", { d: "M12 2a3 3 0 0 0-3 3v7a3 3 0 0 0 6 0V5a3 3 0 0 0-3-3Z" }],
      ["path", { d: "M19 10v2a7 7 0 0 1-14 0v-2" }],
      ["path", { d: "M12 19v3" }]
    ],
    send: [
      ["path", { d: "m22 2-7 20-4-9-9-4Z" }],
      ["path", { d: "M22 2 11 13" }]
    ],
    speaker: [
      ["polygon", { points: "11 5 6 9 2 9 2 15 6 15 11 19 11 5" }],
      ["path", { d: "M15.54 8.46a5 5 0 0 1 0 7.07" }],
      ["path", { d: "M19.07 4.93a10 10 0 0 1 0 14.14" }]
    ],
    copy: [
      ["rect", { x: "9", y: "9", width: "13", height: "13", rx: "2" }],
      ["path", { d: "M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1" }]
    ],
    stop: [["rect", { x: "6", y: "6", width: "12", height: "12", rx: "2" }]],
    trash: [
      ["path", { d: "M3 6h18" }],
      ["path", { d: "M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6" }],
      ["path", { d: "M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" }]
    ],
    close: [["path", { d: "M18 6 6 18M6 6l12 12" }]],
    sparkles: [["path", { d: "m12 3 1.9 5.1L19 10l-5.1 1.9L12 17l-1.9-5.1L5 10l5.1-1.9Z" }]],
    calendar: [
      ["rect", { x: "3", y: "4", width: "18", height: "18", rx: "2" }],
      ["path", { d: "M16 2v4M8 2v4M3 10h18" }]
    ],
    arrowRight: [["path", { d: "M5 12h14m-7-7 7 7-7 7" }]],
    key: [
      ["circle", { cx: "7.5", cy: "15.5", r: "5.5" }],
      ["path", { d: "m21 2-9.6 9.6M15.5 7.5l3 3L22 7l-3-3" }]
    ],
    external: [
      ["path", { d: "M15 3h6v6M10 14 21 3" }],
      ["path", { d: "M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6" }]
    ]
  };

  function iconSvg(name, sizeClass = "ic", color = null) {
    const svg = document.createElementNS(SVG_NS, "svg");
    svg.setAttribute("class", sizeClass);
    svg.setAttribute("viewBox", "0 0 24 24");
    svg.setAttribute("fill", "none");
    svg.setAttribute("stroke", color || "currentColor");
    svg.setAttribute("stroke-width", "2");
    svg.setAttribute("stroke-linecap", "round");
    svg.setAttribute("stroke-linejoin", "round");
    svg.setAttribute("aria-hidden", "true");
    (ICONS[name] || ICONS.sparkles).forEach(([tag, attrs]) => {
      const node = document.createElementNS(SVG_NS, tag);
      Object.entries(attrs).forEach(([k, v]) => node.setAttribute(k, v));
      svg.appendChild(node);
    });
    return svg;
  }

  let sparkIdCounter = 0;
  function geminiSparkle(large = false, thinking = false) {
    const gid = `gspark_${++sparkIdCounter}`;
    const wrap = el("span", {
      className: `gemini-spark${large ? " lg" : ""}${thinking ? " thinking" : ""}`,
      "aria-hidden": "true"
    });
    const svg = document.createElementNS(SVG_NS, "svg");
    svg.setAttribute("viewBox", "0 0 28 28");
    const defs = document.createElementNS(SVG_NS, "defs");
    const grad = document.createElementNS(SVG_NS, "linearGradient");
    grad.setAttribute("id", gid);
    grad.setAttribute("x1", "0%");
    grad.setAttribute("y1", "0%");
    grad.setAttribute("x2", "100%");
    grad.setAttribute("y2", "100%");
    [
      ["0%", "#4285F4"],
      ["52%", "#9B72CB"],
      ["100%", "#D96570"]
    ].forEach(([offset, color]) => {
      const stop = document.createElementNS(SVG_NS, "stop");
      stop.setAttribute("offset", offset);
      stop.setAttribute("stop-color", color);
      grad.appendChild(stop);
    });
    defs.appendChild(grad);
    svg.appendChild(defs);

    const path = document.createElementNS(SVG_NS, "path");
    path.setAttribute(
      "d",
      "M14 2C14.7 8.4 19.6 13.3 26 14C19.6 14.7 14.7 19.6 14 26C13.3 19.6 8.4 14.7 2 14C8.4 13.3 13.3 8.4 14 2Z"
    );
    path.setAttribute("fill", `url(#${gid})`);
    svg.appendChild(path);
    wrap.appendChild(svg);
    return wrap;
  }

  const STARTER_CARDS_EN = [
    { icon: "stethoscope", text: "Explain blood pressure numbers simply" },
    { icon: "pill", text: "Before vs after food medicine timing" },
    { icon: "sun", text: "Easy 20-minute daily walking plan" },
    { icon: "moon", text: "Simple tips for better sleep after 40" }
  ];

  const STARTER_CARDS_HI = [
    { icon: "stethoscope", text: "Blood pressure numbers simple mein samjhao" },
    { icon: "pill", text: "Dawai khane se pehle ya baad kab lein?" },
    { icon: "sun", text: "40+ ke liye roz kitna walk karein?" },
    { icon: "moon", text: "Achi neend ke liye simple tips batao" }
  ];

  const todayKey = () => {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
  };

  const defaultState = () => ({
    onboardingCompleted: false,
    name: "",
    themeMode: "system", // system (auto) | dark | light
    fontSize: "normal",  // normal | large
    reducedMotion: false,
    autoSpeak: false,
    language: "hinglish", // english | hinglish
    geminiApiKey: "",
    geminiModel: "",
    medicines: [],
    takenByDate: {},
    messages: []
  });

  function mergeLegacyChats(parsed) {
    if (Array.isArray(parsed.messages)) return parsed.messages;
    if (parsed.chats && typeof parsed.chats === "object") {
      return Object.values(parsed.chats).flatMap((arr) => (Array.isArray(arr) ? arr : []));
    }
    return [];
  }

  function cleanApiKeyInput(raw) {
    return String(raw || "")
      .replace(/[\u200B-\u200D\uFEFF]/g, "")
      .trim()
      .replace(/^["'`]+|["'`]+$/g, "")
      .replace(/\s+/g, "")
      .slice(0, 160);
  }

  function bytesToHex(bytes) {
    return Array.from(bytes, (b) => b.toString(16).padStart(2, "0")).join("");
  }

  function hexToBytes(hex) {
    const clean = String(hex || "").trim();
    const out = new Uint8Array(Math.floor(clean.length / 2));
    for (let i = 0; i < out.length; i++) {
      out[i] = parseInt(clean.slice(i * 2, i * 2 + 2), 16) || 0;
    }
    return out;
  }

  function randomSaltHex() {
    const buf = new Uint8Array(16);
    crypto.getRandomValues(buf);
    return bytesToHex(buf);
  }

  async function hashPassword(password, saltHex) {
    const enc = new TextEncoder();
    const keyMaterial = await crypto.subtle.importKey(
      "raw",
      enc.encode(password),
      { name: "PBKDF2" },
      false,
      ["deriveBits"]
    );
    const derived = await crypto.subtle.deriveBits(
      {
        name: "PBKDF2",
        salt: hexToBytes(saltHex),
        iterations: 100000,
        hash: "SHA-256"
      },
      keyMaterial,
      256
    );
    return bytesToHex(new Uint8Array(derived));
  }

  function constantTimeEqual(a, b) {
    if (a.length !== b.length) return false;
    let diff = 0;
    for (let i = 0; i < a.length; i++) {
      diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
    }
    return diff === 0;
  }

  function loadAccounts() {
    try {
      const raw = localStorage.getItem(ACCOUNTS_KEY);
      if (!raw) return [];
      const arr = JSON.parse(raw);
      return Array.isArray(arr) ? arr : [];
    } catch {
      return [];
    }
  }

  function saveAccounts(accounts) {
    try {
      localStorage.setItem(ACCOUNTS_KEY, JSON.stringify(accounts));
    } catch {
      showToast("Storage is full on this browser.");
    }
  }

  function getActiveAccount() {
    try {
      const id = localStorage.getItem(SESSION_KEY);
      if (!id) return null;
      return loadAccounts().find((a) => a.id === id) || null;
    } catch {
      return null;
    }
  }

  function setActiveSession(accountId) {
    try {
      if (accountId) localStorage.setItem(SESSION_KEY, accountId);
      else localStorage.removeItem(SESSION_KEY);
    } catch {}
  }

  function loadAppConfig() {
    try {
      const raw = localStorage.getItem(CONFIG_KEY);
      if (!raw) return {};
      const parsed = JSON.parse(raw);
      return parsed && typeof parsed === "object" ? parsed : {};
    } catch {
      return {};
    }
  }

  function getGoogleClientId() {
    const cfg = loadAppConfig();
    const id = String(cfg.googleClientId || DEFAULT_GOOGLE_CLIENT_ID || "").trim();
    return /\.apps\.googleusercontent\.com$/i.test(id) ? id : "";
  }

  function saveGoogleClientId(rawId) {
    const clean = String(rawId || "").trim();
    const cfg = loadAppConfig();
    if (clean) cfg.googleClientId = clean;
    else delete cfg.googleClientId;
    try {
      localStorage.setItem(CONFIG_KEY, JSON.stringify(cfg));
    } catch {}
  }

  function decodeGoogleJwt(token) {
    const parts = String(token || "").split(".");
    if (parts.length < 2) throw new Error("Invalid Google credential.");
    const b64 = parts[1].replace(/-/g, "+").replace(/_/g, "/");
    const padded = b64 + "=".repeat((4 - (b64.length % 4)) % 4);
    const bin = atob(padded);
    const bytes = new Uint8Array(bin.length);
    for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
    const json = new TextDecoder().decode(bytes);
    return JSON.parse(json);
  }

  function suggestNameFromEmail(email) {
    const local = String(email || "").split("@")[0] || "";
    const words = local
      .replace(/[0-9_.\-+]+/g, " ")
      .trim()
      .split(/\s+/)
      .filter((w) => w.length >= 2)
      .slice(0, 3);
    if (words.length === 0) return "";
    return words.map((w) => w[0].toUpperCase() + w.slice(1).toLowerCase()).join(" ").slice(0, 60);
  }

  function suggestNextDoseTime() {
    const h = new Date().getHours();
    if (h < 10) return "08:00";
    if (h < 15) return "13:00";
    if (h < 19) return "18:00";
    return "21:00";
  }

  function handleGoogleCredentialResponse(response) {
    try {
      if (!response || !response.credential) {
        showToast("Google sign-in cancelled.");
        return;
      }
      const profile = decodeGoogleJwt(response.credential);
      const email = String(profile.email || "").trim().toLowerCase();
      const fullName = String(profile.name || suggestNameFromEmail(email) || "Friend").trim().slice(0, 60);
      const picture = /^https:\/\//i.test(String(profile.picture || "")) ? String(profile.picture) : "";
      const sub = String(profile.sub || "").trim();
      if (!email) throw new Error("Google email missing.");

      const accounts = loadAccounts();
      let account = accounts.find((a) => (sub && a.googleSub === sub) || a.email === email);
      if (!account) {
        account = {
          id: `acc_g_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`,
          name: fullName,
          email,
          picture,
          googleSub: sub,
          provider: "google",
          createdAt: new Date().toISOString()
        };
        const legacyRaw = accounts.length === 0 ? loadLegacyRawState() : null;
        const initialData = legacyRaw ? normalizeState(legacyRaw) : defaultState();
        initialData.name = fullName;
        initialData.onboardingCompleted = true;
        accounts.push(account);
        saveAccounts(accounts);
        currentAccount = account;
        state = initialData;
        setActiveSession(account.id);
        saveState();
        if (legacyRaw) {
          try { localStorage.removeItem(STORAGE_KEY); } catch {}
        }
        showToast(`Signed in as ${fullName}!`);
      } else {
        // Auto-sync latest Google profile name & photo every sign-in
        account = {
          ...account,
          name: fullName || account.name,
          picture: picture || account.picture || "",
          googleSub: sub || account.googleSub || "",
          provider: "google"
        };
        saveAccounts(accounts.map((a) => (a.id === account.id ? account : a)));
        currentAccount = account;
        setActiveSession(account.id);
        state = loadAccountState(account);
        if (fullName && state.name !== fullName) {
          state.name = fullName;
          saveState();
        }
        showToast(`Welcome back, ${fullName}!`);
      }
      lastAiError = null;
      activeTab = "home";
      try { localStorage.setItem(LAST_TAB_KEY, activeTab); } catch {}
      render();
      window.scrollTo({ top: 0 });
    } catch (err) {
      showToast(err?.message || "Google sign-in failed.");
    }
  }

  let gisInitializedFor = "";
  function mountGoogleSignInButton(container, attempt = 0) {
    const clientId = getGoogleClientId();
    if (!clientId || !container || !container.isConnected) return;
    if (!window.google || !window.google.accounts || !window.google.accounts.id) {
      if (attempt < 15) setTimeout(() => mountGoogleSignInButton(container, attempt + 1), 300);
      return;
    }
    if (gisInitializedFor !== clientId) {
      window.google.accounts.id.initialize({
        client_id: clientId,
        callback: handleGoogleCredentialResponse,
        auto_select: false
      });
      gisInitializedFor = clientId;
    }
    container.textContent = "";
    const theme = resolvedTheme() === "dark" ? "filled_black" : "outline";
    window.google.accounts.id.renderButton(container, {
      type: "standard",
      theme,
      size: "large",
      shape: "pill",
      text: "continue_with",
      width: Math.min(340, Math.max(240, (container.clientWidth || 300)))
    });
  }

  function openGoogleSetupModal() {
    const clientInput = el("input", {
      type: "text",
      value: getGoogleClientId(),
      placeholder: "123456-abc.apps.googleusercontent.com",
      maxlength: "200",
      autocomplete: "off",
      autocapitalize: "none",
      spellcheck: "false",
      "aria-label": "Google OAuth Web Client ID"
    });
    const statusBox = el("div", { className: "hidden", role: "alert" });
    const originUrl = window.location.origin;

    const closeModal = () => {
      modalRoot.textContent = "";
      modalRoot.classList.add("hidden");
    };

    const sheet = el("div", { className: "card featured modal-sheet stack" }, [
      el("div", { className: "row-between" }, [
        el("div", { className: "row", style: "gap:10px;" }, [
          el("span", { className: "google-badge-g", "aria-hidden": "true", text: "G" }),
          el("h2", { text: "Setup Google Sign-In" })
        ]),
        el("button", { type: "button", className: "icon-btn", "aria-label": "Close", onClick: closeModal }, iconSvg("close", "ic-sm", "currentColor"))
      ]),
      el("p", {
        className: "muted",
        text: "Real Google Sign-In on karne ke liye apna free OAuth Web Client ID paste karo. Iske baad user jis Google ID se sign up karega, uska asli naam, email & photo automatically save hoga."
      }),
      el("a", {
        href: "https://console.cloud.google.com/apis/credentials",
        target: "_blank",
        rel: "noopener noreferrer",
        className: "link-btn",
        style: "width:fit-content;"
      }, [
        iconSvg("external", "ic-sm", "currentColor"),
        el("span", { text: "1. Create OAuth Web Client ID" })
      ]),
      el("div", { className: "field" }, [
        el("label", { text: "2. Authorized JavaScript Origin mein yeh add karo:" }),
        el("div", { className: "origin-copy-box" }, [
          el("span", { text: originUrl }),
          el("button", {
            type: "button",
            className: "g-action-btn",
            text: "Copy",
            onClick: () => {
              if (navigator.clipboard) {
                navigator.clipboard.writeText(originUrl).then(() => showToast("Origin copied!")).catch(() => {});
              }
            }
          })
        ])
      ]),
      el("div", { className: "field" }, [
        el("label", { text: "3. Web Client ID yahan paste karo" }),
        clientInput
      ]),
      statusBox,
      el("div", { className: "row" }, [
        getGoogleClientId()
          ? el("button", {
              type: "button",
              className: "btn secondary",
              text: "Remove",
              onClick: () => {
                saveGoogleClientId("");
                gisInitializedFor = "";
                closeModal();
                showToast("Google Client ID removed");
                render();
              }
            })
          : null,
        el("button", {
          type: "button",
          className: "btn grow",
          text: "Save & Enable Google Sign-In",
          onClick: () => {
            const val = clientInput.value.trim().replace(/^["']|["']$/g, "");
            if (!/\.apps\.googleusercontent\.com$/i.test(val)) {
              statusBox.className = "error-note";
              statusBox.textContent = "Valid Web Client ID daalo (.apps.googleusercontent.com se khatam hota hai).";
              return;
            }
            saveGoogleClientId(val);
            gisInitializedFor = "";
            closeModal();
            showToast("Google Sign-In enabled!");
            render();
          }
        })
      ])
    ]);

    modalRoot.textContent = "";
    modalRoot.className = "modal-backdrop";
    modalRoot.appendChild(sheet);
    modalRoot.onclick = (e) => { if (e.target === modalRoot) closeModal(); };
  }

  function normalizeState(parsed) {
    const base = defaultState();
    if (!parsed || typeof parsed !== "object") return base;
    const legacyTheme = parsed.theme === "dark" || parsed.theme === "light" ? parsed.theme : "dark";
    const key = cleanApiKeyInput(parsed.geminiApiKey);
    const model = typeof parsed.geminiModel === "string" ? parsed.geminiModel.trim().replace(/^models\//, "").slice(0, 80) : "";
    return {
      ...base,
      ...parsed,
      onboardingCompleted: true,
      name: typeof parsed.name === "string" ? parsed.name.slice(0, 60) : "",
      themeMode: ["system", "light", "dark"].includes(parsed.themeMode) ? parsed.themeMode : legacyTheme,
      fontSize: parsed.fontSize === "large" ? "large" : "normal",
      reducedMotion: Boolean(parsed.reducedMotion),
      autoSpeak: Boolean(parsed.autoSpeak),
      language: parsed.language === "english" ? "english" : "hinglish",
      geminiApiKey: key,
      geminiModel: model,
      medicines: Array.isArray(parsed.medicines) ? parsed.medicines : [],
      takenByDate: parsed.takenByDate && typeof parsed.takenByDate === "object" ? parsed.takenByDate : {},
      messages: mergeLegacyChats(parsed)
    };
  }

  function loadLegacyRawState() {
    try {
      const raw =
        localStorage.getItem(STORAGE_KEY) ||
        localStorage.getItem("hemia_web_pwa_v2") ||
        localStorage.getItem("hemia_web_pwa_v1");
      if (!raw) return null;
      return JSON.parse(raw);
    } catch {
      return null;
    }
  }

  function loadAccountState(account) {
    if (!account) return defaultState();
    try {
      const raw = localStorage.getItem(ACCOUNT_DATA_PREFIX + account.id);
      if (!raw) {
        const fresh = defaultState();
        fresh.name = account.name || "Friend";
        fresh.onboardingCompleted = true;
        return fresh;
      }
      const norm = normalizeState(JSON.parse(raw));
      if (!norm.name) norm.name = account.name || "Friend";
      return norm;
    } catch {
      const fresh = defaultState();
      fresh.name = account.name || "Friend";
      fresh.onboardingCompleted = true;
      return fresh;
    }
  }

  let currentAccount = getActiveAccount();
  let state = currentAccount ? loadAccountState(currentAccount) : defaultState();
  let authMode = loadAccounts().length > 0 ? "login" : "signup";
  let activeTab = "home";
  let isAiThinking = false;
  let chatRequestId = 0;
  let isListening = false;
  let activeRecognition = null;
  let speakingIndex = null;
  let lastAiError = null;
  let fallbackCounter = 0;
  let toastTimer = null;
  let activeIntroSession = 0;
  let introCleanupTimer = null;

  const introRoot = document.getElementById("intro-root");
  const appRoot = document.getElementById("app");
  const modalRoot = document.getElementById("modal-root");
  const toastRoot = document.getElementById("toast-root");
  const navWrap = document.querySelector(".bottom-nav-wrap");

  function resolvedTheme() {
    if (state.themeMode === "dark" || state.themeMode === "light") return state.themeMode;
    return window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
  }

  function saveState() {
    if (!currentAccount) return;
    try {
      localStorage.setItem(ACCOUNT_DATA_PREFIX + currentAccount.id, JSON.stringify(state));
    } catch {
      showToast("Storage is full on this browser.");
    }
  }

  function applyPreferences() {
    const theme = resolvedTheme();
    document.documentElement.setAttribute("data-theme", theme);
    document.documentElement.setAttribute("data-font", state.fontSize);
    document.documentElement.setAttribute("data-motion", state.reducedMotion ? "reduced" : "full");
    const metaTheme = document.querySelector('meta[name="theme-color"]');
    if (metaTheme) metaTheme.setAttribute("content", theme === "dark" ? "#131314" : "#ffffff");
  }

  function showToast(message) {
    toastRoot.textContent = message;
    toastRoot.className = "toast";
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toastRoot.classList.add("hidden"), 2600);
  }

  function el(tag, attrs = {}, children = []) {
    const node = document.createElement(tag);
    Object.entries(attrs).forEach(([k, v]) => {
      if (v === undefined || v === null) return;
      if (k === "className") node.className = v;
      else if (k === "text") node.textContent = v;
      else if (k === "style") node.setAttribute("style", v);
      else if (k.startsWith("on") && typeof v === "function") {
        node.addEventListener(k.slice(2).toLowerCase(), v);
      } else {
        node.setAttribute(k, String(v));
      }
    });
    (Array.isArray(children) ? children : [children]).forEach((child) => {
      if (child === null || child === undefined) return;
      if (typeof child === "string") node.appendChild(document.createTextNode(child));
      else node.appendChild(child);
    });
    return node;
  }

  function formatTime(hhmm) {
    const [hRaw, mRaw] = String(hhmm || "08:00").split(":");
    const h = Math.max(0, Math.min(23, Number(hRaw) || 0));
    const m = Math.max(0, Math.min(59, Number(mRaw) || 0));
    return `${h % 12 === 0 ? 12 : h % 12}:${String(m).padStart(2, "0")} ${h >= 12 ? "PM" : "AM"}`;
  }

  function getTakenSet() {
    const arr = state.takenByDate[todayKey()];
    return new Set(Array.isArray(arr) ? arr : []);
  }

  function toggleTaken(medId) {
    const key = todayKey();
    const set = getTakenSet();
    if (set.has(medId)) set.delete(medId);
    else set.add(medId);
    state.takenByDate[key] = Array.from(set);
    saveState();
    render();
  }

  function sortedMeds() {
    return [...state.medicines].sort((a, b) => String(a.time || "08:00").localeCompare(String(b.time || "08:00")));
  }

  function getGreeting() {
    const hr = new Date().getHours();
    if (hr < 12) return "Good morning";
    if (hr < 17) return "Good afternoon";
    return "Good evening";
  }

  function stopSpeaking(silent = false) {
    if ("speechSynthesis" in window) window.speechSynthesis.cancel();
    if (speakingIndex !== null) {
      speakingIndex = null;
      if (!silent) render();
    }
  }

  function toggleSpeak(idx, text) {
    if (!("speechSynthesis" in window)) {
      showToast("Read-aloud is not supported in this browser.");
      return;
    }
    if (speakingIndex === idx) {
      stopSpeaking();
      return;
    }
    window.speechSynthesis.cancel();
    const utter = new SpeechSynthesisUtterance(String(text || "").slice(0, 1500));
    utter.lang = state.language === "hinglish" ? "en-IN" : "en-US";
    utter.rate = 0.95;
    utter.pitch = 1.0;
    utter.onend = () => { speakingIndex = null; render(); };
    utter.onerror = () => { speakingIndex = null; render(); };
    speakingIndex = idx;
    window.speechSynthesis.speak(utter);
    render();
  }

  function stopListening(silent = false) {
    const wasListening = isListening || Boolean(activeRecognition);
    if (activeRecognition) {
      try { activeRecognition.stop(); } catch {}
      activeRecognition = null;
    }
    isListening = false;
    if (wasListening && !silent) render();
  }

  function startVoiceInput(onText) {
    const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SR) {
      showToast("Voice input works best in Chrome or Edge.");
      return;
    }
    stopSpeaking();
    const recognition = new SR();
    activeRecognition = recognition;
    recognition.lang = state.language === "hinglish" ? "en-IN" : (navigator.language || "en-US");
    recognition.interimResults = false;
    recognition.maxAlternatives = 1;
    isListening = true;
    render();
    recognition.onresult = (event) => {
      const spoken = event.results?.[0]?.[0]?.transcript?.trim() || "";
      isListening = false;
      activeRecognition = null;
      render();
      if (spoken) onText(spoken);
    };
    recognition.onerror = () => {
      isListening = false;
      activeRecognition = null;
      render();
      showToast("Awaz saaf nahi aayi — phir se try karo.");
    };
    recognition.onend = () => {
      if (isListening) {
        isListening = false;
        activeRecognition = null;
        render();
      }
    };
    try {
      recognition.start();
    } catch {
      isListening = false;
      activeRecognition = null;
      render();
      showToast("Microphone busy hai. Phir try karo.");
    }
  }

  function isLiveAiConfigured() {
    return cleanApiKeyInput(state.geminiApiKey).length >= 20;
  }

  function buildSystemPrompt() {
    const langInstruction = state.language === "hinglish"
      ? "Reply warmly in natural Hinglish (Hindi written in English/Roman letters) unless the user asks in pure English."
      : "Reply warmly in clear, simple English unless the user writes in Hinglish/Hindi (then mirror their language).";
    return (
      "You are HEMIA, one calm, smart, friendly AI health & medicine companion for adults aged 40+. " +
      langInstruction + " " +
      "You help seamlessly with Health Info (lab terms, BP, HbA1c, cholesterol, symptoms), Medicine Guidance (before/with/after food timing, routine tips — never prescribe or alter doses), Daily Wellness (walking, hydration, sleep, balanced meals), and Everyday Q&A. " +
      "Keep replies clear, well-structured, concise (usually under 160 words), and easy to scan. Remind users to consult a qualified doctor for personal diagnosis or treatment when relevant."
    );
  }

  function sanitizeGeminiHistory(history) {
    const cleaned = [];
    (Array.isArray(history) ? history : []).slice(-10).forEach((m) => {
      const text = String(m?.text || "").trim().slice(0, 1200);
      if (!text) return;
      const role = m?.role === "user" ? "user" : "model";
      if (cleaned.length === 0 && role === "model") return;
      const prev = cleaned[cleaned.length - 1];
      if (prev && prev.role === role) {
        prev.parts[0].text = `${prev.parts[0].text}\n${text}`.slice(0, 2000);
      } else {
        cleaned.push({ role, parts: [{ text }] });
      }
    });
    if (cleaned.length > 0 && cleaned[cleaned.length - 1].role === "user") {
      cleaned.pop();
    }
    return cleaned;
  }

  async function callGeminiModel(model, payload, apiKey) {
    const res = await fetch(`https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "x-goog-api-key": apiKey
      },
      body: JSON.stringify(payload)
    });
    if (!res.ok) {
      let detail = `HTTP ${res.status}`;
      try {
        const errJson = await res.json();
        detail = errJson?.error?.message || detail;
      } catch {}
      const err = new Error(detail);
      err.status = res.status;
      throw err;
    }
    const data = await res.json();
    const parts = data?.candidates?.[0]?.content?.parts;
    const text = Array.isArray(parts)
      ? parts.filter((p) => !p.thought).map((p) => p.text || "").join("").trim()
      : "";
    if (!text) {
      const finish = data?.candidates?.[0]?.finishReason || data?.promptFeedback?.blockReason || "no text";
      throw new Error(`Empty response from Gemini (${finish})`);
    }
    return text;
  }

  function parseGeminiVersion(name) {
    const m = String(name || "").match(/gemini-(\d+)(?:\.(\d+))?/i);
    if (!m) return 0;
    return Number(m[1]) * 100 + Number(m[2] || 0);
  }

  function extractSuggestedModel(errMsg) {
    const m = String(errMsg || "").match(/use\s+(?:models\/)?(gemini-[a-z0-9.\-]+)/i);
    return m ? m[1] : "";
  }

  async function discoverGeminiModels(apiKey) {
    const res = await fetch("https://generativelanguage.googleapis.com/v1beta/models", {
      method: "GET",
      headers: { "x-goog-api-key": apiKey }
    });
    if (!res.ok) {
      let detail = `HTTP ${res.status}`;
      try {
        const errJson = await res.json();
        detail = errJson?.error?.message || detail;
      } catch {}
      const err = new Error(detail);
      err.status = res.status;
      throw err;
    }
    const data = await res.json();
    const skip = /(embedding|imagen|tts|audio|live|image|veo|lyria|robotics|computer-use|aqa)/i;
    const models = (Array.isArray(data?.models) ? data.models : [])
      .filter((m) => Array.isArray(m.supportedGenerationMethods) && m.supportedGenerationMethods.includes("generateContent"))
      .map((m) => String(m.name || "").replace(/^models\//, ""))
      .filter((name) => name.includes("gemini") && !skip.test(name));

    return models.sort((a, b) => {
      const va = parseGeminiVersion(a);
      const vb = parseGeminiVersion(b);
      if (vb !== va) return vb - va;
      const score = (n) =>
        (n.includes("flash-lite") ? 4 : n.includes("flash") ? 3 : 1) -
        (/(preview|exp)/i.test(n) ? 0.5 : 0);
      return score(b) - score(a);
    });
  }

  function friendlyGeminiError(err) {
    const msg = String(err?.message || "Connection failed.");
    if (/api[_ ]?key.*invalid|api_key_invalid|invalid api key/i.test(msg)) {
      return "API key galat hai. Google AI Studio se nayi key copy karke dubara paste karo.";
    }
    if (/403|permission|referrer|restriction|blocked/i.test(msg)) {
      return `Key blocked hai (${msg}). Google AI Studio mein Key Restrictions hata kar "None" karo.`;
    }
    if (/429|quota|rate|exhausted/i.test(msg)) {
      return "Free limit poori ho gayi hai. Thodi der baad try karo ya nayi key use karo.";
    }
    if (/failed to fetch|networkerror|load failed/i.test(msg)) {
      return "Internet ya Google API connect nahi ho paa raha. Connection check karke Retry karo.";
    }
    return msg;
  }

  async function tryGeminiModel(model, baseSystem, baseContents, apiKey) {
    const useFastConfig = /^gemini-2\.5-flash$/i.test(model);
    const generationConfig = useFastConfig
      ? { temperature: 0.7, maxOutputTokens: 1024, thinkingConfig: { thinkingBudget: 0 } }
      : { temperature: 0.7, maxOutputTokens: 1024 };
    try {
      return await callGeminiModel(model, { systemInstruction: baseSystem, contents: baseContents, generationConfig }, apiKey);
    } catch (e) {
      if (useFastConfig && /thinking/i.test(e.message || "")) {
        return await callGeminiModel(
          model,
          { systemInstruction: baseSystem, contents: baseContents, generationConfig: { temperature: 0.7, maxOutputTokens: 1024 } },
          apiKey
        );
      }
      throw e;
    }
  }

  async function requestLiveAiReply(history, userPrompt, keyOverride = null) {
    const apiKey = cleanApiKeyInput(keyOverride !== null ? keyOverride : state.geminiApiKey);
    if (apiKey.length < 20) {
      throw new Error("Please paste a valid Gemini API key first.");
    }
    const recent = sanitizeGeminiHistory(history);
    const baseContents = [...recent, { role: "user", parts: [{ text: userPrompt }] }];
    const baseSystem = { parts: [{ text: buildSystemPrompt() }] };

    const tried = new Set();
    const queue = [
      state.geminiModel,
      "gemini-3.5-flash-lite",
      "gemini-3.5-flash",
      "gemini-3.0-flash",
      "gemini-2.5-flash-lite",
      "gemini-2.5-flash"
    ].filter(Boolean);

    let lastErr = null;
    while (queue.length > 0) {
      const model = queue.shift();
      if (!model || tried.has(model)) continue;
      tried.add(model);
      try {
        const text = await tryGeminiModel(model, baseSystem, baseContents, apiKey);
        if (keyOverride === null && state.geminiModel !== model) {
          state.geminiModel = model;
          saveState();
        }
        return { text, model };
      } catch (e) {
        lastErr = e;
        if (e.status === 401 || e.status === 403 || /api[_ ]?key.*invalid|api_key_invalid/i.test(e.message || "")) {
          throw e;
        }
        const suggested = extractSuggestedModel(e.message);
        if (suggested && !tried.has(suggested)) {
          queue.unshift(suggested);
        }
      }
    }

    // Fallback: auto-discover newest generateContent models available for this key and try them one by one
    try {
      const discoveredList = await discoverGeminiModels(apiKey);
      for (const model of discoveredList.slice(0, 8)) {
        if (tried.has(model)) continue;
        tried.add(model);
        try {
          const text = await tryGeminiModel(model, baseSystem, baseContents, apiKey);
          if (keyOverride === null) {
            state.geminiModel = model;
            saveState();
          }
          return { text, model };
        } catch (e) {
          lastErr = e;
          if (e.status === 401 || e.status === 403 || /api[_ ]?key.*invalid|api_key_invalid/i.test(e.message || "")) {
            throw e;
          }
        }
      }
    } catch (discoverErr) {
      if (!lastErr) lastErr = discoverErr;
    }

    throw lastErr || new Error("No working Gemini model found for this API key.");
  }

  function makeApiKeyForm(onSuccess, showDisconnect = false) {
    let visible = false;
    const keyInput = el("input", {
      type: "password",
      value: state.geminiApiKey,
      placeholder: "Paste your Gemini API key here",
      maxlength: "160",
      autocomplete: "off",
      autocapitalize: "none",
      spellcheck: "false",
      "aria-label": "Gemini API key"
    });

    const toggleEyeBtn = el("button", {
      type: "button",
      className: "btn secondary",
      style: "min-height:48px; padding:0 12px; font-size:0.8rem;",
      text: "Show",
      onClick: () => {
        visible = !visible;
        keyInput.type = visible ? "text" : "password";
        toggleEyeBtn.textContent = visible ? "Hide" : "Show";
      }
    });

    const pasteBtn = el("button", {
      type: "button",
      className: "btn secondary",
      style: "min-height:48px; padding:0 12px; font-size:0.8rem;",
      text: "Paste",
      onClick: async () => {
        try {
          if (!navigator.clipboard || !navigator.clipboard.readText) {
            showToast("Input par long-press karke Paste karo.");
            keyInput.focus();
            return;
          }
          const clip = await navigator.clipboard.readText();
          const cleaned = cleanApiKeyInput(clip);
          if (!cleaned) {
            showToast("Clipboard khali hai. Pehle key copy karo.");
            return;
          }
          keyInput.value = cleaned;
          showToast("Key pasted! Ab Connect dabao.");
        } catch {
          showToast("Input par long-press karke Paste karo.");
          keyInput.focus();
        }
      }
    });

    const statusBox = el("div", {
      className: lastAiError ? "error-note" : "hidden",
      text: lastAiError || ""
    });

    const connectBtn = el("button", {
      type: "button",
      className: "btn grow",
      text: "Connect Gemini"
    });

    connectBtn.onclick = async () => {
      const cleanKey = cleanApiKeyInput(keyInput.value);
      keyInput.value = cleanKey;
      if (cleanKey.length < 20) {
        statusBox.className = "error-note";
        statusBox.textContent = "Poori Gemini API key paste karo (Google AI Studio se).";
        return;
      }

      connectBtn.disabled = true;
      connectBtn.textContent = "Connecting…";
      statusBox.className = "hidden";
      statusBox.textContent = "";

      try {
        const res = await requestLiveAiReply([], "Reply with just OK.", cleanKey);
        state.geminiApiKey = cleanKey;
        state.geminiModel = res.model;
        lastAiError = null;
        saveState();
        showToast("Gemini Live connected!");
        if (onSuccess) onSuccess();
        else render();
      } catch (err) {
        connectBtn.disabled = false;
        connectBtn.textContent = "Connect Gemini";
        statusBox.className = "error-note";
        statusBox.textContent = friendlyGeminiError(err);
      }
    };

    keyInput.addEventListener("keydown", (e) => {
      if (e.key === "Enter") {
        e.preventDefault();
        connectBtn.click();
      }
    });

    return el("div", { className: "stack-sm" }, [
      el("a", {
        href: "https://aistudio.google.com/apikey",
        target: "_blank",
        rel: "noopener noreferrer",
        className: "link-btn",
        style: "width:fit-content;"
      }, [
        iconSvg("external", "ic-sm", "currentColor"),
        el("span", { text: "1. Get Free Gemini API Key" })
      ]),
      el("div", { className: "field" }, [
        el("label", { text: "2. Paste API Key (sirf tumhare browser mein save hogi)" }),
        el("div", { className: "row", style: "gap:6px;" }, [
          el("div", { className: "grow" }, keyInput),
          pasteBtn,
          toggleEyeBtn
        ])
      ]),
      statusBox,
      el("div", { className: "row" }, [
        showDisconnect && isLiveAiConfigured()
          ? el("button", {
              type: "button",
              className: "btn secondary",
              text: "Remove Key",
              onClick: () => {
                state.geminiApiKey = "";
                state.geminiModel = "";
                lastAiError = null;
                saveState();
                showToast("API key removed");
                if (onSuccess) onSuccess();
                else render();
              }
            })
          : null,
        connectBtn
      ])
    ]);
  }

  function openLiveAiModal() {
    const closeModal = () => {
      modalRoot.textContent = "";
      modalRoot.classList.add("hidden");
    };

    const sheet = el("div", { className: "card featured modal-sheet stack" }, [
      el("div", { className: "row-between" }, [
        el("div", { className: "row", style: "gap:10px;" }, [
          geminiSparkle(false, false),
          el("h2", { text: "Connect Gemini Live" })
        ]),
        el("button", { type: "button", className: "icon-btn", "aria-label": "Close", onClick: closeModal }, iconSvg("close", "ic-sm", "currentColor"))
      ]),
      el("p", {
        className: "muted",
        text: "Koi proxy server nahi chahiye — sirf apni free Gemini API key paste karo aur real Gemini AI seedha chalega."
      }),
      makeApiKeyForm(() => {
        closeModal();
        render();
      }, true)
    ]);

    modalRoot.textContent = "";
    modalRoot.className = "modal-backdrop";
    modalRoot.appendChild(sheet);
    modalRoot.onclick = (e) => { if (e.target === modalRoot) closeModal(); };
  }

  function makeDisclaimer(compact = false) {
    return el("div", { className: "disclaimer" }, [
      iconSvg("shield", "ic-sm", "var(--accent)"),
      el("span", { text: compact ? "Supports users — does not replace doctors or professional medical advice." : DISCLAIMER })
    ]);
  }

  function makeProgressRing(percent, taken, total) {
    const r = 42;
    const c = 2 * Math.PI * r;
    const offset = c * (1 - Math.max(0, Math.min(100, percent)) / 100);
    const svg = document.createElementNS(SVG_NS, "svg");
    svg.setAttribute("width", "104");
    svg.setAttribute("height", "104");
    svg.setAttribute("viewBox", "0 0 104 104");

    const track = document.createElementNS(SVG_NS, "circle");
    track.setAttribute("class", "ring-track");
    track.setAttribute("cx", "52");
    track.setAttribute("cy", "52");
    track.setAttribute("r", String(r));

    const prog = document.createElementNS(SVG_NS, "circle");
    prog.setAttribute("class", "ring-progress");
    prog.setAttribute("cx", "52");
    prog.setAttribute("cy", "52");
    prog.setAttribute("r", String(r));
    prog.setAttribute("stroke-dasharray", String(c));
    prog.setAttribute("stroke-dashoffset", String(offset));

    svg.appendChild(track);
    svg.appendChild(prog);

    return el("div", { className: "ring-wrap", "aria-label": `${percent} percent complete` }, [
      svg,
      el("div", { className: "ring-label" }, [
        el("div", { className: "ring-pct", text: `${percent}%` }),
        el("div", { className: "subtle", text: total > 0 ? `${taken}/${total}` : "0 meds" })
      ])
    ]);
  }

  function playIntroSplash() {
    if (!introRoot) return;
    const sessionId = ++activeIntroSession;
    if (introCleanupTimer) {
      clearTimeout(introCleanupTimer);
      introCleanupTimer = null;
    }
    introRoot.textContent = "";
    introRoot.className = "intro-splash";

    const fullTitle = "Hi, I'm HEMIA";
    const typedEl = el("span", { text: "" });
    const cursorEl = el("span", { className: "intro-cursor", "aria-hidden": "true" });
    const creditEl = el("p", { className: "intro-credit" }, [
      document.createTextNode("Created by "),
      el("strong", { text: "Muhammad Irfan" })
    ]);
    const subEl = el("p", {
      className: "intro-sub",
      text: "Your calm AI health & medicine companion"
    });

    let finished = false;
    let typeTimer = null;
    let autoTimer = null;

    const dismiss = () => {
      if (finished || sessionId !== activeIntroSession) return;
      finished = true;
      if (typeTimer) clearTimeout(typeTimer);
      if (autoTimer) clearTimeout(autoTimer);
      introRoot.classList.add("leaving");
      introCleanupTimer = setTimeout(() => {
        if (sessionId !== activeIntroSession) return;
        introRoot.className = "hidden";
        introRoot.textContent = "";
        introCleanupTimer = null;
      }, 540);
    };

    const skipBtn = el("button", {
      type: "button",
      className: "intro-skip",
      text: "Continue",
      onClick: dismiss
    });

    introRoot.appendChild(el("div", { className: "intro-glow", "aria-hidden": "true" }));
    introRoot.appendChild(
      el("div", { className: "intro-content" }, [
        el("div", { className: "intro-spark-wrap" }, geminiSparkle(true, false)),
        el("h1", { className: "intro-title gemini-gradient-text" }, [typedEl, cursorEl]),
        creditEl,
        subEl
      ])
    );
    introRoot.appendChild(skipBtn);

    const reduce =
      state.reducedMotion ||
      (window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches);

    if (reduce) {
      typedEl.textContent = fullTitle;
      cursorEl.classList.add("done");
      creditEl.classList.add("show");
      subEl.classList.add("show");
      autoTimer = setTimeout(dismiss, 2200);
      return;
    }

    let idx = 0;
    const step = () => {
      if (finished || sessionId !== activeIntroSession) return;
      idx += 1;
      typedEl.textContent = fullTitle.slice(0, idx);
      if (idx < fullTitle.length) {
        typeTimer = setTimeout(step, 75);
      } else {
        setTimeout(() => {
          if (sessionId === activeIntroSession) cursorEl.classList.add("done");
        }, 300);
        creditEl.classList.add("show");
        subEl.classList.add("show");
        autoTimer = setTimeout(dismiss, 1850);
      }
    };
    typeTimer = setTimeout(step, 380);
  }

  function renderAuthScreen() {
    const isSignup = authMode === "signup";
    const nameInput = el("input", {
      type: "text",
      placeholder: "e.g., Muhammad Irfan",
      maxlength: "60",
      autocomplete: "name",
      "aria-label": "Full name"
    });
    const emailInput = el("input", {
      type: "email",
      placeholder: "name@example.com",
      maxlength: "120",
      autocomplete: "email",
      autocapitalize: "none",
      spellcheck: "false",
      "aria-label": "Email address"
    });
    let nameTouched = false;
    nameInput.addEventListener("input", () => { nameTouched = true; });
    emailInput.addEventListener("blur", () => {
      if (!isSignup || nameTouched || nameInput.value.trim()) return;
      const suggested = suggestNameFromEmail(emailInput.value);
      if (suggested) {
        nameInput.value = suggested;
      }
    });
    const passInput = el("input", {
      type: "password",
      placeholder: isSignup ? "Create password (min 6 chars)" : "Enter your password",
      maxlength: "128",
      autocomplete: isSignup ? "new-password" : "current-password",
      "aria-label": "Password"
    });
    let showPass = false;
    const togglePassBtn = el("button", {
      type: "button",
      className: "btn secondary",
      style: "min-height:46px; padding:0 12px; font-size:0.8rem;",
      text: "Show",
      onClick: () => {
        showPass = !showPass;
        passInput.type = showPass ? "text" : "password";
        togglePassBtn.textContent = showPass ? "Hide" : "Show";
      }
    });

    const errBox = el("div", { className: "hidden", role: "alert" });
    const submitBtn = el("button", {
      type: "button",
      className: "btn full",
      text: isSignup ? "Create Account & Save Data" : "Log In to HEMIA"
    });

    const showErr = (msg) => {
      errBox.className = "error-note";
      errBox.textContent = msg;
    };

    const handleSubmit = async () => {
      const email = emailInput.value.trim().toLowerCase();
      const password = passInput.value;
      const fullName = nameInput.value.trim().slice(0, 60);

      if (isSignup && fullName.length < 2) {
        showErr("Apna poora naam daalo.");
        return;
      }
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        showErr("Valid email address daalo (e.g. name@gmail.com).");
        return;
      }
      if (password.length < 6) {
        showErr("Password kam se kam 6 characters ka hona chahiye.");
        return;
      }
      if (!window.crypto || !crypto.subtle) {
        showErr("Secure login HTTPS browser par kaam karta hai.");
        return;
      }

      submitBtn.disabled = true;
      submitBtn.textContent = isSignup ? "Creating account…" : "Logging in…";
      errBox.className = "hidden";

      try {
        const accounts = loadAccounts();
        if (isSignup) {
          if (accounts.some((a) => a.email === email)) {
            submitBtn.disabled = false;
            submitBtn.textContent = "Create Account & Save Data";
            showErr("Yeh email pehle se registered hai. Log In par jao.");
            return;
          }
          const saltHex = randomSaltHex();
          const hashHex = await hashPassword(password, saltHex);
          const account = {
            id: `acc_${Date.now()}_${Math.random().toString(36).slice(2, 8)}`,
            name: fullName,
            email,
            saltHex,
            hashHex,
            createdAt: new Date().toISOString()
          };
          const legacyRaw = accounts.length === 0 ? loadLegacyRawState() : null;
          const initialData = legacyRaw ? normalizeState(legacyRaw) : defaultState();
          initialData.name = fullName;
          initialData.onboardingCompleted = true;

          accounts.push(account);
          saveAccounts(accounts);
          currentAccount = account;
          state = initialData;
          setActiveSession(account.id);
          saveState();
          if (legacyRaw) {
            try { localStorage.removeItem(STORAGE_KEY); } catch {}
          }
          lastAiError = null;
          activeTab = "home";
          try { localStorage.setItem(LAST_TAB_KEY, activeTab); } catch {}
          showToast(`Welcome, ${fullName}! Data saved.`);
          render();
          window.scrollTo({ top: 0 });
        } else {
          const found = accounts.find((a) => a.email === email);
          if (!found) {
            submitBtn.disabled = false;
            submitBtn.textContent = "Log In to HEMIA";
            showErr("Is email se koi account nahi mila. Pehle Sign Up karo.");
            return;
          }
          if (found.provider === "google" && !found.hashHex) {
            submitBtn.disabled = false;
            submitBtn.textContent = "Log In to HEMIA";
            showErr("Yeh Google account hai. Upar 'Continue with Google' button se login karo.");
            return;
          }
          const checkHash = await hashPassword(password, found.saltHex);
          if (!constantTimeEqual(checkHash, found.hashHex)) {
            submitBtn.disabled = false;
            submitBtn.textContent = "Log In to HEMIA";
            showErr("Password galat hai. Dubara try karo.");
            return;
          }
          currentAccount = found;
          setActiveSession(found.id);
          state = loadAccountState(found);
          lastAiError = null;
          activeTab = "home";
          try { localStorage.setItem(LAST_TAB_KEY, activeTab); } catch {}
          showToast(`Welcome back, ${state.name || found.name}!`);
          render();
          window.scrollTo({ top: 0 });
        }
      } catch (e) {
        submitBtn.disabled = false;
        submitBtn.textContent = isSignup ? "Create Account & Save Data" : "Log In to HEMIA";
        showErr(e?.message || "Something went wrong. Please retry.");
      }
    };

    submitBtn.onclick = handleSubmit;
    [nameInput, emailInput, passInput].forEach((inp) => {
      inp.addEventListener("keydown", (e) => {
        if (e.key === "Enter") {
          e.preventDefault();
          handleSubmit();
        }
      });
    });

    const hasGoogleClient = Boolean(getGoogleClientId());
    const gisSlot = hasGoogleClient ? el("div", { className: "gis-slot" }) : null;
    if (gisSlot) {
      requestAnimationFrame(() => mountGoogleSignInButton(gisSlot));
    }

    return el("div", { className: "auth-screen" }, [
      el("div", { className: "auth-brand stagger" }, [
        geminiSparkle(true, false),
        el("h1", { className: "gemini-gradient-text", text: "HEMIA" }),
        el("p", { className: "auth-creator", text: "Created by Muhammad Irfan" })
      ]),
      el("div", { className: "card featured stack auth-card stagger stagger-1" }, [
        hasGoogleClient
          ? gisSlot
          : el("button", {
              type: "button",
              className: "google-setup-btn",
              onClick: openGoogleSetupModal
            }, [
              el("span", { className: "google-badge-g", "aria-hidden": "true", text: "G" }),
              el("span", { text: "Enable Real Google Sign-In" })
            ]),
        el("div", { className: "auth-divider", text: "or email" }),
        el("div", { className: "auth-tabs", role: "tablist" }, [
          el("button", {
            type: "button",
            role: "tab",
            "aria-selected": isSignup ? "true" : "false",
            className: `auth-tab ${isSignup ? "active" : ""}`,
            text: "Sign Up",
            onClick: () => { authMode = "signup"; render(); }
          }),
          el("button", {
            type: "button",
            role: "tab",
            "aria-selected": !isSignup ? "true" : "false",
            className: `auth-tab ${!isSignup ? "active" : ""}`,
            text: "Log In",
            onClick: () => { authMode = "login"; render(); }
          })
        ]),
        isSignup
          ? el("div", { className: "field" }, [el("label", { text: "Full Name (auto-fills from Google/email)" }), nameInput])
          : null,
        el("div", { className: "field" }, [el("label", { text: "Email Address" }), emailInput]),
        el("div", { className: "field" }, [
          el("label", { text: "Password" }),
          el("div", { className: "row", style: "gap:6px;" }, [
            el("div", { className: "grow" }, passInput),
            togglePassBtn
          ])
        ]),
        errBox,
        submitBtn
      ]),
      el("p", {
        className: "auth-note stagger stagger-2",
        text: "Google se sign up karne par aapka real naam, email aur photo automatically save ho jata hai. Saara data is browser mein safely saved rehta hai."
      }),
      makeDisclaimer(true)
    ]);
  }

  function formatPrettyDate() {
    try {
      return new Date().toLocaleDateString(undefined, { weekday: "long", day: "numeric", month: "short" });
    } catch {
      return todayKey();
    }
  }

  function timeToMinutes(hhmm) {
    const [h, m] = String(hhmm || "08:00").split(":").map(Number);
    return (Number.isFinite(h) ? h : 8) * 60 + (Number.isFinite(m) ? m : 0);
  }

  function currentMinutes() {
    const d = new Date();
    return d.getHours() * 60 + d.getMinutes();
  }

  function pickSmartNextMed(meds, taken) {
    const pending = meds.filter((m) => !taken.has(m.id));
    if (pending.length === 0) return { med: null, status: "done" };
    const nowMin = currentMinutes();
    const upcoming = pending.find((m) => timeToMinutes(m.time) >= nowMin);
    if (upcoming) return { med: upcoming, status: timeToMinutes(upcoming.time) - nowMin <= 30 ? "due" : "next" };
    return { med: pending[0], status: "due" };
  }

  function detectMessageLanguage(text) {
    const q = String(text || "").toLowerCase();
    const hinglishHints = [
      "hai", "hain", "kya", "kaise", "kaisa", "kaisi", "karo", "karna", "nahi", "nhi",
      "mera", "meri", "mere", "tum", "aap", "aaj", "abhi", "mujhe", "batao", "bata",
      "chahiye", "dawai", "dawa", "paani", "pani", "neend", "khana", "khane", "pehle",
      "baad", "dard", "bukhar", "sar", "pet", "subah", "shaam", "raat", "bhai", "yaar",
      "hinglish", "hindi", "mein", "theek", "acha", "achha", "kab", "kitna", "kitni", "kyu", "kyun"
    ];
    const words = q.split(/[^a-z0-9]+/).filter(Boolean);
    const matches = words.filter((w) => hinglishHints.includes(w)).length;
    if (matches >= 1) return "hinglish";
    if (/\benglish\b/.test(q) && words.length <= 6) return "english";
    if (words.length >= 3) return "english";
    return state.language;
  }

  function renderHome() {
    const meds = sortedMeds();
    const taken = getTakenSet();
    const takenCount = meds.filter((m) => taken.has(m.id)).length;
    const pct = meds.length > 0 ? Math.round((takenCount / meds.length) * 100) : 0;
    const { med: nextMed, status: nextStatus } = pickSmartNextMed(meds, taken);
    const isDarkNow = resolvedTheme() === "dark";
    const live = isLiveAiConfigured();

    const firstPrompts = (state.language === "hinglish" ? STARTER_CARDS_HI : STARTER_CARDS_EN).slice(0, 3);

    const nextRow = meds.length === 0
      ? el("div", { className: "next-dose-inline", onClick: () => openMedModal(null) }, [
          el("div", { className: "grow" }, [
            el("span", { className: "status-kicker", text: "Schedule" }),
            el("h3", { text: "Add your first medicine" }),
            el("p", { className: "subtle", text: "Automatically tracks daily timing and progress." })
          ]),
          el("span", { className: "icon-btn bordered", "aria-hidden": "true" }, iconSvg("plus", "ic-sm", "var(--accent)"))
        ])
      : nextMed
        ? el("div", { className: "next-dose-inline", onClick: () => switchTab("schedule") }, [
            el("div", { className: "grow" }, [
              el("span", {
                className: `status-kicker ${nextStatus === "due" ? "due" : ""}`,
                text: nextStatus === "due" ? "Due now" : "Up next"
              }),
              el("h3", { text: nextMed.name }),
              el("p", { className: "subtle", text: `${nextMed.dosage} · ${formatTime(nextMed.time)} · ${nextMed.meal}` })
            ]),
            el("button", {
              type: "button",
              className: "check-circle",
              "aria-label": `Mark ${nextMed.name} taken`,
              onClick: (e) => {
                e.stopPropagation();
                toggleTaken(nextMed.id);
              }
            }, iconSvg("check", "ic", "currentColor"))
          ])
        : el("div", { className: "next-dose-inline", onClick: () => switchTab("schedule") }, [
            el("div", { className: "grow" }, [
              el("span", { className: "status-kicker done", text: "All done" }),
              el("h3", { text: "Every dose completed today" }),
              el("p", { className: "subtle", text: "Resets automatically tomorrow." })
            ]),
            iconSvg("check", "ic", "var(--med-accent)")
          ]);

    return el("div", { className: "stack" }, [
      el("header", { className: "studio-head stagger" }, [
        el("div", {}, [
          el("p", { className: "studio-date", text: formatPrettyDate() }),
          el("h1", { text: `${getGreeting()}, ${(state.name || "Friend").split(" ")[0]}` })
        ]),
        el("button", {
          type: "button",
          className: "icon-btn",
          "aria-label": "Toggle light/dark theme",
          onClick: () => {
            state.themeMode = isDarkNow ? "light" : "dark";
            saveState();
            applyPreferences();
            render();
          }
        }, iconSvg(isDarkNow ? "sun" : "moon", "ic", "currentColor"))
      ]),

      // Single unified calm focus card
      el("section", { className: "summary-strip stagger stagger-1", "aria-label": "Daily summary" }, [
        el("div", { className: "summary-top" }, [
          makeProgressRing(pct, takenCount, meds.length),
          el("div", { className: "stack-sm grow" }, [
            el("h2", { text: "Today's Routine" }),
            el("p", {
              className: "muted",
              text: meds.length === 0
                ? "No doses scheduled yet."
                : takenCount === meds.length
                  ? `${takenCount}/${meds.length} taken — great consistency.`
                  : `${meds.length - takenCount} remaining of ${meds.length} doses.`
            })
          ])
        ]),
        el("div", { className: "summary-divider" }),
        nextRow
      ]),

      // Minimal Gemini-style Ask bar
      el("button", {
        type: "button",
        className: "ask-bar stagger stagger-2",
        onClick: () => switchTab("assistant")
      }, [
        geminiSparkle(false, false),
        el("span", {
          className: "grow",
          text: live ? "Ask HEMIA anything…" : "Connect Gemini AI & ask anything…"
        }),
        el("span", { className: "ask-bar-arrow", "aria-hidden": "true" }, iconSvg("arrowRight", "ic-sm", "currentColor"))
      ]),

      // Clean open hairline prompts (zero boxed card clutter)
      el("div", { className: "open-prompts stagger stagger-3" },
        firstPrompts.map((item) =>
          el("button", {
            type: "button",
            className: "open-prompt-row",
            onClick: () => {
              switchTab("assistant");
              if (isLiveAiConfigured()) sendChat(item.text);
            }
          }, [
            el("span", { className: "grow", text: item.text }),
            iconSvg("chevronRight", "ic-sm", "var(--ink-3)")
          ])
        )
      ),

      el("p", {
        className: "disclaimer-quiet",
        text: "HEMIA supports daily habits and does not replace professional medical advice."
      })
    ]);
  }

  function renderMedRow(m, isTaken) {
    const overdue = !isTaken && timeToMinutes(m.time) < currentMinutes();
    return el("div", { className: `list-row ${isTaken ? "taken-row" : ""}` }, [
      el("button", {
        type: "button",
        className: `check-circle ${isTaken ? "taken" : ""}`,
        "aria-label": isTaken ? `Mark ${m.name} pending` : `Mark ${m.name} taken`,
        onClick: () => toggleTaken(m.id)
      }, iconSvg("check", "ic", "currentColor")),
      el("div", { className: "grow", style: "cursor:pointer; min-width:0;", onClick: () => openMedModal(m) }, [
        el("div", { style: "display:flex; align-items:center; flex-wrap:wrap;" }, [
          el("h3", { className: `med-name ${isTaken ? "taken" : ""}`, text: m.name }),
          overdue ? el("span", { className: "pill-badge", text: "Due" }) : null
        ]),
        el("div", { className: "med-meta", text: `${m.dosage} · ${formatTime(m.time)} · ${m.meal}` }),
        m.notes ? el("p", { className: "subtle", text: m.notes, style: "margin-top:2px;" }) : null
      ]),
      el("button", {
        type: "button",
        className: "icon-btn",
        "aria-label": `Edit ${m.name}`,
        onClick: () => openMedModal(m)
      }, iconSvg("edit", "ic-sm", "currentColor"))
    ]);
  }

  function renderSchedule() {
    const meds = sortedMeds();
    const taken = getTakenSet();
    const pendingMeds = meds.filter((m) => !taken.has(m.id));
    const takenMeds = meds.filter((m) => taken.has(m.id));
    const pct = meds.length > 0 ? Math.round((takenMeds.length / meds.length) * 100) : 0;

    return el("div", { className: "stack" }, [
      el("header", { className: "studio-head" }, [
        el("div", {}, [
          el("p", { className: "studio-date", text: meds.length > 0 ? `${takenMeds.length} of ${meds.length} taken` : formatPrettyDate() }),
          el("h1", { text: "Medicines" })
        ]),
        el("button", {
          type: "button",
          className: "btn",
          style: "min-height:44px; padding:0 18px;",
          onClick: () => openMedModal(null)
        }, [iconSvg("plus", "ic-sm", "currentColor"), el("span", { text: "Add" })])
      ]),
      meds.length > 0
        ? el("div", { className: "progress-line", "aria-label": `${pct} percent completed` }, [
            el("div", { className: "progress-line-fill", style: `width:${pct}%;` })
          ])
        : null,
      meds.length === 0
        ? el("div", { className: "empty-open stagger" }, [
            el("img", { src: "./assets/empty-meds.jpg", alt: "No medicines scheduled illustration", className: "empty-art" }),
            el("h2", { text: "No medicines yet" }),
            el("p", { className: "muted", text: "Add daily doses once — HEMIA sorts upcoming and completed doses automatically.", style: "margin-top:6px;" }),
            el("button", {
              type: "button",
              className: "btn",
              style: "margin-top:18px;",
              onClick: () => openMedModal(null)
            }, [iconSvg("plus", "ic-sm", "currentColor"), el("span", { text: "Add Medicine" })])
          ])
        : null,
      pendingMeds.length > 0
        ? el("p", { className: "group-label", text: `Upcoming (${pendingMeds.length})` })
        : null,
      pendingMeds.length > 0
        ? el("div", { className: "list-group stagger" }, pendingMeds.map((m) => renderMedRow(m, false)))
        : null,
      takenMeds.length > 0
        ? el("p", { className: "group-label", text: `Completed (${takenMeds.length})` })
        : null,
      takenMeds.length > 0
        ? el("div", { className: "list-group stagger" }, takenMeds.map((m) => renderMedRow(m, true)))
        : null
    ]);
  }

  function renderGeminiChat() {
    const history = state.messages || [];
    const live = isLiveAiConfigured();
    const cards = state.language === "hinglish" ? STARTER_CARDS_HI : STARTER_CARDS_EN;

    const scrollArea = el("div", { className: "gemini-scroll", id: "gemini-scroll" });

    if (!live) {
      scrollArea.appendChild(
        el("div", { className: "gemini-welcome" }, [
          el("div", {}, [
            el("p", {
              className: "gemini-hello gemini-gradient-text",
              text: `Hello, ${state.name || "Friend"}`
            }),
            el("p", {
              className: "gemini-sub",
              text: "Real Gemini AI shuru karne ke liye sirf apni free API key lagao."
            })
          ]),
          el("div", { className: "card featured stack-sm", style: "width:100%;" }, [
            makeApiKeyForm(() => render(), false)
          ])
        ])
      );
    } else if (history.length === 0) {
      const grid = el("div", { className: "gemini-suggest-grid" });
      cards.forEach((c) => {
        grid.appendChild(
          el("button", {
            type: "button",
            className: "gemini-suggest-card",
            onClick: () => sendChat(c.text)
          }, [
            el("span", { text: c.text }),
            iconSvg(c.icon, "ic-sm", "var(--accent)")
          ])
        );
      });

      scrollArea.appendChild(
        el("div", { className: "gemini-welcome" }, [
          el("div", {}, [
            el("p", {
              className: "gemini-hello gemini-gradient-text",
              text: `Hello, ${state.name || "Friend"}`
            }),
            el("p", {
              className: "gemini-sub",
              text: state.language === "hinglish"
                ? "Aaj main aapki kya madad karoon?"
                : "How can I help you today?"
            })
          ]),
          grid
        ])
      );
    } else {
      history.forEach((msg, idx) => {
        if (msg.role === "user") {
          scrollArea.appendChild(el("div", { className: "g-msg-user", text: msg.text }));
        } else {
          const isSpeakingThis = speakingIndex === idx;
          scrollArea.appendChild(
            el("div", { className: "g-msg-model" }, [
              geminiSparkle(false, false),
              el("div", { className: "grow" }, [
                el("div", { className: "g-msg-body", text: msg.text }),
                el("div", { className: "g-msg-actions" }, [
                  el("button", {
                    type: "button",
                    className: "g-action-btn",
                    onClick: () => toggleSpeak(idx, msg.text)
                  }, [
                    iconSvg(isSpeakingThis ? "stop" : "speaker", "ic-sm", "currentColor"),
                    el("span", { text: isSpeakingThis ? "Stop" : "Listen" })
                  ]),
                  el("button", {
                    type: "button",
                    className: "g-action-btn",
                    onClick: () => {
                      if (navigator.clipboard) {
                        navigator.clipboard.writeText(msg.text).then(() => showToast("Copied")).catch(() => {});
                      }
                    }
                  }, [
                    iconSvg("copy", "ic-sm", "currentColor"),
                    el("span", { text: "Copy" })
                  ])
                ])
              ])
            ])
          );
        }
      });
    }

    if (isAiThinking) {
      scrollArea.appendChild(
        el("div", { className: "g-thinking" }, [
          geminiSparkle(false, true),
          el("span", { text: state.language === "hinglish" ? "Soch raha hoon…" : "Thinking…" })
        ])
      );
    }

    const input = el("input", {
      type: "text",
      placeholder: state.language === "hinglish" ? "HEMIA se kuch bhi poochho…" : "Ask HEMIA anything…",
      maxlength: "1000",
      "aria-label": "Ask HEMIA"
    });
    const submitCurrent = () => {
      const txt = input.value.trim();
      if (!txt || isAiThinking) return;
      input.value = "";
      sendChat(txt);
    };
    input.addEventListener("keydown", (e) => {
      if (e.key === "Enter") {
        e.preventDefault();
        submitCurrent();
      }
    });

    return el("div", { className: "gemini-chat" }, [
      // Pinned sleek top header
      el("header", { className: "gemini-topbar" }, [
        el("button", {
          type: "button",
          className: "icon-btn",
          "aria-label": "Back to Home",
          onClick: () => switchTab("home")
        }, iconSvg("back", "ic", "currentColor")),
        el("div", { className: "gemini-title-block" }, [
          el("div", { className: "gemini-title-row" }, [
            el("h2", { text: "HEMIA" }),
            el("button", {
              type: "button",
              className: `status-pill ${live ? "live" : ""}`,
              onClick: openLiveAiModal
            }, [
              el("span", { className: "status-dot" }),
              el("span", { text: live ? "Gemini Live" : "Add API Key" })
            ])
          ])
        ]),
        history.length > 0
          ? el("button", {
              type: "button",
              className: "icon-btn",
              "aria-label": "New chat",
              onClick: () => {
                chatRequestId += 1;
                isAiThinking = false;
                stopSpeaking(true);
                state.messages = [];
                lastAiError = null;
                saveState();
                render();
                showToast("New chat started");
              }
            }, iconSvg("trash", "ic-sm", "currentColor"))
          : el("button", {
              type: "button",
              className: "icon-btn",
              "aria-label": "Connect AI",
              onClick: openLiveAiModal
            }, iconSvg("key", "ic-sm", "currentColor"))
      ]),

      // Scrollable message stream
      scrollArea,

      // Listening bar
      isListening
        ? el("div", { className: "voice-bar" }, [
            el("div", { className: "voice-pulse" }, iconSvg("mic", "ic-sm", "currentColor")),
            el("div", { className: "grow" }, [
              el("h3", { text: state.language === "hinglish" ? "Sun raha hoon…" : "Listening…" }),
              el("p", { className: "subtle", text: state.language === "hinglish" ? "Bolne ke baad Stop dabao." : "Tap Stop when finished." })
            ]),
            el("button", {
              type: "button",
              className: "btn secondary",
              style: "min-height:38px; padding:0 14px; font-size:0.82rem;",
              text: "Stop",
              onClick: stopListening
            })
          ])
        : null,

      // Pinned Gemini-style bottom composer dock
      el("div", { className: "gemini-dock" }, [
        lastAiError
          ? el("div", { className: "error-note row-between", style: "margin-bottom:4px; gap:8px;" }, [
              el("span", { className: "grow", text: lastAiError }),
              el("button", {
                type: "button",
                className: "g-action-btn",
                text: "Retry",
                onClick: () => {
                  const lastUser = [...(state.messages || [])].reverse().find((m) => m.role === "user");
                  if (lastUser) sendChat(lastUser.text, true);
                }
              }),
              el("button", {
                type: "button",
                className: "g-action-btn",
                text: "Key",
                onClick: openLiveAiModal
              })
            ])
          : null,
        el("div", { className: "gemini-composer" }, [
          input,
          el("button", {
            type: "button",
            className: "icon-btn",
            "aria-label": isListening ? "Stop listening" : "Voice input",
            onClick: () => {
              if (isListening) stopListening();
              else startVoiceInput((spoken) => sendChat(spoken));
            }
          }, iconSvg(isListening ? "stop" : "mic", "ic", "currentColor")),
          el("button", {
            type: "button",
            className: "g-send-btn",
            "aria-label": "Send message",
            onClick: submitCurrent
          }, iconSvg("send", "ic-sm", "currentColor"))
        ]),
        el("p", {
          className: "g-disclaimer-foot",
          text: "HEMIA does not replace doctors or professional medical advice."
        })
      ])
    ]);
  }

  function scrollChatToBottom() {
    requestAnimationFrame(() => {
      const box = document.getElementById("gemini-scroll");
      if (box) box.scrollTop = box.scrollHeight;
    });
  }

  async function sendChat(rawText, isRetry = false) {
    const clean = String(rawText || "").trim().slice(0, 1000);
    if (!clean || isAiThinking) return;

    if (!isLiveAiConfigured()) {
      showToast("Pehle apni free Gemini API key connect karo.");
      openLiveAiModal();
      return;
    }

    if (!Array.isArray(state.messages)) state.messages = [];
    const detected = detectMessageLanguage(clean);
    if (detected !== state.language) {
      state.language = detected;
    }
    const reqId = ++chatRequestId;
    const prior = isRetry ? state.messages.slice(0, -1) : [...state.messages];
    lastAiError = null;
    if (!isRetry) {
      state.messages.push({ role: "user", text: clean });
    }
    saveState();

    isAiThinking = true;
    render();
    scrollChatToBottom();

    try {
      const res = await requestLiveAiReply(prior, clean);
      if (reqId !== chatRequestId) return;
      state.messages.push({ role: "model", text: res.text });
      saveState();
      isAiThinking = false;
      render();
      scrollChatToBottom();
      if (state.autoSpeak) toggleSpeak(state.messages.length - 1, res.text);
    } catch (err) {
      if (reqId !== chatRequestId) return;
      isAiThinking = false;
      lastAiError = friendlyGeminiError(err);
      render();
      scrollChatToBottom();
    }
  }

  function exportAccountBackup() {
    if (!currentAccount) return;
    const payload = {
      app: "HEMIA",
      exportedAt: new Date().toISOString(),
      accountName: state.name || currentAccount.name,
      email: currentAccount.email,
      data: state
    };
    const blob = new Blob([JSON.stringify(payload, null, 2)], { type: "application/json" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `hemia-backup-${new Date().toISOString().slice(0, 10)}.json`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    URL.revokeObjectURL(url);
    showToast("Backup downloaded!");
  }

  function triggerImportBackup() {
    const fileInput = document.createElement("input");
    fileInput.type = "file";
    fileInput.accept = "application/json,.json";
    fileInput.onchange = async () => {
      const file = fileInput.files && fileInput.files[0];
      if (!file) return;
      try {
        const text = await file.text();
        const parsed = JSON.parse(text);
        const rawData = parsed && parsed.data && typeof parsed.data === "object" ? parsed.data : parsed;
        if (!rawData || typeof rawData !== "object") throw new Error("Invalid backup file.");
        state = normalizeState(rawData);
        saveState();
        applyPreferences();
        showToast("Backup restored to your account!");
        render();
      } catch {
        showToast("Invalid JSON backup file.");
      }
    };
    fileInput.click();
  }

  function renderSettings() {
    const live = isLiveAiConfigured();
    const initial = ((state.name || currentAccount?.name || "H").trim()[0] || "H").toUpperCase();

    const nameInput = el("input", {
      type: "text",
      className: "inline-name-input",
      value: state.name,
      maxlength: "60",
      placeholder: "Your name",
      "aria-label": "Preferred greeting name"
    });
    const commitName = () => {
      const nextName = (nameInput.value.trim() || "Friend").slice(0, 60);
      if (nextName === state.name) return;
      state.name = nextName;
      saveState();
      if (currentAccount) {
        const updated = loadAccounts().map((a) =>
          a.id === currentAccount.id ? { ...a, name: nextName } : a
        );
        saveAccounts(updated);
        currentAccount = { ...currentAccount, name: nextName };
      }
      showToast("Saved automatically");
      render();
    };
    nameInput.addEventListener("blur", commitName);
    nameInput.addEventListener("keydown", (e) => {
      if (e.key === "Enter") {
        e.preventDefault();
        nameInput.blur();
      }
    });

    return el("div", { className: "stack" }, [
      el("header", { className: "studio-head" }, [
        el("div", {}, [
          el("p", { className: "studio-date", text: "HEMIA Studio" }),
          el("h1", { text: "Settings" })
        ])
      ]),

      // Group 1: Account & AI (single sleek grouped hairline block)
      el("p", { className: "group-label", text: "Account & AI" }),
      el("div", { className: "list-group" }, [
        currentAccount
          ? el("div", { className: "list-row" }, [
              currentAccount.picture
                ? el("img", {
                    src: currentAccount.picture,
                    alt: state.name || currentAccount.name,
                    className: "auth-avatar-img",
                    referrerpolicy: "no-referrer",
                    onError: (e) => {
                      const fallback = el("div", { className: "auth-avatar", "aria-hidden": "true", text: initial });
                      if (e.target && e.target.parentNode) e.target.parentNode.replaceChild(fallback, e.target);
                    }
                  })
                : el("div", { className: "auth-avatar", "aria-hidden": "true", text: initial }),
              el("div", { className: "grow account-meta" }, [
                el("h3", { text: state.name || currentAccount.name }),
                el("p", { className: "subtle", text: currentAccount.provider === "google" ? `${currentAccount.email} · Google` : currentAccount.email })
              ]),
              el("button", {
                type: "button",
                className: "btn secondary",
                style: "min-height:40px; padding:0 14px; font-size:0.82rem;",
                text: "Log Out",
                onClick: () => {
                  chatRequestId += 1;
                  isAiThinking = false;
                  stopSpeaking(true);
                  stopListening(true);
                  currentAccount = null;
                  setActiveSession(null);
                  state = defaultState();
                  lastAiError = null;
                  authMode = "login";
                  applyPreferences();
                  showToast("Logged out. Data is saved.");
                  render();
                  window.scrollTo({ top: 0 });
                }
              })
            ])
          : null,
        el("div", { className: "list-row" }, [
          el("div", { className: "grow" }, [
            el("h3", { text: "Display Name" }),
            el("p", { className: "subtle", text: "Auto-filled & auto-saved" })
          ]),
          nameInput
        ]),
        el("button", { type: "button", className: "list-row clickable", onClick: openGoogleSetupModal }, [
          el("span", { className: "google-badge-g", "aria-hidden": "true", text: "G" }),
          el("div", { className: "grow" }, [
            el("h3", { text: "Google Sign-In" }),
            el("p", { className: "subtle", text: getGoogleClientId() ? "Enabled · real Google ID" : "Add OAuth Client ID to enable" })
          ]),
          el("span", { className: `status-pill ${getGoogleClientId() ? "live" : ""}` }, [
            el("span", { className: "status-dot" }),
            el("span", { text: getGoogleClientId() ? "Ready" : "Setup" })
          ])
        ]),
        el("button", { type: "button", className: "list-row clickable", onClick: openLiveAiModal }, [
          geminiSparkle(false, false),
          el("div", { className: "grow" }, [
            el("h3", { text: "Gemini Live API Key" }),
            el("p", { className: "subtle", text: live ? `Active · ${state.geminiModel || "Auto"}` : "Tap to connect free key" })
          ]),
          el("span", { className: `status-pill ${live ? "live" : ""}` }, [
            el("span", { className: "status-dot" }),
            el("span", { text: live ? "Live" : "Setup" })
          ])
        ]),
        el("button", { type: "button", className: "list-row clickable", onClick: exportAccountBackup }, [
          el("div", { className: "grow" }, [
            el("h3", { text: "Export Account Backup" }),
            el("p", { className: "subtle", text: "Download chats & meds as JSON" })
          ]),
          iconSvg("chevronRight", "ic-sm", "var(--ink-3)")
        ]),
        el("button", { type: "button", className: "list-row clickable", onClick: triggerImportBackup }, [
          el("div", { className: "grow" }, [
            el("h3", { text: "Import Backup" }),
            el("p", { className: "subtle", text: "Restore saved JSON backup" })
          ]),
          iconSvg("chevronRight", "ic-sm", "var(--ink-3)")
        ])
      ]),

      // Group 2: Preferences (single sleek grouped hairline block)
      el("p", { className: "group-label", text: "Preferences" }),
      el("div", { className: "list-group" }, [
        el("div", { className: "list-row" }, [
          el("div", { className: "grow" }, [
            el("h3", { text: "Appearance" }),
            el("p", { className: "subtle", text: "Auto follows your phone" })
          ]),
          el("div", { className: "mini-seg" },
            [["system", "Auto"], ["dark", "Dark"], ["light", "Light"]].map(([mode, label]) =>
              el("button", {
                type: "button",
                className: `mini-seg-btn ${state.themeMode === mode ? "active" : ""}`,
                text: label,
                onClick: () => {
                  state.themeMode = mode;
                  saveState();
                  applyPreferences();
                  render();
                }
              })
            )
          )
        ]),
        el("div", { className: "list-row" }, [
          el("div", { className: "grow" }, [
            el("h3", { text: "Language" }),
            el("p", { className: "subtle", text: "Auto-matches what you type" })
          ]),
          el("div", { className: "mini-seg" }, [
            el("button", {
              type: "button",
              className: `mini-seg-btn ${state.language === "hinglish" ? "active" : ""}`,
              text: "Hinglish",
              onClick: () => { state.language = "hinglish"; saveState(); render(); }
            }),
            el("button", {
              type: "button",
              className: `mini-seg-btn ${state.language === "english" ? "active" : ""}`,
              text: "English",
              onClick: () => { state.language = "english"; saveState(); render(); }
            })
          ])
        ]),
        el("div", { className: "list-row" }, [
          el("div", { className: "grow" }, [
            el("h3", { text: "Text Size" }),
            el("p", { className: "subtle", text: "Comfortable reading scale" })
          ]),
          el("div", { className: "mini-seg" }, [
            el("button", {
              type: "button",
              className: `mini-seg-btn ${state.fontSize === "normal" ? "active" : ""}`,
              text: "Std",
              onClick: () => { state.fontSize = "normal"; saveState(); applyPreferences(); render(); }
            }),
            el("button", {
              type: "button",
              className: `mini-seg-btn ${state.fontSize === "large" ? "active" : ""}`,
              text: "Large",
              onClick: () => { state.fontSize = "large"; saveState(); applyPreferences(); render(); }
            })
          ])
        ]),
        el("div", { className: "list-row" }, [
          el("div", { className: "grow" }, [
            el("h3", { text: "Auto-Speak Replies" }),
            el("p", { className: "subtle", text: "Read Gemini answers aloud" })
          ]),
          el("button", {
            type: "button",
            role: "switch",
            "aria-checked": state.autoSpeak ? "true" : "false",
            "aria-label": "Toggle auto-speak replies",
            className: `switch-btn ${state.autoSpeak ? "on" : ""}`,
            onClick: () => {
              state.autoSpeak = !state.autoSpeak;
              if (!state.autoSpeak) stopSpeaking();
              saveState();
              render();
            }
          })
        ]),
        el("button", { type: "button", className: "list-row clickable", onClick: playIntroSplash }, [
          el("div", { className: "grow" }, [
            el("h3", { text: "Replay Intro" }),
            el("p", { className: "subtle", text: "Hi, I'm HEMIA · Muhammad Irfan" })
          ]),
          iconSvg("chevronRight", "ic-sm", "var(--ink-3)")
        ])
      ]),

      el("p", { className: "disclaimer-quiet", text: DISCLAIMER }),
      el("button", {
        type: "button",
        className: "text-danger-btn",
        text: "Delete Account & Saved Data",
        onClick: () => {
          if (!currentAccount) return;
          if (!window.confirm(`Delete account "${currentAccount.email}" and its saved data from this browser?`)) return;
          chatRequestId += 1;
          isAiThinking = false;
          stopSpeaking(true);
          stopListening(true);
          const delId = currentAccount.id;
          const remaining = loadAccounts().filter((a) => a.id !== delId);
          saveAccounts(remaining);
          try { localStorage.removeItem(ACCOUNT_DATA_PREFIX + delId); } catch {}
          currentAccount = null;
          setActiveSession(null);
          state = defaultState();
          lastAiError = null;
          authMode = remaining.length > 0 ? "login" : "signup";
          applyPreferences();
          showToast("Account deleted");
          render();
        }
      }),
      el("p", { className: "creator-footer", text: "HEMIA · Created by Muhammad Irfan" })
    ]);
  }

  function openMedModal(existing) {
    const isEdit = Boolean(existing);
    const nameEl = el("input", { type: "text", maxlength: "80", placeholder: "e.g., Vitamin D3", value: existing?.name || "" });
    const dosageEl = el("input", { type: "text", maxlength: "40", placeholder: "e.g., 1 tablet / 500mg", value: existing?.dosage || "" });
    const timeEl = el("input", { type: "time", value: existing?.time || suggestNextDoseTime() });
    const mealEl = el("select", {}, [
      ["After food", "After food"],
      ["Before food", "Before food"],
      ["With food", "With food"],
      ["Any time", "Any time"]
    ].map(([val, label]) => el("option", { value: val, text: label, selected: (existing?.meal || "After food") === val ? "selected" : null })));
    const notesEl = el("textarea", { maxlength: "240", placeholder: "Optional notes..." }, existing?.notes || "");

    const closeModal = () => {
      modalRoot.textContent = "";
      modalRoot.classList.add("hidden");
    };

    const sheet = el("div", { className: "card featured modal-sheet stack" }, [
      el("div", { className: "row-between" }, [
        el("h2", { text: isEdit ? "Edit Medicine" : "Add Medicine" }),
        el("button", { type: "button", className: "icon-btn", "aria-label": "Close", onClick: closeModal }, iconSvg("close", "ic-sm", "currentColor"))
      ]),
      el("div", { className: "field" }, [el("label", { text: "Medicine name" }), nameEl]),
      el("div", { className: "field" }, [el("label", { text: "Dosage" }), dosageEl]),
      el("div", { className: "segmented" }, [
        el("div", { className: "field" }, [el("label", { text: "Dose time" }), timeEl]),
        el("div", { className: "field" }, [el("label", { text: "Meal instruction" }), mealEl])
      ]),
      el("div", { className: "field" }, [el("label", { text: "Notes (optional)" }), notesEl]),
      el("div", { className: "row" }, [
        isEdit
          ? el("button", {
              type: "button",
              className: "btn danger",
              text: "Delete",
              onClick: () => {
                state.medicines = state.medicines.filter((m) => m.id !== existing.id);
                const today = todayKey();
                if (Array.isArray(state.takenByDate[today])) {
                  state.takenByDate[today] = state.takenByDate[today].filter((id) => id !== existing.id);
                }
                saveState();
                closeModal();
                showToast("Medicine removed");
                render();
              }
            })
          : null,
        el("button", {
          type: "button",
          className: "btn grow",
          text: isEdit ? "Save Changes" : "Save Medicine",
          onClick: () => {
            const name = nameEl.value.trim().slice(0, 80);
            const dosage = dosageEl.value.trim().slice(0, 40);
            if (!name || !dosage) {
              showToast("Enter both medicine name and dosage.");
              return;
            }
            const record = {
              id: existing?.id || `med_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`,
              name,
              dosage,
              time: /^\d{2}:\d{2}$/.test(timeEl.value) ? timeEl.value : "08:00",
              meal: mealEl.value || "After food",
              notes: notesEl.value.trim().slice(0, 240)
            };
            if (isEdit) state.medicines = state.medicines.map((m) => (m.id === record.id ? record : m));
            else state.medicines.push(record);
            saveState();
            closeModal();
            showToast(isEdit ? "Medicine updated" : "Medicine added");
            render();
          }
        })
      ])
    ]);

    modalRoot.textContent = "";
    modalRoot.className = "modal-backdrop";
    modalRoot.appendChild(sheet);
    modalRoot.onclick = (e) => { if (e.target === modalRoot) closeModal(); };
  }

  function switchTab(tab) {
    activeTab = tab;
    try { localStorage.setItem(LAST_TAB_KEY, tab); } catch {}
    stopListening(true);
    stopSpeaking(true);
    render();
    if (tab === "assistant") scrollChatToBottom();
    else window.scrollTo({ top: 0 });
  }

  function updateNav() {
    document.querySelectorAll(".nav-btn").forEach((btn) => {
      btn.classList.toggle("active", btn.getAttribute("data-tab") === activeTab);
    });
    navWrap.classList.toggle("hidden", !currentAccount || activeTab === "assistant");
    appRoot.classList.toggle("chat-mode", Boolean(currentAccount) && activeTab === "assistant");
  }

  function render() {
    applyPreferences();
    updateNav();
    appRoot.textContent = "";
    if (!currentAccount) {
      appRoot.appendChild(renderAuthScreen());
    } else if (activeTab === "schedule") {
      appRoot.appendChild(renderSchedule());
    } else if (activeTab === "assistant") {
      appRoot.appendChild(renderGeminiChat());
    } else if (activeTab === "settings") {
      appRoot.appendChild(renderSettings());
    } else {
      appRoot.appendChild(renderHome());
    }
  }

  document.querySelectorAll(".nav-btn").forEach((btn) => {
    btn.addEventListener("click", () => switchTab(btn.getAttribute("data-tab")));
  });

  if (window.matchMedia) {
    window.matchMedia("(prefers-color-scheme: dark)").addEventListener("change", () => {
      if (state.themeMode === "system") applyPreferences();
    });
  }

  if ("serviceWorker" in navigator) {
    window.addEventListener("load", () => {
      navigator.serviceWorker
        .register("./sw.js")
        .then((reg) => {
          reg.update().catch(() => {});
        })
        .catch(() => {});
    });
  }

  try {
    const savedTab = localStorage.getItem(LAST_TAB_KEY);
    if (currentAccount && ["home", "schedule", "assistant", "settings"].includes(savedTab)) {
      activeTab = savedTab;
    }
  } catch {}
  render();
  playIntroSplash();
})();
