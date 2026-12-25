(() => {
  "use strict";

  const STORAGE_KEY = "hemia_web_pwa_v3";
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
    themeMode: "dark",   // dark | light | system (default dark Gemini-style)
    fontSize: "normal",  // normal | large
    reducedMotion: false,
    autoSpeak: false,
    language: "hinglish", // english | hinglish
    aiMode: "offline",    // offline | online
    aiProxyUrl: "",
    geminiApiKey: "",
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

  function loadState() {
    try {
      const raw =
        localStorage.getItem(STORAGE_KEY) ||
        localStorage.getItem("hemia_web_pwa_v2") ||
        localStorage.getItem("hemia_web_pwa_v1");
      if (!raw) return defaultState();
      const parsed = JSON.parse(raw);
      const base = defaultState();
      const legacyTheme = parsed.theme === "dark" || parsed.theme === "light" ? parsed.theme : "dark";
      const key = typeof parsed.geminiApiKey === "string" ? parsed.geminiApiKey.trim().slice(0, 160) : "";
      const proxy = typeof parsed.aiProxyUrl === "string" ? parsed.aiProxyUrl.trim().slice(0, 300) : "";
      return {
        ...base,
        ...parsed,
        onboardingCompleted: Boolean(parsed.onboardingCompleted || (parsed.name && parsed.name !== "Friend")),
        name: typeof parsed.name === "string" ? parsed.name.slice(0, 60) : "",
        themeMode: ["system", "light", "dark"].includes(parsed.themeMode) ? parsed.themeMode : legacyTheme,
        fontSize: parsed.fontSize === "large" ? "large" : "normal",
        reducedMotion: Boolean(parsed.reducedMotion),
        autoSpeak: Boolean(parsed.autoSpeak),
        language: parsed.language === "english" ? "english" : "hinglish",
        aiMode: parsed.aiMode === "online" || key.length >= 16 || /^https:\/\//i.test(proxy) ? "online" : "offline",
        aiProxyUrl: proxy,
        geminiApiKey: key,
        medicines: Array.isArray(parsed.medicines) ? parsed.medicines : [],
        takenByDate: parsed.takenByDate && typeof parsed.takenByDate === "object" ? parsed.takenByDate : {},
        messages: mergeLegacyChats(parsed)
      };
    } catch {
      return defaultState();
    }
  }

  let state = loadState();
  let activeTab = "home";
  let isAiThinking = false;
  let isListening = false;
  let activeRecognition = null;
  let speakingIndex = null;
  let lastAiError = null;
  let fallbackCounter = 0;
  let toastTimer = null;

  const appRoot = document.getElementById("app");
  const modalRoot = document.getElementById("modal-root");
  const toastRoot = document.getElementById("toast-root");
  const navWrap = document.querySelector(".bottom-nav-wrap");

  function resolvedTheme() {
    if (state.themeMode === "dark" || state.themeMode === "light") return state.themeMode;
    return window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
  }

  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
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

  function stopSpeaking() {
    if ("speechSynthesis" in window) window.speechSynthesis.cancel();
    if (speakingIndex !== null) {
      speakingIndex = null;
      render();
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

  function stopListening() {
    if (activeRecognition) {
      try { activeRecognition.stop(); } catch {}
      activeRecognition = null;
    }
    isListening = false;
    render();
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
    return /^https:\/\//i.test(state.aiProxyUrl) || state.geminiApiKey.length >= 16;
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

  async function requestLiveAiReply(history, userPrompt, overrides = null) {
    const apiKey = overrides ? overrides.apiKey : state.geminiApiKey;
    const proxyUrl = overrides ? overrides.proxyUrl : state.aiProxyUrl;
    const recent = sanitizeGeminiHistory(history);

    if (/^https:\/\//i.test(proxyUrl)) {
      const res = await fetch(proxyUrl, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          assistantId: "unified",
          language: state.language,
          message: userPrompt,
          history: recent
        })
      });
      if (!res.ok) {
        let detail = `Proxy error (${res.status})`;
        try {
          const errJson = await res.json();
          if (errJson?.error) detail = `${detail}: ${errJson.error}`;
        } catch {}
        throw new Error(detail);
      }
      const data = await res.json();
      const text = data.reply || data.text || data?.candidates?.[0]?.content?.parts?.[0]?.text;
      if (!text) throw new Error("Empty proxy response");
      return String(text).trim();
    }

    const baseContents = [...recent, { role: "user", parts: [{ text: userPrompt }] }];
    const baseSystem = { parts: [{ text: buildSystemPrompt() }] };
    const candidates = [
      { model: "gemini-2.5-flash", useThinkingOff: true },
      { model: "gemini-2.0-flash", useThinkingOff: false },
      { model: "gemini-2.5-flash-lite", useThinkingOff: false }
    ];

    let lastErr = null;
    for (const entry of candidates) {
      const generationConfig = entry.useThinkingOff
        ? { temperature: 0.7, maxOutputTokens: 1024, thinkingConfig: { thinkingBudget: 0 } }
        : { temperature: 0.7, maxOutputTokens: 1024 };
      const payload = {
        systemInstruction: baseSystem,
        contents: baseContents,
        generationConfig
      };
      try {
        return await callGeminiModel(entry.model, payload, apiKey);
      } catch (e) {
        lastErr = e;
        if (e.status === 401 || e.status === 403 || /api[_ ]?key/i.test(e.message || "")) {
          throw e;
        }
      }
    }
    throw lastErr || new Error("Could not reach Gemini AI");
  }

  // Smart conversational offline guide (supports Hinglish + English, never repeats blindly)
  function generateSmartGuideReply(query) {
    const raw = String(query || "").trim();
    const q = raw.toLowerCase();
    const userName = state.name && state.name !== "Friend" ? state.name : "";

    // Language switch detection
    if (/(hinglish|hindi|urdu).*(baat|bolo|reply|karo|speak|talk|mein|me)/i.test(q) || q === "hinglish" || q === "hindi") {
      state.language = "hinglish";
      saveState();
      return userName
        ? `Bilkul ${userName}! Ab main aapse Hinglish mein baat karunga.\n\nMujhse BP, sugar/HbA1c, dawai timing, neend, walk, headache, acidity ya koi bhi roz ka health sawal pooch sakte ho.\n\n(Note: Abhi Basic Guide mode chal raha hai. Real Gemini AI jaisi open baat-cheet ke liye upar "Connect Live AI" button dabao.)`
        : `Bilkul! Ab main aapse Hinglish mein baat karunga.\n\nBP, sugar/HbA1c, dawai timing, neend, walk, acidity, sardard — jo bhi poochna ho, seedha likh do.\n\n(Real Gemini AI ke liye upar "Connect Live AI" par tap karo.)`;
    }
    if (/(english).*(baat|bolo|reply|karo|speak|talk|mein|me)/i.test(q) || q === "english") {
      state.language = "english";
      saveState();
      return `Of course${userName ? `, ${userName}` : ""}! I'll reply in simple, clear English now.\n\nAsk me about blood pressure, HbA1c, cholesterol, medicine timing, walking, sleep, or everyday symptoms.\n\n(Tip: Tap "Connect Live AI" at the top for full Gemini AI conversations.)`;
    }

    const hi = state.language === "hinglish";

    // Greetings
    if (/^(hi|hii+|hello|hey|hy|salam|assalam|namaste|good morning|good afternoon|good evening|yo|hlo)\b[!.? ]*$/i.test(q)) {
      const greetingsHi = [
        `Hello${userName ? ` ${userName}` : ""}! Kaise ho aaj? Batao kya help karoon — tabiyat, dawai timing, BP/sugar ya wellness ke baare mein poochna hai?`,
        `Hi${userName ? ` ${userName}` : ""}! Main HEMIA hoon. Aaj kaise feel kar rahe ho? Koi sawal ho toh seedha likho ya mic dabake bolo.`
      ];
      const greetingsEn = [
        `Hi${userName ? ` ${userName}` : ""}! How are you feeling today? Ask me anything about health terms, medicine timing, sleep, walking, or everyday wellness.`,
        `Hello${userName ? ` ${userName}` : ""}! I'm HEMIA. What's on your mind today? Type a question or tap the mic to talk.`
      ];
      const pool = hi ? greetingsHi : greetingsEn;
      return pool[fallbackCounter++ % pool.length];
    }

    // How are you / casual check-in
    if (/(kaise ho|kya haal|how are you|kya kar rahe|sab theek)/.test(q)) {
      return hi
        ? `Main bilkul theek hoon, shukriya! Tum kaise ho aaj? Koi health sawal ya dawai reminder chahiye toh batao.`
        : `I'm doing great, thanks for asking! How are you feeling today? Let me know if you'd like help with a health question or medicine routine.`;
    }

    // Thanks
    if (/(thank|shukriya|dhanyawad|thnx|ty\b)/.test(q)) {
      return hi
        ? `Welcome${userName ? ` ${userName}` : ""}! Khayal rakho apna. Jab bhi koi sawal ho, main yahin hoon.`
        : `You're very welcome${userName ? `, ${userName}` : ""}! Take good care, and ask anytime.`;
    }

    // Identity
    if (/(who are you|tum kaun|kon ho|what can you do|kya kar sakte)/.test(q)) {
      return hi
        ? `Main HEMIA hoon — tumhara simple health & medicine companion.\n\n• Lab terms samjha sakta hoon (BP, HbA1c, cholesterol)\n• Dawai timing aur daily routine tips deta hoon\n• Walking, neend, paani aur healthy food guidance\n• Meds tab mein daily dawai check-off kar sakte ho\n\nReal Gemini AI jaisa jawab chahiye toh upar "Connect Live AI" button par tap karke apni free key save karo.`
        : `I'm HEMIA — your calm health & medicine companion.\n\n• Explain lab terms (BP, HbA1c, cholesterol)\n• Medicine timing & habit tips\n• Daily wellness (walking, sleep, hydration, nutrition)\n• Track daily doses in the Meds tab\n\nFor full open-ended Gemini AI answers, tap "Connect Live AI" above.`;
    }

    const knowledge = [
      {
        match: ["blood pressure", "bp", "hypertension"],
        hi: "Blood pressure dikhata hai ki dil pump karte waqt khoon nason par kitna pressure daalta hai.\n\n• Normal: aksar 120/80 mmHg se neeche\n• High (check doctor): baar-baar 130/80 ya zyada\n• Tip: Naapne se 5 min pehle shaant baitho, namak kam rakho aur roz 20–30 min walk karo.\n\nDoctor se regular checkup zaroori hai.",
        en: "Blood pressure measures the force of blood pushing against artery walls.\n\n• Typical normal: under 120/80 mmHg\n• Elevated/high: consistently 130/80 or higher — discuss with your doctor\n• Tip: Rest quietly for 5 minutes before checking, ease up on salt, and walk regularly."
      },
      {
        match: ["hba1c", "a1c", "sugar", "diabetes", "glucose", "madhumeh"],
        hi: "HbA1c pichhle 2–3 mahine ka average blood sugar batata hai.\n\n• 5.7% se neeche: aksar normal\n• 5.7%–6.4%: prediabetes zone\n• 6.5% ya upar: diabetes (doctor confirm karte hain)\n\nChhoti-chhoti walks khane ke baad sugar steady rakhne mein bahut madad karti hain.",
        en: "HbA1c reflects your average blood sugar over the past 2–3 months.\n\n• Below 5.7%: commonly normal\n• 5.7%–6.4%: prediabetes range\n• 6.5% or higher: diabetes range — confirm personal targets with your doctor."
      },
      {
        match: ["cholesterol", "ldl", "hdl", "lipid"],
        hi: "Cholesterol 2 main type ka hota hai:\n• LDL ('bad'): zyada hone par nason mein jama ho sakta hai\n• HDL ('good'): extra cholesterol saaf karne mein madad karta hai\n\nFiber (oats, dal, sabziyan), kam fried khana aur daily walk se numbers behtar rehte hain.",
        en: "LDL is often called 'bad' cholesterol (can build up in arteries), while HDL is 'good' cholesterol (helps clear excess away). Daily walking, fiber-rich foods, and fewer fried meals support healthier numbers."
      },
      {
        match: ["before", "after food", "with food", "khane se pehle", "khane ke baad", "empty stomach", "khali pet", "dawai timing"],
        hi: "Dawai ka food rule kyun hota hai:\n• Khali pet / pehle: kuch dawaiyan bina khane ke better absorb hoti hain (aksar 30–60 min pehle)\n• Khane ke saath / baad: pet ko irritation se bachane ke liye\n\nApni prescription label ya pharmacist ki salah zaroor dekho — dose khud se change mat karo.",
        en: "Some medicines absorb best on an empty stomach (often 30–60 minutes before eating), while others are taken with or right after food to protect your stomach. Always follow your prescription label or pharmacist."
      },
      {
        match: ["miss", "forgot", "skip", "bhool", "choot", "double"],
        hi: "Agar ek dose bhool jao toh bina doctor/pharmacist se pooche **double dose bilkul mat lo**. Medicine ke leaflet ya apne pharmacist se safe timing poochho.",
        en: "If you miss a dose, do NOT double up unless your doctor or pharmacist specifically advises it. Check the label or call your pharmacist for safe timing guidance."
      },
      {
        match: ["walk", "exercise", "step", "chale", "walking", "workout"],
        hi: "40+ ke baad roz **20–30 minute halki tez walk** heart, joints, mood aur blood sugar ke liye best hai. Agar ek saath mushkil lage, toh subah 15 min aur shaam 15 min kar lo!",
        en: "After 40, a brisk 20–30 minute daily walk supports heart health, joints, mood, and steady blood sugar. Splitting it into two 15-minute walks works wonderfully too."
      },
      {
        match: ["water", "hydrat", "paani", "pani", "pyas"],
        hi: "Aksar adults ke liye din bhar thoda-thoda karke **6–8 glass paani** achha rehta hai (garmi ya exercise mein thoda zyada). Agar kidney ya heart condition hai, toh doctor ki limit follow karo.",
        en: "Most adults do well sipping 6–8 glasses of water spread across the day (adjusting for heat, activity, and any doctor-set fluid limits)."
      },
      {
        match: ["sleep", "insomnia", "neend", "nind", "so nahi"],
        hi: "40+ mein gehri neend ke liye:\n• Roz same time sone aur uthne ki aadat\n• Sone se 45 min pehle phone screen kam karo\n• Dopahar ke baad chai/coffee limit karo\n• Kamra thanda aur shaant rakho",
        en: "For deeper sleep after 40: keep a steady bedtime, dim screens 45 minutes before bed, cut back on afternoon caffeine, and keep your room cool and quiet."
      },
      {
        match: ["acidity", "gas", "pet dard", "stomach", "heartburn", "jalan"],
        hi: "Halki acidity/gas ke liye:\n• Thoda-thoda khana khao, ek saath bhari meal mat lo\n• Khane ke turant baad mat leto (10 min halka chalo)\n• Zyada mirch, tel aur late night tea/coffee avoid karo\n\nAgar dard tez ho ya chest pain lage, toh turant doctor se milo.",
        en: "For mild acidity or bloating: eat smaller meals, stay upright for 10–15 minutes after eating, and limit spicy/oily foods and late caffeine. Seek urgent care if pain is severe or involves the chest."
      },
      {
        match: ["headache", "sar dard", "sardard", "migraine", "sir dard"],
        hi: "Normal sar dard ke liye:\n• Ek glass paani piyo (dehydration common wajah hai)\n• 15 min screen se break lo aur shaant jagah aaram karo\n• Neend poori ho rahi hai ya nahi dekho\n\nAchanak bahut tez sar dard, bukhar ya dhundhla dikhna ho toh turant doctor dikhao.",
        en: "For a mild headache: drink a glass of water, step away from screens, and rest in a quiet dim space. Seek prompt care for a sudden severe headache, fever, or vision changes."
      },
      {
        match: ["fever", "bukhar", "cold", "cough", "khansi", "jukam", "zukaam", "sardi"],
        hi: "Halke bukhar/jukam mein:\n• Poora aaram aur zyada warm fluids (paani, soup)\n• Garam paani se gargle gale ke dard mein aaram deta hai\n• 3 din se zyada bukhar, saans lene mein dikkat ya chest pain ho toh doctor ko turant dikhao.",
        en: "For mild cold or fever: rest well, sip warm fluids, and try warm salt-water gargles for throat comfort. See a doctor for fever lasting over 3 days, trouble breathing, or chest pain."
      },
      {
        match: ["joint", "knee", "back pain", "kamar", "ghutn", "neck", "stretch", "eye", "aankh"],
        hi: "Jodon/kamar/neck aaram ke liye:\n• Lambe samay tak ek position mein na baitho — har 45 min mein 2 min chalo\n• Screen ke liye 20-20-20 rule (har 20 min, 20 feet door, 20 sec dekho)\n• Halka warm compress aur gentle shoulder rolls helpful hain.",
        en: "For stiffness or eye strain: move gently every 45 minutes, try gentle shoulder rolls or a warm compress, and use the 20-20-20 rule for screens (every 20 min, look 20 ft away for 20 sec)."
      },
      {
        match: ["tired", "fatigue", "thakan", "kamzori", "energy"],
        hi: "Roz thakan mehsoos ho rahi ho toh paani, neend aur khane mein protein check karo. Agar 2 hafte se zyada chale, toh doctor se **iron, Vitamin B12, Vitamin D aur thyroid** test ke baare mein poochna achha hota hai.",
        en: "Check hydration, sleep, and protein intake first. If tiredness lasts more than two weeks, ask your doctor about checking iron, Vitamin B12, Vitamin D, or thyroid levels."
      },
      {
        match: ["diet", "nutrition", "khana", "meal", "snack", "food", "protein"],
        hi: "Simple balanced plate formula:\n• Aadhi plate: rang-birangi sabzi/fruit\n• 1/4 plate: protein (dal, anda, fish, paneer, chana)\n• 1/4 plate: whole grain (roti, brown rice, oats)\n\nHealthy snacks: bhune chane, unsalted nuts, dahi ya apple.",
        en: "A simple balanced plate: half colorful vegetables/fruit, one quarter lean protein (beans, lentils, eggs, fish, yogurt, tofu), and one quarter whole grains."
      },
      {
        match: ["doctor", "emergency", "chest pain", "saans", "dizzy", "chakkar", "stroke", "seene"],
        hi: "Turant emergency medical help lo agar ho:\n• Seene mein dard ya dabav\n• Saans lene mein dikkat\n• Achanak chehre/haath/pair mein kamzori ya behoshi\n• Bolne mein dikkat ya bahut tez sar dard\n\nWait mat karo — sidha emergency care jao.",
        en: "Seek immediate emergency care for chest pain or pressure, trouble breathing, sudden weakness or numbness, confusion, trouble speaking, fainting, or a sudden severe headache."
      }
    ];

    const found = knowledge.find((k) => k.match.some((word) => q.includes(word)));
    if (found) {
      return hi ? found.hi : found.en;
    }

    // Varied natural honest responses when topic isn't in offline guide yet
    const shortUnknownHi = [
      `Samajh gaya — "${raw.slice(0, 60)}" ke baare mein pooch rahe ho.\n\nAbhi main offline **Basic Guide** mode mein hoon, isliye har open sawal ka AI jaisa jawab nahi de pa raha. Upar **Connect Live AI** dabao aur apni free Gemini key lagao — phir bilkul real Gemini jaisi baat hogi!\n\nTab tak BP, sugar, dawai timing, acidity, sardard, neend ya walk pooch sakte ho.`,
      `Achha sawal hai! Lekin bina Live AI ke mere paas sirf basic health guide hai.\n\nAgar tum real Gemini AI ki tarah kisi bhi topic par baat karna chahte ho, upar **Connect Live AI** button par tap karke 30 sec mein connect kar lo.`
    ];
    const shortUnknownEn = [
      `I hear you asking about "${raw.slice(0, 60)}".\n\nRight now I'm running in offline **Basic Guide** mode, so I can only answer common health topics. Tap **Connect Live AI** at the top to plug in a free Gemini key for full real AI conversations!`,
      `Good question! Without Live AI connected, I'm limited to a built-in health guide (BP, HbA1c, cholesterol, medicine timing, walking, sleep, acidity, headaches, diet).\n\nTap **Connect Live AI** above for full Gemini AI answers on anything.`
    ];
    const pool = hi ? shortUnknownHi : shortUnknownEn;
    return pool[fallbackCounter++ % pool.length];
  }

  function openLiveAiModal() {
    const keyInput = el("input", {
      type: "password",
      value: state.geminiApiKey,
      placeholder: "AIza... (paste your free Gemini API key)",
      maxlength: "160",
      autocomplete: "off",
      "aria-label": "Gemini API key"
    });
    const proxyInput = el("input", {
      type: "url",
      value: state.aiProxyUrl,
      placeholder: "https://your-proxy.workers.dev (optional)",
      maxlength: "300",
      autocomplete: "off",
      "aria-label": "Optional HTTPS proxy URL"
    });

    const closeModal = () => {
      modalRoot.textContent = "";
      modalRoot.classList.add("hidden");
    };

    const statusBox = el("div", {
      className: lastAiError ? "error-note" : "hidden",
      text: lastAiError || ""
    });

    const saveBtn = el("button", {
      type: "button",
      className: "btn grow",
      text: "Test & Connect AI"
    });

    saveBtn.onclick = async () => {
      const rawProxy = proxyInput.value.trim().replace(/^["']|["']$/g, "").slice(0, 300);
      const cleanKey = keyInput.value.trim().replace(/^["']|["']$/g, "").slice(0, 160);
      if (rawProxy && !/^https:\/\//i.test(rawProxy)) {
        statusBox.className = "error-note";
        statusBox.textContent = "Proxy URL https:// se start hona chahiye.";
        return;
      }
      if (!rawProxy && cleanKey.length < 16) {
        statusBox.className = "error-note";
        statusBox.textContent = "Valid Gemini API key (Box #1) ya HTTPS Proxy URL (Box #2) daalo.";
        return;
      }

      saveBtn.disabled = true;
      saveBtn.textContent = "Testing connection…";
      statusBox.className = "hidden";
      statusBox.textContent = "";

      try {
        await requestLiveAiReply([], "Reply with just OK.", { apiKey: cleanKey, proxyUrl: rawProxy });
        state.geminiApiKey = cleanKey;
        state.aiProxyUrl = rawProxy;
        state.aiMode = "online";
        lastAiError = null;
        saveState();
        closeModal();
        showToast("Gemini Live verified & connected!");
        render();
      } catch (err) {
        saveBtn.disabled = false;
        saveBtn.textContent = "Test & Connect AI";
        const msg = err?.message || "Connection failed.";
        const hint = /403|referrer|restriction/i.test(msg)
          ? " (Google AI Studio mein API key restrictions check karo.)"
          : /proxy|failed to fetch|cors/i.test(msg)
          ? " (Proxy URL / CORS ya internet check karo.)"
          : "";
        statusBox.className = "error-note";
        statusBox.textContent = `Live test failed: ${msg}${hint}`;
      }
    };

    const sheet = el("div", { className: "card featured modal-sheet stack" }, [
      el("div", { className: "row-between" }, [
        el("div", { className: "row", style: "gap:10px;" }, [
          geminiSparkle(false, false),
          el("h2", { text: "Connect Real Gemini AI" })
        ]),
        el("button", { type: "button", className: "icon-btn", "aria-label": "Close", onClick: closeModal }, iconSvg("close", "ic-sm", "currentColor"))
      ]),
      el("p", {
        className: "muted",
        text: "GitHub Pages ek static website hai, isliye security ke liye API key server par nahi rakhi ja sakti. Apni free personal Gemini key neeche paste karo — yeh sirf TUMHARE phone/browser mein save hoti hai (GitHub par kabhi upload nahi hoti)."
      }),
      el("a", {
        href: "https://aistudio.google.com/apikey",
        target: "_blank",
        rel: "noopener noreferrer",
        className: "link-btn",
        style: "width:fit-content;"
      }, [
        iconSvg("external", "ic-sm", "currentColor"),
        el("span", { text: "Get Free Gemini API Key (Google AI Studio)" })
      ]),
      el("div", { className: "field" }, [
        el("label", { text: "1. Gemini API Key (paste here)" }),
        keyInput
      ]),
      el("div", { className: "field" }, [
        el("label", { text: "2. Ya Custom HTTPS Proxy URL (optional)" }),
        proxyInput
      ]),
      statusBox,
      el("div", { className: "row" }, [
        isLiveAiConfigured()
          ? el("button", {
              type: "button",
              className: "btn secondary",
              text: "Disconnect",
              onClick: () => {
                state.geminiApiKey = "";
                state.aiProxyUrl = "";
                state.aiMode = "offline";
                lastAiError = null;
                saveState();
                closeModal();
                showToast("Switched to Basic Guide");
                render();
              }
            })
          : null,
        saveBtn
      ])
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

  function renderOnboarding() {
    const nameInput = el("input", {
      type: "text",
      placeholder: "e.g., Irfan, Margaret, or David",
      maxlength: "60",
      value: state.name,
      "aria-label": "Your preferred name"
    });
    const finish = () => {
      state.name = (nameInput.value.trim() || "Friend").slice(0, 60);
      state.onboardingCompleted = true;
      saveState();
      render();
      window.scrollTo({ top: 0 });
    };
    nameInput.addEventListener("keydown", (e) => {
      if (e.key === "Enter") finish();
    });

    return el("div", { className: "stack" }, [
      el("div", { className: "card hero-frame stagger" }, [
        el("img", { src: "./assets/welcome-hero.jpg", alt: "HEMIA calm health companion illustration", className: "hero-img" })
      ]),
      el("div", { className: "center-text stack-sm stagger stagger-1" }, [
        el("h1", { className: "gemini-gradient-text", text: "HEMIA", style: "font-size:2.3rem;" }),
        el("p", { className: "muted", text: "Your calm health & medicine companion, built for clarity after 40." })
      ]),
      el("div", { className: "feature-row stagger stagger-2" }, [
        el("div", { className: "card feature-chip" }, [
          iconSvg("pill", "ic", "var(--med-accent)"),
          el("span", { text: "Daily Meds" })
        ]),
        el("div", { className: "card feature-chip" }, [
          iconSvg("shield", "ic", "var(--accent)"),
          el("span", { text: "Clear Info" })
        ]),
        el("div", { className: "card feature-chip" }, [
          geminiSparkle(false, false),
          el("span", { text: "1 AI Chat" })
        ])
      ]),
      el("div", { className: "card featured stack-sm stagger stagger-2" }, [
        el("h3", { text: "Aapko kis naam se bulayein?" }),
        el("div", { className: "field" }, nameInput)
      ]),
      el("div", { className: "stagger stagger-3" }, makeDisclaimer(false)),
      el("button", { type: "button", className: "btn full stagger stagger-3", onClick: finish }, [
        iconSvg("arrowRight", "ic-sm", "currentColor"),
        el("span", { text: "Continue to HEMIA" })
      ])
    ]);
  }

  function renderHome() {
    const meds = sortedMeds();
    const taken = getTakenSet();
    const takenCount = meds.filter((m) => taken.has(m.id)).length;
    const pct = meds.length > 0 ? Math.round((takenCount / meds.length) * 100) : 0;
    const nextMed = meds.find((m) => !taken.has(m.id)) || meds[0] || null;
    const isDarkNow = resolvedTheme() === "dark";

    const nextCard = nextMed
      ? el("div", { className: "card stagger stagger-2" }, [
          el("div", { className: "row-between" }, [
            el("div", { className: "grow" }, [
              el("p", { className: "subtle", text: taken.has(nextMed.id) ? "All caught up for today" : "Next reminder" }),
              el("h2", { text: nextMed.name }),
              el("p", { className: "muted", text: `${nextMed.dosage} · ${formatTime(nextMed.time)} · ${nextMed.meal}` })
            ]),
            el("button", {
              type: "button",
              className: `check-circle ${taken.has(nextMed.id) ? "taken" : ""}`,
              "aria-label": taken.has(nextMed.id) ? `Mark ${nextMed.name} pending` : `Mark ${nextMed.name} taken`,
              onClick: () => toggleTaken(nextMed.id)
            }, iconSvg("check", "ic", "currentColor"))
          ])
        ])
      : el("div", { className: "card interactive stagger stagger-2", onClick: () => openMedModal(null) }, [
          el("div", { className: "row-between" }, [
            el("div", { className: "grow" }, [
              el("h3", { text: "Add your first medicine" }),
              el("p", { className: "subtle", text: "Track daily doses and meal instructions privately on this device." })
            ]),
            el("span", { className: "icon-btn bordered", "aria-hidden": "true" }, iconSvg("plus", "ic", "var(--med-accent)"))
          ])
        ]);

    const unifiedCard = el("div", { className: "card featured interactive stack stagger stagger-3", onClick: () => switchTab("assistant") }, [
      el("div", { className: "row" }, [
        geminiSparkle(true, false),
        el("div", { className: "grow" }, [
          el("h2", { text: "HEMIA AI" }),
          el("p", {
            className: "muted",
            text: isLiveAiConfigured()
              ? "Gemini Live AI connected — poochho kuch bhi."
              : "One unified chat for health info, medicines & wellness."
          })
        ])
      ]),
      el("div", { className: "topic-row" }, [
        el("div", { className: "topic-pill", text: "Health Info" }),
        el("div", { className: "topic-pill", text: "Medicines" }),
        el("div", { className: "topic-pill", text: "Wellness" })
      ]),
      el("button", {
        type: "button",
        className: "btn full",
        onClick: (e) => {
          e.stopPropagation();
          switchTab("assistant");
        }
      }, [
        iconSvg("sparkles", "ic-sm", "currentColor"),
        el("span", { text: "Open HEMIA Chat" })
      ])
    ]);

    return el("div", { className: "stack" }, [
      el("div", { className: "row-between stagger" }, [
        el("div", {}, [
          el("p", { className: "subtle", text: `${getGreeting()},` }),
          el("h1", { text: state.name || "Friend" })
        ]),
        el("button", {
          type: "button",
          className: "icon-btn bordered",
          "aria-label": "Toggle theme",
          onClick: () => {
            state.themeMode = isDarkNow ? "light" : "dark";
            saveState();
            applyPreferences();
            render();
          }
        }, iconSvg(isDarkNow ? "sun" : "moon", "ic", "currentColor"))
      ]),
      el("div", { className: "card featured stagger stagger-1" }, [
        el("div", { className: "row" }, [
          makeProgressRing(pct, takenCount, meds.length),
          el("div", { className: "stack-sm grow" }, [
            el("h2", { text: "Today's Medicines" }),
            el("p", {
              className: "muted",
              text: meds.length === 0
                ? "No medicines scheduled yet."
                : takenCount === meds.length
                  ? "Wonderful — every dose is complete today!"
                  : `${meds.length - takenCount} dose(s) remaining today.`
            }),
            el("button", {
              type: "button",
              className: "btn secondary",
              style: "min-height:40px; width:fit-content; padding:0 16px; font-size:0.86rem;",
              text: "Open Schedule",
              onClick: () => switchTab("schedule")
            })
          ])
        ])
      ]),
      nextCard,
      el("p", { className: "section-title stagger stagger-3", text: "Your AI Companion" }),
      unifiedCard,
      el("div", { className: "stagger stagger-3" }, makeDisclaimer(true))
    ]);
  }

  function renderSchedule() {
    const meds = sortedMeds();
    const taken = getTakenSet();
    const list = el("div", { className: "stack" });

    if (meds.length === 0) {
      list.appendChild(
        el("div", { className: "card stagger center-text", style: "padding:26px 20px;" }, [
          el("img", { src: "./assets/empty-meds.jpg", alt: "No medicines scheduled illustration", className: "empty-art" }),
          el("h2", { text: "No medicines scheduled" }),
          el("p", { className: "muted", text: "Add daily medicines with time and food notes.", style: "margin-top:6px;" }),
          el("button", {
            type: "button",
            className: "btn",
            style: "margin-top:16px;",
            onClick: () => openMedModal(null)
          }, [iconSvg("plus", "ic-sm", "currentColor"), el("span", { text: "Add Medicine" })])
        ])
      );
    } else {
      meds.forEach((m, idx) => {
        const isTaken = taken.has(m.id);
        list.appendChild(
          el("div", { className: `card stagger stagger-${Math.min(3, idx + 1)}` }, [
            el("div", { className: "med-item" }, [
              el("button", {
                type: "button",
                className: `check-circle ${isTaken ? "taken" : ""}`,
                "aria-label": isTaken ? `Mark ${m.name} pending` : `Mark ${m.name} taken`,
                onClick: () => toggleTaken(m.id)
              }, iconSvg("check", "ic", "currentColor")),
              el("div", { className: "grow", style: "cursor:pointer;", onClick: () => openMedModal(m) }, [
                el("h3", { className: `med-name ${isTaken ? "taken" : ""}`, text: m.name }),
                el("div", { className: "med-meta", text: `${m.dosage} · ${formatTime(m.time)} · ${m.meal}` }),
                m.notes ? el("p", { className: "subtle", text: m.notes, style: "margin-top:2px;" }) : null
              ]),
              el("button", {
                type: "button",
                className: "icon-btn",
                "aria-label": `Edit ${m.name}`,
                onClick: () => openMedModal(m)
              }, iconSvg("edit", "ic-sm", "currentColor"))
            ])
          ])
        );
      });
    }

    return el("div", { className: "stack" }, [
      el("div", { className: "row-between" }, [
        el("div", {}, [
          el("h1", { text: "Meds" }),
          el("p", { className: "subtle", text: "Tap circle to check off today's dose" })
        ]),
        el("button", {
          type: "button",
          className: "btn",
          style: "min-height:44px; padding:0 18px;",
          onClick: () => openMedModal(null)
        }, [iconSvg("plus", "ic-sm", "currentColor"), el("span", { text: "Add" })])
      ]),
      list
    ]);
  }

  function renderGeminiChat() {
    const history = state.messages || [];
    const live = isLiveAiConfigured();
    const cards = state.language === "hinglish" ? STARTER_CARDS_HI : STARTER_CARDS_EN;

    const scrollArea = el("div", { className: "gemini-scroll", id: "gemini-scroll" });

    if (!live) {
      scrollArea.appendChild(
        el("div", { className: "connect-banner" }, [
          iconSvg("key", "ic-sm", "var(--accent)"),
          el("p", {
            className: "grow",
            text: state.language === "hinglish"
              ? "Abhi Basic Guide chal raha hai. Real Gemini AI ke liye free key connect karo."
              : "Running in Basic Guide mode. Connect a free key for real Gemini AI."
          }),
          el("button", {
            type: "button",
            className: "connect-cta",
            text: "Connect AI",
            onClick: openLiveAiModal
          })
        ])
      );
    }

    // Note: lastAiError is now pinned right inside .gemini-dock so scrolled users always see it.

    if (history.length === 0) {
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

    const quickChips = el("div", { className: "chips-row" }, [
      el("button", {
        type: "button",
        className: `chip ${state.language === "hinglish" ? "active" : ""}`,
        text: "Hinglish",
        onClick: () => { state.language = "hinglish"; saveState(); render(); }
      }),
      el("button", {
        type: "button",
        className: `chip ${state.language === "english" ? "active" : ""}`,
        text: "English",
        onClick: () => { state.language = "english"; saveState(); render(); }
      }),
      el("button", {
        type: "button",
        className: "chip",
        text: "Meds Schedule",
        onClick: () => switchTab("schedule")
      })
    ]);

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
              el("span", { text: live ? "Gemini Live" : "Basic Guide" })
            ])
          ])
        ]),
        history.length > 0
          ? el("button", {
              type: "button",
              className: "icon-btn",
              "aria-label": "New chat",
              onClick: () => {
                stopSpeaking();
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
          ? el("div", { className: "error-note row-between", style: "margin-bottom:4px;" }, [
              el("span", { className: "grow", text: lastAiError }),
              el("button", {
                type: "button",
                className: "g-action-btn",
                text: "Fix AI",
                onClick: openLiveAiModal
              })
            ])
          : null,
        quickChips,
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

  async function sendChat(rawText) {
    const clean = String(rawText || "").trim().slice(0, 1000);
    if (!clean || isAiThinking) return;
    if (!Array.isArray(state.messages)) state.messages = [];
    const prior = [...state.messages];
    lastAiError = null;
    state.messages.push({ role: "user", text: clean });
    saveState();

    if (isLiveAiConfigured()) {
      isAiThinking = true;
      render();
      scrollChatToBottom();
      try {
        const liveReply = await requestLiveAiReply(prior, clean);
        state.messages.push({ role: "model", text: liveReply });
        saveState();
        isAiThinking = false;
        render();
        scrollChatToBottom();
        if (state.autoSpeak) toggleSpeak(state.messages.length - 1, liveReply);
        return;
      } catch (err) {
        isAiThinking = false;
        lastAiError = `Live Gemini error: ${err?.message || "Check API key or internet."}`;
        const fallback = generateSmartGuideReply(clean);
        state.messages.push({ role: "model", text: fallback });
        saveState();
        render();
        scrollChatToBottom();
        return;
      }
    }

    const reply = generateSmartGuideReply(clean);
    state.messages.push({ role: "model", text: reply });
    saveState();
    render();
    scrollChatToBottom();
    if (state.autoSpeak) toggleSpeak(state.messages.length - 1, reply);
  }

  function renderSettings() {
    const nameInput = el("input", {
      type: "text",
      value: state.name,
      maxlength: "60",
      "aria-label": "Preferred greeting name"
    });
    const live = isLiveAiConfigured();

    return el("div", { className: "stack" }, [
      el("div", {}, [
        el("h1", { text: "Settings" }),
        el("p", { className: "muted", text: "Customize theme, language, and live AI." })
      ]),
      el("div", { className: "card featured stack-sm" }, [
        el("div", { className: "row-between" }, [
          el("div", { className: "row", style: "gap:10px;" }, [
            geminiSparkle(false, false),
            el("h3", { text: "Real Gemini AI" })
          ]),
          el("span", { className: `status-pill ${live ? "live" : ""}` }, [
            el("span", { className: "status-dot" }),
            el("span", { text: live ? "Connected" : "Not Connected" })
          ])
        ]),
        el("p", {
          className: "subtle",
          text: live
            ? "Live Gemini AI is active for your chats (stored only in this browser)."
            : "Connect a free personal Gemini API key so HEMIA answers any question like real Gemini."
        }),
        el("button", {
          type: "button",
          className: "btn full",
          text: live ? "Manage Live AI Key" : "Connect Free Gemini Key",
          onClick: openLiveAiModal
        })
      ]),
      el("div", { className: "card stack-sm" }, [
        el("h3", { text: "Your Name" }),
        el("div", { className: "row" }, [
          el("div", { className: "field grow" }, nameInput),
          el("button", {
            type: "button",
            className: "btn",
            text: "Save",
            onClick: () => {
              state.name = (nameInput.value.trim() || "Friend").slice(0, 60);
              saveState();
              showToast("Name updated");
              render();
            }
          })
        ])
      ]),
      el("div", { className: "card stack-sm" }, [
        el("h3", { text: "Chat Language" }),
        el("div", { className: "segmented" }, [
          el("button", {
            type: "button",
            className: `seg-btn ${state.language === "hinglish" ? "active" : ""}`,
            text: "Hinglish",
            onClick: () => { state.language = "hinglish"; saveState(); render(); }
          }),
          el("button", {
            type: "button",
            className: `seg-btn ${state.language === "english" ? "active" : ""}`,
            text: "English",
            onClick: () => { state.language = "english"; saveState(); render(); }
          })
        ])
      ]),
      el("div", { className: "card stack-sm" }, [
        el("h3", { text: "Theme" }),
        el("div", { className: "segmented-3" }, [
          ["dark", "Dark"],
          ["light", "Light"],
          ["system", "System"]
        ].map(([mode, label]) =>
          el("button", {
            type: "button",
            className: `seg-btn ${state.themeMode === mode ? "active" : ""}`,
            text: label,
            onClick: () => {
              state.themeMode = mode;
              saveState();
              applyPreferences();
              render();
            }
          })
        ))
      ]),
      el("div", { className: "card stack-sm" }, [
        el("h3", { text: "Text Size" }),
        el("div", { className: "segmented" }, [
          el("button", {
            type: "button",
            className: `seg-btn ${state.fontSize === "normal" ? "active" : ""}`,
            text: "Normal",
            onClick: () => {
              state.fontSize = "normal";
              saveState();
              applyPreferences();
              render();
            }
          }),
          el("button", {
            type: "button",
            className: `seg-btn ${state.fontSize === "large" ? "active" : ""}`,
            text: "Large",
            onClick: () => {
              state.fontSize = "large";
              saveState();
              applyPreferences();
              render();
            }
          })
        ])
      ]),
      el("div", { className: "card row-between" }, [
        el("div", { className: "grow" }, [
          el("h3", { text: "Read Replies Aloud" }),
          el("p", { className: "subtle", text: "Auto-speak AI replies in a calm voice." })
        ]),
        el("button", {
          type: "button",
          className: `seg-btn ${state.autoSpeak ? "active" : ""}`,
          style: "min-width:74px;",
          text: state.autoSpeak ? "On" : "Off",
          onClick: () => {
            state.autoSpeak = !state.autoSpeak;
            if (!state.autoSpeak) stopSpeaking();
            saveState();
            render();
          }
        })
      ]),
      makeDisclaimer(false),
      el("button", {
        type: "button",
        className: "btn danger full",
        text: "Reset Local Browser Data",
        onClick: () => {
          localStorage.removeItem(STORAGE_KEY);
          localStorage.removeItem("hemia_web_pwa_v2");
          localStorage.removeItem("hemia_web_pwa_v1");
          state = defaultState();
          lastAiError = null;
          applyPreferences();
          showToast("Local data cleared");
          render();
        }
      })
    ]);
  }

  function openMedModal(existing) {
    const isEdit = Boolean(existing);
    const nameEl = el("input", { type: "text", maxlength: "80", placeholder: "e.g., Vitamin D3", value: existing?.name || "" });
    const dosageEl = el("input", { type: "text", maxlength: "40", placeholder: "e.g., 1 tablet / 500mg", value: existing?.dosage || "" });
    const timeEl = el("input", { type: "time", value: existing?.time || "08:00" });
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
    stopListening();
    stopSpeaking();
    render();
    if (tab === "assistant") scrollChatToBottom();
    else window.scrollTo({ top: 0 });
  }

  function updateNav() {
    document.querySelectorAll(".nav-btn").forEach((btn) => {
      btn.classList.toggle("active", btn.getAttribute("data-tab") === activeTab);
    });
    navWrap.classList.toggle("hidden", !state.onboardingCompleted || activeTab === "assistant");
    appRoot.classList.toggle("chat-mode", state.onboardingCompleted && activeTab === "assistant");
  }

  function render() {
    applyPreferences();
    updateNav();
    appRoot.textContent = "";
    if (!state.onboardingCompleted) {
      appRoot.appendChild(renderOnboarding());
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

  render();
})();
